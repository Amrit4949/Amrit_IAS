"""Tries the finished app on a real Android, the way its owner will use it.

The unit tests look at every screen in a make-believe Android. This one takes the
APK that is handed over, installs it over the version people already have, and
lives through two nights with it on an Android 15 emulator:

  1. the alarms of the old version are still there after the update,
  2. it rings on a locked, sleeping phone, can be snoozed, and goes quiet only
     after the sum, the paragraph and the real barcode in front of the camera,
  3. it rings after a restart, before anybody has typed the PIN, and again when
     somebody restarts the phone to get out of it,
  4. every page opens in the shrunk release build.

Usage: python3 try_it.py NEW.apk OLD.apk OUT_FOLDER   (an emulator must be running,
started with -timezone Asia/Kolkata and with the poster of make_poster.py in front of
its camera, see .github/workflows/alarm-apk.yml)
"""
import contextlib
import datetime
import json
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

APP = "com.amrit.jaago"
RING = ".ui.ring.RingActivity"
PIN = "1234"
CODE = "8901234567890"
IST = datetime.timezone(datetime.timedelta(hours=5, minutes=30))
NIGHTS = [datetime.datetime(2027, 5, 18, 22, 48, tzinfo=IST)]

new_apk, old_apk, out = sys.argv[1], sys.argv[2], Path(sys.argv[3])
out.mkdir(parents=True, exist_ok=True)
failures = []
shots = 0


# ---------------------------------------------------------------- the phone

def adb(*args, wait=90):
    r = subprocess.run(["adb", *args], capture_output=True, timeout=wait)
    return (r.stdout + r.stderr).decode("utf-8", "replace").strip()


def sh(command, wait=90):
    try:
        return adb("shell", command, wait=wait)
    except subprocess.TimeoutExpired:
        return "(no answer)"


def say(words):
    print(f"{time.strftime('%H:%M:%S')}  {words}", flush=True)


def check(what, ok, more=""):
    say(("ok    " if ok else "FAIL  ") + what + (f"   [{more}]" if more != "" else ""))
    if not ok:
        failures.append(what)
    return ok


def shoot(name):
    global shots
    shots += 1
    data = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True, timeout=60).stdout
    (out / f"{shots:02d}_{name}.png").write_bytes(data)


