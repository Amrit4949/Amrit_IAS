"""Tries the finished app on a real Android, the way its owner will use it.

The unit tests look at every screen in a make-believe Android. This one takes the
APK that is handed over, installs it over the version people already have, and uses
it on an Android 15 emulator:

  nights  The alarms of the old version are still there after the update. It rings on
          a locked, sleeping phone, can be snoozed, and goes quiet only after the sum,
          the paragraph and the real barcode in front of the camera. It rings after a
          restart, before anybody has typed the PIN, and again when somebody restarts
          the phone to get out of it.
  days    Every page of the shrunk release build, a new alarm, the ten-second test, a
          nap, a morning without leave to use the camera, and the first start on a phone
          that has never seen the app.

Usage: python3 try_it.py nights|days NEW.apk OLD.apk OUT_FOLDER   (an emulator must be
running, started with -timezone Asia/Kolkata and with the poster of make_poster.py in
front of its camera, see .github/workflows/alarm-apk.yml)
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
EVENING = datetime.datetime(2027, 5, 18, 22, 48, tzinfo=IST)

story, new_apk, old_apk, out = sys.argv[1], sys.argv[2], sys.argv[3], Path(sys.argv[4])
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


AWAKE = "until dumpsys power | grep -q mWakefulness=Awake; do sleep 0.05; done;"


class Film:
    """Records the screen for some seconds, at half its size. The block goes on meanwhile."""

    def __init__(self, name, seconds, first=""):
        self.name, self.seconds, self.first = name, seconds, first

    def __enter__(self):
        self.camera = subprocess.Popen([
            "adb", "shell",
            f"{self.first} screenrecord --size 540x1200 --bit-rate 2500000 --time-limit {self.seconds} /data/local/tmp/film.mp4"
        ], stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        time.sleep(1.2)

    def __exit__(self, *_):
        try:
            said = self.camera.communicate(timeout=self.seconds + 20)[0].decode("utf-8", "replace").strip()
        except subprocess.TimeoutExpired:
            self.camera.kill()
            said = "it did not stop by itself"
        film = out / f"{self.name}.mp4"
        adb("pull", "/data/local/tmp/film.mp4", str(film))
        if not film.exists() or film.stat().st_size == 0:
            say(f"no film {self.name}: {said}")
        sh("rm -f /data/local/tmp/film.mp4")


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


NOISE = re.compile(
    r"[DI]/AndroidRuntime|ImeTracker|InputMethod|AndroidIME|CoreBackPreview|PackageConfig|Jank|FrameTracker|nativeloader|ApkAssets"
    r"|ActivityThread|avc: |V/WindowManager|WindowManagerShell|InputManager-JNI|AccessibilityNodeInfo|SplashScreen|TopTaskTracker|ziparchive|oat file"
)


def keep_log(part):
    """What the phone wrote down about the app. It forgets that at every restart."""
    everything = sh("logcat -d -v time").splitlines()
    lines = [l for l in everything if re.search("arise|jaago|E/AndroidRuntime|FATAL", l, re.I) and not NOISE.search(l)]
    # Android complains by itself about every picture that took too long, but only by number.
    ours = {n for l in everything for n in re.findall(rf"Start proc (\d+):{APP}/", l)} | set(sh(f"pidof {APP}").split())
    slow = [l for l in everything if re.search(r"Davey!|Skipped \d+ frames", l) and set(re.findall(r"\(\s*(\d+)\)", l)) & ours]
    with open(out / "log.txt", "a", encoding="utf-8") as f:
        f.write(f"--- {part}\n" + "\n".join(l[:260] for l in lines[-260:]) + "\n")
        f.write(f"--- slow pictures, {part}\n" + "\n".join(l[:900] for l in slow[-40:]) + "\n")


def started(at):
    """When the phone opened the ringing screen, by its own log."""
    lines = [l for l in sh("logcat -d -v epoch -s ActivityTaskManager:I").splitlines() if "START u0" in l and RING in l]
    times = [float(l.split()[0]) for l in lines]
    return next((t for t in times if t > at.timestamp() - 3), 0.0)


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
    said = sh("date +%s.%N")
    return float(said) if re.fullmatch(r"[\d.]+", said) else 0.0


def morning(day, hour=5, minute=0, second=0):
    d = EVENING + datetime.timedelta(days=day)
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


def locked():
    return bool(re.search(r"KeyguardShowing=true", sh("dumpsys activity activities | grep KeyguardShowing=")))


def unlock():
    for _ in range(3):
        key("KEYCODE_WAKEUP")
        time.sleep(1)
        key("KEYCODE_MENU")
        time.sleep(1.5)
        sh(f"input text {PIN}")
        key("KEYCODE_ENTER")
        time.sleep(3)
        if not locked():
            return True
        key("KEYCODE_SLEEP")
        time.sleep(1.5)
    return False


# --------------------------------------------------------------- getting up

def rings(at, wait=45, film=None, jump=True):
    """Waits for the ringing screen to stand in front, by itself. The clock jumps to shortly before it."""
    if jump and at is not None:
        clock(at - datetime.timedelta(seconds=14))
    with Film(film, 8, AWAKE) if film else contextlib.nullcontext():
        came = until(lambda: RING in top(), wait)
    if not check("the ringing screen comes by itself", came, top()):
        shoot("no_ring")
        return False
    if at is not None:
        late = started(at) - at.timestamp()
        check("it comes on the minute", -1 < late < 5, f"{late:.1f} s after")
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


def typing(after, picture=None, film=None):
    """Types the paragraph on the screen. [after] is what may stand on the next one."""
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
    check("the paragraph counts as typed", see(*after, wait=30), f"{len(text)} characters")
    time.sleep(.8)


# It may be read before the first look at the screen is over.
SCAN = ("Scan the toothpaste", "That’s it", "Start the day")


def scan():
    check("the camera opens over the lock screen", see(*SCAN))
    check("the real barcode is read", see("Start the day", wait=40))


def up(picture=None, button=True):
    page = look("Start the day", 15)
    hello = next((n.text for n in nodes() if n.text.startswith("Good ")), "")
    check("Good morning", page and hello, hello)
    time.sleep(1.2)
    if picture:
        shoot(picture)
    check("it is quiet", until(lambda: not noise(), 6))
    if button:
        tap("Start the day")
    else:
        # Put away with the power button instead. The page must not wait on the lock screen.
        lock()
        key("KEYCODE_WAKEUP")
        time.sleep(1.5)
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


def past():
    """Four weeks of getting up, as version 1.3.15 wrote them down."""
    took = [212, 148, 391, 655, 175, 268, 1240, 199, 324, 1822, 160, 431]
    days = []
    for back in range(28):
        slept = back == 13
        days.append({
            "at": int(morning(-back).timestamp() * 1000), "label": "Polity, chapter 7",
            "outcome": "Missed, silenced automatically" if slept else "Woke up", "seconds": 600 if slept else took[back % len(took)],
        })
    return days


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
        alarm(3, 16, 45, "Answer writing", [2, 4, 6], [
            {"type": "barcode", "value": CODE, "format": "EAN-13", "label": "Toothpaste, bathroom shelf"},
        ], enabled=False),
    ]
    store = ET.Element("map")
    ET.SubElement(store, "string", name="alarms").text = json.dumps(alarms)
    ET.SubElement(store, "string", name="history").text = json.dumps(past())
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
    check("the new version installs over it", "Success" in adb("install", "-r", new_apk, wait=180))
    info = sh(f"dumpsys package {APP}")
    check("it is the new one", re.search(r"versionName=2\.", info), "".join(re.findall(r"versionName=\S+|versionCode=\d+", info)[:2]))
    check("it cannot go online", "android.permission.INTERNET" not in info)
    # Nobody opens the app now. The alarm of the next morning must still be set.
    until(lambda: next_alarm() == morning(1), 20)
    got = next_alarm()
    check("the 5:00 alarm is set without opening the app", got == morning(1), f"{got}, the phone is in {sh('getprop persist.sys.timezone')}")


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
    check("the phone is still locked behind it", locked())
    tap("Snooze 5 min")
    check("it says until when", look("Sleep till 5:05", 5))
    check("a snooze is quiet", until(lambda: not noise(), 6))
    again = next_alarm()
    if not check("it is set again for five minutes later", again and 200 < again.timestamp() - now() <= 300, again):
        return
    time.sleep(4)
    lock()
    if not rings(again):
        return
    pull_sun("film_pull")
    check("a snooze costs a question", look("Question 1 of 2", 8))
    maths(2, "maths")
    typing(SCAN, "typing", film="film_scan")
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
    if not rings(first, 300, jump=False):
        return
    shoot("rings_before_unlock")
    check("still locked", "RUNNING_LOCKED" in user_state())
    keep_log("the second night")
    say("--- somebody restarts the phone to get out of it")
    restart()
    if not rings(None, 120):
        return
    check("still locked", "RUNNING_LOCKED" in user_state())
    pull_sun()
    maths(1)
    # The camera needs an unlocked phone for its parts, so hard sums take its place.
    typing(("Question 1 of 3",))
    check("hard sums instead of the barcode", look("Question 1 of 3", 8))
    maths(3, "hard_maths")
    up("good_morning_locked", button=False)
    shoot("lock_screen_after")
    say("--- the owner comes and unlocks it")
    check("unlocked", unlock() and until(lambda: "RUNNING_UNLOCKED" in user_state(), 15), user_state())
    sh(f"am start -W -n {APP}/.MainActivity")
    check("Home", look("Rings in", 25))
    time.sleep(1.5)
    shoot("home_after")
    check("the alarm is set for the next day", next_alarm() == first + datetime.timedelta(days=1), next_alarm())


def write_down(words):
    sh("input text '" + words.replace(" ", "%s") + "'")
    time.sleep(1)


def pages():
    say("--- every page once")
    with Film("film_opens", 7):
        sh(f"am start -W -n {APP}/.MainActivity")
    check("Home", look("Rings in", 20))
    time.sleep(1.5)
    shoot("home")

    tap("Mornings")
    check("the calendar", look("in a row", 5))
    days = [n.desc for n in nodes() if ", up at" in n.desc]
    check("the mornings of the old version are in it", len(days) == 17, f"{len(days)}, {'; '.join(days[-2:])}")
    shoot("mornings")
    tap("Wake")

    if tap("Settings"):
        shoot("settings")
        tap("Sunrise in")
        tap("Search a city")
        write_down("Patna")
        shoot("cities")
        found = [n for n in nodes() if n.text == "Patna"]
        if check("a city can be found", len(found) == 2, len(found)):
            sh("input tap %d %d" % max(found, key=lambda n: n.middle[1]).middle)
        check("the sun follows it", look("Sunrise in Patna", 5))
        tap("My own paragraphs")
        tap("Write or paste")
        write_down("Article 21 protects life and personal liberty.")
        shoot("paragraphs")
        tap("Save")
        check("an own paragraph is kept", look("Delete this paragraph", 5))
        tap("Back")
        tap("Licences")
        tap("Google Sans Flex")
        check("the licence can be read", look("SIL OPEN FONT LICENSE", 5))
        tap("Back")
        tap("Back")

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
    check("it is a mission now", look("In this order", 5))
    shoot("missions")
    tap("Back")
    tap("Full volume")
    tap("Listen to")
    check("a sound can be heard first", until(noise, 6))
    shoot("sounds")
    tap("Stop")
    check("and stopped", until(lambda: not noise(), 6))
    key("KEYCODE_BACK")
    time.sleep(1)
    before_ = next_alarm()
    tap("Save")
    check("back on Home", look("Rings in", 8))
    time.sleep(1.5)
    say(f"next alarm before {before_}, now {next_alarm()}")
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
    sh(f"locksettings set-pin {PIN}")
    sh(f"am start -W -n {APP}/.MainActivity")
    tap("Ready")
    check("everything is ready", look("Ready for", 8))
    shoot("ready")
    tap("Ring a 10-second test")
    lock()
    check("the ten-second test opens over the lock screen", until(lambda: RING in top(), 20) and locked())
    check("it makes a noise", until(noise, 5))
    check("it says that it is a test", look("This is a test", 8))
    shoot("test_rings")
    check("it stops by itself", until(lambda: not noise(), 20))
    check("it says that it works", look("Good", 6))
    shoot("it_works")
    check("and leaves", until(lambda: RING not in top(), 25))
    check("the phone opens again", unlock())
    tap("Ring a 10-second test")
    sh("am start -W -a android.settings.SETTINGS")
    check("it jumps in front of another app", until(lambda: RING in top(), 20))
    check("that makes a noise too", until(noise, 5))
    check("and stops", until(lambda: not noise(), 20))
    tap("Good")
    check("the other app is back", until(lambda: "settings" in top(), 8), top())
    sh(f"am start -W -n {APP}/.MainActivity")
    tap("Back")
    usual = next_alarm()
    tap("New alarm")
    tap("20 min")
    nap = next_alarm()
    check("a nap of twenty minutes", nap and abs(nap.timestamp() - now() - 1200) < 90, nap)
    shoot("nap")
    if nap:
        tap(f"{nap:%-I:%M} {'am' if nap.hour < 12 else 'pm'} alarm")
    check("switched off, the usual alarm is next again", until(lambda: next_alarm() == usual, 5), next_alarm())
    swipe(540, 1700, 540, 1250, 500)
    time.sleep(1)
    hold("Sunday revision")
    shoot("menu")
    tap("Delete")
    check("an alarm can be deleted", until(lambda: look("Sunday revision", 0) is None, 5))
    key("KEYCODE_HOME")


def without_camera():
    say("--- the camera was allowed “only this time”, and Android has taken it back")
    sh(f"pm revoke {APP} android.permission.CAMERA")
    time.sleep(2)
    sh(f"am start -W -n {APP}/.MainActivity")
    if check("Home says that something is wrong", look("1 thing to fix", 20)):
        tap("1 thing to fix")
    check("it is the camera", look("Choose “While using the app”", 8))
    shoot("no_camera")
    tap("Back")
    # Nobody fixes it, and the next thing they see is the morning.
    swipe(540, 1700, 540, 1250, 500)
    time.sleep(1)
    hold("Answer writing")
    tap("Try it on the lock screen")
    lock()
    if not rings(None, 90):
        return
    pull_sun()
    asked = check("Android asks for the camera on top of the lock screen", see("While using the app", wait=15) and locked())
    # The app looks every six seconds whether its own screen is in front.
    time.sleep(10)
    shoot("asks_for_camera")
    check("the question stays until it is answered", look("While using the app", 3))
    if asked:
        tap("While using the app")
        # Before it allows anything on a locked phone, Android wants to know who is there.
        if look("Enter PIN", 8):
            say("Android asks for the PIN first")
            shoot("asks_for_pin")
            sh(f"input text {PIN}")
            key("KEYCODE_ENTER")
    check("the camera opens now", see(*SCAN))
    check("it still rings", noise())
    check("the real barcode is read", see("Start the day", wait=40))
    up("good_evening")
    check("the phone opens again", not locked() or unlock())
    sh(f"am start -W -n {APP}/.MainActivity")
    check("everything is ready now", look("Ready", 15) and not look("to fix", 0))
    key("KEYCODE_HOME")


def new_phone():
    say("--- a phone that has never seen it")
    adb("uninstall", APP)
    check("it installs", "Success" in adb("install", new_apk, wait=180))
    sh(f"am start -W -n {APP}/.MainActivity")
    check("first it asks for what an alarm needs", look("Let the alarm", 20))
    shoot("first_start")
    for _ in range(8):
        time.sleep(1)
        texts = [n.text for n in nodes()]
        if any("Nothing can hide it now" in t for t in texts):
            break
        wish = next((t for t in texts if t in (
            "Allow notifications", "Allow full screen", "Allow exact alarms", "Allow showing over apps", "Allow full battery use")), None)
        if wish is None:
            say("nothing to allow: " + "; ".join(t for t in texts if t)[:300])
            continue
        say("it wants: " + wish)
        tap(wish)
        check("Android asks", until(lambda: APP not in top(), 8), top())
        time.sleep(1)
        shoot("asks_" + wish.split()[-1])
        if wish == "Allow showing over apps":
            if not look("Allow display over other apps", 2):  # first comes the list of all apps
                for _ in range(8):
                    if look("Arise", 1):
                        break
                    swipe(540, 1800, 540, 900, 400)
                tap("Arise")
            tap("Allow display over other apps")
        else:
            tap("Allow")
        for _ in range(4):
            if until(lambda: APP in top(), 2):
                break
            key("KEYCODE_BACK")
    check("everything is allowed", look("Nothing can hide it now", 5))
    shoot("all_allowed")
    tap("Done")
    check("an empty Home", look("No alarm yet", 8))
    shoot("no_alarm")
    tap("Wake me at 5:30")
    tap("Save")
    check("the first alarm is set", until(lambda: next_alarm() == morning(1, 5, 30), 8), next_alarm())
    check("and ready", look("Ready", 8))
    shoot("first_alarm")
    key("KEYCODE_HOME")
    time.sleep(1.5)
    swipe(540, 1900, 540, 500, 300)
    check("its icon is among the apps", look("Arise", 8))
    time.sleep(1)
    shoot("icon")
    key("KEYCODE_HOME")


def health():
    keep_log("the days after")
    for what, tag in (("crash", "data_app_crash"), ("crash of a library", "data_app_native_crash"), ("freeze", "data_app_anr")):
        # Kept over restarts, unlike the log.
        reports = [r for r in sh(f"dumpsys dropbox --print {tag}").split("=" * 40) if f"Process: {APP}" in r]
        check(f"no {what}", not reports, "\n".join(r.strip()[:1500] for r in reports[:3]))


STORIES = {
    "nights": (before, update, evening, first_night, second_night, health),
    "days": (before, update, pages, every_day, without_camera, new_phone, health),
}


def main():
    boot()
    say(f"Android {sh('getprop ro.build.version.release')}, {sh('getprop ro.product.cpu.abilist')}, storage {sh('getprop ro.crypto.type')}, {sh('wm size')}")
    # Neither the time nor the time zone may come from the emulator's network.
    sh("settings put global auto_time 0")
    sh("settings put global auto_time_zone 0")
    sh("cmd alarm set-timezone Asia/Kolkata")
    # The emulator is slow after a restart, and Android's own complaints about that would lie on top.
    sh("settings put global hide_error_dialogs 1")
    sh("settings put system time_12_24 12")
    sh("settings put system screen_off_timeout 600000")
    sh("logcat -G 8M")
    clock(EVENING)
    for part in STORIES[story]:
        try:
            part()
        except Exception as e:  # one broken part must not hide what the others find
            check(f"{part.__name__} runs to its end", False, f"{type(e).__name__}: {e}")
            shoot(f"stopped_in_{part.__name__}")
    print("\n".join(["", "=" * 60, f"{len(failures)} things went wrong"] + failures), flush=True)
    sys.exit(1 if failures else 0)


main()
