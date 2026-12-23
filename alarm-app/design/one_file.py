#!/usr/bin/env python3
"""Writes ARISE_FULL_PROJECT.md: the whole project as one text file for any AI app.

Run it from anywhere after a change:  python3 alarm-app/design/one_file.py
"""
import re
import subprocess
from pathlib import Path

APP = Path(__file__).resolve().parent.parent
ROOT = APP.parent
OUT = APP / "ARISE_FULL_PROJECT.md"

BRIEF = """\
# Arise: the complete project in one file

Everything written as text that is needed to rebuild the Android alarm app **Arise**
(package `com.amrit.jaago`, version 2). Give this file to any AI tool to go on with the
work. Each section below is one file. The heading is its path inside the `alarm-app/`
folder; the GitHub workflow at the end lies at the top of the repository.

## What to know first

- An Android alarm clock in Kotlin and Jetpack Compose (BOM 2024.01.00, Material 3 1.1.2,
  Kotlin 1.9.22, AGP 8.2.2, Gradle 8.5, JDK 17, minSdk 26, targetSdk 34). It has no
  permission to go online.
- **The idea: the time rises with the sun.** One painted Himalayan landscape fills the top
  of every screen, in the real light of the city the user picked. The next alarm stands in
  the sky as huge numerals, half behind the mountains. While it rings, every finished
  mission lifts the sun.
- **Alarms** are kept as JSON in device-protected SharedPreferences (`model/AlarmStore.kt`),
  so they can be read before the first unlock after a restart.
- **Ringing:** `AlarmManager.setAlarmClock` -> `AlarmReceiver` -> the foreground
  `AlarmService`, which works out the sound with `AudioTrack` (`ToneSynth.kt`,
  `AlarmPlayer.kt`) and opens `RingActivity` over the lock screen in three ways: directly
  (needs "Display over other apps"), with a full-screen notification, and with a heads-up
  notification. It tries again every few seconds.
- **After a restart:** `BootReceiver` listens to `LOCKED_BOOT_COMPLETED`. Until the first
  unlock each camera mission becomes three hard sums and an own photo becomes the painting.
- **Missions** (`model/Missions.kt`, up to five for each alarm): switch the light on, barcode or
  QR, photo spot, maths, typing, a quiz in the style of the UPSC Prelims, memory, the day's
  targets, steps, shakes, squats, find a thing. Each has a set-up sheet (`ui/edit/SetupSheet.kt`),
  can be tried in silence (`ui/edit/TryPage.kt`), and has a harder way out for a morning when it
  cannot be done (`ui/ring/RingSession.kt`). Every snooze adds a question.
- **The camera missions** use CameraX. Codes are read by ML Kit, things by EfficientDet-Lite0
  and places by MobileNetV3, both with TensorFlow Lite, all three on the phone (`vision/`).
- **The counters** of steps, shakes and squats (`body/Motion.kt`) work on the plain acceleration
  sensor. How they were tried on recordings of real people is in `design/README.md`.
- **The night check** (`check/`) looks for whatever could stop the next alarm when the
  phone is plugged in and about eight hours before the alarm.

## Rules of the design

- `ui/kit/Frame.kt` makes every phone 360 units wide, so measures in `dp` are parts of the
  design and not of the device.
- Sun marigold `#FFC062` with `#2A1803` on it, text `#F7F1E6`, ground `#0A1820`, done
  `#A5D6AE`, warning `#FF9477`. No glass cards, no shadows, no other accent.
- `ui/scene/Scene.kt` lays the sky, the numerals and the land over each other and blends
  the paintings by the light: 0 night, 1 first light, 2 before sunrise, 3 sunrise,
  4 morning, 5 day, 6 dusk.
- A switch that is on is a sun, one that is off is a moon. Time is set by sliding a sun
  along a ruler. Sheets are part of the page (`ui/kit/Sheet.kt`), never dialog windows.
- The app's words are plain English. The clock that everything reads is `model/Now.kt`.

## How to check a change

`gradle testDebugUnitTest` needs no phone. It tests the scheduler, restarts, snooze and every
mission, and photographs every screen on a make-believe phone into `app/build/shots`. Look at
the pictures before giving anyone an APK. `phone/try_it.py` installs the finished release APK
on an Android 15 emulator and lives with it: two nights (locked, asleep, snoozed, and
restarted before the first unlock), the days between (every page, a nap, the first start on a
new phone), and two mornings on which nine missions are done with a made-up lamp, hand and
camera.

## What comes next

1. Done: new look, new ringing screen, alarms that survive a restart, night check.
2. Done: nine new missions: light, quiz, memory, targets, steps, shake, squats, photo spot,
   find it.
3. Two-stage sound, voice and torch, a fuller good morning, "Still up?", wind-down sounds,
   bedside clock.
4. Sky calendar, five more landscapes, widgets, lock-screen card, skip or move one day.

## What is not in this file

Pictures, fonts, the signing key and the licence texts are only in the repository, at the
paths listed below.

- `app/jaago.keystore` signs every build (PKCS12, alias `jaago`, password
  `jaago-public-key`). Without it, make your own with `keytool -genkeypair -keystore
  jaago.keystore -storetype PKCS12 -alias jaago -keyalg RSA -keysize 2048 -validity 10000
  -storepass jaago-public-key -keypass jaago-public-key -dname "CN=Arise"`. A different
  key means the old app has to be uninstalled first.
- Fonts: Google Sans Flex and Tiro Devanagari Sanskrit, both SIL OFL 1.1, cut down to the
  characters in use.
- The paintings are rendered by the Python programs in `design/art/`.

## Known limits

- Android does not let an app block the home button. The alarm screen comes back instead.
- On Android 13 and later, an app that was not installed from a store must first be given
  "Allow restricted settings" on its App info page before "Display over other apps" can be
  switched on. The setup screen explains it.
"""