class Film:
    """Records the screen for as long as the block lasts, at half its size."""

    def __init__(self, name, seconds):
        self.name, self.seconds = name, seconds

    def __enter__(self):
        self.camera = subprocess.Popen([
            "adb", "shell", f"screenrecord --size 540x1200 --bit-rate 2500000 --time-limit {self.seconds} /data/local/tmp/film.mp4"
        ], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        time.sleep(1.2)

    def __exit__(self, *_):
        try:
            self.camera.wait(self.seconds + 20)
        except subprocess.TimeoutExpired:
            self.camera.kill()
        adb("pull", "/data/local/tmp/film.mp4", str(out / f"{self.name}.mp4"))


def until(test, wait, step=.5):
    end = time.time() + wait
    while True:
        got = test()
        if got:
            return got
        if time.time() > end:
            return None
        time.sleep(step)


class Node:
    def __init__(self, e):
        self.text = e.get("text") or ""
        self.desc = e.get("content-desc") or ""
        self.box = [int(n) for n in re.findall(r"-?\d+", e.get("bounds") or "[0,0][0,0]")]

    @property
    def middle(self):
        a, b, c, d = self.box
        return (a + c) // 2, (b + d) // 2


def keep_log(part):
    """What the phone wrote down about the app. It forgets that at every restart."""
    lines = [l for l in sh("logcat -d -v time").splitlines() if re.search("arise|jaago|AndroidRuntime|FATAL", l, re.I)]
    with open(out / "log.txt", "a", encoding="utf-8") as f:
        f.write(f"--- {part}\n" + "\n".join(l[:300] for l in lines[-160:]) + "\n")


def first_picture(activity):
    """How long Android waited for the first picture of a screen."""
    lines = [l for l in sh("logcat -d -s ActivityTaskManager:I").splitlines() if "Displayed " in l and activity in l]
    return lines[-1].split("Displayed ")[1] if lines else "not written down"


def nodes():
    """What a screen reader sees right now."""
    sh("rm -f /data/local/tmp/ui.xml; uiautomator dump /data/local/tmp/ui.xml", 40)
    raw = sh("cat /data/local/tmp/ui.xml")
    try:
        return [Node(e) for e in ET.fromstring(raw[raw.index("<?xml"):]).iter("node")]
    except (ValueError, ET.ParseError):
        return []


def look(words, wait=12):
    """The first thing that says exactly [words], or else something that contains them."""
    def once():
        seen = nodes()
        return next((n for n in seen if words in (n.text, n.desc)), None) \
            or next((n for n in seen if words in n.text or words in n.desc), None)
    return until(once, wait, .3)


def see(*words, wait=12):
    """Which of these is on the screen first?"""
    def once():
        seen = [x for n in nodes() for x in (n.text, n.desc)]
        return next((w for w in words if any(w in x for x in seen)), None)
    return until(once, wait, .2)


def tap(words, wait=12):
    n = look(words, wait)
    if n is None:
        check(f"there is “{words}” to press", False, "; ".join((x.text or x.desc) for x in nodes() if x.text or x.desc)[:600])
        return False
    sh("input tap %d %d" % n.middle)
    time.sleep(.9)
    return True


def key(name):
    sh(f"input keyevent {name}")


def swipe(x0, y0, x1, y1, ms):
    sh(f"input swipe {x0} {y0} {x1} {y1} {ms}")


def clock(when):
    """Sets the phone's clock, as if the night had passed."""
    said = sh(f"cmd alarm set-time {int(when.timestamp() * 1000)}")
    if abs(now() - when.timestamp()) > 20:
        sh(when.strftime("date %m%d%H%M%Y.%S"))
    check(f"the clock says {when:%a %H:%M:%S}", abs(now() - when.timestamp()) < 20, said)


def now():
    return float(sh("date +%s.%N"))


def morning(day, hour=5, minute=0, second=0):
    d = NIGHTS[0] + datetime.timedelta(days=day)
    return d.replace(hour=hour, minute=minute, second=second)


def top():
    m = re.search(r"topResumedActivity=.*? (\S+/\S+) ", sh("dumpsys activity activities | grep -m1 topResumedActivity"))
    return m.group(1) if m else ""


def noise():
    """Is the alarm really being played?"""
    return bool(re.search(r"state:started.*USAGE_ALARM", sh("dumpsys audio | grep USAGE_ALARM")))


def alarm_volume():
    m = re.search(r"volume is (\d+) in range \[\d+\.\.(\d+)\]", sh("cmd media_session volume --stream 4 --get"))
    return (int(m.group(1)), int(m.group(2))) if m else (-1, -1)


def next_alarm():
    """When Android itself believes the next alarm clock rings."""
    m = re.search(r"Next alarm clock information:.*?time:(\d+)", sh("dumpsys alarm"), re.S)
    return datetime.datetime.fromtimestamp(int(m.group(1)) / 1000, IST) if m else None


def user_state():
    return sh("am get-started-user-state 0")


def boot():
    """Waits until Android is up. It may still be locked."""
    until(lambda: sh("getprop sys.boot_completed", 20) == "1", 240, 2)
    adb("root")
    time.sleep(2)
    adb("wait-for-device", wait=60)
    until(lambda: "package:" in sh("pm path android", 20), 60, 1)


def restart():
    before = sh("cat /proc/sys/kernel/random/boot_id")
    say("restarting the phone")
    try:
        adb("reboot", wait=30)
    except subprocess.TimeoutExpired:
        pass
    until(lambda: (lambda b: len(b) == 36 and b != before)(sh("cat /proc/sys/kernel/random/boot_id", 15)), 240, 2)
    boot()


def lock():
    key("KEYCODE_SLEEP")
    time.sleep(2)


def unlock():
    key("KEYCODE_WAKEUP")
    time.sleep(1)
    key("KEYCODE_MENU")
    time.sleep(1.5)
    sh(f"input text {PIN}")
    key("KEYCODE_ENTER")
    time.sleep(3)


# --------------------------------------------------------------- getting up

def rings(at, wait=45, film=None):
    """Waits for the ringing screen to stand in front, by itself."""
    if at is not None:
        clock(at - datetime.timedelta(seconds=14))
    if film:
        time.sleep(8)
    with Film(film, 11) if film else contextlib.nullcontext():
        came = until(lambda: RING in top(), wait)
        late = now() - at.timestamp() if at is not None else 0
    if not check("the ringing screen comes by itself", came, top()):
        shoot("no_ring")
        return False
    if at is not None:
        check("it comes on the minute", late < 12, f"{late:.1f} s after, looking included")
    check("the alarm is being played", until(noise, 10))
    check("the screen is on", "Awake" in sh("dumpsys power | grep mWakefulness="))
    check("it can be used", look("Pull the sun up to", 30))
    say("first picture: " + first_picture(RING))
    return True


def pull_sun(film=None):
    n = look("Pull the sun up to")
    if not check("the sun waits to be pulled", n):
        return
    a, b, c, d = n.box
    x, y = (a + c) // 2, b + (d - b) * 150 // 232
    unit = (c - a) / 360

    def pull():
        swipe(x, y, x, int(y - 300 * unit), 900)
        time.sleep(1.6)

    if film:
        with Film(film, 6):
            pull()
    else:
        pull()


def solve(question):
    """Answers every question the app can ask."""
    q = question.replace("−", "-").replace("×", "*").replace("÷", "/").replace(",", ", ").replace(",  ", ", ")
    n = [int(x) for x in re.findall(r"\d+", question.replace("Rs ", "Rs").replace(",", "") if "Rs" in question else question)]
    if "squared" in q:
        return n[0] ** 2
    if "rises from" in q:
        return (n[1] - n[0]) * 100 // n[0]
    if "interest" in q:
        return n[0] * n[1] * n[2] // 100
    if "ratio" in q:
        return n[0] * max(n[1], n[2]) // (n[1] + n[2])
    if "Next term" in q:
        return 2 * n[-1] - n[-2]
    if "Average" in q:
        return sum(n) // len(n)
    if "%" in q:
        return sum(n[i] * n[i + 1] // 100 for i in range(0, len(n), 2))
    assert re.fullmatch(r"[\d\s+\-*/()]+", q), q
    return int(eval(q))


def ask():
    """The question on the screen: the longest thing with a number in it above the keys."""
    seen = [n.desc if re.search(r"\d", n.desc) else n.text for n in nodes()]
    good = [s for s in seen if re.fullmatch(r"[\d\s+−×÷()]+", s) and re.search(r"[+−×÷]", s)
            or re.search(r"squared|rises from|interest|ratio|Next term|Average|% of", s)]
    return max(good, key=len) if good else None


def maths(count, picture=None):
    for i in range(count):
        q = until(ask, 15)
        if not check("there is a sum", q, q or ""):
            return
        answer = solve(q)
        if picture and i == 0:
            shoot(picture)
        keys = {n.text: n for n in nodes() if re.fullmatch(r"\d", n.text)}
        for d in str(answer):
            sh("input tap %d %d" % keys[d].middle)
        tap("Done")
        said = until(lambda: (lambda s: s if s != q else None)(ask()) or not ask(), 6)
        check(f"{q} = {answer} is right", said)
        time.sleep(.8)


def typing(picture=None, film=None):
    text = until(lambda: max((n.text for n in nodes()), key=len, default="") if look("Type it out", 1) else None, 15)
    if not check("there is a paragraph to type", text and len(text) > 60, (text or "")[:60]):
        return
    def write(piece):
        sh("input text '" + piece.replace("'", "'\\''") + "'")

    *words, last = text.split(" ")
    for i, word in enumerate(words):
        write(word + "%s")
        if picture and i == len(words) // 3:
            time.sleep(.5)
            shoot(picture)
    with Film(film, 9) if film else contextlib.nullcontext():
        write(last)
    check("the paragraph counts as typed", until(lambda: not look("Type it out", 1), 8), f"{len(text)} characters")
    time.sleep(.8)


def scan(picture=None):
    # It may be read before the first look at the screen is over.
    check("the camera opens over the lock screen", see("Scan the toothpaste", "That’s it", "Good morning"))
    if picture:
        shoot(picture)
    check("the real barcode is read", see("Good morning", wait=40))


def up(picture=None):
    ok = check("Good morning", look("Good morning", 10))
    time.sleep(1.2)
    if picture:
        shoot(picture)
    check("it is quiet", until(lambda: not noise(), 6))
    if ok:
        tap("Start the day")
        check("the ringing screen is gone", until(lambda: RING not in top(), 8), top())


# ------------------------------------------------------------------ the story

def alarm(id, hour, minute, label, days, missions, enabled=True):
    """An alarm as version 1.3.15 wrote it down."""
    return {
        "id": id, "hour": hour, "minute": minute, "label": label, "enabled": enabled, "days": days,
        "sound": "screech", "vibrate": True, "volumePercent": 100, "extraLoud": True, "isQuick": False,
        "snoozeMinutes": 5, "maxSnoozes": 3, "autoSilenceMinutes": 10, "strictTyping": False,
        "wallpaper": "aurora", "rampSeconds": 0, "challenges": missions,
    }


def before():
    """The version people have now, with alarms in it."""
    check("the old version installs", "Success" in adb("install", old_apk, wait=180))
    everyday = [1, 2, 3, 4, 5, 6, 7]
    alarms = [
        alarm(1, 5, 0, "Polity, chapter 7", everyday, [
            {"type": "maths", "difficulty": "easy", "count": 1},
            {"type": "typing", "difficulty": "hard", "count": 1},
            {"type": "barcode", "value": CODE, "format": "EAN-13", "label": "Toothpaste, bathroom shelf"},
        ]),
        alarm(2, 6, 30, "Sunday revision", [1], [{"type": "maths", "difficulty": "medium", "count": 2}]),
        alarm(3, 16, 45, "Answer writing", [2, 4, 6], [], enabled=False),
    ]
    store = ET.Element("map")
    ET.SubElement(store, "string", name="alarms").text = json.dumps(alarms)
    ET.SubElement(store, "string", name="user_name").text = "Asha"
    ET.SubElement(store, "int", name="next_id", value="4")
    ET.SubElement(store, "boolean", name="setup_dismissed", value="true")
    subprocess.run(
        ["adb", "shell", f"run-as {APP} sh -c 'mkdir -p shared_prefs && cat > shared_prefs/jaago_store.xml'"],
        input=b"<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n" + ET.tostring(store), timeout=30, check=True)
    for p in ("POST_NOTIFICATIONS", "CAMERA"):
        sh(f"pm grant {APP} android.permission.{p}")
    for op in ("SYSTEM_ALERT_WINDOW", "USE_FULL_SCREEN_INTENT", "SCHEDULE_EXACT_ALARM"):
        sh(f"appops set {APP} {op} allow")
    sh(f"dumpsys deviceidle whitelist +{APP}")
    sh(f"am start -W -n {APP}/.MainActivity")
    check("the old version shows its alarms", look("Polity", 20))
    shoot("old_version")
    key("KEYCODE_HOME")


def update():
    say(adb("install", "-r", new_apk, wait=180))
    info = sh(f"dumpsys package {APP}")
    check("the new version is installed over it", re.search(r"versionName=2\.", info), "".join(re.findall(r"versionName=\S+|versionCode=\d+", info)[:2]))
    check("it cannot go online", "android.permission.INTERNET" not in info)
    # Nobody opens the app now. The alarm of the next morning must still be set.
    got = until(lambda: (lambda a: a if a and a.hour == 5 else None)(next_alarm()), 20)
    check("the 5:00 alarm is set without opening the app", got == morning(1), f"{got}")


def evening():
    say("--- the evening before: something would hide the alarm")
    hidden = ("SYSTEM_ALERT_WINDOW", "USE_FULL_SCREEN_INTENT")

    def warned():
        return "needs you" in sh("dumpsys notification --noredact | grep android.title")

    for op in hidden:
        sh(f"appops set {APP} {op} deny")
    check("the check of the evening is planned", until(lambda: "Running" in sh(f"cmd jobscheduler run -f {APP} 7001"), 15, 1))
    check("it says so in the evening", until(warned, 10))
    sh("cmd statusbar expand-notifications")
    time.sleep(4)
    shoot("warning")
    sh("cmd statusbar collapse")
    for op in hidden:
        sh(f"appops set {APP} {op} allow")
    sh(f"cmd jobscheduler run -f {APP} 7001")
    check("the warning goes away once it is fixed", until(lambda: not warned(), 10))


def first_night():
    say("--- the first night: locked, silent, in Do Not Disturb, on battery, asleep")
    sh(f"locksettings set-pin {PIN}")
    sh("cmd media_session volume --stream 4 --set 2")
    sh("cmd notification set_dnd priority")
    sh("dumpsys battery unplug")
    lock()
    say("deep sleep: " + sh("dumpsys deviceidle force-idle deep"))
    if not rings(morning(1), film="film_rings"):
        return
    shoot("rings_locked")
    now_, most = alarm_volume()
    check("the volume went up by itself", now_ == most > 0, f"{now_} of {most}")
    check("the phone is still locked behind it", re.search(r"mKeyguardShowing=true|KeyguardShowing=true", sh("dumpsys activity activities")))
    tap("Snooze 5 min")
    check("it says until when", look("Sleep till 5:05", 5))
    shoot("snoozed")
    check("a snooze is quiet", until(lambda: not noise(), 6))
    time.sleep(4)
    lock()
    if not rings(morning(1, 5, 5)):
        return
    pull_sun("film_pull")
    check("a snooze costs a question", look("Question 1 of 2", 8))
    maths(2, "maths")
    typing("typing", film="film_scan")
    scan()
    up("good_morning")
    check("the volume is back where it was", until(lambda: alarm_volume()[0] == 2, 5), alarm_volume())
    check("nothing is left in the notifications", APP not in sh("dumpsys notification | grep 'NotificationRecord('"))
    check("the next morning is set", next_alarm() == morning(2), next_alarm())
    sh("dumpsys deviceidle unforce")
    sh("dumpsys battery reset")
    keep_log("the first night")


def move_alarm(id, at):
    """Changes the time of an alarm behind the app's back, where the app keeps it."""
    path = f"/data/user_de/0/{APP}/shared_prefs/jaago_store.xml"
    sh(f"kill -9 $(pidof {APP})")
    store = ET.fromstring(sh(f"cat {path}"))
    entry = next(e for e in store if e.get("name") == "alarms")
    alarms = json.loads(entry.text)
    for a in alarms:
        if a["id"] == id:
            a["hour"], a["minute"] = at.hour, at.minute
    entry.text = json.dumps(alarms)
    subprocess.run(
        ["adb", "shell", f"cat > {path}"],
        input=b"<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n" + ET.tostring(store), timeout=30, check=True)
    sh("sync")


def second_night():
    say("--- the second night: the phone restarts by itself, nobody types the PIN")
    # An emulator may take the time of its computer when it restarts, so both get the
    # same time now, and the alarm goes to that time instead of the clock to the alarm.
    clock(datetime.datetime.now(IST))
    time.sleep(3)
    first = datetime.datetime.now(IST).replace(second=0, microsecond=0) + datetime.timedelta(minutes=4)
    move_alarm(1, first)
    restart()
    state = user_state()
    check("the phone is up but still locked", "RUNNING_LOCKED" in state, state)
    zone = sh("getprop persist.sys.timezone")
    check("it is still on Indian time", zone == "Asia/Kolkata", zone)
    until(lambda: next_alarm() == first or datetime.datetime.now(IST) > first, 60, 1)
    got = next_alarm()
    check("the alarm is set again before the first unlock", got == first, f"{got}, wanted {first:%H:%M}")
    lock()
    if not rings(None, 300):
        return
    late = now() - first.timestamp()
    check("it comes on the minute", 0 <= late < 14, f"{late:.1f} s after, looking included")
    shoot("rings_before_unlock")
    check("still locked", "RUNNING_LOCKED" in user_state())
    keep_log("the second night")
    say("--- somebody restarts the phone to get out of it")
    restart()
    if not rings(None, 120):
        return
    shoot("rings_again")
    check("still locked", "RUNNING_LOCKED" in user_state())
    pull_sun()
    maths(1)
    typing()
    # The camera needs an unlocked phone for its parts, so hard sums take its place.
    check("hard sums instead of the barcode", look("Question 1 of 3", 8))
    maths(3, "hard_maths")
    up("good_morning_locked")


def pages():
    say("--- unlocked, every page once")
    unlock()
    check("unlocked", until(lambda: "RUNNING_UNLOCKED" in user_state(), 15), user_state())
    sh(f"am start -W -n {APP}/.MainActivity")
    check("Home", look("Tomorrow", 20) or look("Today", 1))
    time.sleep(1.5)
    shoot("home")
    if tap("Settings"):
        shoot("settings")
        tap("Sunrise in")
        tap("Patna")
        check("another city", look("Sunrise in Patna", 5))
        tap("My own paragraphs")
        shoot("paragraphs")
        tap("Back")
        swipe(540, 1900, 540, 700, 400)
        time.sleep(1)
        tap("Licences")
        tap("Google Sans Flex")
        check("the licence can be read", look("SIL OPEN FONT LICENSE", 5) or look("Copyright", 1))
        shoot("licences")
        tap("Back")
        tap("Back")
    tap("Mornings")
    time.sleep(1)
    check("the calendar", look("in a row", 5))
    shoot("mornings")
    tap("Wake")
    tap("New alarm")
    shoot("new")
    with Film("film_set_alarm", 8):
        tap("Pick a time and missions")
        swipe(540, 1295, 240, 1295, 900)
        swipe(240, 1295, 500, 1295, 700)
    shoot("set_alarm")
    tap("Mission")
    tap("Barcode")
    if check("a code is read for a new alarm", look("Got it", 40)):
        time.sleep(.6)
        shoot("got_it")
        tap("Use this code")
    shoot("missions")
    tap("Back")
    tap("Full volume")
    tap("Listen")
    check("a sound can be heard first", until(noise, 6))
    shoot("sounds")
    tap("Stop")
    check("and stopped", until(lambda: not noise(), 6))
    key("KEYCODE_BACK")
    time.sleep(1)
    tap("Save")
    time.sleep(1.5)
    shoot("home_after")
    key("KEYCODE_HOME")


def hold(words):
    n = look(words)
    if check(f"there is “{words}” to hold", n):
        x, y = n.middle
        swipe(x, y, x, y, 900)
        time.sleep(1)


def every_day():
    say("--- the small things of every day")
    sh(f"am start -W -n {APP}/.MainActivity")
    tap("Ready")
    check("everything is ready", look("Ready for", 8))
    shoot("ready")
    tap("Ring a 10-second test")
    lock()
    check("the ten-second test opens over the lock screen", until(lambda: RING in top(), 20))
    check("it makes a noise", until(noise, 5))
    shoot("test_rings")
    check("it stops by itself", until(lambda: not noise(), 20))
    check("and leaves", until(lambda: RING not in top(), 25))
    unlock()
    tap("Back")
    usual = next_alarm()
    tap("New alarm")
    tap("20 min")
    nap = next_alarm()
    check("a nap of twenty minutes", nap and abs(nap.timestamp() - now() - 1200) < 90, nap)
    shoot("nap")
    tap(f"{nap:%-I:%M} {'am' if nap.hour < 12 else 'pm'} alarm")
    check("switched off, the usual alarm is next again", until(lambda: next_alarm() == usual, 5), next_alarm())
    hold("Sunday revision")
    shoot("menu")
    tap("Delete")
    check("an alarm can be deleted", until(lambda: look("Sunday revision", 0) is None, 5))
    shoot("deleted")
    key("KEYCODE_HOME")


def health():
    keep_log("the days after")
    for what, tag in (("crash", "data_app_crash"), ("crash of a library", "data_app_native_crash"), ("freeze", "data_app_anr")):
        # Kept over restarts, unlike the log.
        reports = [r for r in sh(f"dumpsys dropbox --print {tag}").split("=" * 40) if f"Process: {APP}" in r]
        check(f"no {what}", not reports, "\n".join(r.strip()[:1500] for r in reports[:3]))


def main():
    boot()
    say(f"Android {sh('getprop ro.build.version.release')}, {sh('getprop ro.product.cpu.abilist')}, storage {sh('getprop ro.crypto.type')}, {sh('wm size')}")
    sh("cmd alarm set-timezone Asia/Kolkata")
    # The emulator is slow after a restart, and Android's own complaints about that would lie on top.
    sh("settings put global hide_error_dialogs 1")
    sh("settings put global auto_time 0")
    sh("settings put system time_12_24 12")
    sh("settings put system screen_off_timeout 600000")
    sh("logcat -G 8M")
    clock(NIGHTS[0])
    for part in (before, update, evening, first_night, second_night, pages, every_day, health):
        try:
            part()
        except Exception as e:  # one broken part must not hide what the others find
            check(f"{part.__name__} runs to its end", False, f"{type(e).__name__}: {e}")
            shoot(f"stopped_in_{part.__name__}")
    print("\n".join(["", "=" * 60, f"{len(failures)} things went wrong"] + failures), flush=True)
    sys.exit(1 if failures else 0)


main()