LANG = {".kt": "kotlin", ".kts": "kotlin", ".xml": "xml", ".md": "markdown", ".yml": "yaml",
        ".pro": "text", ".properties": "properties", ".py": "python"}
TEXT = set(LANG)


def tracked():
    names = subprocess.run(["git", "ls-files", "alarm-app"], cwd=ROOT, check=True, capture_output=True, text=True).stdout
    return [Path(n).relative_to("alarm-app") for n in names.splitlines()]


def order(p):
    s = p.as_posix()
    kinds = ["README.md", "settings.gradle.kts", "build.gradle.kts", "gradle.properties", "app/build.gradle.kts",
             "app/proguard-rules.pro", "app/src/main/AndroidManifest.xml"]
    if s in kinds:
        return (0, kinds.index(s), s)
    if s.startswith("app/src/main/java"):
        return (1, 0, s)
    if s.startswith("app/src/test"):
        return (2, 0, s)
    return (3, 0, s)


def small(xml):
    """An icon on one line."""
    xml = re.sub(r"<\?xml[^>]*\?>\s*|<!--.*?-->\s*", "", xml, flags=re.S)
    return re.sub(r">\s+<", "><", re.sub(r"\s+", " ", xml)).strip()


files = [p for p in tracked() if not p.as_posix().startswith("design/") and p.name != OUT.name]
icons = sorted(p for p in files if p.parent.name == "drawable" and p.suffix == ".xml")
text = sorted((p for p in files if p.suffix in TEXT and p not in icons), key=order)
other = [p for p in files if p not in icons and p not in text]

out = [BRIEF, "\n## Files that are only in the repository\n"]
out += [f"- `{p.as_posix()}` ({(APP / p).stat().st_size / 1024:.0f} KB)" for p in other]
out += ["\n## Files in this document\n"]
out += [f"- `{p.as_posix()}`" for p in text]
out += [f"- `app/src/main/res/drawable/` ({len(icons)} icons, one line each)", "- `.github/workflows/alarm-apk.yml`"]
for p in text:
    body = (APP / p).read_text().rstrip("\n")
    fence = "````" if "```" in body else "```"
    out += [f"\n---\n\n## `{p.as_posix()}`\n", f"{fence}{LANG[p.suffix]}\n{body}\n{fence}"]
out += ["\n---\n\n## `app/src/main/res/drawable/`\n", "```xml"]
out += [f"<!-- {p.name} -->\n{small((APP / p).read_text())}" for p in icons]
out += ["```"]
flow = ROOT / ".github/workflows/alarm-apk.yml"
out += ["\n---\n\n## `.github/workflows/alarm-apk.yml`\n", f"```yaml\n{flow.read_text().rstrip()}\n```"]
OUT.write_text("\n".join(out) + "\n")
print(f"{OUT.name}: {len(text)} files, {len(icons)} icons, {OUT.stat().st_size / 1024:.0f} KB")
