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


## Files that are only in the repository

- `app/jaago.keystore` (3 KB)
- `app/src/main/assets/licenses/GoogleSansFlex-OFL.txt` (4 KB)
- `app/src/main/assets/licenses/MaterialSymbols-Apache-2.0.txt` (11 KB)
- `app/src/main/assets/licenses/TiroDevanagariSanskrit-OFL.txt` (4 KB)
- `app/src/main/assets/models/places.tflite` (4021 KB)
- `app/src/main/assets/models/things.tflite` (4495 KB)
- `app/src/main/baseline-prof.txt` (0 KB)
- `app/src/main/res/drawable-nodpi/gha_land_civil.webp` (132 KB)
- `app/src/main/res/drawable-nodpi/gha_land_day.webp` (153 KB)
- `app/src/main/res/drawable-nodpi/gha_land_dusk.webp` (120 KB)
- `app/src/main/res/drawable-nodpi/gha_land_first.webp` (100 KB)
- `app/src/main/res/drawable-nodpi/gha_land_morning.webp` (153 KB)
- `app/src/main/res/drawable-nodpi/gha_land_night.webp` (118 KB)
- `app/src/main/res/drawable-nodpi/gha_land_sunrise.webp` (140 KB)
- `app/src/main/res/drawable-nodpi/gha_sky_civil.webp` (8 KB)
- `app/src/main/res/drawable-nodpi/gha_sky_day.webp` (8 KB)
- `app/src/main/res/drawable-nodpi/gha_sky_dusk.webp` (8 KB)
- `app/src/main/res/drawable-nodpi/gha_sky_first.webp` (9 KB)
- `app/src/main/res/drawable-nodpi/gha_sky_morning.webp` (8 KB)
- `app/src/main/res/drawable-nodpi/gha_sky_night.webp` (9 KB)
- `app/src/main/res/drawable-nodpi/gha_sky_sunrise.webp` (8 KB)
- `app/src/main/res/drawable-nodpi/han_land_civil.webp` (81 KB)
- `app/src/main/res/drawable-nodpi/han_land_day.webp` (192 KB)
- `app/src/main/res/drawable-nodpi/han_land_dusk.webp` (67 KB)
- `app/src/main/res/drawable-nodpi/han_land_first.webp` (58 KB)
- `app/src/main/res/drawable-nodpi/han_land_morning.webp` (170 KB)
- `app/src/main/res/drawable-nodpi/han_land_night.webp` (58 KB)
- `app/src/main/res/drawable-nodpi/han_land_sunrise.webp` (122 KB)
- `app/src/main/res/drawable-nodpi/han_sky_civil.webp` (22 KB)
- `app/src/main/res/drawable-nodpi/han_sky_day.webp` (33 KB)
- `app/src/main/res/drawable-nodpi/han_sky_dusk.webp` (21 KB)
- `app/src/main/res/drawable-nodpi/han_sky_first.webp` (19 KB)
- `app/src/main/res/drawable-nodpi/han_sky_morning.webp` (31 KB)
- `app/src/main/res/drawable-nodpi/han_sky_night.webp` (19 KB)
- `app/src/main/res/drawable-nodpi/han_sky_sunrise.webp` (28 KB)
- `app/src/main/res/drawable-nodpi/him_land_civil.webp` (120 KB)
- `app/src/main/res/drawable-nodpi/him_land_day.webp` (162 KB)
- `app/src/main/res/drawable-nodpi/him_land_dusk.webp` (121 KB)
- `app/src/main/res/drawable-nodpi/him_land_first.webp` (129 KB)
- `app/src/main/res/drawable-nodpi/him_land_morning.webp` (128 KB)
- `app/src/main/res/drawable-nodpi/him_land_night.webp` (169 KB)
- `app/src/main/res/drawable-nodpi/him_land_sunrise.webp` (116 KB)
- `app/src/main/res/drawable-nodpi/him_sky_civil.webp` (22 KB)
- `app/src/main/res/drawable-nodpi/him_sky_day.webp` (15 KB)
- `app/src/main/res/drawable-nodpi/him_sky_dusk.webp` (19 KB)
- `app/src/main/res/drawable-nodpi/him_sky_first.webp` (15 KB)
- `app/src/main/res/drawable-nodpi/him_sky_morning.webp` (28 KB)
- `app/src/main/res/drawable-nodpi/him_sky_night.webp` (5 KB)
- `app/src/main/res/drawable-nodpi/him_sky_sunrise.webp` (22 KB)
- `app/src/main/res/drawable-nodpi/kan_land_civil.webp` (108 KB)
- `app/src/main/res/drawable-nodpi/kan_land_day.webp` (101 KB)
- `app/src/main/res/drawable-nodpi/kan_land_dusk.webp` (101 KB)
- `app/src/main/res/drawable-nodpi/kan_land_first.webp` (98 KB)
- `app/src/main/res/drawable-nodpi/kan_land_morning.webp` (101 KB)
- `app/src/main/res/drawable-nodpi/kan_land_night.webp` (91 KB)
- `app/src/main/res/drawable-nodpi/kan_land_sunrise.webp` (106 KB)
- `app/src/main/res/drawable-nodpi/kan_sky_civil.webp` (12 KB)
- `app/src/main/res/drawable-nodpi/kan_sky_day.webp` (12 KB)
- `app/src/main/res/drawable-nodpi/kan_sky_dusk.webp` (11 KB)
- `app/src/main/res/drawable-nodpi/kan_sky_first.webp` (11 KB)
- `app/src/main/res/drawable-nodpi/kan_sky_morning.webp` (12 KB)
- `app/src/main/res/drawable-nodpi/kan_sky_night.webp` (9 KB)
- `app/src/main/res/drawable-nodpi/kan_sky_sunrise.webp` (12 KB)
- `app/src/main/res/drawable-nodpi/ran_land_civil.webp` (90 KB)
- `app/src/main/res/drawable-nodpi/ran_land_day.webp` (184 KB)
- `app/src/main/res/drawable-nodpi/ran_land_dusk.webp` (77 KB)
- `app/src/main/res/drawable-nodpi/ran_land_first.webp` (69 KB)
- `app/src/main/res/drawable-nodpi/ran_land_morning.webp` (172 KB)
- `app/src/main/res/drawable-nodpi/ran_land_night.webp` (66 KB)
- `app/src/main/res/drawable-nodpi/ran_land_sunrise.webp` (130 KB)
- `app/src/main/res/drawable-nodpi/ran_sky_civil.webp` (12 KB)
- `app/src/main/res/drawable-nodpi/ran_sky_day.webp` (15 KB)
- `app/src/main/res/drawable-nodpi/ran_sky_dusk.webp` (11 KB)
- `app/src/main/res/drawable-nodpi/ran_sky_first.webp` (10 KB)
- `app/src/main/res/drawable-nodpi/ran_sky_morning.webp` (14 KB)
- `app/src/main/res/drawable-nodpi/ran_sky_night.webp` (10 KB)
- `app/src/main/res/drawable-nodpi/ran_sky_sunrise.webp` (13 KB)
- `app/src/main/res/drawable-nodpi/thr_land_civil.webp` (98 KB)
- `app/src/main/res/drawable-nodpi/thr_land_day.webp` (98 KB)
- `app/src/main/res/drawable-nodpi/thr_land_dusk.webp` (98 KB)
- `app/src/main/res/drawable-nodpi/thr_land_first.webp` (69 KB)
- `app/src/main/res/drawable-nodpi/thr_land_morning.webp` (98 KB)
- `app/src/main/res/drawable-nodpi/thr_land_night.webp` (91 KB)
- `app/src/main/res/drawable-nodpi/thr_land_sunrise.webp` (101 KB)
- `app/src/main/res/drawable-nodpi/thr_sky_civil.webp` (7 KB)
- `app/src/main/res/drawable-nodpi/thr_sky_day.webp` (7 KB)
- `app/src/main/res/drawable-nodpi/thr_sky_dusk.webp` (8 KB)
- `app/src/main/res/drawable-nodpi/thr_sky_first.webp` (9 KB)
- `app/src/main/res/drawable-nodpi/thr_sky_morning.webp` (7 KB)
- `app/src/main/res/drawable-nodpi/thr_sky_night.webp` (9 KB)
- `app/src/main/res/drawable-nodpi/thr_sky_sunrise.webp` (8 KB)
- `app/src/main/res/font/arise_num.ttf` (36 KB)
- `app/src/main/res/font/arise_sanskrit.ttf` (9 KB)
- `app/src/main/res/font/arise_text.ttf` (183 KB)
- `app/src/main/res/raw/questions.txt` (42 KB)
- `phone/cup.jpg` (38 KB)

## Files in this document

- `README.md`
- `settings.gradle.kts`
- `build.gradle.kts`
- `gradle.properties`
- `app/build.gradle.kts`
- `app/proguard-rules.pro`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/amrit/jaago/JaagoApp.kt`
- `app/src/main/java/com/amrit/jaago/MainActivity.kt`
- `app/src/main/java/com/amrit/jaago/alarm/AlarmNotifications.kt`
- `app/src/main/java/com/amrit/jaago/alarm/AlarmPlayer.kt`
- `app/src/main/java/com/amrit/jaago/alarm/AlarmReceiver.kt`
- `app/src/main/java/com/amrit/jaago/alarm/AlarmScheduler.kt`
- `app/src/main/java/com/amrit/jaago/alarm/AlarmService.kt`
- `app/src/main/java/com/amrit/jaago/alarm/AmbientPlayer.kt`
- `app/src/main/java/com/amrit/jaago/alarm/AmbientSynth.kt`
- `app/src/main/java/com/amrit/jaago/alarm/BootReceiver.kt`
- `app/src/main/java/com/amrit/jaago/alarm/GentleSynth.kt`
- `app/src/main/java/com/amrit/jaago/alarm/ToneSynth.kt`
- `app/src/main/java/com/amrit/jaago/body/Motion.kt`
- `app/src/main/java/com/amrit/jaago/body/Senses.kt`
- `app/src/main/java/com/amrit/jaago/challenge/MathChallenge.kt`
- `app/src/main/java/com/amrit/jaago/challenge/TypingChallenge.kt`
- `app/src/main/java/com/amrit/jaago/check/NightCheck.kt`
- `app/src/main/java/com/amrit/jaago/check/ReadyCheck.kt`
- `app/src/main/java/com/amrit/jaago/model/Alarm.kt`
- `app/src/main/java/com/amrit/jaago/model/AlarmStore.kt`
- `app/src/main/java/com/amrit/jaago/model/Missions.kt`
- `app/src/main/java/com/amrit/jaago/model/Now.kt`
- `app/src/main/java/com/amrit/jaago/model/Targets.kt`
- `app/src/main/java/com/amrit/jaago/quiz/QuizBank.kt`
- `app/src/main/java/com/amrit/jaago/quiz/QuizLog.kt`
- `app/src/main/java/com/amrit/jaago/sky/Light.kt`
- `app/src/main/java/com/amrit/jaago/sky/Places.kt`
- `app/src/main/java/com/amrit/jaago/sky/SunTimes.kt`
- `app/src/main/java/com/amrit/jaago/ui/App.kt`
- `app/src/main/java/com/amrit/jaago/ui/Common.kt`
- `app/src/main/java/com/amrit/jaago/ui/Permissions.kt`
- `app/src/main/java/com/amrit/jaago/ui/QuickAlarms.kt`
- `app/src/main/java/com/amrit/jaago/ui/SystemBars.kt`
- `app/src/main/java/com/amrit/jaago/ui/WakeStats.kt`
- `app/src/main/java/com/amrit/jaago/ui/edit/EditPage.kt`
- `app/src/main/java/com/amrit/jaago/ui/edit/EditSheets.kt`
- `app/src/main/java/com/amrit/jaago/ui/edit/MissionsPage.kt`
- `app/src/main/java/com/amrit/jaago/ui/edit/ScanPage.kt`
- `app/src/main/java/com/amrit/jaago/ui/edit/SetupSheet.kt`
- `app/src/main/java/com/amrit/jaago/ui/edit/SpotPage.kt`
- `app/src/main/java/com/amrit/jaago/ui/edit/Tiles.kt`
- `app/src/main/java/com/amrit/jaago/ui/edit/TryPage.kt`
- `app/src/main/java/com/amrit/jaago/ui/home/BedsideClock.kt`
- `app/src/main/java/com/amrit/jaago/ui/home/HomePage.kt`
- `app/src/main/java/com/amrit/jaago/ui/home/SleepPage.kt`
- `app/src/main/java/com/amrit/jaago/ui/home/TargetList.kt`
- `app/src/main/java/com/amrit/jaago/ui/kit/Controls.kt`
- `app/src/main/java/com/amrit/jaago/ui/kit/Fades.kt`
- `app/src/main/java/com/amrit/jaago/ui/kit/Frame.kt`
- `app/src/main/java/com/amrit/jaago/ui/kit/Hue.kt`
- `app/src/main/java/com/amrit/jaago/ui/kit/OneLine.kt`
- `app/src/main/java/com/amrit/jaago/ui/kit/Pad.kt`
- `app/src/main/java/com/amrit/jaago/ui/kit/Ruler.kt`
- `app/src/main/java/com/amrit/jaago/ui/kit/Say.kt`
- `app/src/main/java/com/amrit/jaago/ui/kit/Sheet.kt`
- `app/src/main/java/com/amrit/jaago/ui/kit/Touch.kt`
- `app/src/main/java/com/amrit/jaago/ui/kit/Type.kt`
- `app/src/main/java/com/amrit/jaago/ui/mornings/DawnsPage.kt`
- `app/src/main/java/com/amrit/jaago/ui/mornings/MorningsPage.kt`
- `app/src/main/java/com/amrit/jaago/ui/ready/ReadyPage.kt`
- `app/src/main/java/com/amrit/jaago/ui/ready/SetupPage.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/FindStep.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/LightStep.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/MathsStep.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/MemoryStep.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/MissionStep.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/MoveStep.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/Pretend.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/QuizStep.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/RingActivity.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/RingFlow.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/RingSession.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/ScanStep.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/SpotStep.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/SunGauge.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/SunPull.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/TargetsStep.kt`
- `app/src/main/java/com/amrit/jaago/ui/ring/TypeStep.kt`
- `app/src/main/java/com/amrit/jaago/ui/scan/Eyes.kt`
- `app/src/main/java/com/amrit/jaago/ui/scan/Lens.kt`
- `app/src/main/java/com/amrit/jaago/ui/scan/LiveCamera.kt`
- `app/src/main/java/com/amrit/jaago/ui/scan/ScanView.kt`
- `app/src/main/java/com/amrit/jaago/ui/scan/Spots.kt`
- `app/src/main/java/com/amrit/jaago/ui/scene/Dawn.kt`
- `app/src/main/java/com/amrit/jaago/ui/scene/Numerals.kt`
- `app/src/main/java/com/amrit/jaago/ui/scene/Paintings.kt`
- `app/src/main/java/com/amrit/jaago/ui/scene/Phases.kt`
- `app/src/main/java/com/amrit/jaago/ui/scene/Photos.kt`
- `app/src/main/java/com/amrit/jaago/ui/scene/Scene.kt`
- `app/src/main/java/com/amrit/jaago/ui/scene/Thumb.kt`
- `app/src/main/java/com/amrit/jaago/ui/settings/PassagesPage.kt`
- `app/src/main/java/com/amrit/jaago/ui/settings/SettingsPage.kt`
- `app/src/main/java/com/amrit/jaago/vision/Net.kt`
- `app/src/main/java/com/amrit/jaago/vision/PlaceReader.kt`
- `app/src/main/java/com/amrit/jaago/vision/Squares.kt`
- `app/src/main/java/com/amrit/jaago/vision/ThingReader.kt`
- `app/src/main/java/com/amrit/jaago/widget/NextAlarmWidget.kt`
- `app/src/test/java/com/amrit/jaago/AlarmTest.kt`
- `app/src/test/java/com/amrit/jaago/BodyTest.kt`
- `app/src/test/java/com/amrit/jaago/EyeTest.kt`
- `app/src/test/java/com/amrit/jaago/Honest.kt`
- `app/src/test/java/com/amrit/jaago/LogicTest.kt`
- `app/src/test/java/com/amrit/jaago/MissionTest.kt`
- `app/src/test/java/com/amrit/jaago/OpenTest.kt`
- `app/src/test/java/com/amrit/jaago/Phone.kt`
- `app/src/test/java/com/amrit/jaago/Pictures.kt`
- `app/src/test/java/com/amrit/jaago/QuizTest.kt`
- `app/src/test/java/com/amrit/jaago/Studio.kt`
- `app/src/test/java/com/amrit/jaago/Views.kt`
- `app/src/test/java/com/amrit/jaago/WalkTest.kt`
- `app/src/test/resources/robolectric.properties`
- `app/src/main/res/layout/widget_next_alarm.xml`
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`
- `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`
- `app/src/main/res/values-v31/themes.xml`
- `app/src/main/res/values/colors.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/themes.xml`
- `app/src/main/res/xml/backup_rules.xml`
- `app/src/main/res/xml/data_extraction_rules.xml`
- `app/src/main/res/xml/widget_next_alarm.xml`
- `phone/make_poster.py`
- `phone/try_it.py`
- `app/src/main/res/drawable/` (79 icons, one line each)
- `.github/workflows/alarm-apk.yml`

---

## `README.md`

```markdown
# Arise: an alarm clock you have to earn

A standalone Android app (in this folder, independent of the VideoHub project at the
repository root). It rings loudly and does not stop until you have done something that
needs a working brain and, if you want, a walk to another room.

*Uttiṣṭhata jāgrata*: arise, awake (Katha Upanishad 1.3.14).

The app id is still `com.amrit.jaago`, so a build installs over the earlier "Jaago"
versions as an update and keeps the alarms.

## The idea of version 2

**The time rises with the sun.** Every screen stands in one painted Himalayan landscape
whose light is the real light of your city. The next alarm stands in the sky as huge
numerals, half behind the mountains. When it rings it is dark; you pull the sun up, and
every mission you finish brings more light, until it is quiet and morning.

What the design was meant to be, with the pictures that were approved, is in
[`design/`](design/README.md).

| Screen | What it does |
|---|---|
| Wake | The next alarm in the sky, how long until then, whether it is ready to ring, and your other alarms. The switch is a sun when on and a moon when off. |
| Set alarm | Slide the sun along the ruler. The sky shows how light it will be at that time. Tap the numerals to type instead. |
| How will you wake? | Twelve missions. Set one up, try it in silence, and drag them into order. |
| Ready | The evening check: lock screen, exact alarms, volume, battery, Do Not Disturb, restart. |
| Mornings | A calendar coloured like the sky you got up under, your streak, and how close to the alarm you get up. |
| Settings | City for the sunrise, your name, night check, phone setup, a ten-second test, your own paragraphs. |

## Missions

Up to five for each alarm, in any order.

| Mission | What it does |
|---|---|
| **Light on** | Reach the switch. The phone feels the room get brighter, and a sun fills with it. How bright it has to be follows your own lamp. In a power cut, or when the room was bright all along, twenty squats take its place. |
| **Barcode** | Scan any barcode or QR code while setting the alarm. Only that exact code stops it. Keep the thing in the bathroom or kitchen and you are out of bed before you are awake. |
| **Photo spot** | Take a picture of a place far from your bed, such as the washbasin or the stove. In the morning you have to stand there again: the phone compares what its camera sees with your picture. |
| **Maths** | Easy, medium or hard, and as many in a row as you choose. Medium and hard use what turns up in competitive papers: percentages, averages, ratios, simple interest, series. A wrong answer costs three seconds and brings a new question, so thinking is faster than guessing. |
| **Type it out** | One long sentence, or a dense paragraph. No pasting, no autocorrect, every letter is checked. The built-in passages are polity, economy and geography; you can add your own notes. |
| **Quiz** | 252 questions in the style of the Prelims: polity, history, geography and economy, whichever you tick. A wrong answer shows the right one and why, costs five seconds, and the question comes back the next morning, and once more three days after you got it right. |
| **Memory** | Some tiles light up and go dark. Tap the same ones. Three sizes of board. |
| **Targets** | Write down one to three things to do today. They stand on the morning page and on Wake all day, to be ticked off. |
| **Steps** | Walk 20 to 200 steps with the phone in your hand. |
| **Shake** | Shake the phone 20 to 200 times, there and back. |
| **Squats** | 5 to 50, with the phone held in front of you. |
| **Find it** | The camera recognises sixteen things. You tick what is outside your bedroom, and in the morning the app names one of them. |

Every snooze adds one question.

**There is always a way out, and it is never the short one.** What the camera cannot find
within three minutes turns into five hard sums and a very hard paragraph, and at once if the
camera does not open. If the phone does not count your steps or squats, five hard sums do.

Everything is worked out on the phone. The two networks that recognise things and places are
in the APK, and no picture leaves the phone.

## The sound

Nothing is played from a file. Every tone is worked out sample by sample while it rings:
dissonant screech, rising siren, pulse stab, klaxon, air horn, or the phone's own alarm
tone. The alarm volume is set to what you chose and put back afterwards, and the volume
keys do nothing while it rings. It gets quieter while you work on a mission and comes
back at full after 25 idle seconds (75 while you look for a code).

## How it reaches you

Android stops apps from opening screens in the background, and phone makers add their own
blocks. Three ways are used at once and tried again every few seconds: opening the screen
directly (needs *Display over other apps*), the full-screen notification, and a
notification with a *Solve to stop* button.

**After a restart it rings before the phone is unlocked.** The alarms are kept in
device-protected storage and set again as soon as the phone is up. Until the first unlock
the camera and your own pictures cannot be used, so each camera mission becomes three hard
sums. An alarm that came while the phone was off rings when it is switched on, if that is
within an hour.

**The night check** looks at the phone when it is plugged in, and again about eight hours
before the alarm. It only speaks up when something would stop the alarm.

## Privacy

No account, no adverts, and no permission to go online. The sunrise is worked out on the
phone from the city you pick; the app never asks for your location.

## Getting the APK

1. Push to `main` or to a `ccr-*` branch, or run **Build Arise APK** by hand in the
   repository's **Actions** tab.
2. Open the finished run and download **Arise-APK**.
3. Unzip it, copy `Arise.apk` to the phone and tap it.

Every build is signed with the same key (`app/jaago.keystore`), so a new APK installs over
the old one. That key is in this public repository on purpose, so builds need no setup.
The consequence: anyone could sign an APK that your phone would accept as an update. Only
install APKs built from this repository.

## Checks and pictures

    cd alarm-app
    gradle assembleRelease      # needs JDK 17 and the Android SDK, platform 34
    gradle testDebugUnitTest    # no phone needed

The tests cover the scheduler, the move from the old storage, restarts, snooze, the night
check, and every mission from its first word to the quiet morning, done with a made-up hand,
lamp and camera. They also open every screen on a make-believe phone and photograph it into
`app/build/shots`. Look at those pictures before an APK is handed over. In GitHub
Actions they are the **Arise-screens** download.

`phone/try_it.py` then takes the finished APK to an Android 15 emulator. It has three
stories, and GitHub Actions runs all of them for every push. The first two install it over the
version from before the redesign, the third over the one that was handed over last:

- `nights`: ringing on a locked and sleeping phone, a snooze, a sum, a typed paragraph, a real
  barcode in front of the camera, and a restart that nobody unlocks.
- `days`: every page once, a new alarm, the ten-second test, a nap, a morning on which the
  camera was never allowed, and the first start on a phone that has never seen the app.
- `missions`: an alarm of the last version is still there after the update. Ten missions are
  put on it by hand and done on two mornings above the lock screen. The emulator's room gets
  bright, it is shaken, walked with and taken through squats, and its camera sees a cup and a
  place it knows.

How the counters and the camera were tried on recordings of real people and pictures of real
rooms is in [`design/`](design/README.md#how-the-missions-were-tried).

What no test here can tell: how loud a real speaker is, how one maker's phone treats apps in
the background, and how your own steps feel to your own phone. **Try it** on a mission's page
answers the last one in the evening. The rest needs a night with the phone itself.

## Where things are

| Folder in `app/src/main/java/com/amrit/jaago` | |
|---|---|
| `model/` | Alarms, missions, the wake-up log, storage |
| `alarm/` | Scheduler, receivers, the ringing service, the sound |
| `check/` | What could stop tomorrow's alarm, and the evening check |
| `sky/` | Sunrise, cities, and the light at any minute |
| `challenge/` | Sums and paragraphs |
| `quiz/` | The questions (in `res/raw/questions.txt`) and what comes back when |
| `body/` | The light sensor, and the counters of steps, shakes and squats |
| `vision/` | Recognising things and places. Its two networks are in `assets/models` |
| `ui/scene/` | The landscape, the numerals, the light |
| `ui/kit/` | Type, colours, switches, sheets, the ruler |
| `ui/home` `edit` `ready` `mornings` `settings` `scan` | The pages |
| `ui/ring/` | From the first noise to the quiet morning |
```

---

## `settings.gradle.kts`

```kotlin
// Google's copy of Maven Central comes first: the original turns build machines away
// when too many of them ask at once.
pluginManagement {
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}

rootProject.name = "JaagoAlarm"
include(":app")
```

---

## `build.gradle.kts`

```kotlin
plugins {
    id("com.android.application") version "8.2.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
}
```

---

## `gradle.properties`

```properties
org.gradle.jvmargs=-Xmx2560m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.nonTransitiveRClass=true
kotlin.code.style=official
org.gradle.parallel=true
org.gradle.caching=true
```

---

## `app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.amrit.jaago"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.amrit.jaago"
        minSdk = 26
        targetSdk = 34
        // Rises with every CI build, so Android always treats a new APK as an update.
        val runNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0
        versionCode = 100 + runNumber
        versionName = "2.0.$runNumber"
        vectorDrawables { useSupportLibrary = true }
    }

    // One permanent key for every build. Without it each CI machine invents a
    // random debug key, and Android refuses to install an update signed by a
    // different key ("App not installed"). The repo is public, so this key is
    // public too: only ever install Jaago APKs built from this repository.
    signingConfigs {
        create("jaago") {
            storeFile = file("jaago.keystore")
            storeType = "pkcs12"
            storePassword = "jaago-public-key"
            keyAlias = "jaago"
            keyPassword = "jaago-public-key"
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("jaago")
        }
        // The one that is handed over. Compose stutters in a debug build, and without
        // the unused parts of the libraries the file is much smaller.
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("jaago")
            // Phones have one of these two; the others are for emulators and old tablets.
            ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs = freeCompilerArgs + listOf(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi",
            "-opt-in=androidx.camera.core.ExperimentalGetImage"
        )
    }

    buildFeatures {
        compose = true
    }

    // The networks are read straight out of the installed app, which needs them uncompressed.
    androidResources {
        noCompress += "tflite"
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.maxHeapSize = "2g"
                it.maxParallelForks = 3
                // Screens of one class must not wait for what another class left behind.
                it.setForkEvery(1L)
                it.systemProperty("robolectric.dependency.repo.id", "google-copy")
                it.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2")
                // Where the photographs of the screens go.
                it.systemProperty("arise.shots", layout.buildDirectory.dir("shots").get().asFile.path)
                it.testLogging { exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
            }
        }
    }

    packaging {
        resources {
            excludes.add("/META-INF/{AL2.0,LGPL2.1}")
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    implementation(platform("androidx.compose:compose-bom:2024.01.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    // Camera preview + offline barcode/QR recognition
    val cameraX = "1.3.1"
    implementation("androidx.camera:camera-core:$cameraX")
    implementation("androidx.camera:camera-camera2:$cameraX")
    implementation("androidx.camera:camera-lifecycle:$cameraX")
    implementation("androidx.camera:camera-view:$cameraX")
    implementation("com.google.mlkit:barcode-scanning:17.2.0")

    // Runs the two small networks that know things and places, on the phone itself
    implementation("org.tensorflow:tensorflow-lite:2.16.1")

    testImplementation(platform("androidx.compose:compose-bom:2024.01.00"))
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core-ktx:1.5.0")
    testImplementation("androidx.test.ext:junit-ktx:1.1.5")
    testImplementation("androidx.compose.ui:ui-test-junit4")
}
```

---

## `app/proguard-rules.pro`

```text
# The project is public, so nothing is renamed: a crash report stays readable.
-dontobfuscate
-keepattributes SourceFile,LineNumberTable

# The barcode scanner. Its parts are looked up by name, and its fields are read
# and filled from C++, which the shrinker cannot see.
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_barcode.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_barcode_bundled.** { *; }
-keep class com.google.android.libraries.barhopper.** { *; }
-keep class com.google.photos.vision.barhopper.** { *; }
-keep class * implements com.google.firebase.components.ComponentRegistrar { *; }

# The runtime for the two small networks. Its C++ side reads fields and makes
# objects of these classes by name.
-keep class org.tensorflow.lite.** { *; }
-dontwarn org.tensorflow.lite.**
```

---

## `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- Fire at an exact minute even in Doze. USE_EXACT_ALARM is auto-granted
         to genuine alarm-clock apps on API 33+; SCHEDULE_EXACT_ALARM covers 31-32. -->
    <uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
    <uses-permission android:name="android.permission.USE_EXACT_ALARM" />

    <!-- Show the ring screen over the lock screen -->
    <uses-permission android:name="android.permission.USE_FULL_SCREEN_INTENT" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <!-- Keep ringing while the phone is asleep -->
    <uses-permission android:name="android.permission.WAKE_LOCK" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />
    <uses-permission android:name="android.permission.VIBRATE" />
    <uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />

    <!-- Re-arm every alarm after a reboot -->
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />

    <!-- Ask to be left out of battery optimisation so alarms are never delayed -->
    <uses-permission android:name="android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" />

    <!-- "Display over other apps". Android only lets a background service open
         the alarm screen when the user has granted this. It is what makes the
         alarm jump onto the screen by itself, the way Alarmy does. -->
    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />

    <!-- Barcode / QR challenge -->
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-feature android:name="android.hardware.camera.any" android:required="false" />

    <!-- The barcode library brings these along to send usage statistics to its
         maker. Arise never goes online: without them Android itself refuses every
         connection the app could try to make. -->
    <uses-permission android:name="android.permission.INTERNET" tools:node="remove" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" tools:node="remove" />

    <queries>
        <package android:name="com.miui.securitycenter" />
        <package android:name="com.coloros.safecenter" />
        <package android:name="com.oplus.safecenter" />
        <package android:name="com.oppo.safe" />
        <package android:name="com.vivo.permissionmanager" />
        <package android:name="com.iqoo.secure" />
        <package android:name="com.huawei.systemmanager" />
        <package android:name="com.oneplus.security" />
        <package android:name="com.asus.mobilemanager" />
        <package android:name="com.samsung.android.lool" />
    </queries>

    <application
        android:name=".JaagoApp"
        android:allowBackup="false"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Jaago"
        tools:targetApi="34">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:launchMode="singleTop"
            android:screenOrientation="portrait"
            android:configChanges="uiMode|fontScale|density|locale|layoutDirection|screenSize|smallestScreenSize|screenLayout|orientation|keyboard|keyboardHidden|navigation"
            android:theme="@style/Theme.Jaago"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
            <!-- Lets the system clock widget / "set alarm" voice action open this app -->
            <intent-filter>
                <action android:name="android.intent.action.SHOW_ALARMS" />
                <category android:name="android.intent.category.DEFAULT" />
            </intent-filter>
        </activity>

        <!-- The screen you have to beat to make the noise stop. -->
        <activity
            android:name=".ui.ring.RingActivity"
            android:exported="false"
            android:launchMode="singleInstance"
            android:taskAffinity=""
            android:excludeFromRecents="true"
            android:showWhenLocked="true"
            android:turnScreenOn="true"
            android:screenOrientation="portrait"
            android:configChanges="uiMode|fontScale|density|locale|layoutDirection|screenSize|smallestScreenSize|screenLayout|orientation|keyboard|keyboardHidden|navigation"
            android:directBootAware="true"
            android:theme="@style/Theme.Jaago.Ring"
            android:windowSoftInputMode="adjustResize" />

        <service
            android:name=".alarm.AlarmService"
            android:enabled="true"
            android:exported="false"
            android:directBootAware="true"
            android:foregroundServiceType="mediaPlayback" />

        <!-- directBootAware: these work after a restart, before the first unlock. -->
        <receiver
            android:name=".alarm.AlarmReceiver"
            android:enabled="true"
            android:exported="false"
            android:directBootAware="true" />

        <receiver
            android:name=".check.NightCheckReceiver"
            android:exported="false"
            android:directBootAware="true" />

        <service
            android:name=".check.NightCheckJob"
            android:exported="false"
            android:directBootAware="true"
            android:permission="android.permission.BIND_JOB_SERVICE" />

        <!-- The barcode library's statistics uploader. Switched off, see above. -->
        <service
            android:name="com.google.android.datatransport.runtime.backends.TransportBackendDiscovery"
            tools:node="remove" />
        <service
            android:name="com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService"
            tools:node="remove" />
        <receiver
            android:name="com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver"
            tools:node="remove" />

        <receiver
            android:name=".alarm.BootReceiver"
            android:enabled="true"
            android:exported="true"
            android:directBootAware="true">
            <intent-filter>
                <action android:name="android.intent.action.LOCKED_BOOT_COMPLETED" />
                <action android:name="android.intent.action.BOOT_COMPLETED" />
                <action android:name="android.intent.action.MY_PACKAGE_REPLACED" />
                <action android:name="android.intent.action.TIME_SET" />
                <action android:name="android.intent.action.TIMEZONE_CHANGED" />
            </intent-filter>
        </receiver>

        <receiver
            android:name=".widget.NextAlarmWidget"
            android:exported="false"
            android:label="@string/widget_next_name">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
            </intent-filter>
            <meta-data
                android:name="android.appwidget.provider"
                android:resource="@xml/widget_next_alarm" />
        </receiver>

    </application>

</manifest>
```

---

## `app/src/main/java/com/amrit/jaago/JaagoApp.kt`

```kotlin
package com.amrit.jaago

import android.app.Application
import com.amrit.jaago.alarm.AlarmNotifications
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.AlarmStore

class JaagoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Runs before any activity, service or receiver in this process, and also
        // before the first unlock after a restart, so nothing here may touch the
        // ordinary, credential-protected storage.
        AlarmStore.init(this)
        AlarmNotifications.createChannels(this)
        // Cheap insurance: if anything ever cleared the system alarm table, put it back.
        AlarmScheduler.rescheduleAll(this)
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/MainActivity.kt`

```kotlin
package com.amrit.jaago

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.ViewModel
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.ui.App
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.SoundPreview
import com.amrit.jaago.ui.kit.Frame
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.rememberStill

class MainActivity : ComponentActivity() {

    /** Keeps the page and a half-made alarm when Android rebuilds the window. */
    class Keeper : ViewModel() {
        var app: AppState? = null
    }

    private val keeper: Keeper by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        AlarmStore.init(this)

        val app = keeper.app ?: AppState(Screen.HOME).also {
            keeper.app = it
            if (!AlarmStore.welcomed && !Perms.read(this).criticalOk) it.open(Screen.SETUP)
            follow(intent, it)
        }
        setContent {
            Frame {
                CompositionLocalProvider(LocalStill provides rememberStill()) { App(app) }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        keeper.app?.let { follow(intent, it) }
    }

    /** The night check opens its own page. */
    private fun follow(intent: Intent?, app: AppState) {
        if (intent?.getStringExtra(EXTRA_PAGE) != PAGE_READY) return
        intent.removeExtra(EXTRA_PAGE)
        if (app.screen != Screen.EDIT) app.open(Screen.READY)
    }

    override fun onStop() {
        super.onStop()
        SoundPreview.stop()
    }

    companion object {
        const val EXTRA_PAGE = "com.amrit.jaago.extra.PAGE"
        const val PAGE_READY = "ready"
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/alarm/AlarmNotifications.kt`

```kotlin
package com.amrit.jaago.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.amrit.jaago.MainActivity
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm

object AlarmNotifications {

    /**
     * A new channel id. Channel settings are frozen the first time a channel is
     * created, and the first version of the app shipped a ringing notification
     * that suppressed its own full screen intent. Starting a fresh channel makes
     * sure every phone gets the high-importance, lock-screen-visible settings.
     */
    const val CHANNEL_ALARM = "jaago_alarm_v2"
    const val CHANNEL_INFO = "jaago_info"
    private const val OLD_CHANNEL_RING = "jaago_ring"

    const val CHANNEL_CHECK = "arise_night_check"

    const val NOTIF_RING = 1001
    const val NOTIF_MISSED = 1002
    const val NOTIF_CHECK = 1003

    const val SUN_COLOUR = 0xFFFFC062.toInt()

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        runCatching { nm.deleteNotificationChannel(OLD_CHANNEL_RING) }

        // No sound and no vibration on the channel itself: AlarmPlayer makes the
        // noise on the alarm stream. The notification is NOT marked silent,
        // because a silent notification is not allowed to launch its full screen
        // intent or to pop up as a banner.
        val alarm = NotificationChannel(
            CHANNEL_ALARM,
            context.getString(R.string.channel_ring_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_ring_desc)
            setSound(null, null)
            enableVibration(false)
            enableLights(true)
            setBypassDnd(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setShowBadge(false)
        }

        val info = NotificationChannel(
            CHANNEL_INFO,
            context.getString(R.string.channel_info_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.channel_info_desc)
            setSound(null, null)
        }

        // Speaks up in the evening, and only when something would stop the alarm.
        val check = NotificationChannel(
            CHANNEL_CHECK,
            context.getString(R.string.channel_check_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_check_desc)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        nm.createNotificationChannel(alarm)
        nm.createNotificationChannel(info)
        nm.createNotificationChannel(check)
    }

    private fun open(context: Context, page: String?, code: Int): PendingIntent = PendingIntent.getActivity(
        context,
        code,
        Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(MainActivity.EXTRA_PAGE, page),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun missed(context: Context, alarm: Alarm, why: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notice = NotificationCompat.Builder(context, CHANNEL_INFO)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setColor(SUN_COLOUR)
            .setContentTitle("Missed alarm: ${alarm.clockFull(is24(context))}")
            .setContentText(why)
            .setContentIntent(open(context, null, 61))
            .setAutoCancel(true)
            .build()
        runCatching { nm.notify(NOTIF_MISSED, notice) }
    }

    fun warnTonight(context: Context, title: String, text: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notice = NotificationCompat.Builder(context, CHANNEL_CHECK)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setColor(SUN_COLOUR)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(open(context, MainActivity.PAGE_READY, 62))
            .setAutoCancel(true)
            .build()
        runCatching { nm.notify(NOTIF_CHECK, notice) }
    }

    fun clearWarning(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching { nm.cancel(NOTIF_CHECK) }
    }

    fun is24(context: Context): Boolean =
        runCatching { android.text.format.DateFormat.is24HourFormat(context) }.getOrDefault(false)
}
```

---

## `app/src/main/java/com/amrit/jaago/alarm/AlarmPlayer.kt`

```kotlin
package com.amrit.jaago.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.util.Log
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.GentleSound
import com.amrit.jaago.model.SoundProfile

/**
 * Owns the noise and the buzzing. Created and destroyed by AlarmService, and also
 * used by the editor to preview a tone.
 */
class AlarmPlayer(private val context: Context) {

    private val rampHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private var track: AudioTrack? = null
    private var renderThread: Thread? = null
    private var mediaPlayer: MediaPlayer? = null
    @Volatile private var running = false

    private var previousAlarmVolume: Int? = null
    private var targetVolume: Int? = null
    @Volatile private var level = 1f

    @Volatile private var inGentlePhase = false
    private var escalateTask: Runnable? = null
    private var torchOn = false

    /**
     * [volumePercent] sets the alarm stream for the duration of the ring and is
     * restored afterwards; null leaves the phone's volume alone (used by previews).
     */
    fun start(
        profile: SoundProfile,
        volumePercent: Int?,
        vibrate: Boolean,
        extraLoud: Boolean,
        rampSeconds: Int = 0
    ) {
        stop()
        running = true
        synthIsFallback = false
        level = 1f
        inGentlePhase = false
        if (volumePercent != null) {
            setAlarmVolume(volumePercent)
            takeFocus()
        }
        if (profile == SoundProfile.SYSTEM) startRingtone(rampSeconds) else startSynth(profile, extraLoud, rampSeconds)
        buzzes = vibrate
        buzzing = false
        setStill(false)
    }

    fun start(alarm: Alarm) {
        if (alarm.gentleFirst) {
            startGentle(alarm)
        } else {
            start(alarm.sound, alarm.volumePercent, alarm.vibrate, alarm.extraLoud, alarm.rampSeconds)
        }
        if (alarm.flashTorch) startTorch()
        if (alarm.speakTime) speakTime(alarm)
    }

    private fun startGentle(alarm: Alarm) {
        stop()
        running = true
        synthIsFallback = false
        inGentlePhase = true
        level = 1f
        setAlarmVolume((alarm.volumePercent * 0.5f).toInt().coerceAtLeast(20))
        takeFocus()
        startGentleSynth(alarm.gentleSound)
        buzzes = false
        buzzing = false
        val task = Runnable { escalateToSiren(alarm) }
        escalateTask = task
        rampHandler.postDelayed(task, GENTLE_DURATION_MS)
    }

    private fun escalateToSiren(alarm: Alarm) {
        if (!running) return
        inGentlePhase = false
        renderThread?.let { running = false; it.join(400); running = true }
        track?.let { t -> runCatching { if (t.state == AudioTrack.STATE_INITIALIZED) t.stop() }; runCatching { t.release() } }
        track = null
        setAlarmVolume(alarm.volumePercent)
        val profile = if (alarm.sound == SoundProfile.SYSTEM) SoundProfile.DEEP else alarm.sound
        startSynth(profile, alarm.extraLoud, 0)
        buzzes = alarm.vibrate
        buzzing = false
        setStill(false)
    }

    private fun startGentleSynth(gentle: GentleSound) {
        val minBuffer = AudioTrack.getMinBufferSize(
            GentleSynth.SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferBytes = if (minBuffer > 0) minBuffer * 4 else GentleSynth.SAMPLE_RATE
        val audioTrack = try {
            AudioTrack.Builder().setAudioAttributes(ALARM_AUDIO)
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(GentleSynth.SAMPLE_RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(bufferBytes).setTransferMode(AudioTrack.MODE_STREAM).build()
        } catch (t: Throwable) {
            Log.e(TAG, "AudioTrack unavailable for gentle sound", t)
            return
        }
        track = audioTrack
        runCatching { audioTrack.setVolume(level) }
        audioTrack.play()
        val synth = GentleSynth(gentle)
        val chunk = ShortArray(2048)
        val thread = Thread({
            while (running && inGentlePhase) {
                synth.render(chunk, chunk.size)
                var written = 0
                while (written < chunk.size && running) {
                    val n = try { audioTrack.write(chunk, written, chunk.size - written) } catch (_: Throwable) { -1 }
                    if (n <= 0) break
                    written += n
                }
            }
        }, "jaago-gentle")
        thread.priority = Thread.MAX_PRIORITY
        renderThread = thread
        thread.start()
    }

    /**
     * Turns the noise down while a mission is being worked on, so you can think,
     * and back up the moment you stop. The vibration carries on.
     */
    fun setDucked(ducked: Boolean) {
        level = if (ducked) DUCK_LEVEL else 1f
        runCatching { track?.setVolume(level) }
        runCatching { mediaPlayer?.setVolume(level, level) }
    }

    fun stop() {
        running = false
        inGentlePhase = false
        escalateTask?.let { rampHandler.removeCallbacks(it) }
        escalateTask = null
        rampHandler.removeCallbacksAndMessages(null)
        renderThread?.let { thread ->
            try {
                thread.join(400)
            } catch (ie: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }
        renderThread = null
        track?.let { t ->
            runCatching { if (t.state == AudioTrack.STATE_INITIALIZED) t.stop() }
            runCatching { t.release() }
        }
        track = null
        mediaPlayer?.let { mp ->
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
        mediaPlayer = null
        buzzing = false
        stopVibration()
        stopTorch()
        stopTts()
        restoreAlarmVolume()
        giveFocusBack()
    }

    // --- quieten music and videos that were left running ----------------------

    private var focus: AudioFocusRequest? = null

    private fun takeFocus() {
        runCatching {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(ALARM_AUDIO)
                .build()
            audioManager().requestAudioFocus(request)
            focus = request
        }
    }

    private fun giveFocusBack() {
        focus?.let { request -> runCatching { audioManager().abandonAudioFocusRequest(request) } }
        focus = null
    }

    // --- generated tone -------------------------------------------------------

    private fun startSynth(profile: SoundProfile, extraLoud: Boolean, rampSeconds: Int) {
        val minBuffer = AudioTrack.getMinBufferSize(
            ToneSynth.SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferBytes = if (minBuffer > 0) minBuffer * 4 else ToneSynth.SAMPLE_RATE
        val audioTrack = try {
            AudioTrack.Builder()
                .setAudioAttributes(ALARM_AUDIO)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(ToneSynth.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (t: Throwable) {
            Log.e(TAG, "AudioTrack unavailable, falling back to the system ringtone", t)
            if (!synthIsFallback) startRingtone(rampSeconds)
            return
        }

        track = audioTrack
        runCatching { audioTrack.setVolume(level) }
        audioTrack.play()

        val synth = ToneSynth(profile, drive = if (extraLoud) 1.7 else 1.0, rampSeconds = rampSeconds.toDouble())
        val chunk = ShortArray(2048)
        val thread = Thread({
            while (running) {
                synth.render(chunk, chunk.size)
                var written = 0
                while (written < chunk.size && running) {
                    val n = try {
                        audioTrack.write(chunk, written, chunk.size - written)
                    } catch (t: Throwable) {
                        -1
                    }
                    if (n <= 0) break
                    written += n
                }
            }
        }, "jaago-tone")
        thread.priority = Thread.MAX_PRIORITY
        renderThread = thread
        thread.start()
    }

    // --- the merciful option --------------------------------------------------

    /** Set once the phone's own tone has failed, so the two never call each other in circles. */
    private var synthIsFallback = false

    /** The system tone cannot be shaped per sample, so a gentle start steps its volume up. */
    private fun startRingtone(rampSeconds: Int) {
        // Before the first unlock after a restart the chosen ringtone file cannot
        // be read, but Android keeps a copy of it behind this address.
        val beforeUnlock = !AlarmStore.isUnlocked(context)
        val uri: Uri = if (beforeUnlock) {
            Settings.System.DEFAULT_ALARM_ALERT_URI
        } else {
            runCatching { RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_ALARM) }.getOrNull()
                ?: runCatching { RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_RINGTONE) }.getOrNull()
                ?: Settings.System.DEFAULT_ALARM_ALERT_URI
        }
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(ALARM_AUDIO)
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "The phone's alarm tone stopped working ($what, $extra)")
                    rampHandler.post { fallBackToSynth() }
                    true
                }
                setDataSource(context, uri)
                isLooping = true
                prepare()
                setVolume(if (rampSeconds > 0) 0.08f else level, if (rampSeconds > 0) 0.08f else level)
                start()
            }
            if (rampSeconds > 0) {
                val player = mediaPlayer
                val steps = 20
                for (i in 1..steps) {
                    rampHandler.postDelayed({
                        if (running && mediaPlayer === player) {
                            val v = (0.08f + 0.92f * i / steps) * level
                            runCatching { player?.setVolume(v, v) }
                        }
                    }, rampSeconds * 1000L * i / steps)
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Could not play the system alarm tone", t)
            fallBackToSynth()
        }
    }

    /** An alarm must never be silent: a tone that will not play is replaced by the klaxon. */
    private fun fallBackToSynth() {
        if (!running || synthIsFallback) return
        synthIsFallback = true
        mediaPlayer?.let { mp -> runCatching { mp.release() } }
        mediaPlayer = null
        startSynth(SoundProfile.KLAXON, extraLoud = true, rampSeconds = 0)
    }

    // --- volume ---------------------------------------------------------------

    private fun audioManager(): AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private fun setAlarmVolume(percent: Int) {
        try {
            val am = audioManager()
            val max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            val target = ((max * percent.coerceIn(10, 100)) / 100f).toInt().coerceIn(1, max)
            previousAlarmVolume = am.getStreamVolume(AudioManager.STREAM_ALARM)
            targetVolume = target
            if (previousAlarmVolume != target) {
                am.setStreamVolume(AudioManager.STREAM_ALARM, target, 0)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Could not set the alarm volume", t)
        }
    }

    /** Puts the volume back up if somebody slid it down while the alarm rings. */
    fun holdVolume() {
        val target = targetVolume ?: return
        runCatching {
            val am = audioManager()
            if (am.getStreamVolume(AudioManager.STREAM_ALARM) < target) {
                am.setStreamVolume(AudioManager.STREAM_ALARM, target, 0)
            }
        }
    }

    private fun restoreAlarmVolume() {
        targetVolume = null
        val previous = previousAlarmVolume ?: return
        previousAlarmVolume = null
        try {
            audioManager().setStreamVolume(AudioManager.STREAM_ALARM, previous, 0)
        } catch (t: Throwable) {
            Log.w(TAG, "Could not restore the alarm volume", t)
        }
    }

    // --- vibration ------------------------------------------------------------

    /** Whether this alarm buzzes at all, and whether it does so right now. */
    private var buzzes = false
    private var buzzing = false

    /**
     * Holds the phone still while steps, shakes or squats are counted. Its own
     * buzzing has a rhythm too, and would be counted along with them.
     */
    fun setStill(still: Boolean) {
        val wanted = buzzes && !still
        if (wanted == buzzing) return
        buzzing = wanted
        if (wanted) startVibration() else stopVibration()
    }

    private fun vibrator(): Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    } catch (t: Throwable) {
        null
    }

    private fun startVibration() {
        val vib = vibrator() ?: return
        if (!vib.hasVibrator()) return
        val timings = longArrayOf(0, 500, 220, 500, 220, 900, 400)
        val amplitudes = intArrayOf(0, 255, 0, 255, 0, 255, 0)
        try {
            val effect = VibrationEffect.createWaveform(timings, amplitudes, 0)
            vib.vibrate(effect, ALARM_AUDIO)
        } catch (t: Throwable) {
            Log.w(TAG, "Could not start vibration", t)
        }
    }

    private fun stopVibration() {
        runCatching { vibrator()?.cancel() }
    }

    // --- torch ---------------------------------------------------------------

    private fun startTorch() {
        try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as android.hardware.camera2.CameraManager
            val id = cm.cameraIdList.firstOrNull() ?: return
            torchOn = true
            flashLoop(cm, id)
        } catch (t: Throwable) {
            Log.w(TAG, "Could not start torch", t)
        }
    }

    private fun flashLoop(cm: android.hardware.camera2.CameraManager, id: String) {
        if (!running || !torchOn) return
        runCatching { cm.setTorchMode(id, true) }
        rampHandler.postDelayed({
            runCatching { cm.setTorchMode(id, false) }
            rampHandler.postDelayed({ flashLoop(cm, id) }, 300)
        }, 700)
    }

    private fun stopTorch() {
        if (!torchOn) return
        torchOn = false
        runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as android.hardware.camera2.CameraManager
            cm.cameraIdList.firstOrNull()?.let { cm.setTorchMode(it, false) }
        }
    }

    // --- text to speech ------------------------------------------------------

    private var tts: android.speech.tts.TextToSpeech? = null

    private fun speakTime(alarm: Alarm) {
        val text = buildString {
            append("It is ${alarm.clockFull(android.text.format.DateFormat.is24HourFormat(context))}.")
            val targets = AlarmStore.targets.value
            if (targets != null && targets.isFresh(com.amrit.jaago.model.Now.millis())) {
                append(" Today: ")
                append(targets.list.take(4).joinToString(", ") { it.text })
                append(".")
            }
        }
        tts = android.speech.tts.TextToSpeech(context) { status ->
            if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                engine.language = java.util.Locale.ENGLISH
                engine.setSpeechRate(0.85f)
                rampHandler.postDelayed({
                    if (running) runCatching { engine.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "arise_wake") }
                }, if (alarm.gentleFirst) GENTLE_DURATION_MS + 2000L else 3000L)
            }
        }
    }

    private fun stopTts() {
        tts?.let { engine ->
            runCatching { engine.stop() }
            runCatching { engine.shutdown() }
        }
        tts = null
    }

    companion object {
        private const val TAG = "ArisePlayer"
        private const val DUCK_LEVEL = 0.22f
        const val GENTLE_DURATION_MS = 60_000L

        private val ALARM_AUDIO: AudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/alarm/AlarmReceiver.kt`

```kotlin
package com.amrit.jaago.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now

/** Fired by AlarmManager. Starts the ringing service, then re-arms. */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        AlarmStore.init(context)
        val alarmId = intent.getIntExtra(AlarmScheduler.EXTRA_ALARM_ID, -1)
        val wasSnooze = intent.getBooleanExtra(AlarmScheduler.EXTRA_SNOOZED, false)
        val wasTest = intent.getBooleanExtra(AlarmScheduler.EXTRA_TEST, false)
        val alarm = AlarmStore.get(alarmId)
        if (alarm == null) {
            Log.w(TAG, "Fired for unknown alarm $alarmId")
            return
        }

        // Whatever time brought us here has now been used.
        AlarmStore.clearOverride(alarmId)
        AlarmStore.clearArmedAt(alarmId)
        if (!wasSnooze && !wasTest) {
            // Its own time has come: a new morning with all its snoozes, even if the
            // phone was switched off in the middle of the last one.
            AlarmStore.resetSnoozes(alarmId)
            // A nap is no morning: it is not written down.
            if (!alarm.isQuick) AlarmStore.setFirstRingAt(alarmId, Now.millis())
        }

        try {
            AlarmService.ring(context, alarmId)
        } catch (t: Throwable) {
            // Android can refuse a foreground service start if the exact-alarm
            // allow-list window was missed. Never crash the receiver over it.
            Log.e(TAG, "Could not start the alarm service", t)
        }

        when {
            // The ten-second test is not a stored alarm.
            alarmId == Alarm.TEST_ID -> Unit
            // A snooze or a test borrowed this alarm's trigger. Put the real
            // schedule back: the next day for a repeating alarm, or the still
            // pending time of a one-shot that has not rung for real yet.
            wasSnooze || wasTest -> if (alarm.enabled) AlarmScheduler.schedule(context, alarm)
            // Repeating: arm the next day now, in case this one is never solved.
            alarm.days.isNotEmpty() -> AlarmScheduler.schedule(context, alarm)
            // A one-shot alarm is spent once its real time has rung.
            else -> {
                AlarmStore.upsert(alarm.copy(enabled = false))
                AlarmScheduler.cancel(context, alarm.id)
            }
        }
    }

    companion object {
        private const val TAG = "AriseReceiver"
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/alarm/AlarmScheduler.kt`

```kotlin
package com.amrit.jaago.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.amrit.jaago.MainActivity
import com.amrit.jaago.check.NightCheck
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.WakeEvent
import java.util.Calendar

object AlarmScheduler {

    const val EXTRA_ALARM_ID = "com.amrit.jaago.ALARM_ID"
    const val EXTRA_SNOOZED = "com.amrit.jaago.SNOOZED"
    const val EXTRA_TEST = "com.amrit.jaago.TEST"

    private fun manager(context: Context): AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /**
     * One PendingIntent per alarm. Snooze and test reuse it, so re-arming always
     * replaces whatever was pending rather than stacking a second trigger.
     */
    private fun firePendingIntent(
        context: Context,
        alarmId: Int,
        snoozed: Boolean,
        test: Boolean
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.amrit.jaago.FIRE"
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_SNOOZED, snoozed)
            putExtra(EXTRA_TEST, test)
            data = Uri.parse("jaago://alarm/$alarmId")
        }
        return PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun showPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun canScheduleExact(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            manager(context).canScheduleExactAlarms()
        } else {
            true
        }

    private fun epochDay(millis: Long): Long = millis / 86_400_000L

    /** The next moment this alarm should go off by its own schedule. */
    fun nextTrigger(alarm: Alarm, from: Long = Now.millis()): Long {
        val skipDay = AlarmStore.skipDay(alarm.id)
        val oneOff = AlarmStore.oneOff(alarm.id)
        val base = Calendar.getInstance().apply {
            timeInMillis = from
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (alarm.days.isEmpty()) {
            if (base.timeInMillis <= from) base.add(Calendar.DAY_OF_YEAR, 1)
            val day = epochDay(base.timeInMillis)
            if (oneOff != null && day == oneOff.first) {
                base.set(Calendar.HOUR_OF_DAY, oneOff.second)
                base.set(Calendar.MINUTE, oneOff.third)
                if (base.timeInMillis <= from) base.add(Calendar.DAY_OF_YEAR, 1)
            }
            return base.timeInMillis
        }
        for (offset in 0..14) {
            val candidate = base.clone() as Calendar
            candidate.add(Calendar.DAY_OF_YEAR, offset)
            if (candidate.timeInMillis <= from) continue
            if (!alarm.days.contains(candidate.get(Calendar.DAY_OF_WEEK))) continue
            val day = epochDay(candidate.timeInMillis)
            if (day == skipDay) continue
            if (oneOff != null && day == oneOff.first) {
                candidate.set(Calendar.HOUR_OF_DAY, oneOff.second)
                candidate.set(Calendar.MINUTE, oneOff.third)
                if (candidate.timeInMillis <= from) continue
            }
            return candidate.timeInMillis
        }
        base.add(Calendar.DAY_OF_YEAR, 1)
        return base.timeInMillis
    }

    /** When this alarm will actually ring next: a pending snooze or test wins. */
    fun effectiveNext(alarm: Alarm, from: Long = Now.millis()): Long? {
        val override = AlarmStore.overrideAt(alarm.id)
        if (override > from) return override
        return if (alarm.enabled) nextTrigger(alarm, from) else null
    }

    /** The alarm that will ring first, and when. */
    fun nextUp(from: Long = Now.millis()): Pair<Alarm, Long>? =
        AlarmStore.all()
            .mapNotNull { alarm -> effectiveNext(alarm, from)?.let { alarm to it } }
            .minByOrNull { it.second }

    /**
     * Arms the alarm. A snooze or test that is still pending is kept, so editing
     * an alarm, rebooting, or the process restarting never throws one away.
     */
    fun schedule(context: Context, alarm: Alarm): Long {
        val at = arm(context, alarm)
        NightCheck.plan(context)
        runCatching { com.amrit.jaago.widget.NextAlarmWidget.refresh(context) }
        return at
    }

    private fun arm(context: Context, alarm: Alarm): Long {
        val now = Now.millis()
        if (!alarm.enabled) {
            cancel(context, alarm.id)
            AlarmStore.clearOverride(alarm.id)
            if (AlarmStore.ringingId != alarm.id) endMorning(alarm.id)
            return 0L
        }
        val override = AlarmStore.overrideAt(alarm.id)
        if (override > now) {
            armAt(context, alarm.id, override, snoozed = true, test = false)
            return override
        }
        AlarmStore.clearOverride(alarm.id)
        val at = nextTrigger(alarm, now)
        armAt(context, alarm.id, at, snoozed = false, test = false)
        AlarmStore.setArmedAt(alarm.id, at)
        return at
    }

    fun scheduleSnooze(context: Context, alarm: Alarm, minutes: Int): Long {
        val at = Now.millis() + minutes * 60_000L
        AlarmStore.setOverride(alarm.id, at)
        armAt(context, alarm.id, at, snoozed = true, test = false)
        return at
    }

    /**
     * Rings this alarm for real after [delayMs], through AlarmManager and the
     * receiver, exactly like a scheduled morning. The only honest way to check
     * that it will appear on a locked screen.
     */
    fun scheduleTest(context: Context, alarm: Alarm, delayMs: Long = 60_000L): Long {
        val at = Now.millis() + delayMs
        AlarmStore.setOverride(alarm.id, at)
        armAt(context, alarm.id, at, snoozed = true, test = true)
        return at
    }

    /**
     * Rings for ten seconds, a few seconds from now, with the sound and volume of
     * [like]. Takes the same road as a real alarm and never shows up in the list.
     */
    fun scheduleShortTest(context: Context, like: Alarm?, delayMs: Long = 4_000L): Long {
        val at = Now.millis() + delayMs
        val clock = Calendar.getInstance().apply { timeInMillis = at }
        AlarmStore.setTestAlarm(
            (like ?: Alarm(id = Alarm.TEST_ID, hour = 0, minute = 0)).copy(
                hour = clock.get(Calendar.HOUR_OF_DAY),
                minute = clock.get(Calendar.MINUTE),
                label = "Test",
                days = emptySet(),
                challenges = emptyList(),
                snoozeMinutes = 0,
                rampSeconds = 0,
                enabled = true
            )
        )
        armAt(context, Alarm.TEST_ID, at, snoozed = false, test = true)
        return at
    }

    private fun armAt(context: Context, alarmId: Int, at: Long, snoozed: Boolean, test: Boolean) {
        val am = manager(context)
        val operation = firePendingIntent(context, alarmId, snoozed, test)
        try {
            if (canScheduleExact(context)) {
                // Survives Doze, shows the alarm icon, and gives the app a short
                // allow-list window so the foreground service may start.
                am.setAlarmClock(AlarmManager.AlarmClockInfo(at, showPendingIntent(context)), operation)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation)
            }
        } catch (se: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation)
        }
    }

    fun cancel(context: Context, alarmId: Int) {
        manager(context).cancel(firePendingIntent(context, alarmId, snoozed = false, test = false))
        AlarmStore.clearArmedAt(alarmId)
    }

    /** Takes an alarm away for good. */
    fun remove(context: Context, alarmId: Int) {
        cancel(context, alarmId)
        AlarmStore.delete(alarmId)
        NightCheck.plan(context)
    }

    /** Re-arms every alarm. Used after boot, an app update and clock changes. */
    fun rescheduleAll(context: Context) {
        if (AlarmStore.noteBoot(bootCount(context))) catchUp(context)
        val now = Now.millis()
        AlarmStore.all().forEach { alarm ->
            val override = AlarmStore.overrideAt(alarm.id)
            when {
                override > now -> armAt(context, alarm.id, override, snoozed = true, test = false)
                alarm.enabled -> arm(context, alarm)
                else -> {
                    cancel(context, alarm.id)
                    AlarmStore.clearOverride(alarm.id)
                }
            }
        }
        NightCheck.plan(context)
        runCatching { com.amrit.jaago.widget.NextAlarmWidget.refresh(context) }
    }

    /** Forgets a morning that was never finished: its snoozes and when it began. */
    private fun endMorning(alarmId: Int) {
        AlarmStore.resetSnoozes(alarmId)
        AlarmStore.clearFirstRing(alarmId)
        clearStaleOverrides(alarmId)
    }

    /** Clears skip and one-off when their day has passed. */
    private fun clearStaleOverrides(alarmId: Int) {
        val today = epochDay(Now.millis())
        val skip = AlarmStore.skipDay(alarmId)
        if (skip in 1 until today) AlarmStore.clearSkipDay(alarmId)
        val oneOff = AlarmStore.oneOff(alarmId)
        if (oneOff != null && oneOff.first < today) AlarmStore.clearOneOff(alarmId)
    }

    private fun bootCount(context: Context): Int = runCatching {
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT)
    }.getOrDefault(0)

    /**
     * Runs once after the phone was switched off and on. An alarm that was
     * interrupted, or whose time passed while the phone was off, rings now if that
     * is less than an hour ago. Anything older is written down as missed.
     */
    fun catchUp(context: Context, now: Long = Now.millis()) {
        AlarmStore.all().forEach { alarm ->
            val snooze = AlarmStore.overrideAt(alarm.id)
            val interrupted = AlarmStore.ringingId == alarm.id || snooze in 1..now
            val due = when {
                AlarmStore.ringingId == alarm.id -> AlarmStore.ringingSince
                interrupted -> snooze
                alarm.enabled -> AlarmStore.armedAt(alarm.id)
                else -> 0L
            }
            if (due <= 0L || due > now) return@forEach
            AlarmStore.clearArmedAt(alarm.id)
            // A one-time alarm has had its day either way.
            if (alarm.days.isEmpty() && alarm.enabled) AlarmStore.upsert(alarm.copy(enabled = false))
            if (now - due <= LATE_LIMIT_MS) {
                AlarmStore.setOverride(alarm.id, now + LATE_DELAY_MS)
                if (!interrupted) {
                    endMorning(alarm.id)
                    if (!alarm.isQuick) AlarmStore.setFirstRingAt(alarm.id, now + LATE_DELAY_MS)
                }
            } else {
                val onlyTried = interrupted && AlarmStore.firstRingAt(alarm.id) == 0L
                AlarmStore.clearOverride(alarm.id)
                endMorning(alarm.id)
                if (!onlyTried) {
                    if (!alarm.isQuick) AlarmStore.logEvent(
                        WakeEvent(due, alarm.label.ifBlank { alarm.clockFull(false) }, "Missed, the phone was off", 0)
                    )
                    AlarmNotifications.missed(context, alarm, "The phone was switched off at that time.")
                }
                if (alarm.isQuick) AlarmStore.delete(alarm.id)
            }
        }
        AlarmStore.clearRinging()
    }

    private const val LATE_LIMIT_MS = 60 * 60_000L
    private const val LATE_DELAY_MS = 4_000L

    /** "Rings in 6 h 12 min". */
    fun ringsInText(at: Long, from: Long = Now.millis()): String =
        "Rings in " + lengthText(at - from)

    /** "6 h 12 min", "2 days 3 h", "less than a minute". */
    fun lengthText(millis: Long): String {
        val seconds = millis.coerceAtLeast(0L) / 1000L
        if (seconds < 60) return "less than a minute"
        val total = (seconds + 59) / 60
        val days = total / (24 * 60)
        val hours = (total % (24 * 60)) / 60
        val mins = total % 60
        return when {
            days > 0 && hours > 0 -> (if (days == 1L) "1 day" else "$days days") + " $hours h"
            days > 0 -> if (days == 1L) "1 day" else "$days days"
            hours > 0 && mins > 0 -> "$hours h $mins min"
            hours > 0 -> "$hours h"
            else -> "$mins min"
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/alarm/AlarmService.kt`

```kotlin
package com.amrit.jaago.alarm

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.WakeEvent
import com.amrit.jaago.ui.ring.RingActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The alarm that is making noise, and what it takes to end it. */
data class Ringing(
    val alarm: Alarm,
    val since: Long,
    val missions: List<ChallengeSpec>,
    val snoozesUsed: Int
) {
    val isTest: Boolean get() = alarm.id == Alarm.TEST_ID
    val canSnooze: Boolean get() = !isTest && alarm.snoozeEnabled && snoozesUsed < alarm.maxSnoozes
}

/**
 * Keeps making noise until the missions are done, and keeps putting the alarm
 * screen in front of you until you are looking at it.
 *
 * Three ways the screen is brought up, because phone makers block each of them
 * somewhere:
 *  1. a direct startActivity, which Android allows from the background only when
 *     the user has granted "Display over other apps";
 *  2. the notification's full screen intent, which Android launches by itself on
 *     a locked or sleeping phone;
 *  3. a tappable heads-up notification with a "Solve to stop" button, for when
 *     the phone is unlocked and in use.
 * All three are retried every few seconds while the alarm screen is not showing.
 */
class AlarmService : Service() {

    private var player: AlarmPlayer? = null
    private var cpuLock: PowerManager.WakeLock? = null
    private val handler = Handler(Looper.getMainLooper())
    private var current: Ringing? = null

    private val autoSilenceTask = Runnable { autoSilence() }

    private val reRaiseTask = object : Runnable {
        override fun run() {
            val ringing = current ?: return
            player?.holdVolume()
            if (!RingActivity.isShowing) {
                wakeScreen()
                launchRingScreen(ringing.alarm.id)
                notifyAgain(ringing)
            }
            handler.postDelayed(this, RE_RAISE_INTERVAL_MS)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_RING -> startRinging(intent.getIntExtra(EXTRA_ALARM_ID, -1))
            ACTION_SNOOZE -> handleSnooze()
            ACTION_DISMISS -> handleDismiss()
            ACTION_DUCK -> {
                val p = player
                if (p == null || current == null) stopSelf() else p.setDucked(intent.getBooleanExtra(EXTRA_DUCKED, false))
            }
            ACTION_STILL -> {
                val p = player
                if (p == null || current == null) stopSelf() else p.setStill(intent.getBooleanExtra(EXTRA_STILL, false))
            }
            // Android brought the service back after the process was killed mid-ring.
            else -> if (current == null) resumeOrStop()
        }
        return if (current != null) START_STICKY else START_NOT_STICKY
    }

    private fun resumeOrStop() {
        AlarmStore.init(this)
        val alarm = AlarmStore.get(AlarmStore.ringingId)
        val age = Now.millis() - AlarmStore.ringingSince
        val limit = (alarm?.autoSilenceMinutes?.takeIf { it > 0 } ?: 20) * 60_000L
        if (alarm != null && age in 0..limit) startRinging(alarm.id) else stopEverything()
    }

    private fun startRinging(alarmId: Int) {
        val alarm = AlarmStore.get(alarmId)
        if (alarm == null) {
            Log.w(TAG, "Alarm $alarmId no longer exists")
            stopEverything()
            return
        }

        if (current?.alarm?.id == alarm.id && player != null) {
            // Already ringing for this alarm; just make sure it is on screen.
            launchRingScreen(alarm.id)
            return
        }

        current?.let { first ->
            // A test must not end a real alarm after ten seconds.
            if (alarm.id == Alarm.TEST_ID && !first.isTest) return
            // A different alarm arriving mid-ring takes over from the first.
            if (!first.isTest) {
                AlarmStore.resetSnoozes(first.alarm.id)
                AlarmStore.clearFirstRing(first.alarm.id)
            }
        }
        player?.stop()
        player = null

        val now = Now.millis()
        val used = if (alarm.id == Alarm.TEST_ID) 0 else AlarmStore.snoozesUsed(alarm.id)
        val ringing = Ringing(alarm, now, alarm.missionsAfter(used), used)
        current = ringing
        _ringing.value = ringing

        // Must happen within a few seconds of the service starting.
        startForegroundCompat(ringing)

        if (!ringing.isTest) AlarmStore.markRinging(alarm.id, now)

        acquireCpuLock(alarm)
        wakeScreen()
        player = AlarmPlayer(this).also { it.start(alarm) }
        launchRingScreen(alarm.id)

        handler.removeCallbacks(autoSilenceTask)
        when {
            ringing.isTest -> handler.postDelayed(autoSilenceTask, TEST_LENGTH_MS)
            alarm.autoSilenceMinutes > 0 -> handler.postDelayed(autoSilenceTask, alarm.autoSilenceMinutes * 60_000L)
        }
        handler.removeCallbacks(reRaiseTask)
        handler.postDelayed(reRaiseTask, FIRST_RE_RAISE_MS)
    }

    private fun launchRingScreen(alarmId: Int) {
        try {
            startActivity(ringIntent(this, alarmId))
        } catch (t: Throwable) {
            // Blocked as a background activity start. The full screen intent
            // and the heads-up notification are still on their way.
            Log.w(TAG, "Direct start of the ring screen was refused", t)
        }
    }

    /**
     * Physically switches the screen on. The flag is deprecated in favour of the
     * activity's turnScreenOn, but several phone makers only honour this one when
     * the activity is started from the background.
     */
    @Suppress("DEPRECATION")
    private fun wakeScreen() {
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            pm.newWakeLock(
                PowerManager.FULL_WAKE_LOCK or
                    PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    PowerManager.ON_AFTER_RELEASE,
                "jaago:screen"
            ).acquire(SCREEN_WAKE_MS)
        }
    }

    private fun handleSnooze() {
        // Pressed on a notification that outlived its process: carry on ringing.
        val ringing = current ?: return resumeOrStop()
        val alarm = ringing.alarm
        if (!ringing.canSnooze) {
            Log.w(TAG, "Snooze refused for alarm ${alarm.id}")
            return
        }
        AlarmStore.noteSnoozeUsed(alarm.id)
        AlarmScheduler.scheduleSnooze(this, alarm, alarm.snoozeMinutes)
        logEvent(ringing, "Snoozed for ${alarm.snoozeMinutes} min")
        stopEverything()
    }

    private fun handleDismiss() {
        val ringing = current
        if (ringing != null && !ringing.isTest) {
            val alarm = ringing.alarm
            _lastWake.value = logEvent(ringing, "Woke up")
            AlarmStore.resetSnoozes(alarm.id)
            AlarmStore.clearFirstRing(alarm.id)
            if (alarm.isQuick) AlarmStore.delete(alarm.id)
        }
        stopEverything()
    }

    private fun autoSilence() {
        val ringing = current ?: return
        if (!ringing.isTest) {
            val alarm = ringing.alarm
            logEvent(ringing, "Missed, silenced automatically")
            AlarmStore.resetSnoozes(alarm.id)
            AlarmStore.clearFirstRing(alarm.id)
            AlarmNotifications.missed(
                this, alarm, "It rang for ${alarm.autoSilenceMinutes} minutes and nobody solved it."
            )
            if (alarm.isQuick) AlarmStore.delete(alarm.id)
        }
        stopEverything()
    }

    private fun logEvent(ringing: Ringing, outcome: String): WakeEvent {
        val first = AlarmStore.firstRingAt(ringing.alarm.id)
        val event = WakeEvent(
            atMillis = ringing.since,
            label = ringing.alarm.label.ifBlank { ringing.alarm.clockFull(AlarmNotifications.is24(this)) },
            outcome = outcome,
            secondsTaken = ((Now.millis() - ringing.since) / 1000L).toInt().coerceAtLeast(0),
            firstRingMillis = if (first > 0L) first else ringing.since
        )
        // Neither a nap nor an alarm that was only tried by hand is a morning.
        if (first > 0L) AlarmStore.logEvent(event)
        return event
    }

    private fun stopEverything() {
        if (AlarmStore.isReady) AlarmStore.clearRinging()
        silence()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun silence() {
        handler.removeCallbacks(autoSilenceTask)
        handler.removeCallbacks(reRaiseTask)
        player?.stop()
        player = null
        current = null
        _ringing.value = null
        releaseCpuLock()
    }

    override fun onDestroy() {
        // The "still ringing" mark stays when Android, not the user, ends us.
        silence()
        super.onDestroy()
    }

    // --- notification -------------------------------------------------------

    private fun startForegroundCompat(ringing: Ringing) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        try {
            ServiceCompat.startForeground(this, AlarmNotifications.NOTIF_RING, buildNotification(ringing), type)
        } catch (t: Throwable) {
            Log.e(TAG, "startForeground failed", t)
        }
    }

    private fun notifyAgain(ringing: Ringing) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        try {
            nm.notify(AlarmNotifications.NOTIF_RING, buildNotification(ringing))
        } catch (t: Throwable) {
            Log.w(TAG, "Could not re-post the alarm notification", t)
        }
    }

    private fun buildNotification(ringing: Ringing): Notification {
        val alarm = ringing.alarm
        val openScreen = PendingIntent.getActivity(
            this,
            9000 + alarm.id,
            ringIntent(this, alarm.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val time = alarm.clockFull(AlarmNotifications.is24(this))
        val title = if (alarm.label.isBlank()) "Alarm  $time" else "$time  ${alarm.label}"
        val text = when {
            ringing.isTest -> "A ten-second test. It stops by itself."
            ringing.missions.isEmpty() -> "Tap to stop the alarm"
            else -> "Tap to solve: " + ringing.missions.joinToString(", then ") { it.describe() }
        }

        val builder = NotificationCompat.Builder(this, AlarmNotifications.CHANNEL_ALARM)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setColor(AlarmNotifications.SUN_COLOUR)
            .setOngoing(true)
            .setAutoCancel(false)
            .setOnlyAlertOnce(false)
            .setShowWhen(true)
            .setWhen(ringing.since)
            .setUsesChronometer(true)
            .setContentIntent(openScreen)
            .setFullScreenIntent(openScreen, true)

        if (ringing.missions.isEmpty()) {
            builder.addAction(0, "Stop", servicePendingIntent(this, ACTION_DISMISS, alarm.id, 7200))
        } else {
            builder.addAction(0, "Solve to stop", openScreen)
        }
        if (ringing.canSnooze) {
            builder.addAction(
                0,
                "Snooze ${alarm.snoozeMinutes} min",
                servicePendingIntent(this, ACTION_SNOOZE, alarm.id, 7100)
            )
        }
        return builder.build()
    }

    // --- CPU wake lock -------------------------------------------------------

    private fun acquireCpuLock(alarm: Alarm) {
        releaseCpuLock()
        val minutes = if (alarm.autoSilenceMinutes > 0) alarm.autoSilenceMinutes else 20
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        cpuLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "jaago:ringing").apply {
            setReferenceCounted(false)
            runCatching { acquire(minutes * 60_000L + 60_000L) }
        }
    }

    private fun releaseCpuLock() {
        cpuLock?.let { lock -> runCatching { if (lock.isHeld) lock.release() } }
        cpuLock = null
    }

    companion object {
        private const val TAG = "AriseService"
        private const val FIRST_RE_RAISE_MS = 2_500L
        private const val RE_RAISE_INTERVAL_MS = 6_000L
        private const val SCREEN_WAKE_MS = 12_000L
        const val TEST_LENGTH_MS = 10_000L

        const val ACTION_RING = "com.amrit.jaago.action.RING"
        const val ACTION_SNOOZE = "com.amrit.jaago.action.SNOOZE"
        const val ACTION_DISMISS = "com.amrit.jaago.action.DISMISS"
        const val ACTION_DUCK = "com.amrit.jaago.action.DUCK"
        const val ACTION_STILL = "com.amrit.jaago.action.STILL"
        const val EXTRA_ALARM_ID = "com.amrit.jaago.extra.ALARM_ID"
        const val EXTRA_DUCKED = "com.amrit.jaago.extra.DUCKED"
        const val EXTRA_STILL = "com.amrit.jaago.extra.STILL"

        private val _ringing = MutableStateFlow<Ringing?>(null)

        /** The alarm making noise right now, if any. */
        val ringing: StateFlow<Ringing?> = _ringing.asStateFlow()

        private val _lastWake = MutableStateFlow<WakeEvent?>(null)

        /** The last alarm that was beaten while this process was alive. */
        val lastWake: StateFlow<WakeEvent?> = _lastWake.asStateFlow()

        /** True when Android will let the service open the alarm screen by itself. */
        fun canPopUp(context: Context): Boolean = Settings.canDrawOverlays(context)

        fun ringIntent(context: Context, alarmId: Int): Intent =
            Intent(context, RingActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_NO_USER_ACTION
                )
                putExtra(EXTRA_ALARM_ID, alarmId)
            }

        private fun servicePendingIntent(
            context: Context,
            action: String,
            alarmId: Int,
            requestBase: Int
        ): PendingIntent {
            val intent = Intent(context, AlarmService::class.java).apply {
                this.action = action
                putExtra(EXTRA_ALARM_ID, alarmId)
            }
            return PendingIntent.getService(
                context,
                requestBase + alarmId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun ring(context: Context, alarmId: Int) {
            val intent = Intent(context, AlarmService::class.java).apply {
                action = ACTION_RING
                putExtra(EXTRA_ALARM_ID, alarmId)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun dismiss(context: Context) {
            val intent = Intent(context, AlarmService::class.java).apply { action = ACTION_DISMISS }
            runCatching { context.startService(intent) }
        }

        fun snooze(context: Context) {
            val intent = Intent(context, AlarmService::class.java).apply { action = ACTION_SNOOZE }
            runCatching { context.startService(intent) }
        }

        fun reRaise(context: Context, alarm: Alarm) {
            ring(context, alarm.id)
        }

        fun setDucked(context: Context, ducked: Boolean) {
            val intent = Intent(context, AlarmService::class.java).apply {
                action = ACTION_DUCK
                putExtra(EXTRA_DUCKED, ducked)
            }
            runCatching { context.startService(intent) }
        }

        /** No buzzing for as long as the phone counts how it is moved. */
        fun setStill(context: Context, still: Boolean) {
            val intent = Intent(context, AlarmService::class.java).apply {
                action = ACTION_STILL
                putExtra(EXTRA_STILL, still)
            }
            runCatching { context.startService(intent) }
        }

        /** Lets previews and screenshots show the ringing screen without any noise. */
        @androidx.annotation.VisibleForTesting
        fun pretend(ringing: Ringing?, wake: WakeEvent? = null) {
            _ringing.value = ringing
            _lastWake.value = wake
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/alarm/AmbientPlayer.kt`

```kotlin
package com.amrit.jaago.alarm

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.amrit.jaago.model.AmbientSound

object AmbientPlayer {

    private var track: AudioTrack? = null
    private var thread: Thread? = null
    @Volatile private var running = false
    private val handler = Handler(Looper.getMainLooper())
    private var fadeTask: Runnable? = null

    fun play(mix: Map<AmbientSound, Float>) {
        stop()
        if (mix.isEmpty() || mix.values.all { it <= 0f }) return
        running = true
        val synth = AmbientSynth(mix)
        val bufSize = AudioTrack.getMinBufferSize(
            AmbientSynth.SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(8192)
        val t = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(AmbientSynth.SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
            )
            .setBufferSizeInBytes(bufSize * 2)
            .build()
        track = t
        t.play()
        thread = Thread({
            val frames = bufSize / 2
            val buf = ShortArray(frames)
            while (running) {
                synth.render(buf, frames)
                if (running) t.write(buf, 0, frames)
            }
        }, "AmbientPlay").also { it.start() }
    }

    fun fadeOut(durationMs: Long) {
        val t = track ?: return
        val steps = 20
        val interval = durationMs / steps
        var step = 0
        fadeTask = object : Runnable {
            override fun run() {
                step++
                val vol = 1f - step.toFloat() / steps
                runCatching { t.setVolume(vol.coerceIn(0f, 1f)) }
                if (step < steps && running) handler.postDelayed(this, interval)
                else stop()
            }
        }
        handler.postDelayed(fadeTask!!, interval)
    }

    fun stop() {
        running = false
        fadeTask?.let { handler.removeCallbacks(it) }
        fadeTask = null
        thread?.let { t -> runCatching { t.join(400) } }
        thread = null
        track?.let { t ->
            runCatching { if (t.state == AudioTrack.STATE_INITIALIZED) t.stop() }
            runCatching { t.release() }
        }
        track = null
    }

    val isPlaying get() = running
}
```

---

## `app/src/main/java/com/amrit/jaago/alarm/AmbientSynth.kt`

```kotlin
package com.amrit.jaago.alarm

import com.amrit.jaago.model.AmbientSound
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates loopable ambient textures for wind-down. Each sound is a mix of
 * filtered noise and slow modulation, designed to fade into the background.
 */
class AmbientSynth(private val mix: Map<AmbientSound, Float>) {

    private var sampleIndex: Long = 0
    private val rand = Random(System.nanoTime())
    private var noiseState = 0.0
    private var brownState = 0.0

    fun render(out: ShortArray, count: Int) {
        for (i in 0 until count) {
            val t = sampleIndex.toDouble() / SAMPLE_RATE
            var value = 0.0
            for ((sound, level) in mix) {
                if (level <= 0f) continue
                value += level * when (sound) {
                    AmbientSound.RAIN -> rain(t)
                    AmbientSound.RIVER -> river(t)
                    AmbientSound.TANPURA -> tanpura(t)
                    AmbientSound.FOREST -> forest(t)
                    AmbientSound.FAN -> fan(t)
                }
            }
            out[i] = (clip(value) * PEAK).toInt().toShort()
            sampleIndex++
        }
    }

    private fun rain(t: Double): Double {
        val drop = white() * 0.3
        val patter = if ((t * 11.0) % 1.0 < 0.03) white() * 0.6 else 0.0
        val wash = brown() * 0.5
        val swell = 0.7 + 0.3 * sin(TWO_PI * 0.08 * t)
        return (drop + patter + wash) * swell
    }

    private fun river(t: Double): Double {
        val flow = brown() * 0.6
        val ripple = white() * 0.15 * (0.5 + 0.5 * sin(TWO_PI * 0.3 * t))
        val gurgle = sin(TWO_PI * (180.0 + 40.0 * sin(TWO_PI * 0.7 * t)) * t / SAMPLE_RATE) * 0.1
        return flow + ripple + gurgle
    }

    private fun tanpura(t: Double): Double {
        val sa = 65.41
        val pa = sa * 1.5
        val pluck1 = pluckEnv(t, 5.0, 0.0)
        val pluck2 = pluckEnv(t, 5.0, 1.25)
        val pluck3 = pluckEnv(t, 5.0, 2.5)
        val pluck4 = pluckEnv(t, 5.0, 3.75)
        val shimmer = 1.0 + 0.25 * sin(TWO_PI * 0.5 * t)
        return 0.3 * sin(TWO_PI * pa * t / SAMPLE_RATE + sampleIndex * TWO_PI * pa / SAMPLE_RATE) * pluck1 * shimmer +
            0.25 * sin(TWO_PI * sa * t / SAMPLE_RATE + sampleIndex * TWO_PI * sa / SAMPLE_RATE) * pluck2 +
            0.2 * sin(sampleIndex * TWO_PI * sa * 2.0 / SAMPLE_RATE) * pluck3 +
            0.15 * sin(sampleIndex * TWO_PI * sa * 0.5 / SAMPLE_RATE) * pluck4
    }

    private fun forest(t: Double): Double {
        val wind = brown() * 0.3 * (0.6 + 0.4 * sin(TWO_PI * 0.05 * t))
        val bird1 = if ((t % 8.0) in 3.0..3.4) sin(TWO_PI * (2200.0 + 400.0 * sin(TWO_PI * 12.0 * t)) * t / SAMPLE_RATE) * 0.15 else 0.0
        val bird2 = if ((t % 11.0) in 5.0..5.2) sin(TWO_PI * (3100.0 + 200.0 * sin(TWO_PI * 8.0 * t)) * t / SAMPLE_RATE) * 0.1 else 0.0
        val leaves = white() * 0.08 * (0.5 + 0.5 * sin(TWO_PI * 0.12 * t))
        return wind + bird1 + bird2 + leaves
    }

    private fun fan(t: Double): Double {
        val base = brown() * 0.55
        val hum = sin(TWO_PI * 60.0 * t / SAMPLE_RATE + sampleIndex * TWO_PI * 60.0 / SAMPLE_RATE) * 0.08
        val wobble = 0.95 + 0.05 * sin(TWO_PI * 0.9 * t)
        return (base + hum) * wobble
    }

    private fun white(): Double {
        noiseState = rand.nextDouble() * 2.0 - 1.0
        return noiseState
    }

    private fun brown(): Double {
        brownState += (rand.nextDouble() * 2.0 - 1.0) * 0.05
        brownState *= 0.998
        return brownState.coerceIn(-1.0, 1.0)
    }

    private fun pluckEnv(t: Double, period: Double, offset: Double): Double {
        val cycle = ((t + period - offset) % period)
        return exp(-cycle * 0.8) * 0.6 + 0.4
    }

    private fun clip(v: Double): Double = v.coerceIn(-1.0, 1.0)

    companion object {
        const val SAMPLE_RATE = 44100
        private const val TWO_PI = 2.0 * PI
        private const val PEAK = 24000.0
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/alarm/BootReceiver.kt`

```kotlin
package com.amrit.jaago.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.amrit.jaago.model.AlarmStore

/**
 * AlarmManager forgets everything on reboot, and also when the clock or the time
 * zone changes, so every alarm is armed again here.
 *
 * LOCKED_BOOT_COMPLETED arrives as soon as the phone is up, before anybody has
 * typed the PIN. BOOT_COMPLETED only comes after the first unlock, which is too
 * late when the phone restarts itself at three in the morning.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                AlarmStore.init(context)
                AlarmNotifications.createChannels(context)
                AlarmScheduler.rescheduleAll(context)
            }
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/alarm/GentleSynth.kt`

```kotlin
package com.amrit.jaago.alarm

import com.amrit.jaago.model.GentleSound
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates the gentle first-minute sound: temple bells, a tanpura drone or
 * a raga melody. Warm and calm, so the sleeper surfaces slowly.
 */
class GentleSynth(private val kind: GentleSound) {

    private var sampleIndex: Long = 0
    private var phase1 = 0.0
    private var phase2 = 0.0
    private var phase3 = 0.0
    private var phase4 = 0.0

    fun render(out: ShortArray, count: Int) {
        for (i in 0 until count) {
            val t = sampleIndex.toDouble() / SAMPLE_RATE
            val value = when (kind) {
                GentleSound.BELLS -> bells(t)
                GentleSound.TANPURA -> tanpura(t)
                GentleSound.RAGA -> raga(t)
            }
            val gain = rampGain(t)
            out[i] = (clip(value) * gain * PEAK).toInt().toShort()
            sampleIndex++
        }
    }

    private fun rampGain(t: Double): Double =
        if (t >= RAMP) 1.0 else 0.05 + 0.95 * (t / RAMP)

    /**
     * Temple bells: a struck bell has odd and even harmonics that decay at different
     * rates. A new strike every 4.5 seconds, with a slight pitch variation.
     */
    private fun bells(t: Double): Double {
        val period = 4.5
        val cycle = t % period
        val strike = t.toLong() / period.toLong()
        val pitchShift = 1.0 + 0.008 * sin(strike.toDouble() * 1.7)
        val base = 523.0 * pitchShift
        step(base, base * 2.76, base * 5.4, base * 8.93)
        val env1 = exp(-cycle * 1.2)
        val env2 = exp(-cycle * 2.8)
        val env3 = exp(-cycle * 5.0)
        val env4 = exp(-cycle * 7.5)
        return 0.4 * sine(phase1) * env1 +
            0.25 * sine(phase2) * env2 +
            0.15 * sine(phase3) * env3 +
            0.08 * sine(phase4) * env4
    }

    /**
     * Tanpura drone: four strings tuned Pa-Sa-Sa-Sa (a fifth apart), each with a
     * slow pluck cycle and characteristic overtone shimmer from the bridge contact.
     */
    private fun tanpura(t: Double): Double {
        val sa = 130.81
        val pa = sa * 1.5
        val pluck1 = pluckEnv(t, 3.3, 0.0)
        val pluck2 = pluckEnv(t, 3.3, 0.8)
        val pluck3 = pluckEnv(t, 3.3, 1.6)
        val pluck4 = pluckEnv(t, 3.3, 2.4)
        step(pa, sa, sa * 2.0, sa * 0.5)
        val shimmer = 1.0 + 0.3 * sin(TWO_PI * 0.7 * t)
        return 0.3 * sine(phase1) * pluck1 * shimmer +
            0.25 * sine(phase2) * pluck2 +
            0.2 * sine(phase3) * pluck3 +
            0.15 * sine(phase4) * pluck4
    }

    /**
     * Raga Bhairav melody: a slow ascending flute line (Sa Re Ga Ma Pa) over a
     * tanpura drone. The melody uses komal Re and komal Dha, the signature of Bhairav.
     */
    private fun raga(t: Double): Double {
        val sa = 261.63
        val drone = tanpuraDrone(t, sa)
        val melody = fluteMelody(t, sa)
        return 0.4 * drone + 0.6 * melody
    }

    private fun tanpuraDrone(t: Double, sa: Double): Double {
        val pa = sa * 1.5
        step(sa * 0.5, pa * 0.5, sa, 0.0)
        val pluck = pluckEnv(t, 4.0, 0.0)
        return (0.35 * sine(phase1) + 0.25 * sine(phase2) + 0.15 * sine(phase3)) * pluck
    }

    private fun fluteMelody(t: Double, sa: Double): Double {
        val komalRe = sa * 256.0 / 243.0
        val ga = sa * 32.0 / 27.0
        val ma = sa * 4.0 / 3.0
        val pa = sa * 3.0 / 2.0
        val komalDha = sa * 128.0 / 81.0
        val notes = doubleArrayOf(sa, komalRe, ga, ma, pa, komalDha, pa, ma, ga, komalRe, sa, sa)
        val noteDuration = 2.5
        val totalCycle = notes.size * noteDuration
        val pos = t % totalCycle
        val noteIndex = (pos / noteDuration).toInt().coerceIn(0, notes.lastIndex)
        val noteTime = pos - noteIndex * noteDuration
        val freq = notes[noteIndex]
        val nextFreq = notes[(noteIndex + 1).coerceAtMost(notes.lastIndex)]
        val glide = if (noteTime > noteDuration - 0.3) {
            val g = (noteTime - (noteDuration - 0.3)) / 0.3
            freq + (nextFreq - freq) * g
        } else freq

        val vibrato = 1.0 + 0.012 * sin(TWO_PI * 5.2 * t)
        val f = glide * vibrato
        step(0.0, 0.0, 0.0, f)
        val breath = 0.04 * sin(TWO_PI * 37.0 * t) * exp(-noteTime * 3.0)
        val env = if (noteTime < 0.15) noteTime / 0.15 else exp(-(noteTime - 0.15) * 0.25)
        return (sine(phase4) + breath) * env
    }

    private fun pluckEnv(t: Double, period: Double, offset: Double): Double {
        val cycle = ((t + period - offset) % period)
        return exp(-cycle * 1.5) * 0.7 + 0.3
    }

    private fun step(f1: Double, f2: Double, f3: Double, f4: Double) {
        phase1 = wrap(phase1 + TWO_PI * f1 / SAMPLE_RATE)
        phase2 = wrap(phase2 + TWO_PI * f2 / SAMPLE_RATE)
        phase3 = wrap(phase3 + TWO_PI * f3 / SAMPLE_RATE)
        phase4 = wrap(phase4 + TWO_PI * f4 / SAMPLE_RATE)
    }

    private fun wrap(p: Double): Double = if (p >= TWO_PI) p - TWO_PI else p
    private fun sine(p: Double): Double = sin(p)
    private fun clip(v: Double): Double = v.coerceIn(-1.0, 1.0)

    companion object {
        const val SAMPLE_RATE = 44100
        private const val TWO_PI = 2.0 * PI
        private const val PEAK = 28000.0
        private const val RAMP = 3.0
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/alarm/ToneSynth.kt`

```kotlin
package com.amrit.jaago.alarm

import com.amrit.jaago.model.SoundProfile
import kotlin.math.PI

/**
 * Generates the alarm tone one sample at a time instead of shipping an audio file.
 *
 * Why it is loud and horrible, on purpose:
 *  - square and saw waves carry far more energy than a sine at the same peak level,
 *    so they sound much louder at the same volume setting;
 *  - the pitches sit between 1 kHz and 4 kHz, the band the human ear is most
 *    sensitive to;
 *  - SCREECH puts two tones 57 Hz apart, which the ear hears as a rough beating
 *    rather than a note, plus a tritone on top. It is physically hard to ignore;
 *  - every profile keeps moving, so the brain cannot filter it out as background.
 *
 * Phase is accumulated per sample, so frequency sweeps stay clean with no clicks.
 */
class ToneSynth(
    private val profile: SoundProfile,
    private val drive: Double = 1.0,
    rampSeconds: Double = 0.0
) {

    /** Never below the short pop-guard ramp; longer when the alarm asks for a gentle start. */
    private val ramp: Double = if (rampSeconds > MIN_RAMP_SECONDS) rampSeconds else MIN_RAMP_SECONDS
    private val rampFloor: Double = if (rampSeconds > MIN_RAMP_SECONDS) 0.08 else 0.34

    private var sampleIndex: Long = 0
    private var phase1 = 0.0
    private var phase2 = 0.0
    private var phase3 = 0.0

    /** Fills [out] with [count] mono 16 bit samples. */
    fun render(out: ShortArray, count: Int) {
        for (i in 0 until count) {
            val t = sampleIndex.toDouble() / SAMPLE_RATE
            val value = when (profile) {
                SoundProfile.SCREECH -> screech(t)
                SoundProfile.SIREN -> siren(t)
                SoundProfile.STAB -> stab(t)
                SoundProfile.KLAXON -> klaxon(t)
                SoundProfile.AIRHORN -> airhorn(t)
                SoundProfile.DEEP -> deep(t)
                SoundProfile.SYSTEM -> screech(t) // never used, the player picks MediaPlayer
            }
            val shaped = clip(value * drive) * rampGain(t) * PEAK
            out[i] = shaped.toInt().toShort()
            sampleIndex++
        }
    }

    /**
     * Comes up from a third of full level to full level over [RAMP_SECONDS].
     * Long enough not to damage a cheap phone speaker or your ears, short enough
     * that you are awake before it finishes.
     */
    private fun rampGain(t: Double): Double =
        if (t >= ramp) 1.0 else rampFloor + (1.0 - rampFloor) * (t / ramp)

    // --- profiles -------------------------------------------------------------

    /** Two tones 57 Hz apart beating against each other, with a tritone on top. */
    private fun screech(t: Double): Double {
        advance(1000.0, 1057.0, 1414.0)
        val gate = if ((t % 1.7) > 1.52) 0.0 else 1.0 // short stutter so it never becomes a drone
        return gate * (0.52 * square(phase1) + 0.52 * square(phase2) + 0.24 * square(phase3))
    }

    /** Square wave sweeping 600 Hz up to 1900 Hz and back, roughly 1.4 s a cycle. */
    private fun siren(t: Double): Double {
        val u = (t / 1.4) % 1.0
        val triangle = if (u < 0.5) u * 2.0 else (1.0 - u) * 2.0
        val f = 600.0 + 1300.0 * triangle
        advance(f, f * 1.5, f * 2.0)
        return 0.78 * square(phase1) + 0.3 * square(phase2) + 0.14 * square(phase3)
    }

    /** 3 kHz pulses, twelve a second. The most attention grabbing of the set. */
    private fun stab(t: Double): Double {
        advance(3000.0, 1500.0, 4200.0)
        val env = if (((t * 12.0) % 1.0) < 0.45) 1.0 else 0.0
        return env * (0.62 * square(phase1) + 0.38 * square(phase2) + 0.18 * square(phase3))
    }

    /** Hard two note honk. */
    private fun klaxon(t: Double): Double {
        val high = ((t % 0.36) >= 0.18)
        val f = if (high) 660.0 else 440.0
        advance(f, f * 2.0, f * 3.0)
        return 0.6 * square(phase1) + 0.3 * square(phase2) + 0.2 * square(phase3)
    }

    /** Three detuned saws pushed into clipping. */
    private fun airhorn(t: Double): Double {
        val wobble = 1.0 + 0.012 * kotlin.math.sin(2.0 * PI * 5.5 * t)
        advance(238.0 * wobble, 301.0 * wobble, 359.0 * wobble)
        val raw = 0.5 * saw(phase1) + 0.38 * saw(phase2) + 0.32 * saw(phase3)
        return raw * 2.3 // overdriven, then hard clipped
    }

    /** 520 Hz low tone: in smoke-alarm studies it wakes people from deep sleep better than a high pitch. */
    private fun deep(t: Double): Double {
        val u = (t / 2.8) % 1.0
        val tri = if (u < 0.5) u * 2.0 else (1.0 - u) * 2.0
        val f = 480.0 + 80.0 * tri
        advance(f, f * 1.5, f * 0.5)
        val gate = if ((t % 3.6) > 3.2) 0.0 else 1.0
        return gate * (0.7 * square(phase1) + 0.25 * square(phase2) + 0.3 * square(phase3))
    }

    // --- helpers --------------------------------------------------------------

    private fun advance(f1: Double, f2: Double, f3: Double) {
        phase1 = wrap(phase1 + TWO_PI * f1 / SAMPLE_RATE)
        phase2 = wrap(phase2 + TWO_PI * f2 / SAMPLE_RATE)
        phase3 = wrap(phase3 + TWO_PI * f3 / SAMPLE_RATE)
    }

    private fun wrap(p: Double): Double = if (p >= TWO_PI) p - TWO_PI else p

    private fun square(phase: Double): Double = if (phase < PI) 1.0 else -1.0

    private fun saw(phase: Double): Double = phase / PI - 1.0

    private fun clip(v: Double): Double = when {
        v > 1.0 -> 1.0
        v < -1.0 -> -1.0
        else -> v
    }

    companion object {
        const val SAMPLE_RATE = 44100
        private const val TWO_PI = 2.0 * PI
        private const val PEAK = 30000.0 // a little under Short.MAX_VALUE to avoid wrapping
        private const val MIN_RAMP_SECONDS = 1.3
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/body/Motion.kt`

```kotlin
package com.amrit.jaago.body

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sqrt

/** One reading of the accelerometer, in m/s², gravity included. [at] is in seconds. */
class Push(val at: Double, val x: Float, val y: Float, val z: Float) {
    val size: Double get() = sqrt((x * x + y * y + z * z).toDouble())
}

/** Watches the phone move and says how many times something was just done. */
interface Counter {
    /** How many more to count after this reading; nearly always 0. */
    fun feel(p: Push): Int
}

/**
 * The strength of the push, without its direction and without its shaking, compared
 * with what it was over the last seconds. That way it does not matter how the phone
 * is held, nor that no two phones agree on what 9.81 is.
 */
private class Strength(private val cut: Double, private val memory: Double, private val gravityOnly: Boolean) {
    private var last = Double.NaN
    private var one = 0.0
    private var two = 0.0
    private var rest = 0.0
    var dt = 0.0
        private set

    fun of(p: Push): Double {
        val m = p.size
        if (last.isNaN()) {
            val start = if (!gravityOnly || m in 8.8..10.8) m else GRAVITY
            one = start
            two = start
            rest = start
            last = p.at
            return 0.0
        }
        dt = (p.at - last).coerceIn(0.0, .1)
        last = p.at
        val k = 1 - exp(-2 * PI * cut * dt)
        one += (m - one) * k
        two += (one - two) * k
        rest += (two - rest) * dt / memory
        if (gravityOnly) rest = rest.coerceIn(9.2, 10.4)
        return two - rest
    }
}

/**
 * Squats. Standing up takes one broad push from the legs, and that push is what is
 * counted: its strength added up over its length. Tapping, turning or trembling the
 * phone gives short peaks that never add up to as much. Checked against 39 sets of
 * ten squats recorded with real phones (design/README.md).
 */
class SquatCounter : Counter {
    private val strength = Strength(cut = 1.6, memory = 5.0, gravityOnly = true)
    private var since = Double.NaN
    private var area = 0.0
    private var top = 0.0
    private var last = Double.NEGATIVE_INFINITY

    override fun feel(p: Push): Int {
        val a = strength.of(p)
        if (since.isNaN()) {
            if (a <= EDGE) return 0
            since = p.at
            area = 0.0
            top = 0.0
        }
        area += a * strength.dt
        top = maxOf(top, a)
        if (a >= EDGE) return 0
        val long = p.at - since
        since = Double.NaN
        if (area <= AREA || top <= PEAK || long <= SHORT || long >= LONG || p.at - last <= GAP) return 0
        last = p.at
        return 1
    }

    private companion object {
        const val EDGE = .15
        const val AREA = .4
        const val PEAK = .9
        const val SHORT = .3
        const val LONG = 2.6
        const val GAP = 1.0
    }
}

/**
 * Steps. Every step is one peak, and only peaks in the rhythm of walking count: the
 * first four are held back until the fourth has come, so that picking the phone up
 * is not a walk. Hard shaking is far stronger than any step and starts it all over.
 * Checked against walks whose steps were measured in the shoes (design/README.md).
 */
class StepCounter : Counter {
    private val strength = Strength(cut = 3.0, memory = 1.6, gravityOnly = false)
    private var up = false
    private var top = 0.0
    private var at = 0.0
    private var last = Double.NEGATIVE_INFINITY
    private var run = 0

    override fun feel(p: Push): Int {
        val a = strength.of(p)
        if (!up) {
            if (a > PEAK) {
                up = true
                top = a
                at = p.at
            }
            return 0
        }
        if (a > top) {
            top = a
            at = p.at
        }
        if (a > 0) return 0
        up = false
        val gap = at - last
        if (top > SHAKEN) {
            run = 0
            last = at
            return 0
        }
        if (gap < SHORT) {
            if (gap < SHORT / 2) last = at
            return 0
        }
        last = at
        run = if (gap < LONG) run + 1 else 1
        return if (run < IN_A_ROW) 0 else if (run == IN_A_ROW) IN_A_ROW else 1
    }

    private companion object {
        const val PEAK = .48
        const val SHAKEN = 8.0
        const val SHORT = .30
        const val LONG = 1.4
        const val IN_A_ROW = 4
    }
}

/**
 * Shakes. One shake is there and back again: the phone is thrown hard one way, then
 * hard the other way. Gravity is taken out first, so turning it over is not a shake.
 */
class ShakeCounter : Counter {
    private var last = Double.NaN
    private val down = DoubleArray(3)
    /** The throw that is going on: where it was strongest, and since when. */
    private val way = DoubleArray(3)
    private var since = Double.NEGATIVE_INFINITY
    private var turns = 0

    override fun feel(p: Push): Int {
        val now = doubleArrayOf(p.x.toDouble(), p.y.toDouble(), p.z.toDouble())
        if (last.isNaN()) {
            now.copyInto(down)
            last = p.at
            return 0
        }
        val k = 1 - exp(-(p.at - last).coerceIn(0.0, .1) / .4)
        last = p.at
        for (i in 0..2) {
            down[i] += (now[i] - down[i]) * k
            now[i] -= down[i]
        }
        val force = length(now)
        if (force < HARD) return 0
        val gap = p.at - since
        if (gap > SLOW) {
            // The first throw after a rest counts only once it has come back.
            turns = 0
        } else {
            val along = now[0] * way[0] + now[1] * way[1] + now[2] * way[2]
            if (along > -.35 * force * length(way)) {
                if (force > length(way)) now.copyInto(way)
                return 0
            }
            if (gap < FAST) return 0
            turns++
        }
        now.copyInto(way)
        since = p.at
        return if (turns > 0 && turns % 2 == 0) 1 else 0
    }

    private fun length(v: DoubleArray) = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])

    private companion object {
        const val HARD = 8.0
        const val FAST = .035
        const val SLOW = .6
    }
}

private const val GRAVITY = 9.81
```

---

## `app/src/main/java/com/amrit/jaago/body/Senses.kt`

```kotlin
package com.amrit.jaago.body

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow

/** What the phone can feel by itself. Neither of the two needs a permission. */
interface Senses {
    val hasLight: Boolean
    val hasMotion: Boolean

    /** How bright it is around the phone, in lux, every time that changes. */
    fun light(): Flow<Float>

    /** About fifty readings a second, for as long as somebody listens. */
    fun motion(): Flow<Push>
}

class PhoneSenses(context: Context) : Senses {

    private val manager = context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val eye: Sensor? = manager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val ear: Sensor? = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    override val hasLight: Boolean get() = eye != null
    override val hasMotion: Boolean get() = ear != null

    override fun light(): Flow<Float> = listen(eye, SensorManager.SENSOR_DELAY_UI) { it.values[0] }

    override fun motion(): Flow<Push> = listen(ear, SensorManager.SENSOR_DELAY_GAME) {
        Push(it.timestamp / 1e9, it.values[0], it.values[1], it.values[2])
    }

    private fun <T : Any> listen(sensor: Sensor?, rate: Int, read: (SensorEvent) -> T): Flow<T> = callbackFlow {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) { trySend(read(event)) }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (sensor != null) manager?.registerListener(listener, sensor, rate)
        awaitClose { manager?.unregisterListener(listener) }
    }.buffer(256)
}

/** Stands in for the sensors in pictures and tests. */
val LocalSenses = staticCompositionLocalOf<Senses?> { null }

@Composable
fun rememberSenses(): Senses {
    val pretend = LocalSenses.current
    val context = LocalContext.current
    return pretend ?: remember { PhoneSenses(context) }
}
```

---

## `app/src/main/java/com/amrit/jaago/challenge/MathChallenge.kt`

```kotlin
package com.amrit.jaago.challenge

import com.amrit.jaago.model.MathDifficulty
import kotlin.random.Random
import java.util.Locale

/**
 * Every question has a single whole number answer, so the keypad can stay numeric
 * and there is never an argument about rounding.
 *
 * Medium and hard lean on the arithmetic that actually turns up in competitive
 * exam papers: percentages, averages, ratios, simple interest, series.
 */
object MathChallenge {

    data class Question(val prompt: String, val answer: Int)

    fun generate(difficulty: MathDifficulty, random: Random = Random.Default): Question =
        when (difficulty) {
            MathDifficulty.EASY -> easy(random)
            MathDifficulty.MEDIUM -> medium(random)
            MathDifficulty.HARD -> hard(random)
        }

    // --- easy: you can do these with one eye open ------------------------------

    private fun easy(r: Random): Question = when (r.nextInt(4)) {
        0 -> {
            val a = r.nextInt(11, 90)
            val b = r.nextInt(11, 90)
            Question("$a + $b", a + b)
        }
        1 -> {
            val a = r.nextInt(35, 100)
            val b = r.nextInt(11, a - 5)
            Question("$a - $b", a - b)
        }
        2 -> {
            val a = r.nextInt(3, 10)
            val b = r.nextInt(3, 13)
            Question("$a x $b", a * b)
        }
        else -> {
            val a = r.nextInt(10, 45)
            val b = r.nextInt(10, 45)
            val c = r.nextInt(10, 45)
            Question("$a + $b + $c", a + b + c)
        }
    }

    // --- medium ---------------------------------------------------------------

    private fun medium(r: Random): Question = when (r.nextInt(6)) {
        0 -> {
            val a = r.nextInt(12, 30)
            val b = r.nextInt(3, 10)
            Question("$a x $b", a * b)
        }
        1 -> {
            val a = r.nextInt(120, 900)
            val b = r.nextInt(120, 900)
            Question("$a + $b", a + b)
        }
        2 -> {
            val q = r.nextInt(7, 20)
            val b = r.nextInt(3, 13)
            Question("${q * b} / $b", q)
        }
        3 -> {
            val percent = listOf(5, 10, 15, 20, 25, 40, 50, 60, 75).random(r)
            val base = r.nextInt(6, 46) * 20
            Question("$percent% of $base", base * percent / 100)
        }
        4 -> {
            val a = r.nextInt(15, 60)
            val b = r.nextInt(4, 13)
            val c = r.nextInt(3, 10)
            Question("$a + $b x $c", a + b * c)
        }
        else -> {
            val mean = r.nextInt(20, 61)
            // Small enough that the fourth number stays above zero.
            val d1 = r.nextInt(-6, 7)
            val d2 = r.nextInt(-6, 7)
            val d3 = r.nextInt(-6, 7)
            val n1 = mean + d1
            val n2 = mean + d2
            val n3 = mean + d3
            val n4 = 4 * mean - n1 - n2 - n3
            Question("Average of $n1, $n2, $n3 and $n4", mean)
        }
    }

    // --- hard -----------------------------------------------------------------

    private fun hard(r: Random): Question = when (r.nextInt(9)) {
        0 -> {
            val a = r.nextInt(12, 50)
            val b = r.nextInt(11, 40)
            Question("$a x $b", a * b)
        }
        1 -> {
            val a = r.nextInt(12, 40)
            val b = r.nextInt(8, 35)
            val c = r.nextInt(3, 10)
            // Never below zero: the keypad has no minus sign.
            val whole = (a + b) * c
            val d = r.nextInt(20, minOf(150, whole - 4))
            Question("($a + $b) x $c - $d", whole - d)
        }
        2 -> {
            val n = r.nextInt(13, 40)
            Question("$n squared", n * n)
        }
        3 -> {
            // Percentage rise, always a whole number.
            val base = r.nextInt(2, 13) * 50
            val percent = listOf(10, 20, 25, 30, 40, 50, 60).random(r)
            val after = base + base * percent / 100
            Question("A value rises from $base to $after. The rise is what per cent?", percent)
        }
        4 -> {
            val principal = r.nextInt(2, 21) * 1000
            val rate = r.nextInt(2, 13)
            val years = r.nextInt(2, 6)
            Question(
                "Simple interest on Rs ${"%,d".format(Locale.ENGLISH, principal)} at $rate% a year for $years years",
                principal * rate * years / 100
            )
        }
        5 -> {
            val r1 = r.nextInt(2, 8)
            val r2 = r.nextInt(2, 8) + r1
            val unit = r.nextInt(6, 40)
            val total = (r1 + r2) * unit
            Question("Divide $total in the ratio $r1 : $r2. The bigger share is", r2 * unit)
        }
        6 -> {
            val first = r.nextInt(3, 12)
            val step = r.nextInt(4, 15)
            val terms = (0..4).map { first + it * step }
            Question("Next term: ${terms.joinToString(", ")}, ?", first + 5 * step)
        }
        7 -> {
            val a = r.nextInt(12, 40)
            val b = r.nextInt(5, 20)
            val c = r.nextInt(6, 25)
            val d = r.nextInt(4, 15)
            if (a * b >= c * d) Question("$a x $b - $c x $d", a * b - c * d)
            else Question("$c x $d - $a x $b", c * d - a * b)
        }
        else -> {
            val p1 = listOf(10, 20, 25, 40, 50).random(r)
            val p2 = listOf(10, 20, 25, 40, 50).random(r)
            val n1 = r.nextInt(3, 21) * 20
            val n2 = r.nextInt(3, 21) * 20
            Question("$p1% of $n1 + $p2% of $n2", n1 * p1 / 100 + n2 * p2 / 100)
        }
    }

    /** A short line of text explaining what the tier involves, for the editor screen. */
    fun describe(difficulty: MathDifficulty): String = when (difficulty) {
        MathDifficulty.EASY -> "Two digit sums, small multiplication"
        MathDifficulty.MEDIUM -> "Three digit sums, percentages, averages, exact division"
        MathDifficulty.HARD -> "Two digit multiplication, ratios, simple interest, series, per cent change"
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/challenge/TypingChallenge.kt`

```kotlin
package com.amrit.jaago.challenge

import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.TypingDifficulty
import java.text.Normalizer
import java.util.Locale
import kotlin.random.Random

/**
 * Typing passages. Deliberately plain ASCII: no curly quotes, no dashes that need
 * a long press, nothing you cannot reach on a stock phone keyboard at five in the
 * morning.
 *
 * The passages are revision material rather than filler, so the punishment is at
 * least useful. You can add your own in Settings.
 */
object TypingChallenge {

    private val HARD = listOf(
        "Article 14 of the Constitution guarantees equality before the law and the equal protection of the laws to all persons within the territory of India.",
        "The Directive Principles of State Policy are contained in Part IV of the Constitution and are not enforceable by any court of law.",
        "The Finance Commission is a constitutional body under Article 280, constituted every fifth year to recommend how tax revenue is shared.",
        "A money bill can be introduced only in the Lok Sabha, and only on the recommendation of the President of India.",
        "The Fundamental Duties were added by the Forty Second Amendment Act of 1976, on the recommendation of the Swaran Singh Committee.",
        "The Election Commission of India is a permanent constitutional body established under Article 324 to conduct free and fair elections.",
        "The repo rate is the rate at which the Reserve Bank of India lends short term funds to commercial banks against government securities.",
        "The Western Ghats, a global biodiversity hotspot, run parallel to the western coast of India for about sixteen hundred kilometres.",
        "The Preamble declares India to be a sovereign, socialist, secular, democratic republic committed to justice, liberty, equality and fraternity.",
        "The Comptroller and Auditor General is appointed under Article 148 and audits all receipts and expenditure of the Union and the States.",
        "Retail inflation measured by the Consumer Price Index tracks the change in prices of a fixed basket of goods and services over time.",
        "The Tropic of Cancer passes through eight Indian states, among them Gujarat, Rajasthan, Madhya Pradesh, Jharkhand and West Bengal.",
        "Writs of habeas corpus, mandamus, prohibition, certiorari and quo warranto can be issued by the Supreme Court under Article 32.",
        "The National Green Tribunal was set up in 2010 to dispose of cases relating to environmental protection and the conservation of forests."
    )

    private val VERY_HARD = listOf(
        "The Constitution of India establishes a quasi federal polity in which the Union and the States draw their powers from the same instrument; the Seventh Schedule splits legislative subjects into the Union List, the State List and the Concurrent List, while residuary powers rest with Parliament under Article 248.",
        "Judicial review flows from Articles 13, 32 and 226 rather than from any single clause; in Kesavananda Bharati versus State of Kerala, decided in 1973, the Supreme Court held that Parliament may amend any part of the Constitution but cannot damage its basic structure.",
        "Monetary policy is framed by a six member Monetary Policy Committee chaired by the Governor of the Reserve Bank of India, which is mandated to hold retail inflation at four per cent, with a tolerance band of two percentage points on either side of that target.",
        "The Green Revolution of the middle nineteen sixties combined high yielding varieties of wheat and rice with assured irrigation, chemical fertiliser and guaranteed procurement prices; it ended recurrent famine, but it also widened regional disparity and drew down the groundwater of Punjab and Haryana.",
        "Under the Seventy Third Amendment Act of 1992 a three tier structure of village, intermediate and district panchayats became mandatory for every state with a population above twenty lakh, with one third of all seats and of the offices of chairperson reserved for women.",
        "The south west monsoon, which reaches the Kerala coast in the first week of June, is driven by the seasonal reversal of pressure over the Tibetan plateau and by the northward march of the intertropical convergence zone, and it delivers close to three quarters of the annual rainfall of the country.",
        "The Government of India Act of 1935 introduced provincial autonomy, ended dyarchy in the provinces and provided for a federation of British India and the princely states; the federal part never came into force, yet much of its administrative machinery was carried into the Constitution that took effect in 1950.",
        "Fiscal consolidation under the Fiscal Responsibility and Budget Management Act requires the Union government to cap its fiscal deficit, disclose contingent liabilities and publish a medium term expenditure framework, so that borrowing pays for capital formation rather than for routine revenue spending.",
        "Soil erosion in the Chambal badlands, salinity in the canal commands of Punjab and water logging in the Indo Gangetic plain are together a reminder that land degradation is not a single problem but a set of local failures of drainage, cropping choice and common property management."
    )

    /** Picks a passage. Your own passages win when you have switched them on. */
    fun pick(difficulty: TypingDifficulty, random: Random = Random.Default): String {
        val custom = if (AlarmStore.isReady && AlarmStore.useCustomPassages) {
            AlarmStore.customPassages.value
        } else {
            emptyList()
        }
        val pool = when {
            custom.isNotEmpty() -> custom
            difficulty == TypingDifficulty.VERY_HARD -> VERY_HARD
            else -> HARD
        }
        return tidy(pool[random.nextInt(pool.size)])
    }

    /** [count] paragraphs, different ones as long as there are enough. */
    fun draw(difficulty: TypingDifficulty, count: Int, random: Random = Random.Default): List<String> {
        val drawn = ArrayList<String>()
        var tries = 0
        while (drawn.size < count) {
            val next = pick(difficulty, random)
            if (next !in drawn || ++tries > 40) drawn += next
        }
        return drawn
    }

    /**
     * Notes copied from a book or a web page are full of marks that no phone
     * keyboard has: curly quotes, long dashes, bullets, arrows. Turned into what
     * can be typed, or the paragraph could never be finished.
     */
    fun tidy(text: String): String {
        val out = StringBuilder(text.length)
        for (c in Normalizer.normalize(text, Normalizer.Form.NFC)) {
            when (c) {
                '\u2018', '\u2019', '\u201A', '\u201B', '\u2032', '\u00B4', '`' -> out.append('\'')
                '\u201C', '\u201D', '\u201E', '\u201F', '\u2033', '\u00AB', '\u00BB' -> out.append('"')
                in '\u2010'..'\u2015', '\u2212', '\u2022', '\u25CF', '\u25AA', '\u25E6', '\u2023', '\u2043', '\u00B7' -> out.append('-')
                '\u2026' -> out.append("...")
                '\u2192', '\u21D2', '\u27A4', '\u25BA' -> out.append('>')
                '\u20B9' -> out.append("Rs ")
                '\u00D7' -> out.append('x')
                // Joiners matter in Devanagari and other Indian scripts.
                '\u200C', '\u200D' -> out.append(c)
                else -> when (Character.getType(c)) {
                    Character.CONTROL.toInt(), Character.SPACE_SEPARATOR.toInt(),
                    Character.LINE_SEPARATOR.toInt(), Character.PARAGRAPH_SEPARATOR.toInt() -> out.append(' ')
                    Character.FORMAT.toInt(), Character.SURROGATE.toInt(), Character.PRIVATE_USE.toInt(),
                    Character.UNASSIGNED.toInt(), Character.OTHER_SYMBOL.toInt() -> Unit
                    else -> out.append(c)
                }
            }
        }
        return out.toString().trim().replace(whitespace, " ")
    }

    fun sample(difficulty: TypingDifficulty): String =
        if (difficulty == TypingDifficulty.VERY_HARD) VERY_HARD.first() else HARD.first()

    fun describe(difficulty: TypingDifficulty): String = when (difficulty) {
        TypingDifficulty.HARD -> "One long sentence, around 140 characters"
        TypingDifficulty.VERY_HARD -> "A dense passage of 250 to 330 characters, with commas and semicolons"
    }

    // --- checking -------------------------------------------------------------

    private val whitespace = Regex("\\s+")

    fun normalise(text: String, strictCase: Boolean): String {
        val collapsed = tidy(text)
        return if (strictCase) collapsed else collapsed.lowercase(Locale.ENGLISH)
    }

    fun isComplete(typed: String, target: String, strictCase: Boolean): Boolean =
        normalise(typed, strictCase) == normalise(target, strictCase)

    /** Character level check used to colour the text as it is typed. */
    fun charMatches(typed: Char, target: Char, strictCase: Boolean): Boolean {
        val t = plain(typed)
        return if (strictCase) t == target else t.lowercaseChar() == target.lowercaseChar()
    }

    /** Some keyboards turn quotes and dashes into the printed kind while you type. */
    private fun plain(c: Char): Char = when (c) {
        '\u2018', '\u2019', '\u00B4', '`' -> '\''
        '\u201C', '\u201D' -> '"'
        '\u2013', '\u2014', '\u2212' -> '-'
        '\u00A0', '\n', '\t' -> ' '
        else -> c
    }

    /** How many leading characters are still correct. Drives the progress bar. */
    fun correctPrefixLength(typed: String, target: String, strictCase: Boolean): Int {
        var i = 0
        while (i < typed.length && i < target.length && charMatches(typed[i], target[i], strictCase)) i++
        return i
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/check/NightCheck.kt`

```kotlin
package com.amrit.jaago.check

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.amrit.jaago.alarm.AlarmNotifications
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now

/**
 * Looks at the phone in the evening, while there is still time to fix something.
 * It runs when the phone is plugged in, and once more about eight hours before the
 * alarm for people who do not charge at night. It only speaks when something is wrong.
 */
object NightCheck {

    private const val JOB_ID = 7001
    private const val EIGHT_HOURS = 8 * 3_600_000L
    private const val TONIGHT = 14 * 3_600_000L

    /** Called whenever the alarms change. Cheap, and safe before the first unlock. */
    fun plan(context: Context) {
        runCatching { planJob(context) }
        runCatching { planAlarm(context) }
    }

    private fun wanted(): Boolean = AlarmStore.nightCheck && AlarmScheduler.nextUp() != null

    private fun planJob(context: Context) {
        val jobs = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
        if (!wanted()) {
            jobs.cancel(JOB_ID)
            return
        }
        if (jobs.getPendingJob(JOB_ID) != null) return
        jobs.schedule(
            JobInfo.Builder(JOB_ID, ComponentName(context, NightCheckJob::class.java))
                .setRequiresCharging(true)
                .setPeriodic(4 * 3_600_000L)
                .setPersisted(true)
                .build()
        )
    }

    private fun planAlarm(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val operation = PendingIntent.getBroadcast(
            context, 7002, Intent(context, NightCheckReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val next = AlarmScheduler.nextUp()?.second
        val at = (next ?: 0L) - EIGHT_HOURS
        if (!AlarmStore.nightCheck || next == null || at <= Now.millis()) {
            am.cancel(operation)
            return
        }
        // Inexact on purpose: this one does not have to be on the minute.
        am.setWindow(AlarmManager.RTC_WAKEUP, at, 20 * 60_000L, operation)
    }

    /** Checks tonight's alarm. Returns what is wrong, if anything. */
    fun run(context: Context, now: Long = Now.millis()): List<Check> {
        AlarmStore.init(context)
        if (!AlarmStore.nightCheck) return emptyList()
        val (alarm, at) = AlarmScheduler.nextUp(now) ?: return emptyList()
        if (at - now > TONIGHT) return emptyList()
        val wrong = ReadyCheck.run(context, alarm, at, now).filter { !it.ok }
        AlarmStore.lastCheck = now
        if (wrong.isEmpty()) {
            AlarmNotifications.clearWarning(context)
        } else if (AlarmStore.warnedFor != at) {
            AlarmStore.warnedFor = at
            val time = alarm.clockFull(AlarmNotifications.is24(context))
            AlarmNotifications.warnTonight(
                context,
                "Your $time alarm needs you",
                wrong.first().warning +
                    if (wrong.size > 1) " And ${wrong.size - 1} more to fix." else ""
            )
        }
        return wrong
    }
}

/** Runs when the phone is charging. */
class NightCheckJob : JobService() {
    override fun onStartJob(params: JobParameters?): Boolean {
        runCatching {
            NightCheck.run(this)
            // While we are here: put every alarm back in case the system lost one.
            AlarmScheduler.rescheduleAll(this)
        }
        return false
    }

    override fun onStopJob(params: JobParameters?): Boolean = false
}

/** Runs about eight hours before the alarm. */
class NightCheckReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        runCatching { NightCheck.run(context) }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/check/ReadyCheck.kt`

```kotlin
package com.amrit.jaago.check

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Now
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.scan.Spots
import kotlin.math.ceil

/** Where a tap on a failed check leads. */
enum class Fix { NONE, LOCK_SCREEN, EXACT, VOLUME, CAMERA, PICTURE, DO_NOT_DISTURB, AUTO_START }

/** One line of the evening check. [detail] is the state in plain words. */
data class Check(
    val icon: Int,
    val title: String,
    val detail: String,
    val ok: Boolean,
    val fix: Fix = Fix.NONE,
    /** What to say in a notification, when this is the thing that is wrong. */
    val warning: String = detail
)

/** Everything that could keep tomorrow's alarm from waking you, looked at one by one. */
object ReadyCheck {

    fun run(context: Context, alarm: Alarm, ringsAt: Long, now: Long = Now.millis()): List<Check> = listOfNotNull(
        lockScreen(context),
        exact(context, ringsAt),
        volume(context, alarm),
        camera(context, alarm),
        picture(context, alarm),
        battery(context, alarm, ringsAt, now),
        doNotDisturb(context),
        restart()
    )

    private fun lockScreen(context: Context): Check {
        val p = Perms.read(context)
        val ok = p.notifications && p.overlay && p.fullScreen
        return Check(
            R.drawable.ic_mobile_fill, "Lock screen",
            when {
                ok -> "Opens by itself when it rings"
                !p.notifications -> "Notifications are switched off"
                !p.overlay -> "“Display over other apps” is off"
                else -> "Full screen is switched off"
            },
            ok, Fix.LOCK_SCREEN,
            "It may ring without showing up on the screen."
        )
    }

    private fun exact(context: Context, ringsAt: Long): Check {
        val allowed = AlarmScheduler.canScheduleExact(context)
        val system = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        var next = runCatching { system.nextAlarmClock?.triggerTime }.getOrNull()
        if (allowed && (next == null || next > ringsAt)) {
            // Android lost it. Put it back and look again.
            AlarmScheduler.rescheduleAll(context)
            next = runCatching { system.nextAlarmClock?.triggerTime }.getOrNull()
        }
        val armed = next != null && next <= ringsAt
        return Check(
            R.drawable.ic_alarm_on_fill, "Exact alarms",
            when {
                !allowed -> "Off, so it can ring late"
                !armed -> "Android has not stored the alarm"
                else -> "Rings on the minute"
            },
            allowed && armed, Fix.EXACT,
            "Android may ring it late. Allow exact alarms."
        )
    }

    private fun volume(context: Context, alarm: Alarm): Check {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val fixed = runCatching { am.isVolumeFixed }.getOrDefault(false)
        val quiet = alarm.volumePercent < 40
        return Check(
            R.drawable.ic_volume_up_fill, "Volume",
            when {
                fixed -> "This phone does not let apps raise it"
                quiet -> "Only ${alarm.volumePercent}% when it rings"
                alarm.volumePercent >= 100 -> "Goes to full when it rings"
                else -> "Goes to ${alarm.volumePercent}% when it rings"
            },
            !fixed && !quiet, Fix.VOLUME,
            "Its volume is set to only ${alarm.volumePercent}%."
        )
    }

    /**
     * Only for an alarm with something to show to the camera. Somebody who answered
     * "Only this time" when saving it has to be told: Android takes that back within minutes.
     */
    private fun camera(context: Context, alarm: Alarm): Check? {
        val eyes = alarm.challenges.filter { it.usesCamera }.distinctBy { it.typeId }
        if (eyes.isEmpty()) return null
        val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        return Check(
            if (eyes[0] is ChallengeSpec.Barcode) R.drawable.ic_barcode_scanner else R.drawable.ic_photo_camera_fill, "Camera",
            when {
                !ok -> "Not allowed. Choose “While using the app”"
                eyes.size > 1 -> "Ready for ${eyes.size} of your missions"
                eyes[0] is ChallengeSpec.Barcode -> "Can read your code"
                eyes[0] is ChallengeSpec.PhotoSpot -> "Can see your photo spot"
                else -> "Can see what you find"
            },
            ok, Fix.CAMERA,
            "The camera is not allowed, but one of your missions needs it."
        )
    }

    /** The evening's picture is kept as a file. Without it there is nothing to compare with. */
    private fun picture(context: Context, alarm: Alarm): Check? {
        val gone = alarm.challenges.any { it is ChallengeSpec.PhotoSpot && Spots.file(context, it.picture) == null }
        if (!gone || !AlarmStore.isUnlocked(context)) return null
        return Check(
            R.drawable.ic_image_fill, "Photo spot", "Its picture is gone", false, Fix.PICTURE,
            "The picture of your photo spot is gone. Take a new one."
        )
    }

    /** What an idle phone may use up overnight, with some to spare. */
    fun batteryNeeded(hours: Double): Int = ceil(5 + hours * 1.5).toInt().coerceAtMost(60)

    private fun battery(context: Context, alarm: Alarm, ringsAt: Long, now: Long): Check {
        val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = status?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = status?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else 100
        val charging = (status?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        val enough = charging || percent >= batteryNeeded((ringsAt - now) / 3_600_000.0)
        return Check(
            if (enough) R.drawable.ic_battery_charging_full_fill else R.drawable.ic_battery_alert_fill,
            "Battery $percent%",
            when {
                charging -> "Charging"
                enough -> if (alarm.hour < 12) "Enough until morning" else "Enough until it rings"
                else -> "May run out before it rings. Plug in"
            },
            enough, Fix.NONE,
            "The battery is at $percent% and may run out first. Plug the phone in."
        )
    }

    private fun doNotDisturb(context: Context): Check {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val filter = runCatching { nm.currentInterruptionFilter }.getOrDefault(NotificationManager.INTERRUPTION_FILTER_ALL)
        val alarmsAllowed = if (filter == NotificationManager.INTERRUPTION_FILTER_PRIORITY && Build.VERSION.SDK_INT >= 30) {
            runCatching {
                nm.consolidatedNotificationPolicy.priorityCategories and
                    NotificationManager.Policy.PRIORITY_CATEGORY_ALARMS != 0
            }.getOrDefault(true)
        } else {
            true
        }
        val ok = filter != NotificationManager.INTERRUPTION_FILTER_NONE && alarmsAllowed
        return Check(
            R.drawable.ic_do_not_disturb_off_fill, "Do Not Disturb",
            when {
                filter == NotificationManager.INTERRUPTION_FILTER_NONE -> "Total silence is on. It mutes alarms too"
                !alarmsAllowed -> "It is on and alarms are not let through"
                else -> "Arise can ring through it"
            },
            ok, Fix.DO_NOT_DISTURB,
            "Do Not Disturb is set to mute alarms too."
        )
    }

    private fun restart(): Check {
        val needsAutoStart = Perms.oem() != null && !AlarmStore.oemStepConfirmed
        val ok = AlarmStore.hasMoved && !needsAutoStart
        return Check(
            R.drawable.ic_restart_alt, "Phone restart",
            when {
                !AlarmStore.hasMoved -> "Unlock the phone once first"
                needsAutoStart -> "Allow auto-start, so it rings after one"
                else -> "Still rings, even before you unlock"
            },
            ok, Fix.AUTO_START,
            "Allow auto-start, or it will not ring if the phone restarts."
        )
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/model/Alarm.kt`

```kotlin
package com.amrit.jaago.model

import com.amrit.jaago.ui.scene.Dawn
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

/** The noise that gets made. All of them except SYSTEM are generated on the fly. */
enum class SoundProfile(
    val id: String,
    val title: String,
    val blurb: String
) {
    SCREECH("screech", "Dissonant screech", "Two clashing tones. The worst."),
    SIREN("siren", "Rising siren", "Up and down, like an air raid."),
    STAB("stab", "Pulse stab", "Hard pulses, right in the ear."),
    KLAXON("klaxon", "Klaxon", "A two-note factory horn."),
    AIRHORN("airhorn", "Air horn", "A fat blast, like at a stadium."),
    DEEP("deep", "Deep 520 Hz siren", "A low tone tuned for deep sleep."),
    SYSTEM("system", "The phone’s own tone", "Your usual ringtone. Merciful.");

    companion object {
        fun from(id: String?): SoundProfile = values().firstOrNull { it.id == id } ?: SCREECH
    }
}

/** The gentle sound that plays for the first minute before the siren. */
enum class GentleSound(val id: String, val title: String, val blurb: String) {
    BELLS("bells", "Temple bells", "A slow bell at dawn, with the echo of a stone temple."),
    TANPURA("tanpura", "Tanpura drone", "The drone of a tanpura: calm, steady, and rising."),
    RAGA("raga", "Raga Bhairav", "Flute and tanpura. The raga of daybreak.");

    companion object {
        fun from(id: String?): GentleSound = values().firstOrNull { it.id == id } ?: BELLS
    }
}

/** Ambient sounds for wind-down. Each is a loopable procedural texture. */
enum class AmbientSound(val id: String, val title: String) {
    RAIN("rain", "Rain"),
    RIVER("river", "River"),
    TANPURA("tanpura", "Tanpura"),
    FOREST("forest", "Forest"),
    FAN("fan", "Fan");

    companion object {
        fun from(id: String?): AmbientSound? = values().firstOrNull { it.id == id }
    }
}

data class Alarm(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val enabled: Boolean = true,
    /** java.util.Calendar day-of-week values (1 = Sunday .. 7 = Saturday). Empty means one-shot. */
    val days: Set<Int> = emptySet(),
    val sound: SoundProfile = SoundProfile.SCREECH,
    val vibrate: Boolean = true,
    /** Alarm stream volume while ringing, as a percentage of the phone's maximum. */
    val volumePercent: Int = 100,
    /** Drives the synthesised tone harder into clipping, which sounds louder. */
    val extraLoud: Boolean = true,
    /** Created from the Quick alarm sheet; deleted once it has rung. */
    val isQuick: Boolean = false,
    val snoozeMinutes: Int = 0,
    val maxSnoozes: Int = 2,
    val challenges: List<ChallengeSpec> = emptyList(),
    val autoSilenceMinutes: Int = 15,
    val strictTyping: Boolean = false,
    /** "auto" for the painted landscape, or "photo:<file>" for the user's own picture. */
    val wallpaper: String = "auto",
    /** Seconds over which the sound climbs from quiet to full. 0 means straight in. */
    val rampSeconds: Int = 0,
    /** One minute of gentle sound before the siren. */
    val gentleFirst: Boolean = false,
    val gentleSound: GentleSound = GentleSound.BELLS,
    /** TTS speaks the time and targets when the alarm rings. */
    val speakTime: Boolean = false,
    /** Camera torch flashes while the alarm rings. */
    val flashTorch: Boolean = false,
    /** Force sound through the speaker, never earphones. */
    val speakerOnly: Boolean = true,
    /** Check five minutes after waking; re-ring if no answer. */
    val stillUpCheck: Boolean = false,
    val dawn: Dawn = Dawn.HIMALAYA
) {
    val snoozeEnabled: Boolean get() = snoozeMinutes > 0 && maxSnoozes > 0

    val minuteOfDay: Int get() = hour * 60 + minute

    /** The user's own picture, or null when the painted landscape is used. */
    val photo: String? get() = wallpaper.takeIf { it.startsWith(PHOTO_PREFIX) }

    /**
     * What has to be solved this time. Every snooze already used costs one more
     * question: added to the maths or the quiz if there is one, otherwise a
     * short maths mission of its own at the start.
     */
    fun missionsAfter(snoozesUsed: Int): List<ChallengeSpec> {
        if (snoozesUsed <= 0) return challenges
        val index = challenges.indexOfFirst { it is ChallengeSpec.Maths }.takeIf { it >= 0 }
            ?: challenges.indexOfFirst { it is ChallengeSpec.Quiz }
        if (index < 0) return listOf(ChallengeSpec.Maths(MathDifficulty.MEDIUM, snoozesUsed)) + challenges
        return challenges.mapIndexed { i, c ->
            when {
                i != index -> c
                c is ChallengeSpec.Maths -> c.copy(count = c.count + snoozesUsed)
                c is ChallengeSpec.Quiz -> c.copy(count = c.count + snoozesUsed)
                else -> c
            }
        }
    }

    /** "5:30" in 12 hour mode, "05:30" in 24 hour mode. */
    fun clockMain(is24: Boolean): String =
        if (is24) String.format(Locale.ENGLISH, "%02d:%02d", hour, minute)
        else String.format(Locale.ENGLISH, "%d:%02d", if (hour % 12 == 0) 12 else hour % 12, minute)

    /** "am" / "pm", or empty in 24 hour mode. */
    fun clockSuffix(is24: Boolean): String = if (is24) "" else if (hour < 12) "am" else "pm"

    fun clockFull(is24: Boolean): String =
        clockMain(is24) + clockSuffix(is24).let { if (it.isEmpty()) "" else " $it" }

    /** "Mon to Fri", "Every Sunday", "Mon, Wed, Fri": short enough for one line of a list. */
    fun daysText(): String {
        val on = DAY_ORDER.filter { it in days }
        val names = on.map { shortDayName(it) }
        // The first day of an unbroken run, also one that goes round the weekend.
        val start = on.singleOrNull { DAY_ORDER[(DAY_ORDER.indexOf(it) + 6) % 7] !in days }
        return when {
            on.isEmpty() -> "Once"
            on.size == 7 -> "Every day"
            on.size == 1 -> "Every " + longDayName(on[0])
            on.size == 2 -> names.joinToString(" and ")
            on.size == 6 && start != Calendar.MONDAY && start != Calendar.TUESDAY ->
                "Every day but " + shortDayName(DAY_ORDER.first { it !in days })
            start != null -> shortDayName(start) + " to " + shortDayName(DAY_ORDER[(DAY_ORDER.indexOf(start) + on.size - 1) % 7])
            on.size == 3 -> names.joinToString(", ")
            on.size == 4 -> names.joinToString(" ")
            else -> "All but " + DAY_ORDER.filter { it !in days }.joinToString(" and ") { shortDayName(it) }
        }
    }

    companion object {
        const val MAX_MISSIONS = 5
        const val PHOTO_PREFIX = "photo:"

        /** The ten-second test ring. Never stored in the list of alarms. */
        const val TEST_ID = 0

        /** Sunday first, the way the week is laid out on screen. */
        val DISPLAY_ORDER = listOf(
            Calendar.SUNDAY, Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
            Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY
        )

        val DAY_ORDER = listOf(
            Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY,
            Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY
        )
        val WEEKDAYS = setOf(
            Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY
        )
        val WEEKEND = setOf(Calendar.SATURDAY, Calendar.SUNDAY)

        fun letterDayName(day: Int): String = when (day) {
            Calendar.MONDAY -> "M"
            Calendar.TUESDAY -> "T"
            Calendar.WEDNESDAY -> "W"
            Calendar.THURSDAY -> "T"
            Calendar.FRIDAY -> "F"
            Calendar.SATURDAY -> "S"
            else -> "S"
        }

        fun shortDayName(day: Int): String = when (day) {
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            else -> "Sun"
        }

        fun longDayName(day: Int): String = when (day) {
            Calendar.MONDAY -> "Monday"
            Calendar.TUESDAY -> "Tuesday"
            Calendar.WEDNESDAY -> "Wednesday"
            Calendar.THURSDAY -> "Thursday"
            Calendar.FRIDAY -> "Friday"
            Calendar.SATURDAY -> "Saturday"
            else -> "Sunday"
        }
    }
}

/** A line in the wake-up log, so you can see how long it actually takes you to get up. */
data class WakeEvent(
    /** When this ring started. */
    val atMillis: Long,
    val label: String,
    val outcome: String,
    val secondsTaken: Int,
    /** When the alarm first rang that morning, before any snooze. */
    val firstRingMillis: Long = atMillis
) {
    val woke: Boolean get() = outcome.startsWith("Woke")
    val missed: Boolean get() = outcome.startsWith("Missed")

    /** The moment the noise was beaten. */
    val upMillis: Long get() = atMillis + secondsTaken * 1000L

    /** From the first ring to standing up, snoozes included. */
    val secondsToGetUp: Int get() = ((upMillis - firstRingMillis) / 1000L).toInt().coerceAtLeast(0)
}

// ---------------------------------------------------------------------------
// JSON (hand written on purpose: no annotation processor, nothing to go stale)
// ---------------------------------------------------------------------------

object AlarmJson {

    fun alarmToJson(a: Alarm): JSONObject {
        val o = JSONObject()
        o.put("id", a.id)
        o.put("hour", a.hour)
        o.put("minute", a.minute)
        o.put("label", a.label)
        o.put("enabled", a.enabled)
        o.put("days", JSONArray().also { arr -> a.days.sorted().forEach { arr.put(it) } })
        o.put("sound", a.sound.id)
        o.put("vibrate", a.vibrate)
        o.put("volumePercent", a.volumePercent)
        o.put("extraLoud", a.extraLoud)
        o.put("isQuick", a.isQuick)
        o.put("snoozeMinutes", a.snoozeMinutes)
        o.put("maxSnoozes", a.maxSnoozes)
        o.put("autoSilenceMinutes", a.autoSilenceMinutes)
        o.put("strictTyping", a.strictTyping)
        o.put("wallpaper", a.wallpaper)
        o.put("rampSeconds", a.rampSeconds)
        o.put("gentleFirst", a.gentleFirst)
        o.put("gentleSound", a.gentleSound.id)
        o.put("speakTime", a.speakTime)
        o.put("flashTorch", a.flashTorch)
        o.put("speakerOnly", a.speakerOnly)
        o.put("stillUpCheck", a.stillUpCheck)
        o.put("dawn", a.dawn.name)
        val ch = JSONArray()
        a.challenges.forEach { ch.put(MissionJson.write(it)) }
        o.put("challenges", ch)
        return o
    }

    fun alarmFromJson(o: JSONObject): Alarm {
        val days = mutableSetOf<Int>()
        o.optJSONArray("days")?.let { arr ->
            for (i in 0 until arr.length()) days.add(arr.optInt(i))
        }
        val challenges = mutableListOf<ChallengeSpec>()
        o.optJSONArray("challenges")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { c -> MissionJson.read(c)?.let { challenges.add(it) } }
            }
        }
        return Alarm(
            id = o.optInt("id"),
            hour = o.optInt("hour").coerceIn(0, 23),
            minute = o.optInt("minute").coerceIn(0, 59),
            label = o.optString("label", ""),
            enabled = o.optBoolean("enabled", true),
            days = days,
            sound = SoundProfile.from(o.optString("sound")),
            vibrate = o.optBoolean("vibrate", true),
            volumePercent = o.optInt("volumePercent", 100).coerceIn(10, 100),
            extraLoud = o.optBoolean("extraLoud", true),
            isQuick = o.optBoolean("isQuick", false),
            snoozeMinutes = o.optInt("snoozeMinutes", 0),
            maxSnoozes = o.optInt("maxSnoozes", 2),
            challenges = challenges,
            autoSilenceMinutes = o.optInt("autoSilenceMinutes", 15),
            strictTyping = o.optBoolean("strictTyping", false),
            wallpaper = o.optString("wallpaper", "auto").ifBlank { "auto" },
            rampSeconds = o.optInt("rampSeconds", 0).coerceIn(0, 300),
            gentleFirst = o.optBoolean("gentleFirst", false),
            gentleSound = GentleSound.from(o.optString("gentleSound")),
            speakTime = o.optBoolean("speakTime", false),
            flashTorch = o.optBoolean("flashTorch", false),
            speakerOnly = o.optBoolean("speakerOnly", true),
            stillUpCheck = o.optBoolean("stillUpCheck", false),
            dawn = Dawn.byName(o.optString("dawn", null))
        )
    }

    fun eventToJson(e: WakeEvent): JSONObject = JSONObject()
        .put("at", e.atMillis)
        .put("label", e.label)
        .put("outcome", e.outcome)
        .put("seconds", e.secondsTaken)
        .put("first", e.firstRingMillis)

    fun eventFromJson(o: JSONObject): WakeEvent = WakeEvent(
        atMillis = o.optLong("at"),
        label = o.optString("label", ""),
        outcome = o.optString("outcome", ""),
        secondsTaken = o.optInt("seconds", 0),
        firstRingMillis = o.optLong("first", o.optLong("at"))
    )
}
```

---

## `app/src/main/java/com/amrit/jaago/model/AlarmStore.kt`

```kotlin
package com.amrit.jaago.model

import android.content.Context
import android.content.SharedPreferences
import android.os.UserManager
import android.util.Log
import com.amrit.jaago.challenge.TypingChallenge
import com.amrit.jaago.sky.Place
import com.amrit.jaago.sky.Places
import com.amrit.jaago.ui.scene.Dawn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Everything is kept in one SharedPreferences file as JSON. There are at most a
 * few dozen alarms, so a database would only add build complexity.
 *
 * The file lives in device-protected storage. That is the part of the phone that
 * can be read after a restart, before anybody has typed the PIN, so an alarm set
 * for 5:00 still rings when the phone restarted itself at 3:00. Versions before
 * the redesign kept the file in the ordinary storage; it is copied over once.
 *
 * init() is called from JaagoApp.onCreate(), which Android always runs before any
 * activity, service or broadcast receiver in this process.
 */
object AlarmStore {

    private const val FILE = "jaago_store"
    private const val KEY_MOVED = "moved_to_device_storage"
    private const val KEY_ALARMS = "alarms"
    private const val KEY_NEXT_ID = "next_id"
    private const val KEY_HISTORY = "history"
    private const val KEY_PASSAGES = "custom_passages"
    private const val KEY_USE_CUSTOM = "use_custom_passages"
    private const val KEY_TARGETS = "targets"
    private const val SNOOZE_PREFIX = "snoozes_"
    private const val HISTORY_LIMIT = 400

    private var opened: SharedPreferences? = null
    private val prefs: SharedPreferences get() = checkNotNull(opened) { "AlarmStore.init() has not run yet" }

    private val _alarms = MutableStateFlow<List<Alarm>>(emptyList())
    val alarms: StateFlow<List<Alarm>> = _alarms.asStateFlow()

    private val _history = MutableStateFlow<List<WakeEvent>>(emptyList())
    val history: StateFlow<List<WakeEvent>> = _history.asStateFlow()

    private val _customPassages = MutableStateFlow<List<String>>(emptyList())
    val customPassages: StateFlow<List<String>> = _customPassages.asStateFlow()

    private val _targets = MutableStateFlow<DayTargets?>(null)

    /** What was last written down as the day's targets. */
    val targets: StateFlow<DayTargets?> = _targets.asStateFlow()

    private val _changes = MutableStateFlow(0)

    /** Goes up when a one-off time (a snooze or a test) is set or dropped. */
    val changes: StateFlow<Int> = _changes.asStateFlow()

    val isReady: Boolean get() = opened != null

    /** False only when the phone restarted right after an update and was not unlocked yet. */
    val hasMoved: Boolean get() = isReady && prefs.getBoolean(KEY_MOVED, false)

    @Synchronized
    fun init(context: Context) {
        if (hasMoved) return
        val app = context.applicationContext ?: context
        val device = app.createDeviceProtectedStorageContext()
            .getSharedPreferences(FILE, Context.MODE_PRIVATE)
        if (!device.getBoolean(KEY_MOVED, false) && isUnlocked(app)) {
            copyOldStore(app, device)
        }
        opened = device
        _alarms.value = readAlarms()
        _history.value = readHistory()
        _customPassages.value = readPassages()
        _targets.value = DayTargets.from(prefs.getString(KEY_TARGETS, null))
        _place.value = Places.byName(prefs.getString(KEY_PLACE, null))
        _dawn.value = Dawn.byName(prefs.getString(KEY_DAWN, null))
    }

    /** Tests start every case with a fresh phone. */
    @androidx.annotation.VisibleForTesting
    fun forget() {
        opened = null
        _alarms.value = emptyList()
        _history.value = emptyList()
        _customPassages.value = emptyList()
        _targets.value = null
        _place.value = Places.default
        _dawn.value = Dawn.HIMALAYA
    }

    fun isUnlocked(context: Context): Boolean =
        (context.getSystemService(Context.USER_SERVICE) as? UserManager)?.isUserUnlocked ?: true

    /**
     * Copies, never deletes: the old file stays behind untouched. The alarms and
     * the "moved" mark are written in one commit, so a half finished copy cannot
     * be mistaken for a finished one.
     */
    private fun copyOldStore(app: Context, target: SharedPreferences) {
        val old = app.getSharedPreferences(FILE, Context.MODE_PRIVATE).all
        val edit = target.edit()
        old.forEach { (key, value) ->
            when (value) {
                is String -> edit.putString(key, value)
                is Int -> edit.putInt(key, value)
                is Long -> edit.putLong(key, value)
                is Boolean -> edit.putBoolean(key, value)
                is Float -> edit.putFloat(key, value)
                is Set<*> -> edit.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        edit.putBoolean(KEY_MOVED, true)
        if (!edit.commit()) Log.e("AriseStore", "Could not copy the alarms to device storage")
    }

    // ----- where the sun rises -----

    private const val KEY_PLACE = "place"
    private val _place = MutableStateFlow(Places.default)

    /** The city whose sunrise is used. Chosen by hand; the app never asks for location. */
    val place: StateFlow<Place> = _place.asStateFlow()

    fun setPlace(place: Place) {
        if (isReady) prefs.edit().putString(KEY_PLACE, place.name).apply()
        _place.value = place
    }

    // ----- which dawn the landscape shows -----

    private const val KEY_DAWN = "dawn"
    private val _dawn = MutableStateFlow(Dawn.HIMALAYA)
    val dawn: StateFlow<Dawn> = _dawn.asStateFlow()

    fun setDawn(dawn: Dawn) {
        if (isReady) prefs.edit().putString(KEY_DAWN, dawn.name).apply()
        _dawn.value = dawn
    }

    // ----- the moment each alarm was last armed for -----
    //
    // Lets the boot receiver notice that an alarm came and went while the phone
    // was switched off.

    private const val ARMED_PREFIX = "armed_at_"

    fun armedAt(alarmId: Int): Long = prefs.getLong(ARMED_PREFIX + alarmId, 0L)

    fun setArmedAt(alarmId: Int, at: Long) {
        if (armedAt(alarmId) != at) prefs.edit().putLong(ARMED_PREFIX + alarmId, at).apply()
    }

    fun clearArmedAt(alarmId: Int) {
        prefs.edit().remove(ARMED_PREFIX + alarmId).apply()
    }

    // ----- a ring that is still going on -----
    //
    // Written when an alarm starts to ring and removed when it is solved, snoozed
    // or gives up. If the process dies or somebody restarts the phone to get out
    // of the missions, it is still here afterwards and the alarm rings again.

    val ringingId: Int get() = prefs.getInt("ringing_id", -1)
    val ringingSince: Long get() = prefs.getLong("ringing_since", 0L)

    fun markRinging(alarmId: Int, since: Long) {
        prefs.edit().putInt("ringing_id", alarmId).putLong("ringing_since", since).commit()
    }

    fun clearRinging() {
        prefs.edit().remove("ringing_id").remove("ringing_since").apply()
    }

    /**
     * When this alarm's own time came this morning, before any snooze. 0 when it has
     * not, or when somebody only tries the alarm by hand.
     */
    fun firstRingAt(alarmId: Int): Long = prefs.getLong("first_ring_$alarmId", 0L)

    fun setFirstRingAt(alarmId: Int, at: Long) {
        prefs.edit().putLong("first_ring_$alarmId", at).apply()
    }

    fun clearFirstRing(alarmId: Int) {
        prefs.edit().remove("first_ring_$alarmId").apply()
    }

    /** True exactly once after the phone was switched off and on again. */
    fun noteBoot(bootCount: Int): Boolean {
        val seen = prefs.getInt("boot_count", -1)
        if (seen == bootCount) return false
        prefs.edit().putInt("boot_count", bootCount).commit()
        return seen != -1
    }

    // ----- night check -----

    /** The alarm time the last night-check warning was about, so it is said once. */
    var warnedFor: Long
        get() = if (isReady) prefs.getLong("night_warned_for", 0L) else 0L
        set(value) { if (isReady) prefs.edit().putLong("night_warned_for", value).apply() }

    /** When the phone was last looked over in the evening. */
    var lastCheck: Long
        get() = if (isReady) prefs.getLong("night_last_check", 0L) else 0L
        set(value) { if (isReady) prefs.edit().putLong("night_last_check", value).apply() }

    var nightCheck: Boolean
        get() = !isReady || prefs.getBoolean("night_check", true)
        set(value) { if (isReady) prefs.edit().putBoolean("night_check", value).apply() }

    /** Set once the first-run walk through the phone's permissions has been seen. */
    var welcomed: Boolean
        get() = isReady && (prefs.getBoolean("welcomed", false) || prefs.getBoolean("setup_dismissed", false))
        set(value) { if (isReady) prefs.edit().putBoolean("welcomed", value).apply() }

    // ----- alarms -----

    private fun readAlarms(): List<Alarm> {
        val raw = prefs.getString(KEY_ALARMS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val out = ArrayList<Alarm>(arr.length())
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { out.add(AlarmJson.alarmFromJson(it)) }
            }
            out.sortedWith(compareBy({ it.hour }, { it.minute }))
        } catch (t: Throwable) {
            emptyList()
        }
    }

    private fun writeAlarms(list: List<Alarm>) {
        val arr = JSONArray()
        list.forEach { arr.put(AlarmJson.alarmToJson(it)) }
        prefs.edit().putString(KEY_ALARMS, arr.toString()).apply()
        _alarms.value = list.sortedWith(compareBy({ it.hour }, { it.minute }))
    }

    fun all(): List<Alarm> = _alarms.value

    fun get(id: Int): Alarm? =
        if (id == Alarm.TEST_ID) testAlarm() else _alarms.value.firstOrNull { it.id == id }

    private fun testAlarm(): Alarm? = prefs.getString("test_alarm", null)?.let { raw ->
        runCatching { AlarmJson.alarmFromJson(JSONObject(raw)) }.getOrNull()
    }

    fun setTestAlarm(alarm: Alarm) {
        prefs.edit().putString("test_alarm", AlarmJson.alarmToJson(alarm.copy(id = Alarm.TEST_ID)).toString()).commit()
    }

    fun upsert(alarm: Alarm) {
        val current = _alarms.value.toMutableList()
        val index = current.indexOfFirst { it.id == alarm.id }
        if (index >= 0) current[index] = alarm else current.add(alarm)
        writeAlarms(current)
    }

    fun delete(id: Int) {
        writeAlarms(_alarms.value.filterNot { it.id == id })
        prefs.edit().remove(SNOOZE_PREFIX + id).remove(OVERRIDE_PREFIX + id).remove(ARMED_PREFIX + id)
            .remove("first_ring_$id").remove(SKIP_PREFIX + id).remove(ONE_OFF_PREFIX + id).apply()
    }

    fun newId(): Int {
        val next = prefs.getInt(KEY_NEXT_ID, 1)
        prefs.edit().putInt(KEY_NEXT_ID, next + 1).apply()
        return next
    }

    // ----- snooze bookkeeping (survives the process being killed between snoozes) -----

    fun snoozesUsed(alarmId: Int): Int = prefs.getInt(SNOOZE_PREFIX + alarmId, 0)

    fun noteSnoozeUsed(alarmId: Int) {
        prefs.edit().putInt(SNOOZE_PREFIX + alarmId, snoozesUsed(alarmId) + 1).apply()
    }

    fun resetSnoozes(alarmId: Int) {
        prefs.edit().remove(SNOOZE_PREFIX + alarmId).apply()
    }

    // ----- skip next / change time for one day -----
    //
    // A skip means "don't ring at the next scheduled occurrence". Stored as the
    // epoch day (millis / 86 400 000) of the day whose morning should be silent.
    // A one-off time replaces the hour and minute of one day only: the alarm rings
    // at a different time and then returns to its regular schedule.

    private const val SKIP_PREFIX = "skip_day_"
    private const val ONE_OFF_PREFIX = "one_off_"

    fun skipDay(alarmId: Int): Long = prefs.getLong(SKIP_PREFIX + alarmId, 0L)

    fun setSkipDay(alarmId: Int, epochDay: Long) {
        prefs.edit().putLong(SKIP_PREFIX + alarmId, epochDay).apply()
        _changes.value++
    }

    fun clearSkipDay(alarmId: Int) {
        if (skipDay(alarmId) == 0L) return
        prefs.edit().remove(SKIP_PREFIX + alarmId).apply()
        _changes.value++
    }

    /** Returns (epochDay, hour, minute) or null. */
    fun oneOff(alarmId: Int): Triple<Long, Int, Int>? {
        val raw = prefs.getString(ONE_OFF_PREFIX + alarmId, null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            Triple(o.getLong("d"), o.getInt("h"), o.getInt("m"))
        }.getOrNull()
    }

    fun setOneOff(alarmId: Int, epochDay: Long, hour: Int, minute: Int) {
        val o = JSONObject().put("d", epochDay).put("h", hour).put("m", minute)
        prefs.edit().putString(ONE_OFF_PREFIX + alarmId, o.toString()).apply()
        _changes.value++
    }

    fun clearOneOff(alarmId: Int) {
        if (prefs.getString(ONE_OFF_PREFIX + alarmId, null) == null) return
        prefs.edit().remove(ONE_OFF_PREFIX + alarmId).apply()
        _changes.value++
    }

    // ----- one-off firing times (snooze, "test in 1 minute") -----
    //
    // A snooze or a test re-arms the alarm's own PendingIntent at an unusual time.
    // If the process restarts before it fires, rescheduleAll() must put back that
    // time, not the alarm's regular one, or the snooze is silently lost.

    private const val OVERRIDE_PREFIX = "override_at_"

    fun overrideAt(alarmId: Int): Long = prefs.getLong(OVERRIDE_PREFIX + alarmId, 0L)

    fun setOverride(alarmId: Int, at: Long) {
        prefs.edit().putLong(OVERRIDE_PREFIX + alarmId, at).apply()
        _changes.value++
    }

    fun clearOverride(alarmId: Int) {
        if (overrideAt(alarmId) == 0L) return
        prefs.edit().remove(OVERRIDE_PREFIX + alarmId).apply()
        _changes.value++
    }

    // ----- personalisation -----

    var userName: String
        get() = if (isReady) prefs.getString("user_name", "") ?: "" else ""
        set(value) {
            if (isReady) prefs.edit().putString("user_name", value.trim().take(24)).apply()
        }

    // ----- phone setup -----

    /** The manufacturer auto-start screen cannot be read back, so the user ticks it. */
    var oemStepConfirmed: Boolean
        get() = isReady && prefs.getBoolean("oem_step_confirmed", false)
        set(value) {
            if (isReady) prefs.edit().putBoolean("oem_step_confirmed", value).apply()
        }

    // ----- wake-up log -----

    private fun readHistory(): List<WakeEvent> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val out = ArrayList<WakeEvent>(arr.length())
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { out.add(AlarmJson.eventFromJson(it)) }
            }
            out
        } catch (t: Throwable) {
            emptyList()
        }
    }

    fun logEvent(event: WakeEvent) {
        if (!isReady) return
        val list = (listOf(event) + _history.value).take(HISTORY_LIMIT)
        val arr = JSONArray()
        list.forEach { arr.put(AlarmJson.eventToJson(it)) }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
        _history.value = list
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
        _history.value = emptyList()
    }

    // ----- user supplied typing passages -----

    private fun readPassages(): List<String> {
        val raw = prefs.getString(KEY_PASSAGES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
        } catch (t: Throwable) {
            emptyList()
        }
    }

    fun addPassage(text: String) {
        val cleaned = TypingChallenge.tidy(text)
        if (cleaned.length < 20) return
        val list = _customPassages.value + cleaned
        savePassages(list)
    }

    fun removePassage(text: String) = savePassages(_customPassages.value.filterNot { it == text })

    private fun savePassages(list: List<String>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs.edit().putString(KEY_PASSAGES, arr.toString()).apply()
        _customPassages.value = list
    }

    var useCustomPassages: Boolean
        get() = isReady && prefs.getBoolean(KEY_USE_CUSTOM, false)
        set(value) {
            if (isReady) prefs.edit().putBoolean(KEY_USE_CUSTOM, value).apply()
        }

    // ----- what the missions leave behind -----

    fun setTargets(targets: DayTargets) {
        if (isReady) prefs.edit().putString(KEY_TARGETS, targets.toJson()).apply()
        _targets.value = targets
    }

    /** Which questions were asked and which come back, as JSON. */
    var quizMemory: String
        get() = if (isReady) prefs.getString("quiz_memory", "").orEmpty() else ""
        set(value) { if (isReady) prefs.edit().putString("quiz_memory", value).apply() }

    /** Remembers the last alarm shape you built, so the next one starts from it. */
    fun saveTemplate(alarm: Alarm) {
        if (!isReady) return
        prefs.edit().putString("template", AlarmJson.alarmToJson(alarm).toString()).apply()
    }

    fun template(): Alarm? {
        if (!isReady) return null
        val raw = prefs.getString("template", null) ?: return null
        return try {
            AlarmJson.alarmFromJson(JSONObject(raw))
        } catch (t: Throwable) {
            null
        }
    }

    // ----- bedtime and sleep -----

    /** When the user tapped "Wind down" or "Lights out". */
    var bedtime: Long
        get() = if (isReady) prefs.getLong("bedtime", 0L) else 0L
        set(value) { if (isReady) prefs.edit().putLong("bedtime", value).apply() }

    /** How many minutes of sleep the user wants per night. */
    var sleepGoalMinutes: Int
        get() = if (isReady) prefs.getInt("sleep_goal_min", 420) else 420
        set(value) { if (isReady) prefs.edit().putInt("sleep_goal_min", value.coerceIn(180, 720)).apply() }

    /** Records that the user slept [minutes] on the night whose morning is [morningMillis]. */
    fun logSleep(morningMillis: Long, minutes: Int) {
        if (!isReady) return
        val raw = prefs.getString("sleep_log", null).orEmpty()
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        arr.put(JSONObject().put("at", morningMillis).put("min", minutes))
        while (arr.length() > 60) arr.remove(0)
        prefs.edit().putString("sleep_log", arr.toString()).apply()
    }

    /** Minutes slept in the last seven days whose mornings are before [now]. */
    fun sleepThisWeek(now: Long): Int {
        if (!isReady) return 0
        val raw = prefs.getString("sleep_log", null) ?: return 0
        val week = 7 * 24 * 3_600_000L
        return runCatching {
            val arr = JSONArray(raw)
            var total = 0
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                if (now - o.optLong("at") in 0..week) total += o.optInt("min")
            }
            total
        }.getOrDefault(0)
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/model/Missions.kt`

```kotlin
package com.amrit.jaago.model

import org.json.JSONArray
import org.json.JSONObject

enum class MathDifficulty(val id: String, val title: String) {
    EASY("easy", "Easy"),
    MEDIUM("medium", "Medium"),
    HARD("hard", "Hard");

    companion object {
        fun from(id: String?): MathDifficulty = values().firstOrNull { it.id == id } ?: MEDIUM
    }
}

enum class TypingDifficulty(val id: String, val title: String) {
    HARD("hard", "Hard"),
    VERY_HARD("very_hard", "Very hard");

    companion object {
        fun from(id: String?): TypingDifficulty = values().firstOrNull { it.id == id } ?: HARD
    }
}

/** How big the board of the memory mission is, and how many tiles light up on it at first. */
enum class MemoryLevel(val id: String, val title: String, val side: Int, val tiles: Int) {
    EASY("easy", "Easy", 3, 3),
    MEDIUM("medium", "Medium", 4, 4),
    HARD("hard", "Hard", 5, 6);

    companion object {
        fun from(id: String?): MemoryLevel = values().firstOrNull { it.id == id } ?: MEDIUM
    }
}

/** What the quiz asks about. */
enum class Subject(val id: String, val title: String) {
    POLITY("polity", "Polity"),
    HISTORY("history", "History"),
    GEOGRAPHY("geography", "Geography"),
    ECONOMY("economy", "Economy");

    companion object {
        fun from(id: String?): Subject? = values().firstOrNull { it.id == id }
    }
}

/**
 * Things at home that the camera recognises by itself. [classes] are their places in
 * the list the network was trained on, and [sure] is how sure it has to be. Both come
 * from trying it on two thousand pictures of such things (design/README.md).
 */
enum class Item(val id: String, val title: String, val ask: String, val sure: Float, vararg val classes: Int) {
    CUP("cup", "Cup", "a cup", .42f, 46),
    BOTTLE("bottle", "Water bottle", "a water bottle", .42f, 43),
    SINK("sink", "Washbasin", "a washbasin", .32f, 80),
    FRIDGE("fridge", "Fridge", "the fridge", .42f, 81),
    CLOCK("clock", "Wall clock", "a wall clock", .38f, 84),
    CHAIR("chair", "Chair", "a chair", .45f, 61),
    BOOK("book", "Book", "a book", .32f, 83),
    PLANT("plant", "Potted plant", "a potted plant", .30f, 63),
    FRUIT("fruit", "Fruit", "an apple, orange or banana", .42f, 51, 52, 54),
    BACKPACK("backpack", "Backpack", "a backpack", .34f, 26),
    SOFA("sofa", "Sofa", "a sofa", .38f, 62),
    TV("tv", "Television", "the television", .48f, 71),
    LAPTOP("laptop", "Laptop", "a laptop", .48f, 72),
    SCISSORS("scissors", "Scissors", "a pair of scissors", .36f, 86),
    BICYCLE("bicycle", "Bicycle", "a bicycle", .42f, 1),
    MOTORBIKE("motorbike", "Motorbike", "a motorbike or scooter", .42f, 3);

    companion object {
        fun from(id: String?): Item? = values().firstOrNull { it.id == id }

        /** What nearly every home has outside the bedroom. */
        val USUAL = setOf(CUP, BOTTLE, SINK, FRIDGE)
    }
}

/** One hurdle between you and silence. They are run in order. */
sealed class ChallengeSpec {

    abstract val typeId: String

    /** Reach the switch: the room has to become at least [lux] bright. */
    data class Light(val lux: Int = 120) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "light"; val RANGE = 40..600 }
    }

    /** Scan a physical barcode or QR code that you parked in another room. */
    data class Barcode(
        val value: String,
        val format: String,
        val label: String
    ) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "barcode" }
    }

    /** Stand where the evening's [picture] was taken and show the camera the same place. */
    data class PhotoSpot(val picture: String, val label: String) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "spot" }
    }

    data class Maths(
        val difficulty: MathDifficulty,
        val count: Int
    ) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "maths" }
    }

    data class Typing(
        val difficulty: TypingDifficulty,
        val count: Int
    ) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "typing" }
    }

    /** [count] right answers to questions in the style of the Prelims. */
    data class Quiz(val subjects: Set<Subject> = Subject.values().toSet(), val count: Int = 2) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "quiz"; val RANGE = 1..10 }
    }

    /** Tiles light up and go dark; tap them again from memory. */
    data class Memory(val level: MemoryLevel = MemoryLevel.MEDIUM, val count: Int = 3) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "memory"; val RANGE = 1..6 }
    }

    /** Write down what has to be done today. */
    data class Targets(val count: Int = 3) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "targets"; val RANGE = 1..3 }
    }

    data class Steps(val count: Int = 30) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "steps"; val RANGE = 20..200 }
    }

    data class Shake(val count: Int = 40) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "shake"; val RANGE = 20..200 }
    }

    data class Squats(val count: Int = 15) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "squats"; val RANGE = 5..50 }
    }

    /** The app names [count] of these [items]; the camera has to see them. */
    data class FindIt(val items: Set<Item> = Item.USUAL, val count: Int = 1) : ChallengeSpec() {
        override val typeId: String = TYPE
        companion object { const val TYPE = "find"; val RANGE = 1..3 }
    }

    /** It cannot be done without the camera. */
    val usesCamera: Boolean get() = this is Barcode || this is PhotoSpot || this is FindIt

    /** It is counted by the sensor that feels the phone move. */
    val usesMotion: Boolean get() = this is Steps || this is Shake || this is Squats

    fun describe(): String = when (this) {
        is Light -> "Switch on the light"
        is Barcode -> if (label.isBlank()) "Scan the saved code" else "Scan: $label"
        is PhotoSpot -> if (label.isBlank()) "Go to your photo spot" else "Photograph: $label"
        is Maths -> "$count ${difficulty.title.lowercase()} maths question" + (if (count == 1) "" else "s")
        is Typing -> "$count ${difficulty.title.lowercase()} passage" + (if (count == 1) "" else "s") + " to type"
        is Quiz -> "$count UPSC question" + (if (count == 1) "" else "s")
        is Memory -> "$count memory round" + (if (count == 1) "" else "s")
        is Targets -> if (count == 1) "Write today’s target" else "Write $count targets for today"
        is Steps -> "Walk $count steps"
        is Shake -> "Shake the phone $count times"
        is Squats -> "Do $count squats"
        is FindIt -> if (count == 1) "Find something at home" else "Find $count things at home"
    }
}

/** Missions as JSON. A kind this version does not know is left out. */
internal object MissionJson {

    fun write(c: ChallengeSpec): JSONObject {
        val o = JSONObject()
        o.put("type", c.typeId)
        when (c) {
            is ChallengeSpec.Light -> o.put("lux", c.lux)
            is ChallengeSpec.Barcode -> {
                o.put("value", c.value)
                o.put("format", c.format)
                o.put("label", c.label)
            }
            is ChallengeSpec.PhotoSpot -> {
                o.put("picture", c.picture)
                o.put("label", c.label)
            }
            is ChallengeSpec.Maths -> {
                o.put("difficulty", c.difficulty.id)
                o.put("count", c.count)
            }
            is ChallengeSpec.Typing -> {
                o.put("difficulty", c.difficulty.id)
                o.put("count", c.count)
            }
            is ChallengeSpec.Quiz -> {
                o.put("subjects", JSONArray(c.subjects.sorted().map { it.id }))
                o.put("count", c.count)
            }
            is ChallengeSpec.Memory -> {
                o.put("level", c.level.id)
                o.put("count", c.count)
            }
            is ChallengeSpec.Targets -> o.put("count", c.count)
            is ChallengeSpec.Steps -> o.put("count", c.count)
            is ChallengeSpec.Shake -> o.put("count", c.count)
            is ChallengeSpec.Squats -> o.put("count", c.count)
            is ChallengeSpec.FindIt -> {
                o.put("items", JSONArray(c.items.sorted().map { it.id }))
                o.put("count", c.count)
            }
        }
        return o
    }

    fun read(o: JSONObject): ChallengeSpec? = when (o.optString("type")) {
        ChallengeSpec.Light.TYPE -> ChallengeSpec.Light(o.optInt("lux", 120).coerceIn(ChallengeSpec.Light.RANGE))
        ChallengeSpec.Barcode.TYPE -> ChallengeSpec.Barcode(
            value = o.optString("value", ""),
            format = o.optString("format", ""),
            label = o.optString("label", "")
        ).takeIf { it.value.isNotBlank() }
        ChallengeSpec.PhotoSpot.TYPE -> ChallengeSpec.PhotoSpot(
            picture = o.optString("picture", ""),
            label = o.optString("label", "")
        ).takeIf { it.picture.isNotBlank() }
        ChallengeSpec.Maths.TYPE -> ChallengeSpec.Maths(
            difficulty = MathDifficulty.from(o.optString("difficulty")),
            count = o.optInt("count", 3).coerceIn(1, 20)
        )
        ChallengeSpec.Typing.TYPE -> ChallengeSpec.Typing(
            difficulty = TypingDifficulty.from(o.optString("difficulty")),
            count = o.optInt("count", 1).coerceIn(1, 10)
        )
        ChallengeSpec.Quiz.TYPE -> ChallengeSpec.Quiz(
            subjects = ids(o, "subjects").mapNotNull { Subject.from(it) }.toSet().ifEmpty { Subject.values().toSet() },
            count = o.optInt("count", 2).coerceIn(ChallengeSpec.Quiz.RANGE)
        )
        ChallengeSpec.Memory.TYPE -> ChallengeSpec.Memory(
            level = MemoryLevel.from(o.optString("level")),
            count = o.optInt("count", 3).coerceIn(ChallengeSpec.Memory.RANGE)
        )
        ChallengeSpec.Targets.TYPE -> ChallengeSpec.Targets(o.optInt("count", 3).coerceIn(ChallengeSpec.Targets.RANGE))
        ChallengeSpec.Steps.TYPE -> ChallengeSpec.Steps(o.optInt("count", 30).coerceIn(ChallengeSpec.Steps.RANGE))
        ChallengeSpec.Shake.TYPE -> ChallengeSpec.Shake(o.optInt("count", 40).coerceIn(ChallengeSpec.Shake.RANGE))
        ChallengeSpec.Squats.TYPE -> ChallengeSpec.Squats(o.optInt("count", 15).coerceIn(ChallengeSpec.Squats.RANGE))
        ChallengeSpec.FindIt.TYPE -> ids(o, "items").mapNotNull { Item.from(it) }.toSet().ifEmpty { Item.USUAL }.let {
            ChallengeSpec.FindIt(it, o.optInt("count", 1).coerceIn(ChallengeSpec.FindIt.RANGE).coerceAtMost(it.size))
        }
        else -> null
    }

    private fun ids(o: JSONObject, name: String): List<String> {
        val list = o.optJSONArray(name) ?: return emptyList()
        return List(list.length()) { list.optString(it) }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/model/Now.kt`

```kotlin
package com.amrit.jaago.model

import java.util.TimeZone

/** The clock the whole app reads. Tests and pictures can stop it. */
object Now {
    @Volatile
    var fixed: Long? = null

    fun millis(): Long = fixed ?: System.currentTimeMillis()

    /** Today as a number that goes up by one at every midnight here. */
    fun day(at: Long = millis()): Int = Math.floorDiv(at + TimeZone.getDefault().getOffset(at), 86_400_000L).toInt()
}
```

---

## `app/src/main/java/com/amrit/jaago/model/Targets.kt`

```kotlin
package com.amrit.jaago.model

import org.json.JSONArray
import org.json.JSONObject

/** One thing that has to be done today. */
data class Target(
    val text: String,
    val done: Boolean = false,
    /** How long it should take, in minutes. 0 means no estimate given. */
    val minutes: Int = 0,
    /** When in the day: "before breakfast", "afternoon", etc. Empty means unspecified. */
    val slot: String = ""
) {
    fun timeText(): String = when {
        minutes <= 0 -> ""
        minutes < 60 -> "$minutes min"
        minutes % 60 == 0 -> "${minutes / 60} h"
        else -> "${minutes / 60} h ${minutes % 60} min"
    }
}

/** What somebody wrote down one morning, to switch the alarm off. */
data class DayTargets(val at: Long, val list: List<Target>) {

    /** They stay in sight until late in the evening, also for those who sit up after midnight. */
    fun isFresh(now: Long): Boolean = list.isNotEmpty() && now >= at - 60_000L && now - at < 20 * 3_600_000L

    val left: Int get() = list.count { !it.done }

    val totalMinutes: Int get() = list.sumOf { it.minutes }

    fun turn(index: Int): DayTargets = copy(list = list.mapIndexed { i, t -> if (i == index) t.copy(done = !t.done) else t })

    fun toJson(): String = JSONObject().put("at", at).put(
        "list", JSONArray().also { arr ->
            list.forEach { arr.put(JSONObject().put("text", it.text).put("done", it.done).put("minutes", it.minutes).put("slot", it.slot)) }
        }
    ).toString()

    companion object {
        fun from(raw: String?): DayTargets? = runCatching {
            val o = JSONObject(raw.orEmpty())
            val arr = o.getJSONArray("list")
            DayTargets(o.getLong("at"), List(arr.length()) { i ->
                arr.getJSONObject(i).let {
                    Target(it.getString("text"), it.optBoolean("done"), it.optInt("minutes", 0), it.optString("slot", ""))
                }
            })
        }.getOrNull()
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/quiz/QuizBank.kt`

```kotlin
package com.amrit.jaago.quiz

import android.content.Context
import com.amrit.jaago.R
import com.amrit.jaago.model.Subject

/** One question with four answers, the right one first, and a line that says why. */
class Question(val subject: Subject, val text: String, val answers: List<String>, val why: String) {
    /** Stays the same from version to version, as long as the words do. */
    val id: Int = text.hashCode()
    val right: String get() = answers[0]
}

/** The questions that come with the app, in res/raw/questions.txt. */
object QuizBank {

    @Volatile
    private var read: List<Question>? = null

    fun all(context: Context): List<Question> = read
        ?: context.resources.openRawResource(R.raw.questions).bufferedReader().useLines { parse(it) }.also { read = it }

    /** "[polity]" opens a subject; then one line each: question | right | wrong | wrong | wrong | why. */
    fun parse(lines: Sequence<String>): List<Question> {
        val out = ArrayList<Question>()
        var subject: Subject? = null
        for (raw in lines) {
            val line = raw.trim()
            when {
                line.isEmpty() || line.startsWith("#") -> Unit
                line.startsWith("[") -> subject = Subject.from(line.trim('[', ']'))
                else -> {
                    val parts = line.split(" | ").map { it.trim() }
                    val now = subject
                    if (now != null && parts.size == 6) out += Question(now, parts[0], parts.subList(1, 5), parts[5])
                }
            }
        }
        return out
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/quiz/QuizLog.kt`

```kotlin
package com.amrit.jaago.quiz

import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Subject
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

/** One question's past. Days are numbers, see Now.day(). */
class Memo(
    /** The day it was last asked. */
    val asked: Int,
    /** The day it comes back because it was answered wrong, or 0. */
    val due: Int = 0,
    /** How many days it was put off for: 1 after a wrong answer, 3 after the first right one. */
    val gap: Int = 0
)

/**
 * What the quiz remembers. A question that went wrong comes back the next morning,
 * and once more three days after it went right. Then it rests with the others.
 */
class QuizLog(start: Map<Int, Memo> = emptyMap()) {

    private val memos = HashMap(start)
    val all: Map<Int, Memo> get() = memos

    private fun isDue(id: Int, today: Int): Boolean = memos[id]?.let { it.due in 1..today } == true

    /** Questions that wait to be asked again, today or later. */
    val waiting: Int get() = memos.values.count { it.due > 0 }

    /** What comes back first, then what was never asked, then what was asked longest ago. */
    fun draw(bank: List<Question>, subjects: Set<Subject>, count: Int, today: Int, luck: Random, except: Set<Int> = emptySet()): List<Question> {
        val pool = bank.filter { it.subject in subjects && it.id !in except }.shuffled(luck)
        val (back, rest) = pool.partition { isDue(it.id, today) }
        val (known, fresh) = rest.partition { it.id in memos }
        return (back.sortedBy { memos.getValue(it.id).due } + fresh + known.sortedBy { memos.getValue(it.id).asked }).take(count)
    }

    fun answer(id: Int, right: Boolean, today: Int) {
        val gap = memos[id]?.gap ?: 0
        memos[id] = when {
            !right -> Memo(today, today + 1, 1)
            gap == 1 -> Memo(today, today + 3, 3)
            else -> Memo(today)
        }
    }

    fun save() {
        val o = JSONObject()
        memos.forEach { (id, m) -> o.put(id.toString(), JSONArray(listOf(m.asked, m.due, m.gap))) }
        AlarmStore.quizMemory = o.toString()
    }

    companion object {
        fun load(): QuizLog = QuizLog(read(AlarmStore.quizMemory))

        fun read(raw: String): Map<Int, Memo> = runCatching {
            val o = JSONObject(raw)
            o.keys().asSequence().mapNotNull { key ->
                val a = o.optJSONArray(key) ?: return@mapNotNull null
                key.toIntOrNull()?.let { it to Memo(a.optInt(0), a.optInt(1), a.optInt(2)) }
            }.toMap()
        }.getOrDefault(emptyMap())
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/sky/Light.kt`

```kotlin
package com.amrit.jaago.sky

/**
 * The colour of the sky as one number, so it can be slid and animated:
 * 0 night, 1 first light, 2 before sunrise, 3 sunrise, 4 morning, 5 day, 6 dusk,
 * and 7 is night again.
 */
object Light {

    const val NIGHT = 0f
    const val FIRST = 1f
    const val CIVIL = 2f
    const val SUNRISE = 3f
    const val MORNING = 4f
    const val DAY = 5f
    const val DUSK = 6f

    fun at(minute: Int, sun: SunTimes): Float {
        val r = sun.sunrise
        val s = sun.sunset
        val m = minute.toFloat()
        return when {
            m < r - 66 -> NIGHT
            m < r - 46 -> ramp(m, r - 66, r - 46, NIGHT)
            m < r - 28 -> ramp(m, r - 46, r - 28, FIRST)
            m < r -> ramp(m, r - 28, r, CIVIL)
            m < r + 24 -> ramp(m, r, r + 24, SUNRISE)
            m < r + 100 -> ramp(m, r + 24, r + 100, MORNING)
            m < s - 64 -> DAY
            m < s + 4 -> ramp(m, s - 64, s + 4, DAY)
            m < s + 22 -> DUSK
            m < s + 60 -> ramp(m, s + 22, s + 60, DUSK)
            else -> NIGHT
        }
    }

    private fun ramp(m: Float, from: Int, to: Int, base: Float): Float =
        (base + (m - from) / (to - from)).let { if (it >= 7f) 0f else it }

    /** Dark ink on a bright sky, cream on a dark one. Nothing in between. */
    fun wantsDarkInk(light: Float): Boolean = light > 2.49f && light < 5.5f

    fun stars(light: Float): Float = when {
        light <= 0.7f -> 1f
        light < 1.9f -> 1f - (light - 0.7f) / 1.2f
        light < 6.3f -> 0f
        else -> ((light - 6.3f) / 0.7f).coerceIn(0f, 1f)
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/sky/Places.kt`

```kotlin
package com.amrit.jaago.sky

/** A city with a sunrise. */
data class Place(val name: String, val region: String, val latitude: Double, val longitude: Double)

object Places {

    val all: List<Place> = listOf(
        Place("Agartala", "Tripura", 23.83, 91.28),
        Place("Agra", "Uttar Pradesh", 27.18, 78.02),
        Place("Ahmedabad", "Gujarat", 23.03, 72.58),
        Place("Aizawl", "Mizoram", 23.73, 92.72),
        Place("Ajmer", "Rajasthan", 26.45, 74.64),
        Place("Aligarh", "Uttar Pradesh", 27.88, 78.08),
        Place("Amritsar", "Punjab", 31.63, 74.87),
        Place("Ayodhya", "Uttar Pradesh", 26.80, 82.20),
        Place("Azamgarh", "Uttar Pradesh", 26.07, 83.18),
        Place("Bareilly", "Uttar Pradesh", 28.37, 79.43),
        Place("Bengaluru", "Karnataka", 12.97, 77.59),
        Place("Bhagalpur", "Bihar", 25.24, 86.97),
        Place("Bhopal", "Madhya Pradesh", 23.26, 77.41),
        Place("Bhubaneswar", "Odisha", 20.30, 85.82),
        Place("Bilaspur", "Chhattisgarh", 22.08, 82.14),
        Place("Chandigarh", "Union Territory", 30.73, 76.78),
        Place("Chennai", "Tamil Nadu", 13.08, 80.27),
        Place("Coimbatore", "Tamil Nadu", 11.02, 76.96),
        Place("Cuttack", "Odisha", 20.46, 85.88),
        Place("Darbhanga", "Bihar", 26.15, 85.90),
        Place("Daman", "Daman and Diu", 20.40, 72.83),
        Place("Dehradun", "Uttarakhand", 30.32, 78.03),
        Place("Delhi", "National Capital Territory", 28.61, 77.21),
        Place("Dhanbad", "Jharkhand", 23.80, 86.43),
        Place("Dibrugarh", "Assam", 27.47, 94.91),
        Place("Faridabad", "Haryana", 28.41, 77.31),
        Place("Gangtok", "Sikkim", 27.33, 88.61),
        Place("Gaya", "Bihar", 24.80, 85.00),
        Place("Ghaziabad", "Uttar Pradesh", 28.67, 77.42),
        Place("Gorakhpur", "Uttar Pradesh", 26.76, 83.37),
        Place("Gurugram", "Haryana", 28.46, 77.03),
        Place("Guwahati", "Assam", 26.14, 91.74),
        Place("Gwalior", "Madhya Pradesh", 26.22, 78.18),
        Place("Haridwar", "Uttarakhand", 29.95, 78.16),
        Place("Hyderabad", "Telangana", 17.39, 78.49),
        Place("Imphal", "Manipur", 24.82, 93.94),
        Place("Indore", "Madhya Pradesh", 22.72, 75.86),
        Place("Itanagar", "Arunachal Pradesh", 27.08, 93.61),
        Place("Jabalpur", "Madhya Pradesh", 23.18, 79.95),
        Place("Jaipur", "Rajasthan", 26.91, 75.79),
        Place("Jammu", "Jammu and Kashmir", 32.73, 74.86),
        Place("Jamshedpur", "Jharkhand", 22.80, 86.20),
        Place("Jhansi", "Uttar Pradesh", 25.45, 78.57),
        Place("Jodhpur", "Rajasthan", 26.24, 73.02),
        Place("Kanpur", "Uttar Pradesh", 26.45, 80.33),
        Place("Kavaratti", "Lakshadweep", 10.57, 72.64),
        Place("Kochi", "Kerala", 9.93, 76.27),
        Place("Kohima", "Nagaland", 25.67, 94.11),
        Place("Kolkata", "West Bengal", 22.57, 88.36),
        Place("Kota", "Rajasthan", 25.18, 75.84),
        Place("Leh", "Ladakh", 34.15, 77.58),
        Place("Lucknow", "Uttar Pradesh", 26.85, 80.95),
        Place("Ludhiana", "Punjab", 30.90, 75.85),
        Place("Madurai", "Tamil Nadu", 9.93, 78.12),
        Place("Mangaluru", "Karnataka", 12.91, 74.86),
        Place("Meerut", "Uttar Pradesh", 28.98, 77.71),
        Place("Mumbai", "Maharashtra", 19.08, 72.88),
        Place("Muzaffarpur", "Bihar", 26.12, 85.39),
        Place("Mysuru", "Karnataka", 12.30, 76.64),
        Place("Nagpur", "Maharashtra", 21.15, 79.09),
        Place("Nashik", "Maharashtra", 20.00, 73.79),
        Place("Noida", "Uttar Pradesh", 28.54, 77.39),
        Place("Panaji", "Goa", 15.49, 73.83),
        Place("Patna", "Bihar", 25.59, 85.14),
        Place("Prayagraj", "Uttar Pradesh", 25.44, 81.85),
        Place("Puducherry", "Union Territory", 11.94, 79.81),
        Place("Pune", "Maharashtra", 18.52, 73.86),
        Place("Raipur", "Chhattisgarh", 21.25, 81.63),
        Place("Rajkot", "Gujarat", 22.30, 70.80),
        Place("Ranchi", "Jharkhand", 23.34, 85.31),
        Place("Shillong", "Meghalaya", 25.58, 91.89),
        Place("Shimla", "Himachal Pradesh", 31.10, 77.17),
        Place("Siliguri", "West Bengal", 26.73, 88.40),
        Place("Sri Vijaya Puram", "Andaman and Nicobar", 11.67, 92.74),
        Place("Srinagar", "Jammu and Kashmir", 34.08, 74.80),
        Place("Surat", "Gujarat", 21.17, 72.83),
        Place("Thiruvananthapuram", "Kerala", 8.52, 76.94),
        Place("Tiruchirappalli", "Tamil Nadu", 10.79, 78.70),
        Place("Udaipur", "Rajasthan", 24.59, 73.71),
        Place("Vadodara", "Gujarat", 22.31, 73.18),
        Place("Varanasi", "Uttar Pradesh", 25.32, 82.97),
        Place("Vijayawada", "Andhra Pradesh", 16.51, 80.65),
        Place("Visakhapatnam", "Andhra Pradesh", 17.69, 83.22)
    )

    val default: Place = all.first { it.name == "Delhi" }

    fun byName(name: String?): Place = all.firstOrNull { it.name == name } ?: default

    fun search(query: String): List<Place> {
        val q = query.trim()
        if (q.isEmpty()) return all
        return all.filter { it.name.contains(q, ignoreCase = true) || it.region.contains(q, ignoreCase = true) }
            .sortedBy { !it.name.startsWith(q, ignoreCase = true) }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/sky/SunTimes.kt`

```kotlin
package com.amrit.jaago.sky

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/** Sunrise and sunset as minutes after midnight, on the phone's clock. */
data class SunTimes(val sunrise: Int, val sunset: Int) {

    companion object {

        /**
         * The standard sunrise equation (NOAA). Good to about a minute for India,
         * worked out on the phone: no internet and no location permission.
         */
        fun on(day: Calendar, place: Place): SunTimes {
            val noon = day.clone() as Calendar
            noon.set(Calendar.HOUR_OF_DAY, 12)
            noon.set(Calendar.MINUTE, 0)
            noon.set(Calendar.SECOND, 0)
            noon.set(Calendar.MILLISECOND, 0)
            val offsetMinutes = noon.timeZone.getOffset(noon.timeInMillis) / 60_000.0
            val leap = noon.getActualMaximum(Calendar.DAY_OF_YEAR)
            val g = 2 * Math.PI / leap * (noon.get(Calendar.DAY_OF_YEAR) - 1)

            val equationOfTime = 229.18 * (0.000075 + 0.001868 * cos(g) - 0.032077 * sin(g) -
                0.014615 * cos(2 * g) - 0.040849 * sin(2 * g))
            val declination = 0.006918 - 0.399912 * cos(g) + 0.070257 * sin(g) -
                0.006758 * cos(2 * g) + 0.000907 * sin(2 * g) -
                0.002697 * cos(3 * g) + 0.00148 * sin(3 * g)

            val lat = Math.toRadians(place.latitude)
            // 90.833 degrees: the edge of the sun, bent upwards by the air.
            val cosHour = (cos(Math.toRadians(90.833)) / (cos(lat) * cos(declination)) -
                tan(lat) * tan(declination)).coerceIn(-1.0, 1.0)
            val hourAngle = Math.toDegrees(acos(cosHour))
            val solarNoon = 720 - 4 * place.longitude - equationOfTime + offsetMinutes
            return SunTimes(
                wrap((solarNoon - 4 * hourAngle).roundToInt()),
                wrap((solarNoon + 4 * hourAngle).roundToInt())
            )
        }

        fun at(millis: Long, place: Place, zone: TimeZone = TimeZone.getDefault()): SunTimes =
            on(Calendar.getInstance(zone).apply { timeInMillis = millis }, place)

        private fun wrap(minutes: Int): Int = minutes - 1440 * floor(minutes / 1440.0).toInt()
    }
}

/** "28 minutes before sunrise": where a clock time sits in the day. */
object SunPhrase {

    fun of(minute: Int, sun: SunTimes): String {
        val fromRise = signed(minute - sun.sunrise)
        val fromSet = signed(minute - sun.sunset)
        return when {
            fromRise in -NEAR..NEAR -> relative(fromRise, "sunrise")
            fromSet in -NEAR..NEAR -> relative(fromSet, "sunset")
            minute in sun.sunrise..719 -> "In the morning"
            minute in 720..779 -> "Around noon"
            minute in 780..sun.sunset -> "In the afternoon"
            minute < sun.sunrise -> "Deep in the night"
            else -> "Late in the evening"
        }
    }

    private fun relative(diff: Int, what: String): String {
        if (diff == 0) return "Exactly at $what"
        val m = kotlin.math.abs(diff)
        val length = when {
            m == 1 -> "1 minute"
            m < 60 -> "$m minutes"
            m % 60 == 0 -> "${m / 60} h"
            else -> "${m / 60} h ${m % 60} min"
        }
        return "$length ${if (diff < 0) "before" else "after"} $what"
    }

    /** Shortest way round the clock, so 23:50 is close to 0:10. */
    private fun signed(d: Int): Int {
        var x = d % 1440
        if (x > 720) x -= 1440
        if (x < -720) x += 1440
        return x
    }

    private const val NEAR = 150
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/App.kt`

```kotlin
package com.amrit.jaago.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.GentleSound
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.SoundProfile
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.edit.EditPage
import com.amrit.jaago.ui.edit.MissionsPage
import com.amrit.jaago.ui.edit.ScanPage
import com.amrit.jaago.ui.edit.Setup
import com.amrit.jaago.ui.edit.SpotPage
import com.amrit.jaago.ui.edit.TryPage
import com.amrit.jaago.ui.home.BedsideClock
import com.amrit.jaago.ui.home.HomePage
import com.amrit.jaago.ui.home.SleepPage
import com.amrit.jaago.ui.home.homeStage
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.NoticeHost
import com.amrit.jaago.ui.kit.Notices
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.mornings.DawnsPage
import com.amrit.jaago.ui.mornings.MorningsPage
import com.amrit.jaago.ui.ready.ReadyPage
import com.amrit.jaago.ui.ready.SetupPage
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.Scene
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.activeDawn
import com.amrit.jaago.ui.settings.LicencesPage
import com.amrit.jaago.ui.settings.PassagesPage
import com.amrit.jaago.ui.settings.SettingsPage

enum class Screen { SETUP, HOME, MORNINGS, SLEEP, BEDSIDE, EDIT, MISSIONS, SCAN, SPOT, TRY, READY, SETTINGS, PASSAGES, LICENCES, DAWNS }

/** Where the user is, and the alarm being worked on. */
@Stable
class AppState(vararg start: Screen) {

    private val stack = mutableStateListOf(*start)

    val screen: Screen get() = stack.last()
    val canGoBack: Boolean get() = stack.size > 1
    val notices = Notices()

    /** The alarm on the Set page. It lives here so that a trip to the scanner keeps it. */
    var draft by mutableStateOf<Alarm?>(null)
    var original: Alarm? = null
        private set
    var isNew by mutableStateOf(false)
        private set

    /** The mission whose sheet is open. It is still open after a rehearsal. */
    var setup by mutableStateOf<Setup?>(null)

    /** The mission that is being tried out. */
    var trial: ChallengeSpec? = null

    /** Which mission a scan or a new picture replaces; null adds a new one. */
    var scanSlot: Int? = null

    fun open(screen: Screen) {
        if (stack.last() != screen) stack.add(screen)
    }

    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }

    fun tab(screen: Screen) {
        if (stack.size == 1 && stack[0] == screen) return
        stack.clear()
        stack.add(screen)
    }

    fun edit(alarm: Alarm, isNew: Boolean) {
        draft = alarm
        original = alarm
        this.isNew = isNew
        setup = null
        open(Screen.EDIT)
    }

    /** A new alarm starts out like the last one that was saved. */
    fun newAlarm() {
        val t = AlarmStore.template()
        edit(
            Alarm(
                id = AlarmStore.newId(),
                hour = 5,
                minute = 30,
                days = t?.days ?: Alarm.WEEKDAYS,
                sound = t?.sound ?: SoundProfile.SCREECH,
                vibrate = t?.vibrate ?: true,
                volumePercent = t?.volumePercent ?: 100,
                extraLoud = t?.extraLoud ?: true,
                snoozeMinutes = t?.snoozeMinutes ?: 0,
                maxSnoozes = t?.maxSnoozes ?: 1,
                autoSilenceMinutes = t?.autoSilenceMinutes ?: 15,
                strictTyping = t?.strictTyping ?: false,
                rampSeconds = t?.rampSeconds ?: 0,
                wallpaper = t?.wallpaper ?: "auto",
                challenges = t?.challenges ?: listOf(ChallengeSpec.Maths(MathDifficulty.MEDIUM, 3)),
                gentleFirst = t?.gentleFirst ?: false,
                gentleSound = t?.gentleSound ?: GentleSound.BELLS,
                speakTime = t?.speakTime ?: false,
                flashTorch = t?.flashTorch ?: false,
                speakerOnly = t?.speakerOnly ?: true,
                stillUpCheck = t?.stillUpCheck ?: false
            ),
            isNew = true
        )
    }
}

/** The app: one landscape that never leaves, and the pages that come and go above it. */
@Composable
fun App(app: AppState) {
    val context = LocalContext.current
    val page = LocalPage.current
    val still = LocalStill.current
    val is24 = rememberIs24()
    activeDawn = AlarmStore.dawn.value
    val scene = remember { SceneState(firstStage(app.screen, is24), still) }
    SystemBars(dark = scene.darkInk && app.screen in SKY_PAGES)
    BackHandler(enabled = app.canGoBack) { app.back() }

    CompositionLocalProvider(LocalNotices provides app.notices) {
        Box(Modifier.fillMaxSize()) {
            Scene(scene)
            val rise = with(LocalDensity.current) { 26.dp.roundToPx() }
            AnimatedContent(
                targetState = app.screen,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    if (still) EnterTransition.None togetherWith ExitTransition.None
                    else (fadeIn(tween(260, 60)) + slideInVertically(tween(440, easing = SceneState.Glide)) { rise }) togetherWith
                        fadeOut(tween(130))
                },
                label = "page"
            ) { screen ->
                val active = screen == app.screen
                Box(Modifier.fillMaxSize()) {
                    when (screen) {
                        Screen.SETUP -> SetupPage(app, scene, active)
                        Screen.HOME -> HomePage(app, scene, active)
                        Screen.MORNINGS -> MorningsPage(app, scene, active)
                        Screen.SLEEP -> SleepPage(app, scene, active)
                        Screen.BEDSIDE -> BedsideClock(app)
                        Screen.EDIT -> EditPage(app, scene, active)
                        Screen.MISSIONS -> MissionsPage(app)
                        Screen.SCAN -> ScanPage(app)
                        Screen.SPOT -> SpotPage(app)
                        Screen.TRY -> TryPage(app, scene, active)
                        Screen.READY -> ReadyPage(app, scene, active)
                        Screen.SETTINGS -> SettingsPage(app, scene, active)
                        Screen.PASSAGES -> PassagesPage(app)
                        Screen.LICENCES -> LicencesPage(app)
                        Screen.DAWNS -> DawnsPage(app, scene, active)
                    }
                }
            }
            NoticeHost(app.notices, page.bottom + 78.dp)
        }
    }
    LaunchedEffect(Unit) { AlarmStore.init(context) }
}

/** Pages whose top is open sky, where the status bar has to follow the light. */
private val SKY_PAGES = setOf(Screen.HOME, Screen.EDIT, Screen.MORNINGS, Screen.SLEEP, Screen.TRY)

private fun firstStage(screen: Screen, is24: Boolean): Stage {
    val now = Now.millis()
    return when (screen) {
        Screen.READY, Screen.SETTINGS, Screen.SETUP -> Stage(
            Light.at(Say.minuteOf(now), SunTimes.at(now, AlarmStore.place.value)), Say.clock(now, is24), Look.Ready
        )
        else -> homeStage(now, is24)
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/Common.kt`

```kotlin
package com.amrit.jaago.ui

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.amrit.jaago.alarm.AlarmPlayer
import com.amrit.jaago.model.SoundProfile

/**
 * Plays a tone for a few seconds while you are choosing one, at the volume the
 * phone is set to now rather than forcing it to maximum.
 */
object SoundPreview {

    private var player: AlarmPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private val stopTask = Runnable { stop() }
    private var playingId: String? = null

    /** Which profile is sounding right now, so the UI can light that card up. */
    fun playing(): String? = playingId

    fun toggle(context: Context, profile: SoundProfile, extraLoud: Boolean = true) {
        if (playingId == profile.id) stop() else play(context, profile, extraLoud)
    }

    fun play(context: Context, profile: SoundProfile, extraLoud: Boolean = true) {
        stop()
        playingId = profile.id
        player = AlarmPlayer(context.applicationContext).also {
            it.start(profile, volumePercent = null, vibrate = false, extraLoud = extraLoud)
        }
        handler.postDelayed(stopTask, 7000L)
    }

    fun stop() {
        handler.removeCallbacks(stopTask)
        player?.stop()
        player = null
        playingId = null
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/Permissions.kt`

```kotlin
package com.amrit.jaago.ui

import android.Manifest
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.AlarmStore
import kotlinx.coroutines.delay

/** Everything that decides whether an alarm can reach you, read in one go. */
data class PermState(
    val notifications: Boolean,
    val overlay: Boolean,
    val exact: Boolean,
    val fullScreen: Boolean,
    val battery: Boolean,
    val oemConfirmed: Boolean
) {
    /** Without these four the alarm may ring but never appear on screen. */
    val criticalOk: Boolean get() = notifications && overlay && exact && fullScreen
    val criticalDone: Int get() = listOf(notifications, overlay, exact, fullScreen).count { it }
}

enum class Oem(val label: String) {
    XIAOMI("Xiaomi, Redmi, POCO"),
    OPPO("OPPO, Realme, OnePlus"),
    VIVO("vivo, iQOO"),
    HUAWEI("Huawei, Honor"),
    SAMSUNG("Samsung")
}

object Perms {

    fun read(context: Context): PermState {
        val notifications = runCatching {
            val runtimeOk = Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            runtimeOk && NotificationManagerCompat.from(context).areNotificationsEnabled()
        }.getOrDefault(false)
        val overlay = runCatching { Settings.canDrawOverlays(context) }.getOrDefault(false)
        val exact = runCatching { AlarmScheduler.canScheduleExact(context) }.getOrDefault(true)
        val fullScreen = if (Build.VERSION.SDK_INT >= 34) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            runCatching { nm.canUseFullScreenIntent() }.getOrDefault(true)
        } else {
            true
        }
        val battery = runCatching {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            pm.isIgnoringBatteryOptimizations(context.packageName)
        }.getOrDefault(false)
        return PermState(
            notifications = notifications,
            overlay = overlay,
            exact = exact,
            fullScreen = fullScreen,
            battery = battery,
            oemConfirmed = AlarmStore.oemStepConfirmed
        )
    }

    private fun packageUri(context: Context): Uri = Uri.parse("package:" + context.packageName)

    private fun launch(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (t: Throwable) {
        false
    }

    fun openAppDetails(context: Context) {
        launch(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri(context)))
    }

    fun openNotificationSettings(context: Context) {
        val ok = launch(
            context,
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        )
        if (!ok) openAppDetails(context)
    }

    fun openOverlay(context: Context) {
        // Since Android 11 this opens the list of all apps, without a word of help.
        if (Build.VERSION.SDK_INT >= 30) {
            Toast.makeText(context, "Find Arise in the list and switch it on", Toast.LENGTH_LONG).show()
        }
        val ok = launch(context, Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, packageUri(context)))
        if (!ok && !launch(context, Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))) {
            openAppDetails(context)
        }
    }

    fun openExact(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val ok = launch(context, Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, packageUri(context)))
            if (!ok) openAppDetails(context)
        }
    }

    fun openFullScreen(context: Context) {
        if (Build.VERSION.SDK_INT >= 34) {
            val ok = launch(context, Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, packageUri(context)))
            if (!ok) openNotificationSettings(context)
        }
    }

    fun openBattery(context: Context) {
        val ok = launch(
            context,
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, packageUri(context))
        )
        if (!ok) launch(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }

    // --- phone makers that add their own kill switches -----------------------

    fun oem(): Oem? {
        val m = (Build.MANUFACTURER ?: "").lowercase()
        val b = (Build.BRAND ?: "").lowercase()
        fun any(vararg names: String) = names.any { m.contains(it) || b.contains(it) }
        return when {
            any("xiaomi", "redmi", "poco") -> Oem.XIAOMI
            any("oppo", "realme", "oneplus") -> Oem.OPPO
            any("vivo", "iqoo") -> Oem.VIVO
            any("huawei", "honor") -> Oem.HUAWEI
            any("samsung") -> Oem.SAMSUNG
            else -> null
        }
    }

    /** The maker's auto-start / background launch list. Tried in order. */
    fun openOemAutostart(context: Context): Boolean {
        val candidates = when (oem()) {
            Oem.XIAOMI -> listOf(
                cn("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")
            )
            Oem.OPPO -> listOf(
                cn("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
                cn("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity"),
                cn("com.oplus.safecenter", "com.oplus.safecenter.startupapp.view.StartupAppListActivity"),
                cn("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"),
                cn("com.oneplus.security", "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity")
            )
            Oem.VIVO -> listOf(
                cn("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
                cn("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"),
                cn("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity")
            )
            Oem.HUAWEI -> listOf(
                cn("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
                cn("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity")
            )
            Oem.SAMSUNG -> listOf(
                cn("com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity")
            )
            null -> emptyList()
        }
        for (component in candidates) {
            if (launch(context, Intent().setComponent(component))) return true
        }
        openAppDetails(context)
        return false
    }

    /**
     * Xiaomi and vivo keep "Show on lock screen" and "Display pop-up windows while
     * running in the background" as separate switches, off by default for apps
     * installed outside their store. Without them nothing can open the alarm.
     */
    fun hasOemPopupScreen(): Boolean = oem() == Oem.XIAOMI || oem() == Oem.VIVO

    fun openOemPopupPermissions(context: Context): Boolean {
        val pkg = context.packageName
        val intents = when (oem()) {
            Oem.XIAOMI -> listOf(
                Intent("miui.intent.action.APP_PERM_EDITOR")
                    .setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity")
                    .putExtra("extra_pkgname", pkg),
                Intent("miui.intent.action.APP_PERM_EDITOR")
                    .setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.AppPermissionsEditorActivity")
                    .putExtra("extra_pkgname", pkg)
            )
            Oem.VIVO -> listOf(
                Intent()
                    .setClassName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.SoftPermissionDetailActivity")
                    .putExtra("packagename", pkg)
                    .putExtra("title", "Arise"),
                Intent()
                    .setClassName("com.iqoo.secure", "com.iqoo.secure.safecenter.ui.softpermission.SoftPermissionDetailActivity")
                    .putExtra("packagename", pkg)
            )
            else -> emptyList()
        }
        for (intent in intents) {
            if (launch(context, intent)) return true
        }
        openAppDetails(context)
        return false
    }

    private fun cn(pkg: String, cls: String) = ComponentName(pkg, cls)
}

/**
 * Re-reads the permission state every second, so a row turns green as soon as
 * you come back from the settings screen.
 */
@Composable
fun rememberPermState(): PermState {
    val context = LocalContext.current
    var state by remember { mutableStateOf(Perms.read(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            state = Perms.read(context)
        }
    }
    return state
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/QuickAlarms.kt`

```kotlin
package com.amrit.jaago.ui

import android.content.Context
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.SoundProfile
import java.util.Calendar

/**
 * One-off alarms a few minutes out, for naps. They ring on a whole minute, so the
 * stored hour and minute are exactly when it rings and setting it again after a
 * restart is exact. A nap is never longer than what was asked for.
 */
object QuickAlarms {

    fun targetFor(minutesFromNow: Int, now: Long = Now.millis()): Calendar =
        Calendar.getInstance().apply {
            timeInMillis = now + minutesFromNow * 60_000L
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

    fun create(
        context: Context,
        minutesFromNow: Int,
        label: String = "Quick alarm",
        sound: SoundProfile = SoundProfile.SCREECH,
        volumePercent: Int = 100,
        vibrate: Boolean = true
    ): Alarm {
        val target = targetFor(minutesFromNow)
        val alarm = Alarm(
            id = AlarmStore.newId(),
            hour = target.get(Calendar.HOUR_OF_DAY),
            minute = target.get(Calendar.MINUTE),
            label = label,
            enabled = true,
            days = emptySet(),
            sound = sound,
            vibrate = vibrate,
            volumePercent = volumePercent,
            extraLoud = true,
            isQuick = true,
            challenges = emptyList(),
            autoSilenceMinutes = 10
        )
        AlarmStore.upsert(alarm)
        AlarmScheduler.schedule(context, alarm)
        return alarm
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/SystemBars.kt`

```kotlin
package com.amrit.jaago.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

fun Context.activity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

/** Dark clock and battery on a bright sky, light ones at night. */
@Composable
fun SystemBars(dark: Boolean) {
    val view = LocalView.current
    LaunchedEffect(dark) {
        val window = view.context.activity()?.window ?: return@LaunchedEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = dark
            isAppearanceLightNavigationBars = false
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/WakeStats.kt`

```kotlin
package com.amrit.jaago.ui

import com.amrit.jaago.model.Now
import com.amrit.jaago.model.WakeEvent
import kotlin.math.abs
import java.util.Calendar

/** What the wake-up log says about one day. */
class Morning(
    /** Minutes after midnight when the alarm was beaten, or null when it was not. */
    val up: Int?,
    val missed: Boolean,
    val events: List<WakeEvent>
)

/** How somebody usually gets up. Minutes after midnight. */
class Rhythm(val usual: Int, val within: Int, val recent: List<Int>)

/** Numbers derived from the wake-up log. */
object WakeStats {

    /** Rings this many minutes apart still belong to the same habit. */
    private const val SAME_ALARM = 40

    private fun minuteOf(millis: Long): Int =
        Calendar.getInstance().apply { timeInMillis = millis }.let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }

    /**
     * The days of one month (month 0 is January), by day of the month. A day takes
     * the colour of its first beaten alarm, so an afternoon nap never repaints it.
     */
    fun month(history: List<WakeEvent>, year: Int, month: Int): Map<Int, Morning> {
        val c = Calendar.getInstance()
        val days = HashMap<Int, MutableList<WakeEvent>>()
        for (e in history) {
            c.timeInMillis = e.atMillis
            if (c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == month) {
                days.getOrPut(c.get(Calendar.DAY_OF_MONTH)) { mutableListOf() }.add(e)
            }
        }
        return days.mapValues { (_, list) ->
            val events = list.sortedBy { it.atMillis }
            Morning(events.firstOrNull { it.woke }?.let { minuteOf(it.upMillis) }, events.any { it.missed }, events)
        }
    }

    /**
     * The usual time of the first ring, and how close to it the last mornings
     * were. Null until there are three. Naps in the afternoon do not count, and
     * neither does the day with an alarm of its own, like a late one on Sunday.
     */
    fun rhythm(history: List<WakeEvent>, take: Int = 12): Rhythm? {
        val mornings = history.filter { it.woke }.groupBy { dayKey(it.atMillis) }.values
            .map { day -> day.minByOrNull { it.atMillis }!! }
            .filter { minuteOf(it.firstRingMillis) in 120..719 }
            .sortedByDescending { it.atMillis }
        if (mornings.size < 3) return null
        val rings = mornings.take(take).map { minuteOf(it.firstRingMillis) }.sorted()
        val usual = rings[rings.size / 2]
        val ups = mornings.filter { abs(minuteOf(it.firstRingMillis) - usual) <= SAME_ALARM }
            .take(take).reversed().map { minuteOf(it.upMillis) }
        if (ups.size < 3) return null
        val off = ups.map { abs(it - usual) }.sorted()
        return Rhythm(usual, off[((off.size - 1) * .8).toInt()].coerceAtLeast(1), ups)
    }

    private fun dayKey(millis: Long): Int {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        return c.get(Calendar.YEAR) * 1000 + c.get(Calendar.DAY_OF_YEAR)
    }

    private fun previousDay(key: Int): Int {
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, key / 1000)
            set(Calendar.DAY_OF_YEAR, key % 1000)
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return c.get(Calendar.YEAR) * 1000 + c.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * The days with an alarm that came to an end, and whether the morning was won.
     * The first alarm of the day decides: one that is missed in the afternoon, or
     * while somebody who is already up stands under the shower, takes nothing away.
     */
    private fun won(history: List<WakeEvent>): Map<Int, Boolean> =
        history.filter { it.woke || it.missed }.groupBy { dayKey(it.atMillis) }
            .mapValues { (_, day) -> day.minByOrNull { it.atMillis }!!.woke }

    /** Mornings won in a row, counting back from today. */
    fun streak(history: List<WakeEvent>, now: Long = Now.millis()): Int {
        val days = won(history)
        var day = dayKey(now)
        // Before today's alarm the streak of yesterday still stands.
        if (day !in days) day = previousDay(day)
        var count = 0
        while (days[day] == true) {
            count++
            day = previousDay(day)
        }
        return count
    }

    fun bestStreak(history: List<WakeEvent>): Int {
        var best = 0
        var run = 0
        var before = -1
        for ((day, woke) in won(history).toSortedMap()) {
            run = if (!woke) 0 else if (previousDay(day) == before) run + 1 else 1
            best = maxOf(best, run)
            before = day
        }
        return best
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/edit/EditPage.kt`

```kotlin
package com.amrit.jaago.ui.edit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunPhrase
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.SoundPreview
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Pill
import com.amrit.jaago.ui.kit.Ruler
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Step
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Trail
import com.amrit.jaago.ui.kit.TrailNode
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.Thumb
import com.amrit.jaago.ui.scene.inkColour
import kotlin.math.abs

/** The panels that open over the Set page. */
enum class Panel { TIME, SOUND, SNOOZE, VIEW, NAME, GIVE_UP, LEAVE }

/** Set an alarm: the sky above shows what the world looks like at that time. */
@Composable
fun EditPage(app: AppState, scene: SceneState, active: Boolean, openWith: Panel? = null) {
    val alarm = app.draft ?: return
    val context = LocalContext.current
    val page = LocalPage.current
    val notices = LocalNotices.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val place by AlarmStore.place.collectAsState()
    var held by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(openWith) }
    val scroll = rememberScrollState()

    val at = remember(alarm.hour, alarm.minute, alarm.days, now) { AlarmScheduler.nextTrigger(alarm, now) }
    val sun = remember(at / 86_400_000L, place) { SunTimes.at(at, place) }
    val light = Light.at(alarm.minuteOfDay, sun)
    scene.Show(
        Stage(light, Say.clock(alarm.minuteOfDay, is24), Look.Set, quick = held, photo = alarm.photo), active, scroll
    )
    val ink by animateColorAsState(scene.inkColour(), label = "ink")
    // Once the numerals have scrolled away, the bar on top says the time instead.
    val density = LocalDensity.current
    val away by remember { derivedStateOf { scroll.value > with(density) { 84.dp.toPx() } } }
    val covered by remember { derivedStateOf { scroll.value > with(density) { 260.dp.toPx() } } }
    val swap by animateFloatAsState(if (away) 1f else 0f, tween(240), label = "swap")
    val quiet by animateFloatAsState(if (held) 0f else 1f, tween(170), label = "quiet")

    fun change(to: Alarm) { app.draft = to }
    fun setMinute(m: Int) = change((app.draft ?: alarm).copy(hour = m / 60, minute = m % 60))

    fun save() {
        SoundPreview.stop()
        val saved = (app.draft ?: alarm).copy(enabled = true, isQuick = false)
        AlarmStore.upsert(saved)
        AlarmStore.saveTemplate(saved)
        val rings = AlarmScheduler.schedule(context, saved)
        notices.show(AlarmScheduler.ringsInText(rings), R.drawable.ic_alarm_on_fill)
        app.back()
    }

    fun leave() {
        SoundPreview.stop()
        if (app.draft != app.original) panel = Panel.LEAVE else app.back()
    }
    BackHandler(enabled = active) { leave() }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Box(Modifier.fillMaxWidth().height(398.dp)) {
                Box(
                    Modifier.padding(top = 106.dp).fillMaxWidth().height(200.dp).clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = "Type the time"
                    ) { panel = Panel.TIME }
                        .semantics { contentDescription = Say.full(alarm.minuteOfDay, is24) }
                )
            }
            Ruler(alarm.minuteOfDay, sun, is24, onHold = { held = it }, onMinute = { setMinute(it) })
            Spacer(Modifier.height(12.dp))
            Box {
                if (quiet < 1f) Column(
                    Modifier.fillMaxWidth().graphicsLayer { alpha = 1f - quiet },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(SunPhrase.of(alarm.minuteOfDay, sun), style = Type.of(18.0, 620, 1.25), color = Hue.Snow)
                    Text(AlarmScheduler.ringsInText(at, now), style = Type.Note, color = Hue.Snow70)
                }
                Column(Modifier.fillMaxWidth().graphicsLayer { alpha = quiet }) {
                    Days(alarm.days) { change(alarm.copy(days = it)) }
                    Spacer(Modifier.height(18.dp))
                    val missions = alarm.challenges
                    Trail(
                        (if (missions.isEmpty()) listOf(TrailNode(R.drawable.ic_notifications_active_fill, "It rings"))
                        else missions.map { TrailNode(Say.icon(it), Say.shortName(it)) }) +
                            if (missions.size < Alarm.MAX_MISSIONS) TrailNode(R.drawable.ic_add, "Mission", Step.ADD)
                            else TrailNode(R.drawable.ic_light_mode_fill, "Awake", Step.SUN),
                        Modifier.padding(horizontal = 24.dp)
                    ) { app.open(Screen.MISSIONS) }
                    Spacer(Modifier.height(16.dp))
                    Settings(app, alarm, light, is24) { panel = it }
                    Spacer(Modifier.height(24.dp + page.bottom))
                }
            }
        }

        TopFade({ scene.ground }, scroll, buttons = true, after = 230.dp)
        Row(
            Modifier.fillMaxWidth().padding(top = 44.dp + page.top, start = 14.dp, end = 20.dp).height(44.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val bar = if (covered) Hue.Snow else ink
            Box(Modifier.weight(1f)) { IconButton(R.drawable.ic_close, "Close", bar) { leave() } }
            Box(Modifier.graphicsLayer { alpha = abs(swap - .5f) * 2f }, contentAlignment = Alignment.Center) {
                if (swap > .5f) Box(
                    Modifier.height(44.dp).tap("Type the time", dip = .94f) { panel = Panel.TIME }.padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) { Text(Say.full(alarm.minuteOfDay, is24), style = Type.of(19.0, 660, 1.2), color = bar) }
                else if (!is24) HalfDay(alarm.hour >= 12, bar) { pm ->
                    setMinute((alarm.minuteOfDay + if (pm) 720 else -720).mod(1440))
                }
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) { Pill("Save") { save() } }
        }

        EditSheets(
            panel, app, alarm, light, is24,
            onChange = { change(it) }, onSave = { panel = null; save() }, onClose = { panel = null }
        )
    }
}

@Composable
private fun HalfDay(pm: Boolean, ink: Color, onChange: (Boolean) -> Unit) {
    Row {
        listOf("am" to false, "pm" to true).forEach { (word, value) ->
            Box(
                Modifier.height(44.dp).tap(if (value) "After noon" else "Before noon", Role.RadioButton, dip = .9f) {
                    if (pm != value) onChange(value)
                }.padding(horizontal = 9.dp),
                contentAlignment = Alignment.Center
            ) { Text(word, style = Type.of(16.0, 640, 1.2), color = if (pm == value) ink else ink.copy(alpha = .55f)) }
        }
    }
}

/** Seven days. None chosen means it rings once. */
@Composable
private fun Days(days: Set<Int>, onChange: (Set<Int>) -> Unit) {
    val view = LocalView.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Alarm.DISPLAY_ORDER.forEach { day ->
            val on = day in days
            val back by animateColorAsState(if (on) Hue.Snow else Hue.DayOff, label = "day")
            Box(
                Modifier.size(44.dp).toggleable(
                    value = on,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Checkbox,
                    onValueChange = { Buzz.tap(view); onChange(if (on) days - day else days + day) }
                ).semantics { contentDescription = Alarm.shortDayName(day) },
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(40.dp).background(back, CircleShape), contentAlignment = Alignment.Center) {
                    Text(
                        Alarm.letterDayName(day),
                        style = Type.of(15.0, 680, 1.2, align = TextAlign.Center), color = if (on) Hue.Ink else Hue.Snow70
                    )
                }
            }
        }
    }
}

@Composable
private fun Settings(app: AppState, alarm: Alarm, light: Float, is24: Boolean, onOpen: (Panel) -> Unit) {
    val context = LocalContext.current
    val notices = LocalNotices.current
    Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 20.dp)) {
        OptionRow(R.drawable.ic_notifications_active_fill, alarm.sound.title, Say.sound(alarm), onClick = { onOpen(Panel.SOUND) })
        OptionRow(
            R.drawable.ic_snooze, Say.snooze(alarm),
            if (alarm.snoozeEnabled) "Each one costs an extra question" else "It rings until you are up",
            onClick = { onOpen(Panel.SNOOZE) }
        )
        OptionRow(
            R.drawable.ic_landscape_fill, if (alarm.photo == null) "Himalaya" else "My photo", "What you wake up to",
            onClick = { onOpen(Panel.VIEW) }
        ) { Thumb(light, alarm.photo, Modifier.size(64.dp, 38.dp).clip(RoundedCornerShape(12.dp))) }
        OptionRow(
            R.drawable.ic_label_fill, alarm.label.ifBlank { "Add a name" }, "Shown when it rings",
            onClick = { onOpen(Panel.NAME) }
        )
        OptionRow(
            R.drawable.ic_timer,
            if (alarm.autoSilenceMinutes <= 0) "Never gives up" else "Gives up after ${alarm.autoSilenceMinutes} minute" + (if (alarm.autoSilenceMinutes == 1) "" else "s"),
            "If nobody solves it", onClick = { onOpen(Panel.GIVE_UP) }
        )
        if (!app.isNew) {
            OptionRow(
                R.drawable.ic_delete, "Delete this alarm", tint = Hue.Rose, ink = Hue.Rose, trailing = {},
                onClick = {
                    SoundPreview.stop()
                    AlarmScheduler.remove(context, alarm.id)
                    notices.show("${alarm.clockFull(is24)} deleted", R.drawable.ic_delete)
                    app.back()
                }
            )
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/edit/EditSheets.kt`

```kotlin
package com.amrit.jaago.ui.edit

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.GentleSound
import com.amrit.jaago.model.SoundProfile
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.SoundPreview
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Choices
import com.amrit.jaago.ui.kit.Field
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.NumberPad
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.SunSlider
import com.amrit.jaago.ui.kit.SunSwitch
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Photos
import com.amrit.jaago.ui.scene.Thumb
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
internal fun BoxScope.EditSheets(
    panel: Panel?,
    app: AppState,
    alarm: Alarm,
    light: Float,
    is24: Boolean,
    onChange: (Alarm) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit
) {
    Sheet(
        panel,
        title = {
            when (it) {
                Panel.TIME -> null
                Panel.SOUND -> "What wakes you"
                Panel.SNOOZE -> "Snooze"
                Panel.VIEW -> "What you wake up to"
                Panel.NAME -> "Name"
                Panel.GIVE_UP -> "If nobody solves it"
                Panel.LEAVE -> "Keep your changes?"
            }
        },
        sub = {
            when (it) {
                Panel.SNOOZE -> "Every snooze adds one more question."
                Panel.GIVE_UP -> "It stops by itself after this long and is written down as missed."
                Panel.LEAVE -> if (app.isNew) "This alarm is not saved yet." else "They are not saved yet."
                else -> null
            }
        },
        onClose = { SoundPreview.stop(); onClose() }
    ) {
        when (it) {
            Panel.TIME -> TypeTime(alarm.minuteOfDay, is24) { m ->
                onChange(alarm.copy(hour = m / 60, minute = m % 60))
                onClose()
            }
            Panel.SOUND -> Sounds(alarm, onChange)
            Panel.SNOOZE -> Snoozes(alarm, onChange)
            Panel.VIEW -> Views(alarm, light, onChange)
            Panel.NAME -> Name(alarm, onChange, onClose)
            Panel.GIVE_UP -> {
                Choices(listOf(1, 5, 10, 15, 30, 60).map { m -> m to "$m" }, alarm.autoSilenceMinutes, height = 50.dp) { m ->
                    onChange(alarm.copy(autoSilenceMinutes = m))
                }
                Spacer(Modifier.height(8.dp))
                Text("minutes", style = Type.Small, color = Hue.Snow50)
                Done(onClose)
            }
            Panel.LEAVE -> {
                BigButton("Save", onClick = onSave)
                Spacer(Modifier.height(10.dp))
                BigButton(if (app.isNew) "Leave without saving" else "Throw the changes away", tint = Tint.SOFT) {
                    onClose()
                    app.back()
                }
            }
        }
    }
}

@Composable
private fun Done(onClose: () -> Unit) {
    Spacer(Modifier.height(20.dp))
    BigButton("Done", onClick = onClose)
}

// ------------------------------------------------------------------ typing the time

/** Reads "530" as 5:30, "1745" as 17:45, "7" as 7:00. Null while it is no time yet. */
internal fun readTime(typed: String, is24: Boolean, pm: Boolean): Int? {
    if (typed.isEmpty()) return null
    val h: Int
    val m: Int
    when (typed.length) {
        1 -> { h = typed.toInt(); m = 0 }
        2 -> { h = typed.toInt(); m = 0; if (h > (if (is24) 23 else 12)) return null }
        3 -> { h = typed.take(1).toInt(); m = typed.drop(1).toInt() }
        else -> { h = typed.take(2).toInt(); m = typed.substring(2, 4).toInt() }
    }
    if (m > 59 || h > 23) return null
    // 17:45 can only mean one thing, whichever clock is used.
    if (is24 || h > 12 || h == 0) return h * 60 + m
    return (h % 12 + if (pm) 12 else 0) * 60 + m
}

/** What has been typed, with the colon where it belongs, and what is still missing. */
internal fun typedParts(typed: String, is24: Boolean): Pair<String, String> = when (typed.length) {
    0 -> "" to ""
    1 -> typed to ":00"
    2 -> if (typed.toInt() <= (if (is24) 23 else 12)) typed to ":00" else "${typed[0]}:${typed[1]}" to "0"
    3 -> "${typed[0]}:${typed.drop(1)}" to ""
    else -> "${typed.take(2)}:${typed.drop(2)}" to ""
}

@Composable
private fun TypeTime(minute: Int, is24: Boolean, onDone: (Int) -> Unit) {
    var typed by remember { mutableStateOf("") }
    var pm by remember { mutableStateOf(minute >= 720) }
    val value = readTime(typed, is24, pm)
    val wrong = typed.length >= 3 && value == null
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val (have, missing) = typedParts(typed, is24)
        Text(
            buildAnnotatedString {
                if (typed.isEmpty()) withStyle(SpanStyle(Hue.Snow30)) { append(Say.clock(minute, is24)) }
                else {
                    withStyle(SpanStyle(if (wrong) Hue.Rose else Hue.Snow)) { append(have) }
                    withStyle(SpanStyle(Hue.Snow30)) { append(missing) }
                }
            },
            Modifier.weight(1f), style = Type.of(66.0, 640, 1.1, -.05), maxLines = 1
        )
        if (!is24) Choices(listOf(false to "am", true to "pm"), pm, Modifier.width(128.dp), 50.dp) { pm = it }
    }
    Spacer(Modifier.height(16.dp))
    NumberPad(
        canFinish = value != null,
        onDigit = { if (typed.length < 4) typed += it },
        onBack = { typed = typed.dropLast(1) },
        onClear = { typed = "" },
        onDone = { value?.let(onDone) }
    )
}

// ------------------------------------------------------------------------- sound

@Composable
private fun Sounds(alarm: Alarm, onChange: (Alarm) -> Unit) {
    val context = LocalContext.current
    var playing by remember { mutableStateOf<SoundProfile?>(null) }
    LaunchedEffect(playing) {
        if (playing != null) {
            delay(7000)
            playing = null
        }
    }
    DisposableEffect(Unit) { onDispose { SoundPreview.stop() } }
    fun toggle(s: SoundProfile) {
        if (playing == s) {
            SoundPreview.stop()
            playing = null
        } else {
            SoundPreview.play(context, s, alarm.extraLoud)
            playing = s
        }
    }
    SoundProfile.values().forEach { s ->
        val chosen = s == alarm.sound
        Row(
            Modifier.fillMaxWidth().heightIn(min = 62.dp).tap(s.title, Role.RadioButton, dip = .985f) {
                onChange(alarm.copy(sound = s))
                if (playing != null) toggle(s)
            },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Mark(chosen)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f).padding(vertical = 7.dp)) {
                Text(s.title, style = Type.Row, color = Hue.Snow)
                Text(s.blurb, style = Type.Small, color = Hue.Snow50)
            }
            Spacer(Modifier.width(10.dp))
            val on = playing == s
            Box(
                Modifier.size(44.dp).tap(if (on) "Stop" else "Listen", dip = .9f) { toggle(s) }
                    .background(if (on) Hue.Sun else Hue.High, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Sym(
                    if (on) R.drawable.ic_stop_fill else R.drawable.ic_play_arrow_fill, 24.dp,
                    if (on) Hue.OnSun else Hue.Snow, if (on) "Stop ${s.title}" else "Listen to ${s.title}"
                )
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth()) {
        Text("Volume", Modifier.weight(1f), style = Type.Row, color = Hue.Snow)
        Text("${alarm.volumePercent}%", style = Type.Row, color = Hue.Snow70)
    }
    SunSlider((alarm.volumePercent - 10) / 90f, "Volume", 9) { v ->
        onChange(alarm.copy(volumePercent = 10 + (v * 9).roundToInt() * 10))
    }
    Text("Set while it rings, then put back.", style = Type.Small, color = Hue.Snow50)
    Spacer(Modifier.height(18.dp))
    Text("Gets loud slowly", style = Type.Row, color = Hue.Snow)
    Spacer(Modifier.height(9.dp))
    Choices(
        listOf(0 to "Off", 30 to "30 s", 60 to "1 min", 120 to "2 min", 300 to "5 min"), alarm.rampSeconds
    ) { onChange(alarm.copy(rampSeconds = it)) }
    Spacer(Modifier.height(10.dp))
    SwitchRow(R.drawable.ic_volume_up_fill, "Extra loud", "Pushes the tone until it bites", alarm.extraLoud) {
        onChange(alarm.copy(extraLoud = it))
    }
    SwitchRow(R.drawable.ic_mobile_vibrate, "Buzz too", null, alarm.vibrate) { onChange(alarm.copy(vibrate = it)) }
    Spacer(Modifier.height(24.dp))
    Text("Gentle, then serious", style = Type.of(16.0, 640, 1.3), color = Hue.Sun)
    Spacer(Modifier.height(4.dp))
    Text("One minute of soft melody, then the siren.", style = Type.Small, color = Hue.Snow50)
    Spacer(Modifier.height(10.dp))
    SwitchRow(R.drawable.ic_bedtime_fill, "Start gentle", "Melody first, siren after one minute", alarm.gentleFirst) {
        onChange(alarm.copy(gentleFirst = it))
    }
    if (alarm.gentleFirst) {
        Spacer(Modifier.height(10.dp))
        Text("First minute sound", style = Type.Row, color = Hue.Snow)
        Spacer(Modifier.height(9.dp))
        Choices(GentleSound.values().map { it to it.title }, alarm.gentleSound) {
            onChange(alarm.copy(gentleSound = it))
        }
        Spacer(Modifier.height(4.dp))
        Text(alarm.gentleSound.blurb, style = Type.Small, color = Hue.Snow50)
    }
    Spacer(Modifier.height(18.dp))
    Text("While it rings", style = Type.of(16.0, 640, 1.3), color = Hue.Sun)
    Spacer(Modifier.height(10.dp))
    SwitchRow(R.drawable.ic_chat_fill, "Speak the time", "Reads the time and your targets aloud", alarm.speakTime) {
        onChange(alarm.copy(speakTime = it))
    }
    SwitchRow(R.drawable.ic_flashlight_on_fill, "Flash the torch", "Blinks the camera flash", alarm.flashTorch) {
        onChange(alarm.copy(flashTorch = it))
    }
    SwitchRow(R.drawable.ic_speaker_fill, "Speaker, not earphones", "Plays through the speaker even if headphones are in", alarm.speakerOnly) {
        onChange(alarm.copy(speakerOnly = it))
    }
    Spacer(Modifier.height(18.dp))
    Text("Still up?", style = Type.of(16.0, 640, 1.3), color = Hue.Sun)
    Spacer(Modifier.height(4.dp))
    Text("Five minutes after you get up, checks you are still awake.", style = Type.Small, color = Hue.Snow50)
    Spacer(Modifier.height(10.dp))
    SwitchRow(R.drawable.ic_timer, "Still up? check", "100-second countdown \u2014 no tap means you fell back asleep", alarm.stillUpCheck) {
        onChange(alarm.copy(stillUpCheck = it))
    }
}

@Composable
internal fun SwitchRow(icon: Int, title: String, sub: String?, on: Boolean, modifier: Modifier = Modifier, onChange: (Boolean) -> Unit) {
    OptionRow(icon, title, sub, modifier, trailing = { SunSwitch(on, title, onChange = onChange) })
}

/** A small sun for the chosen one, an empty ring for the others. */
@Composable
internal fun Mark(on: Boolean) {
    Box(
        Modifier.size(24.dp).then(
            if (on) Modifier.background(Hue.Sun, CircleShape) else Modifier.border(2.dp, Hue.Snow30, CircleShape)
        ),
        contentAlignment = Alignment.Center
    ) { if (on) Sym(R.drawable.ic_check, 17.dp, Hue.OnSun) }
}

// ------------------------------------------------------------------------ snooze

@Composable
private fun Snoozes(alarm: Alarm, onChange: (Alarm) -> Unit) {
    val minutes = if (alarm.snoozeEnabled) alarm.snoozeMinutes else 0
    Choices(listOf(0 to "None", 3 to "3", 5 to "5", 10 to "10", 15 to "15"), minutes, height = 50.dp) {
        onChange(alarm.copy(snoozeMinutes = it, maxSnoozes = alarm.maxSnoozes.coerceAtLeast(1)))
    }
    Spacer(Modifier.height(8.dp))
    Text(if (minutes == 0) "It rings until you are up." else "minutes each time", style = Type.Small, color = Hue.Snow50)
    if (minutes > 0) {
        Spacer(Modifier.height(20.dp))
        Text("How many times", style = Type.Row, color = Hue.Snow)
        Spacer(Modifier.height(9.dp))
        Choices(listOf(1 to "1", 2 to "2", 3 to "3", 5 to "5"), alarm.maxSnoozes, height = 50.dp) {
            onChange(alarm.copy(maxSnoozes = it))
        }
    }
    Spacer(Modifier.height(4.dp))
}

// --------------------------------------------------------------------- landscape

@Composable
private fun Views(alarm: Alarm, light: Float, onChange: (Alarm) -> Unit) {
    val context = LocalContext.current
    val notices = LocalNotices.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf(alarm.photo) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            val id = Photos.import(context, uri)
            busy = false
            if (id == null) notices.show("That picture could not be opened", R.drawable.ic_error_fill)
            else {
                last = id
                onChange(alarm.copy(wallpaper = id))
            }
        }
    }
    fun pick() = picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ViewCard("Himalaya", alarm.photo == null, Modifier.weight(1f), onClick = { onChange(alarm.copy(wallpaper = "auto")) }) {
            Thumb(light, null, it)
        }
        val own = last
        ViewCard(if (busy) "One moment" else "My photo", alarm.photo != null, Modifier.weight(1f), onClick = {
            if (own != null && alarm.photo == null) onChange(alarm.copy(wallpaper = own)) else pick()
        }) {
            if (own != null) Thumb(light, own, it)
            else Box(it.background(Hue.Raised), contentAlignment = Alignment.Center) { Sym(R.drawable.ic_image_fill, 34.dp, Hue.Snow50) }
        }
    }
    Spacer(Modifier.height(14.dp))
    Text(
        "The Himalaya follows the real light of your city, from night to day. A photo stays as it is.",
        style = Type.Small, color = Hue.Snow50
    )
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun ViewCard(name: String, on: Boolean, modifier: Modifier, onClick: () -> Unit, picture: @Composable (Modifier) -> Unit) {
    Column(modifier.tap(name, Role.RadioButton, onClick = onClick)) {
        Box(
            Modifier.fillMaxWidth().height(128.dp)
                .border(3.dp, if (on) Hue.Sun else Color.Transparent, RoundedCornerShape(26.dp)).padding(5.dp)
        ) { picture(Modifier.fillMaxWidth().height(118.dp).clip(RoundedCornerShape(21.dp))) }
        Spacer(Modifier.height(7.dp))
        Text(name, Modifier.fillMaxWidth(), style = Type.of(15.0, 600, 1.2, align = TextAlign.Center), color = if (on) Hue.Snow else Hue.Snow70)
    }
}

// -------------------------------------------------------------------------- name

@Composable
private fun Name(alarm: Alarm, onChange: (Alarm) -> Unit, onClose: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(260)
        runCatching { focus.requestFocus() }
    }
    Field(
        alarm.label, "Polity revision", Modifier.focusRequester(focus),
        keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        actions = KeyboardActions(onDone = { onClose() }),
        leading = R.drawable.ic_label
    ) { onChange(alarm.copy(label = it.take(40))) }
    Done(onClose)
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/edit/MissionsPage.kt`

```kotlin
package com.amrit.jaago.ui.edit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.times
import androidx.compose.ui.zIndex
import com.amrit.jaago.R
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Dot
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Page
import com.amrit.jaago.ui.kit.Pill
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Choose what has to be done before it goes quiet, and in which order. */
@Composable
fun MissionsPage(app: AppState) {
    val alarm = app.draft ?: return
    val page = LocalPage.current
    val notices = LocalNotices.current
    val senses = rememberSenses()
    val scope = rememberCoroutineScope()
    val missions = alarm.challenges
    val scroll = rememberScrollState()
    var orderTop by remember { mutableIntStateOf(0) }

    fun change(list: List<ChallengeSpec>) { app.draft = (app.draft ?: alarm).copy(challenges = list) }

    fun add(kind: Kind) {
        if (missions.size >= Alarm.MAX_MISSIONS) {
            notices.show("Five is the most. Take one away.", R.drawable.ic_info)
            return
        }
        when {
            kind == Kind.LIGHT && !senses.hasLight -> notices.show("This phone has no light sensor.", R.drawable.ic_info)
            fresh(kind)?.usesMotion == true && !senses.hasMotion -> notices.show("This phone does not feel how it moves.", R.drawable.ic_info)
            // These two begin with the camera.
            kind == Kind.BARCODE -> { app.scanSlot = null; app.open(Screen.SCAN) }
            kind == Kind.SPOT -> { app.scanSlot = null; app.open(Screen.SPOT) }
            else -> app.setup = fresh(kind)?.let { Setup(it, null) }
        }
    }

    val tile = tileHeight(page, LocalDensity.current.fontScale)
    Box(Modifier.fillMaxSize().background(Hue.Ground)) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Text("How will you wake?", Modifier.padding(start = 24.dp, top = 92.dp + page.top), style = Type.Title, color = Hue.Snow)
            Spacer(Modifier.height(18.dp))
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Kind.values().toList().chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { kind ->
                            val places = missions.indices.filter { Kind.of(missions[it]) == kind }
                            MissionTile(kind, places.map { it + 1 }, Modifier.weight(1f), tile) {
                                val first = places.firstOrNull()
                                if (first == null) add(kind) else app.setup = Setup(missions[first], first)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(
                if (missions.isEmpty()) "Nothing to solve yet" else "In this order",
                Modifier.padding(horizontal = 24.dp).onPlaced { orderTop = it.positionInParent().y.toInt() }, style = Type.Section, color = Hue.Snow
            )
            if (missions.isEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Without a mission it stops with one pull. Tap a card above to make it harder.",
                    Modifier.padding(horizontal = 24.dp), style = Type.Note, color = Hue.Snow70
                )
            }
            Spacer(Modifier.height(14.dp))
            Order(missions, onOrder = { change(it) }) { i -> app.setup = Setup(missions[i], i) }
            Spacer(Modifier.height(150.dp + page.bottom))
        }

        TopFade({ Hue.Ground }, scroll, buttons = true, after = 4.dp)
        Box(Modifier.padding(start = 14.dp, top = 40.dp + page.top)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.back() }
        }
        val ceiling = with(LocalDensity.current) { (96.dp + page.top).roundToPx() }
        Tray(missions, Modifier.align(Alignment.BottomCenter), onList = { scope.launch { scroll.animateScrollTo(orderTop - ceiling) } }) { app.back() }

        SetupSheet(app, alarm) { add(it) }
    }
}

/**
 * As low as it takes for the heading below the tiles to stand clear above the tray:
 * it says that there is more to see. On a short phone the page scrolls anyway.
 */
private fun tileHeight(page: Page, text: Float): Dp {
    val rest = 92.dp + page.top + 32.4f.dp * text + 18.dp + 3 * 14.dp + 28.dp + 22.8f.dp * text + 14.dp
    val tray = 74.dp + page.bottom
    val tile = (page.height - rest - tray) / 4 - 7.dp - 16.2f.dp * text
    return if (tile < 78.dp) 92.dp else minOf(tile, 100.dp)
}

/** A mission as it is offered first. The two that begin with the camera have none. */
private fun fresh(kind: Kind): ChallengeSpec? = when (kind) {
    Kind.LIGHT -> ChallengeSpec.Light(80)
    Kind.BARCODE, Kind.SPOT -> null
    Kind.MATHS -> ChallengeSpec.Maths(MathDifficulty.MEDIUM, 3)
    Kind.TYPE -> ChallengeSpec.Typing(TypingDifficulty.HARD, 1)
    Kind.QUIZ -> ChallengeSpec.Quiz()
    Kind.MEMORY -> ChallengeSpec.Memory()
    Kind.TARGETS -> ChallengeSpec.Targets()
    Kind.STEPS -> ChallengeSpec.Steps()
    Kind.SHAKE -> ChallengeSpec.Shake()
    Kind.SQUATS -> ChallengeSpec.Squats()
    Kind.FIND -> ChallengeSpec.FindIt()
}

/** The missions on their road to the sun. Drag one by its handle to move it. */
@Composable
private fun Order(missions: List<ChallengeSpec>, onOrder: (List<ChallengeSpec>) -> Unit, onOpen: (Int) -> Unit) {
    val rowHeight = 66.dp
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    var held by remember { mutableIntStateOf(-1) }
    var moved by remember { mutableFloatStateOf(0f) }
    val list by rememberUpdatedState(missions)

    fun target(rowPx: Float): Int =
        if (held < 0) -1 else (held + (moved / rowPx).roundToInt()).coerceIn(0, list.lastIndex.coerceAtLeast(0))

    fun swap(from: Int, to: Int) {
        if (from == to || from !in list.indices || to !in list.indices) return
        onOrder(list.toMutableList().apply { add(to, removeAt(from)) })
    }

    Box(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().drawBehind {
                // The dotted road behind the icons, down to the sun
                val u = 1.dp.toPx()
                var y = 33 * u
                val end = missions.size * rowHeight.toPx() + 33 * u
                while (y < end) {
                    drawCircle(Hue.Snow30, 1.25f * u, Offset(47 * u, y))
                    y += 5 * u
                }
            }
        ) {
            missions.forEachIndexed { i, spec ->
                val lifted = held == i
                val shift by animateFloatAsState(
                    if (held < 0 || lifted) 0f else with(LocalDensity.current) {
                        val h = rowHeight.toPx()
                        val t = target(h)
                        if (i in (held + 1)..t) -h else if (i in t until held) h else 0f
                    }, spring(.8f, 500f), label = "shift"
                )
                Row(
                    Modifier.fillMaxWidth().height(rowHeight).zIndex(if (lifted) 1f else 0f)
                        .graphicsLayer {
                            translationY = if (lifted) moved else if (held >= 0) shift else 0f
                            val s = if (lifted) 1.02f else 1f
                            scaleX = s
                            scaleY = s
                        }
                        .padding(horizontal = 16.dp, vertical = 3.dp)
                        .then(if (lifted) Modifier.background(Hue.Raised, RoundedCornerShape(24.dp)) else Modifier)
                        .semantics {
                            customActions = listOf(
                                CustomAccessibilityAction("Move up") { swap(i, i - 1); true },
                                CustomAccessibilityAction("Move down") { swap(i, i + 1); true }
                            )
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        Modifier.weight(1f).height(60.dp).tap("Change", dip = .985f) { onOpen(i) }.padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Dot(Say.icon(spec))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(Say.name(spec), style = Type.Row, color = Hue.Snow, maxLines = 1)
                            Text(Say.detail(spec), style = Type.Small, color = Hue.Snow50, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (missions.size > 1) Handle(
                        Modifier.pointerInput(i, missions.size) {
                            val h = rowHeight.toPx()
                            detectVerticalDragGestures(
                                onDragStart = { held = i; moved = 0f; Buzz.long(view) },
                                onDragEnd = {
                                    val from = held
                                    val to = target(h)
                                    scope.launch {
                                        Animatable(moved).animateTo((to - from) * h, spring(.9f, 700f)) { moved = value }
                                        swap(from, to)
                                        held = -1
                                        moved = 0f
                                    }
                                },
                                onDragCancel = { held = -1; moved = 0f }
                            ) { change, dy ->
                                change.consume()
                                val before = target(h)
                                moved = (moved + dy).coerceIn(-i * h - h * .3f, (list.lastIndex - i) * h + h * .3f)
                                if (target(h) != before) Buzz.tick(view)
                            }
                        }
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().height(rowHeight).padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Dot(R.drawable.ic_light_mode_fill, background = Hue.Sun, tint = Hue.OnSun)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Awake", style = Type.Row, color = Hue.Snow)
                    Text("Only now it goes quiet", style = Type.Small, color = Hue.Snow50)
                }
            }
        }
    }
}

@Composable
private fun Handle(modifier: Modifier) {
    Box(modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(18.dp, 14.dp)) {
            val h = 2.4f.dp.toPx()
            for (y in listOf(0f, (size.height - h) / 2, size.height - h)) {
                drawRoundRect(Hue.Snow50, Offset(0f, y), Size(size.width, h), CornerRadius(h / 2))
            }
        }
    }
}

@Composable
private fun Tray(missions: List<ChallengeSpec>, modifier: Modifier, onList: () -> Unit, onDone: () -> Unit) {
    val page = LocalPage.current
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)).background(Hue.Sheet)
            .padding(start = 24.dp, end = 20.dp, top = 18.dp, bottom = page.bottom + 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).tap("Show the order", dip = .985f, onClick = onList)) {
            Text(Say.effort(missions), style = Type.of(16.5, 620, 1.25), color = Hue.Snow, maxLines = 1)
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (missions.isEmpty()) Text("One pull and it stops", style = Type.Small, color = Hue.Snow70)
                // Five of them have to stand closer together.
                val gap = if (missions.size > 4) 2.dp else 6.dp
                missions.forEachIndexed { i, c ->
                    if (i > 0) Sym(R.drawable.ic_arrow_forward, 15.dp, Hue.Snow50, modifier = Modifier.padding(horizontal = gap).size(15.dp))
                    Sym(Say.icon(c, filled = true), 22.dp, Hue.Sun)
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Pill("Done", height = 52.dp, onClick = onDone)
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/edit/ScanPage.kt`

```kotlin
package com.amrit.jaago.ui.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Dot
import com.amrit.jaago.ui.kit.Field
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.scan.ScanMood
import com.amrit.jaago.ui.scan.ScanView

private class Hit(val value: String, val format: String)

/** Save a code to look for in the morning. Only its text is kept, on this phone. */
@Composable
fun ScanPage(app: AppState, found: Pair<String, String>? = null) {
    val page = LocalPage.current
    val view = LocalView.current
    val focus = LocalFocusManager.current
    var hit by remember { mutableStateOf(found?.let { Hit(it.first, it.second) }) }
    var place by remember {
        mutableStateOf((app.scanSlot?.let { app.draft?.challenges?.getOrNull(it) } as? ChallengeSpec.Barcode)?.label.orEmpty())
    }

    fun use(h: Hit) {
        val alarm = app.draft ?: return app.back()
        val spec = ChallengeSpec.Barcode(h.value, h.format, place.trim())
        val list = alarm.challenges.toMutableList()
        val slot = app.scanSlot
        if (slot != null && slot in list.indices) list[slot] = spec
        else if (list.size < Alarm.MAX_MISSIONS) list.add(spec)
        app.draft = alarm.copy(challenges = list)
        app.scanSlot = null
        app.back()
    }

    Box(Modifier.fillMaxSize().background(Hue.Ground)) {
        ScanView(
            "Scan something\nfar from your bed", "Toothpaste, a book, the tea packet. Any barcode or QR code.",
            if (hit == null) ScanMood.LOOKING else ScanMood.FOUND,
            onFailure = {},
            onCode = { value, format ->
                if (hit == null) {
                    Buzz.yes(view)
                    hit = Hit(value, format)
                }
            }
        ) {
            Text(
                "It has to be there every morning.",
                style = Type.of(15.0, 520, 1.3, align = TextAlign.Center), color = Hue.Snow70
            )
        }
        Box(Modifier.padding(start = 14.dp, top = 44.dp + page.top)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.scanSlot = null; app.back() }
        }

        Sheet(hit, onClose = { hit = null }) { h ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Dot(R.drawable.ic_check, 52.dp, Hue.Leaf, Hue.OnLeaf, 30.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Got it", style = Type.Header, color = Hue.Snow)
                    Text("${h.format}  ${mask(h.value)}", style = Type.Note, color = Hue.Snow70, maxLines = 1)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("What is it, and where?", style = Type.Row, color = Hue.Snow)
            Spacer(Modifier.height(9.dp))
            Field(
                place, "Toothpaste, bathroom shelf",
                keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                actions = KeyboardActions(onDone = { focus.clearFocus() })
            ) { place = it.take(40) }
            Spacer(Modifier.height(8.dp))
            Text("You will read this half asleep. Only this exact code stops the alarm.", style = Type.Small, color = Hue.Snow50)
            Spacer(Modifier.height(20.dp))
            BigButton("Use this code") { use(h) }
            Spacer(Modifier.height(10.dp))
            BigButton("Scan something else", Modifier.fillMaxWidth(), tint = Tint.SOFT) { hit = null }
        }
    }
}

/** Enough of the code to recognise it, not enough to type it from memory. */
internal fun mask(value: String): String {
    val v = value.trim()
    return when {
        v.length <= 4 -> "•".repeat(v.length)
        v.length <= 10 -> v.take(2) + "•".repeat(v.length - 4) + v.takeLast(2)
        else -> v.take(3) + "••••••" + v.takeLast(3)
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/edit/SetupSheet.kt`

```kotlin
package com.amrit.jaago.ui.edit

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.challenge.MathChallenge
import com.amrit.jaago.challenge.TypingChallenge
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Item
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.MemoryLevel
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.Subject
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.quiz.QuizBank
import com.amrit.jaago.quiz.QuizLog
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Choices
import com.amrit.jaago.ui.kit.Field
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.Stepper
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tick
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.ring.LocalLuck
import com.amrit.jaago.ui.ring.pretty
import com.amrit.jaago.ui.scan.Spots
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** The mission being set up. [slot] is where it stands in the list, or null for a new one. */
class Setup(spec: ChallengeSpec, val slot: Int?) {
    var spec by mutableStateOf(spec)

    /** The goal of "Light on" follows the lamp in the room until somebody sets it by hand. */
    internal var follows by mutableStateOf(slot == null)

    /** The least light felt since this sheet opened. */
    internal var darkest by mutableFloatStateOf(Float.MAX_VALUE)
}

/**
 * How bright the room has to become when the lamp gives [lamp] lux: well below that,
 * because in the morning the phone is held another way.
 */
internal fun luxGoal(lamp: Float): Int = ((lamp * .6f / 10).roundToInt() * 10).coerceIn(ChallengeSpec.Light.RANGE.first, 120)

@Composable
internal fun BoxScope.SetupSheet(app: AppState, alarm: Alarm, onAnother: (Kind) -> Unit) {
    fun keep(s: Setup) {
        val now = app.draft ?: alarm
        val list = now.challenges.toMutableList()
        if (s.slot != null && s.slot in list.indices) list[s.slot] = s.spec
        else if (list.size < Alarm.MAX_MISSIONS) list.add(s.spec)
        app.draft = now.copy(challenges = list)
        app.setup = null
    }
    Sheet(
        app.setup,
        title = { Say.name(it.spec) },
        sub = {
            when (it.spec) {
                is ChallengeSpec.Light -> "The phone feels the room get brighter. You have to leave the bed to do it."
                is ChallengeSpec.Barcode -> "You get up, find it and scan it again."
                is ChallengeSpec.PhotoSpot -> "You go there and show the camera the same view."
                is ChallengeSpec.Maths -> "A wrong answer costs three seconds and brings a new question."
                is ChallengeSpec.Typing -> "Letter by letter. Pasting does not work."
                is ChallengeSpec.Quiz -> "Questions for the Prelims. Wrong ones return another morning."
                is ChallengeSpec.Memory -> "Some tiles light up. Tap the same ones when they are dark again."
                is ChallengeSpec.Targets -> "Write down what you will finish. You see it again all day."
                is ChallengeSpec.Steps -> "Take the phone with you and walk. It feels every step."
                is ChallengeSpec.Shake -> "Hard, there and back. The sun fills with every shake."
                is ChallengeSpec.Squats -> "Hold the phone in front of you with both hands. It counts each one."
                is ChallengeSpec.FindIt -> "It names a thing. You find it and point the camera at it."
            }
        },
        onClose = { app.setup = null },
        foot = { s ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigButton("Try it", Modifier.weight(1f), R.drawable.ic_play_arrow_fill, Tint.QUIET) {
                    // The sheet is still open, and as it was left, on the way back.
                    app.trial = s.spec
                    app.open(Screen.TRY)
                }
                BigButton(if (s.slot == null) "Add it" else "Done", Modifier.weight(1.25f)) { keep(s) }
            }
            // While somebody types there is room for one row.
            if (s.slot != null && WindowInsets.ime.getBottom(LocalDensity.current) == 0) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigButton("Take it away", Modifier.weight(1f), tint = Tint.ROSE, height = 50.dp) {
                        val draft = app.draft ?: alarm
                        app.draft = draft.copy(challenges = draft.challenges.filterIndexed { i, _ -> i != s.slot })
                        app.setup = null
                    }
                    if (alarm.challenges.size < Alarm.MAX_MISSIONS) BigButton("Add another", Modifier.weight(1f), tint = Tint.SOFT, height = 50.dp) {
                        keep(s)
                        onAnother(Kind.of(s.spec))
                    }
                }
            }
        }
    ) { s ->
        when (val now = s.spec) {
            is ChallengeSpec.Light -> LightSetup(now, s)
            is ChallengeSpec.Barcode -> {
                Label(now.label, "Toothpaste, bathroom shelf", onDone = { keep(s) }) { s.spec = now.copy(label = it) }
                Spacer(Modifier.height(8.dp))
                OptionRow(R.drawable.ic_barcode_scanner, "Scan another code", "Now: ${now.format} ${mask(now.value)}", onClick = {
                    app.setup = null
                    app.scanSlot = s.slot
                    app.open(Screen.SCAN)
                })
            }
            is ChallengeSpec.PhotoSpot -> {
                val picture = rememberSpot(now.picture)
                if (picture != null) {
                    Image(
                        picture, "Your picture", Modifier.fillMaxWidth().height(172.dp).clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(16.dp))
                }
                Label(now.label, "Washbasin, bathroom", onDone = { keep(s) }) { s.spec = now.copy(label = it) }
                Spacer(Modifier.height(8.dp))
                OptionRow(
                    R.drawable.ic_photo_camera, "Take another picture",
                    if (picture == null) "The old one is gone" else null,
                    onClick = {
                        app.setup = null
                        app.scanSlot = s.slot
                        app.open(Screen.SPOT)
                    }
                )
            }
            is ChallengeSpec.Maths -> {
                Choices(MathDifficulty.values().map { it to it.title }, now.difficulty, height = 50.dp) { s.spec = now.copy(difficulty = it) }
                Spacer(Modifier.height(12.dp))
                Example(remember(now.difficulty) { pretty(MathChallenge.generate(now.difficulty).prompt) })
                Spacer(Modifier.height(12.dp))
                Stepper(now.count, 1..10, "${now.count} ${Say.many(now.count, "question")}") { s.spec = now.copy(count = it) }
            }
            is ChallengeSpec.Typing -> {
                Choices(TypingDifficulty.values().map { it to it.title }, now.difficulty, height = 50.dp) { s.spec = now.copy(difficulty = it) }
                Spacer(Modifier.height(12.dp))
                Example(remember(now.difficulty) { TypingChallenge.pick(now.difficulty).take(84).substringBeforeLast(' ') + " …" })
                Spacer(Modifier.height(12.dp))
                Stepper(now.count, 1..5, "${now.count} ${Say.many(now.count, "paragraph")}") { s.spec = now.copy(count = it) }
                Spacer(Modifier.height(6.dp))
                val draft = app.draft ?: alarm
                SwitchRow(R.drawable.ic_keyboard_fill, "Capital letters must match", null, draft.strictTyping) {
                    app.draft = draft.copy(strictTyping = it)
                }
                // What was chosen here is kept, so nothing is lost on the way back.
                OptionRow(R.drawable.ic_menu_book, "My own paragraphs", "Type your notes instead", onClick = {
                    keep(s)
                    app.open(Screen.PASSAGES)
                })
            }
            is ChallengeSpec.Quiz -> QuizSetup(now) { s.spec = it }
            is ChallengeSpec.Memory -> MemorySetup(now) { s.spec = it }
            is ChallengeSpec.Targets ->
                Stepper(now.count, ChallengeSpec.Targets.RANGE, "${now.count} ${Say.many(now.count, "target")}") { s.spec = now.copy(count = it) }
            is ChallengeSpec.Steps -> {
                Stepper(now.count, ChallengeSpec.Steps.RANGE, "${now.count} steps", step = 10) { s.spec = now.copy(count = it) }
                Hint("About ${(now.count * .65f / 5).roundToInt() * 5} metres, there and back.")
            }
            is ChallengeSpec.Shake -> {
                Stepper(now.count, ChallengeSpec.Shake.RANGE, "${now.count} shakes", step = 10) { s.spec = now.copy(count = it) }
                Hint("About ${(now.count / 3f / 5).roundToInt().coerceAtLeast(1) * 5} seconds if you do not stop.")
            }
            is ChallengeSpec.Squats -> {
                Stepper(now.count, ChallengeSpec.Squats.RANGE, "${now.count} squats", step = 5) { s.spec = now.copy(count = it) }
                Hint("If your knees hurt, take steps instead.")
            }
            is ChallengeSpec.FindIt -> FindSetup(now) { s.spec = it }
        }
    }
}

/** A picture of a place, read once. */
@Composable
internal fun rememberSpot(name: String): ImageBitmap? {
    val context = LocalContext.current
    val picture by produceState<ImageBitmap?>(null, name) {
        value = withContext(Dispatchers.IO) { Spots.load(context, name)?.asImageBitmap() }
    }
    return picture
}

/** "Toothpaste, bathroom shelf": what it is, a comma, and where. */
@Composable
internal fun Label(text: String, hint: String, onDone: () -> Unit, onChange: (String) -> Unit) {
    Text("What is it, and where?", style = Type.Row, color = Hue.Snow)
    Spacer(Modifier.height(9.dp))
    Field(
        text, hint,
        keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        actions = KeyboardActions(onDone = { onDone() })
    ) { onChange(it.take(40)) }
}

@Composable
private fun Hint(text: String, color: Color = Hue.Snow50) {
    Text(text, Modifier.padding(start = 4.dp, end = 4.dp, top = 11.dp), style = Type.Small, color = color)
}

/** What it can look like at five in the morning. */
@Composable
private fun Example(text: String) {
    Column(Modifier.fillMaxWidth().background(Hue.Low, RoundedCornerShape(22.dp)).padding(horizontal = 18.dp, vertical = 14.dp)) {
        Text("For example", style = Type.Label, color = Hue.Snow50)
        Spacer(Modifier.height(3.dp))
        Text(
            text,
            style = if (text.length < 22) Type.of(24.0, 640, 1.2) else Type.of(16.0, 540, 1.35),
            color = Hue.Snow, maxLines = 3, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LightSetup(spec: ChallengeSpec.Light, s: Setup) {
    val senses = rememberSenses()
    val lux by produceState<Float?>(null, senses) { senses.light().collect { s.darkest = minOf(s.darkest, it); value = it } }
    val now = lux ?: 0f
    val lit = now >= 40f
    // The sun is brighter than any lamp, and a goal taken from it could not be reached at five.
    // A room that was dark for a moment has curtains, so there it was the lamp.
    val day = remember { isDay(Now.millis()) }
    val sunny = day && s.darkest > 20f
    LaunchedEffect(now) { if (s.follows && lit && !sunny) s.spec = ChallengeSpec.Light(luxGoal(now)) }

    val lamp by animateColorAsState(if (now >= spec.lux) Hue.Sun else Hue.Snow30, label = "lamp")
    Row(
        Modifier.fillMaxWidth().background(Hue.Low, RoundedCornerShape(22.dp)).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Your room now", style = Type.Label, color = Hue.Snow50)
            Spacer(Modifier.height(3.dp))
            Text(if (lux == null) "…" else "${now.roundToInt()} lux", style = Type.of(26.0, 650, 1.2, -.02), color = Hue.Snow)
        }
        Sym(R.drawable.ic_lightbulb_fill, 40.dp, lamp)
    }
    Spacer(Modifier.height(12.dp))
    Stepper(spec.lux, ChallengeSpec.Light.RANGE, "At least ${spec.lux} lux", step = if (spec.lux < 200) 10 else 50) {
        s.follows = false
        s.spec = ChallengeSpec.Light(it)
    }
    when {
        !lit -> Hint("Switch your room light on now, and Arise sets this for you.")
        sunny -> Hint("This is daylight. Look again in the evening, with only your lamp on.", Hue.Sun)
        now >= spec.lux -> Hint("This light is enough. If the room is bright already, you do squats instead.", Hue.Leaf)
        else -> Hint("This light would not be enough. Choose less.", Hue.Rose)
    }
}

/** Between dawn and dusk where the user lives. */
private fun isDay(at: Long): Boolean {
    val sun = SunTimes.at(at, AlarmStore.place.value)
    return Say.minuteOf(at) in sun.sunrise - 15..sun.sunset + 15
}

private fun picture(s: Subject): Int = when (s) {
    Subject.POLITY -> R.drawable.ic_account_balance_fill
    Subject.HISTORY -> R.drawable.ic_history_edu_fill
    Subject.GEOGRAPHY -> R.drawable.ic_public_fill
    Subject.ECONOMY -> R.drawable.ic_payments_fill
}

@Composable
private fun QuizSetup(spec: ChallengeSpec.Quiz, onChange: (ChallengeSpec.Quiz) -> Unit) {
    val context = LocalContext.current
    val luck = LocalLuck.current
    val waiting = remember { QuizLog.load().waiting }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Subject.values().toList().chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { subject ->
                    Tick(subject.title, subject in spec.subjects, Modifier.weight(1f), picture(subject), 50.dp) { on ->
                        // One subject has to stay.
                        val now = if (on) spec.subjects + subject else spec.subjects - subject
                        if (now.isNotEmpty()) onChange(spec.copy(subjects = now))
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Example(remember(spec.subjects) { QuizBank.all(context).filter { it.subject in spec.subjects }.random(luck).text })
    Spacer(Modifier.height(12.dp))
    Stepper(spec.count, ChallengeSpec.Quiz.RANGE, "${spec.count} right ${Say.many(spec.count, "answer")}") { onChange(spec.copy(count = it)) }
    if (waiting > 0) Hint(if (waiting == 1) "One question waits for its second try." else "$waiting questions wait for their second try.", Hue.Sun)
}

@Composable
private fun MemorySetup(spec: ChallengeSpec.Memory, onChange: (ChallengeSpec.Memory) -> Unit) {
    Choices(MemoryLevel.values().map { it to it.title }, spec.level, height = 50.dp) { onChange(spec.copy(level = it)) }
    Spacer(Modifier.height(12.dp))
    val side = spec.level.side
    val luck = LocalLuck.current
    val lit = remember(spec.level) { (0 until side * side).shuffled(luck).take(spec.level.tiles).toSet() }
    Row(
        Modifier.fillMaxWidth().background(Hue.Low, RoundedCornerShape(22.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(Modifier.size(92.dp)) {
            val gap = size.width / (side * 7f - 1)
            val tile = gap * 6
            for (i in 0 until side * side) drawRoundRect(
                if (i in lit) Hue.Sun else Color(0xFF24424F),
                Offset(i % side * (tile + gap), i / side * (tile + gap)), Size(tile, tile), CornerRadius(tile * .28f)
            )
        }
        Spacer(Modifier.width(18.dp))
        Column {
            Text("${spec.level.tiles} tiles at first", style = Type.of(18.0, 640, 1.25), color = Hue.Snow)
            Spacer(Modifier.height(3.dp))
            Text("One more in each of\nthe next two rounds", style = Type.Small, color = Hue.Snow70)
        }
    }
    Spacer(Modifier.height(12.dp))
    Stepper(spec.count, ChallengeSpec.Memory.RANGE, "${spec.count} ${Say.many(spec.count, "round")}") { onChange(spec.copy(count = it)) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FindSetup(spec: ChallengeSpec.FindIt, onChange: (ChallengeSpec.FindIt) -> Unit) {
    Text("What is outside your bedroom?", style = Type.Row, color = Hue.Snow)
    Spacer(Modifier.height(11.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Item.values().forEach { item ->
            Tick(item.title, item in spec.items, height = 42.dp) { on ->
                val now = if (on) spec.items + item else spec.items - item
                if (now.isNotEmpty()) onChange(spec.copy(items = now, count = spec.count.coerceAtMost(now.size)))
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    val most = minOf(ChallengeSpec.FindIt.RANGE.last, spec.items.size)
    Stepper(spec.count, 1..most, "Find ${spec.count} of ${spec.items.size}") { onChange(spec.copy(count = it)) }
    Hint("Tick more, and you cannot plan ahead.")
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/edit/SpotPage.kt`

```kotlin
package com.amrit.jaago.ui.edit

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scan.Aim
import com.amrit.jaago.ui.scan.ScanMood
import com.amrit.jaago.ui.scan.Spots
import com.amrit.jaago.ui.scan.SquareEye
import com.amrit.jaago.ui.scan.SquareLens
import com.amrit.jaago.vision.Fault
import com.amrit.jaago.vision.faultOf
import java.util.concurrent.atomic.AtomicBoolean

/** Takes the picture of the place to go to in the morning. It stays on this phone. */
@Composable
fun SpotPage(app: AppState, taken: Bitmap? = null) {
    val context = LocalContext.current
    val page = LocalPage.current
    val view = LocalView.current
    val focus = LocalFocusManager.current
    val notices = LocalNotices.current
    var picture by remember { mutableStateOf(taken) }
    var place by remember {
        mutableStateOf((app.scanSlot?.let { app.draft?.challenges?.getOrNull(it) } as? ChallengeSpec.PhotoSpot)?.label.orEmpty())
    }
    // Pressed, and waiting for the camera's next picture
    val pressed = remember { AtomicBoolean(false) }

    fun use(square: Bitmap) {
        val alarm = app.draft ?: return app.back()
        val name = Spots.keep(context, square, alarm) ?: return notices.show("The picture could not be saved.", R.drawable.ic_info)
        val spec = ChallengeSpec.PhotoSpot(name, place.trim())
        val list = alarm.challenges.toMutableList()
        val slot = app.scanSlot
        if (slot != null && slot in list.indices) list[slot] = spec
        else if (list.size < Alarm.MAX_MISSIONS) list.add(spec)
        app.draft = alarm.copy(challenges = list)
        app.scanSlot = null
        app.back()
    }

    Box(Modifier.fillMaxSize().background(Hue.Ground)) {
        SquareLens(
            title = "Take its picture",
            sub = "A place far from your bed.\nIn the morning you stand there again.",
            mood = if (picture == null) ScanMood.LOOKING else ScanMood.FOUND,
            aim = Aim.Mark(null),
            why = "to take the picture",
            eye = { c ->
                val main = ContextCompat.getMainExecutor(c)
                SquareEye { square ->
                    if (!pressed.getAndSet(false)) return@SquareEye
                    val fault = faultOf(square)
                    main.execute {
                        when (fault) {
                            Fault.DARK -> { Buzz.no(view); notices.show("Too dark to know it again. Switch a light on.", R.drawable.ic_info) }
                            Fault.PLAIN -> { Buzz.no(view); notices.show("Too plain to know it again. Take in more.", R.drawable.ic_info) }
                            null -> { Buzz.yes(view); picture = square }
                        }
                    }
                }
            },
            onFailure = {},
            under = 84.dp,
            // As much room on the left as the lamp takes on the right.
            beside = { Box(Modifier.fillMaxWidth().padding(start = 72.dp), contentAlignment = Alignment.Center) { Shutter { pressed.set(true) } } }
        ) {
            Text(
                "Washbasin, stove, balcony door:\nthings that stay.",
                style = Type.of(15.0, 520, 1.3, align = TextAlign.Center), color = Hue.Snow70
            )
        }
        Box(Modifier.padding(start = 14.dp, top = 44.dp + page.top)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.scanSlot = null; app.back() }
        }

        Sheet(picture, onClose = { picture = null }) { square ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    remember(square) { square.asImageBitmap() }, "Your picture",
                    Modifier.size(112.dp).clip(RoundedCornerShape(24.dp)), contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Got it", style = Type.Header, color = Hue.Snow)
                    Spacer(Modifier.height(4.dp))
                    Text("Take it with the light you will have in the morning.", style = Type.Note, color = Hue.Snow70)
                }
            }
            Spacer(Modifier.height(20.dp))
            Label(place, "Washbasin, bathroom", onDone = { focus.clearFocus() }) { place = it }
            Spacer(Modifier.height(20.dp))
            BigButton("Use this picture") { use(square) }
            Spacer(Modifier.height(10.dp))
            BigButton("Take another picture", tint = Tint.SOFT) { picture = null }
        }
    }
}

@Composable
private fun Shutter(onPress: () -> Unit) {
    Box(
        Modifier.size(76.dp).semantics { contentDescription = "Take the picture" }.tap("Take the picture", dip = .9f, onClick = onPress)
            .border(4.dp, Hue.Snow, CircleShape).padding(8.dp).background(Hue.Snow, CircleShape)
    )
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/edit/Tiles.kt`

```kotlin
package com.amrit.jaago.ui.edit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Numerals

/** The kinds of missions, in the order they stand on the page. */
enum class Kind(val label: String, val card: Color) {
    LIGHT("Light on", Color(0xFFF2A33A)),
    BARCODE("Barcode", Color(0xFFF4ECDD)),
    SPOT("Photo spot", Color(0xFF2C6E7F)),
    MATHS("Maths", Color(0xFF253A73)),
    TYPE("Type it out", Color(0xFFF9F3E6)),
    QUIZ("Quiz", Color(0xFF5E8F6B)),
    MEMORY("Memory", Color(0xFF152B4C)),
    TARGETS("Targets", Color(0xFFE98567)),
    STEPS("Steps", Color(0xFF8CB49A)),
    SHAKE("Shake", Color(0xFF6C5A9B)),
    SQUATS("Squats", Color(0xFFE3B987)),
    FIND("Find it", Color(0xFFD9D3F0));

    companion object {
        fun of(c: ChallengeSpec): Kind = when (c) {
            is ChallengeSpec.Light -> LIGHT
            is ChallengeSpec.Barcode -> BARCODE
            is ChallengeSpec.PhotoSpot -> SPOT
            is ChallengeSpec.Maths -> MATHS
            is ChallengeSpec.Typing -> TYPE
            is ChallengeSpec.Quiz -> QUIZ
            is ChallengeSpec.Memory -> MEMORY
            is ChallengeSpec.Targets -> TARGETS
            is ChallengeSpec.Steps -> STEPS
            is ChallengeSpec.Shake -> SHAKE
            is ChallengeSpec.Squats -> SQUATS
            is ChallengeSpec.FindIt -> FIND
        }
    }
}

/** A mission as a small poster. [places] are its turns in the morning, first is 1. */
@Composable
fun MissionTile(kind: Kind, places: List<Int>, modifier: Modifier = Modifier, height: Dp = 92.dp, onClick: () -> Unit) {
    val context = LocalContext.current
    val measurer = rememberTextMeasurer()
    val numerals = remember { Numerals(context.applicationContext) }
    Column(modifier.tap(if (places.isEmpty()) "Add ${kind.label}" else "Change ${kind.label}", onClick = onClick)) {
        Box(Modifier.fillMaxWidth().height(height)) {
            Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp))) {
                // The art is drawn on a card of 104 by 92 and stands whole in the middle of the tile.
                val k = minOf(size.width / 104f, size.height / 92f)
                val x0 = (size.width - 104 * k) / 2
                val y0 = (size.height - 92 * k) / 2
                drawRect(kind.card)
                withTransform({ translate(x0, y0); scale(k, k, Offset.Zero) }) { shapes(kind) }
                if (kind == Kind.MATHS) drawIntoCanvas {
                    numerals.draw(it.nativeCanvas, "7×8", x0 + 9 * k, y0 + 62 * k, 45 * k, 86 * k, 700, null, color = 0xFFFFD79A.toInt())
                }
                letters(kind, measurer, x0, y0, k)
            }
            if (places.isNotEmpty()) Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).height(25.dp).widthIn(min = 25.dp)
                    .background(Hue.Ground, RoundedCornerShape(12.5.dp)).border(2.dp, Hue.Snow, RoundedCornerShape(12.5.dp))
                    .padding(horizontal = 7.dp).semantics { contentDescription = "Mission " + places.joinToString(" and ") },
                contentAlignment = Alignment.Center
            ) {
                Text(places.joinToString(", "), style = Type.of(13.5, 700, 1.0, align = TextAlign.Center), color = Hue.Snow, maxLines = 1)
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(kind.label, Modifier.padding(start = 1.dp), style = Type.of(13.5, 600, 1.2), color = Hue.Snow, maxLines = 1)
    }
}

// ------------------------------------------------------------ what is drawn on them

private fun path(d: String): Path = PathParser().parsePathString(d).toPath()

/** Outlines that are the same in every picture, read once. */
private object Art {
    val bulb by lazy {
        path(
            "M52 27c-10 0-17 7-17 16.5 0 6 3.2 9.4 6 12.3 1.7 1.9 2.7 3.7 2.7 6.2h16.6c0-2.5 1-4.3 2.7-6.2 " +
                "2.8-2.9 6-6.3 6-12.3C69 34 62 27 52 27z"
        )
    }
    val socket by lazy { path("M44.5 66.5h15M46.5 71.5h11") }
    val wire by lazy { path("M46 45l6 5 6-5M52 50v11") }
    val finder by lazy {
        path(
            "M20 34V24a6 6 0 0 1 6-6h10M84 34V24a6 6 0 0 0-6-6H68M20 60v10a6 6 0 0 0 6 6h10M84 60v10a6 6 0 0 1-6 6H68"
        )
    }
    val faucet by lazy { path("M36 38h22a9 9 0 0 1 9 9v5h-9v-4H36z") }
    val drop by lazy { path("M62.5 57c3 4 4.2 6 4.2 8a4.2 4.2 0 0 1-8.4 0c0-2 1.2-4 4.2-8z") }
    val leftFoot by lazy { path("M31 64c-6-1-9-7-8-15 .8-7 4-12 9-12s8 5 8 11c0 5-2 7-2 11 0 3.5-3 5.5-7 5z") }
    val rightFoot by lazy { path("M31 64c-5 1-8-1-8-5 0-4-2-6-2-11 0-6 3-11 8-11s8.5 5 9 12c1 8-1.5 14-7 15z") }
    val standing by lazy { path("M30 34v20M30 54v24M30 38l14 3") }
    val squatting by lazy { path("M66 45l-5 17 17 2-2 15M65 49l18-3") }
    val down by lazy { path("M50 26v26m-5-6l5 6 5-6") }
    val cup by lazy { path("M27 34h30v22a10 10 0 0 1-10 10H37a10 10 0 0 1-10-10z") }
    val handle by lazy { path("M57 39h4a7 7 0 0 1 0 14h-4") }
    val steam by lazy { path("M36 28c-2-3 2-5 0-9M46 28c-2-3 2-5 0-9") }
}

private fun DrawScope.line(p: Path, color: Color, width: Float, alpha: Float = 1f) =
    drawPath(p, color, alpha, Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))

private fun DrawScope.block(color: Color, x: Float, y: Float, w: Float, h: Float, r: Float = 0f, alpha: Float = 1f) =
    drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(r), alpha = alpha)

private fun check(x: Float, y: Float, s: Float): Path = Path().apply {
    moveTo(x, y)
    relativeLineTo(2.7f * s, 2.8f * s)
    relativeLineTo(5f * s, -5.4f * s)
}

private val BARS = floatArrayOf(3f, 1.5f, 1.5f, 4f, 2f, 1.5f, 3f, 1.5f, 2f, 4.5f, 1.5f, 3f, 2f, 1.5f, 4f, 1.5f, 3f)

private fun DrawScope.shapes(kind: Kind) {
    val snow = Color(0xFFF7F1E6)
    when (kind) {
        Kind.LIGHT -> {
            drawCircle(Color(0xFFFFC062), 40f, Offset(52f, 50f))
            drawCircle(Color(0xFFFFE2A6), 27f, Offset(52f, 50f))
            drawPath(Art.bulb, Color(0xFFFFFDF4))
            line(Art.socket, Color(0xFF7A4A0C), 3f)
            line(Art.wire, Color(0xFFF2A33A), 2.6f)
        }
        Kind.BARCODE -> {
            val ink = Color(0xFF14252E)
            var x = 16f
            BARS.forEachIndexed { i, w ->
                block(ink, x, 20f, w, if (i % 5 == 0) 51f else 45f)
                x += w + if (i % 3 != 0) 1.7f else 2.6f
            }
            block(Color(0xFFF0523D), 6f, 34f, 92f, 20f, alpha = .13f)
            block(Color(0xFFF0523D), 6f, 42f, 92f, 3.2f, 1.6f)
        }
        Kind.SPOT -> {
            line(Art.finder, snow, 4f)
            drawPath(Art.faucet, snow)
            block(snow, 42f, 30f, 7f, 9f)
            block(snow, 37f, 27f, 17f, 5f, 2.5f)
            drawPath(Art.drop, Color(0xFF8FD3E6))
        }
        Kind.MATHS -> Unit
        Kind.TYPE -> block(Color(0xFFEF7B5B), 49.5f, 50f, 2.4f, 14f, 1.2f)
        Kind.QUIZ -> {
            for (i in 0..3) {
                val on = i == 2
                block(if (on) Color(0xFFFFF8E8) else snow, 14f, 14f + 17 * i, 76f, 13f, 6.5f, if (on) 1f else .28f)
            }
            line(check(75f, 54.5f, 1.1f), Color(0xFF2F6B41), 2.6f)
        }
        Kind.MEMORY -> for (i in 0..8) {
            val on = i == 1 || i == 3 || i == 8
            block(if (on) Color(0xFFFFC062) else Color(0xFF2B4670), 21f + i % 3 * 22, 13f + i / 3 * 22, 19f, 19f, 6f)
        }
        Kind.TARGETS -> {
            val cream = Color(0xFFFFF3E4)
            for (i in 0..2) {
                val y = 22f + 20 * i
                val c = Offset(24f, y + 3)
                if (i < 2) drawCircle(cream, 8.7f, c) else drawCircle(cream, 7.5f, c, style = Stroke(2.4f))
                if (i < 2) line(check(20.5f, y + 3, .92f), Color(0xFFC4573A), 2.4f)
                block(cream, 40f, y, floatArrayOf(46f, 36f, 26f)[i], 6.5f, 3.25f, if (i < 2) 1f else .55f)
            }
        }
        Kind.STEPS -> {
            val ink = Color(0xFF153528)
            drawPath(Art.leftFoot, ink)
            drawOval(ink, Offset(26.5f, 68f), Size(11f, 10f))
            translate(34f, -18f) {
                drawPath(Art.rightFoot, ink)
                drawOval(ink, Offset(24.5f, 68f), Size(11f, 10f))
            }
        }
        Kind.SHAKE -> for (r in listOf(-16f, 16f, 0f)) rotate(r, Offset(52f, 74f)) {
            val on = r == 0f
            block(Color(0xFFF1EAFB), 36f, 16f, 32f, 58f, 8f, if (on) 1f else .34f)
            block(kind.card, 40f, 22f, 24f, 42f, 3f, if (on) .55f else .10f)
        }
        Kind.SQUATS -> {
            val ink = Color(0xFF4A2C12)
            line(Art.standing, ink, 6.5f, .34f)
            drawCircle(ink, 7f, Offset(30f, 22f), .34f)
            line(Art.squatting, ink, 6.5f)
            drawCircle(ink, 7.5f, Offset(68f, 33f))
            line(Art.down, ink, 3f, .6f)
        }
        Kind.FIND -> {
            val violet = Color(0xFF5B4B9A)
            val dark = Color(0xFF2C2154)
            drawPath(Art.cup, violet)
            line(Art.handle, violet, 4.5f)
            line(Art.steam, violet, 3f)
            drawCircle(Color.White, 17f, Offset(66f, 55f), .55f)
            drawCircle(dark, 17f, Offset(66f, 55f), style = Stroke(5f))
            drawLine(dark, Offset(78f, 68f), Offset(88f, 79f), 7f, StrokeCap.Round)
        }
    }
}

private fun DrawScope.letters(kind: Kind, m: TextMeasurer, x0: Float, y0: Float, k: Float) {
    /** Text in units of the card, whatever the tile's real size and the phone's text size are. */
    fun words(text: String, x: Float, baseline: Float, size: Double, weight: Int, color: Color, anchor: Float = 0f) {
        val laid = m.measure(text, Type.of(size * k / density / fontScale, weight, 1.2, 0.0))
        drawText(laid, color, Offset(x0 + x * k - laid.size.width * anchor, y0 + baseline * k - laid.firstBaseline))
    }
    val ink = Color(0xFF14252E)
    when (kind) {
        Kind.BARCODE -> words("8 901030 865275", 50f, 82f, 9.5, 560, ink, .5f)
        Kind.TYPE -> {
            val faint = Color(0xFFB9AF9B)
            words("WE, THE", 13f, 29f, 11.5, 700, ink)
            words("PEOPLE OF", 13f, 45f, 11.5, 700, ink)
            words("INDIA,", 13f, 61f, 11.5, 700, ink)
            words("having", 54f, 61f, 11.5, 560, faint)
            words("solemnly re", 13f, 77f, 11.5, 560, faint)
        }
        Kind.QUIZ -> {
            words("A", 21f, 24.2f, 9.0, 700, Color.White, .5f)
            words("B", 21f, 41.2f, 9.0, 700, Color.White, .5f)
            words("Art. 32", 24f, 58.2f, 9.5, 700, Color(0xFF234A30))
            words("D", 21f, 75.2f, 9.0, 700, Color.White, .5f)
        }
        Kind.STEPS -> words("30", 86f, 82f, 19.0, 720, Color(0xFF153528), .5f)
        else -> Unit
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/edit/TryPage.kt`

```kotlin
package com.amrit.jaago.ui.edit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.ring.MissionStep
import com.amrit.jaago.ui.ring.Phase
import com.amrit.jaago.ui.ring.RingSession
import com.amrit.jaago.ui.ring.Tested
import com.amrit.jaago.ui.ring.WatchLight
import com.amrit.jaago.ui.ring.missionStage
import com.amrit.jaago.ui.ring.testedStage
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show

/** One mission exactly as it will be in the morning, but without any noise. */
@Composable
fun TryPage(app: AppState, scene: SceneState, active: Boolean) {
    val spec = app.trial ?: return
    val alarm = app.draft ?: return
    val context = LocalContext.current
    val page = LocalPage.current
    val view = LocalView.current
    val still = LocalStill.current
    val focus = LocalFocusManager.current
    val senses = rememberSenses()
    val is24 = rememberIs24()
    val now by rememberNow()
    val clock = Say.clock(now, is24)
    val s = remember { RingSession.rehearse(context, alarm, spec, senses) }
    var top by remember { mutableFloatStateOf(362f) }
    val over = s.phase != Phase.MISSIONS

    scene.Show(if (over) testedStage(s, page, clock) else missionStage(s, page, clock, top), active)
    WatchLight(s, senses)
    // Nobody touches the screen while doing squats.
    DisposableEffect(view) { view.keepScreenOn = true; onDispose { view.keepScreenOn = false } }

    AnimatedContent(
        if (over) null else s.mission, Modifier.fillMaxSize(),
        transitionSpec = {
            if (still) EnterTransition.None togetherWith ExitTransition.None else fadeIn(tween(320, 120)) togetherWith fadeOut(tween(170))
        },
        label = "try"
    ) { mission ->
        Box(Modifier.fillMaxSize()) {
            if (mission != null) MissionStep(mission, s, loud = false, real = false, onTouch = {}, onTop = { top = it }) {
                if (s.next()) { focus.clearFocus(); s.phase = Phase.TESTED }
            } else Tested(scene, page, "In the morning it goes quiet now.") { app.back() }
        }
    }
    if (!over) Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 45.dp + page.top)) {
        IconButton(R.drawable.ic_close, "Stop trying", Hue.Snow) { app.back() }
        Box(
            Modifier.align(Alignment.Center).height(34.dp).background(Hue.Ground.copy(alpha = .55f), RoundedCornerShape(17.dp))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) { Text("Just trying, no noise", style = Type.of(14.5, 600, 1.2), color = Hue.Snow) }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/home/BedsideClock.kt`

```kotlin
package com.amrit.jaago.ui.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import kotlinx.coroutines.delay

@Composable
fun BedsideClock(app: AppState) {
    val context = LocalContext.current
    val alarms by AlarmStore.alarms.collectAsState()
    val next = remember(alarms) { alarms.filter { it.enabled }.minByOrNull { it.minuteOfDay } }
    val is24 = android.text.format.DateFormat.is24HourFormat(context)
    var now by remember { mutableLongStateOf(Now.millis()) }
    var battery by remember { mutableIntStateOf(-1) }

    LaunchedEffect(Unit) {
        while (true) { delay(30_000); now = Now.millis() }
    }

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                battery = if (scale > 0) level * 100 / scale else -1
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        (context as? ComponentActivity)?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
            (context as? ComponentActivity)?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val nowMinutes = ((now % 86_400_000L) / 60_000L).toInt()
    val dim = Hue.Snow.copy(alpha = .4f)
    val faint = Hue.Snow.copy(alpha = .22f)

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .tap("Leave bedside clock") { app.tab(Screen.SLEEP) },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text(
                Say.clock(nowMinutes, is24),
                style = Type.of(72.0, 300, 1.1, -.04, align = TextAlign.Center), color = dim
            )
            Spacer(Modifier.height(16.dp))
            if (next != null) {
                val until = ((next.minuteOfDay - nowMinutes + 1440) % 1440)
                Text("Rings at ${Say.clock(next.minuteOfDay, is24)}", style = Type.of(18.0, 500, 1.3, align = TextAlign.Center), color = faint)
                Spacer(Modifier.height(6.dp))
                Text("${Say.hours(until)} of sleep left", style = Type.of(16.0, 500, 1.3, align = TextAlign.Center), color = faint)
            }
            if (battery >= 0) {
                Spacer(Modifier.height(10.dp))
                Text("$battery%", style = Type.of(16.0, 500, 1.3, align = TextAlign.Center), color = faint)
            }
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/home/HomePage.kt`

```kotlin
package com.amrit.jaago.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.check.ReadyCheck
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.SoundProfile
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunPhrase
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.QuickAlarms
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.BottomFade
import com.amrit.jaago.ui.kit.Choice
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.NavPill
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.SunSwitch
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tab
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Trail
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.inkColour
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** The sky as it is now, and the next alarm standing in it. */
fun homeStage(now: Long, is24: Boolean): Stage {
    val next = AlarmScheduler.nextUp(now)
    val sun = SunTimes.at(now, AlarmStore.place.value)
    return Stage(
        light = Light.at(Say.minuteOf(now), sun),
        digits = Say.clock(next?.second ?: now, is24),
        look = Look.Home,
        photo = next?.first?.photo
    )
}

@Composable
fun HomePage(app: AppState, scene: SceneState, active: Boolean) {
    val context = LocalContext.current
    val page = LocalPage.current
    val notices = LocalNotices.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val alarms by AlarmStore.alarms.collectAsState()
    val changes by AlarmStore.changes.collectAsState()
    val place by AlarmStore.place.collectAsState()
    val targets by AlarmStore.targets.collectAsState()
    val next = remember(alarms, changes, now) { AlarmScheduler.nextUp(now) }
    val stage = remember(alarms, changes, now, place) { homeStage(now, is24) }
    val scroll = rememberScrollState()
    scene.Show(stage, active, scroll)

    var menu by remember { mutableStateOf<Alarm?>(null) }
    var adding by remember { mutableStateOf(false) }
    var ticking by remember { mutableStateOf(false) }
    val ink by animateColorAsState(scene.inkColour(), label = "ink")

    fun turn(alarm: Alarm, on: Boolean) {
        val changed = alarm.copy(enabled = on)
        AlarmStore.upsert(changed)
        val at = AlarmScheduler.schedule(context, changed)
        notices.show(if (on) AlarmScheduler.ringsInText(at) else "${alarm.clockFull(is24)} is off", if (on) R.drawable.ic_alarm_on_fill else null)
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Box(Modifier.fillMaxWidth().height(416.dp)) {
                // The numerals are the alarm: tap to change it, hold for more.
                if (next != null) Box(
                    Modifier.padding(top = 142.dp).fillMaxWidth().height(206.dp).semantics {
                        contentDescription = "Next alarm, ${next.first.clockFull(is24)}"
                    }.combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = "Change the ${next.first.clockFull(is24)} alarm",
                        onLongClickLabel = "Test, copy or delete",
                        onLongClick = { menu = next.first },
                        onClick = { app.edit(next.first, false) }
                    )
                )
            }
            if (next != null) NextAlarm(app, next.first, next.second, now, is24, onOff = { turn(next.first, false) })
            else NothingSet(alarms.isNotEmpty()) { app.newAlarm() }

            Spacer(Modifier.height(18.dp))
            val day = targets?.takeIf { it.isFresh(now) }
            if (day != null) {
                val left = day.list.firstOrNull { !it.done }
                OptionRow(
                    R.drawable.ic_checklist, left?.text ?: "Everything is done",
                    if (left == null) "Today’s ${Say.many(day.list.size, "target")}" else "Today, ${day.list.size - day.left} of ${day.list.size} done",
                    Modifier.padding(start = 24.dp, end = 20.dp), tint = if (left == null) Hue.Leaf else Hue.Sun, onClick = { ticking = true }
                )
                Spacer(Modifier.height(4.dp))
            }
            alarms.filter { it.id != next?.first?.id }.forEach { alarm ->
                AlarmRow(
                    alarm, is24, now,
                    onOpen = { app.edit(alarm, false) },
                    onMenu = { menu = alarm },
                    onSwitch = { turn(alarm, it) }
                )
            }
            if (next != null) SleepBy(next.second, now, is24)
            Spacer(Modifier.height(112.dp + page.bottom))
        }

        TopFade({ scene.ground }, scroll)
        // The header stays, and steps back once the list needs the room.
        Row(
            Modifier.fillMaxWidth().padding(top = 44.dp + page.top, start = 24.dp, end = 14.dp)
                .graphicsLayer { alpha = 1f - (scroll.value / 180.dp.toPx()).coerceIn(0f, 1f) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (next != null) Say.whenIsIt(next.second, now) else Say.greeting(Say.minuteOf(now), AlarmStore.userName),
                    style = Type.Header, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(Say.date(next?.second ?: now), style = Type.Note, color = ink.copy(alpha = .74f))
            }
            IconButton(R.drawable.ic_tune, "Settings", ink) { if (scroll.value < 400) app.open(Screen.SETTINGS) }
        }

        BottomFade({ scene.ground })
        Row(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = page.bottom),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MainTabs(app)
            Box(
                Modifier.size(60.dp).tap("New alarm", dip = .92f) { adding = true }
                    .background(Hue.Sun, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) { Sym(R.drawable.ic_add, 30.dp, Hue.OnSun, "New alarm") }
        }

        AlarmMenu(menu, app, is24) { menu = null }
        NewSheet(adding, app, is24) { adding = false }
        Sheet(
            if (ticking) targets else null,
            title = { if (it.left == 0) "All done" else "Today" },
            sub = { if (it.left == 0) "A good day." else "Tick off what is finished." },
            onClose = { ticking = false }
        ) { TargetList(it, height = 54.dp) }
    }
}

@Composable
fun MainTabs(app: AppState) {
    NavPill(
        listOf(
            Tab("Wake", R.drawable.ic_alarm, R.drawable.ic_alarm_fill, 100.dp),
            Tab("Mornings", R.drawable.ic_wb_twilight, R.drawable.ic_wb_twilight_fill, 120.dp),
            Tab("Sleep", R.drawable.ic_bedtime_fill, R.drawable.ic_bedtime_fill, 100.dp)
        ),
        selected = when (app.screen) { Screen.MORNINGS -> 1; Screen.SLEEP -> 2; else -> 0 }
    ) { app.tab(when (it) { 1 -> Screen.MORNINGS; 2 -> Screen.SLEEP; else -> Screen.HOME }) }
}

/** What comes next, in words: how long, how it stands to the sun, and what it will take. */
@Composable
private fun NextAlarm(app: AppState, alarm: Alarm, at: Long, now: Long, is24: Boolean, onOff: () -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var wrong by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(alarm, at) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                wrong = withContext(Dispatchers.Default) {
                    runCatching { ReadyCheck.run(context, alarm, at, Now.millis()).count { !it.ok } }.getOrNull()
                }
                delay(6000)
            }
        }
    }
    val once = AlarmStore.overrideAt(alarm.id) == at
    val sub = when {
        once -> "Snoozed or a test"
        alarm.label.isNotBlank() -> alarm.label
        else -> SunPhrase.of(Say.minuteOf(at), SunTimes.at(at, AlarmStore.place.value))
    }
    Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            AlarmScheduler.ringsInText(at, now), Modifier.weight(1f),
            style = Type.Big, color = Hue.Snow, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        SunSwitch(true, "${alarm.clockFull(is24)} alarm") { onOff() }
    }
    Row(
        Modifier.fillMaxWidth().height(24.dp).padding(start = 24.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(sub, Modifier.weight(1f), style = Type.Note, color = Hue.Snow70, maxLines = 1, overflow = TextOverflow.Ellipsis)
        val n = wrong
        if (n != null) Row(
            Modifier.tap(if (n == 0) "Ready" else "See what to fix", dip = .94f) { app.open(Screen.READY) }.height(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val c = if (n == 0) Hue.Leaf else Hue.Rose
            Sym(if (n == 0) R.drawable.ic_check_circle_fill else R.drawable.ic_error_fill, 18.dp, c)
            Spacer(Modifier.width(6.dp))
            Text(if (n == 0) "Ready" else if (n == 1) "1 thing to fix" else "$n things to fix", style = Type.of(14.0, 600, 1.2), color = c)
        }
    }
    Spacer(Modifier.height(10.dp))
    Trail(
        Say.trail(alarm.challenges), Modifier.padding(horizontal = 24.dp)
    ) { app.edit(alarm, false) }
}

@Composable
private fun NothingSet(haveSome: Boolean, onNew: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Text(if (haveSome) "Every alarm is off" else "No alarm yet", style = Type.Big, color = Hue.Snow)
        Spacer(Modifier.height(4.dp))
        Text(
            if (haveSome) "Switch one on, or set a new one." else "Pick a time, and what it takes to make it stop.",
            style = Type.Note, color = Hue.Snow70
        )
        Spacer(Modifier.height(22.dp))
        BigButton("Wake me at 5:30", icon = R.drawable.ic_wb_twilight_fill, onClick = onNew)
    }
}

@Composable
private fun AlarmRow(alarm: Alarm, is24: Boolean, now: Long, onOpen: () -> Unit, onMenu: () -> Unit, onSwitch: (Boolean) -> Unit) {
    val at = if (alarm.enabled) AlarmScheduler.effectiveNext(alarm, now) else null
    Row(
        Modifier.fillMaxWidth().height(62.dp).padding(end = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.weight(1f).height(62.dp)
                .tap("Change", dip = .985f, onLongLabel = "Test, copy or delete", onLong = onMenu, onClick = onOpen)
                .padding(start = 24.dp).alpha(if (alarm.enabled) 1f else .5f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(Modifier.width(112.dp)) {
                Text(alarm.clockMain(is24), Modifier.alignByBaseline(), style = Type.of(33.0, 580, 1.1, -.035), color = Hue.Snow)
                if (!is24) {
                    Spacer(Modifier.width(3.dp))
                    Text(alarm.clockSuffix(false), Modifier.alignByBaseline(), style = Type.of(14.0, 540, 1.1), color = Hue.Snow70)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    alarm.label.ifBlank { Say.missions(alarm.challenges) },
                    style = Type.of(15.0, 560, 1.25), color = Hue.Snow, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(Say.days(alarm, at, now), style = Type.Small, color = Hue.Snow50, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(8.dp))
        SunSwitch(alarm.enabled, "${alarm.clockFull(is24)} alarm", onChange = onSwitch)
    }
}

/** In the evening: when to lie down for seven hours. */
@Composable
private fun SleepBy(at: Long, now: Long, is24: Boolean) {
    val hour = Say.minuteOf(at) / 60
    val by = at - 7 * 3_600_000L
    if (hour !in 3..10 || at - now > 14 * 3_600_000L || now > by) return
    OptionRow(
        R.drawable.ic_bedtime_fill, "Sleep by ${Say.full(by, is24)}", "for seven hours before it rings",
        Modifier.padding(horizontal = 24.dp, vertical = 6.dp), tint = Hue.SunSoft
    )
}

/** Hold an alarm: try it, copy it, or take it away. */
@Composable
private fun BoxScope.AlarmMenu(target: Alarm?, app: AppState, is24: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val notices = LocalNotices.current
    var shifting by remember { mutableStateOf<Alarm?>(null) }
    Sheet(target, title = { it.clockFull(is24) }, sub = { it.label.ifBlank { Say.effort(it.challenges) } }, onClose = onClose) { alarm ->
        if (alarm.days.isNotEmpty() && alarm.enabled) {
            val at = AlarmScheduler.nextTrigger(alarm)
            val nextDay = at / 86_400_000L
            val skipped = AlarmStore.skipDay(alarm.id) == nextDay
            OptionRow(
                R.drawable.ic_close, if (skipped) "Unskip tomorrow" else "Skip tomorrow",
                if (skipped) "It will ring as usual" else "Only the next one, then back to normal",
                onClick = {
                    if (skipped) {
                        AlarmStore.clearSkipDay(alarm.id)
                        AlarmScheduler.schedule(context, alarm)
                        notices.show("${alarm.clockFull(is24)} back on", R.drawable.ic_alarm_on_fill)
                    } else {
                        AlarmStore.setSkipDay(alarm.id, nextDay)
                        AlarmScheduler.schedule(context, alarm)
                        notices.show("Skipping ${Say.day(at, Now.millis())}", R.drawable.ic_close)
                    }
                    onClose()
                }
            )
            OptionRow(R.drawable.ic_alarm, "Change time for one day", "Ring at a different time, just once", onClick = {
                shifting = alarm
                onClose()
            })
        }
        OptionRow(R.drawable.ic_play_arrow_fill, "Ring it now", "The real thing, with its missions", onClick = {
            onClose()
            AlarmService.ring(context, alarm.id)
        })
        OptionRow(R.drawable.ic_lock_fill, "Try it on the lock screen", "Rings in one minute. Lock it now.", onClick = {
            onClose()
            AlarmScheduler.scheduleTest(context, alarm)
            notices.show("Rings in one minute. Lock your phone now.", R.drawable.ic_lock_fill)
        })
        OptionRow(R.drawable.ic_content_copy, "Make a copy", onClick = {
            onClose()
            app.edit(alarm.copy(id = AlarmStore.newId(), isQuick = false), isNew = true)
        })
        OptionRow(R.drawable.ic_delete, "Delete", tint = Hue.Rose, ink = Hue.Rose, trailing = {}, onClick = {
            onClose()
            AlarmScheduler.remove(context, alarm.id)
            notices.show("${alarm.clockFull(is24)} deleted", R.drawable.ic_delete)
        })
    }
    OneOffSheet(shifting, is24) { shifting = null }
}

@Composable
private fun BoxScope.OneOffSheet(target: Alarm?, is24: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val notices = LocalNotices.current
    Sheet(target, title = { "Change time" }, sub = { "Pick a time for the next ring only" }, onClose = onClose) { alarm ->
        val at = AlarmScheduler.nextTrigger(alarm)
        val nextDay = at / 86_400_000L
        val offsets = listOf(-60, -30, 30, 60, 120)
        offsets.forEach { delta ->
            val m = (alarm.minuteOfDay + delta).mod(1440)
            val h = m / 60
            val min = m % 60
            val label = Alarm(0, h, min).clockFull(is24)
            val sign = if (delta > 0) "+" else ""
            val desc = if (kotlin.math.abs(delta) >= 60) "$sign${delta / 60} h" else "$sign$delta min"
            OptionRow(R.drawable.ic_alarm, label, desc, onClick = {
                AlarmStore.setOneOff(alarm.id, nextDay, h, min)
                AlarmScheduler.schedule(context, alarm)
                notices.show("Next ring at $label, then back to ${alarm.clockFull(is24)}", R.drawable.ic_alarm)
                onClose()
            })
        }
        val existingOneOff = AlarmStore.oneOff(alarm.id)
        if (existingOneOff != null) {
            val cur = Alarm(0, existingOneOff.second, existingOneOff.third).clockFull(is24)
            OptionRow(R.drawable.ic_close, "Remove one-off ($cur)", "Go back to ${alarm.clockFull(is24)}", tint = Hue.Rose, ink = Hue.Rose, onClick = {
                AlarmStore.clearOneOff(alarm.id)
                AlarmScheduler.schedule(context, alarm)
                notices.show("Back to ${alarm.clockFull(is24)}", R.drawable.ic_alarm_on_fill)
                onClose()
            })
        }
    }
}

@Composable
private fun BoxScope.NewSheet(open: Boolean, app: AppState, is24: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val notices = LocalNotices.current
    Sheet(if (open) Unit else null, onClose = onClose) {
        OptionRow(R.drawable.ic_alarm_fill, "New alarm", "Pick a time and missions", onClick = {
            onClose()
            app.newAlarm()
        })
        Spacer(Modifier.height(10.dp))
        OptionRow(R.drawable.ic_timer, "Nap", "Rings once, no missions", trailing = {})
        Spacer(Modifier.height(4.dp))
        listOf(listOf(10, 20, 25), listOf(45, 60, 90)).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { minutes ->
                    Choice("$minutes min", false, Modifier.weight(1f), 50.dp) {
                        onClose()
                        val t = AlarmStore.template()
                        val nap = QuickAlarms.create(
                            context, minutes, "Nap, $minutes min",
                            sound = t?.sound ?: SoundProfile.SCREECH,
                            volumePercent = t?.volumePercent ?: 100,
                            vibrate = t?.vibrate ?: true
                        )
                        notices.show("Nap until ${nap.clockFull(is24)}", R.drawable.ic_timer)
                    }
                }
            }
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/home/SleepPage.kt`

```kotlin
package com.amrit.jaago.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AmbientPlayer
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.AmbientSound
import com.amrit.jaago.model.Now
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.SunSlider
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.scene.SceneState
import kotlinx.coroutines.delay

@Composable
fun SleepPage(app: AppState, scene: SceneState, active: Boolean) {
    val page = LocalPage.current
    val alarms by AlarmStore.alarms.collectAsState()
    val next = remember(alarms) { alarms.filter { it.enabled }.minByOrNull { it.minuteOfDay } }
    val now = Now.millis()
    val goal = AlarmStore.sleepGoalMinutes
    val mix = remember { mutableStateMapOf<AmbientSound, Float>() }
    var playing by remember { mutableStateOf(AmbientPlayer.isPlaying) }
    var windingDown by remember { mutableStateOf(false) }

    DisposableEffect(Unit) { onDispose { } }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 52.dp + page.top, bottom = page.bottom + 90.dp)
    ) {
        Text("Lights out", style = Type.Title, color = Hue.Snow)
        Spacer(Modifier.height(4.dp))
        if (next != null) {
            val alarmMinutes = next.minuteOfDay
            val nowMinutes = ((now % 86_400_000L) / 60_000L).toInt()
            val untilAlarm = ((alarmMinutes - nowMinutes + 1440) % 1440)
            val sleepBy = untilAlarm - goal
            val is24 = android.text.format.DateFormat.is24HourFormat(androidx.compose.ui.platform.LocalContext.current)
            Text(
                "${Say.hours(goal)} before ${Say.clock(next.minuteOfDay, is24)}",
                style = Type.of(16.0, 560, 1.3), color = Hue.Snow70
            )
            Spacer(Modifier.height(2.dp))
            if (sleepBy > 0) {
                Text("${Say.hours(sleepBy)} from now", style = Type.of(14.0, 500, 1.3), color = Hue.Snow50)
            } else {
                Text("You should be asleep already", style = Type.of(14.0, 500, 1.3), color = Hue.Rose)
            }
            val weekMinutes = remember(now / 3_600_000L) { AlarmStore.sleepThisWeek(now) }
            if (weekMinutes > 0) {
                val weekGoal = goal * 7
                val diff = weekGoal - weekMinutes
                Spacer(Modifier.height(4.dp))
                Text(
                    if (diff > 0) "You are ${Say.hours(diff)} short this week" else "On track this week",
                    style = Type.Small, color = if (diff > 0) Hue.Snow50 else Hue.Leaf
                )
            }
        } else {
            Text("Set an alarm to see your sleep plan.", style = Type.of(16.0, 560, 1.3), color = Hue.Snow50)
        }

        Spacer(Modifier.height(32.dp))
        Text("Mix sounds", style = Type.Section, color = Hue.Snow)
        Spacer(Modifier.height(14.dp))
        AmbientSound.values().forEach { sound ->
            val vol = mix[sound] ?: 0f
            Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                Sym(iconFor(sound), 22.dp, if (vol > 0) Hue.Sun else Hue.Snow50)
                Spacer(Modifier.width(12.dp))
                Text(sound.title, Modifier.width(80.dp), style = Type.Row, color = Hue.Snow)
                SunSlider(vol, sound.title, 10, Modifier.weight(1f)) { v ->
                    if (v > 0.01f) mix[sound] = v else mix.remove(sound)
                    if (playing) AmbientPlayer.play(mix.toMap())
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        if (!windingDown) {
            BigButton(
                if (mix.isNotEmpty()) "Wind down for 30 minutes" else "Pick some sounds first",
                tint = if (mix.isNotEmpty()) Tint.SUN else Tint.SOFT
            ) {
                if (mix.isNotEmpty()) {
                    AmbientPlayer.play(mix.toMap())
                    playing = true
                    windingDown = true
                    AlarmStore.bedtime = Now.millis()
                }
            }
        } else {
            BigButton("Stop sounds", tint = Tint.SOFT) {
                AmbientPlayer.stop()
                playing = false
                windingDown = false
            }
            Spacer(Modifier.height(8.dp))
            Text("Sound fades out in 30 minutes.", Modifier.fillMaxWidth(), style = Type.Small, color = Hue.Snow50, textAlign = TextAlign.Center)
        }

        if (windingDown) {
            LaunchedEffect(Unit) {
                delay(30 * 60_000L)
                AmbientPlayer.fadeOut(60_000L)
                delay(61_000L)
                playing = false
                windingDown = false
            }
        }

        Spacer(Modifier.height(32.dp))
        BigButton("Bedside clock", tint = Tint.QUIET) { app.open(Screen.BEDSIDE) }
        Spacer(Modifier.height(4.dp))
        Text("A dim clock while you sleep.", Modifier.fillMaxWidth(), style = Type.Small, color = Hue.Snow50, textAlign = TextAlign.Center)
    }

    MainTabs(app)
}

private fun iconFor(sound: AmbientSound): Int = when (sound) {
    AmbientSound.RAIN -> R.drawable.ic_wb_twilight
    AmbientSound.RIVER -> R.drawable.ic_landscape_fill
    AmbientSound.TANPURA -> R.drawable.ic_tune
    AmbientSound.FOREST -> R.drawable.ic_landscape_fill
    AmbientSound.FAN -> R.drawable.ic_refresh
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/home/TargetList.kt`

```kotlin
package com.amrit.jaago.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap

/** What was written down this morning. A tap ticks it off, another one takes that back. */
@Composable
fun TargetList(targets: DayTargets, modifier: Modifier = Modifier, height: Dp = 46.dp) {
    val view = LocalView.current
    Column(modifier) {
        targets.list.forEachIndexed { i, target ->
            val mark by animateColorAsState(if (target.done) Hue.Leaf else Hue.Snow50, label = "mark")
            Row(
                Modifier.fillMaxWidth().height(height)
                    .semantics { stateDescription = if (target.done) "Done" else "Not done yet" }
                    .tap(if (target.done) "Take the tick back" else "Tick it off", Role.Checkbox, dip = .985f) {
                        if (!target.done) Buzz.yes(view)
                        AlarmStore.targets.value?.let { AlarmStore.setTargets(it.turn(i)) }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Sym(if (target.done) R.drawable.ic_check_circle_fill else R.drawable.ic_radio_button_unchecked, 25.dp, mark)
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        target.text,
                        style = Type.of(17.0, 580, 1.25).copy(textDecoration = if (target.done) TextDecoration.LineThrough else null),
                        color = if (target.done) Hue.Snow50 else Hue.Snow, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    val detail = buildString {
                        if (target.minutes > 0) append(target.timeText())
                        if (target.slot.isNotEmpty()) {
                            if (isNotEmpty()) append(" \u00b7 ")
                            append(target.slot)
                        }
                    }
                    if (detail.isNotEmpty()) Text(detail, style = Type.Small, color = Hue.Snow50, maxLines = 1)
                }
            }
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/kit/Controls.kt`

```kotlin
package com.amrit.jaago.ui.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import kotlin.math.roundToInt

// --------------------------------------------------------------------- icons

@Composable
fun Sym(icon: Int, size: Dp = 24.dp, tint: Color = LocalContentColor.current, desc: String? = null, modifier: Modifier = Modifier) {
    Icon(painterResource(icon), desc, modifier.size(size), tint)
}

@Composable
fun IconButton(icon: Int, desc: String, tint: Color = LocalContentColor.current, size: Dp = 24.dp, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.size(44.dp).tap(desc, dip = .88f, onClick = onClick), contentAlignment = Alignment.Center) {
        Sym(icon, size, tint, desc)
    }
}

/** An icon in a round, dark dot. */
@Composable
fun Dot(icon: Int, size: Dp = 46.dp, background: Color = Hue.Circle, tint: Color = Hue.Snow, iconSize: Dp = size / 2, modifier: Modifier = Modifier) {
    Box(modifier.size(size).background(background, CircleShape), contentAlignment = Alignment.Center) {
        Sym(icon, iconSize, tint)
    }
}

// ------------------------------------------------------------------- buttons

enum class Tint(val back: Color, val ink: Color) {
    SUN(Hue.Sun, Hue.OnSun),
    QUIET(Hue.Bar, Hue.Snow),
    SOFT(Hue.Raised, Hue.Snow),
    LEAF(Hue.Leaf, Hue.OnLeaf),
    ROSE(Color(0xFF3A2523), Hue.Rose)
}

@Composable
fun BigButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: Int? = null,
    tint: Tint = Tint.SUN,
    enabled: Boolean = true,
    height: Dp = 60.dp,
    onClick: () -> Unit
) {
    Row(
        modifier.fillMaxWidth().height(height).tap(text, enabled = enabled, onClick = onClick)
            .background(tint.back, RoundedCornerShape(height / 2)).padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Sym(icon, 24.dp, tint.ink)
            Spacer(Modifier.width(9.dp))
        }
        Text(
            text, style = if (height < 56.dp) Type.of(16.5, 660, 1.2, -.01) else Type.Button,
            color = tint.ink, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun Pill(text: String, modifier: Modifier = Modifier, icon: Int? = null, tint: Tint = Tint.SUN, height: Dp = 42.dp, enabled: Boolean = true, onClick: () -> Unit) {
    Row(
        modifier.height(height).tap(text, enabled = enabled, onClick = onClick)
            .background(tint.back, RoundedCornerShape(height / 2)).padding(horizontal = height * .47f),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Sym(icon, 21.dp, tint.ink)
            Spacer(Modifier.width(7.dp))
        }
        Text(text, style = Type.of(if (height > 48.dp) 17.0 else 15.5, 660, 1.2), color = tint.ink, maxLines = 1)
    }
}

// ------------------------------------------------------------------- switches

/** On is a sun in a dawn sky, off is a crescent moon at night. */
@Composable
fun SunSwitch(on: Boolean, desc: String, modifier: Modifier = Modifier, onChange: (Boolean) -> Unit) {
    val p by animateFloatAsState(if (on) 1f else 0f, spring(.72f, 420f), label = "sun")
    val view = LocalView.current
    Box(
        modifier.height(44.dp).width(56.dp)
            .toggleable(
                value = on,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
                onValueChange = { Buzz.yes(view); onChange(it) }
            )
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(56.dp, 32.dp)) {
            val u = 1.dp.toPx()
            val q = p.coerceIn(0f, 1f)
            drawRoundRect(Hue.Track, cornerRadius = CornerRadius(16 * u))
            drawRoundRect(Brush.horizontalGradient(listOf(Hue.Dawn, Hue.Sun)), cornerRadius = CornerRadius(16 * u), alpha = q)
            val c = Offset((16 + 24 * p) * u, 16 * u)
            if (q > 0f) drawCircle(
                Brush.radialGradient(listOf(Color(0xFFFFF0C8).copy(alpha = .7f * q), Color.Transparent), c, 20 * u), 20 * u, c
            )
            // The shadow that makes the moon a crescent slides away as it becomes a sun.
            val away = 1f + q * 3.4f
            val bite = Path().apply { addOval(Rect(Offset(c.x + 6 * u * away, c.y - 3 * u * away), 12 * u)) }
            clipPath(bite, ClipOp.Difference) {
                drawCircle(lerp(Color(0xFF8FA6AE), Color(0xFFFFF6DF), q), 12 * u, c)
            }
        }
    }
}

// ------------------------------------------------------------- choosing things

/** A row of choices of equal width; the chosen one is cream. */
@Composable
fun <T> Choices(options: List<Pair<T, String>>, selected: T, modifier: Modifier = Modifier, height: Dp = 44.dp, onSelect: (T) -> Unit) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        options.forEach { (value, label) -> Choice(label, value == selected, Modifier.weight(1f), height) { onSelect(value) } }
    }
}

@Composable
fun Choice(label: String, on: Boolean, modifier: Modifier = Modifier, height: Dp = 44.dp, onClick: () -> Unit) {
    val back by animateColorAsState(if (on) Hue.Snow else Hue.Raised, label = "choice")
    val ink by animateColorAsState(if (on) Hue.Ink else Hue.Snow70, label = "choiceInk")
    Box(
        modifier.height(height).semantics { this.stateDescription = if (on) "Chosen" else "Not chosen" }
            .tap(label, Role.RadioButton, onClick = onClick)
            .background(back, RoundedCornerShape(height / 2)).padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, style = Type.of(15.0, 620, 1.2), color = ink, maxLines = 1) }
}

/** A card that can be ticked, alone or together with others. */
@Composable
fun Tick(label: String, on: Boolean, modifier: Modifier = Modifier, icon: Int? = null, height: Dp = 46.dp, onChange: (Boolean) -> Unit) {
    val back by animateColorAsState(if (on) Hue.Snow else Hue.Raised, label = "tick")
    val ink by animateColorAsState(if (on) Hue.Ink else Hue.Snow70, label = "tickInk")
    Row(
        modifier.height(height).semantics { this.stateDescription = if (on) "Chosen" else "Not chosen" }
            .tap(label, Role.Checkbox) { onChange(!on) }
            .background(back, RoundedCornerShape(height / 2)).padding(horizontal = 15.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        // The tick takes the place of the picture, so nothing moves when it is tapped.
        if (icon != null) {
            Sym(if (on) R.drawable.ic_check else icon, 21.dp, ink)
            Spacer(Modifier.width(8.dp))
        }
        Text(label, style = Type.of(15.0, 620, 1.2), color = ink, maxLines = 1)
    }
}

@Composable
fun Stepper(value: Int, range: IntRange, text: String, modifier: Modifier = Modifier, step: Int = 1, onChange: (Int) -> Unit) {
    // From 47 up in tens is 50, not 57.
    fun next(up: Boolean) = (if (up) value / step * step + step else (value - 1) / step * step).coerceIn(range)
    Row(
        modifier.fillMaxWidth().height(56.dp).background(Hue.Raised, RoundedCornerShape(28.dp)).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepperEnd("−", "Fewer", value > range.first) { onChange(next(false)) }
        Text(text, Modifier.weight(1f), style = Type.of(17.0, 640, 1.2, align = TextAlign.Center), color = Hue.Snow, maxLines = 1)
        StepperEnd("+", "More", value < range.last) { onChange(next(true)) }
    }
}

@Composable
private fun StepperEnd(sign: String, desc: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).tap(desc, enabled = enabled, dip = .9f, onClick = onClick)
            .background(Hue.High, CircleShape).semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(18.dp)) {
            val w = 2.6.dp.toPx()
            val r = CornerRadius(w / 2)
            drawRoundRect(Hue.Snow, Offset(1.dp.toPx(), (size.height - w) / 2), Size(size.width - 2.dp.toPx(), w), r)
            if (sign == "+") drawRoundRect(Hue.Snow, Offset((size.width - w) / 2, 1.dp.toPx()), Size(w, size.height - 2.dp.toPx()), r)
        }
    }
}

/** A dawn-coloured line with a small sun to drag. [value] runs from 0 to 1. */
@Composable
fun SunSlider(value: Float, desc: String, steps: Int, modifier: Modifier = Modifier, onChange: (Float) -> Unit) {
    val change by rememberUpdatedState(onChange)
    val now by rememberUpdatedState(value)
    val view = LocalView.current
    Canvas(
        modifier.fillMaxWidth().height(44.dp)
            .semantics {
                contentDescription = desc
                progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f, steps)
                setProgress { change(it); true }
            }
            .pointerInput(steps) {
                fun at(x: Float) {
                    val pad = 13.dp.toPx()
                    val raw = ((x - pad) / (size.width - 2 * pad)).coerceIn(0f, 1f)
                    val snapped = (raw * steps).roundToInt() / steps.toFloat()
                    if (snapped != now) {
                        Buzz.tick(view)
                        change(snapped)
                    }
                }
                // Wait until the finger clearly moves sideways, so that scrolling a
                // sheet past a slider never changes it.
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                    if (drag != null) {
                        at(drag.position.x)
                        horizontalDrag(drag.id) { it.consume(); at(it.position.x) }
                    } else {
                        val up = currentEvent.changes.firstOrNull { it.id == down.id }
                        if (up != null && !up.pressed && !up.isConsumed) at(up.position.x)
                    }
                }
            }
    ) {
        val u = 1.dp.toPx()
        val pad = 13 * u
        val y = size.height / 2
        val x = pad + (size.width - 2 * pad) * value
        drawRoundRect(Hue.Raised, Offset(0f, y - 3 * u), Size(size.width, 6 * u), CornerRadius(3 * u))
        drawRoundRect(Brush.horizontalGradient(listOf(Hue.Dawn, Hue.Sun), 0f, x), Offset(0f, y - 3 * u), Size(x, 6 * u), CornerRadius(3 * u))
        drawCircle(Hue.Sun.copy(alpha = .22f), 19 * u, Offset(x, y))
        drawCircle(Hue.Sun, 13 * u, Offset(x, y))
    }
}

// ---------------------------------------------------------------------- rows

/** An icon, what it is, how it is set, and somewhere to go. */
@Composable
fun OptionRow(
    icon: Int,
    title: String,
    sub: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = Hue.Sun,
    ink: Color = Hue.Snow,
    onClick: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = { if (onClick != null) Sym(R.drawable.ic_chevron_right, 22.dp, Hue.Snow50) }
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 54.dp)
            .then(if (onClick != null) Modifier.tap(title, dip = .985f, onClick = onClick) else Modifier)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(26.dp), contentAlignment = Alignment.CenterStart) { Sym(icon, 25.dp, tint) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = Type.Row, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (sub != null) Text(sub, style = Type.Small, color = Hue.Snow50, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(10.dp))
        trailing()
    }
}

// --------------------------------------------------------------------- trails

enum class Step { AHEAD, NOW, DONE, SUN, ADD }

class TrailNode(val icon: Int, val label: String, val step: Step = Step.AHEAD)

/** The road from asleep to awake: one dot for each mission, and the sun at its end. */
@Composable
fun Trail(nodes: List<TrailNode>, modifier: Modifier = Modifier, onNode: ((Int) -> Unit)? = null) {
    val n = nodes.size
    Layout(
        modifier = modifier.fillMaxWidth().drawBehind {
            if (n < 2) return@drawBehind
            val u = 1.dp.toPx()
            dots(Hue.Snow.copy(alpha = .34f), 24 * u, size.width - 24 * u, 23 * u, u)
        },
        content = {
            nodes.forEachIndexed { i, node ->
                Column(
                    if (onNode != null) Modifier.tap(node.label, dip = .93f) { onNode(i) } else Modifier,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TrailDot(node, 46.dp)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        node.label, style = if (n > 5) Type.of(12.0, 540, 1.2) else Type.Label,
                        color = Hue.Snow70, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    ) { items, constraints ->
        // The outer dots stand under the edges of the text above, however many there are.
        val edge = 24.dp.roundToPx()
        val gap = if (n > 1) (constraints.maxWidth - 2 * edge) / (n - 1) else constraints.maxWidth
        val cell = Constraints(maxWidth = minOf(gap, 86.dp.roundToPx()))
        val placed = items.map { it.measure(cell) }
        layout(constraints.maxWidth, placed.maxOfOrNull { it.height } ?: 0) {
            placed.forEachIndexed { i, item -> item.placeRelative(edge + gap * i - item.width / 2, 0) }
        }
    }
}

private fun DrawScope.dots(color: Color, from: Float, to: Float, y: Float, u: Float) {
    var x = from
    while (x <= to) {
        drawCircle(color, 1.25f * u, Offset(x, y))
        x += 5f * u
    }
}

@Composable
fun TrailDot(node: TrailNode, size: Dp) {
    val back: Color
    val ink: Color
    when (node.step) {
        Step.AHEAD -> { back = Hue.Circle; ink = Hue.Snow }
        Step.NOW -> { back = Hue.Snow; ink = Hue.Ink }
        Step.DONE -> { back = Hue.Leaf; ink = Hue.OnLeaf }
        Step.SUN -> { back = Hue.Sun; ink = Hue.OnSun }
        Step.ADD -> { back = Color(0xFF0C1B24); ink = Hue.Snow }
    }
    Box(
        Modifier.size(size).background(back, CircleShape).drawBehind {
            if (node.step == Step.ADD) drawCircle(
                Hue.Snow.copy(alpha = .42f), (this.size.minDimension - 2.dp.toPx()) / 2,
                style = Stroke(2.dp.toPx())
            )
        },
        contentAlignment = Alignment.Center
    ) { Sym(node.icon, size / 2, ink) }
}

/** The same road while you are on it, across the top of the ringing screen. */
@Composable
fun ProgressTrail(nodes: List<TrailNode>, modifier: Modifier = Modifier, road: Color = Hue.Snow) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        nodes.forEachIndexed { i, node ->
            if (i > 0) Canvas(Modifier.weight(1f).height(34.dp).padding(horizontal = 8.dp)) {
                dots(road.copy(alpha = .5f), 1.dp.toPx(), size.width - 1.dp.toPx(), size.height / 2, 1.dp.toPx())
            }
            val back by animateColorAsState(
                when (node.step) {
                    Step.DONE -> Hue.Leaf
                    Step.NOW -> Hue.Snow
                    Step.SUN -> Hue.Sun.copy(alpha = .28f)
                    else -> Color(0x8C08141C)
                }, label = "progress"
            )
            val ink = when (node.step) {
                Step.DONE -> Hue.OnLeaf
                Step.NOW -> Hue.Ink
                Step.SUN -> Hue.Sun
                else -> Hue.Snow
            }
            Box(
                Modifier.size(34.dp).background(back, CircleShape).semantics {
                    contentDescription = node.label + when (node.step) { Step.DONE -> ", done"; Step.NOW -> ", now"; else -> "" }
                },
                contentAlignment = Alignment.Center
            ) { Sym(if (node.step == Step.DONE) R.drawable.ic_check else node.icon, 19.dp, ink) }
        }
    }
}

// ----------------------------------------------------------------- navigation

class Tab(val label: String, val icon: Int, val iconOn: Int, val wide: Dp)

@Composable
fun NavPill(tabs: List<Tab>, selected: Int, modifier: Modifier = Modifier, onSelect: (Int) -> Unit) {
    Row(
        modifier.height(60.dp).background(Hue.Bar, RoundedCornerShape(30.dp)).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { i, tab ->
            val on = i == selected
            val w by animateDpAsState(if (on) tab.wide else 62.dp, spring(.78f, 420f), label = "tab")
            val back by animateColorAsState(if (on) Hue.Snow else Hue.Snow.copy(alpha = 0f), label = "tabBack")
            Row(
                Modifier.width(w).height(48.dp)
                    .selectable(
                        selected = on,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelect(i) }
                    )
                    .clip(RoundedCornerShape(24.dp)).background(back)
                    .semantics { contentDescription = tab.label },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Sym(if (on) tab.iconOn else tab.icon, 24.dp, if (on) Hue.Ink else Hue.Snow70)
                if (on) {
                    Spacer(Modifier.width(7.dp))
                    Text(tab.label, style = Type.of(15.0, 620, 1.2), color = Hue.Ink, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

// ----------------------------------------------------------------- text fields

@Composable
fun Field(
    value: String,
    hint: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minHeight: Dp = 56.dp,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    actions: KeyboardActions = KeyboardActions.Default,
    leading: Int? = null,
    style: TextStyle = Type.of(17.0, 560, 1.3),
    onChange: (String) -> Unit
) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        textStyle = style.copy(color = Hue.Snow),
        singleLine = singleLine,
        keyboardOptions = keyboard,
        keyboardActions = actions,
        cursorBrush = SolidColor(Hue.Sun),
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = minHeight).background(Hue.Raised, RoundedCornerShape(22.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
            ) {
                if (leading != null) {
                    Sym(leading, 22.dp, Hue.Snow50)
                    Spacer(Modifier.width(12.dp))
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(hint, style = style, color = Hue.Snow50)
                    inner()
                }
            }
        }
    )
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/kit/Fades.kt`

```kotlin
package com.amrit.jaago.ui.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Lets a list run out into the ground above whatever stands at the bottom. From the
 * top of that [bar] downwards it is solid, so nothing peeks out beside the buttons.
 */
@Composable
fun BoxScope.BottomFade(ground: () -> Color, bar: Dp = 60.dp) {
    val soft = 46.dp
    Canvas(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(LocalPage.current.bottom + bar + soft)) {
        val g = ground()
        val solid = soft.toPx() / size.height
        drawRect(Brush.verticalGradient(0f to g.copy(alpha = 0f), solid * .5f to g.copy(alpha = .62f), solid to g, 1f to g))
    }
}

/**
 * Hides what has scrolled up under the clock of the status bar and, with [buttons],
 * under the row of buttons below it. It comes in once the page has moved by [after].
 */
@Composable
fun BoxScope.TopFade(ground: () -> Color, scroll: ScrollState, buttons: Boolean = false, after: Dp = 250.dp) {
    val solid = LocalPage.current.top + if (buttons) 84.dp else 40.dp
    Canvas(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(solid + 30.dp)) {
        val shown = ((scroll.value - after.toPx()) / (if (after > 100.dp) 60 else 20).dp.toPx()).coerceIn(0f, 1f)
        if (shown > 0f) {
            val g = ground()
            drawRect(
                Brush.verticalGradient(0f to g, solid.toPx() / size.height to g.copy(alpha = .97f), 1f to g.copy(alpha = 0f)),
                alpha = shown
            )
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/kit/Frame.kt`

```kotlin
package com.amrit.jaago.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max

/** The screen in design units: 360 wide on every phone, taller on taller ones. */
@Immutable
data class Page(
    val width: Dp,
    val height: Dp,
    /** How far everything at the top moves down for a tall status bar or camera hole. */
    val top: Dp,
    /** The gap to keep under anything that stands at the bottom. */
    val bottom: Dp
)

val LocalPage = staticCompositionLocalOf { Page(360.dp, 800.dp, 0.dp, 24.dp) }

/**
 * The root of every window. The screens were drawn on a canvas 360 units wide, so
 * the density is chosen to make the phone exactly that wide. What was approved in
 * the pictures is then what appears on the phone, whatever its display size setting.
 */
@Composable
fun Frame(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Hue.Ground)) {
        val heightPx = constraints.maxHeight.toFloat()
        // On a tablet or an unfolded phone the picture stands in the middle.
        val widthPx = minOf(constraints.maxWidth.toFloat(), heightPx * .5625f)
        val unit = (widthPx / 360f).coerceAtLeast(.1f)
        val fontScale = LocalConfiguration.current.fontScale.coerceIn(.9f, 1.15f)
        val density = Density(unit, fontScale)
        val status = with(density) { WindowInsets.statusBars.getTop(density).toDp() }
        val navigation = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
        val page = Page(
            width = with(density) { widthPx.toDp() },
            height = with(density) { heightPx.toDp() },
            top = max(status - 36.dp, 0.dp),
            // A gesture bar sits in the gap that is there anyway. Three buttons need room.
            bottom = if (navigation > 26.dp) navigation + 12.dp else 24.dp
        )
        MaterialTheme(colorScheme = Scheme) {
            CompositionLocalProvider(
                LocalDensity provides density,
                LocalPage provides page,
                LocalContentColor provides Hue.Snow,
                LocalTextStyle provides Type.Body,
                LocalTextSelectionColors provides TextSelectionColors(Hue.Sun, Hue.Sun.copy(alpha = .3f))
            ) {
                Box(Modifier.align(Alignment.TopCenter).width(page.width).fillMaxHeight()) { content() }
            }
        }
    }
}

private val Scheme = darkColorScheme(
    primary = Hue.Sun,
    onPrimary = Hue.OnSun,
    background = Hue.Ground,
    onBackground = Hue.Snow,
    surface = Hue.Ground,
    onSurface = Hue.Snow,
    surfaceVariant = Hue.Bar,
    onSurfaceVariant = Hue.Snow70,
    error = Hue.Rose
)
```

---

## `app/src/main/java/com/amrit/jaago/ui/kit/Hue.kt`

```kotlin
package com.amrit.jaago.ui.kit

import androidx.compose.ui.graphics.Color

/** Every colour in the app, named by what it is for. */
object Hue {
    // Text and icons
    val Snow = Color(0xFFF7F1E6)
    val Snow70 = Snow.copy(alpha = .72f)
    val Snow50 = Snow.copy(alpha = .56f)
    val Snow30 = Snow.copy(alpha = .32f)
    val Snow20 = Snow.copy(alpha = .18f)
    /** Text on cream, and header text under a bright sky. */
    val Ink = Color(0xFF10212A)
    val Daylight = Color(0xFF0F3044)

    // The accent: the sun
    val Sun = Color(0xFFFFC062)
    val OnSun = Color(0xFF2A1803)
    val SunSoft = Color(0xFFFFD08A)
    val Dawn = Color(0xFFEF866B)

    // States
    val Leaf = Color(0xFFA5D6AE)
    val OnLeaf = Color(0xFF0B2A17)
    val Rose = Color(0xFFFF9477)
    val OnRose = Color(0xFF33110A)

    // Land, from the ground up
    val Ground = Color(0xFF0A1820)
    val Low = Color(0xFF0F222B)
    val Sheet = Color(0xFF12262F)
    val Key = Color(0xFF152C37)
    val Circle = Color(0xFF17313C)
    val Bar = Color(0xFF1A313C)
    val Raised = Color(0xFF1F3A46)
    val High = Color(0xFF27434F)
    val DayOff = Color(0xFF142A34)
    val Track = Color(0xFF1B323D)
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/kit/OneLine.kt`

```kotlin
package com.amrit.jaago.ui.kit

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow

/** One line of a heading. A long name makes it smaller instead of pushing it into a second line. */
@Composable
fun OneLine(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val wide = remember(text, style, LocalDensity.current) {
            measurer.measure(text, style, maxLines = 1, softWrap = false).size.width
        }
        val k = if (wide > 0) ((constraints.maxWidth - 1f) / wide).coerceIn(.62f, 1f) else 1f
        Text(text, style = style.copy(fontSize = style.fontSize * k), color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/kit/Pad.kt`

```kotlin
package com.amrit.jaago.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R

/** Large keys that can be hit half asleep. Hold the back key to clear everything. */
@Composable
fun NumberPad(
    modifier: Modifier = Modifier,
    height: Dp = 248.dp,
    enabled: Boolean = true,
    canFinish: Boolean = true,
    onDigit: (Char) -> Unit,
    onBack: () -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit
) {
    Column(modifier.fillMaxWidth().height(height), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("123", "456", "789").forEach { row ->
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { c ->
                    PadKey(Modifier.weight(1f), c.toString(), enabled, onClick = { onDigit(c) }) {
                        Text(c.toString(), style = Type.of(30.0, 600, 1.1), color = Hue.Snow)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PadKey(Modifier.weight(1f), "Delete", enabled, back = Hue.Low, onLong = onClear, onClick = onBack) {
                Sym(R.drawable.ic_backspace, 26.dp, Hue.Snow70, "Delete")
            }
            PadKey(Modifier.weight(1f), "0", enabled, onClick = { onDigit('0') }) {
                Text("0", style = Type.of(30.0, 600, 1.1), color = Hue.Snow)
            }
            PadKey(Modifier.weight(1f), "Done", enabled && canFinish, back = Hue.Sun, onClick = onDone) {
                Sym(R.drawable.ic_check, 30.dp, Hue.OnSun, "Done")
            }
        }
    }
}

@Composable
private fun PadKey(
    modifier: Modifier,
    label: String,
    enabled: Boolean,
    back: androidx.compose.ui.graphics.Color = Hue.Key,
    onLong: (() -> Unit)? = null,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier.fillMaxHeight()
            .tap(label, enabled = enabled, dip = .94f, onLongLabel = if (onLong != null) "Clear" else null, onLong = onLong, onClick = onClick)
            .background(back, RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center
    ) { content() }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/kit/Ruler.kt`

```kotlin
package com.amrit.jaago.ui.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.amrit.jaago.sky.SunTimes
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.math.sign

private const val PER_MINUTE = 2.05f
private const val DAY = 1440

/** Where the ruler stands: which minute is under the middle, and how far the sun was pulled from there. */
private class RulerPlace(minute: Int) {
    var centre by mutableFloatStateOf(minute.toFloat())
    var pull by mutableFloatStateOf(0f)
    var sunHeld by mutableStateOf(false)
    var busy by mutableStateOf(false)
    val time: Float get() = centre + pull / PER_MINUTE
    val snapped: Int get() = Math.floorMod((time / 5f).roundToInt() * 5, DAY)
}

/**
 * The whole day on a ruler. Slide the ruler, pull the sun along it, or tap a spot.
 * It moves in steps of five minutes; the numerals above take an exact minute.
 */
@Composable
fun Ruler(
    minute: Int,
    sun: SunTimes,
    is24: Boolean,
    modifier: Modifier = Modifier,
    onHold: (Boolean) -> Unit,
    onMinute: (Int) -> Unit
) {
    val place = remember { RulerPlace(minute) }
    val hold by rememberUpdatedState(onHold)
    val emit by rememberUpdatedState(onMinute)
    val nowMinute by rememberUpdatedState(minute)
    val view = LocalView.current
    val measurer = rememberTextMeasurer(cacheSize = 24)

    // Somebody else changed the time: am/pm, or the number pad.
    LaunchedEffect(minute) {
        if (place.busy) return@LaunchedEffect
        val current = Math.floorMod(place.centre.roundToInt(), DAY)
        if (current != minute) {
            var way = Math.floorMod(minute - current, DAY)
            if (way > DAY / 2 || (way == DAY / 2 && minute < DAY / 2)) way -= DAY
            Animatable(place.centre).animateTo(place.centre + way, spring(.95f, 70f)) {
                // A finger on the ruler wins.
                if (!place.busy) place.centre = value
            }
        }
        if (!place.busy) place.centre = minute.toFloat()
    }

    // Holding the sun near an edge pulls the ruler along under it.
    LaunchedEffect(place.sunHeld) {
        if (!place.sunHeld) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val t = withFrameNanos { it }
            val dt = (t - last) / 1e9f
            last = t
            val over = (abs(place.pull) - 112f).coerceAtLeast(0f) / 40f
            if (over > 0f) {
                place.centre += sign(place.pull) * over.coerceAtMost(1.4f) * 150f * dt
                report(place, nowMinute, view, emit)
            }
        }
    }

    Canvas(
        modifier.fillMaxWidth().height(84.dp)
            .semantics {
                contentDescription = "Alarm time"
                stateDescription = Say.full(minute, is24)
                progressBarRangeInfo = ProgressBarRangeInfo(minute.toFloat(), 0f..1435f, 286)
                setProgress { emit(((it / 5f).roundToInt() * 5).coerceIn(0, 1435)); true }
            }
            .pointerInput(Unit) {
                coroutineScope {
                    var settling: Job? = null
                    val tracker = VelocityTracker()
                    fun settle(target: Float, speed: Float) {
                        settling = launch {
                            place.pull = 0f
                            Animatable(place.centre).animateTo(target, spring(1f, 90f), speed) {
                                place.centre = value
                                report(place, nowMinute, view, emit)
                            }
                            place.centre = Math.floorMod(place.centre.roundToInt(), DAY).toFloat()
                            place.busy = false
                            hold(false)
                        }
                    }
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val u = size.width / 360f
                        val moving = settling?.isActive == true
                        settling?.cancel()
                        val atSun = abs(down.position.x - size.width / 2f - place.pull * u) < 34 * u
                        val start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                        if (start == null) {
                            // Not a drag. If the finger went up again, it was a tap on a spot.
                            val up = currentEvent.changes.firstOrNull { it.id == down.id }
                            if (moving) {
                                // It only stopped the ruler while that was still running.
                                settle((place.time / 5f).roundToInt() * 5f, 0f)
                            } else if (up != null && !up.pressed && !up.isConsumed && !atSun) {
                                up.consume()
                                val there = place.centre + (up.position.x - size.width / 2f) / u / PER_MINUTE
                                place.busy = true
                                hold(true)
                                settle((there / 5f).roundToInt() * 5f, 0f)
                            }
                            return@awaitEachGesture
                        }
                        place.busy = true
                        hold(true)
                        tracker.resetTracking()
                        if (atSun) {
                            place.sunHeld = true
                            horizontalDrag(start.id) { change ->
                                val dx = change.position.x - change.previousPosition.x
                                change.consume()
                                place.pull = (place.pull + dx / u).coerceIn(-152f, 152f)
                                report(place, nowMinute, view, emit)
                            }
                            place.sunHeld = false
                            // The sun glides back to the middle and takes the ruler with it.
                            val time = (place.time / 5f).roundToInt() * 5f
                            settling = launch {
                                val from = place.time
                                val pull = place.pull
                                Animatable(1f).animateTo(0f, spring(1f, 170f)) {
                                    place.pull = pull * value
                                    place.centre = time + (from - time) * value - place.pull / PER_MINUTE
                                }
                                place.pull = 0f
                                place.centre = Math.floorMod(time.roundToInt(), DAY).toFloat()
                                place.busy = false
                                hold(false)
                            }
                        } else {
                            horizontalDrag(start.id) { change ->
                                val dx = change.position.x - change.previousPosition.x
                                tracker.addPosition(change.uptimeMillis, change.position)
                                change.consume()
                                place.centre -= dx / u / PER_MINUTE
                                report(place, nowMinute, view, emit)
                            }
                            val speed = -tracker.calculateVelocity().x / u / PER_MINUTE
                            val far = exponentialDecay<Float>(frictionMultiplier = 1.15f).calculateTargetValue(0f, speed)
                            settle(((place.centre + far) / 5f).roundToInt() * 5f, speed)
                        }
                    }
                }
            }
    ) {
        val u = size.width / 360f
        val cx = size.width / 2f
        val sunX = cx + place.pull * u
        val centre = place.centre

        // Ticks, every five minutes
        var m = ceil((centre - 92f) / 5f).toInt() * 5
        while (m <= centre + 92f) {
            val x = cx + (m - centre) * PER_MINUTE * u
            val fade = 1f - (abs(m - centre) / 96f).coerceAtMost(1f) * .75f
            val hour = Math.floorMod(m, 60) == 0
            val h = if (hour) 22f else if (Math.floorMod(m, 15) == 0) 12f else 6f
            drawRoundRect(
                Hue.Snow, Offset(x - u, (33f - h / 2) * u), Size(2 * u, h * u), CornerRadius(u),
                alpha = (if (hour) 1f else .62f) * fade
            )
            m += 5
        }

        val rise = near(sun.sunrise, centre, cx, u)
        val set = near(sun.sunset, centre, cx, u)
        for ((x, at) in listOf(rise to sun.sunrise, set to sun.sunset)) {
            if (x == null || abs(x - cx) > 190 * u) continue
            horizon(x, u, if (at == sun.sunrise) Hue.Sun else Hue.Dawn)
            if (abs(x - sunX) > 34 * u) label(measurer, Say.clock(at, is24), x, u, if (at == sun.sunrise) Hue.SunSoft else Hue.Dawn, 1f)
        }

        // Hour names, where they do not run into the sun or a sunrise
        m = ceil((centre - 100f) / 60f).toInt() * 60
        while (m <= centre + 100f) {
            val x = cx + (m - centre) * PER_MINUTE * u
            val free = abs(x - sunX) > 40 * u &&
                (rise == null || abs(x - rise) > 40 * u) && (set == null || abs(x - set) > 40 * u)
            if (free) {
                val h = Math.floorMod(m, DAY) / 60
                val text = if (is24) h.toString().padStart(2, '0') + ":00" else "${if (h % 12 == 0) 12 else h % 12} ${if (h < 12) "am" else "pm"}"
                label(measurer, text, x, u, Hue.Snow, .72f)
            }
            m += 60
        }

        // The sun you hold
        val c = Offset(sunX, 33 * u)
        drawCircle(Hue.Sun, 27 * u, c, alpha = if (place.busy) .3f else .2f)
        drawCircle(Hue.Sun, 19 * u, c)
        val arrow = Stroke(2.4f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        for (side in intArrayOf(-1, 1)) {
            drawPath(Path().apply {
                moveTo(c.x + side * 4.6f * u, c.y - 5 * u)
                lineTo(c.x + side * 9.6f * u, c.y)
                lineTo(c.x + side * 4.6f * u, c.y + 5 * u)
            }, Hue.OnSun, style = arrow)
        }
    }
}

private var lastTick = 0L

private fun report(place: RulerPlace, before: Int, view: android.view.View, emit: (Int) -> Unit) {
    val m = place.snapped
    if (m == before) return
    val now = android.os.SystemClock.uptimeMillis()
    if (now - lastTick > 34) {
        lastTick = now
        Buzz.tick(view)
    }
    emit(m)
}

/** Where a minute of the day is on the ruler, if it is anywhere near. */
private fun near(minute: Int, centre: Float, cx: Float, u: Float): Float? {
    var d = minute - centre % DAY
    if (d > DAY / 2) d -= DAY
    if (d < -DAY / 2) d += DAY
    return if (abs(d) < 110f) cx + d * PER_MINUTE * u else null
}

/** Half a sun standing on a short horizon. */
private fun DrawScope.horizon(x: Float, u: Float, color: Color) {
    drawArc(color, 180f, 180f, true, Offset(x - 8 * u, 9 * u), Size(16 * u, 16 * u))
    drawLine(color, Offset(x - 13 * u, 20 * u), Offset(x + 13 * u, 20 * u), 2 * u, StrokeCap.Round)
}

private fun DrawScope.label(measurer: TextMeasurer, text: String, x: Float, u: Float, color: Color, alpha: Float) {
    val laid = measurer.measure(text, Type.of(14.0, 560, 1.2))
    // They fade before the edge of the screen can cut them.
    val room = (minOf(x, size.width - x) - laid.size.width / 2f) / u
    val here = alpha * ((room - 2f) / 16f).coerceIn(0f, 1f)
    if (here > 0f) drawText(laid, color, Offset(x - laid.size.width / 2f, 53 * u), here)
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/kit/Say.kt`

```kotlin
package com.amrit.jaago.ui.kit

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.amrit.jaago.R
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.MemoryLevel
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.Subject
import com.amrit.jaago.model.TypingDifficulty
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** The time now, fresh on every full minute and whenever the app comes back. */
@Composable
fun rememberNow(): State<Long> {
    val now = remember { mutableLongStateOf(Now.millis()) }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                now.longValue = Now.millis()
                delay(60_000L - Now.millis() % 60_000L + 30L)
            }
        }
    }
    return now
}

@Composable
fun rememberIs24(): Boolean {
    val context = LocalContext.current
    return remember { DateFormat.is24HourFormat(context) }
}

/** Times, days and missions in the app's own words. */
object Say {

    private fun text(pattern: String, at: Long): String = SimpleDateFormat(pattern, Locale.ENGLISH).format(Date(at))

    fun calendar(at: Long): Calendar = Calendar.getInstance().apply { timeInMillis = at }

    fun minuteOf(at: Long): Int = calendar(at).let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }

    /** "5:30", or "05:30" on a 24 hour clock. */
    fun clock(minute: Int, is24: Boolean): String {
        val h = minute / 60 % 24
        val m = (minute % 60).toString().padStart(2, '0')
        return if (is24) h.toString().padStart(2, '0') + ":" + m else "${if (h % 12 == 0) 12 else h % 12}:$m"
    }

    fun clock(at: Long, is24: Boolean): String = clock(minuteOf(at), is24)

    fun half(minute: Int, is24: Boolean): String = if (is24) "" else if (minute / 60 % 24 < 12) "am" else "pm"

    /** "5:30 am". */
    fun full(minute: Int, is24: Boolean): String = (clock(minute, is24) + " " + half(minute, is24)).trim()

    fun full(at: Long, is24: Boolean): String = full(minuteOf(at), is24)

    /** Whole days from today to [at]: 0 today, 1 tomorrow. */
    fun daysAway(at: Long, now: Long): Int {
        fun midnight(t: Long) = calendar(t).apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return Math.round((midnight(at) - midnight(now)) / 86_400_000.0).toInt()
    }

    /** "Today", "Tomorrow" or "Wednesday". */
    fun day(at: Long, now: Long): String = when (val d = daysAway(at, now)) {
        0 -> "Today"
        1 -> "Tomorrow"
        else -> if (d in 2..6) weekday(at) else text("d MMMM", at)
    }

    /**
     * "Tomorrow morning", "Tonight", "Thursday afternoon": when the next alarm is, the
     * way people say it. The hours after midnight belong to the night before.
     */
    fun whenIsIt(at: Long, now: Long): String {
        val hour = minuteOf(at) / 60
        val small = hour < 4
        val days = daysAway(at, now) - if (small) 1 else 0
        val part = when (hour) {
            in 4..11 -> "morning"
            in 12..16 -> "afternoon"
            in 17..20 -> "evening"
            else -> "night"
        }
        return when {
            days <= 0 -> if (part == "night") "Tonight" else "This $part"
            days == 1 -> "Tomorrow $part"
            days >= 7 -> "Next ${weekday(at)}"
            small -> "Early ${weekday(at)}"
            else -> "${weekday(at)} $part"
        }
    }

    fun weekday(at: Long): String = text("EEEE", at)

    /** "Wednesday, 19 May". */
    fun date(at: Long): String = text("EEEE, d MMMM", at)

    fun month(at: Long): String = text("MMMM", at)

    fun year(at: Long): String = text("yyyy", at)

    fun greeting(minute: Int, name: String): String {
        val part = when (minute / 60) {
            // Whoever gets up at three is up for the day.
            in 2..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
        return if (name.isBlank()) part else "$part, ${name.trim()}"
    }

    // ----- missions -----

    fun name(c: ChallengeSpec): String = when (c) {
        is ChallengeSpec.Light -> "Light on"
        is ChallengeSpec.Barcode -> "Barcode"
        is ChallengeSpec.PhotoSpot -> "Photo spot"
        is ChallengeSpec.Maths -> "Maths"
        is ChallengeSpec.Typing -> "Type it out"
        is ChallengeSpec.Quiz -> "Quiz"
        is ChallengeSpec.Memory -> "Memory"
        is ChallengeSpec.Targets -> "Targets"
        is ChallengeSpec.Steps -> "Steps"
        is ChallengeSpec.Shake -> "Shake"
        is ChallengeSpec.Squats -> "Squats"
        is ChallengeSpec.FindIt -> "Find it"
    }

    /** One word, for the small print under a dot. */
    fun shortName(c: ChallengeSpec): String = when (c) {
        is ChallengeSpec.Typing -> "Type"
        is ChallengeSpec.PhotoSpot -> "Photo"
        else -> name(c)
    }

    /** "3 hard questions". */
    fun detail(c: ChallengeSpec): String = when (c) {
        is ChallengeSpec.Light -> "Turn on the room light, ${c.lux} lux"
        is ChallengeSpec.Barcode -> c.label.ifBlank { "Scan the saved code" }
        is ChallengeSpec.PhotoSpot -> c.label.ifBlank { "The place in your picture" }
        is ChallengeSpec.Maths -> "${c.count} ${word(c.difficulty)} ${many(c.count, "question")}"
        is ChallengeSpec.Typing -> "${c.count} ${if (c.difficulty == TypingDifficulty.VERY_HARD) "very hard" else "hard"} ${many(c.count, "paragraph")}"
        is ChallengeSpec.Quiz -> "${c.count} ${many(c.count, "question")}, ${subjects(c.subjects)}"
        is ChallengeSpec.Memory -> "${c.count} ${c.level.title.lowercase(Locale.ENGLISH)} ${many(c.count, "round")}"
        is ChallengeSpec.Targets -> if (c.count == 1) "Write today’s target" else "Write ${c.count} targets for today"
        is ChallengeSpec.Steps -> "Walk ${c.count} steps"
        is ChallengeSpec.Shake -> "Shake the phone ${c.count} times"
        is ChallengeSpec.Squats -> "Do ${c.count} squats"
        is ChallengeSpec.FindIt -> when {
            c.items.size == 1 -> "Find ${c.items.first().ask}"
            c.count == 1 -> "One of ${c.items.size} things at home"
            else -> "${c.count} of ${c.items.size} things at home"
        }
    }

    /** "all subjects", "history and economy", "polity". */
    fun subjects(set: Set<Subject>): String {
        val names = set.sorted().map { it.title.lowercase(Locale.ENGLISH) }
        return when (names.size) {
            0, Subject.values().size -> "all subjects"
            1 -> names[0]
            2 -> names[0] + " and " + names[1]
            else -> "${names.size} subjects"
        }
    }

    /** "round" or "rounds". */
    fun many(n: Int, one: String): String = if (n == 1) one else one + "s"

    fun word(d: MathDifficulty): String = d.title.lowercase(Locale.ENGLISH)

    fun icon(c: ChallengeSpec, filled: Boolean = false): Int = when (c) {
        is ChallengeSpec.Light -> if (filled) R.drawable.ic_lightbulb_fill else R.drawable.ic_lightbulb
        is ChallengeSpec.Barcode -> R.drawable.ic_barcode_scanner
        is ChallengeSpec.PhotoSpot -> if (filled) R.drawable.ic_photo_camera_fill else R.drawable.ic_photo_camera
        is ChallengeSpec.Maths -> if (filled) R.drawable.ic_calculate_fill else R.drawable.ic_calculate
        is ChallengeSpec.Typing -> if (filled) R.drawable.ic_keyboard_fill else R.drawable.ic_keyboard
        is ChallengeSpec.Quiz -> if (filled) R.drawable.ic_quiz_fill else R.drawable.ic_quiz
        is ChallengeSpec.Memory -> if (filled) R.drawable.ic_grid_view_fill else R.drawable.ic_grid_view
        is ChallengeSpec.Targets -> R.drawable.ic_checklist
        is ChallengeSpec.Steps -> if (filled) R.drawable.ic_footprint_fill else R.drawable.ic_footprint
        is ChallengeSpec.Shake -> if (filled) R.drawable.ic_mobile_vibrate_fill else R.drawable.ic_mobile_vibrate
        is ChallengeSpec.Squats -> R.drawable.ic_squat
        is ChallengeSpec.FindIt -> if (filled) R.drawable.ic_image_search_fill else R.drawable.ic_image_search
    }

    /** An honest guess at how long it takes somebody who just woke up. */
    fun seconds(c: ChallengeSpec): Int = when (c) {
        is ChallengeSpec.Light -> 30
        is ChallengeSpec.PhotoSpot -> 45
        is ChallengeSpec.Quiz -> c.count * 20
        is ChallengeSpec.Memory -> c.count * when (c.level) {
            MemoryLevel.EASY -> 8
            MemoryLevel.MEDIUM -> 11
            MemoryLevel.HARD -> 15
        }
        is ChallengeSpec.Targets -> c.count * 25
        is ChallengeSpec.Steps -> 5 + c.count * 7 / 10
        is ChallengeSpec.Shake -> c.count * 4 / 10
        is ChallengeSpec.Squats -> c.count * 5 / 2
        is ChallengeSpec.FindIt -> c.count * 35
        is ChallengeSpec.Maths -> c.count * when (c.difficulty) {
            MathDifficulty.EASY -> 8
            MathDifficulty.MEDIUM -> 15
            MathDifficulty.HARD -> 30
        }
        is ChallengeSpec.Typing -> c.count * (if (c.difficulty == TypingDifficulty.VERY_HARD) 110 else 60)
        is ChallengeSpec.Barcode -> 45
    }

    /** What an alarm asks for, where there is little room: "Maths, barcode", "3 missions". */
    fun missions(list: List<ChallengeSpec>): String {
        val kinds = list.map { if (it is ChallengeSpec.Typing) "Typing" else name(it) }
        return when {
            kinds.isEmpty() -> "No missions"
            kinds.size == 1 -> kinds[0]
            kinds.size == 2 && kinds[0] != kinds[1] -> kinds[0] + ", " + kinds[1].lowercase(Locale.ENGLISH)
            else -> "${kinds.size} missions"
        }
    }

    /** "2 missions, about 3 min". */
    fun effort(list: List<ChallengeSpec>): String {
        if (list.isEmpty()) return "No missions"
        val total = list.sumOf { seconds(it) }
        val time = if (total < 50) "under a minute" else "about ${Math.round(total / 60.0).coerceAtLeast(1)} min"
        return (if (list.size == 1) "1 mission" else "${list.size} missions") + ", $time"
    }

    fun trail(list: List<ChallengeSpec>): List<TrailNode> =
        (if (list.isEmpty()) listOf(TrailNode(R.drawable.ic_notifications_active_fill, "It rings"))
        else list.map { TrailNode(icon(it), shortName(it)) }) +
            TrailNode(R.drawable.ic_light_mode_fill, "Awake", Step.SUN)

    /** "48 s", "6 min", "1 h 10 min": how long it took. */
    fun took(seconds: Int): String {
        val minutes = Math.round(seconds / 60.0).toInt()
        return when {
            seconds < 60 -> "$seconds s"
            minutes < 60 -> "$minutes min"
            minutes % 60 == 0 -> "${minutes / 60} h"
            else -> "${minutes / 60} h ${minutes % 60} min"
        }
    }

    /** The name of a day or two: "22 minutes", "1 minute". */
    fun minutes(n: Int): String = if (n == 1) "1 minute" else "$n minutes"

    /** "5 h 40 min", "7 h", "45 min": a duration in minutes. */
    fun hours(m: Int): String = when {
        m < 60 -> "$m min"
        m % 60 == 0 -> "${m / 60} h"
        else -> "${m / 60} h ${m % 60} min"
    }

    // ----- the other settings -----

    fun snooze(a: Alarm): String = when {
        !a.snoozeEnabled -> "No snooze"
        a.maxSnoozes == 1 -> "Snooze once, ${a.snoozeMinutes} minutes"
        else -> "Snooze up to ${a.maxSnoozes} times, ${a.snoozeMinutes} minutes"
    }

    fun sound(a: Alarm): String {
        val parts = ArrayList<String>()
        parts += if (a.volumePercent >= 100) "Full volume" else "${a.volumePercent}% volume"
        if (a.rampSeconds > 0) parts += "slowly over " + (if (a.rampSeconds < 60) "${a.rampSeconds} s" else "${a.rampSeconds / 60} min")
        if (a.extraLoud) parts += "extra loud"
        if (a.vibrate) parts += "buzzing"
        return parts.joinToString(", ")
    }

    fun days(a: Alarm, at: Long?, now: Long): String {
        val base = if (a.days.isNotEmpty()) a.daysText() else if (at != null) day(at, now) + ", once" else "Once"
        val skip = AlarmStore.skipDay(a.id)
        val oneOff = AlarmStore.oneOff(a.id)
        return when {
            skip > 0 && a.days.isNotEmpty() -> "$base (skipping next)"
            oneOff != null && a.days.isNotEmpty() -> "$base (next at ${Alarm(0, oneOff.second, oneOff.third).clockFull(false)})"
            else -> base
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/kit/Sheet.kt`

```kotlin
package com.amrit.jaago.ui.kit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A panel that comes up from the bottom. It lives in the same window as the rest,
 * so it also works above the lock screen, and it keeps its content while it leaves.
 * Pull it down, tap beside it or go back to close it. What is longer than the phone
 * scrolls, but the buttons in the [foot] always stay in sight.
 */
@Composable
fun <T : Any> BoxScope.Sheet(
    target: T?,
    title: (T) -> String? = { null },
    sub: (T) -> String? = { null },
    onClose: () -> Unit,
    foot: (@Composable ColumnScope.(T) -> Unit)? = null,
    content: @Composable ColumnScope.(T) -> Unit
) {
    var shown by remember { mutableStateOf(target) }
    if (target != null) shown = target
    val still = LocalStill.current
    // 1 is fully below the edge of the screen, 0 is open.
    val away = remember { Animatable(if (target != null && still) 0f else 1f) }
    var tall by remember { mutableFloatStateOf(1f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(target != null) {
        when {
            still -> { away.snapTo(if (target != null) 0f else 1f); if (target == null) shown = null }
            target != null -> away.animateTo(0f, spring(.86f, 360f))
            else -> { away.animateTo(1f, tween(220)); shown = null }
        }
    }
    val item = shown ?: return
    BackHandler(enabled = target != null, onBack = onClose)
    val page = LocalPage.current

    Box(
        Modifier.fillMaxSize()
            .graphicsLayer { alpha = (1f - away.value).coerceIn(0f, 1f) }
            .background(Color(0xB8040B10))
            .clickable(remember { MutableInteractionSource() }, null, enabled = target != null, onClickLabel = "Close", onClick = onClose)
    )
    Column(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .imePadding()
            .onSizeChanged { tall = it.height.toFloat().coerceAtLeast(1f) }
            .graphicsLayer { translationY = away.value.coerceAtLeast(0f) * tall }
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(Hue.Sheet)
            // Keeps taps on the panel from falling through and closing it. It is not a
            // button, or a screen reader would read the whole panel as one.
            .pointerInput(Unit) { detectTapGestures {} }
            .heightIn(max = page.height * .88f)
    ) {
        Column(
            Modifier.fillMaxWidth().draggable(
                state = rememberDraggableState { dy ->
                    scope.launch { away.snapTo((away.value + dy / tall).coerceIn(0f, 1f)) }
                },
                orientation = Orientation.Vertical,
                onDragStopped = { speed ->
                    if (away.value > .28f || speed > 1400f) onClose() else away.animateTo(0f, spring(.86f, 360f))
                }
            ).padding(start = 24.dp, end = 24.dp, top = 10.dp)
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).size(38.dp, 4.dp).background(Hue.Snow20, RoundedCornerShape(2.dp)))
            Spacer(Modifier.height(18.dp))
            title(item)?.let { Text(it, style = Type.of(24.0, 660, 1.15, -.028), color = Hue.Snow) }
            sub(item)?.let {
                Spacer(Modifier.height(5.dp))
                Text(it, style = Type.Body, color = Hue.Snow70)
            }
            if (title(item) != null) Spacer(Modifier.height(16.dp))
        }
        val roll = rememberScrollState()
        Column(
            Modifier.weight(1f, fill = false).fillMaxWidth().more(roll).verticalScroll(roll)
                .padding(start = 24.dp, end = 24.dp, bottom = if (foot == null) page.bottom + 4.dp else 0.dp)
        ) { content(item) }
        if (foot != null) {
            // Above the keyboard there is no edge of the phone to keep clear of.
            val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
            Column(
                Modifier.fillMaxWidth().padding(
                    start = 24.dp, end = 24.dp,
                    top = if (typing) 12.dp else 20.dp, bottom = if (typing) 12.dp else page.bottom + 4.dp
                )
            ) { foot(item) }
        }
    }
}

/** Lets the lines fade at the upper and at the lower edge as long as there are more behind it. */
private fun Modifier.more(roll: ScrollState) = drawWithContent {
    drawContent()
    val high = 34.dp.toPx()
    val clear = Hue.Sheet.copy(alpha = 0f)
    fun fade(top: Float, hidden: Int, from: Color, to: Color) {
        if (hidden > 0) drawRect(
            Brush.verticalGradient(listOf(from, to), top, top + high),
            Offset(0f, top), Size(size.width, high), alpha = (hidden / high).coerceAtMost(1f)
        )
    }
    fade(0f, roll.value, Hue.Sheet, clear)
    fade(size.height - high, roll.maxValue - roll.value, clear, Hue.Sheet)
}

/** A short line that appears at the bottom and leaves by itself. */
class Notices {
    internal var current by mutableStateOf<Notice?>(null)
    internal class Notice(val text: String, val icon: Int?)

    fun show(text: String, icon: Int? = R.drawable.ic_check) {
        current = Notice(text, icon)
    }
}

val LocalNotices = compositionLocalOf { Notices() }

@Composable
fun BoxScope.NoticeHost(notices: Notices, bottom: androidx.compose.ui.unit.Dp) {
    val now = notices.current
    var shown by remember { mutableStateOf(now) }
    if (now != null) shown = now
    val here = remember { Animatable(0f) }
    LaunchedEffect(now) {
        if (now != null) {
            here.animateTo(1f, spring(.8f, 420f))
            delay(2600)
            here.animateTo(0f, tween(200))
            if (notices.current === now) notices.current = null
            shown = null
        }
    }
    val notice = shown ?: return
    Row(
        Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = bottom)
            .graphicsLayer {
                alpha = here.value.coerceIn(0f, 1f)
                translationY = (1f - here.value) * 24.dp.toPx()
            }
            .background(Hue.Snow, RoundedCornerShape(24.dp)).padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        notice.icon?.let { Sym(it, 20.dp, Hue.Ink, modifier = Modifier.padding(end = 9.dp).size(20.dp)) }
        Text(notice.text, style = Type.of(15.0, 600, 1.25), color = Hue.Ink)
    }
}

/** For things drawn twice on purpose, so a screen reader says them once. */
fun Modifier.silent(): Modifier = clearAndSetSemantics { }
```

---

## `app/src/main/java/com/amrit/jaago/ui/kit/Touch.kt`

```kotlin
package com.amrit.jaago.ui.kit

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role

/** Small knocks in the fingertip. They follow the phone's own touch-feedback switch. */
object Buzz {
    fun tap(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    fun tick(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    fun long(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }

    fun yes(view: View) {
        view.performHapticFeedback(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun no(view: View) {
        view.performHapticFeedback(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS)
    }
}

/**
 * Something that can be pressed. It dips under the finger instead of flashing a
 * ripple. Put it before the background, so the background dips along.
 */
fun Modifier.tap(
    label: String? = null,
    role: Role? = Role.Button,
    enabled: Boolean = true,
    dip: Float = .965f,
    onLongLabel: String? = null,
    onLong: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) dip else 1f, spring(.55f, 900f), label = "dip")
    val view = LocalView.current
    graphicsLayer {
        scaleX = scale
        scaleY = scale
        alpha = if (enabled) 1f else .42f
    }.combinedClickable(
        interactionSource = source,
        indication = null,
        enabled = enabled,
        onClickLabel = label,
        role = role,
        onLongClickLabel = onLongLabel,
        onLongClick = onLong?.let { act -> { Buzz.long(view); act() } },
        onClick = { Buzz.tap(view); onClick() }
    )
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/kit/Type.kt`

```kotlin
package com.amrit.jaago.ui.kit

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.amrit.jaago.R

/**
 * One rounded variable typeface. The optical size axis is set twice: a sturdier
 * cut for small text and a finer one for headings.
 */
object Type {

    @OptIn(ExperimentalTextApi::class)
    private fun cut(opticalSize: Float) = FontFamily(
        (400..700 step 20).map { w ->
            Font(
                R.font.arise_text,
                FontWeight(w),
                FontStyle.Normal,
                FontLoadingStrategy.Blocking,
                FontVariation.Settings(FontVariation.weight(w), FontVariation.Setting("opsz", opticalSize))
            )
        }
    )

    val Text: FontFamily = cut(15f)
    val Heading: FontFamily = cut(30f)

    /** The verse on the ringing screen. Its marks stand high, so the line has to be tall. */
    val Sanskrit = TextStyle(
        fontFamily = FontFamily(Font(R.font.arise_sanskrit)),
        fontSize = 27.sp,
        lineHeight = 38.sp,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
    )

    fun of(
        size: Double,
        weight: Int = 500,
        line: Double = 1.3,
        track: Double = if (size >= 20) -0.025 else -0.005,
        color: Color = Color.Unspecified,
        align: TextAlign? = null
    ): TextStyle = TextStyle(
        color = color,
        fontFamily = if (size >= 20) Heading else Text,
        fontWeight = FontWeight((weight / 20 * 20).coerceIn(400, 700)),
        fontSize = size.sp,
        lineHeight = (size * line).sp,
        letterSpacing = track.em,
        textAlign = align ?: TextAlign.Unspecified,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        // Headings that need two lines share the words out evenly.
        lineBreak = if (size >= 20) LineBreak.Heading else LineBreak.Simple
    )

    val Title = of(30.0, 660, 1.08, -.03)
    val Header = of(24.0, 640, 1.15)
    val Big = of(27.0, 620, 1.12)
    val Section = of(19.0, 660, 1.2, -.02)
    val Row = of(16.0, 600, 1.2, -.01)
    val Body = of(15.0, 480, 1.36)
    val Small = of(13.5, 480, 1.28)
    val Note = of(14.5, 500, 1.3)
    val Label = of(13.0, 540, 1.2)
    val Button = of(18.0, 680, 1.2, -.01)
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/mornings/DawnsPage.kt`

```kotlin
package com.amrit.jaago.ui.mornings

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.WakeStats
import com.amrit.jaago.ui.kit.BottomFade
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Dawn
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.activeDawn
import kotlin.math.roundToInt

@Composable
fun DawnsPage(app: AppState, scene: SceneState, active: Boolean) {
    val page = LocalPage.current
    val scroll = rememberScrollState()
    val current by AlarmStore.dawn.collectAsState()
    val history by AlarmStore.history.collectAsState()
    val streak = remember(history, System.currentTimeMillis()) {
        WakeStats.streak(history, System.currentTimeMillis())
    }

    scene.Show(
        Stage(0f, "", Look.Ready),
        active, scroll
    )

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(page.top + 16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.back() }
                Text(
                    "  Dawns of India",
                    style = Type.of(22.0, 660, 1.2, -.03), color = Hue.Snow
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Every seven mornings a new place opens.",
                style = Type.Note, color = Hue.Snow70
            )
            Spacer(Modifier.height(16.dp))

            Dawn.entries.forEach { dawn ->
                val unlocked = streak >= dawn.morningsNeeded
                val selected = current == dawn
                DawnCard(dawn, unlocked, selected, streak) {
                    if (unlocked) {
                        AlarmStore.setDawn(dawn)
                        activeDawn = dawn
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            Spacer(Modifier.height(80.dp + page.bottom))
        }
        TopFade({ scene.ground }, scroll)
        BottomFade({ scene.ground })
    }
}

@Composable
private fun DawnCard(dawn: Dawn, unlocked: Boolean, selected: Boolean, streak: Int, onTap: () -> Unit) {
    val context = LocalContext.current
    val skyRes = dawn.phases[4].sky
    val sky = remember(skyRes) {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        BitmapFactory.decodeResource(context.resources, skyRes, opts)?.asImageBitmap()
    }
    val borderColor = if (selected) Hue.Sun else Color.Transparent
    val alpha = if (unlocked) 1f else .45f

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Hue.Sheet)
            .then(if (unlocked) Modifier.tap { onTap() } else Modifier)
    ) {
        Box(
            Modifier.fillMaxWidth().height(120.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        ) {
            if (sky != null) {
                Canvas(Modifier.fillMaxSize()) {
                    drawImage(
                        sky, IntOffset.Zero, IntSize(sky.width, sky.height),
                        IntOffset(0, 0), IntSize(size.width.roundToInt(), size.height.roundToInt()),
                        alpha = alpha, filterQuality = FilterQuality.Low
                    )
                }
            }
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Hue.Sheet),
                        startY = 60f, endY = 300f
                    )
                )
            )
        }

        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    dawn.title,
                    style = Type.of(18.0, 640, 1.2, -.02),
                    color = if (unlocked) Hue.Snow else Hue.Snow50
                )
                if (selected) {
                    Box(
                        Modifier.size(28.dp)
                            .background(Hue.Sun, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("\u2713", style = Type.of(16.0, 700, 1.0), color = Hue.OnSun)
                    }
                } else if (!unlocked) {
                    val left = dawn.morningsNeeded - streak
                    Text(
                        "$left more ${if (left == 1) "morning" else "mornings"}",
                        style = Type.Note, color = Hue.Snow30
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                dawn.subtitle,
                style = Type.Note,
                color = if (unlocked) Hue.Snow70 else Hue.Snow30
            )
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/mornings/MorningsPage.kt`

```kotlin
package com.amrit.jaago.ui.mornings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.Place
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.Morning
import com.amrit.jaago.ui.Rhythm
import com.amrit.jaago.ui.WakeStats
import com.amrit.jaago.ui.home.MainTabs
import com.amrit.jaago.ui.kit.BottomFade
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.inkColour
import java.util.Calendar

/** The colours of the sky around sunrise: minutes from sunrise, top, bottom. */
private class Tone(val at: Int, val top: Color, val foot: Color)

private val TONES = listOf(
    Tone(-48, Color(0xFF0D2036), Color(0xFF2A4A62)),
    Tone(-34, Color(0xFF16324E), Color(0xFFB4604A)),
    Tone(-26, Color(0xFF2C5F80), Color(0xFFF29468)),
    Tone(-10, Color(0xFF4F86A3), Color(0xFFFFB06E)),
    Tone(0, Color(0xFF7FB0C8), Color(0xFFFFD08C)),
    Tone(17, Color(0xFF93C4DD), Color(0xFFFBE6C2)),
    Tone(47, Color(0xFF7FB9DC), Color(0xFFCFE6F0))
)

/** The sky somebody saw who got up [minutes] after (or before, below 0) sunrise. */
internal fun skyOf(minutes: Int): Pair<Color, Color> {
    if (minutes <= TONES.first().at) return TONES.first().let { it.top to it.foot }
    if (minutes >= TONES.last().at) return TONES.last().let { it.top to it.foot }
    val i = TONES.indexOfLast { it.at <= minutes }
    val a = TONES[i]
    val b = TONES[i + 1]
    val t = (minutes - a.at) / (b.at - a.at).toFloat()
    return lerp(a.top, b.top, t) to lerp(a.foot, b.foot, t)
}

/** Every morning you beat leaves the colour of its sky. */
@Composable
fun MorningsPage(app: AppState, scene: SceneState, active: Boolean) {
    val page = LocalPage.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val history by AlarmStore.history.collectAsState()
    val place by AlarmStore.place.collectAsState()
    val streak = remember(history, now) { WakeStats.streak(history, now) }
    val best = remember(history) { WakeStats.bestStreak(history) }
    val rhythm = remember(history) { WakeStats.rhythm(history) }
    val scroll = rememberScrollState()
    val photo = remember(now) { AlarmScheduler.nextUp(now)?.first?.photo }
    // One digit stretched over the whole space would read as a letter.
    val wide = if (streak < 10) 104f else if (streak < 100) 150f else 182f
    scene.Show(
        Stage(Light.at(Say.minuteOf(now), SunTimes.at(now, place)), "$streak", Look.Mornings.copy(width = wide), kind = "streak", photo = photo),
        active, scroll
    )
    val ink by animateColorAsState(scene.inkColour(), label = "ink")
    var back by remember { mutableIntStateOf(0) }
    var chosen by remember { mutableStateOf<Pair<Long, Morning>?>(null) }

    val month = Say.calendar(now).let { it.get(Calendar.YEAR) * 12 + it.get(Calendar.MONTH) }
    val shown = remember(back, month) {
        Say.calendar(now).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            add(Calendar.MONTH, -back)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 24.dp)) {
            Box(Modifier.fillMaxWidth().height(306.dp)) {
                Column(Modifier.padding(start = (wide + 8f).dp, top = 104.dp).graphicsLayer {
                    alpha = 1f - (scroll.value / 90.dp.toPx()).coerceIn(0f, 1f)
                }) {
                    Text(
                        if (streak == 1) "morning\nin a row" else "mornings\nin a row",
                        style = Type.of(22.0, 660, 1.16, -.03), color = ink
                    )
                    if (best > streak) {
                        Spacer(Modifier.height(5.dp))
                        Text("Your best: $best", style = Type.Note, color = ink.copy(alpha = .74f))
                    }
                }
            }
            MonthHead(shown.timeInMillis, now, place, is24, onBack = { back++ }, onForward = if (back > 0) ({ back-- }) else null)
            Spacer(Modifier.height(4.dp))
            Month(shown, now, place, WakeStats.month(history, shown.get(Calendar.YEAR), shown.get(Calendar.MONTH))) { at, m -> chosen = at to m }
            Spacer(Modifier.height(20.dp))
            if (rhythm != null) {
                Text(
                    "You get up within ${rhythm.within} ${if (rhythm.within == 1) "minute" else "minutes"} of ${Say.clock(rhythm.usual, is24)}",
                    style = Type.of(15.5, 600, 1.25), color = Hue.Snow
                )
                Spacer(Modifier.height(12.dp))
                Dots(rhythm, SunTimes.at(now, place).sunrise, is24)
            } else {
                Text(
                    if (history.isEmpty()) "Beat an alarm, and its day takes the colour of the sky you got up to."
                    else "After three mornings you will see your rhythm here.",
                    style = Type.Note, color = Hue.Snow70
                )
            }
            Spacer(Modifier.height(24.dp))
            Row(
                Modifier.fillMaxWidth().tap { app.open(Screen.DAWNS) }.padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dawns of India", style = Type.of(16.0, 620, 1.2, -.02), color = Hue.Sun)
                Text("  \u203A", style = Type.of(18.0, 500, 1.0), color = Hue.Sun)
            }
            Spacer(Modifier.height(100.dp + page.bottom))
        }
        TopFade({ scene.ground }, scroll)
        BottomFade({ scene.ground })
        Box(Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = page.bottom)) { MainTabs(app) }

        Sheet(chosen, title = { Say.date(it.first) }, onClose = { chosen = null }) { (_, morning) ->
            morning.events.forEach { e ->
                val took = Say.took(e.secondsToGetUp)
                OptionRow(
                    if (e.woke) R.drawable.ic_light_mode_fill else if (e.missed) R.drawable.ic_close else R.drawable.ic_snooze,
                    if (e.woke) "Up at ${Say.full(e.upMillis, is24)}" else e.outcome,
                    listOfNotNull(
                        e.label.takeIf { it.isNotBlank() },
                        "rang at ${Say.full(e.firstRingMillis, is24)}",
                        if (e.woke) "$took to get up" else null
                    ).joinToString(", "),
                    tint = if (e.woke) Hue.Sun else if (e.missed) Hue.Rose else Hue.Snow70
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MonthHead(month: Long, now: Long, place: Place, is24: Boolean, onBack: () -> Unit, onForward: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            Say.month(month) + if (Say.year(month) != Say.year(now)) " " + Say.year(month) else "",
            style = Type.Section, color = Hue.Snow
        )
        IconButton(R.drawable.ic_chevron_right, "Earlier month", Hue.Snow70, 24.dp, Modifier.rotate(180f), onBack)
        if (onForward != null) IconButton(R.drawable.ic_chevron_right, "Later month", Hue.Snow70, 24.dp, onClick = onForward)
        Spacer(Modifier.weight(1f))
        // What the colours mean, with real times for this city
        val rise = remember(month, place) { SunTimes.at(month + 14 * 86_400_000L, place).sunrise }
        Text(Say.clock(rise - 48, is24), style = Type.Label, color = Hue.Snow70)
        Canvas(Modifier.padding(horizontal = 7.dp).size(74.dp, 10.dp)) {
            val stops = TONES.map { ((it.at + 48) / 95f) to it.foot }.toTypedArray()
            drawRoundRect(Brush.horizontalGradient(*stops), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))
        }
        Text(Say.clock(rise + 47, is24), style = Type.Label, color = Hue.Snow70)
    }
}

@Composable
private fun Month(first: Calendar, now: Long, place: Place, mornings: Map<Int, Morning>, onDay: (Long, Morning) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Alarm.DISPLAY_ORDER.forEach {
            Text(
                Alarm.letterDayName(it), Modifier.weight(1f).clearAndSetSemantics { },
                style = Type.of(13.0, 560, 1.4, align = TextAlign.Center), color = Hue.Snow50
            )
        }
    }
    Spacer(Modifier.height(5.dp))
    val lead = first.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    val length = first.getActualMaximum(Calendar.DAY_OF_MONTH)
    val today = Say.calendar(now).let {
        if (it.get(Calendar.YEAR) == first.get(Calendar.YEAR) && it.get(Calendar.MONTH) == first.get(Calendar.MONTH)) it.get(Calendar.DAY_OF_MONTH) else 0
    }
    val weeks = (lead + length + 6) / 7
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        for (week in 0 until weeks) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            for (column in 0 until 7) {
                val day = week * 7 + column - lead + 1
                if (day !in 1..length) Spacer(Modifier.weight(1f)) else {
                    val at = first.timeInMillis + (day - 1) * 86_400_000L
                    Day(day, day == today, mornings[day], at, place, Modifier.weight(1f)) { mornings[day]?.let { onDay(at, it) } }
                }
            }
        }
    }
}

@Composable
private fun Day(day: Int, today: Boolean, morning: Morning?, at: Long, place: Place, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val up = morning?.up
    val after = if (up == null) null else up - remember(at, place) { SunTimes.at(at, place).sunrise }
    val sky = after?.let { skyOf(it) }
    val words = Say.date(at) + when {
        up != null -> ", up at ${Say.full(up, false)}"
        morning?.missed == true -> ", missed"
        else -> ""
    }
    Box(
        modifier.height(33.dp)
            .then(if (morning != null) Modifier.tap("Open", dip = .92f, onClick = onClick) else Modifier)
            .semantics { contentDescription = words }
            // Today wears a ring of sun, with a little ground between.
            .then(if (today) Modifier.border(2.5.dp, Hue.Sun, shape).padding(4.dp) else Modifier)
            .then(
                when {
                    sky != null -> Modifier.background(Brush.verticalGradient(listOf(sky.first, sky.second)), if (today) RoundedCornerShape(8.dp) else shape)
                    morning?.missed == true -> Modifier.border(1.5.dp, Hue.Snow30, shape)
                    today -> Modifier
                    else -> Modifier.background(Color(0xFF14262F), shape)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "$day", Modifier.clearAndSetSemantics { },
            style = Type.of(if (today) 13.0 else 14.0, 620, 1.0, align = TextAlign.Center),
            color = when {
                after != null -> if (after > 12) Color(0xFF143650) else Color(0xFFFFF8EA)
                morning?.missed == true -> Hue.Snow.copy(alpha = .62f)
                today -> Hue.Snow
                else -> Hue.Snow.copy(alpha = .40f)
            },
            maxLines = 1, softWrap = false
        )
    }
}

/** The last mornings as dots under the line of the usual alarm. Lower is later. */
@Composable
private fun Dots(rhythm: Rhythm, sunrise: Int, is24: Boolean) {
    val measurer = rememberTextMeasurer()
    val withSun = sunrise - rhythm.usual in 8..100
    val words = "Your last ${rhythm.recent.size} mornings: " + rhythm.recent.joinToString(", ") { Say.full(it, is24) }
    Canvas(Modifier.fillMaxWidth().height(74.dp).semantics { contentDescription = words }) {
        val u = 1.dp.toPx()
        val right = size.width - 58 * u
        val low = minOf(rhythm.usual, rhythm.recent.min())
        val high = maxOf(rhythm.recent.max(), if (withSun) sunrise else 0, low + 20)
        fun y(minute: Int) = 9 * u + (minute - low) / (high - low).toFloat() * (size.height - 24 * u)

        drawLine(Hue.Snow30, Offset(0f, y(rhythm.usual)), Offset(right, y(rhythm.usual)), 1.5f * u, StrokeCap.Round)
        side(measurer, Say.clock(rhythm.usual, is24), right + 8 * u, y(rhythm.usual), Hue.Snow70)
        if (withSun) {
            drawLine(
                Hue.SunSoft.copy(alpha = .6f), Offset(0f, y(sunrise)), Offset(right, y(sunrise)), 1.5f * u,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4 * u, 4 * u))
            )
            side(measurer, "Sun ${Say.clock(sunrise, is24)}", right + 8 * u, y(sunrise), Hue.SunSoft)
        }
        val n = rhythm.recent.size
        val step = (right - 12 * u) / (n - 1).coerceAtLeast(1)
        rhythm.recent.forEachIndexed { i, minute ->
            val c = Offset(6 * u + i * step, y(minute))
            drawCircle(Hue.Ground, 6 * u, c)
            drawCircle(Hue.Sun, 4.2f * u, c)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.side(m: TextMeasurer, text: String, x: Float, y: Float, color: Color) {
    val laid = m.measure(text, Type.of(12.5, 560, 1.2), maxLines = 1, softWrap = false)
    drawText(laid, color, Offset(x, y - laid.size.height / 2f))
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ready/ReadyPage.kt`

```kotlin
package com.amrit.jaago.ui.ready

import android.Manifest
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.check.Check
import com.amrit.jaago.check.Fix
import com.amrit.jaago.check.ReadyCheck
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.BottomFade
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Will it ring tomorrow? Everything that could stop it, looked at one by one. */
@Composable
fun ReadyPage(app: AppState, scene: SceneState, active: Boolean) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val page = LocalPage.current
    val notices = LocalNotices.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val alarms by AlarmStore.alarms.collectAsState()
    val place by AlarmStore.place.collectAsState()
    val next = remember(alarms, now) { AlarmScheduler.nextUp(now) }
    val scroll = rememberScrollState()
    scene.Show(Stage(Light.at(Say.minuteOf(now), SunTimes.at(now, place)), scene.digits, Look.Ready), active, scroll)

    var checks by remember {
        mutableStateOf(next?.let { (a, at) -> runCatching { ReadyCheck.run(context, a, at, Now.millis()) }.getOrNull() }.orEmpty())
    }
    LaunchedEffect(next) {
        val (alarm, at) = next ?: return@LaunchedEffect
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                checks = withContext(Dispatchers.Default) {
                    runCatching { ReadyCheck.run(context, alarm, at, Now.millis()) }.getOrNull()
                } ?: checks
                delay(2000)
            }
        }
    }
    val wrong = checks.count { !it.ok }
    // Refused twice, Android does not ask again. Its settings are the only way then.
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) Perms.openAppDetails(context)
    }

    fun fix(check: Check) {
        when (check.fix) {
            Fix.LOCK_SCREEN, Fix.AUTO_START -> app.open(Screen.SETUP)
            Fix.EXACT -> Perms.openExact(context)
            Fix.VOLUME, Fix.PICTURE -> next?.first?.let { app.edit(it, false) }
            Fix.CAMERA -> camera.launch(Manifest.permission.CAMERA)
            Fix.DO_NOT_DISTURB -> openDoNotDisturb(context)
            Fix.NONE -> Unit
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(92.dp + page.top))
            val good = wrong == 0 && next != null
            Box(
                Modifier.size(58.dp).background(if (next == null) Hue.Raised else if (good) Hue.Leaf else Hue.Rose, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Sym(
                    if (next == null) R.drawable.ic_bedtime_fill else if (good) R.drawable.ic_check else R.drawable.ic_error_fill,
                    34.dp, if (next == null) Hue.Snow else if (good) Hue.OnLeaf else Hue.OnRose
                )
            }
            Spacer(Modifier.height(15.dp))
            val time = next?.let { Say.clock(it.second, is24) }
            Text(
                when {
                    time == null -> "No alarm is on"
                    good -> "Ready for $time"
                    else -> "Not ready for $time"
                },
                style = Type.of(33.0, 660, 1.1, -.03), color = Hue.Snow
            )
            Spacer(Modifier.height(4.dp))
            Text(
                when {
                    next == null -> "Switch one on, and it is checked every night."
                    !good -> if (wrong == 1) "One thing to fix. Tap it." else "$wrong things to fix. Tap them."
                    AlarmStore.nightCheck -> "Checked every night when you plug in"
                    else -> "The night check is switched off in Settings"
                },
                style = Type.Note, color = Hue.Snow70
            )
            Spacer(Modifier.height(22.dp))
            checks.forEach { CheckRow(it) { fix(it) } }
            Spacer(Modifier.height(112.dp + page.bottom))
        }
        TopFade({ scene.ground }, scroll, buttons = true, after = 4.dp)
        Box(Modifier.padding(start = 14.dp, top = 40.dp + page.top)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.back() }
        }
        BottomFade({ scene.ground })
        BigButton(
            "Ring a 10-second test",
            Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = page.bottom),
            R.drawable.ic_play_arrow_fill, Tint.QUIET
        ) { shortTest(context, next?.first); notices.show("Lock your phone now. It rings in 6 seconds.", R.drawable.ic_lock_fill) }
    }
}

fun shortTest(context: Context, like: Alarm?) {
    AlarmScheduler.scheduleShortTest(context, like ?: AlarmStore.template(), delayMs = 6_000L)
}

private fun openDoNotDisturb(context: Context) {
    for (action in listOf("android.settings.ZEN_MODE_SETTINGS", Settings.ACTION_SOUND_SETTINGS, Settings.ACTION_SETTINGS)) {
        val opened = runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
        if (opened) return
    }
}

@Composable
private fun CheckRow(check: Check, onFix: () -> Unit) {
    val canFix = !check.ok && check.fix != Fix.NONE
    Row(
        Modifier.fillMaxWidth().heightIn(min = 57.dp)
            .then(if (canFix) Modifier.tap("Fix ${check.title}", dip = .985f, onClick = onFix) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val c = if (check.ok) Hue.Leaf else Hue.Rose
        Box(Modifier.size(36.dp).background(c.copy(alpha = .16f), CircleShape), contentAlignment = Alignment.Center) {
            Sym(check.icon, 20.dp, c)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f).padding(vertical = 5.dp)) {
            Text(check.title, style = Type.of(16.5, 600, 1.22, -.01), color = Hue.Snow)
            Text(check.detail, style = Type.of(14.0, 480, 1.25), color = if (check.ok) Hue.Snow50 else Hue.Rose)
        }
        Spacer(Modifier.width(10.dp))
        when {
            check.ok -> Sym(R.drawable.ic_check, 22.dp, Hue.Leaf, "Good")
            canFix -> Box(
                Modifier.height(36.dp).background(Hue.Rose, RoundedCornerShape(18.dp)).padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) { Text("Fix", style = Type.of(14.5, 680, 1.2), color = Hue.OnRose) }
            else -> Sym(R.drawable.ic_error_fill, 22.dp, Hue.Rose, "Needs you")
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ready/SetupPage.kt`

```kotlin
package com.amrit.jaago.ui.ready

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.PermState
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.BottomFade
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.rememberPermState
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage

/** One thing the phone has to allow. */
private class Need(
    val icon: Int,
    val title: String,
    val why: String,
    val done: Boolean,
    /** What the big button says when this is next. */
    val button: String,
    val act: () -> Unit
)

/**
 * Android hides alarms of apps until it is told not to. One button walks through
 * everything that is missing; each step ticks itself off when you come back.
 */
@Composable
fun SetupPage(app: AppState, scene: SceneState, active: Boolean, pretend: PermState? = null) {
    val context = LocalContext.current
    val page = LocalPage.current
    val real = rememberPermState()
    val state = pretend ?: real
    val now by rememberNow()
    val place by AlarmStore.place.collectAsState()
    val scroll = rememberScrollState()
    scene.Show(Stage(Light.at(Say.minuteOf(now), SunTimes.at(now, place)), scene.digits, Look.Ready), active, scroll)

    var denied by remember { mutableStateOf(false) }
    var maker by remember { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) Perms.openNotificationSettings(context)
    }
    val oem = Perms.oem()

    val needs = listOfNotNull(
        Need(R.drawable.ic_notifications_active_fill, "Notifications", "So Android cannot hide it.", state.notifications, "Allow notifications") {
            if (Build.VERSION.SDK_INT >= 33) ask.launch(Manifest.permission.POST_NOTIFICATIONS) else Perms.openNotificationSettings(context)
        },
        Need(R.drawable.ic_mobile_fill, "Full screen", "Opens even when locked.", state.fullScreen, "Allow full screen") {
            Perms.openFullScreen(context)
        },
        Need(R.drawable.ic_alarm_on_fill, "Exact alarms", "Rings on the minute.", state.exact, "Allow exact alarms") {
            Perms.openExact(context)
        },
        Need(R.drawable.ic_bolt_fill, "Show over other apps", "Jumps in front of them.", state.overlay, "Allow showing over apps") {
            Perms.openOverlay(context)
        },
        Need(R.drawable.ic_battery_charging_full_fill, "Unrestricted battery", "Never put to sleep.", state.battery, "Allow full battery use") {
            Perms.openBattery(context)
        },
        oem?.let {
            Need(R.drawable.ic_restart_alt, "Auto-start", "${it.label} has its own switch.", state.oemConfirmed, "Open the switch") {
                maker = true
            }
        }
    )
    val next = needs.firstOrNull { !it.done }

    fun leave() {
        AlarmStore.welcomed = true
        app.back()
    }
    BackHandler(enabled = active) { leave() }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(112.dp + page.top))
            Text(
                if (next == null) "Nothing can hide it now" else "Let the alarm\nreach you",
                style = Type.of(33.0, 660, 1.1, -.03), color = Hue.Snow
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (next == null) "Your phone lets Arise through."
                else "Phones put apps to sleep to save battery. An alarm has to stay awake.",
                style = Type.Note, color = Hue.Snow70
            )
            Spacer(Modifier.height(20.dp))
            needs.forEach { need ->
                NeedRow(need, isNext = need === next)
                if (need.title == "Show over other apps" && !need.done && Build.VERSION.SDK_INT >= 33) Text(
                    "“App was denied access”? Tap here",
                    Modifier.tap("Show how to allow it") { denied = true }.padding(start = 50.dp, top = 2.dp, bottom = 12.dp),
                    style = Type.of(14.0, 600, 1.3), color = Hue.Sun
                )
            }
            Spacer(Modifier.height(112.dp + page.bottom))
        }
        TopFade({ scene.ground }, scroll, buttons = true, after = 20.dp)
        Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 20.dp, top = 40.dp + page.top), verticalAlignment = Alignment.CenterVertically) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { leave() }
        }
        BottomFade({ scene.ground })
        BigButton(
            next?.button ?: "Done",
            Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = page.bottom)
        ) { if (next == null) leave() else next.act() }

        Sheet(
            if (denied) Unit else null, title = { "Allow it once" },
            sub = { "Android blocks this switch for apps that do not come from the Play Store, until you say it is fine." },
            onClose = { denied = false }
        ) {
            listOf(
                "Tap the button below.",
                "Tap the three dots in the top corner.",
                "Choose “Allow restricted settings” and enter your PIN.",
                "Come back and allow showing over other apps."
            ).forEachIndexed { i, step ->
                Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(30.dp).background(Hue.High, CircleShape), contentAlignment = Alignment.Center) {
                        Text("${i + 1}", style = Type.of(15.0, 680, 1.0), color = Hue.Snow)
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(step, Modifier.weight(1f), style = Type.Body, color = Hue.Snow)
                }
            }
            Spacer(Modifier.height(16.dp))
            BigButton("Open the app’s page") { denied = false; Perms.openAppDetails(context) }
        }
        Sheet(
            if (maker) Unit else null, title = { "Your phone’s own switches" },
            sub = {
                "Turn on auto-start" + (if (Perms.hasOemPopupScreen()) ", showing on the lock screen and pop-ups in the background" else "") +
                    " for Arise. Android cannot tell us whether they are on, so tick it yourself."
            },
            onClose = { maker = false }
        ) {
            OptionRow(R.drawable.ic_restart_alt, "Open auto-start", onClick = { Perms.openOemAutostart(context) })
            if (Perms.hasOemPopupScreen()) OptionRow(R.drawable.ic_lock_fill, "Open lock screen and pop-ups", onClick = { Perms.openOemPopupPermissions(context) })
            Spacer(Modifier.height(16.dp))
            BigButton("I have turned them on") { AlarmStore.oemStepConfirmed = true; maker = false }
            Spacer(Modifier.height(10.dp))
            BigButton("Not yet", tint = Tint.SOFT) { maker = false }
        }
    }
}

@Composable
private fun NeedRow(need: Need, isNext: Boolean) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 62.dp)
            .then(if (!need.done) Modifier.tap(need.button, dip = .985f, onClick = need.act) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val c = if (need.done) Hue.Leaf else if (isNext) Hue.Sun else Hue.Snow70
        Box(Modifier.size(36.dp).background(c.copy(alpha = .16f), CircleShape), contentAlignment = Alignment.Center) {
            Sym(need.icon, 20.dp, c)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
            Text(need.title, style = Type.of(16.5, 600, 1.22, -.01), color = Hue.Snow)
            Text(need.why, style = Type.of(14.0, 480, 1.25), color = Hue.Snow50)
        }
        Spacer(Modifier.width(10.dp))
        if (need.done) Sym(R.drawable.ic_check, 22.dp, Hue.Leaf, "Allowed")
        else Box(
            Modifier.height(36.dp).background(if (isNext) Hue.Sun else Hue.Raised, RoundedCornerShape(18.dp)).padding(horizontal = 15.dp),
            contentAlignment = Alignment.Center
        ) { Text("Allow", style = Type.of(14.5, 680, 1.2), color = if (isNext) Hue.OnSun else Hue.Snow70) }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/FindStep.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalView
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.scan.Aim
import com.amrit.jaago.ui.scan.ScanMood
import com.amrit.jaago.ui.scan.SquareLens
import com.amrit.jaago.ui.scan.rememberCameraLeave
import com.amrit.jaago.ui.scan.thingEye
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.vision.Doubt
import com.amrit.jaago.vision.Sight
import kotlinx.coroutines.delay

/** Seconds of looking before another thing may be named instead. */
private const val NOT_HERE = 20

/** The app names something, you find it, the camera has to agree. */
@Composable
internal fun FindStep(
    spec: ChallengeSpec.FindIt,
    s: RingSession,
    loud: Boolean,
    onTouch: () -> Unit,
    onSolved: () -> Unit
) {
    val view = LocalView.current
    val still = LocalStill.current
    val luck = LocalLuck.current
    val leave = rememberCameraLeave()
    val pretend = LocalPretend.current
    val doing = remember { s.doing.apply { nameThings(spec, luck) } }
    val item = doing.things.getOrNull(doing.counted)
    val wanted by rememberUpdatedState(item)
    var sight by remember(item) { mutableStateOf<Sight?>(pretend.sight) }
    var found by remember(item) { mutableStateOf(pretend.found) }
    var looked by remember(item) { mutableIntStateOf(0) }
    var broken by remember { mutableStateOf(false) }
    val doubt = remember(item) { item?.let { Doubt(it.sure) } }

    LaunchedEffect(item) { while (!still) { delay(1000); doing.searched++; looked++ } }
    LaunchedEffect(found) {
        if (!found || still) return@LaunchedEffect
        onTouch()
        Buzz.yes(view)
        delay(1000)
        doing.progress = (doing.counted + 1) / doing.things.size.toFloat()
        if (doing.counted + 1 >= doing.things.size) onSolved() else doing.counted++
    }

    // A box appears as soon as it could be the thing, and turns green when it is.
    val seen = sight?.takeIf { item != null && (found || it.sure >= item.sure * .8f) }
    SquareLens(
        title = if (found) "That’s it" else "Find ${item?.ask ?: "it"}",
        sub = when {
            found -> if (doing.counted + 1 < doing.things.size) "One more." else "Good. You are on your feet."
            loud -> "Loud again. It stops when you find it."
            seen != null -> "Hold it there."
            doing.things.size > 1 -> "Number ${doing.counted + 1} of ${doing.things.size}. Show it to the camera."
            else -> "Get up and show it to the camera."
        },
        mood = if (found) ScanMood.FOUND else ScanMood.LOOKING,
        aim = Aim.Mark(seen?.let { Rect(it.left, it.top, it.right, it.bottom) }),
        why = "to see what you found",
        alert = loud && !found,
        eye = { c ->
            thingEye(c, { wanted }, seen = { now ->
                // A picture of the last thing can still arrive when the next has been named.
                if (now.item == wanted && !found) {
                    sight = now
                    if (doubt?.settles(now.sure, now.area) == true) found = true
                }
            }, failed = { broken = true })
        },
        onFailure = { broken = true },
        leave = leave
    ) {
        if (found) return@SquareLens
        val other = remember(item) { doing.canNameAnother(spec) }
        if (!broken && leave.granted && other && looked >= NOT_HERE && doing.searched < SEARCH_SECONDS) {
            QuietLink("Not at home? Name another thing") { onTouch(); doing.nameAnother(spec, luck) }
        } else WayOut(s, doing, open = broken || !leave.granted, "Can’t find it?", onTouch)
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/LightStep.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import com.amrit.jaago.R
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** A car passing the window is not a lamp: it has to stay bright for this long. */
private const val STEADY_MS = 800L

/** Reach the switch. The phone feels the room get brighter and fills a sun with it. */
@Composable
internal fun LightStep(
    spec: ChallengeSpec.Light, s: RingSession, loud: Boolean, real: Boolean, onTouch: () -> Unit, onSolved: () -> Unit
) {
    val view = LocalView.current
    val still = LocalStill.current
    val senses = rememberSenses()
    val doing = remember { s.doing }
    val lux = s.lux ?: 0f
    var done by remember { mutableStateOf(false) }
    // It has not been dark for a moment since the alarm began, so there is no switch to reach.
    val bright = !done && s.lux != null && s.darkest >= spec.lux
    val enough = !bright && lux >= spec.lux
    val share = if (done) 1f else if (bright) 0f else (lux / spec.lux).coerceIn(0f, 1f)

    LaunchedEffect(share) { doing.progress = share }
    LaunchedEffect(enough) { if (enough) { delay(STEADY_MS); done = true } }
    LaunchedEffect(done) { if (done) { onTouch(); Buzz.yes(view); if (!still) { delay(1100); onSolved() } } }
    LaunchedEffect(bright) { if (bright && real && !still) { delay(3200); s.swap(s.moveInstead(senses)) } }

    // The lamp is on, but too weak from here.
    val weak = !done && !bright && !enough && lux >= spec.lux * .5f
    var nearer by remember { mutableStateOf(false) }
    LaunchedEffect(weak) { if (weak) delay(2000); nearer = weak }

    val instead = s.moveInstead(senses) is ChallengeSpec.Squats
    GaugePage(
        share = share,
        big = minOf(lux.roundToInt(), if (bright) 999 else spec.lux).toString(),
        small = if (bright) "lux" else "of ${spec.lux} lux",
        done = done,
        title = if (done) "The light is on" else if (bright) "It is bright already" else "Switch on the light",
        sub = when {
            done -> "Good. You are out of bed."
            bright && !real -> "To try it, switch the light off\nand then on again."
            bright -> if (instead) "Then get up another way: 20 squats." else "Then solve something instead."
            nearer -> "Nearly. Hold the phone\ncloser to the lamp."
            loud -> "Loud again. It stops\nwhen the room is bright."
            else -> "Reach the switch and let the phone see it.\nThe sun fills as the room brightens."
        },
        alert = loud && !done && !bright
    ) {
        if (!done && !bright) FootBar(R.drawable.ic_bolt_fill, if (instead) "Power cut? Do 20 squats" else "Power cut? Solve maths") {
            onTouch()
            s.swap(s.moveInstead(senses))
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/MathsStep.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.challenge.MathChallenge
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.NumberPad
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.Numerals
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private enum class Mood { ASKING, RIGHT, WRONG }

/** "47 x 8 - 129" with the signs a printed sum has. */
fun pretty(sum: String): String = sum.replace(" x ", " × ").replace(" - ", " − ").replace(" / ", " ÷ ")

private fun another(spec: ChallengeSpec.Maths, last: MathChallenge.Question?, luck: Random): MathChallenge.Question {
    repeat(8) { MathChallenge.generate(spec.difficulty, luck).let { if (it != last) return it } }
    return MathChallenge.generate(spec.difficulty, luck)
}

/**
 * One sum after another. A wrong answer costs three seconds and brings a new sum,
 * so that thinking is faster than guessing. [onTop] tells where the text begins,
 * in units, so that the mountains can make room.
 */
@Composable
internal fun MathsStep(
    spec: ChallengeSpec.Maths,
    loud: Boolean,
    onTouch: () -> Unit,
    onTop: (Float) -> Unit,
    onSolved: () -> Unit
) {
    val page = LocalPage.current
    val view = LocalView.current
    val luck = LocalLuck.current
    val unit = LocalDensity.current.density
    var number by remember { mutableIntStateOf(1) }
    var question by remember { mutableStateOf(another(spec, null, luck)) }
    val pretend = LocalPretend.current.typed.orEmpty()
    var typed by remember { mutableStateOf(pretend) }
    var mood by remember { mutableStateOf(Mood.ASKING) }
    var wait by remember { mutableIntStateOf(0) }
    val shake = remember { Animatable(1f) }

    LaunchedEffect(mood) {
        when (mood) {
            Mood.ASKING -> Unit
            Mood.RIGHT -> {
                Buzz.yes(view)
                delay(460)
                if (number >= spec.count) onSolved() else {
                    number++
                    question = another(spec, question, luck)
                    typed = ""
                    mood = Mood.ASKING
                }
            }
            Mood.WRONG -> {
                Buzz.no(view)
                shake.snapTo(0f)
                wait = 3
                shake.animateTo(1f, tween(420, easing = LinearEasing))
                delay(580)
                wait = 2
                delay(1000)
                wait = 1
                delay(1000)
                question = another(spec, question, luck)
                typed = ""
                mood = Mood.ASKING
            }
        }
    }

    val pad = if (page.height < 700.dp) 208.dp else 248.dp
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(bottom = page.bottom + 2.dp + pad)
                .onSizeChanged { onTop(page.height.value - (page.bottom.value + 2f + pad.value) - it.height / unit) }
        ) {
            StepHead(
                left = when {
                    mood == Mood.WRONG -> "Not right. A new one in $wait"
                    loud -> "Loud again. Go on and it gets quieter"
                    spec.count == 1 -> "One question"
                    else -> "Question $number of ${spec.count}"
                },
                right = spec.difficulty.title,
                alert = mood == Mood.WRONG || loud
            )
            Spacer(Modifier.height(12.dp))
            Box(Modifier.graphicsLayer {
                translationX = sin(shake.value * PI.toFloat() * 6) * (1f - shake.value) * 11.dp.toPx()
            }) { Sum(question.prompt) }
            Spacer(Modifier.height(8.dp))
            Answer(typed, mood)
            Spacer(Modifier.height(14.dp))
        }
        NumberPad(
            Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 2.dp),
            height = pad, enabled = mood == Mood.ASKING, canFinish = typed.isNotEmpty(),
            onDigit = { onTouch(); if (typed.length < 8) typed += it },
            onBack = { onTouch(); typed = typed.dropLast(1) },
            onClear = { onTouch(); typed = "" },
            onDone = {
                onTouch()
                if (mood == Mood.ASKING) mood = if (typed.toLongOrNull() == question.answer.toLong()) Mood.RIGHT else Mood.WRONG
            }
        )
    }
}

/** The line above a mission: how far you are, and how hard it is. */
@Composable
internal fun StepHead(left: String, right: String, alert: Boolean, modifier: Modifier = Modifier) {
    val ink by animateColorAsState(if (alert) Hue.Rose else Hue.Snow70, label = "head")
    Row(modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            left, Modifier.semantics { if (alert) liveRegion = LiveRegionMode.Assertive },
            style = Type.of(15.0, 560, 1.25), color = ink, maxLines = 1
        )
        Text(right, style = Type.of(15.0, 560, 1.25), color = Hue.Snow70, maxLines = 1)
    }
}

/** The question. A plain sum is set in the big numerals and fills the line. */
@Composable
private fun Sum(prompt: String) {
    val context = LocalContext.current
    val numerals = remember { Numerals(context.applicationContext) }
    val nice = pretty(prompt)
    val sum = nice.replace(" ", "")
    val ink = Hue.Snow
    if (sum.all { it in "0123456789+−×÷()" }) {
        Canvas(Modifier.padding(horizontal = 24.dp).fillMaxWidth().height(60.dp).semantics { contentDescription = nice }) {
            val u = 1.dp.toPx()
            // As wide as the line allows, and no wider than the letters like to be.
            val target = minOf(size.width - 14 * u, sum.length * 40 * u)
            drawIntoCanvas {
                numerals.draw(it.nativeCanvas, sum, 0f, 52 * u, 62 * u, target, 640, null, color = ink.toArgb())
            }
        }
    } else {
        val style = when {
            nice.length <= 13 -> Type.of(42.0, 660, 1.2, -.03)
            nice.length <= 24 -> Type.of(28.0, 650, 1.25)
            nice.length <= 44 -> Type.of(25.0, 640, 1.26)
            else -> Type.of(22.0, 630, 1.3)
        }
        Text(nice, Modifier.padding(horizontal = 24.dp), style = style, color = ink)
    }
}

@Composable
private fun Answer(typed: String, mood: Mood) {
    val still = LocalStill.current
    val ink by animateColorAsState(
        when (mood) { Mood.RIGHT -> Hue.Leaf; Mood.WRONG -> Hue.Rose; Mood.ASKING -> Hue.Sun }, label = "answer"
    )
    var blink by remember { mutableStateOf(true) }
    LaunchedEffect(typed) {
        blink = true
        while (!still) { delay(520); blink = !blink }
    }
    Row(
        Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 24.dp)
            .semantics { contentDescription = if (typed.isEmpty()) "No answer yet" else "Your answer: $typed" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(typed, style = Type.of(40.0, 640, 1.2, -.02), color = ink, maxLines = 1)
        if (mood == Mood.RIGHT) {
            val pop = remember { Animatable(if (still) 1f else .3f) }
            LaunchedEffect(Unit) { pop.animateTo(1f, spring(.45f, 700f)) }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }) { Sym(R.drawable.ic_check_circle_fill, 36.dp, Hue.Leaf, "Right") }
        } else {
            Spacer(Modifier.width(4.dp))
            Box(Modifier.size(3.dp, 36.dp).background(if (blink && mood == Mood.ASKING) Hue.Sun else Color.Transparent, RoundedCornerShape(2.dp)))
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/MemoryStep.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay

/** Where one round of the memory mission stands. */
internal enum class Recall { WATCH, REPEAT, RIGHT, WRONG }

/** Misses after which the pattern gets one tile smaller. It should wake you, not beat you. */
private const val MERCY = 3

/** Some tiles light up together and go dark again. Tap the same ones, in any order. */
@Composable
internal fun MemoryStep(
    spec: ChallengeSpec.Memory,
    loud: Boolean,
    onTouch: () -> Unit,
    onTop: (Float) -> Unit,
    onSolved: () -> Unit
) {
    val page = LocalPage.current
    val view = LocalView.current
    val luck = LocalLuck.current
    val still = LocalStill.current
    val unit = LocalDensity.current.density
    val side = spec.level.side
    val pretend = LocalPretend.current.recall
    var round by remember { mutableIntStateOf(0) }
    var turn by remember { mutableIntStateOf(0) }
    var misses by remember { mutableIntStateOf(0) }
    val lit = remember(turn) {
        val tiles = (spec.level.tiles + minOf(round, 2) - misses / MERCY).coerceAtLeast(2)
        (0 until side * side).shuffled(luck).take(tiles).toSet()
    }
    var found by remember(turn) { mutableStateOf(if (pretend == null || pretend == Recall.WATCH) emptySet() else lit.take(lit.size / 2).toSet()) }
    var wrong by remember(turn) { mutableStateOf(if (pretend == Recall.WRONG) (0 until side * side).first { it !in lit } else null) }
    var mood by remember(turn) { mutableStateOf(pretend ?: Recall.WATCH) }

    LaunchedEffect(turn, mood) {
        if (still) return@LaunchedEffect
        when (mood) {
            Recall.WATCH -> { delay(700L + 1500L + 280L * lit.size); mood = Recall.REPEAT }
            Recall.REPEAT -> Unit
            Recall.RIGHT -> {
                Buzz.yes(view)
                delay(700)
                if (round + 1 >= spec.count) onSolved() else { round++; turn++ }
            }
            Recall.WRONG -> { Buzz.no(view); misses++; delay(2000); turn++ }
        }
    }

    val board = minOf(320.dp, page.height * .4f)
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(bottom = page.bottom + 6.dp + board)
                .onSizeChanged { onTop(page.height.value - (page.bottom.value + 6f + board.value) - it.height / unit) }
        ) {
            StepHead(
                left = when {
                    loud -> "Loud again. Go on and it gets quieter"
                    spec.count == 1 -> "One round"
                    else -> "Round ${round + 1} of ${spec.count}"
                },
                right = spec.level.title, alert = loud
            )
            Spacer(Modifier.height(9.dp))
            Text(
                when (mood) {
                    Recall.WATCH -> "Look closely"
                    Recall.REPEAT -> (lit.size - found.size).let { if (it == lit.size) "Now tap those $it tiles" else if (it == 1) "One more" else "$it more" }
                    Recall.RIGHT -> "Right"
                    Recall.WRONG -> "Not that one. Look again"
                },
                Modifier.padding(horizontal = 24.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = Type.of(26.0, 650, 1.2), color = if (mood == Recall.WRONG) Hue.Rose else if (mood == Recall.RIGHT) Hue.Leaf else Hue.Snow
            )
            Spacer(Modifier.height(16.dp))
        }
        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = page.bottom + 6.dp).size(board),
            verticalArrangement = Arrangement.spacedBy(gap(side))
        ) {
            repeat(side) { row ->
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(gap(side))) {
                    repeat(side) { col ->
                        val i = row * side + col
                        val shows = when (mood) {
                            Recall.WATCH -> i in lit
                            Recall.WRONG -> i in lit
                            else -> i in found
                        }
                        Tile(
                            Modifier.weight(1f).fillMaxHeight(), i, shows, i == wrong,
                            glad = mood == Recall.RIGHT, faint = mood == Recall.WRONG && i !in found,
                            enabled = mood == Recall.REPEAT && i !in found, round = tileRound(side)
                        ) {
                            onTouch()
                            if (i in lit) {
                                found = found + i
                                if (found.size == lit.size) mood = Recall.RIGHT
                            } else {
                                wrong = i
                                mood = Recall.WRONG
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun gap(side: Int): Dp = if (side >= 5) 8.dp else 10.dp

private fun tileRound(side: Int): Dp = when (side) { 3 -> 26.dp; 4 -> 21.dp; else -> 17.dp }

@Composable
private fun Tile(
    modifier: Modifier, place: Int, lit: Boolean, wrong: Boolean, glad: Boolean, faint: Boolean, enabled: Boolean, round: Dp, onTap: () -> Unit
) {
    val colour by animateColorAsState(
        when {
            wrong -> Hue.Rose
            lit && glad -> Hue.Leaf
            lit && faint -> Hue.Sun.copy(alpha = .5f)
            lit -> Hue.Sun
            else -> Color(0xFF1B3644)
        }, tween(170), label = "tile"
    )
    // A lit tile stands out of the board a little.
    val size by animateFloatAsState(if (lit || wrong) 1f else .955f, spring(.5f, 500f), label = "size")
    Box(
        modifier.graphicsLayer { scaleX = size; scaleY = size }
            .semantics { contentDescription = "Tile ${place + 1}"; selected = lit }
            .then(if (enabled) Modifier.tap("Tap", dip = .92f, onClick = onTap) else Modifier)
            .background(colour, RoundedCornerShape(round))
    )
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/MissionStep.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalFocusManager
import com.amrit.jaago.body.Senses
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.sky.Light
import com.amrit.jaago.ui.kit.Page
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.Stage

/**
 * The screen of one mission, in a real morning or in a rehearsal. A rehearsal is not
 * [real]: it writes nothing down. [onTop] tells where the text of the mission begins,
 * so that the mountains can make room for it.
 */
@Composable
internal fun MissionStep(
    mission: ChallengeSpec,
    s: RingSession,
    loud: Boolean,
    real: Boolean,
    onTouch: () -> Unit,
    onTop: (Float) -> Unit,
    onSolved: () -> Unit
) {
    val focus = LocalFocusManager.current
    val typed = { focus.clearFocus(); onSolved() }
    val sums = { focus.clearFocus(); s.swap(ChallengeSpec.Maths(MathDifficulty.HARD, 4)) }
    when (mission) {
        is ChallengeSpec.Light -> LightStep(mission, s, loud, real, onTouch, onSolved)
        is ChallengeSpec.Barcode -> ScanStep(mission, s, loud, onTouch, onSolved)
        is ChallengeSpec.PhotoSpot -> SpotStep(mission, s, loud, onTouch, onSolved)
        is ChallengeSpec.Maths -> MathsStep(mission, loud, onTouch, onTop, onSolved)
        is ChallengeSpec.Typing -> TypeStep(mission, s.alarm.strictTyping, loud, onTouch, sums, typed)
        is ChallengeSpec.Quiz -> QuizStep(mission, loud, learn = real, onTouch, onTop, onSolved)
        is ChallengeSpec.Memory -> MemoryStep(mission, loud, onTouch, onTop, onSolved)
        is ChallengeSpec.Targets -> TargetsStep(mission, loud, keep = real, onTouch, sums, typed)
        is ChallengeSpec.Steps, is ChallengeSpec.Shake, is ChallengeSpec.Squats -> MoveStep(mission, s, loud, onTouch, onSolved)
        is ChallengeSpec.FindIt -> FindStep(mission, s, loud, onTouch, onSolved)
    }
}

/** The whole screen is the camera. */
internal val ChallengeSpec?.fillsScreen: Boolean get() = this is ChallengeSpec.Barcode

/** Somebody has to get up and walk for it, so it may take a while before anything happens. */
internal val ChallengeSpec?.needsWalking: Boolean
    get() = this != null && (usesCamera || usesMotion || this is ChallengeSpec.Light)

/** The room's light is read from the first ring on, so that the mission knows how dark it was. */
@Composable
internal fun WatchLight(s: RingSession?, senses: Senses) {
    val wanted = s != null && (s.phase == Phase.LANDING || s.phase == Phase.MISSIONS) && s.missions.any { it is ChallengeSpec.Light }
    LaunchedEffect(s, senses, wanted) { if (wanted) senses.light().collect { s?.seeLight(it) } }
}

/** The landscape behind the current mission. [top] is where its text begins, in units. */
internal fun missionStage(s: RingSession, page: Page, clock: String, top: Float): Stage {
    val h = page.height.value
    val size = s.missions.size.coerceAtLeast(1).toFloat()
    val light = Light.CIVIL + s.step / size
    // The trail stands lower below a tall status bar, and the time needs to follow it.
    fun Look.below(): Look = copy(this.top + page.top.value * .5f)
    return when (s.mission) {
        // Above the keyboard of a short phone there is no room left for the time.
        is ChallengeSpec.Typing ->
            Stage(light, clock, Look.Typing.lifted(300f - typingTop(h)).let { if (h < 700f) it.copy(risen = 0f) else it }.below(), photo = s.photo)
        // The sky grows brighter with everything that is felt.
        is ChallengeSpec.Light, is ChallengeSpec.Steps, is ChallengeSpec.Shake, is ChallengeSpec.Squats -> {
            val from = if (s.step == 0) Light.FIRST else light
            val to = Light.CIVIL + (s.step + 1) / size
            Stage(from + (to - from) * s.doing.progress, clock, Look.Sun.lifted((800f - h) * .6f), photo = s.photo)
        }
        is ChallengeSpec.PhotoSpot, is ChallengeSpec.FindIt, is ChallengeSpec.Targets -> Stage(light, clock, Look.Dim, photo = s.photo)
        else -> Stage(light, clock, Look.Mission.lifted((362f - top).coerceIn(-80f, 190f)).below(), photo = s.photo)
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/MoveStep.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import com.amrit.jaago.R
import com.amrit.jaago.body.Counter
import com.amrit.jaago.body.ShakeCounter
import com.amrit.jaago.body.SquatCounter
import com.amrit.jaago.body.StepCounter
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay

/** Seconds without anything to count before another mission is offered. */
private const val NOTHING_FELT = 25

/** Steps, shakes or squats. The phone counts each one by the push it feels. */
@Composable
internal fun MoveStep(spec: ChallengeSpec, s: RingSession, loud: Boolean, onTouch: () -> Unit, onSolved: () -> Unit) {
    val view = LocalView.current
    val still = LocalStill.current
    val senses = rememberSenses()
    val doing = remember { s.doing }
    val goal = when (spec) {
        is ChallengeSpec.Steps -> spec.count
        is ChallengeSpec.Shake -> spec.count
        is ChallengeSpec.Squats -> spec.count
        else -> 1
    }
    val counter: Counter = remember {
        when (spec) {
            is ChallengeSpec.Steps -> StepCounter()
            is ChallengeSpec.Shake -> ShakeCounter()
            else -> SquatCounter()
        }
    }
    var waited by remember { mutableIntStateOf(0) }
    val done = doing.counted >= goal

    LaunchedEffect(Unit) {
        senses.motion().collect {
            val more = counter.feel(it)
            if (more > 0 && doing.counted < goal) {
                doing.counted = minOf(goal, doing.counted + more)
                doing.progress = doing.counted / goal.toFloat()
                waited = 0
                onTouch()
                // A knock for every squat and step, so nobody has to look at the screen.
                if (spec !is ChallengeSpec.Shake) Buzz.tick(view)
            }
        }
    }
    LaunchedEffect(Unit) { while (!still) { delay(1000); waited++ } }
    LaunchedEffect(done) { if (done && !still) { Buzz.yes(view); delay(1100); onSolved() } }

    GaugePage(
        share = doing.counted / goal.toFloat(),
        big = doing.counted.toString(),
        small = "of $goal " + when (spec) {
            is ChallengeSpec.Steps -> "steps"
            is ChallengeSpec.Shake -> "shakes"
            else -> "squats"
        },
        done = done,
        title = when {
            done -> "You are up"
            spec is ChallengeSpec.Steps -> "Walk $goal steps"
            spec is ChallengeSpec.Shake -> "Shake the phone"
            else -> "Do $goal squats"
        },
        sub = when {
            done -> "That is what this was for."
            loud -> "Loud again. Go on and it gets quieter."
            spec is ChallengeSpec.Steps -> "Take the phone with you.\nIt begins to count at the fourth step."
            spec is ChallengeSpec.Shake -> "Hard, there and back.\nHold on tight."
            else -> "Hold the phone in front of you.\nGo down, then push yourself up."
        },
        alert = loud && !done
    ) {
        if (!done && waited >= NOTHING_FELT) FootBar(R.drawable.ic_calculate, "It does not count? Solve maths") {
            onTouch()
            s.swap(ChallengeSpec.Maths(MathDifficulty.HARD, 5))
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/Pretend.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.amrit.jaago.vision.Sight

/** Puts a mission into the state that a picture wants to show, without anybody doing it. */
@Immutable
internal class Pretend(
    /** How far the sun has been pulled up. */
    val pull: Float = 0f,
    /** What has been typed, as an answer or into the paragraph. */
    val typed: String? = null,
    val passage: String? = null,
    val recall: Recall? = null,
    /** The answer tapped in the quiz, 0 being the right one. */
    val pick: Int? = null,
    val targets: List<String> = emptyList(),
    /** How near the photo spot is. */
    val near: Float = 0f,
    /** What the camera sees, and whether that settles it. */
    val sight: Sight? = null,
    val found: Boolean = false
)

internal val LocalPretend = staticCompositionLocalOf { Pretend() }
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/QuizStep.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Now
import com.amrit.jaago.quiz.Question
import com.amrit.jaago.quiz.QuizBank
import com.amrit.jaago.quiz.QuizLog
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay
import kotlin.random.Random

/** Seconds to read why, before the next question comes. */
private const val READING = 5

private class Asked(val question: Question, luck: Random) {
    val answers = question.answers.shuffled(luck)
    val right = answers.indexOf(question.right)
}

/**
 * Four answers, one of them right. A wrong one shows why and brings another question,
 * and the same question comes back tomorrow. Without [learn] nothing is remembered.
 */
@Composable
internal fun QuizStep(
    spec: ChallengeSpec.Quiz,
    loud: Boolean,
    learn: Boolean,
    onTouch: () -> Unit,
    onTop: (Float) -> Unit,
    onSolved: () -> Unit
) {
    val context = LocalContext.current
    val page = LocalPage.current
    val view = LocalView.current
    val luck = LocalLuck.current
    val still = LocalStill.current
    val pretend = LocalPretend.current.pick
    val unit = LocalDensity.current.density
    val log = remember { QuizLog.load() }
    val seen = remember { HashSet<Int>() }
    fun draw(): Asked {
        fun one() = log.draw(QuizBank.all(context), spec.subjects, 1, Now.day(), luck, seen).firstOrNull()
        // After every question there is, the first ones come round again.
        val question = one() ?: run { seen.clear(); one()!! }
        seen += question.id
        return Asked(question, luck)
    }

    var asked by remember { mutableStateOf(draw()) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf(pretend?.let { asked.answers.indexOf(asked.question.answers[it]) }) }
    var wait by remember { mutableIntStateOf(READING) }
    val right = picked == asked.right
    val wrong = picked != null && !right

    LaunchedEffect(asked, picked) {
        if (still || picked == null) return@LaunchedEffect
        if (right) {
            Buzz.yes(view)
            delay(900)
            if (score + 1 >= spec.count) return@LaunchedEffect onSolved()
            score++
        } else {
            Buzz.no(view)
            for (left in READING downTo 1) { wait = left; delay(1000) }
        }
        picked = null
        asked = draw()
    }

    val tall = if (page.height < 700.dp) 54.dp else 62.dp
    val gap = if (page.height < 700.dp) 7.dp else 8.dp
    val board = tall * 4 + gap * 3
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(bottom = page.bottom + 6.dp + board)
                .onSizeChanged { onTop(page.height.value - (page.bottom.value + 6f + board.value) - it.height / unit) }
        ) {
            StepHead(
                left = when {
                    wrong && learn -> "Not right. It comes back tomorrow"
                    wrong -> "Not right"
                    loud -> "Loud again. Go on and it gets quieter"
                    spec.count == 1 -> asked.question.subject.title
                    else -> "${asked.question.subject.title}, ${score + 1} of ${spec.count}"
                },
                right = if (wrong) "$wait" else "", alert = wrong || loud
            )
            Spacer(Modifier.height(9.dp))
            Text(
                if (wrong) asked.question.why else asked.question.text,
                Modifier.padding(horizontal = 24.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = if (wrong) Type.of(20.0, 560, 1.34) else Type.of(21.0, 620, 1.27), color = Hue.Snow
            )
            Spacer(Modifier.height(20.dp))
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 6.dp),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            val long = asked.answers.maxOf { it.length } > 25
            asked.answers.forEachIndexed { i, answer ->
                Answer(
                    "ABCD"[i], answer, tall, long,
                    look = when {
                        picked == null -> Mark.OPEN
                        i == asked.right -> Mark.RIGHT
                        i == picked -> Mark.WRONG
                        else -> Mark.PALE
                    }
                ) {
                    if (picked == null) {
                        onTouch()
                        picked = i
                        if (learn) {
                            log.answer(asked.question.id, i == asked.right, Now.day())
                            log.save()
                        }
                    }
                }
            }
        }
    }
}

private enum class Mark { OPEN, RIGHT, WRONG, PALE }

@Composable
private fun Answer(letter: Char, text: String, tall: Dp, long: Boolean, look: Mark, onClick: () -> Unit) {
    val back by animateColorAsState(
        when (look) { Mark.RIGHT -> Hue.Leaf; Mark.WRONG -> Hue.Rose; else -> Hue.Key }, label = "answer"
    )
    val ink by animateColorAsState(
        when (look) { Mark.RIGHT -> Hue.OnLeaf; Mark.WRONG -> Hue.OnRose; Mark.PALE -> Hue.Snow50; Mark.OPEN -> Hue.Snow }, label = "ink"
    )
    val marked = look == Mark.RIGHT || look == Mark.WRONG
    Row(
        Modifier.fillMaxWidth().height(tall)
            .semantics { stateDescription = when (look) { Mark.RIGHT -> "Right"; Mark.WRONG -> "Not right"; else -> "" } }
            .then(if (look == Mark.OPEN) Modifier.tap("Answer", dip = .975f, onClick = onClick) else Modifier)
            .background(back, RoundedCornerShape(20.dp)).padding(start = 14.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(32.dp).background(if (marked) ink else Color(0xFF26424E), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            when (look) {
                Mark.RIGHT -> Sym(R.drawable.ic_check, 22.dp, Hue.Leaf)
                Mark.WRONG -> Sym(R.drawable.ic_close, 21.dp, Hue.Rose)
                else -> Text(letter.toString(), style = Type.of(15.0, 680, 1.0), color = ink)
            }
        }
        Spacer(Modifier.width(13.dp))
        Text(
            text, Modifier.weight(1f), style = if (long) Type.of(16.0, 600, 1.2) else Type.of(18.0, 600, 1.2),
            color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis
        )
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/RingActivity.kt`

```kotlin
package com.amrit.jaago.ui.ring

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.ui.kit.Frame
import com.amrit.jaago.ui.scan.CameraLeave
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.rememberStill

/**
 * Shows over the lock screen without unlocking, turns the screen on, ignores the
 * back button and volume keys, and is pulled back to the front by the service if
 * you walk away from it.
 */
class RingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        AlarmStore.init(this)
        applyWindowFlags()
        setContent {
            Frame {
                CompositionLocalProvider(LocalStill provides rememberStill()) {
                    RingFlow(onFinished = { finish() })
                }
            }
        }
    }

    private fun applyWindowFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON
        )
        // Lift an insecure (swipe) keyguard out of the way so the challenge is
        // usable at once. A PIN or fingerprint lock stays in place: the alarm
        // simply shows on top of it.
        val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        if (!km.isKeyguardSecure) runCatching { km.requestDismissKeyguard(this, null) }
    }

    override fun onResume() {
        super.onResume()
        isShowing = true
        CameraLeave.asking = false
    }

    override fun onPause() {
        // With Android's question about the camera on top it is still there, behind it.
        isShowing = CameraLeave.asking
        super.onPause()
    }

    /** The volume keys and media keys must not become a cheap way out. */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean =
        if (isSwallowed(keyCode)) true else super.onKeyDown(keyCode, event)

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean =
        if (isSwallowed(keyCode)) true else super.onKeyUp(keyCode, event)

    private fun isSwallowed(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_VOLUME_UP,
        KeyEvent.KEYCODE_VOLUME_DOWN,
        KeyEvent.KEYCODE_VOLUME_MUTE,
        KeyEvent.KEYCODE_MEDIA_STOP,
        KeyEvent.KEYCODE_MEDIA_PAUSE,
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
        KeyEvent.KEYCODE_HEADSETHOOK,
        KeyEvent.KEYCODE_CAMERA -> true
        else -> false
    }

    override fun onStop() {
        super.onStop()
        isShowing = false
        CameraLeave.asking = false
        if (isFinishing || isChangingConfigurations) return
        val ringing = AlarmService.ringing.value
        if (ringing == null) {
            // The noise is over and the phone was put away on "Good morning". Nobody
            // wants to find that page on top of the lock screen an hour later.
            finish()
        } else if (AlarmService.canPopUp(this)) {
            // Pressed home while it is still ringing: come straight back. This works
            // when "Display over other apps" is granted; otherwise the service's own
            // retry loop and the notification take over within a few seconds.
            runCatching { startActivity(AlarmService.ringIntent(this, ringing.alarm.id)) }
        }
    }

    companion object {
        /** Read by the service to decide whether to keep re-raising the screen. */
        @Volatile
        var isShowing: Boolean = false
            private set
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/RingFlow.kt`

```kotlin
package com.amrit.jaago.ui.ring

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.body.rememberSenses
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.SystemBars
import com.amrit.jaago.ui.WakeStats
import com.amrit.jaago.ui.home.TargetList
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OneLine
import com.amrit.jaago.ui.kit.Page
import com.amrit.jaago.ui.kit.ProgressTrail
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Step
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.TrailNode
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.Scene
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Stage
import com.amrit.jaago.ui.scene.activeDawn
import com.amrit.jaago.ui.scene.inkColour
import kotlinx.coroutines.delay

/** How long a mission may lie untouched before the full noise is back. */
private const val THINKING_MS = 25_000L

/** The same while you are up: walking to the washbasin, or counting squats. */
private const val WALKING_MS = 75_000L

private const val STILL_UP_SECONDS = 100
private const val STILL_UP_DELAY_MS = 5 * 60_000L

/** What is on screen: the phase, and in the missions also which one. */
private data class Spot(val phase: Phase, val step: Int, val mission: ChallengeSpec?)

/**
 * From the first noise to the quiet morning. It starts in the dark; every mission
 * done brings more light, and when it goes quiet the sun is up.
 */
@Composable
fun RingFlow(onFinished: () -> Unit) {
    val context = LocalContext.current
    val senses = rememberSenses()
    val pretendPull = LocalPretend.current.pull
    val page = LocalPage.current
    val still = LocalStill.current
    val focus = LocalFocusManager.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val leave by rememberUpdatedState(onFinished)
    val ringing by AlarmService.ringing.collectAsState()
    var session by remember { mutableStateOf(ringing?.let { RingSession.of(context, it, senses) }) }

    LaunchedEffect(ringing) {
        val r = ringing
        val s = session
        when {
            r != null -> session = RingSession.of(context, r, senses)
            s == null -> { delay(4000); leave() }
            s.phase == Phase.LANDING || s.phase == Phase.MISSIONS ->
                // It went quiet by itself: a test that ran out, or nobody got up.
                if (s.ringing.isTest) s.phase = Phase.TESTED else leave()
        }
    }

    val s = session
    val clock = Say.clock(now, is24)
    var pull by remember(s) { mutableFloatStateOf(pretendPull) }
    var top by remember { mutableFloatStateOf(362f) }
    val written by AlarmStore.targets.collectAsState()
    val today = written?.takeIf { it.isFresh(now) }
    val stage = stageOf(s, page, clock, pull, top, is24, now, today)
    activeDawn = s?.alarm?.dawn ?: AlarmStore.dawn.value
    val scene = remember { SceneState(stage, still) }
    LaunchedEffect(stage) { scene.moveTo(stage) }

    val mission = if (s?.phase == Phase.MISSIONS) s.mission else null
    val scanning = mission.fillsScreen
    SystemBars(dark = scene.darkInk && !scanning)
    BackHandler { if (s == null || s.phase == Phase.MORNING || s.phase == Phase.STILL_UP || s.phase == Phase.TESTED) leave() }
    LaunchedEffect(s?.phase) {
        val ses = s ?: return@LaunchedEffect
        if (ses.phase == Phase.MORNING && ses.alarm.stillUpCheck && !still) {
            delay(STILL_UP_DELAY_MS)
            if (ses.phase == Phase.MORNING) ses.phase = Phase.STILL_UP
        }
    }

    // Quieter while somebody works on it, at full noise again when they stop.
    var touched by remember(s) { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var loud by remember(s) { mutableStateOf(true) }
    val touch: () -> Unit = {
        touched = SystemClock.elapsedRealtime()
        if (loud && s?.phase == Phase.MISSIONS) { loud = false; AlarmService.setDucked(context, true) }
    }
    LaunchedEffect(s, mission) {
        if (mission == null) return@LaunchedEffect
        touch()
        while (!still) {
            delay(500)
            val idle = SystemClock.elapsedRealtime() - touched
            if (!loud && idle > (if (mission.needsWalking) WALKING_MS else THINKING_MS)) {
                loud = true
                AlarmService.setDucked(context, false)
            }
        }
    }
    WatchLight(s, senses)
    // The phone's own buzzing would be counted as steps.
    val counting = mission?.usesMotion == true
    LaunchedEffect(s, counting) { if (s != null && s.phase == Phase.MISSIONS) AlarmService.setStill(context, counting) }

    fun quiet() {
        focus.clearFocus()
        AlarmService.dismiss(context)
        s?.phase = if (s?.ringing?.isTest == true) Phase.TESTED else Phase.MORNING
    }

    Box(Modifier.fillMaxSize()) {
        Scene(scene)
        if (s == null) return@Box

        val side = with(LocalDensity.current) { 46.dp.roundToPx() }
        AnimatedContent(
            targetState = Spot(s.phase, if (s.phase == Phase.MISSIONS) s.step else 0, mission),
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                when {
                    still -> EnterTransition.None togetherWith ExitTransition.None
                    // The next mission comes from the right, like the next stop on the road.
                    initialState.phase == Phase.MISSIONS && targetState.phase == Phase.MISSIONS ->
                        (fadeIn(tween(300, 90)) + slideInHorizontally(tween(420, easing = SceneState.Glide)) { side }) togetherWith
                            (fadeOut(tween(150)) + slideOutHorizontally(tween(220)) { -side / 2 })
                    else -> (fadeIn(tween(420, 160)) + slideInVertically(tween(620, easing = SceneState.Glide)) { side }) togetherWith fadeOut(tween(170))
                }
            },
            label = "ring"
        ) { spot ->
            Box(Modifier.fillMaxSize()) {
                when (spot.phase) {
                    Phase.LANDING -> Landing(s, pull, now, page) {
                        AlarmService.snooze(context)
                        s.phase = Phase.SNOOZED
                    }
                    Phase.MISSIONS -> spot.mission?.let {
                        MissionStep(it, s, loud, real = true, touch, onTop = { y -> top = y }) { if (s.next()) quiet() }
                    }
                    Phase.MORNING -> GoodMorning(s, scene, now, is24, page, today) { leave() }
                    Phase.STILL_UP -> StillUp(s, page,
                        onYes = { leave() },
                        onTimeout = { AlarmService.reRaise(context, s.alarm); leave() }
                    )
                    Phase.SNOOZED -> Snoozed(s, now, is24, page) { leave() }
                    Phase.TESTED -> Tested(scene, page, "This is how it will wake you.") { leave() }
                }
            }
        }

        AnimatedVisibility(
            s.phase == Phase.MISSIONS,
            enter = EnterTransition.None, exit = if (still) ExitTransition.None else fadeOut(tween(170)), label = "trail"
        ) {
            // A bright sky behind it turns the road dark; over the camera it stays light.
            val road by animateColorAsState(if (scanning) Hue.Snow else scene.inkColour(), label = "road")
            ProgressTrail(
                s.missions.mapIndexed { i, m ->
                    TrailNode(Say.icon(m), Say.name(m), if (i < s.step) Step.DONE else if (i == s.step) Step.NOW else Step.AHEAD)
                } + TrailNode(R.drawable.ic_light_mode_fill, "Awake", Step.SUN),
                Modifier.padding(start = 24.dp, end = 24.dp, top = 52.dp + page.top), road
            )
        }

        var sun by remember(s) { mutableStateOf(s.phase == Phase.LANDING) }
        if (sun) {
            val rest = sunRest(s, page)
            SunPull(
                rest = rest, reach = page.height.value * .4125f,
                // On to the end of the road, or straight into the sky.
                goal = if (s.missions.isEmpty()) Offset(188f, 292f) else Offset(319f, 69f + page.top.value),
                goalSize = if (s.missions.isEmpty()) 34f else 17f,
                fades = s.missions.isEmpty(),
                words = if (s.missions.isEmpty()) "Pull the sun up to stop the alarm" else "Pull the sun up to start your missions",
                onPull = { pull = it },
                onUp = { if (s.missions.isEmpty()) quiet() else s.phase = Phase.MISSIONS },
                onGone = { sun = false }
            )
        }
        // Somebody pressed snooze in the notification, or it ended while the sun was in the hand.
        LaunchedEffect(s.phase) {
            if (s.phase == Phase.SNOOZED) sun = false
            if (s.phase == Phase.TESTED) { delay(700); sun = false }
        }
    }
}

/** Where the sun waits: above its words and the snooze button, a little lower without one. */
private fun sunRest(s: RingSession, page: Page): Float =
    page.height.value - (page.bottom.value - 24f) - if (s.ringing.canSnooze || s.ringing.isTest) 202f else 168f

private fun stageOf(
    s: RingSession?, page: Page, clock: String, pull: Float, top: Float, is24: Boolean, now: Long, today: DayTargets?
): Stage {
    val h = page.height.value
    val short = (800f - h).coerceIn(0f, 180f)
    val ring = Look.Ring.raised(short * .55f)
    val photo = s?.photo
    return when (s?.phase) {
        null, Phase.LANDING -> Stage(Light.FIRST + pull, clock, ring, quick = true, photo = photo)
        Phase.MISSIONS -> missionStage(s, page, clock, top)
        Phase.MORNING -> Stage(Light.MORNING, clock, morningLook(page).lifted((today?.list?.size ?: 0) * 27f), photo = photo)
        Phase.STILL_UP -> Stage(Light.MORNING * .7f, clock, morningLook(page), photo = photo)
        Phase.SNOOZED -> Stage(.45f, Say.clock(now + s.alarm.snoozeMinutes * 60_000L, is24), ring, kind = "next", photo = photo)
        Phase.TESTED -> testedStage(s, page, clock)
    }
}

/** Below a tall status bar the greeting stands lower, and so does the time under it. */
private fun morningLook(page: Page): Look =
    Look.Morning.lifted(800f - page.height.value).let { it.copy(top = it.top + page.top.value, landShift = page.top.value) }

internal fun testedStage(s: RingSession, page: Page, clock: String): Stage = Stage(3.4f, clock, morningLook(page), photo = s.photo)

// -------------------------------------------------------------------- landing

@Composable
private fun BoxScope.Landing(s: RingSession, pull: Float, now: Long, page: Page, onSnooze: () -> Unit) {
    val calm by animateFloatAsState((1f - pull * 2.4f).coerceIn(0f, 1f), label = "calm")
    val rest = sunRest(s, page)
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 45.dp + page.top)) {
        Text("उत्तिष्ठत जाग्रत", style = Type.Sanskrit, color = Hue.Snow, maxLines = 1)
        val named = s.alarm.label.isNotBlank() && !s.ringing.isTest
        // The numerals of a short phone leave room for one line only.
        val short = page.height < 700.dp
        if (!named || !short) Text("Arise, awake. It’s ${Say.weekday(now)}.", style = Type.of(16.0, 520, 1.3), color = Hue.Snow70)
        if (named) {
            if (!short) Spacer(Modifier.height(4.dp))
            Text(s.alarm.label, style = Type.of(16.0, 640, 1.3), color = Hue.Snow, maxLines = if (short) 1 else 2, overflow = TextOverflow.Ellipsis)
        }
    }
    Text(
        "Pull the sun up",
        Modifier.fillMaxWidth().offset(y = (rest + 54f).dp).graphicsLayer { alpha = calm },
        style = Type.of(22.0, 640, 1.2, -.02, align = TextAlign.Center), color = Hue.Snow
    )
    val bottom = page.bottom + 12.dp
    if (s.ringing.isTest) Text(
        "This is a test. It stops by itself.",
        Modifier.align(Alignment.BottomCenter).padding(bottom = bottom + 18.dp).graphicsLayer { alpha = calm },
        style = Type.of(16.0, 560, 1.3), color = Hue.Snow70
    ) else if (s.ringing.canSnooze) Row(
        Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = bottom).fillMaxWidth().height(58.dp)
            .graphicsLayer { alpha = calm }
            .tap("Snooze", enabled = pull < .3f, onClick = onSnooze)
            .background(Hue.Bar.copy(alpha = .86f), RoundedCornerShape(29.dp)),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Sym(R.drawable.ic_snooze, 24.dp, Hue.Snow)
        Spacer(Modifier.width(9.dp))
        Text("Snooze ${s.alarm.snoozeMinutes} min", style = Type.of(16.5, 600, 1.2), color = Hue.Snow)
        Spacer(Modifier.width(9.dp))
        Text("+1 question", style = Type.of(16.5, 500, 1.2), color = Hue.Snow50)
    }
}

// --------------------------------------------------------------- good morning

@Composable
private fun BoxScope.GoodMorning(
    s: RingSession, scene: SceneState, now: Long, is24: Boolean, page: Page, today: DayTargets?, onDone: () -> Unit
) {
    val still = LocalStill.current
    val history by AlarmStore.history.collectAsState()
    val place by AlarmStore.place.collectAsState()
    val wake by AlarmService.lastWake.collectAsState()
    val done by rememberUpdatedState(onDone)
    LaunchedEffect(Unit) { if (!still) { delay(60_000); done() } }

    val minute = Say.minuteOf(now)
    val sun = remember(now / 3_600_000L, place) { SunTimes.at(now, place) }
    val ink by animateColorAsState(scene.inkColour(), label = "ink")
    val before = sun.sunrise - minute
    val bedtime = AlarmStore.bedtime
    val sleptMinutes = if (bedtime > 0) ((now - bedtime) / 60_000).toInt().coerceIn(0, 720) else 0
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 52.dp + page.top)) {
        OneLine(Say.greeting(minute, AlarmStore.userName), Type.Title, ink)
        Spacer(Modifier.height(3.dp))
        Text(
            if (before in 1..180) "Up ${Say.minutes(before)} before the sun" else Say.date(now),
            style = Type.of(16.0, 560, 1.3), color = ink.copy(alpha = .78f)
        )
    }
    Column(Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 6.dp)) {
        val streak = remember(history) { WakeStats.streak(history, now) }
        val seconds = wake?.takeIf { it.atMillis == s.ringing.since }?.secondsToGetUp
        if (today == null || page.height >= 700.dp) Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (sleptMinutes > 0) Stat(Say.hours(sleptMinutes), "slept")
            else if (seconds != null) Stat(Say.took(seconds), "to get up")
            if (streak > 0) Stat("$streak", if (streak == 1) "morning in a row" else "mornings in a row")
            Stat(Say.clock(sun.sunrise, is24), "sunrise")
        }
        if (sleptMinutes > 0) {
            LaunchedEffect(sleptMinutes) { AlarmStore.logSleep(now, sleptMinutes) }
        }
        Spacer(Modifier.height(26.dp))
        if (today != null) {
            Text("Today, as you planned last night", Modifier.padding(horizontal = 4.dp), style = Type.Section, color = Hue.Snow)
            Spacer(Modifier.height(3.dp))
            TargetList(today, Modifier.padding(horizontal = 4.dp))
            if (today.totalMinutes > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "${Say.hours(today.totalMinutes)} of work planned",
                    Modifier.padding(horizontal = 4.dp), style = Type.Small, color = Hue.Snow50
                )
            }
            Spacer(Modifier.height(14.dp))
        }
        BigButton("Start first session", onClick = onDone)
    }
}

@Composable
private fun Stat(big: String, small: String) {
    Column {
        Text(big, style = Type.of(30.0, 660, 1.1, -.03), color = Hue.Snow, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(small, style = Type.of(14.0, 500, 1.25), color = Hue.Snow70, maxLines = 1)
    }
}

// ------------------------------------------------------------ still up check

@Composable
private fun BoxScope.StillUp(s: RingSession, page: Page, onYes: () -> Unit, onTimeout: () -> Unit) {
    val still = LocalStill.current
    val yes by rememberUpdatedState(onYes)
    val timeout by rememberUpdatedState(onTimeout)
    var left by remember { mutableIntStateOf(STILL_UP_SECONDS) }
    LaunchedEffect(Unit) {
        if (still) return@LaunchedEffect
        while (left > 0) { delay(1000); left-- }
        timeout()
    }
    val sweep by animateFloatAsState(left.toFloat() / STILL_UP_SECONDS, tween(1000), label = "sweep")
    Column(
        Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Still up?", style = Type.Title, color = Hue.Snow, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("Tap to stay awake, or the alarm rings again.", style = Type.of(16.0, 500, 1.35, align = TextAlign.Center), color = Hue.Snow70)
        Spacer(Modifier.height(32.dp))
        Box(contentAlignment = Alignment.Center) {
            androidx.compose.foundation.Canvas(Modifier.size(140.dp)) {
                drawArc(Hue.High, -90f, 360f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(8.dp.toPx()))
                drawArc(Hue.Sun, -90f, sweep * 360f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(8.dp.toPx()))
            }
            Text("$left", style = Type.of(42.0, 660, 1.1), color = Hue.Snow)
        }
        Spacer(Modifier.height(32.dp))
        BigButton("I am up", onClick = yes)
    }
}

// ------------------------------------------------------------- the other ends

@Composable
private fun BoxScope.Snoozed(s: RingSession, now: Long, is24: Boolean, page: Page, onDone: () -> Unit) {
    val still = LocalStill.current
    val done by rememberUpdatedState(onDone)
    LaunchedEffect(Unit) { if (!still) { delay(3200); done() } }
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 52.dp + page.top)) {
        Text("Sleep till ${Say.clock(now + s.alarm.snoozeMinutes * 60_000L, is24)}", style = Type.Title, color = Hue.Snow)
    }
    Text(
        if (s.ringing.snoozesUsed + 1 >= s.alarm.maxSnoozes) "That was the last snooze.\nOne question more when it rings."
        else "One question more when it rings.",
        Modifier.align(Alignment.BottomCenter).padding(start = 24.dp, end = 24.dp, bottom = page.bottom + 58.dp).fillMaxWidth(),
        style = Type.of(18.0, 560, 1.35, align = TextAlign.Center), color = Hue.Snow70
    )
}

@Composable
internal fun BoxScope.Tested(scene: SceneState, page: Page, words: String, onDone: () -> Unit) {
    val still = LocalStill.current
    val done by rememberUpdatedState(onDone)
    LaunchedEffect(Unit) { if (!still) { delay(9000); done() } }
    val ink by animateColorAsState(scene.inkColour(), label = "ink")
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 52.dp + page.top)) {
        Text("It works", style = Type.Title, color = ink)
        Spacer(Modifier.height(3.dp))
        Text(words, style = Type.of(16.0, 560, 1.3), color = ink.copy(alpha = .78f))
    }
    BigButton("Good", Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 6.dp), onClick = onDone)
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/RingSession.kt`

```kotlin
package com.amrit.jaago.ui.ring

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.amrit.jaago.alarm.Ringing
import com.amrit.jaago.body.PhoneSenses
import com.amrit.jaago.body.Senses
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Item
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.ui.scan.Spots
import kotlin.random.Random

/** Where the questions and paragraphs come from. Pictures and tests load the dice. */
val LocalLuck = staticCompositionLocalOf<Random> { Random.Default }

enum class Phase {
    /** The sun waits to be pulled up. */
    LANDING,
    MISSIONS,
    /** Quiet at last. */
    MORNING,
    /** Five minutes after Good morning: "Still up?" with a countdown. */
    STILL_UP,
    SNOOZED,
    /** The ten-second test has run out. */
    TESTED
}

/**
 * How far one mission has got. Every mission begins with a new one, so the screen of
 * the last one stays as it was while it leaves.
 */
@Stable
class Doing {

    /** Seconds spent so far looking for a code, a place or a thing. */
    var searched by mutableIntStateOf(0)

    /** Steps, shakes or squats felt, or things found. */
    var counted by mutableIntStateOf(0)

    /** How much of it is done, from 0 to 1. The sky grows brighter with it. */
    var progress by mutableFloatStateOf(0f)

    /** The things that have to be found; [counted] of them have been. */
    var things by mutableStateOf<List<Item>>(emptyList())
        private set
    private val refused = HashSet<Item>()

    /** Chooses what has to be found, once for this mission. */
    fun nameThings(spec: ChallengeSpec.FindIt, luck: Random) {
        if (things.isEmpty()) things = spec.items.shuffled(luck).take(spec.count)
    }

    private fun others(spec: ChallengeSpec.FindIt) = spec.items.filter { it !in things && it !in refused }

    fun canNameAnother(spec: ChallengeSpec.FindIt): Boolean = others(spec).isNotEmpty()

    /** The thing asked for now is not at home, or stands somewhere out of reach. */
    fun nameAnother(spec: ChallengeSpec.FindIt, luck: Random) {
        val now = things.getOrNull(counted) ?: return
        val next = others(spec).randomOrNull(luck) ?: return
        refused += now
        things = things.map { if (it == now) next else it }
    }
}

/**
 * One ring, from the first noise to silence. It belongs to the process and not to
 * the screen, so a screen that has to be rebuilt goes on where it was.
 */
@Stable
class RingSession(val ringing: Ringing, missions: List<ChallengeSpec>, val photo: String?) {

    val alarm get() = ringing.alarm
    val missions = mutableStateListOf<ChallengeSpec>().apply { addAll(missions) }

    var phase by mutableStateOf(Phase.LANDING)

    /** How many missions are done; also the place of the current one. */
    var step by mutableIntStateOf(0)
        private set

    /** How far the current mission has got. */
    var doing by mutableStateOf(Doing())
        private set

    /** How bright the room is, and the darkest it has been since the alarm began. */
    var lux by mutableStateOf<Float?>(null)
        private set
    var darkest by mutableFloatStateOf(Float.MAX_VALUE)
        private set

    val mission: ChallengeSpec? get() = missions.getOrNull(step)

    fun seeLight(now: Float) {
        lux = now
        if (now < darkest) darkest = now
    }

    /** Marks the current mission as done. True when it was the last one. */
    fun next(): Boolean {
        step++
        doing = Doing()
        return step >= missions.size
    }

    /** This one cannot be done here and now. Something else takes its place. */
    fun swap(vararg instead: ChallengeSpec) {
        if (mission == null) return
        missions.removeAt(step)
        missions.addAll(step, instead.toList())
        doing = Doing()
    }

    /** What stands in for something that is lost: harder than looking for it. */
    fun giveUpLooking() = swap(ChallengeSpec.Maths(MathDifficulty.HARD, 5), ChallengeSpec.Typing(TypingDifficulty.VERY_HARD, 1))

    /** What stands in for the light switch: something else that gets you out of bed. */
    fun moveInstead(senses: Senses): ChallengeSpec =
        if (senses.hasMotion) ChallengeSpec.Squats(20) else ChallengeSpec.Maths(MathDifficulty.HARD, 5)

    companion object {
        private var last: RingSession? = null

        fun of(context: Context, ringing: Ringing, senses: Senses = PhoneSenses(context)): RingSession {
            last?.takeIf { it.ringing.since == ringing.since && it.alarm.id == ringing.alarm.id }?.let { return it }
            val unlocked = AlarmStore.isUnlocked(context)
            val missions = ringing.missions.map { possible(context, it, unlocked, senses) }
            return RingSession(ringing, missions, if (unlocked) ringing.alarm.photo else null).also { last = it }
        }

        /** One mission on its own, to try it out in the evening. Nothing rings. */
        fun rehearse(context: Context, alarm: Alarm, spec: ChallengeSpec, senses: Senses): RingSession =
            RingSession(Ringing(alarm, 0L, listOf(spec), 0), listOf(possible(context, spec, true, senses)), alarm.photo)
                .apply { phase = Phase.MISSIONS }

        /**
         * The mission itself, or what takes its place when this phone cannot do it now.
         * Before the first unlock after a restart the camera library and the user's
         * pictures are out of reach.
         */
        internal fun possible(context: Context, c: ChallengeSpec, unlocked: Boolean, senses: Senses): ChallengeSpec {
            val sums = ChallengeSpec.Maths(MathDifficulty.HARD, 3)
            return when {
                c.usesCamera && !unlocked -> sums
                c is ChallengeSpec.PhotoSpot && Spots.file(context, c.picture) == null -> sums
                c.usesMotion && !senses.hasMotion -> sums
                c is ChallengeSpec.Light && !senses.hasLight -> if (senses.hasMotion) ChallengeSpec.Squats(20) else sums
                else -> c
            }
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/ScanStep.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.edit.mask
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scan.ScanMood
import com.amrit.jaago.ui.scan.ScanView
import com.amrit.jaago.ui.scan.rememberCameraLeave
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay
import java.util.Locale

/** How long you have to look before a lost pack may be replaced by another mission. */
internal const val SEARCH_SECONDS = 180

/** Get up, find the thing, hold its code in the frame. */
@Composable
internal fun ScanStep(
    spec: ChallengeSpec.Barcode,
    session: RingSession,
    loud: Boolean,
    onTouch: () -> Unit,
    onSolved: () -> Unit
) {
    val view = LocalView.current
    val still = LocalStill.current
    val leave = rememberCameraLeave()
    val doing = remember { session.doing }
    var mood by remember { mutableStateOf(ScanMood.LOOKING) }
    var broken by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (!still) {
            delay(1000)
            doing.searched++
        }
    }
    LaunchedEffect(mood) {
        when (mood) {
            ScanMood.LOOKING -> Unit
            ScanMood.WRONG -> { Buzz.no(view); delay(1900); mood = ScanMood.LOOKING }
            ScanMood.FOUND -> { Buzz.yes(view); delay(520); onSolved() }
        }
    }

    val thing = remember(spec) { Thing.of(spec.label) }
    ScanView(
        title = when (mood) {
            ScanMood.FOUND -> "That’s it"
            ScanMood.WRONG -> "Not this one"
            ScanMood.LOOKING -> if (thing == null) "Scan your code" else "Scan ${thing.name}"
        },
        sub = when {
            mood == ScanMood.FOUND -> "Good. You are on your feet."
            mood == ScanMood.WRONG -> if (thing == null) "Another code is saved" else "Find ${thing.name}"
            loud -> "Loud again. It stops when you find it"
            thing?.place != null -> thing.place
            thing == null -> "${spec.format} ${mask(spec.value)}"
            else -> "Get up and find it"
        },
        mood = mood,
        onFailure = { broken = true },
        onCode = { value, _ ->
            if (mood != ScanMood.FOUND) {
                onTouch()
                if (sameCode(value, spec.value)) mood = ScanMood.FOUND
                else if (mood == ScanMood.LOOKING) mood = ScanMood.WRONG
            }
        },
        leave = leave
    ) {
        if (mood != ScanMood.FOUND) WayOut(session, doing, open = broken || !leave.granted, "Lost it?", onTouch)
    }
}

/**
 * The words below a camera mission: how long until another mission may take its place,
 * and then the way there. It is [open] at once when the camera does not work.
 */
@Composable
internal fun WayOut(s: RingSession, doing: Doing, open: Boolean, why: String, onTouch: () -> Unit) {
    val left = SEARCH_SECONDS - doing.searched
    if (left <= 0 || open) QuietLink(if (left <= 0) "$why Solve something else" else "Solve something else instead") {
        onTouch()
        s.giveUpLooking()
    } else Text(
        "$why Another mission opens in ${left / 60}:${(left % 60).toString().padStart(2, '0')}",
        Modifier.padding(vertical = 14.dp), style = Type.of(14.5, 540, 1.3, align = TextAlign.Center), color = Hue.Snow70
    )
}

@Composable
internal fun QuietLink(text: String, onClick: () -> Unit) {
    Box(Modifier.heightIn(min = 48.dp).tap(text, onClick = onClick).padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
        Text(text, style = Type.of(15.5, 640, 1.3, align = TextAlign.Center), color = Hue.Sun)
    }
}

/** "Toothpaste, bathroom shelf" read as a thing and a place. */
internal class Thing private constructor(val name: String, val place: String?) {
    companion object {
        fun of(label: String): Thing? {
            val first = label.substringBefore(',').trim()
            if (first.isEmpty()) return null
            val place = label.substringAfter(',', "").trim().ifEmpty { null }
                ?.replaceFirstChar { it.titlecase(Locale.ENGLISH) }
            // "Toothpaste" becomes "the toothpaste", but NCERT stays as it is.
            val word = first.substringBefore(' ')
            val name = if (word.drop(1).none { it.isUpperCase() || it.isDigit() }) first.replaceFirstChar { it.lowercase(Locale.ENGLISH) } else first
            val owned = name.split(' ').first().replace('’', '\'') in setOf("my", "the", "our", "a", "an", "mum's", "mom's", "dad's")
            return Thing(if (owned) name else "the $name", place)
        }
    }
}

/** Some readers drop the leading zero of a product code, some keep it. */
internal fun sameCode(a: String, b: String): Boolean {
    if (a == b) return true
    fun product(s: String) = s.length in 11..14 && s.all { it.isDigit() }
    return product(a) && product(b) && a.trimStart('0') == b.trimStart('0')
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/SpotStep.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.scan.Aim
import com.amrit.jaago.ui.scan.ScanMood
import com.amrit.jaago.ui.scan.Spots
import com.amrit.jaago.ui.scan.SquareLens
import com.amrit.jaago.ui.scan.placeEye
import com.amrit.jaago.ui.scan.rememberCameraLeave
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Get up, go to the place in the evening's picture and show it to the camera. */
@Composable
internal fun SpotStep(
    spec: ChallengeSpec.PhotoSpot,
    s: RingSession,
    loud: Boolean,
    onTouch: () -> Unit,
    onSolved: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val still = LocalStill.current
    val leave = rememberCameraLeave()
    val doing = remember { s.doing }
    val pretend = LocalPretend.current.near
    val evening by produceState<ImageBitmap?>(null, spec) {
        value = withContext(Dispatchers.IO) { Spots.load(context, spec.picture)?.asImageBitmap() }
    }
    var near by remember { mutableFloatStateOf(pretend) }
    var dark by remember { mutableStateOf(false) }
    var broken by remember { mutableStateOf(false) }
    var found by remember { mutableStateOf(pretend >= 1f) }
    val warm = near >= .7f

    LaunchedEffect(Unit) { while (!still) { delay(1000); doing.searched++ } }
    LaunchedEffect(warm) { if (warm) onTouch() }
    LaunchedEffect(found) { if (found && !still) { onTouch(); Buzz.yes(view); delay(900); onSolved() } }

    val place = remember(spec) { Thing.of(spec.label) }
    SquareLens(
        title = if (found) "That’s the place" else "Go to ${place?.name ?: "your photo spot"}",
        sub = when {
            found -> "Good. You are out of bed."
            dark -> "Too dark to see. Switch a light on."
            loud -> "Loud again. It stops when you are there."
            warm -> "Nearly. Hold the phone as in your picture."
            else -> place?.place ?: "Show it the place in your picture."
        },
        mood = if (found) ScanMood.FOUND else ScanMood.LOOKING,
        aim = Aim.Fill(near),
        why = "to see the place",
        alert = loud && !found,
        eye = { c ->
            placeEye(c, spec.picture, seen = { now, tooDark ->
                near = now
                dark = tooDark
                if (now >= 1f) found = true
            }, failed = { broken = true })
        },
        onFailure = { broken = true },
        leave = leave,
        under = 92.dp,
        beside = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                evening?.let {
                    Image(it, "Your picture of the place", Modifier.size(92.dp).clip(RoundedCornerShape(22.dp)), contentScale = ContentScale.Crop)
                    Spacer(Modifier.width(14.dp))
                }
                Column {
                    Text("Your picture", style = Type.of(16.0, 640, 1.2), color = Hue.Snow)
                    Spacer(Modifier.height(3.dp))
                    Text("The frame fills as\nyou get there.", style = Type.of(13.5, 500, 1.3), color = Hue.Snow70)
                }
            }
        }
    ) { if (!found) WayOut(s, doing, open = broken || !leave.granted, "Can’t go?", onTouch) }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/SunGauge.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val RAYS = 24
private val Cream = Color(0xFFFFE7BC)

/**
 * A sun that fills up as something gets done, drawn on 280 by 280. [share] runs from
 * 0 to 1: that much of the disc is filled, and that many of its rays are lit.
 */
@Composable
internal fun SunGauge(share: Float, big: String, small: String, done: Boolean, modifier: Modifier = Modifier) {
    val still = LocalStill.current
    val measurer = rememberTextMeasurer()
    val level by animateFloatAsState(share.coerceIn(0f, 1f), if (still) snap() else spring(.72f, 110f), label = "level")
    val sway = if (still) .1f else {
        val t by rememberInfiniteTransition(label = "sway").animateFloat(
            0f, 1f, infiniteRepeatable(tween(3400, easing = LinearEasing)), label = "sway"
        )
        t
    }
    val burst = remember { Animatable(if (done && still) 1f else 0f) }
    LaunchedEffect(done) { if (done) if (still) burst.snapTo(1f) else burst.animateTo(1f, spring(.5f, 260f)) }
    val number = remember(big) { measurer.measure(big, Type.of(78.0, 640, 1.0, -.04), maxLines = 1, softWrap = false) }
    val words = remember(small) { measurer.measure(small, Type.of(16.0, 600, 1.0), maxLines = 1, softWrap = false) }

    Canvas(
        modifier.size(280.dp).semantics {
            contentDescription = if (done) "Done" else "$big $small"
            progressBarRangeInfo = ProgressBarRangeInfo(share.coerceIn(0f, 1f), 0f..1f)
        }
    ) {
        val u = size.width / 280f
        val c = Offset(140 * u, 140 * u)
        val grown = burst.value.coerceIn(0f, 1.2f)

        // Its light on the sky around it
        val reach = (200 + 90 * level + 40 * grown) * u
        drawCircle(
            Brush.radialGradient(
                0f to Color(0xFFFFBA62).copy(alpha = .24f + .3f * level),
                .5f to Color(0xFFFFA050).copy(alpha = .10f + .1f * level),
                1f to Color(0x00FFA050), center = c, radius = reach
            ), reach, c
        )
        for (i in 0 until RAYS) {
            val lit = (level * RAYS - i).coerceIn(0f, 1f)
            val a = (i * 2 * PI / RAYS - PI / 2).toFloat()
            val way = Offset(cos(a), sin(a))
            drawLine(
                Hue.SunSoft.copy(alpha = .28f + .72f * lit),
                c + way * ((118 + 3 * grown) * u), c + way * ((127 + 6 * lit + 5 * grown) * u), 6 * u, StrokeCap.Round
            )
        }

        val disc = Path().apply { addOval(Rect(c, 104 * u)) }
        drawPath(disc, Color(0xFF0D2230), alpha = .78f)
        val foot = 151 * u
        val stands = 120 * u
        if (!done) {
            write(number, c.x, stands, Hue.Snow)
            write(words, c.x, foot, Hue.Snow)
        }
        // From just below the disc to just above it, so that empty is empty and full is full.
        val y = (252 - 224 * level) * u
        val front = wave(y, 6 * u, 172 * u, sway, u)
        clipPath(disc) {
            drawPath(wave(y + 3 * u, 7 * u, 138 * u, -sway + .35f, u), Color(0xFFFFE3AE), alpha = .35f)
            drawPath(front, Brush.verticalGradient(listOf(Color(0xFFFFD98C), Color(0xFFFF9A55)), minOf(y, 160 * u), 250 * u))
            // The same words again, dark where the light has risen behind them.
            if (!done) clipPath(front) {
                write(number, c.x, stands, Hue.OnSun)
                write(words, c.x, foot, Hue.OnSun)
            }
        }
        drawCircle(Cream, 104 * u, c, .9f, Stroke(3 * u))
        if (done) check(c, u, grown)
    }
}

private fun DrawScope.write(text: TextLayoutResult, x: Float, baseline: Float, color: Color) {
    drawText(text, color, Offset(x - text.size.width / 2f, baseline - text.firstBaseline))
}

/** The surface of the light inside the disc, from its left edge to its right, and all below. */
private fun wave(y: Float, high: Float, long: Float, sway: Float, u: Float): Path = Path().apply {
    val end = 250 * u
    var x = 30 * u
    moveTo(x, y + high * sin((x / long + sway) * 2 * PI).toFloat())
    while (x < end) {
        x += 5 * u
        lineTo(x, y + high * sin((x / long + sway) * 2 * PI).toFloat())
    }
    lineTo(end, 260 * u)
    lineTo(30 * u, 260 * u)
    close()
}

private fun DrawScope.check(c: Offset, u: Float, grown: Float) {
    val k = u * grown.coerceAtLeast(.01f)
    val p = Path().apply {
        moveTo(c.x - 38 * k, c.y + 2 * k)
        lineTo(c.x - 11 * k, c.y + 29 * k)
        lineTo(c.x + 39 * k, c.y - 27 * k)
    }
    drawPath(p, Hue.OnSun, style = Stroke(13 * k, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** The page of every mission that fills a sun: the gauge, what to do, and a way out below. */
@Composable
internal fun GaugePage(
    share: Float,
    big: String,
    small: String,
    done: Boolean,
    title: String,
    sub: String,
    alert: Boolean,
    foot: @Composable () -> Unit = {}
) {
    val page = LocalPage.current
    val short = (800f - page.height.value).coerceIn(0f, 180f)
    val ink by animateColorAsState(if (alert) Hue.Rose else Hue.Snow70, label = "sub")
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = (190f - short * .56f + page.top.value * .6f).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SunGauge(share, big, small, done)
            Spacer(Modifier.height((36f - short * .12f).dp))
            Text(title, style = Type.of(30.0, 660, 1.1, -.03, align = TextAlign.Center), color = Hue.Snow)
            Spacer(Modifier.height(8.dp))
            Text(
                sub, Modifier.semantics { if (alert) liveRegion = LiveRegionMode.Assertive },
                style = Type.of(15.0, 500, 1.38, align = TextAlign.Center), color = ink
            )
        }
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 12.dp),
            contentAlignment = Alignment.BottomCenter
        ) { foot() }
    }
}

/** The way out at the foot of a mission, as quiet as the snooze button. */
@Composable
internal fun FootBar(icon: Int, text: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(58.dp).tap(text, onClick = onClick)
            .background(Hue.Bar.copy(alpha = .86f), RoundedCornerShape(29.dp)),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Sym(icon, 24.dp, Hue.Snow)
        Spacer(Modifier.width(9.dp))
        Text(text, style = Type.of(16.5, 600, 1.2), color = Hue.Snow, maxLines = 1)
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/SunPull.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.SceneState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.exp

/** The noise has a pulse; so has the sun. Runs from 0 to 1, over and over. */
@Composable
private fun rememberBeat(): State<Float> {
    if (LocalStill.current) return remember { mutableFloatStateOf(1f) }
    return rememberInfiniteTransition(label = "beat").animateFloat(
        0f, 1f, infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Restart), label = "beat"
    )
}

/**
 * The sun that has to be pulled up. A finger may start anywhere around it. Once it
 * is up it flies on to [goal] (x and y in units; its size there is [goalSize]).
 *
 * @param rest where it waits, counted from the top of the screen in units
 * @param reach how high it has to go
 */
@Composable
fun SunPull(
    rest: Float,
    reach: Float,
    goal: Offset,
    goalSize: Float,
    fades: Boolean,
    words: String,
    onPull: (Float) -> Unit,
    onUp: () -> Unit,
    onGone: () -> Unit
) {
    val view = LocalView.current
    val still = LocalStill.current
    val scope = rememberCoroutineScope()
    val unit = LocalDensity.current.density
    val pretend = LocalPretend.current.pull
    val pull = remember { Animatable(pretend) }
    val flight = remember { Animatable(0f) }
    var up by remember { mutableStateOf(false) }
    val beat by rememberBeat()
    val tell by rememberUpdatedState(onPull)

    LaunchedEffect(Unit) { snapshotFlow { pull.value }.collect { tell(it.coerceIn(0f, 1f)) } }
    // Small steps under the finger on the way up
    LaunchedEffect(Unit) {
        var last = 0
        snapshotFlow { (pull.value * 9).toInt() }.distinctUntilChanged().collect {
            if (it > last && !up) Buzz.tick(view)
            last = it
        }
    }

    fun finish() {
        if (up) return
        up = true
        Buzz.yes(view)
        onUp()
        scope.launch {
            if (still) flight.snapTo(1f) else flight.animateTo(1f, tween(620, easing = SceneState.Glide))
            onGone()
        }
    }

    Canvas(Modifier.fillMaxSize()) {
        val u = size.width / 360f
        val p = pull.value
        val f = flight.value
        val c0 = Offset(180 * u, (rest + (reach - rest) * p) * u)
        val c = Offset(c0.x + (goal.x * u - c0.x) * f, c0.y + (goal.y * u - c0.y) * f)
        val knock = exp(-beat * 5f)
        val r = (46f * (1 + .05f * knock) * (1 - f) + goalSize * f) * u
        val shown = if (fades) 1f - f else 1f - ((f - .8f) / .2f).coerceIn(0f, 1f)

        val g = (104f + 116f * p) * (1 + .05f * knock) * (1 - .6f * f) * u
        drawCircle(
            Brush.radialGradient(
                0f to Color(0xFFFFC46B).copy(alpha = .60f), .45f to Color(0xFFFF9E55).copy(alpha = .22f),
                1f to Color(0xFFFF9E55).copy(alpha = 0f), center = c, radius = g
            ), g, c, alpha = (1f - f) * (.86f + .14f * knock)
        )
        // Three arrows that run ahead of it
        val arrows = (1f - p * 3.4f).coerceIn(0f, 1f) * (1f - f)
        if (arrows > 0f) for (i in 0..2) {
            val y = (rest - 63f - i * 19f - p * 90f) * u
            val wave = if (still) ARROWS[i] else .30f + .70f * exp(-((beat * 4.2f - .5f - i).let { it * it }) * 1.2f)
            val arrow = Path().apply {
                moveTo(c0.x - 13 * u, y)
                lineTo(c0.x, y - 12 * u)
                lineTo(c0.x + 13 * u, y)
            }
            drawPath(arrow, Hue.SunSoft, wave * arrows, Stroke(4 * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        drawCircle(Hue.Sun, r, c, alpha = shown)
        drawCircle(Color(0xFFFFE7BC), r, c, alpha = .85f * shown * (1f - f), style = Stroke(2.5f * u))
    }

    if (!up) Box(
        Modifier.offset(y = (rest - 150f).dp).fillMaxWidth().height(232.dp)
            .draggable(
                state = rememberDraggableState { dy ->
                    scope.launch {
                        val next = (pull.value - dy / unit / (rest - reach)).coerceIn(-.04f, 1.03f)
                        pull.snapTo(next)
                        if (next >= .98f) finish()
                    }
                },
                orientation = Orientation.Vertical,
                onDragStopped = { speed ->
                    if (pull.value > .58f || (speed / unit < -800f && pull.value > .18f)) finish()
                    else pull.animateTo(0f, spring(.55f, 240f))
                }
            )
            // Somebody who taps it sees which way it wants to go.
            .pointerInput(Unit) {
                detectTapGestures {
                    Buzz.tap(view)
                    scope.launch {
                        pull.animateTo(.16f, spring(.7f, 500f))
                        pull.animateTo(0f, spring(.45f, 260f))
                    }
                }
            }
            .semantics {
                contentDescription = words
                role = Role.Button
                onClick(words) { finish(); true }
            }
    )
}

private val ARROWS = floatArrayOf(1f, .62f, .35f)
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/TargetsStep.kt`

```kotlin
package com.amrit.jaago.ui.ring

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.Target
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay

private val HINTS = listOf("Polity, chapter 7", "Write one answer", "Newspaper, one hour")

/** "Polity" is a target. "a", "aaaa" and the same thing twice are not. */
internal fun isTarget(text: String, others: List<String>): Boolean {
    val t = text.trim()
    return t.length >= 4 && t.lowercase().toSet().size >= 3 && others.none { it.trim().equals(t, ignoreCase = true) }
}

/** Write down what has to be done today. Without [keep] it is only practice. */
@Composable
internal fun TargetsStep(
    spec: ChallengeSpec.Targets,
    loud: Boolean,
    keep: Boolean,
    onTouch: () -> Unit,
    onNoKeyboard: () -> Unit,
    onSolved: () -> Unit
) {
    val page = LocalPage.current
    val view = LocalView.current
    val still = LocalStill.current
    val keyboard = LocalSoftwareKeyboardController.current
    val pretend = LocalPretend.current.targets
    val texts = remember { mutableStateListOf<String>().apply { repeat(spec.count) { add(pretend.getOrElse(it) { "" }) } } }
    val focus = remember { List(spec.count) { FocusRequester() } }
    var stuck by remember { mutableStateOf(false) }
    val good = texts.mapIndexed { i, t -> isTarget(t, texts.take(i)) }
    val left = good.count { !it }

    fun open(i: Int) {
        runCatching { focus[i].requestFocus() }
        keyboard?.show()
    }
    fun finish() {
        val open = good.indexOf(false)
        if (open >= 0) return open(open)
        if (keep) AlarmStore.setTargets(DayTargets(Now.millis(), texts.map { Target(it.trim()) }))
        Buzz.yes(view)
        onSolved()
    }
    LaunchedEffect(Unit) {
        delay(if (still) 0 else 260)
        open(good.indexOf(false).coerceAtLeast(0))
        // On some phones the keyboard misses the first call above the lock screen.
        repeat(3) { delay(900); if (keyboardClosed(view) && texts.all { it.isEmpty() }) open(0) }
        delay(7000)
        if (keyboardClosed(view) && left > 0) stuck = true
    }

    // On a short phone the keyboard leaves room for the lines and little else.
    val short = page.height < 700.dp
    Column(Modifier.fillMaxSize().imePadding()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(top = (if (short) 90.dp else 98.dp) + page.top, bottom = 8.dp)
                .verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = if (short) 2.dp else 18.dp)
        ) {
            val again = "Loud again. Go on and it gets quieter"
            val sub by animateColorAsState(if (loud) Hue.Rose else Hue.Snow70, label = "sub")
            Text(
                if (short && loud) again
                else if (spec.count == 1) "What is today’s target?"
                else "Today’s ${if (spec.count == 2) "two" else "three"} targets",
                Modifier.padding(horizontal = 4.dp), style = if (short) Type.of(19.0, 660, 1.15, -.02) else Type.of(25.0, 660, 1.15, -.028),
                color = if (short && loud) Hue.Rose else Hue.Snow, maxLines = if (short) 1 else 2
            )
            if (short) Spacer(Modifier.height(7.dp)) else {
                Spacer(Modifier.height(5.dp))
                Text(
                    if (loud) again else if (spec.count == 1) "You see it again all day." else "You see them again all day.",
                    Modifier.padding(horizontal = 4.dp).semantics { if (loud) liveRegion = LiveRegionMode.Assertive },
                    style = Type.of(15.0, 540, 1.3), color = sub
                )
                Spacer(Modifier.height(14.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(if (short) 6.dp else 8.dp)) {
                texts.forEachIndexed { i, text ->
                    Line(
                        i, text, good[i], if (short) 44.dp else 56.dp, Modifier.focusRequester(focus[i]),
                        last = i == texts.lastIndex, onNext = { if (i == texts.lastIndex) finish() else open(i + 1) }
                    ) { onTouch(); texts[i] = it.take(60) }
                }
            }
            if (stuck) Text(
                "No keyboard? Solve maths instead",
                Modifier.padding(horizontal = 4.dp, vertical = 16.dp).tap("Solve maths instead", onClick = onNoKeyboard),
                style = Type.of(16.0, 620, 1.3), color = Hue.Sun
            )
        }
        // Straight above the keyboard, or at the foot of the screen without one.
        val closed = WindowInsets.ime.getBottom(LocalDensity.current) == 0
        BigButton(
            if (left == 0) "That’s my day" else if (left < spec.count) "Write $left more" else "Write $left ${Say.many(left, "target")}",
            Modifier.padding(start = 20.dp, end = 20.dp, bottom = if (closed) page.bottom + 6.dp else if (short) 8.dp else 10.dp),
            enabled = left == 0, height = if (closed) 60.dp else if (short) 48.dp else 54.dp
        ) { finish() }
    }
}

@Composable
private fun Line(
    index: Int, text: String, good: Boolean, tall: Dp, modifier: Modifier, last: Boolean, onNext: () -> Unit, onChange: (String) -> Unit
) {
    val back by animateColorAsState(if (good) Hue.Leaf else Hue.High, label = "number")
    BasicTextField(
        value = text, onValueChange = onChange,
        modifier = modifier.fillMaxWidth().semantics { contentDescription = "Target ${index + 1}" },
        textStyle = Type.of(17.0, 580, 1.3).copy(color = Hue.Snow), singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences, imeAction = if (last) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = KeyboardActions(onNext = { onNext() }, onDone = { onNext() }),
        cursorBrush = SolidColor(Hue.Sun),
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().height(tall).background(Hue.Raised, RoundedCornerShape(if (tall < 50.dp) 17.dp else 20.dp))
                    .padding(start = if (tall < 50.dp) 9.dp else 13.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(30.dp).background(back, CircleShape), contentAlignment = Alignment.Center) {
                    if (good) Sym(R.drawable.ic_check, 21.dp, Hue.OnLeaf)
                    else Text("${index + 1}", style = Type.of(15.0, 680, 1.0), color = Hue.Snow)
                }
                Spacer(Modifier.width(13.dp))
                Box(Modifier.weight(1f)) {
                    if (text.isEmpty()) Text(HINTS[index], style = Type.of(17.0, 540, 1.3), color = Hue.Snow50, maxLines = 1)
                    inner()
                }
            }
        }
    )
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/ring/TypeStep.kt`

```kotlin
package com.amrit.jaago.ui.ring

import android.icu.text.BreakIterator
import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.amrit.jaago.challenge.TypingChallenge
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.ui.kit.Buzz
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill
import kotlinx.coroutines.delay
import java.text.Normalizer

/** Takes the copy and paste menu away. */
private object NoMenu : TextToolbar {
    override val status = TextToolbarStatus.Hidden
    override fun hide() = Unit
    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) = Unit
}

/** Letters typed past a mistake before the keyboard stops taking more. */
private const val SLACK = 6

/** More than a long word at once can only be a paste. */
private const val PASTE = 24

/** Where the text begins on a page of a given height, in units. */
internal fun typingTop(height: Float): Float = 300f - (800f - height).coerceIn(0f, 160f) * .9f

/**
 * A paragraph to type. The paragraph itself is the text field: what is typed
 * turns bright, what is wrong turns red and has to be taken back.
 */
@Composable
internal fun TypeStep(
    spec: ChallengeSpec.Typing,
    strict: Boolean,
    loud: Boolean,
    onTouch: () -> Unit,
    onNoKeyboard: () -> Unit,
    onSolved: () -> Unit
) {
    val page = LocalPage.current
    val view = LocalView.current
    val luck = LocalLuck.current
    val still = LocalStill.current
    val keyboard = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val pretend = LocalPretend.current
    val passages = remember { pretend.passage?.let { listOf(it) } ?: TypingChallenge.draw(spec.difficulty, spec.count, luck) }
    var number by remember { mutableIntStateOf(0) }
    var field by remember { mutableStateOf(TextFieldValue(pretend.typed.orEmpty())) }
    var stuck by remember { mutableStateOf(false) }
    val passage = passages[number]
    val typed = remember(field.text) { Normalizer.normalize(field.text, Normalizer.Form.NFC) }
    val good = TypingChallenge.correctPrefixLength(typed, passage, strict)
    val done = TypingChallenge.isComplete(typed, passage, strict)
    val focus = remember { FocusRequester() }

    fun open() {
        runCatching { focus.requestFocus() }
        keyboard?.show()
    }
    LaunchedEffect(Unit) {
        delay(if (still) 0 else 260)
        open()
        // On some phones the keyboard misses the first call above the lock screen.
        repeat(3) { delay(900); if (keyboardClosed(view)) open() }
        delay(7000)
        if (keyboardClosed(view) && field.text.isEmpty()) stuck = true
    }
    LaunchedEffect(done, number) {
        if (!done) return@LaunchedEffect
        Buzz.yes(view)
        delay(380)
        if (number >= passages.lastIndex) onSolved() else {
            number++
            field = TextFieldValue("")
        }
    }

    val scroll = rememberScrollState()
    var laid by remember { mutableStateOf<TextLayoutResult?>(null) }
    val caret = minOf(typed.length, passage.length)
    // Keep the line being typed in sight, with the one before it. The room counts too:
    // the keyboard takes its part of the screen only after the text has been laid out.
    LaunchedEffect(caret, laid, scroll.maxValue) {
        val l = laid ?: return@LaunchedEffect
        if (caret > l.layoutInput.text.length) return@LaunchedEffect
        val to = l.getLineTop((l.getLineForOffset(caret) - 1).coerceAtLeast(0)).toInt()
        if (still) scroll.scrollTo(to) else scroll.animateScrollTo(to)
    }

    Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { open() } }) {
        // The real text field, out of sight. It sits outside the scrolling text,
        // so that the system does not scroll to it.
        CompositionLocalProvider(LocalTextToolbar provides NoMenu) {
            BasicTextField(
                value = field,
                onValueChange = { new ->
                    val before = field.text
                    onTouch()
                    val text = Normalizer.normalize(new.text, Normalizer.Form.NFC)
                    val tooFar = text.length > before.length &&
                        text.length > TypingChallenge.correctPrefixLength(text, passage, strict) + SLACK
                    when {
                        done -> Unit
                        new.text.length - before.length > PASTE -> Buzz.no(view)
                        tooFar -> Buzz.no(view)
                        // The caret always stays at the end, wherever the keyboard wants it.
                        else -> field = new.copy(selection = TextRange(new.text.length))
                    }
                },
                modifier = Modifier.size(2.dp).graphicsLayer { alpha = 0f }.focusRequester(focus)
                    .semantics { contentDescription = "Type this: $passage" },
                keyboardOptions = KeyboardOptions(KeyboardCapitalization.None, false, KeyboardType.Text, ImeAction.None)
            )
        }
        Column(Modifier.fillMaxSize().imePadding().padding(top = typingTop(page.height.value).dp)) {
            StepHead(
                left = when {
                    good < typed.length -> "Delete back to the red letter"
                    loud -> "Loud again. Go on and it gets quieter"
                    passages.size > 1 -> "Paragraph ${number + 1} of ${passages.size}"
                    else -> "Type it out"
                },
                right = spec.difficulty.title,
                alert = good < typed.length || loud
            )
            Spacer(Modifier.height(9.dp))
            Box(Modifier.weight(1f).fillMaxWidth().softEdges(scroll).padding(horizontal = 21.dp).verticalScroll(scroll)) {
                val bright = edge(passage, good)
                val wrong = edge(passage, caret).coerceAtLeast(bright)
                Text(
                    buildAnnotatedString {
                        append(passage)
                        addStyle(SpanStyle(color = Hue.Snow), 0, bright)
                        addStyle(SpanStyle(color = Hue.Rose, background = Hue.Rose.copy(alpha = .2f)), bright, wrong)
                        addStyle(SpanStyle(color = Hue.Snow.copy(alpha = .42f)), wrong, passage.length)
                    },
                    // Three units inside what scrolls, or the caret at the start of a line is cut in half.
                    Modifier.fillMaxWidth().padding(start = 3.dp, end = 3.dp, bottom = 12.dp).drawBehind {
                        val l = laid ?: return@drawBehind
                        if (caret > l.layoutInput.text.length || done) return@drawBehind
                        val c = l.getCursorRect(caret)
                        val u = 1.dp.toPx()
                        val middle = (c.top + c.bottom) / 2
                        drawRoundRect(Hue.Sun, Offset(c.left - 1.9f * u, middle - 13 * u), Size(2.6f * u, 26 * u), CornerRadius(1.3f * u))
                    },
                    style = Type.of(20.5, 600, 1.36, -.012).copy(lineBreak = LineBreak.Simple), onTextLayout = { laid = it }
                )
            }
            if (stuck) Text(
                "No keyboard? Solve maths instead",
                Modifier.padding(horizontal = 24.dp, vertical = 14.dp).tap("Solve maths instead", onClick = onNoKeyboard),
                style = Type.of(16.0, 620, 1.3), color = Hue.Sun
            )
            val share by animateFloatAsState(good / passage.length.toFloat(), label = "typed")
            Canvas(Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp).fillMaxWidth().height(6.dp)) {
                val r = CornerRadius(size.height / 2)
                drawRoundRect(Hue.Raised, cornerRadius = r)
                if (share > 0f) drawRoundRect(
                    Brush.horizontalGradient(listOf(Hue.Dawn, Hue.Sun)), size = Size(maxOf(size.height, size.width * share), size.height), cornerRadius = r
                )
            }
            // Without the keyboard the line must not lie on the edge of the screen.
            if (WindowInsets.ime.getBottom(density) == 0) Spacer(Modifier.height(page.bottom))
        }
    }
}

/** Lines come and go softly at the edges of a scrolling text instead of being cut in half. */
private fun Modifier.softEdges(scroll: ScrollState): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
        drawContent()
        val foot = 30.dp.toPx()
        val below = ((scroll.maxValue - scroll.value) / foot).coerceIn(0f, 1f)
        if (below > 0f) drawRect(
            Brush.verticalGradient(listOf(Color.Black, Color.Black.copy(alpha = 1f - below)), size.height - foot, size.height),
            Offset(0f, size.height - foot), Size(size.width, foot), blendMode = BlendMode.DstIn
        )
        val head = 9.dp.toPx()
        val above = (scroll.value / head).coerceIn(0f, 1f)
        if (above > 0f) drawRect(
            Brush.verticalGradient(listOf(Color.Black.copy(alpha = 1f - above), Color.Black), 0f, head),
            Offset.Zero, Size(size.width, head), blendMode = BlendMode.DstIn
        )
    }

internal fun keyboardClosed(view: View): Boolean =
    ViewCompat.getRootWindowInsets(view)?.isVisible(WindowInsetsCompat.Type.ime()) == false

/** [at], or the end of the letter it falls into: Indian scripts build one letter from several characters. */
private fun edge(text: String, at: Int): Int {
    if (at <= 0 || at >= text.length) return at.coerceIn(0, text.length)
    if (text[at].code < 0x300 && text[at - 1].code < 0x300) return at
    val letters = BreakIterator.getCharacterInstance().apply { setText(text) }
    return if (letters.isBoundary(at)) at else letters.following(at).coerceIn(0, text.length)
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/scan/Eyes.kt`

```kotlin
package com.amrit.jaago.ui.scan

import android.content.Context
import android.util.Log
import androidx.core.content.ContextCompat
import com.amrit.jaago.model.Item
import com.amrit.jaago.vision.Closeness
import com.amrit.jaago.vision.Fault
import com.amrit.jaago.vision.PlaceReader
import com.amrit.jaago.vision.Sight
import com.amrit.jaago.vision.ThingReader
import com.amrit.jaago.vision.faultOf
import com.amrit.jaago.vision.likeness

/** Pictures in a row that could not be looked at before the way out opens. */
private const val PATIENCE = 3

/**
 * Compares what the camera sees with the evening's [picture]. [seen] says how near it
 * is, 1 being the place itself, and whether it is too dark to tell. [seen] and
 * [failed] are called on the main thread.
 */
internal fun placeEye(context: Context, picture: String, seen: (near: Float, dark: Boolean) -> Unit, failed: () -> Unit): Eye {
    val main = ContextCompat.getMainExecutor(context)
    val closeness = Closeness()
    var reader: PlaceReader? = null
    var evening: FloatArray? = null
    var trouble = 0
    return SquareEye(gone = { reader?.close() }) { square ->
        try {
            val r = reader ?: PlaceReader(context).also { reader = it }
            val then = evening ?: r.read(checkNotNull(Spots.load(context, picture)) { "The picture is gone" }).also { evening = it }
            val near = closeness.after(likeness(r.read(square), then))
            val dark = faultOf(square) == Fault.DARK
            trouble = 0
            main.execute { seen(near, dark) }
        } catch (t: Throwable) {
            Log.w("AriseEye", "Could not compare the place", t)
            if (++trouble == PATIENCE) main.execute(failed)
        }
    }
}

/** Looks for the [wanted] thing. [seen] gets the best sight of it in every picture. */
internal fun thingEye(context: Context, wanted: () -> Item?, seen: (Sight) -> Unit, failed: () -> Unit): Eye {
    val main = ContextCompat.getMainExecutor(context)
    var reader: ThingReader? = null
    var trouble = 0
    return SquareEye(gone = { reader?.close() }) { square ->
        val item = wanted() ?: return@SquareEye
        try {
            val r = reader ?: ThingReader(context).also { reader = it }
            val sight = r.look(square, listOf(item)).first()
            trouble = 0
            main.execute { seen(sight) }
        } catch (t: Throwable) {
            Log.w("AriseEye", "Could not look for the thing", t)
            if (++trouble == PATIENCE) main.execute(failed)
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/scan/Lens.kt`

```kotlin
package com.amrit.jaago.ui.scan

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Page
import com.amrit.jaago.ui.kit.Sym
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.scene.LocalStill

internal val LAMP = 68.dp

/** The room the words at the very bottom need. */
internal val FOOT = 62.dp

/** The camera on a page: whether it may be used, whether it opened, and its lamp. */
@Stable
class Lens(val leave: CameraLeave) {
    val torch = Torch()
    var broken by mutableStateOf(false)
    internal var asked by mutableStateOf(false)
    val sees: Boolean get() = leave.granted && !broken
}

@Composable
internal fun rememberLens(leave: CameraLeave): Lens {
    val lens = remember(leave) { Lens(leave) }
    LaunchedEffect(lens) {
        if (!leave.granted) {
            lens.asked = true
            leave.request()
        }
    }
    return lens
}

/** What to say and do instead of a picture. [why] ends "Arise needs the camera …". */
@Composable
internal fun LensTrouble(lens: Lens, why: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            if (lens.broken) "The camera would not open. Another app may be using it."
            else "Arise needs the camera $why. Choose “While using the app”. Nothing it sees leaves your phone.",
            style = Type.of(16.0, 520, 1.4, align = TextAlign.Center), color = Hue.Snow
        )
        Spacer(Modifier.height(18.dp))
        BigButton(if (lens.broken) "Try again" else "Allow the camera") {
            if (lens.broken) lens.broken = false else lens.leave.request()
        }
        if (!lens.broken && lens.asked) {
            Spacer(Modifier.height(10.dp))
            BigButton("Open the app’s settings", tint = Tint.QUIET) { Perms.openAppDetails(context) }
        }
    }
}

@Composable
internal fun Lamp(torch: Torch, modifier: Modifier = Modifier, size: Dp = LAMP) {
    val back by animateColorAsState(if (torch.on) Hue.Sun else Color(0xB30A1820), label = "torch")
    Box(
        modifier.size(size).tap(if (torch.on) "Torch off" else "Torch on", dip = .92f) { torch.toggle() }
            .background(back, CircleShape),
        contentAlignment = Alignment.Center
    ) { Sym(R.drawable.ic_flashlight_on_fill, size * .44f, if (torch.on) Hue.OnSun else Hue.Snow, "Torch") }
}

/** What is drawn on the square window. */
internal sealed interface Aim {
    /** Its frame fills with light, all the way round at 1. */
    class Fill(val share: Float) : Aim

    /** A box around what was seen, all four sides as parts of the window; or nothing yet. */
    class Mark(val box: Rect?) : Aim
}

/** How large the window can be, in units, so that [under] still fits between it and the words at the foot. */
internal fun windowSide(page: Page, top: Dp, under: Dp): Dp = minOf(312.dp, page.height - page.bottom - FOOT - under - top - 30.dp)

/**
 * A page with the camera in a large square window. The window shows all the camera
 * sees from side to side, and exactly what is shown is what [eye] gets to see.
 */
@Composable
internal fun SquareLens(
    title: String,
    sub: String,
    mood: ScanMood,
    aim: Aim,
    why: String,
    eye: (Context) -> Eye,
    onFailure: () -> Unit,
    leave: CameraLeave = rememberCameraLeave(),
    alert: Boolean = false,
    /** What stands below the window, next to the lamp, and how much room it takes. */
    under: Dp = LAMP,
    beside: (@Composable () -> Unit)? = null,
    foot: @Composable BoxScope.() -> Unit
) {
    val page = LocalPage.current
    val lens = rememberLens(leave)
    val top = page.top * .7f + page.height * .266f
    val side = windowSide(page, top, under)
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().padding(top = page.top * .8f + page.height * .14f, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val ink by animateColorAsState(if (alert) Hue.Rose else Hue.Snow70, label = "sub")
            // A short phone has room for two lines below it only if it is smaller.
            val size = if (title.length > 20) 24.0 else if (page.height < 700.dp) 26.0 else 30.0
            Text(title, style = Type.of(size, 660, 1.12, -.03, align = TextAlign.Center), color = Hue.Snow, maxLines = 2)
            Spacer(Modifier.height(if (page.height < 700.dp) 3.dp else 6.dp))
            Text(sub, style = Type.of(15.0, 500, 1.35, align = TextAlign.Center), color = ink)
        }
        if (lens.sees) {
            Box(Modifier.align(Alignment.TopCenter).padding(top = top).size(side)) {
                LiveCamera(
                    lens.torch, Modifier.fillMaxSize().clip(RoundedCornerShape(30.dp)).background(Color(0xFF0A1014)),
                    onFailure = { lens.broken = true; onFailure() }, eye = eye
                )
                WindowFrame(mood, aim, Modifier.fillMaxSize())
            }
            Row(
                Modifier.align(Alignment.TopCenter).padding(top = top + side + 18.dp).width(312.dp).height(under),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) { beside?.invoke() }
                if (lens.torch.exists) Lamp(lens.torch, Modifier.padding(start = 12.dp), if (beside == null) LAMP else 60.dp)
                // Without anything beside it the lamp stands in the middle.
                if (beside == null) Spacer(Modifier.weight(1f))
            }
        } else LensTrouble(lens, why, Modifier.align(Alignment.Center).padding(horizontal = 24.dp))
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 12.dp),
            contentAlignment = Alignment.Center
        ) { foot() }
    }
}

@Composable
private fun WindowFrame(mood: ScanMood, aim: Aim, modifier: Modifier) {
    val still = LocalStill.current
    val share by animateFloatAsState(
        if (aim is Aim.Fill) (if (mood == ScanMood.FOUND) 1f else aim.share) else 0f, if (still) snap() else spring(.8f, 90f), label = "share"
    )
    val frame by animateColorAsState(
        when (mood) {
            ScanMood.LOOKING -> Color(0xFFFFF6E2)
            ScanMood.WRONG -> Hue.Rose
            ScanMood.FOUND -> Hue.Leaf
        }, label = "frame"
    )
    Canvas(modifier) {
        val u = 1.dp.toPx()
        val w = Rect(0f, 0f, size.width, size.height)
        when (aim) {
            is Aim.Fill -> {
                val all = PathMeasure().apply { setPath(round(w, 30 * u), false) }
                drawPath(round(w, 30 * u), Hue.Snow.copy(alpha = .38f), style = Stroke(3 * u))
                if (share > .005f) {
                    val lit = Path()
                    all.getSegment(0f, all.length * share.coerceIn(0f, 1f), lit, true)
                    drawPath(lit, if (mood == ScanMood.FOUND) Hue.Leaf else Hue.Sun, style = Stroke(8 * u, cap = StrokeCap.Round))
                }
            }
            is Aim.Mark -> {
                corners(w, 30 * u, u, frame)
                aim.box?.let { b ->
                    val box = Rect(
                        w.width * b.left.coerceIn(.02f, .98f), w.height * b.top.coerceIn(.02f, .98f),
                        w.width * b.right.coerceIn(.02f, .98f), w.height * b.bottom.coerceIn(.02f, .98f)
                    )
                    val colour = if (mood == ScanMood.FOUND) Hue.Leaf else Hue.Sun
                    val r = CornerRadius(minOf(18 * u, box.width / 3, box.height / 3))
                    drawRoundRect(colour.copy(alpha = .16f), box.topLeft, box.size, r)
                    drawRoundRect(colour, box.topLeft, box.size, r, Stroke(4 * u))
                }
            }
        }
    }
}

/** The frame as one line that starts at the top in the middle and goes round with the clock. */
private fun round(w: Rect, r: Float): Path = Path().apply {
    moveTo(w.center.x, w.top)
    lineTo(w.right - r, w.top)
    arcTo(Rect(w.right - 2 * r, w.top, w.right, w.top + 2 * r), 270f, 90f, false)
    lineTo(w.right, w.bottom - r)
    arcTo(Rect(w.right - 2 * r, w.bottom - 2 * r, w.right, w.bottom), 0f, 90f, false)
    lineTo(w.left + r, w.bottom)
    arcTo(Rect(w.left, w.bottom - 2 * r, w.left + 2 * r, w.bottom), 90f, 90f, false)
    lineTo(w.left, w.top + r)
    arcTo(Rect(w.left, w.top, w.left + 2 * r, w.top + 2 * r), 180f, 90f, false)
    close()
}

/** The four corners of a window, [r] round, for things that have to be held inside it. */
internal fun DrawScope.corners(w: Rect, r: Float, u: Float, color: Color) {
    val arm = 58 * u
    val p = Path().apply {
        moveTo(w.left, w.top + arm)
        lineTo(w.left, w.top + r)
        arcTo(Rect(w.left, w.top, w.left + 2 * r, w.top + 2 * r), 180f, 90f, false)
        lineTo(w.left + arm, w.top)
        moveTo(w.right - arm, w.top)
        lineTo(w.right - r, w.top)
        arcTo(Rect(w.right - 2 * r, w.top, w.right, w.top + 2 * r), 270f, 90f, false)
        lineTo(w.right, w.top + arm)
        moveTo(w.right, w.bottom - arm)
        lineTo(w.right, w.bottom - r)
        arcTo(Rect(w.right - 2 * r, w.bottom - 2 * r, w.right, w.bottom), 0f, 90f, false)
        lineTo(w.right - arm, w.bottom)
        moveTo(w.left + arm, w.bottom)
        lineTo(w.left + r, w.bottom)
        arcTo(Rect(w.left, w.bottom - 2 * r, w.left + 2 * r, w.bottom), 90f, 90f, false)
        lineTo(w.left, w.bottom - arm)
    }
    drawPath(p, color, style = Stroke(5.5f * u, cap = StrokeCap.Round))
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/scan/LiveCamera.kt`

```kotlin
package com.amrit.jaago.ui.scan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.amrit.jaago.vision.middleSquare
import com.google.mlkit.common.MlKit
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

/** Stands in for the camera in pictures and tests, where there is none. */
val LocalPretendCamera = staticCompositionLocalOf<(@Composable (Modifier) -> Unit)?> { null }

/** May we use the camera, and a way to ask. */
@Stable
class CameraLeave(granted: Boolean) {
    var granted by mutableStateOf(granted)
        internal set
    internal var ask: () -> Unit = {}

    fun request() {
        asking = true
        ask()
    }

    companion object {
        /**
         * Android's own question may be on top. The ringing screen reads this, so it
         * does not jump in front of the question before somebody could answer it.
         */
        @Volatile
        var asking = false
    }
}

@Composable
fun rememberCameraLeave(): CameraLeave {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val pretend = LocalPretendCamera.current
    fun allowed() = pretend != null ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    val leave = remember { CameraLeave(allowed()) }
    // It may have been switched on in the phone's settings meanwhile.
    LaunchedEffect(owner) { owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { leave.granted = allowed() } }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { leave.granted = it }
    leave.ask = { runCatching { launcher.launch(Manifest.permission.CAMERA) } }
    return leave
}

/** The flashlight next to the camera. */
@Stable
class Torch {
    internal var camera: Camera? = null
    var exists by mutableStateOf(false)
        internal set
    var on by mutableStateOf(false)
        private set

    fun toggle() {
        on = !on
        runCatching { camera?.cameraControl?.enableTorch(on) }
    }
}

/** Looks at the camera's pictures, one after the other, on a thread of its own. */
interface Eye {
    /** Colour pictures, or the camera's own format, which the code reader likes best. */
    val colour: Boolean

    /** Has to close the [frame] when it has seen enough of it. */
    fun look(frame: ImageProxy)

    fun close()
}

/** The back camera on the whole of [modifier], with somebody looking at what it sees. */
@Composable
fun LiveCamera(torch: Torch, modifier: Modifier = Modifier, onFailure: () -> Unit, eye: (Context) -> Eye) {
    val pretend = LocalPretendCamera.current
    if (pretend != null) {
        LaunchedEffect(Unit) { torch.exists = true }
        pretend(modifier)
        return
    }
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val failed by rememberUpdatedState(onFailure)
    val view = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            // Fades and slides together with the rest of the screen.
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    // When the last picture came. A camera that sends nothing is as good as a closed one.
    val last = remember { AtomicLong() }
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            last.set(SystemClock.elapsedRealtime())
            while (SystemClock.elapsedRealtime() - last.get() < SILENT_MS) delay(1000)
            Log.w(TAG, "No pictures from the camera")
            failed()
        }
    }

    DisposableEffect(owner) {
        val worker = Executors.newSingleThreadExecutor()
        var release: () -> Unit = {}
        var looking: Eye? = null
        var gone = false
        val waiting = ProcessCameraProvider.getInstance(context)
        waiting.addListener({
            if (gone) return@addListener
            try {
                val e = eye(context)
                looking = e
                // What is looked at has to be what is shown, so both pictures have the same shape.
                fun shape() = ResolutionSelector.Builder().setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                val sharp = ResolutionStrategy(
                    if (e.colour) Size(1280, 960) else Size(1280, 720), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                )
                val preview = Preview.Builder().setResolutionSelector(shape().build()).build()
                    .also { it.setSurfaceProvider(view.surfaceProvider) }
                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(shape().setResolutionStrategy(sharp).build())
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .apply { if (e.colour) setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888) }
                    .build()
                analysis.setAnalyzer(worker) { frame ->
                    last.set(SystemClock.elapsedRealtime())
                    e.look(frame)
                    last.set(SystemClock.elapsedRealtime())
                }
                val p = waiting.get()
                release = { p.unbind(preview, analysis) }
                p.unbindAll()
                torch.camera = p.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis).also {
                    torch.exists = it.cameraInfo.hasFlashUnit()
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Could not open the camera", t)
                failed()
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            gone = true
            torch.camera = null
            // Not everything: two missions with the camera overlap for a moment, and by now it belongs to the next.
            runCatching { release() }
            // After the picture that is being looked at, not under its feet.
            worker.execute { runCatching { looking?.close() } }
            worker.shutdown()
        }
    }
    AndroidView(factory = { view }, modifier = modifier)
}

/** Reads every barcode and QR code. [found] can fire many times a second. Everything happens on the phone. */
internal fun codeEye(context: Context, found: (value: String, format: String) -> Unit): Eye = CodeEye(scanner(context), found)

private class CodeEye(private val scanner: BarcodeScanner, private val found: (String, String) -> Unit) : Eye {
    override val colour = false

    override fun look(frame: ImageProxy) {
        val image = frame.image ?: return frame.close()
        scanner.process(InputImage.fromMediaImage(image, frame.imageInfo.rotationDegrees))
            .addOnSuccessListener { codes ->
                codes.firstOrNull { !it.rawValue.isNullOrBlank() }?.let { found(it.rawValue.orEmpty(), formatName(it.format)) }
            }
            .addOnFailureListener { Log.w(TAG, "Scan failed", it) }
            .addOnCompleteListener { frame.close() }
    }

    override fun close() = scanner.close()
}

/** Gives the middle square of every picture, upright, to [seen], on the camera's own thread. */
internal class SquareEye(private val gone: () -> Unit = {}, private val seen: (Bitmap) -> Unit) : Eye {
    override val colour = true

    override fun look(frame: ImageProxy) {
        try {
            seen(middleSquare(frame.toBitmap(), frame.imageInfo.rotationDegrees))
        } catch (t: Throwable) {
            Log.w(TAG, "Could not look at the picture", t)
        } finally {
            frame.close()
        }
    }

    override fun close() = gone()
}

private fun scanner(context: Context): BarcodeScanner {
    val options = BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS).build()
    return try {
        BarcodeScanning.getClient(options)
    } catch (e: IllegalStateException) {
        // The process was started before the phone was first unlocked, so the
        // library has not set itself up yet.
        MlKit.initialize(context.applicationContext)
        BarcodeScanning.getClient(options)
    }
}

private fun formatName(format: Int): String = when (format) {
    Barcode.FORMAT_QR_CODE -> "QR code"
    Barcode.FORMAT_EAN_13 -> "EAN 13"
    Barcode.FORMAT_EAN_8 -> "EAN 8"
    Barcode.FORMAT_UPC_A -> "UPC A"
    Barcode.FORMAT_UPC_E -> "UPC E"
    Barcode.FORMAT_CODE_128 -> "Code 128"
    Barcode.FORMAT_CODE_39 -> "Code 39"
    Barcode.FORMAT_CODE_93 -> "Code 93"
    Barcode.FORMAT_CODABAR -> "Codabar"
    Barcode.FORMAT_ITF -> "ITF"
    Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
    Barcode.FORMAT_PDF417 -> "PDF417"
    Barcode.FORMAT_AZTEC -> "Aztec"
    else -> "Barcode"
}

private const val TAG = "AriseCamera"

/** No camera takes this long to open. */
private const val SILENT_MS = 12_000
```

---

## `app/src/main/java/com/amrit/jaago/ui/scan/ScanView.kt`

```kotlin
package com.amrit.jaago.ui.scan

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.scene.LocalStill

/** What the frame around the code says. */
enum class ScanMood { LOOKING, WRONG, FOUND }

/**
 * The whole screen is the camera. Used when a code is saved and again when it has
 * to be found in the morning. [foot] goes at the very bottom.
 */
@Composable
fun ScanView(
    title: String,
    sub: String,
    mood: ScanMood,
    onFailure: () -> Unit,
    onCode: (value: String, format: String) -> Unit,
    leave: CameraLeave = rememberCameraLeave(),
    foot: @Composable BoxScope.() -> Unit
) {
    val page = LocalPage.current
    val lens = rememberLens(leave)
    val found by rememberUpdatedState(onCode)

    Box(Modifier.fillMaxSize().background(Color(0xFF0A1014))) {
        val top = page.height * .365f
        // On a short phone the window gives way, so that the lamp and the words below it have room.
        val below = page.height - page.bottom - FOOT - LAMP - top
        val tall = minOf(270.dp, below - 44.dp)
        if (lens.sees) {
            LiveCamera(lens.torch, Modifier.fillMaxSize(), onFailure = { lens.broken = true; onFailure() }) { context ->
                codeEye(context) { value, format -> found(value, format) }
            }
            Finder(mood, top.value, tall.value)
        }
        Column(
            Modifier.fillMaxWidth().padding(top = page.top + page.height * .15f, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = Type.of(31.0, 660, 1.12, -.03, align = TextAlign.Center), color = Hue.Snow)
            Spacer(Modifier.height(6.dp))
            Text(sub, style = Type.of(15.0, 500, 1.35, align = TextAlign.Center), color = Hue.Snow.copy(alpha = .82f))
        }
        if (!lens.sees) LensTrouble(lens, "to read the code", Modifier.align(Alignment.Center).padding(horizontal = 24.dp))
        else if (lens.torch.exists) Lamp(
            lens.torch, Modifier.align(Alignment.TopCenter).padding(top = top + tall + minOf(58.dp, below - tall))
        )
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = page.bottom + 12.dp),
            contentAlignment = Alignment.Center
        ) { foot() }
    }
}

/** Darkens everything but a window, marks its corners, and sweeps a line of sun across it. */
@Composable
private fun Finder(mood: ScanMood, top: Float, tall: Float) {
    val still = LocalStill.current
    val sweep = if (still) .5f else {
        val t by rememberInfiniteTransition(label = "finder").animateFloat(
            0f, 1f, infiniteRepeatable(tween(2100, easing = LinearEasing), RepeatMode.Reverse), label = "sweep"
        )
        t
    }
    val frame by animateColorAsState(
        when (mood) {
            ScanMood.LOOKING -> Color(0xFFFFF6E2)
            ScanMood.WRONG -> Hue.Rose
            ScanMood.FOUND -> Hue.Leaf
        }, label = "frame"
    )
    Canvas(Modifier.fillMaxSize()) {
        val u = size.width / 360f
        val w = Rect(60 * u, top * u, 300 * u, (top + tall) * u)
        val hole = Path().apply { addRoundRect(RoundRect(w, CornerRadius(26 * u))) }
        clipPath(hole, ClipOp.Difference) { drawRect(Color(0xFF071015), alpha = .56f) }
        corners(w, 26 * u, u, frame)
        if (mood != ScanMood.FOUND) {
            val y = w.top + 26 * u + (w.height - 52 * u) * sweep
            drawRect(
                Brush.verticalGradient(listOf(Hue.Sun.copy(alpha = 0f), Hue.Sun.copy(alpha = .26f)), y - 26 * u, y),
                Offset(w.left + 15 * u, y - 26 * u), Size(w.width - 30 * u, 26 * u)
            )
            drawLine(Hue.Sun, Offset(w.left + 13 * u, y), Offset(w.right - 13 * u, y), 3 * u, StrokeCap.Round)
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/scan/Spots.kt`

```kotlin
package com.amrit.jaago.ui.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.Now
import java.io.File

/**
 * The pictures of the places to go to in the morning. Like the user's other pictures
 * they stay in the locked part of the phone and are read again only by this app.
 */
object Spots {

    private const val FOLDER = "spots"

    fun file(context: Context, name: String): File? {
        if (name.isBlank() || !AlarmStore.isUnlocked(context)) return null
        return File(File(context.filesDir, FOLDER), name).takeIf { it.exists() }
    }

    fun load(context: Context, name: String): Bitmap? =
        runCatching { file(context, name)?.let { BitmapFactory.decodeFile(it.absolutePath) } }.getOrNull()

    /** Keeps a picture and forgets those that no alarm uses any more, [draft] included. */
    fun keep(context: Context, square: Bitmap, draft: Alarm?): String? = runCatching {
        val folder = File(context.filesDir, FOLDER).apply { mkdirs() }
        val used = (AlarmStore.all() + listOfNotNull(AlarmStore.template(), draft)).flatMap { it.challenges }
            .filterIsInstance<ChallengeSpec.PhotoSpot>().map { it.picture }.toSet()
        folder.listFiles()?.filter { it.name !in used }?.forEach { it.delete() }
        val name = "s${Now.millis()}.jpg"
        File(folder, name).outputStream().use { square.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        name
    }.onFailure { Log.w("AriseSpots", "Could not keep the picture", it) }.getOrNull()
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/scene/Dawn.kt`

```kotlin
package com.amrit.jaago.ui.scene

import androidx.compose.ui.graphics.Color
import com.amrit.jaago.R

/**
 * The six landscapes the app can show. Himalaya is always open;
 * the rest unlock every seven mornings in a row.
 */
enum class Dawn(
    val title: String,
    val subtitle: String,
    val morningsNeeded: Int,
    internal val phases: List<Phase>
) {
    HIMALAYA(
        "Himalaya",
        "Fold mountains, raised where two plates collide",
        0,
        listOf(
            Phase(R.drawable.him_sky_night, R.drawable.him_land_night, Color(0xFF07131A), Color(0xFFFFF7E4), Color(0xFFF3E5C8), Color(0xFF8F9EAB)),
            Phase(R.drawable.him_sky_first, R.drawable.him_land_first, Color(0xFF07131F), Color(0xFFFFF9EA), Color(0xFFFFE9C6), Color(0xFFF39A62)),
            Phase(R.drawable.him_sky_civil, R.drawable.him_land_civil, Color(0xFF0A1820), Color(0xFFFFFDF5), Color(0xFFFFF1DA), Color(0xFFFFC9A0)),
            Phase(R.drawable.him_sky_sunrise, R.drawable.him_land_sunrise, Color(0xFF0D1C23), Color(0xFF17324A), Color(0xFF2B3F56), Color(0xFF8B6B60)),
            Phase(R.drawable.him_sky_morning, R.drawable.him_land_morning, Color(0xFF0E2026), Color(0xFF0F3A55), Color(0xFF1B4C68), Color(0xFF7FA0AC)),
            Phase(R.drawable.him_sky_day, R.drawable.him_land_day, Color(0xFF0F2228), Color(0xFF0F3C5C), Color(0xFF1C5070), Color(0xFF86A9B6)),
            Phase(R.drawable.him_sky_dusk, R.drawable.him_land_dusk, Color(0xFF12131F), Color(0xFFFFF2E2), Color(0xFFFFD9C4), Color(0xFFC9828C))
        )
    ),
    KANYA(
        "Kanyakumari",
        "The southern tip of mainland India",
        7,
        listOf(
            Phase(R.drawable.kan_sky_night, R.drawable.kan_land_night, Color(0xFF06101A), Color(0xFFFFF7E4), Color(0xFFF3E5C8), Color(0xFF8898A6)),
            Phase(R.drawable.kan_sky_first, R.drawable.kan_land_first, Color(0xFF081520), Color(0xFFFFF9EA), Color(0xFFFFE6C0), Color(0xFFF09060)),
            Phase(R.drawable.kan_sky_civil, R.drawable.kan_land_civil, Color(0xFF0C1E28), Color(0xFFFFFDF5), Color(0xFFFFF0D6), Color(0xFFFFC494)),
            Phase(R.drawable.kan_sky_sunrise, R.drawable.kan_land_sunrise, Color(0xFF10242E), Color(0xFF16304A), Color(0xFF2A3E56), Color(0xFF8A6A5E)),
            Phase(R.drawable.kan_sky_morning, R.drawable.kan_land_morning, Color(0xFF102830), Color(0xFF0E3854), Color(0xFF1A4A66), Color(0xFF7E9EAA)),
            Phase(R.drawable.kan_sky_morning, R.drawable.kan_land_morning, Color(0xFF122A32), Color(0xFF0E3A5A), Color(0xFF1B4E6E), Color(0xFF84A6B4)),
            Phase(R.drawable.kan_sky_dusk, R.drawable.kan_land_dusk, Color(0xFF101420), Color(0xFFFFF0DE), Color(0xFFFFD6C0), Color(0xFFC67E8A))
        )
    ),
    THAR(
        "Thar",
        "The Great Indian Desert",
        14,
        listOf(
            Phase(R.drawable.thr_sky_night, R.drawable.thr_land_night, Color(0xFF0A0E18), Color(0xFFFFF6E0), Color(0xFFF0E2C4), Color(0xFF8A94A2)),
            Phase(R.drawable.thr_sky_first, R.drawable.thr_land_first, Color(0xFF10141E), Color(0xFFFFF8E6), Color(0xFFFFE4BC), Color(0xFFE88C5C)),
            Phase(R.drawable.thr_sky_civil, R.drawable.thr_land_civil, Color(0xFF141C22), Color(0xFFFFFCF0), Color(0xFFFFEED2), Color(0xFFFFBE90)),
            Phase(R.drawable.thr_sky_sunrise, R.drawable.thr_land_sunrise, Color(0xFF1A2228), Color(0xFF1A3048), Color(0xFF2E3E52), Color(0xFF8E6E5A)),
            Phase(R.drawable.thr_sky_morning, R.drawable.thr_land_morning, Color(0xFF1A2630), Color(0xFF123654), Color(0xFF1E4864), Color(0xFF809CA8)),
            Phase(R.drawable.thr_sky_day, R.drawable.thr_land_day, Color(0xFF1C2832), Color(0xFF12385A), Color(0xFF1E4C6C), Color(0xFF88A4B2)),
            Phase(R.drawable.thr_sky_dusk, R.drawable.thr_land_dusk, Color(0xFF14121E), Color(0xFFFFF0DC), Color(0xFFFFD4BC), Color(0xFFC47C88))
        )
    ),
    GHATS(
        "Western Ghats",
        "UNESCO World Heritage since 2012",
        21,
        listOf(
            Phase(R.drawable.gha_sky_night, R.drawable.gha_land_night, Color(0xFF061210), Color(0xFFF8F4E0), Color(0xFFE8E0C4), Color(0xFF7C9496)),
            Phase(R.drawable.gha_sky_first, R.drawable.gha_land_first, Color(0xFF081618), Color(0xFFFFF8E6), Color(0xFFFFE6C2), Color(0xFFE89462)),
            Phase(R.drawable.gha_sky_civil, R.drawable.gha_land_civil, Color(0xFF0C1E1C), Color(0xFFFFFCF2), Color(0xFFF8F0D8), Color(0xFFD0C4A0)),
            Phase(R.drawable.gha_sky_sunrise, R.drawable.gha_land_sunrise, Color(0xFF102420), Color(0xFF183248), Color(0xFF2C4050), Color(0xFF7A7060)),
            Phase(R.drawable.gha_sky_morning, R.drawable.gha_land_morning, Color(0xFF102824), Color(0xFF103852), Color(0xFF1C4A60), Color(0xFF6C9A8C)),
            Phase(R.drawable.gha_sky_day, R.drawable.gha_land_day, Color(0xFF122A26), Color(0xFF103A58), Color(0xFF1E4E66), Color(0xFF74A290)),
            Phase(R.drawable.gha_sky_dusk, R.drawable.gha_land_dusk, Color(0xFF10121A), Color(0xFFFFF0DE), Color(0xFFFFD8C2), Color(0xFFB4808C))
        )
    ),
    RANN(
        "White Rann",
        "Kutch\u2019s salt marsh under a full moon",
        28,
        listOf(
            Phase(R.drawable.ran_sky_night, R.drawable.ran_land_night, Color(0xFF080E18), Color(0xFFF8F4EE), Color(0xFFE8E4DE), Color(0xFF8A90A0)),
            Phase(R.drawable.ran_sky_first, R.drawable.ran_land_first, Color(0xFF0C1420), Color(0xFFFFF8EA), Color(0xFFFFE6C4), Color(0xFFE89060)),
            Phase(R.drawable.ran_sky_civil, R.drawable.ran_land_civil, Color(0xFF101C26), Color(0xFFFFFCF4), Color(0xFFF8F2E0), Color(0xFFD0C8AA)),
            Phase(R.drawable.ran_sky_sunrise, R.drawable.ran_land_sunrise, Color(0xFF16222C), Color(0xFF183048), Color(0xFF2C3E54), Color(0xFF887868)),
            Phase(R.drawable.ran_sky_morning, R.drawable.ran_land_morning, Color(0xFF162830), Color(0xFF103854), Color(0xFF1C4A66), Color(0xFF7E9EAC)),
            Phase(R.drawable.ran_sky_day, R.drawable.ran_land_day, Color(0xFF182A34), Color(0xFF123A5C), Color(0xFF1E4E6E), Color(0xFF86A6B6)),
            Phase(R.drawable.ran_sky_dusk, R.drawable.ran_land_dusk, Color(0xFF121220), Color(0xFFFFF0E0), Color(0xFFFFD6C0), Color(0xFFC0808C))
        )
    ),
    HANLE(
        "Hanle, Ladakh",
        "India\u2019s first dark sky reserve",
        35,
        listOf(
            Phase(R.drawable.han_sky_night, R.drawable.han_land_night, Color(0xFF060C14), Color(0xFFF4F0E4), Color(0xFFE4DEC6), Color(0xFF8088A0)),
            Phase(R.drawable.han_sky_first, R.drawable.han_land_first, Color(0xFF0A121C), Color(0xFFFFF8E8), Color(0xFFFFE4BE), Color(0xFFE48C5A)),
            Phase(R.drawable.han_sky_civil, R.drawable.han_land_civil, Color(0xFF0E1A22), Color(0xFFFFFCF2), Color(0xFFF6EED4), Color(0xFFCCC09E)),
            Phase(R.drawable.han_sky_sunrise, R.drawable.han_land_sunrise, Color(0xFF142028), Color(0xFF162E46), Color(0xFF2A3C52), Color(0xFF866C5C)),
            Phase(R.drawable.han_sky_morning, R.drawable.han_land_morning, Color(0xFF14262E), Color(0xFF0E3650), Color(0xFF1A4862), Color(0xFF7C9AA8)),
            Phase(R.drawable.han_sky_day, R.drawable.han_land_day, Color(0xFF162830), Color(0xFF103858), Color(0xFF1C4C6A), Color(0xFF82A2B2)),
            Phase(R.drawable.han_sky_dusk, R.drawable.han_land_dusk, Color(0xFF0E1018), Color(0xFFF8EED8), Color(0xFFFFD2B8), Color(0xFFB87C86))
        )
    );

    companion object {
        fun byName(name: String?): Dawn = entries.firstOrNull { it.name == name } ?: HIMALAYA
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/scene/Numerals.kt`

```kotlin
package com.amrit.jaago.ui.scene

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.amrit.jaago.R

/**
 * The huge clock numerals. Their height never changes; the width axis of the
 * typeface stretches or narrows them until they fill the line exactly.
 */
class Numerals(context: Context) {

    private val face: Typeface = ResourcesCompat.getFont(context, R.font.arise_num) ?: Typeface.DEFAULT
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = face }

    /** Advance of each character, per em, at a few widths. Between them it is a straight line. */
    private class Widths(val byChar: Map<Char, FloatArray>)

    private val tables = HashMap<Int, Widths>()

    private fun table(weight: Int): Widths = tables.getOrPut(weight) {
        val map = CHARS.associateWith { FloatArray(STOPS.size) }
        paint.textSize = 200f
        STOPS.forEachIndexed { i, w ->
            setAxes(w, weight)
            CHARS.forEach { c -> map.getValue(c)[i] = paint.measureText(c.toString()) / 200f }
        }
        Widths(map)
    }

    private var axes = ""

    private fun setAxes(width: Float, weight: Int) {
        val wanted = "'wdth' $width, 'wght' $weight"
        if (wanted == axes) return
        // Setting the axes swaps the typeface for a derived one. Start from the
        // original each time, or the derivations would pile up.
        paint.typeface = face
        paint.fontVariationSettings = wanted
        axes = wanted
    }

    private fun advance(table: Widths, c: Char, width: Float): Float {
        val row = table.byChar[c] ?: table.byChar.getValue('0')
        val x = width.coerceIn(STOPS.first(), STOPS.last())
        var i = 0
        while (i < STOPS.size - 2 && x > STOPS[i + 1]) i++
        val t = (x - STOPS[i]) / (STOPS[i + 1] - STOPS[i])
        return row[i] + (row[i + 1] - row[i]) * t
    }

    private fun length(table: Widths, text: String, width: Float): Float =
        text.sumOf { (advance(table, it, width) + TRACKING).toDouble() }.toFloat() - TRACKING

    /** The width-axis value that makes [text] exactly [target] wide at [size]. */
    fun fit(text: String, size: Float, target: Float, weight: Int): Float {
        val t = table(weight)
        var lo = STOPS.first()
        var hi = STOPS.last()
        repeat(16) {
            val mid = (lo + hi) / 2
            if (length(t, text, mid) * size > target) hi = mid else lo = mid
        }
        return lo
    }

    /** Real length of [text] once fitted: very short texts cannot always fill the line. */
    fun measure(text: String, size: Float, target: Float, weight: Int): Float =
        length(table(weight), text, fit(text, size, target, weight)) * size

    fun draw(
        canvas: Canvas,
        text: String,
        left: Float,
        baseline: Float,
        size: Float,
        target: Float,
        weight: Int,
        shader: Shader?,
        alpha: Float = 1f,
        color: Int = 0xFFFFFFFF.toInt()
    ) {
        if (text.isEmpty() || alpha <= 0f) return
        val t = table(weight)
        val width = fit(text, size, target, weight)
        setAxes(width, weight)
        paint.textSize = size
        paint.shader = shader
        paint.color = color
        paint.alpha = (alpha * 255).toInt().coerceIn(0, 255)
        var x = left
        for (c in text) {
            canvas.drawText(c.toString(), x, baseline, paint)
            x += (advance(t, c, width) + TRACKING) * size
        }
        paint.shader = null
    }

    companion object {
        private const val CHARS = "0123456789:+-−×÷=.,()? %"
        private val STOPS = floatArrayOf(25f, 40f, 55f, 70f, 85f, 100f, 112f, 125f, 138f, 151f)
        private const val TRACKING = -.03f

        // hhea of the typeface, per em
        private const val ASCENT = .966f
        private const val DESCENT = .286f

        /** Where the digits stand for a block whose top edge is at [top]. */
        fun baseline(top: Float, size: Float, pad: Float): Float =
            top + pad + (.72f * size - (ASCENT + DESCENT) * size) / 2 + ASCENT * size

        fun gradient(top: Float, size: Float, pad: Float, colors: IntArray, stops: FloatArray): LinearGradient =
            LinearGradient(0f, top, 0f, top + 2 * pad + .72f * size, colors, stops, Shader.TileMode.CLAMP)
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/scene/Paintings.kt`

```kotlin
package com.amrit.jaago.ui.scene

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal object Paintings {

    private var loadedDawn: Dawn? = null
    private val skies = mutableStateMapOf<Int, ImageBitmap>()
    private val lands = mutableStateMapOf<Int, ImageBitmap>()

    fun sky(phase: Int): ImageBitmap? = skies[phase]
    fun land(phase: Int): ImageBitmap? = lands[phase]

    fun loadNow(context: Context, phase: Int) {
        ensureDawn()
        if (skies[phase] == null) skies[phase] = decode(context, PHASES[phase].sky)
        if (lands[phase] == null) lands[phase] = decode(context, PHASES[phase].land)
    }

    suspend fun load(context: Context, phase: Int) {
        ensureDawn()
        if (skies[phase] == null) {
            val image = withContext(Dispatchers.Default) { decode(context, PHASES[phase].sky) }
            skies[phase] = image
        }
        if (lands[phase] == null) {
            val image = withContext(Dispatchers.Default) { decode(context, PHASES[phase].land) }
            lands[phase] = image
        }
    }

    private fun ensureDawn() {
        val current = activeDawn
        if (loadedDawn != current) {
            skies.clear()
            lands.clear()
            loadedDawn = current
        }
    }

    private fun decode(context: Context, id: Int): ImageBitmap {
        val options = BitmapFactory.Options().apply { inScaled = false }
        val bitmap = BitmapFactory.decodeResource(context.resources, id, options)
        bitmap.prepareToDraw()
        return bitmap.asImageBitmap()
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/scene/Phases.kt`

```kotlin
package com.amrit.jaago.ui.scene

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import com.amrit.jaago.sky.Light

/** The seven lights the landscape was painted in, in the order the day goes. */
internal class Phase(
    val sky: Int,
    val land: Int,
    /** The colour the land sinks into, under lists and buttons. */
    val ground: Color,
    /** Numerals: top, middle, foot. */
    val top: Color,
    val middle: Color,
    val foot: Color
)

internal val PHASES: List<Phase> get() = activeDawn.phases

/** The dawn whose landscape is on screen right now. */
internal var activeDawn: Dawn = Dawn.HIMALAYA

/** Two neighbouring lights and how far we are between them. */
internal class Blend(light: Float) {
    private val wrapped = ((light % 7f) + 7f) % 7f
    val from: Int = wrapped.toInt().coerceIn(0, 6)
    val to: Int = (from + 1) % 7
    val t: Float = (wrapped - from).coerceIn(0f, 1f)

    val ground: Color get() = lerp(PHASES[from].ground, PHASES[to].ground, t)

    /**
     * Numeral colours. Where the ink turns from cream to dark or back, it turns
     * at once: half way would be a grey that vanishes against the sky.
     */
    fun numerals(): IntArray {
        val a = PHASES[from]
        val b = PHASES[to]
        val flips = from == 2 || from == 5
        val k = if (!flips) t else if (Light.wantsDarkInk(wrapped) == (from == 2)) 1f else 0f
        return intArrayOf(
            lerp(a.top, b.top, k).toArgb(), lerp(a.middle, b.middle, k).toArgb(), lerp(a.foot, b.foot, k).toArgb()
        )
    }
}

internal val NUMERAL_STOPS = floatArrayOf(0f, .5f, 1f)
```

---

## `app/src/main/java/com/amrit/jaago/ui/scene/Photos.kt`

```kotlin
package com.amrit.jaago.ui.scene

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * The user's own pictures. They stay in the ordinary, locked part of the phone:
 * before the first unlock after a restart they cannot be read, and the painted
 * landscape is shown instead.
 */
object Photos {

    private const val FOLDER = "wallpapers"
    private const val LONG_SIDE = 2400

    fun file(context: Context, id: String): File? {
        if (!id.startsWith(Alarm.PHOTO_PREFIX) || !AlarmStore.isUnlocked(context)) return null
        return File(File(context.filesDir, FOLDER), id.removePrefix(Alarm.PHOTO_PREFIX)).takeIf { it.exists() }
    }

    suspend fun load(context: Context, id: String): ImageBitmap? = withContext(Dispatchers.IO) {
        runCatching { file(context, id)?.let { BitmapFactory.decodeFile(it.absolutePath)?.asImageBitmap() } }.getOrNull()
    }

    /**
     * Copies a chosen picture into the app, the right way up and no larger than a
     * phone screen, so the original can be moved or deleted. Pictures that no
     * alarm uses any more are cleaned up.
     */
    suspend fun import(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val picture = decode(context, uri) ?: return@runCatching null
            val folder = File(context.filesDir, FOLDER).apply { mkdirs() }
            val used = AlarmStore.all().mapNotNull { it.photo?.removePrefix(Alarm.PHOTO_PREFIX) }.toSet() +
                setOfNotNull(AlarmStore.template()?.photo?.removePrefix(Alarm.PHOTO_PREFIX))
            folder.listFiles()?.filter { it.name !in used }?.forEach { it.delete() }
            val name = "w${System.currentTimeMillis()}.jpg"
            File(folder, name).outputStream().use { picture.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            Alarm.PHOTO_PREFIX + name
        }.onFailure { Log.w("ArisePhotos", "Could not copy the picture", it) }.getOrNull()
    }

    private fun decode(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= 28) {
            // Turns the picture upright by itself.
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val longest = maxOf(info.size.width, info.size.height)
                if (longest > LONG_SIDE) {
                    val k = LONG_SIDE.toFloat() / longest
                    decoder.setTargetSize(
                        (info.size.width * k).toInt().coerceAtLeast(1), (info.size.height * k).toInt().coerceAtLeast(1)
                    )
                }
            }
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > LONG_SIDE) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/scene/Scene.kt`

```kotlin
package com.amrit.jaago.ui.scene

import android.graphics.Bitmap
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.amrit.jaago.sky.Light
import com.amrit.jaago.ui.kit.Hue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** True when the phone asks for no animations, and while pictures are taken for tests. */
val LocalStill = staticCompositionLocalOf { false }

@Composable
fun rememberStill(): Boolean {
    val context = LocalContext.current
    return remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
}

/**
 * How the picture is composed on one screen, in design units (360 wide).
 * The dark that rises from the bottom goes through three points: y0 with a0,
 * y1 with a1, y2 with a2, and stays at a2 below.
 */
@Immutable
data class Look(
    val top: Float,
    val size: Float = 240f,
    val width: Float = 322f,
    val left: Float = 19f,
    val weight: Int = 620,
    val skyShift: Float = 0f,
    val landShift: Float = 0f,
    val y0: Float,
    val a0: Float = 0f,
    val y1: Float,
    val a1: Float,
    val y2: Float,
    val a2: Float = 1f,
    /** 1 shows the numerals, 0 sinks them behind the mountains. */
    val risen: Float = 1f
) {
    /** The same picture with its dark foot [by] units higher, for short phones. */
    fun lifted(by: Float): Look = if (by == 0f) this else copy(y0 = y0 - by, y1 = y1 - by, y2 = y2 - by)

    /** The whole picture [by] units higher. */
    fun raised(by: Float): Look = if (by == 0f) this else
        lifted(by).copy(top = top - by, skyShift = skyShift - by, landShift = landShift - by)

    companion object {
        val Home = Look(top = 150f, y0 = 390f, y1 = 488f, a1 = .74f, y2 = 587f)
        val Set = Look(top = 112f, y0 = 370f, y1 = 465f, a1 = .62f, y2 = 542f)
        val Ring = Look(top = 196f, y0 = 420f, y1 = 534f, a1 = .55f, y2 = 800f, a2 = .90f)
        val Mission = Look(
            top = 104f, size = 150f, width = 218f, left = 122f, weight = 640, landShift = -108f,
            y0 = 292f, y1 = 332f, a1 = .5f, y2 = 372f
        )
        val Typing = Look(
            top = 98f, size = 132f, width = 218f, left = 122f, weight = 640, landShift = -146f,
            y0 = 222f, y1 = 263f, a1 = .5f, y2 = 304f
        )
        /** A sun that fills up stands where the time was, high above the whole range. */
        val Sun = Look(
            top = 104f, size = 150f, width = 218f, left = 122f, weight = 640, risen = 0f,
            y0 = 0f, a0 = .10f, y1 = 416f, a1 = .55f, y2 = 624f, a2 = .94f
        )
        /** Little more than a hint of the mountains, behind a page full of other things. */
        val Dim = Look(
            top = 60f, skyShift = -150f, landShift = -150f, risen = 0f,
            y0 = 40f, a0 = .30f, y1 = 130f, a1 = .66f, y2 = 250f, a2 = .97f
        )
        val Morning = Look(top = 126f, y0 = 470f, y1 = 590f, a1 = .74f, y2 = 690f)
        val Ready = Look(
            top = 60f, skyShift = -150f, landShift = -150f, risen = 0f,
            y0 = 60f, a0 = .15f, y1 = 190f, a1 = .5f, y2 = 290f
        )
        val Mornings = Look(
            top = 86f, size = 190f, width = 150f, left = 20f, weight = 660, skyShift = -96f, landShift = -96f,
            y0 = 252f, y1 = 318f, a1 = .86f, y2 = 356f
        )

        fun mix(a: Look, b: Look, t: Float): Look {
            if (t >= 1f) return b
            fun m(x: Float, y: Float) = x + (y - x) * t
            return Look(
                m(a.top, b.top), m(a.size, b.size), m(a.width, b.width), m(a.left, b.left), b.weight,
                m(a.skyShift, b.skyShift), m(a.landShift, b.landShift),
                m(a.y0, b.y0), m(a.a0, b.a0), m(a.y1, b.y1), m(a.a1, b.a1), m(a.y2, b.y2), m(a.a2, b.a2),
                m(a.risen, b.risen)
            )
        }
    }
}

/** What one screen wants the landscape to be. */
@Immutable
data class Stage(
    val light: Float,
    val digits: String,
    val look: Look,
    /** Numerals of another kind sink and rise again instead of just changing. */
    val kind: String = "clock",
    /** Follow the light closely, for when a finger is moving the time. */
    val quick: Boolean = false,
    /** The user's own picture ("photo:..."), or null for the painting. */
    val photo: String? = null
)

/** The landscape that stays where it is while screens come and go above it. */
@Stable
class SceneState(first: Stage, private val still: Boolean = false) {

    private var from by mutableStateOf(first.look)
    private var to by mutableStateOf(first.look)
    private var travel by mutableFloatStateOf(1f)
    private var travelling: Job? = null
    private val lightAnim = Animatable(first.light)
    private val sink = Animatable(if (still) 0f else 1f)
    private var kind = first.kind

    /** Lives as long as the picture itself, so a screen that leaves takes no animation with it. */
    private var scope: CoroutineScope? = null

    var digits by mutableStateOf(first.digits)
        private set

    var photo by mutableStateOf(first.photo)
        private set

    /** The loaded [photo]; null while the painting is shown. */
    var picture by mutableStateOf<ImageBitmap?>(null)
        internal set

    val light: Float get() = lightAnim.value
    val look: Look get() = Look.mix(from, to, travel)

    /** 0 standing, 1 fully behind the mountains. */
    val sunk: Float get() = (sink.value + (1f - look.risen)).coerceIn(0f, 1f)

    /** Dark text on a bright sky, cream on a dark one or on a photo. */
    val darkInk: Boolean by derivedStateOf { picture == null && Light.wantsDarkInk(((light % 7f) + 7f) % 7f) }

    /** The colour the land sinks into right now. */
    val ground: Color get() = Blend(light).ground

    // How far the page has been scrolled up, in pixels. The dark at the foot goes with it.
    private var liftFrom by mutableFloatStateOf(0f)
    private var liftNow by mutableStateOf(NO_LIFT)
    internal val lift: Float get() = liftFrom + (liftNow() - liftFrom) * travel

    internal fun attach(scope: CoroutineScope) {
        if (this.scope != null) return
        this.scope = scope
        if (!still) scope.launch { sink.animateTo(0f, tween(900, easing = Glide)) }
    }

    /** Ties the picture to a scrolling page. */
    fun follow(lift: () -> Float) {
        liftNow = lift
    }

    fun moveTo(stage: Stage) {
        val scope = scope ?: return
        photo = stage.photo
        if (stage.look != to) {
            travelling?.cancel()
            from = look
            liftFrom = lift
            to = stage.look
            travel = if (still) 1f else 0f
            if (!still) travelling = scope.launch {
                animate(0f, 1f, animationSpec = tween(620, easing = Glide)) { v, _ -> travel = v }
            }
        }
        val target = nearest(stage.light, lightAnim.value)
        if (abs(target - lightAnim.targetValue) > .0005f) scope.launch {
            if (still) lightAnim.snapTo(target)
            else lightAnim.animateTo(target, spring(1f, if (stage.quick) 420f else 46f, .001f))
        }
        if (stage.kind != kind) {
            kind = stage.kind
            scope.launch {
                if (!still) sink.animateTo(1f, tween(190, easing = FastOutLinearInEasing))
                digits = stage.digits
                if (still) sink.snapTo(0f) else sink.animateTo(0f, tween(560, easing = Glide))
            }
        } else {
            digits = stage.digits
        }
    }

    /** Night comes after dusk as well as before dawn, so go the short way round. */
    private fun nearest(target: Float, current: Float): Float {
        var t = target
        while (t - current > 3.5f) t -= 7f
        while (current - t > 3.5f) t += 7f
        return t
    }

    companion object {
        val Glide = CubicBezierEasing(.2f, .75f, .2f, 1f)
        private val NO_LIFT: () -> Float = { 0f }
    }
}

/** What a page asks of the landscape for as long as it is the page on screen. */
@Composable
fun SceneState.Show(stage: Stage, active: Boolean, scroll: ScrollState? = null) {
    LaunchedEffect(stage, active) { if (active) moveTo(stage) }
    LaunchedEffect(scroll, active) {
        if (active) follow { scroll?.value?.toFloat() ?: 0f }
    }
}

/**
 * Sky, stars, numerals, mountains, and the dark rising from the bottom, each on a
 * layer of its own so that only what changes is drawn again.
 */
@Composable
fun Scene(
    state: SceneState,
    modifier: Modifier = Modifier,
    behindLand: (DrawScope.(unit: Float) -> Unit)? = null
) {
    val context = LocalContext.current
    val still = LocalStill.current
    val scope = rememberCoroutineScope()
    remember { state.attach(scope) }
    LaunchedEffect(state.photo) { state.picture = state.photo?.let { Photos.load(context, it) } }
    val photo = state.picture
    val numerals = remember { Numerals(context.applicationContext) }
    remember { Blend(state.light).let { b -> Paintings.loadNow(context, b.from); if (b.t > .01f) Paintings.loadNow(context, b.to) } }

    val blend by remember { derivedStateOf { Blend(state.light) } }
    val pair by remember { derivedStateOf { blend.from to blend.to } }
    LaunchedEffect(pair) {
        Paintings.load(context, pair.first)
        Paintings.load(context, pair.second)
        // One more in the direction dawn goes, so sliding the time never waits.
        Paintings.load(context, (pair.second + 1) % 7)
    }

    val starry by remember { derivedStateOf { photo == null && Light.stars(blend.from + blend.t) > 0f } }
    var clock by remember { mutableFloatStateOf(0f) }
    if (starry && !still) LaunchedEffect(Unit) {
        while (true) {
            delay(66)
            withFrameNanos { clock = (it / 1_000_000L % 3_600_000L) / 1000f }
        }
    }

    Box(modifier.fillMaxSize()) {
        // Sky
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            val u = size.width / 360f
            drawRect(blend.ground)
            if (photo != null) {
                drawCover(photo)
            } else {
                val look = state.look
                val shift = look.skyShift * u
                // Where the mountains stand lower, the sky has to reach further down behind them.
                val reach = (SKY_HEIGHT + maxOf(0f, look.landShift - look.skyShift)) * u
                val b = blend
                drawSky(Paintings.sky(b.from) ?: Paintings.sky(b.to), reach, shift, 1f)
                if (b.t > 0f) drawSky(Paintings.sky(b.to), reach, shift, b.t)
            }
        }
        // Stars
        if (starry) Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            val u = size.width / 360f
            val b = blend
            val shown = Light.stars(b.from + b.t)
            val shift = state.look.skyShift * .5f * u
            for (s in STARS) {
                val wave = if (s.speed == 0f) 1f else .62f + .38f * sin(clock * s.speed + s.phase)
                drawCircle(StarColour, s.r * u, Offset(s.x * u, s.y * u + shift), alpha = s.a * wave * shown)
            }
        }
        // Numerals, between the sky and the mountains
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            val u = size.width / 360f
            behindLand?.invoke(this, u)
            val look = state.look
            val sunk = state.sunk
            // A page that scrolls takes them along, slower, and they are gone before
            // the list gets there.
            val lift = state.lift
            val stay = 1f - ((lift / u - 8f) / 100f).coerceIn(0f, 1f)
            if (sunk < 1f && stay > 0f) {
                val pad = 8f * u
                val top = look.top * u - lift * .35f
                val s = look.size * u
                val drop = sunk * (if (photo == null) 150f else 26f) * u
                val fade = if (photo == null) (1f - ((sunk - .75f) / .25f).coerceIn(0f, 1f)) else 1f - sunk
                val colours = if (photo == null) blend.numerals() else PHOTO_INK
                drawIntoCanvas {
                    numerals.draw(
                        it.nativeCanvas, state.digits, look.left * u,
                        Numerals.baseline(top, s, pad) + drop, s, look.width * u, look.weight,
                        Numerals.gradient(top + drop, s, pad, colours, NUMERAL_STOPS), fade * stay
                    )
                }
            }
        }
        // Mountains
        if (photo == null) Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            val u = size.width / 360f
            val shift = state.look.landShift * u
            val b = blend
            drawLand(Paintings.land(b.from) ?: Paintings.land(b.to), u, shift, 1f)
            if (b.t > 0f) drawLand(Paintings.land(b.to), u, shift, b.t)
        }
        // The dark at the foot, and a breath of grain that keeps the sky from banding
        val grain = remember { grain() }
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            val u = size.width / 360f
            val look = state.look
            val g = blend.ground
            if (photo != null) {
                drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .34f), Color.Transparent), 0f, 200f * u))
            }
            val foot = maxOf(size.height, look.y2 * u + 1f)
            val lift = state.lift
            fun at(y: Float) = ((y * u - lift) / foot).coerceIn(0f, 1f)
            drawRect(
                Brush.verticalGradient(
                    at(look.y0) to g.copy(alpha = look.a0),
                    at(look.y1) to g.copy(alpha = look.a1),
                    at(look.y2) to g.copy(alpha = look.a2),
                    startY = 0f, endY = foot
                )
            )
            drawRect(grain, alpha = 1f)
        }
    }
}

private val StarColour = Color(0xFFF4F6FF)
private val PHOTO_INK = intArrayOf(0xFFFFFFFF.toInt(), 0xFFFFFAF0.toInt(), 0xFFF3E6D2.toInt())

private const val SKY_HEIGHT = 1172f / 3f
private const val LAND_TOP = 896f / 3f
private const val LAND_HEIGHT = 1504f / 3f

private fun DrawScope.drawSky(image: ImageBitmap?, reach: Float, shift: Float, alpha: Float) {
    if (image == null) return
    drawImage(
        image, IntOffset.Zero, IntSize(image.width, image.height),
        IntOffset(0, shift.roundToInt()), IntSize(size.width.roundToInt(), reach.roundToInt()),
        alpha, filterQuality = FilterQuality.Low
    )
}

private fun DrawScope.drawLand(image: ImageBitmap?, u: Float, shift: Float, alpha: Float) {
    if (image == null) return
    drawImage(
        image, IntOffset.Zero, IntSize(image.width, image.height),
        IntOffset(0, (LAND_TOP * u + shift).roundToInt()),
        IntSize(size.width.roundToInt(), (LAND_HEIGHT * u).roundToInt()),
        alpha, filterQuality = FilterQuality.Medium
    )
}

private fun DrawScope.drawCover(image: ImageBitmap) {
    val k = maxOf(size.width / image.width, size.height / image.height)
    val w = image.width * k
    val h = image.height * k
    drawImage(
        image, IntOffset.Zero, IntSize(image.width, image.height),
        IntOffset(((size.width - w) / 2).roundToInt(), ((size.height - h) / 2).roundToInt()),
        IntSize(w.roundToInt(), h.roundToInt()), filterQuality = FilterQuality.Medium
    )
}

private class Star(val x: Float, val y: Float, val r: Float, val a: Float, val speed: Float, val phase: Float)

/** The same sky every night. */
private val STARS: List<Star> = Random(11).let { rnd ->
    List(260) { i ->
        val bright = i < 34
        val y = rnd.nextFloat().let { it * it * .55f + it * .45f } * 372f
        Star(
            x = rnd.nextFloat() * 360f,
            y = y,
            r = if (bright) .62f + rnd.nextFloat() * .5f else .34f + rnd.nextFloat() * .3f,
            a = (if (bright) .75f + rnd.nextFloat() * .25f else .22f + rnd.nextFloat() * .45f) * (1f - y / 372f * .55f),
            speed = if (i % 3 == 0) 1.1f + rnd.nextFloat() * 2.4f else 0f,
            phase = rnd.nextFloat() * 6.28f
        )
    }
}

/** Faint noise, a level or two either way, tiled over the picture. */
private fun grain(): ShaderBrush {
    val n = 128
    val rnd = Random(5)
    val pixels = IntArray(n * n) {
        val v = rnd.nextInt(-4, 5)
        if (v >= 0) (v shl 24) or 0xFFFFFF else (-v) shl 24
    }
    val bitmap = Bitmap.createBitmap(pixels, n, n, Bitmap.Config.ARGB_8888)
    return ShaderBrush(ImageShader(bitmap.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
}

/** Header text over the sky: cream at night, dark by day, changed in one go. */
fun SceneState.inkColour(): Color = if (darkInk) Hue.Daylight else Hue.Snow
```

---

## `app/src/main/java/com/amrit/jaago/ui/scene/Thumb.kt`

```kotlin
package com.amrit.jaago.ui.scene

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.amrit.jaago.ui.kit.Hue
import kotlin.math.roundToInt

/** A small window onto a landscape, at the given light, or onto the user's photo. */
@Composable
fun Thumb(light: Float, photo: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var picture by remember(photo) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(photo) { if (photo != null) picture = Photos.load(context, photo) }
    val phase = Blend(light).let { if (it.t > .5f) it.to else it.from }
    if (photo == null) LaunchedEffect(phase) { Paintings.load(context, phase) }
    Canvas(modifier.clipToBounds()) {
        drawRect(Hue.Raised)
        val own = picture
        if (photo != null) {
            if (own == null) return@Canvas
            val k = maxOf(size.width / own.width, size.height / own.height)
            val w = (own.width * k).roundToInt()
            val h = (own.height * k).roundToInt()
            drawImage(
                own, IntOffset.Zero, IntSize(own.width, own.height),
                IntOffset(((size.width - w) / 2).roundToInt(), ((size.height - h) / 2).roundToInt()), IntSize(w, h),
                filterQuality = FilterQuality.Medium
            )
            return@Canvas
        }
        // The stretch of the painting around the summits: 344 is their middle.
        val u = maxOf(size.width / 360f, size.height / 190f)
        val left = ((size.width - 360 * u) / 2).roundToInt()
        val top = size.height / 2 - 352 * u
        Paintings.sky(phase)?.let {
            drawImage(
                it, IntOffset.Zero, IntSize(it.width, it.height), IntOffset(left, top.roundToInt()),
                IntSize((360 * u).roundToInt(), (392 * u).roundToInt()), filterQuality = FilterQuality.Medium
            )
        }
        Paintings.land(phase)?.let {
            drawImage(
                it, IntOffset.Zero, IntSize(it.width, it.height), IntOffset(left, (top + 896f / 3f * u).roundToInt()),
                IntSize((360 * u).roundToInt(), (1504f / 3f * u).roundToInt()), filterQuality = FilterQuality.Medium
            )
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/ui/settings/PassagesPage.kt`

```kotlin
package com.amrit.jaago.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.edit.SwitchRow
import com.amrit.jaago.ui.kit.Field
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Pill
import com.amrit.jaago.ui.kit.Type

private const val SHORTEST = 20
private const val LONGEST = 600

/** The user's own notes as something to type in the morning. */
@Composable
fun PassagesPage(app: AppState) {
    val page = LocalPage.current
    val notices = LocalNotices.current
    val focus = LocalFocusManager.current
    val saved by AlarmStore.customPassages.collectAsState()
    var use by remember { mutableStateOf(AlarmStore.useCustomPassages) }
    var draft by remember { mutableStateOf("") }

    Plain("My own paragraphs", "Type your notes in the morning, and the punishment becomes revision.", app) {
        SwitchRow(
            R.drawable.ic_keyboard_fill, "Use these for typing",
            if (saved.isEmpty()) "Add one first" else "Instead of the built-in ones", use && saved.isNotEmpty()
        ) {
            if (saved.isEmpty()) notices.show("Add a paragraph first", R.drawable.ic_info)
            else { use = it; AlarmStore.useCustomPassages = it }
        }
        Spacer(Modifier.height(12.dp))
        Field(
            draft, "Write or paste a paragraph", singleLine = false, minHeight = 132.dp,
            keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences), style = Type.of(16.0, 500, 1.4)
        ) { draft = it.take(LONGEST) }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val n = draft.trim().length
            Text(
                if (n < SHORTEST) "At least $SHORTEST letters" else "$n letters",
                Modifier.weight(1f), style = Type.Small, color = Hue.Snow50
            )
            Pill("Save", enabled = n >= SHORTEST) {
                AlarmStore.addPassage(draft)
                draft = ""
                focus.clearFocus()
                if (saved.isEmpty()) { use = true; AlarmStore.useCustomPassages = true }
                notices.show("Saved")
            }
        }
        Spacer(Modifier.height(20.dp))
        saved.asReversed().forEach { text ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).background(Hue.Low, RoundedCornerShape(22.dp))
                    .padding(start = 18.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text, Modifier.weight(1f).padding(vertical = 8.dp), style = Type.of(15.0, 480, 1.4), color = Hue.Snow)
                IconButton(R.drawable.ic_delete, "Delete this paragraph", Hue.Rose, 22.dp) { AlarmStore.removePassage(text) }
            }
        }
        Spacer(Modifier.height(30.dp + page.bottom))
    }
}

/** A quiet page of text and fields. */
@Composable
internal fun Plain(title: String, sub: String, app: AppState, content: @Composable () -> Unit) {
    val page = LocalPage.current
    Box(Modifier.fillMaxSize().background(Hue.Ground)) {
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(100.dp + page.top))
            Text(title, style = Type.Title, color = Hue.Snow)
            Spacer(Modifier.height(6.dp))
            Text(sub, style = Type.Note, color = Hue.Snow70)
            Spacer(Modifier.height(16.dp))
            content()
        }
        Box(Modifier.fillMaxWidth().background(Hue.Ground).padding(start = 14.dp, top = 40.dp + page.top, bottom = 6.dp)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.back() }
        }
    }
}

/** Who made the parts that are not ours. */
@Composable
fun LicencesPage(app: AppState) {
    val context = LocalContext.current
    val page = LocalPage.current
    var open by remember { mutableStateOf<String?>(null) }
    Plain("Licences", "Arise stands on the work of these people. Thank you.", app) {
        for ((title, by, file) in PARTS) {
            OptionRow(R.drawable.ic_gavel, title, by, onClick = { open = if (open == title) null else title }, trailing = {})
            if (open == title) {
                val text = remember(file) {
                    runCatching { context.assets.open("licenses/$file").bufferedReader().use { it.readText() } }.getOrDefault("")
                }
                Text(
                    text, Modifier.fillMaxWidth().background(Hue.Low, RoundedCornerShape(22.dp)).padding(16.dp),
                    style = Type.of(11.5, 440, 1.45, 0.0), color = Hue.Snow70
                )
                Spacer(Modifier.height(8.dp))
            }
        }
        Spacer(Modifier.height(30.dp + page.bottom))
    }
}

private val PARTS = listOf(
    Triple("Google Sans Flex", "Letters and numerals. SIL OFL 1.1", "GoogleSansFlex-OFL.txt"),
    Triple("Tiro Devanagari Sanskrit", "The verse in the morning. SIL OFL 1.1", "TiroDevanagariSanskrit-OFL.txt"),
    Triple("Material Symbols", "Icons. Apache License 2.0", "MaterialSymbols-Apache-2.0.txt"),
    Triple("TensorFlow Lite", "Runs the camera’s two networks. Apache License 2.0", "MaterialSymbols-Apache-2.0.txt"),
    Triple("EfficientDet and MobileNet", "Know things and places, by Google. Apache License 2.0", "MaterialSymbols-Apache-2.0.txt"),
    Triple("AndroidX, Kotlin and CameraX", "Building blocks. Apache License 2.0", "MaterialSymbols-Apache-2.0.txt")
)
```

---

## `app/src/main/java/com/amrit/jaago/ui/settings/SettingsPage.kt`

```kotlin
package com.amrit.jaago.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.check.NightCheck
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.Places
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Perms
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.edit.Mark
import com.amrit.jaago.ui.edit.SwitchRow
import com.amrit.jaago.ui.kit.BigButton
import com.amrit.jaago.ui.kit.Field
import com.amrit.jaago.ui.kit.Hue
import com.amrit.jaago.ui.kit.IconButton
import com.amrit.jaago.ui.kit.LocalNotices
import com.amrit.jaago.ui.kit.LocalPage
import com.amrit.jaago.ui.kit.OptionRow
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.kit.Sheet
import com.amrit.jaago.ui.kit.Tint
import com.amrit.jaago.ui.kit.TopFade
import com.amrit.jaago.ui.kit.Type
import com.amrit.jaago.ui.kit.rememberIs24
import com.amrit.jaago.ui.kit.rememberNow
import com.amrit.jaago.ui.kit.tap
import com.amrit.jaago.ui.ready.shortTest
import com.amrit.jaago.ui.scene.Look
import com.amrit.jaago.ui.scene.SceneState
import com.amrit.jaago.ui.scene.Show
import com.amrit.jaago.ui.scene.Stage
import kotlinx.coroutines.delay

enum class SettingsPanel { CITY, NAME, CLEAR }

@Composable
fun SettingsPage(app: AppState, scene: SceneState, active: Boolean, openWith: SettingsPanel? = null) {
    val context = LocalContext.current
    val page = LocalPage.current
    val notices = LocalNotices.current
    val is24 = rememberIs24()
    val now by rememberNow()
    val place by AlarmStore.place.collectAsState()
    val passages by AlarmStore.customPassages.collectAsState()
    val history by AlarmStore.history.collectAsState()
    val scroll = rememberScrollState()
    val sun = remember(now / 3_600_000L, place) { SunTimes.at(now, place) }
    scene.Show(Stage(Light.at(Say.minuteOf(now), sun), scene.digits, Look.Ready), active, scroll)

    var panel by remember { mutableStateOf(openWith) }
    var name by remember { mutableStateOf(AlarmStore.userName) }
    var nightCheck by remember { mutableStateOf(AlarmStore.nightCheck) }
    val missing = remember(now) {
        Perms.read(context).let { p ->
            listOf(p.notifications, p.fullScreen, p.exact, p.overlay, p.battery).count { !it } +
                if (Perms.oem() != null && !p.oemConfirmed) 1 else 0
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(start = 24.dp, end = 20.dp)) {
            Spacer(Modifier.height(104.dp + page.top))
            Text("Settings", style = Type.of(33.0, 660, 1.1, -.03), color = Hue.Snow)
            Spacer(Modifier.height(20.dp))
            OptionRow(
                R.drawable.ic_place_fill, "Sunrise in ${place.name}", "${Say.full(sun.sunrise, is24)} today",
                onClick = { panel = SettingsPanel.CITY }
            )
            OptionRow(
                R.drawable.ic_person, name.ifBlank { "Your name" }, "So it can greet you by name",
                onClick = { panel = SettingsPanel.NAME }
            )
            SwitchRow(R.drawable.ic_bedtime_fill, "Night check", "Warns you if something is wrong", nightCheck) {
                nightCheck = it
                AlarmStore.nightCheck = it
                NightCheck.plan(context)
            }
            OptionRow(
                R.drawable.ic_mobile_fill, "Phone setup",
                if (missing == 0) "Everything is allowed" else if (missing == 1) "1 thing is not allowed yet" else "$missing things are not allowed yet",
                tint = if (missing == 0) Hue.Sun else Hue.Rose, onClick = { app.open(Screen.SETUP) }
            )
            OptionRow(R.drawable.ic_play_arrow_fill, "Ring a 10-second test", "The real screen, with its real sound", onClick = {
                shortTest(context, AlarmScheduler.nextUp()?.first)
                notices.show("Lock your phone now. It rings in 6 seconds.", R.drawable.ic_lock_fill)
            })
            OptionRow(
                R.drawable.ic_menu_book, "My own paragraphs",
                when {
                    passages.isEmpty() -> "Type your notes in the morning"
                    AlarmStore.useCustomPassages -> "${passages.size} saved, used for typing"
                    else -> "${passages.size} saved, not used now"
                },
                onClick = { app.open(Screen.PASSAGES) }
            )
            if (history.isNotEmpty()) OptionRow(
                R.drawable.ic_history, "Clear my mornings", "Your calendar and your streak",
                onClick = { panel = SettingsPanel.CLEAR }
            )
            OptionRow(R.drawable.ic_gavel, "Licences", "Fonts, icons and parts made by others", onClick = { app.open(Screen.LICENCES) })
            Spacer(Modifier.height(22.dp))
            val version = remember {
                runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
            }
            Text("Arise $version", style = Type.of(14.0, 600, 1.3), color = Hue.Snow70)
            Spacer(Modifier.height(3.dp))
            Text(
                "Works without the internet. The app has no permission to go online, so your alarms, your pictures and what the camera sees stay on this phone.",
                style = Type.Small, color = Hue.Snow50
            )
            Spacer(Modifier.height(30.dp + page.bottom))
        }
        TopFade({ scene.ground }, scroll, buttons = true, after = 12.dp)
        Box(Modifier.padding(start = 14.dp, top = 40.dp + page.top)) {
            IconButton(R.drawable.ic_arrow_back, "Back", Hue.Snow) { app.back() }
        }

        Sheet(
            panel,
            title = {
                when (it) {
                    SettingsPanel.CITY -> "Where do you wake up?"
                    SettingsPanel.NAME -> "What should it call you?"
                    SettingsPanel.CLEAR -> "Clear your mornings?"
                }
            },
            sub = {
                when (it) {
                    SettingsPanel.CITY -> "The sky in the app follows the sun there. Arise never asks for your location."
                    SettingsPanel.NAME -> null
                    SettingsPanel.CLEAR -> "The calendar and the streak start again from nothing. Your alarms stay."
                }
            },
            onClose = { panel = null }
        ) {
            when (it) {
                SettingsPanel.CITY -> Cities { panel = null }
                SettingsPanel.NAME -> {
                    val focus = remember { FocusRequester() }
                    LaunchedEffect(Unit) { delay(260); runCatching { focus.requestFocus() } }
                    Field(
                        name, "Your first name", Modifier.focusRequester(focus),
                        keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                        actions = KeyboardActions(onDone = { panel = null })
                    ) { typed -> name = typed.take(24); AlarmStore.userName = name }
                    Spacer(Modifier.height(20.dp))
                    BigButton("Done") { panel = null }
                }
                SettingsPanel.CLEAR -> {
                    BigButton("Clear them", tint = Tint.ROSE) { AlarmStore.clearHistory(); panel = null }
                    Spacer(Modifier.height(10.dp))
                    BigButton("Keep them", tint = Tint.SOFT) { panel = null }
                }
            }
        }
    }
}

@Composable
private fun Cities(onChosen: () -> Unit) {
    val place by AlarmStore.place.collectAsState()
    var query by remember { mutableStateOf("") }
    Field(query, "Search a city", leading = R.drawable.ic_search, keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done)) { query = it.take(30) }
    Spacer(Modifier.height(8.dp))
    val found = remember(query, place) {
        val all = Places.search(query)
        if (query.isBlank()) listOf(place) + all.filter { it != place } else all
    }
    if (found.isEmpty()) Text(
        "Not in the list yet. The nearest big city gives the same sunrise within a few minutes.",
        Modifier.padding(vertical = 14.dp), style = Type.Body, color = Hue.Snow70
    )
    found.forEach { city ->
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).tap(city.name, Role.RadioButton, dip = .985f) {
                AlarmStore.setPlace(city)
                onChosen()
            },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Mark(city == place)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(city.name, style = Type.Row, color = Hue.Snow)
                Text(city.region, style = Type.Small, color = Hue.Snow50, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/vision/Net.kt`

```kotlin
package com.amrit.jaago.vision

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.io.Closeable
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

/**
 * A small trained network out of the app's own files. It runs on the phone itself:
 * the app has no internet permission, so no picture could go anywhere.
 */
internal class Net(context: Context, name: String) : Closeable {

    // Read straight from the installed app, which is why the files are not compressed in it.
    private val file = context.assets.openFd("models/$name").use { fd ->
        FileInputStream(fd.fileDescriptor).use { it.channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength) }
    }
    private val brain = Interpreter(
        file, Interpreter.Options().setNumThreads(Runtime.getRuntime().availableProcessors().coerceIn(1, 4))
    )

    fun run(input: ByteBuffer, outputs: Map<Int, ByteBuffer>) {
        input.rewind()
        outputs.values.forEach { it.rewind() }
        brain.runForMultipleInputsOutputs(arrayOf(input), outputs)
    }

    override fun close() = brain.close()
}

internal fun room(bytes: Int): ByteBuffer = ByteBuffer.allocateDirect(bytes).order(ByteOrder.nativeOrder())
```

---

## `app/src/main/java/com/amrit/jaago/vision/PlaceReader.kt`

```kotlin
package com.amrit.jaago.vision

import android.content.Context
import android.graphics.Bitmap
import java.io.Closeable
import kotlin.math.sqrt

/**
 * Turns the picture of a place into 1,024 numbers. Two pictures of the same place
 * give nearly the same ones, whatever stands on the shelf today. The network is a
 * MobileNetV3.
 */
class PlaceReader(context: Context) : Closeable {

    private val net = Net(context, "places.tflite")
    private val input = room(SIDE * SIDE * 3 * 4)
    private val output = room(NUMBERS * 4)
    private val pixels = IntArray(SIDE * SIDE)

    fun read(square: Bitmap): FloatArray {
        shrink(square, SIDE).getPixels(pixels, 0, SIDE, 0, 0, SIDE, SIDE)
        input.rewind()
        for (p in pixels) {
            input.putFloat((p shr 16 and 255) / 255f)
            input.putFloat((p shr 8 and 255) / 255f)
            input.putFloat((p and 255) / 255f)
        }
        net.run(input, mapOf(0 to output))
        val v = FloatArray(NUMBERS)
        output.apply { rewind() }.asFloatBuffer().get(v)
        var sum = 0.0
        for (x in v) sum += x * x
        val k = (1 / sqrt(sum.coerceAtLeast(1e-9))).toFloat()
        for (i in v.indices) v[i] *= k
        return v
    }

    override fun close() = net.close()

    private companion object {
        const val SIDE = 224
        const val NUMBERS = 1024
    }
}

/** From 0, nothing in common, to 1, the same picture. */
internal fun likeness(a: FloatArray, b: FloatArray): Float {
    var sum = 0f
    for (i in a.indices) sum += a[i] * b[i]
    return sum
}

/** Watches the likeness over the last three pictures, so that one lucky blur is not enough. */
class Closeness {
    private val last = ArrayDeque<Float>()

    /** How near the place is now, from 0 to 1. At 1 it is found. */
    fun after(likeness: Float): Float {
        last.addLast(likeness)
        if (last.size > 3) last.removeFirst()
        val mean = last.sum() / 3
        return ((mean - FAR) / (SAME - FAR)).coerceIn(0f, 1f)
    }

    private companion object {
        /** Other places hardly ever reach .52, the same one under another lamp has .75 (design/README.md). */
        const val SAME = .55f
        const val FAR = .15f
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/vision/Squares.kt`

```kotlin
package com.amrit.jaago.vision

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * The largest square from the middle of a picture, turned upright: what the window on
 * the screen shows. [turn] is how far the picture has to be turned clockwise.
 */
internal fun middleSquare(from: Bitmap, turn: Int): Bitmap {
    val side = minOf(from.width, from.height)
    // The middle stays the middle however it is turned.
    val m = Matrix().apply {
        postTranslate(-from.width / 2f, -from.height / 2f)
        postRotate(turn.toFloat())
        postTranslate(side / 2f, side / 2f)
    }
    val out = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
    Canvas(out).drawBitmap(from, m, Paint(Paint.FILTER_BITMAP_FLAG))
    return out
}

/** Smaller in steps of one half, so that nothing between the pixels is lost. */
internal fun shrink(from: Bitmap, to: Int): Bitmap {
    var b = from
    while (b.width >= 2 * to && b.height >= 2 * to) b = Bitmap.createScaledBitmap(b, b.width / 2, b.height / 2, true)
    return if (b.width == to && b.height == to) b else Bitmap.createScaledBitmap(b, to, to, true)
}

/** What is wrong with a picture that has to be recognised tomorrow. */
enum class Fault { DARK, PLAIN }

/** A dark picture or a bare wall looks like many others. Null when it is good enough. */
internal fun faultOf(square: Bitmap): Fault? {
    val n = 64
    val px = IntArray(n * n)
    shrink(square, n).getPixels(px, 0, n, 0, 0, n, n)
    val grey = FloatArray(px.size) { i -> ((px[i] shr 16 and 255) * .3f + (px[i] shr 8 and 255) * .59f + (px[i] and 255) * .11f) }
    return faultOf(grey, n)
}

/** The same on [n] by [n] grey values from 0 to 255. */
internal fun faultOf(grey: FloatArray, n: Int): Fault? {
    val mean = grey.average()
    if (mean < 28) return Fault.DARK
    val spread = sqrt(grey.sumOf { (it - mean) * (it - mean) } / grey.size)
    var edges = 0
    for (y in 0 until n - 1) for (x in 0 until n - 1) {
        val here = grey[y * n + x]
        if (abs(grey[y * n + x + 1] - here) > 14 || abs(grey[(y + 1) * n + x] - here) > 14) edges++
    }
    return if (spread < 12 || edges < n * n / 50) Fault.PLAIN else null
}
```

---

## `app/src/main/java/com/amrit/jaago/vision/ThingReader.kt`

```kotlin
package com.amrit.jaago.vision

import android.content.Context
import android.graphics.Bitmap
import com.amrit.jaago.model.Item
import java.io.Closeable
import kotlin.math.exp
import kotlin.math.pow

/** Something the camera sees, how sure that is, and where: all four sides as parts of the picture, 0 to 1. */
class Sight(val item: Item, val sure: Float, val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val area: Float get() = (right - left).coerceAtLeast(0f) * (bottom - top).coerceAtLeast(0f)
}

/**
 * Finds things in a picture. The network is EfficientDet-Lite0. For 19,206 places in
 * the picture it says how much each looks like each of 90 kinds of things.
 */
class ThingReader(context: Context) : Closeable {

    private val net = Net(context, "things.tflite")
    private val input = room(SIDE * SIDE * 3)
    private val scores = room(PLACES * KINDS * 4)
    private val boxes = room(PLACES * 4 * 4)
    private val pixels = IntArray(SIDE * SIDE)

    /** The best sight of each of the [items], however unsure it is. */
    fun look(square: Bitmap, items: Collection<Item>): List<Sight> {
        shrink(square, SIDE).getPixels(pixels, 0, SIDE, 0, 0, SIDE, SIDE)
        input.rewind()
        for (p in pixels) {
            input.put((p shr 16).toByte())
            input.put((p shr 8).toByte())
            input.put(p.toByte())
        }
        net.run(input, mapOf(0 to scores, 1 to boxes))
        val s = scores.apply { rewind() }.asFloatBuffer()
        val b = boxes.apply { rewind() }.asFloatBuffer()
        return items.map { item ->
            var best = 0f
            var at = 0
            for (kind in item.classes) for (i in 0 until PLACES) {
                val v = s.get(i * KINDS + kind)
                if (v > best) {
                    best = v
                    at = i
                }
            }
            val (left, top, right, bottom) = box(at, b.get(at * 4), b.get(at * 4 + 1), b.get(at * 4 + 2), b.get(at * 4 + 3))
            Sight(item, best, left, top, right, bottom)
        }
    }

    override fun close() = net.close()

    internal companion object {
        const val SIDE = 320
        const val KINDS = 90
        const val PLACES = 19_206
        private val WIDER = doubleArrayOf(1.0, 1.4, .7)
        private val HIGHER = doubleArrayOf(1.0, .7, 1.4)

        /**
         * Where place number [index] is, once the network has moved it by [y] and [x] and
         * stretched it by [h] and [w]. The places lie on five grids, from fine to coarse,
         * nine shapes in every cell.
         */
        fun box(index: Int, y: Float, x: Float, h: Float, w: Float): FloatArray {
            var i = index
            for (level in 3..7) {
                val cell = 1 shl level
                val n = (SIDE + cell - 1) / cell
                if (i >= n * n * 9) {
                    i -= n * n * 9
                    continue
                }
                val shape = i % 9
                val base = 3.0 * cell * 2.0.pow(shape / 3 / 3.0)
                val high = base * HIGHER[shape % 3]
                val wide = base * WIDER[shape % 3]
                val cy = y * high + (i / 9 / n + .5) * cell
                val cx = x * wide + (i / 9 % n + .5) * cell
                val dy = exp(h.toDouble()) * high / 2
                val dx = exp(w.toDouble()) * wide / 2
                return floatArrayOf(
                    ((cx - dx) / SIDE).toFloat(), ((cy - dy) / SIDE).toFloat(), ((cx + dx) / SIDE).toFloat(), ((cy + dy) / SIDE).toFloat()
                )
            }
            return FloatArray(4)
        }
    }
}

/**
 * One look can be wrong. A thing counts as found when three of the last four pictures
 * showed it, or two in a row beyond doubt, and it was not just a speck far away.
 */
class Doubt(private val need: Float) {
    private val last = ArrayDeque<Float>()

    fun settles(sure: Float, area: Float): Boolean {
        last.addLast(if (area >= SPECK) sure else 0f)
        if (last.size > 4) last.removeFirst()
        return last.count { it >= need } >= 3 || last.size >= 2 && last.takeLast(2).all { it >= need + .2f }
    }

    private companion object {
        const val SPECK = .03f
    }
}
```

---

## `app/src/main/java/com/amrit/jaago/widget/NextAlarmWidget.kt`

```kotlin
package com.amrit.jaago.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import android.widget.RemoteViews
import com.amrit.jaago.MainActivity
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now

class NextAlarmWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        AlarmStore.init(context)
        val views = build(context)
        ids.forEach { manager.updateAppWidget(it, views) }
    }

    override fun onEnabled(context: Context) {
        AlarmStore.init(context)
    }

    companion object {

        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, NextAlarmWidget::class.java))
            if (ids.isNullOrEmpty()) return
            AlarmStore.init(context)
            val views = build(context)
            ids.forEach { manager.updateAppWidget(it, views) }
        }

        private fun build(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_next_alarm)
            val is24 = DateFormat.is24HourFormat(context)
            val now = Now.millis()
            val next = AlarmScheduler.nextUp(now)

            if (next != null) {
                val (alarm, at) = next
                views.setTextViewText(R.id.widget_time, alarm.clockFull(is24))
                views.setTextViewText(R.id.widget_sub, AlarmScheduler.ringsInText(at, now))
                views.setImageViewResource(R.id.widget_icon, R.drawable.ic_alarm_on_fill)
            } else {
                views.setTextViewText(R.id.widget_time, "No alarm")
                views.setTextViewText(R.id.widget_sub, "Tap to set one")
                views.setImageViewResource(R.id.widget_icon, R.drawable.ic_alarm)
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pi)
            return views
        }
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/AlarmTest.kt`

```kotlin
package com.amrit.jaago

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.UserManager
import com.amrit.jaago.alarm.AlarmReceiver
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.alarm.BootReceiver
import com.amrit.jaago.alarm.Ringing
import com.amrit.jaago.check.NightCheck
import com.amrit.jaago.check.ReadyCheck
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmJson
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.Target
import com.amrit.jaago.quiz.Memo
import com.amrit.jaago.quiz.QuizLog
import com.amrit.jaago.ui.QuickAlarms
import com.amrit.jaago.ui.ring.RingSession
import com.amrit.jaago.ui.scan.Spots
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.util.Calendar

/** Does it ring? */
@RunWith(RobolectricTestRunner::class)
class AlarmTest {

    @get:Rule val phone = Phone()

    private val system get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val now get() = Now.millis()

    private fun lock(locked: Boolean) =
        shadowOf(context.getSystemService(Context.USER_SERVICE) as UserManager).setUserUnlocked(!locked)

    /** The alarm that rings in [minutes] by the phone's clock. */
    private fun soon(minutes: Int, days: Set<Int> = emptySet()): Alarm {
        val c = Calendar.getInstance().apply { timeInMillis = now + minutes * 60_000L }
        return alarm(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE)).copy(days = days)
    }

    @Test fun `the next ring is worked out by day`() {
        val a = alarm(5, 0).copy(days = Alarm.WEEKDAYS)
        // Wednesday 19 May 2027
        assertEquals(at(5, 20, 5, 0), AlarmScheduler.nextTrigger(a, at(5, 19, 21, 0)))
        assertEquals(at(5, 19, 5, 0), AlarmScheduler.nextTrigger(a, at(5, 19, 4, 59)))
        // Friday evening: not before Monday
        assertEquals(at(5, 24, 5, 0), AlarmScheduler.nextTrigger(a, at(5, 21, 21, 0)))
        assertEquals(at(5, 20, 5, 0), AlarmScheduler.nextTrigger(a.copy(days = emptySet()), at(5, 19, 5, 0)))
    }

    @Test fun `a saved alarm is handed to Android as an alarm clock`() {
        val a = soon(90)
        AlarmStore.upsert(a)
        val at = AlarmScheduler.schedule(context, a)
        assertEquals(at, system.nextAlarmClock.triggerTime)
        assertEquals(a.id, AlarmScheduler.nextUp()!!.first.id)
    }

    @Test fun `switching an alarm off takes it away from Android`() {
        val a = soon(90)
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        AlarmStore.upsert(a.copy(enabled = false))
        AlarmScheduler.schedule(context, a.copy(enabled = false))
        assertNull(system.nextAlarmClock)
        assertNull(AlarmScheduler.nextUp())
    }

    @Test fun `alarms of the old version come along, before and after the first unlock`() {
        // What version 1.3 left behind in the ordinary storage
        AlarmStore.forget()
        context.createDeviceProtectedStorageContext().getSharedPreferences("jaago_store", 0).edit().clear().commit()
        val old = Alarm(3, 5, 0, "Polity", days = Alarm.WEEKDAYS, challenges = listOf(MATHS, CODE))
        context.getSharedPreferences("jaago_store", 0).edit()
            .putString("alarms", JSONArray().put(AlarmJson.alarmToJson(old)).toString())
            .putInt("next_id", 4).putString("user_name", "Asha").commit()

        // The phone restarts straight after the update: the old file cannot be read yet.
        lock(true)
        AlarmStore.init(context)
        assertFalse(AlarmStore.hasMoved)
        assertTrue(AlarmStore.all().isEmpty())

        lock(false)
        AlarmStore.init(context)
        assertTrue(AlarmStore.hasMoved)
        assertEquals(listOf(old), AlarmStore.all())
        assertEquals(4, AlarmStore.newId())
        assertEquals("Asha", AlarmStore.userName)

        // From now on they are there before the PIN is typed.
        AlarmStore.forget()
        lock(true)
        AlarmStore.init(context)
        assertEquals(listOf(old), AlarmStore.all())
    }

    @Test fun `a restart in the night sets every alarm again without an unlock`() {
        val a = soon(120, Alarm.DAY_ORDER.toSet())
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        AlarmScheduler.cancel(context, a.id)
        assertNull(system.nextAlarmClock)
        lock(true)
        BootReceiver().onReceive(context, Intent(Intent.ACTION_LOCKED_BOOT_COMPLETED))
        assertNotNull(system.nextAlarmClock)
    }

    @Test fun `an alarm the phone slept through rings when it is switched on, unless it is long past`() {
        val fresh = alarm(5, 0).copy(days = Alarm.DAY_ORDER.toSet())
        AlarmStore.upsert(fresh)
        AlarmStore.setArmedAt(fresh.id, now - 10 * 60_000L)
        AlarmScheduler.catchUp(context)
        assertTrue(AlarmStore.overrideAt(fresh.id) in now..now + 60_000L)
        assertTrue("It counts as a morning", AlarmStore.firstRingAt(fresh.id) > 0L)

        val stale = alarm(6, 0).copy(days = Alarm.DAY_ORDER.toSet())
        AlarmStore.upsert(stale)
        AlarmStore.setArmedAt(stale.id, now - 5 * 3_600_000L)
        AlarmScheduler.catchUp(context)
        assertEquals(0L, AlarmStore.overrideAt(stale.id))
        assertTrue(AlarmStore.history.value.first().missed)
    }

    @Test fun `switching the phone off does not end a ring`() {
        val a = alarm(5, 0).copy(challenges = listOf(MATHS))
        AlarmStore.upsert(a)
        AlarmStore.markRinging(a.id, now - 60_000L)
        AlarmScheduler.catchUp(context)
        assertTrue(AlarmStore.overrideAt(a.id) > now)
    }

    @Test fun `it rings, snoozes at a price and is written down`() {
        val a = alarm(5, 0, "Polity").copy(challenges = listOf(MATHS), snoozeMinutes = 5, maxSnoozes = 1, enabled = true)
        AlarmStore.upsert(a)
        AlarmReceiver().onReceive(
            context, Intent(context, AlarmReceiver::class.java).putExtra(AlarmScheduler.EXTRA_ALARM_ID, a.id)
        )
        // Rings once only: it is spent now.
        assertFalse(AlarmStore.get(a.id)!!.enabled)
        val service = Robolectric.buildService(AlarmService::class.java, start(AlarmService.ACTION_RING, a.id)).create().startCommand(0, 1)
        val ringing = AlarmService.ringing.value!!
        assertEquals(a.id, ringing.alarm.id)
        assertTrue(ringing.canSnooze)

        service.withIntent(start(AlarmService.ACTION_SNOOZE, a.id)).startCommand(0, 2)
        assertNull(AlarmService.ringing.value)
        assertTrue(AlarmStore.overrideAt(a.id) > now + 4 * 60_000L)

        service.withIntent(start(AlarmService.ACTION_RING, a.id)).startCommand(0, 3)
        val again = AlarmService.ringing.value!!
        assertFalse(again.canSnooze)
        assertEquals(4, (again.missions.single() as ChallengeSpec.Maths).count)

        service.withIntent(start(AlarmService.ACTION_DISMISS, a.id)).startCommand(0, 4)
        assertNull(AlarmService.ringing.value)
        assertTrue(AlarmStore.history.value.first().woke)
        assertEquals(0, AlarmStore.snoozesUsed(a.id))
    }

    @Test fun `trying an alarm by hand is not a morning`() {
        val a = alarm(5, 0, "Polity").copy(challenges = listOf(MATHS), snoozeMinutes = 5, maxSnoozes = 2)
        AlarmStore.upsert(a)
        val service = Robolectric.buildService(AlarmService::class.java, start(AlarmService.ACTION_RING, a.id)).create().startCommand(0, 1)
        service.withIntent(start(AlarmService.ACTION_SNOOZE, a.id)).startCommand(0, 2)
        AlarmReceiver().onReceive(
            context, Intent(context, AlarmReceiver::class.java).putExtra(AlarmScheduler.EXTRA_ALARM_ID, a.id)
                .putExtra(AlarmScheduler.EXTRA_SNOOZED, true)
        )
        service.withIntent(start(AlarmService.ACTION_RING, a.id)).startCommand(0, 3)
        service.withIntent(start(AlarmService.ACTION_DISMISS, a.id)).startCommand(0, 4)
        assertNotNull("Good morning wants to say how long it took", AlarmService.lastWake.value)
        assertTrue(AlarmStore.history.value.toString(), AlarmStore.history.value.isEmpty())
    }

    @Test fun `a nap is not a morning`() {
        val nap = QuickAlarms.create(context, 20, label = "Nap, 20 min")
        AlarmReceiver().onReceive(
            context, Intent(context, AlarmReceiver::class.java).putExtra(AlarmScheduler.EXTRA_ALARM_ID, nap.id)
        )
        val service = Robolectric.buildService(AlarmService::class.java, start(AlarmService.ACTION_RING, nap.id)).create().startCommand(0, 1)
        assertEquals(nap.id, AlarmService.ringing.value!!.alarm.id)
        service.withIntent(start(AlarmService.ACTION_DISMISS, nap.id)).startCommand(0, 2)
        assertNull("It is gone once it has rung", AlarmStore.get(nap.id))
        // Neither is one the phone slept through.
        val late = QuickAlarms.create(context, 20, label = "Nap, 20 min")
        AlarmStore.setArmedAt(late.id, now - 5 * 3_600_000L)
        AlarmScheduler.catchUp(context)
        assertNull(AlarmStore.get(late.id))
        assertTrue(AlarmStore.history.value.toString(), AlarmStore.history.value.isEmpty())
    }

    @Test fun `a ten-second test never replaces a real ring`() {
        val a = alarm(5, 0).copy(challenges = listOf(MATHS))
        AlarmStore.upsert(a)
        AlarmScheduler.scheduleShortTest(context, a)
        val service = Robolectric.buildService(AlarmService::class.java, start(AlarmService.ACTION_RING, a.id)).create().startCommand(0, 1)
        service.withIntent(start(AlarmService.ACTION_RING, Alarm.TEST_ID)).startCommand(0, 2)
        assertEquals(a.id, AlarmService.ringing.value!!.alarm.id)
        // Another real alarm does.
        val b = alarm(5, 5).copy(challenges = listOf(TYPING))
        AlarmStore.upsert(b)
        service.withIntent(start(AlarmService.ACTION_RING, b.id)).startCommand(0, 3)
        assertEquals(b.id, AlarmService.ringing.value!!.alarm.id)
        service.withIntent(start(AlarmService.ACTION_DISMISS, b.id)).startCommand(0, 4)
        assertNull(AlarmService.ringing.value)
    }

    @Test fun `the snoozes of yesterday do not count today`() {
        val a = alarm(5, 0).copy(challenges = listOf(MATHS), days = Alarm.DAY_ORDER.toSet(), snoozeMinutes = 5, maxSnoozes = 1)
        AlarmStore.upsert(a)
        // Snoozed, and then the phone was off until the evening.
        AlarmStore.noteSnoozeUsed(a.id)
        AlarmStore.setFirstRingAt(a.id, now - 13 * 3_600_000L)
        val fires = Intent(context, AlarmReceiver::class.java).putExtra(AlarmScheduler.EXTRA_ALARM_ID, a.id)
        AlarmReceiver().onReceive(context, fires)
        assertEquals(0, AlarmStore.snoozesUsed(a.id))
        assertEquals(now, AlarmStore.firstRingAt(a.id))
        // The one of this morning does.
        AlarmStore.noteSnoozeUsed(a.id)
        AlarmReceiver().onReceive(context, fires.putExtra(AlarmScheduler.EXTRA_SNOOZED, true))
        assertEquals(1, AlarmStore.snoozesUsed(a.id))
    }

    @Test fun `snooze on a notification that outlived its process goes on ringing`() {
        val a = alarm(5, 0).copy(challenges = listOf(MATHS))
        AlarmStore.upsert(a)
        AlarmStore.markRinging(a.id, now - 30_000L)
        val service = Robolectric.buildService(AlarmService::class.java, start(AlarmService.ACTION_SNOOZE, a.id)).create().startCommand(0, 1)
        assertEquals(a.id, AlarmService.ringing.value!!.alarm.id)
        assertEquals(0, AlarmStore.snoozesUsed(a.id))
        service.withIntent(start(AlarmService.ACTION_DISMISS, a.id)).startCommand(0, 2)
        assertNull(AlarmService.ringing.value)
    }

    private fun start(action: String, id: Int) = Intent(context, AlarmService::class.java).apply {
        this.action = action
        putExtra(AlarmService.EXTRA_ALARM_ID, id)
    }

    @Test fun `before the first unlock the camera and the photo are left out`() {
        val a = alarm(5, 0).copy(challenges = listOf(CODE, TYPING), wallpaper = "photo:x.jpg")
        lock(true)
        val early = RingSession.of(context, Ringing(a, 1L, a.challenges, 0))
        assertTrue(early.missions.none { it is ChallengeSpec.Barcode })
        assertEquals(2, early.missions.size)
        assertNull(early.photo)
        lock(false)
        assertEquals(a.challenges, RingSession.of(context, Ringing(a, 2L, a.challenges, 0)).missions.toList())
    }

    @Test fun `a lost pack can be paid for, and a rebuilt screen goes on where it was`() {
        val a = alarm(5, 0).copy(challenges = listOf(MATHS, CODE))
        val ringing = Ringing(a, 5L, a.challenges, 0)
        val s = RingSession.of(context, ringing)
        assertFalse(s.next())
        s.giveUpLooking()
        assertEquals(3, s.missions.size)
        assertTrue(s.mission is ChallengeSpec.Maths)
        assertTrue(s === RingSession.of(context, ringing))
        assertFalse(s.next())
        assertTrue(s.next())
    }

    @Test fun `the night check speaks up once, and only when something is wrong`() {
        val a = soon(8 * 60)
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        val at = AlarmScheduler.nextUp()!!.second
        val wrong = ReadyCheck.run(context, a, at).filter { !it.ok }.map { it.title }
        // A fresh phone has not allowed anything yet.
        assertTrue(wrong.toString(), "Lock screen" in wrong)
        assertFalse(wrong.toString(), "Exact alarms" in wrong)
        assertTrue(NightCheck.run(context).isNotEmpty())
        val shade = shadowOf(context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
        val told = shade.allNotifications.size
        NightCheck.run(context)
        assertEquals(told, shade.allNotifications.size)
        AlarmStore.nightCheck = false
        assertTrue(NightCheck.run(context).isEmpty())
    }

    @Test fun `a code needs the camera, and the check of the evening knows it`() {
        phone.allow()
        val a = soon(6 * 60).copy(challenges = listOf(MATHS, CODE))
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        assertEquals(emptyList<String>(), NightCheck.run(context).map { it.title })
        // "Only this time": Android takes it back when the app is out of sight.
        shadowOf(context as Application).denyPermissions(Manifest.permission.CAMERA)
        assertEquals(listOf("Camera"), NightCheck.run(context).map { it.title })
        // Without a code nobody needs the camera.
        val sums = a.copy(challenges = listOf(MATHS))
        assertEquals(emptyList<String>(), ReadyCheck.run(context, sums, AlarmScheduler.nextUp()!!.second).filter { !it.ok }.map { it.title })
    }

    @Test fun `the camera missions need the camera, and the photo spot its picture`() {
        phone.allow()
        val a = soon(6 * 60).copy(challenges = listOf(ChallengeSpec.FindIt()))
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        val at = AlarmScheduler.nextUp()!!.second
        fun wrong(m: ChallengeSpec) = ReadyCheck.run(context, a.copy(challenges = listOf(m)), at).filter { !it.ok }.map { it.title }
        val spot = ChallengeSpec.PhotoSpot("s7.jpg", "Washbasin")
        assertEquals(emptyList<String>(), wrong(ChallengeSpec.FindIt()))
        assertEquals("nobody took a picture yet", listOf("Photo spot"), wrong(spot))
        File(context.filesDir, "spots/s7.jpg").apply { parentFile!!.mkdirs(); writeText("x") }
        assertEquals(emptyList<String>(), wrong(spot))
        phone.forbid(Manifest.permission.CAMERA)
        assertEquals(listOf("Camera"), wrong(spot))
        assertEquals(listOf("Camera"), wrong(ChallengeSpec.FindIt()))
        assertEquals(emptyList<String>(), wrong(ChallengeSpec.Squats()))
    }

    @Test fun `what this phone cannot do now is replaced by something it can`() {
        val feel = Feel()
        fun now(c: ChallengeSpec, unlocked: Boolean = true) = RingSession.possible(context, c, unlocked, feel)
        val spot = ChallengeSpec.PhotoSpot("s8.jpg", "Washbasin")
        for (c in listOf(CODE, spot, ChallengeSpec.FindIt())) assertTrue("$c", now(c, unlocked = false) is ChallengeSpec.Maths)
        assertTrue("without its picture", now(spot) is ChallengeSpec.Maths)
        File(context.filesDir, "spots/s8.jpg").apply { parentFile!!.mkdirs(); writeText("x") }
        assertEquals(spot, now(spot))
        for (c in listOf(ChallengeSpec.Light(), ChallengeSpec.Steps(), ChallengeSpec.Quiz(), MATHS, TYPING)) {
            assertEquals(c, now(c))
            assertEquals("before the first unlock too", c, now(c, unlocked = false))
        }
        feel.hasLight = false
        assertTrue(now(ChallengeSpec.Light()) is ChallengeSpec.Squats)
        feel.hasMotion = false
        for (c in listOf(ChallengeSpec.Light(), ChallengeSpec.Steps(), ChallengeSpec.Shake(), ChallengeSpec.Squats())) {
            assertTrue("$c", now(c) is ChallengeSpec.Maths)
        }
    }

    @Test fun `pictures that no alarm uses any more are thrown away`() {
        val b = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888)
        val first = Spots.keep(context, b, null)!!
        AlarmStore.upsert(alarm(5, 0).copy(challenges = listOf(ChallengeSpec.PhotoSpot(first, "Stove"))))
        Now.fixed = now + 5
        val draft = Spots.keep(context, b, null)!!
        Now.fixed = now + 5
        val last = Spots.keep(context, b, alarm(6, 0).copy(challenges = listOf(ChallengeSpec.PhotoSpot(draft, "Door"))))!!
        assertEquals("all three are in use", 3, listOf(first, draft, last).mapNotNull { Spots.file(context, it) }.toSet().size)
        Now.fixed = now + 5
        Spots.keep(context, b, null)
        assertNotNull(Spots.file(context, first))
        assertNull(Spots.file(context, draft))
        lock(true)
        assertNull("not before the first unlock", Spots.file(context, first))
    }

    @Test fun `what the quiz and the targets remember outlives the app`() {
        AlarmStore.setTargets(DayTargets(now, listOf(Target("Polity, chapter 7"), Target("One answer", done = true))))
        QuizLog(mapOf(5 to Memo(100, 101, 1))).save()
        AlarmStore.forget()
        assertNull(AlarmStore.targets.value)
        AlarmStore.init(context)
        assertEquals(1, AlarmStore.targets.value!!.left)
        assertEquals(101, QuizLog.load().all.getValue(5).due)
    }

    @Test fun `with everything in order the check is quiet`() {
        phone.allow()
        val a = soon(6 * 60)
        AlarmStore.upsert(a)
        AlarmScheduler.schedule(context, a)
        assertEquals(emptyList<String>(), NightCheck.run(context).map { it.title })
        phone.battery(9)
        assertEquals(listOf("Battery 9%"), NightCheck.run(context).map { it.title })
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/BodyTest.kt`

```kotlin
package com.amrit.jaago

import com.amrit.jaago.body.Push
import com.amrit.jaago.body.ShakeCounter
import com.amrit.jaago.body.SquatCounter
import com.amrit.jaago.body.StepCounter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** The three counters, fed with movements worked out by hand. The real recordings are in design/README.md. */
class BodyTest {

    private class Felt(val steps: Int, val shakes: Int, val squats: Int) {
        override fun toString() = "$steps steps, $shakes shakes, $squats squats"
    }

    /** Fifty readings a second, with the noise of a real sensor. */
    private fun feel(moves: Sequence<Push>): Felt {
        val luck = Random(3)
        fun noise() = luck.nextDouble(-.06, .06).toFloat()
        val steps = StepCounter()
        val shakes = ShakeCounter()
        val squats = SquatCounter()
        var a = 0
        var b = 0
        var c = 0
        for (m in moves) {
            val p = Push(m.at, m.x + noise(), m.y + noise(), m.z + noise())
            a += steps.feel(p)
            b += shakes.feel(p)
            c += squats.feel(p)
        }
        return Felt(a, b, c)
    }

    @Test fun `every squat is counted once, however the phone is held`() {
        for (tilt in listOf(0.0, 45.0, 90.0, 160.0)) for (n in listOf(5, 15)) {
            val felt = feel(Moves.squats(n, tilt))
            assertEquals("tilt $tilt: $felt", n, felt.squats)
        }
    }

    @Test fun `a walk is counted step by step`() {
        for (pace in listOf(1.5, 1.8, 2.1)) {
            val felt = feel(Moves.walk(40, pace))
            assertTrue("at $pace a second: $felt", felt.steps in 39..41)
            assertEquals("at $pace a second: $felt", 0, felt.squats)
        }
    }

    @Test fun `three steps are not a walk yet`() = assertEquals(0, feel(Moves.walk(3, 1.8)).steps)

    @Test fun `one shake is there and back`() {
        for (a in listOf(2.5, 3.0, 4.0)) {
            val felt = feel(Moves.shake(30, a))
            assertTrue("$a a second: $felt", felt.shakes in 28..31)
        }
    }

    @Test fun `a phone that lies there or is turned over does nothing`() {
        feel(Moves.rest(60.0)).let { assertEquals("0 steps, 0 shakes, 0 squats", it.toString()) }
        val over = Moves.play(20.0) { t -> (PI * t / 2).let { f -> Triple(G * sin(f), 0.0, G * cos(f)) } }
        feel(over).let { assertEquals("$it", 0, it.shakes + it.squats) }
    }

    @Test fun `typing on the screen counts for nothing`() {
        val taps = Moves.play(20.0) { t -> Triple(0.0, 0.0, G + if (t % .4 < .04) 1.2 else 0.0) }
        feel(taps).let { assertEquals("$it", 0, it.steps + it.shakes + it.squats) }
    }
}

private const val G = 9.81

/** Movements as the sensor would feel them. */
object Moves {

    fun play(seconds: Double, from: Double = 1000.0, how: (Double) -> Triple<Double, Double, Double>): Sequence<Push> =
        (0 until (seconds * 50).toInt()).asSequence().map { i ->
            val t = i * .02
            how(t).let { (x, y, z) -> Push(from + t, x.toFloat(), y.toFloat(), z.toFloat()) }
        }

    fun rest(seconds: Double) = play(seconds) { Triple(0.0, 0.0, G) }

    /** Down forty centimetres and up again in 1.8 seconds, and a short breath. */
    fun squats(n: Int, tilt: Double = 0.0): Sequence<Push> = play(1.0 + n * 2.4 + 1) { t ->
        val u = (t - 1) % 2.4
        val push = if (t < 1 || t >= 1 + n * 2.4 || u > 1.8) 0.0 else -.2 * (2 * PI / 1.8) * (2 * PI / 1.8) * cos(2 * PI * u / 1.8)
        val a = tilt * PI / 180
        Triple((G + push) * sin(a), 0.0, (G + push) * cos(a))
    }

    /** [n] steps, [pace] of them in a second. */
    fun walk(n: Int, pace: Double): Sequence<Push> = play(1.0 + n / pace + 1) { t ->
        val on = t >= 1 && t < 1 + n / pace
        Triple(0.0, if (on) .5 * sin(PI * pace * t) else 0.0, G + if (on) 2.4 * sin(2 * PI * pace * (t - 1)) else 0.0)
    }

    /** [n] times there and back, [pace] of them in a second, twelve centimetres wide. */
    fun shake(n: Int, pace: Double): Sequence<Push> = play(1.0 + n / pace + 1) { t ->
        val w = 2 * PI * pace
        val on = t >= 1 && t < 1 + n / pace
        val push = if (on) .06 * w * w * sin(w * (t - 1)) else 0.0
        Triple(push, .2 * push, G)
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/EyeTest.kt`

```kotlin
package com.amrit.jaago

import com.amrit.jaago.vision.Closeness
import com.amrit.jaago.vision.Doubt
import com.amrit.jaago.vision.Fault
import com.amrit.jaago.vision.ThingReader
import com.amrit.jaago.vision.faultOf
import com.amrit.jaago.vision.likeness
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sin
import kotlin.random.Random

/** What the app makes of the numbers that come out of the two networks. The networks themselves run on the test phone. */
class EyeTest {

    @Test fun `a box lands where the network means it`() {
        // Worked out separately in Python, in the way the network was trained.
        fun box(at: Int, y: Float, x: Float, h: Float, w: Float, vararg want: Double) {
            val got = ThingReader.box(at, y, x, h, w)
            want.forEachIndexed { i, v -> assertEquals("place $at, side $i", v, got[i].toDouble(), .0002) }
        }
        box(0, 0f, 0f, 0f, 0f, -.025, -.025, .05, .05)
        box(1, 0f, 0f, 0f, 0f, -.04, -.0137, .065, .0387)
        box(5, .1f, -.2f, .3f, -.4f, -.0229, -.0636, .0214, .115)
        box(14_399, 0f, 0f, 0f, 0f, .9458, .9042, 1.0292, 1.0708)
        box(14_400, 0f, 0f, 0f, 0f, -.05, -.05, .1, .1)
        box(18_000, .5f, .25f, -.1f, .2f, -.0582, .0643, .3082, .3357)
        box(19_125, 0f, 0f, 0f, 0f, -.4, -.4, .8, .8)
        box(19_205, -.3f, .2f, .1f, 0f, .6, -1.2737, 1.9334, 1.6736)
    }

    @Test fun `one lucky look does not settle it`() {
        val d = Doubt(.4f)
        assertFalse(d.settles(.5f, .2f))
        assertFalse(d.settles(.1f, .2f))
        assertFalse(d.settles(.5f, .2f))
        assertTrue("three of the last four", d.settles(.5f, .2f))
        val sure = Doubt(.4f)
        assertFalse(sure.settles(.8f, .2f))
        assertTrue("two in a row beyond doubt", sure.settles(.8f, .2f))
        val far = Doubt(.4f)
        repeat(6) { assertFalse("only a speck", far.settles(.9f, .01f)) }
    }

    @Test fun `the frame fills on the way there and is full only at the place`() {
        val c = Closeness()
        assertEquals(0f, c.after(.1f), .001f)
        val way = listOf(.2f, .3f, .4f, .45f).map { c.after(it) }
        assertTrue("$way", way.zipWithNext().all { (a, b) -> b > a } && way.last() < 1f)
        assertTrue("one good picture is not enough", c.after(.7f) < 1f)
        assertEquals(1f, listOf(.7f, .7f).map { c.after(it) }.last(), 0f)
        // Another room of the same home reaches one half.
        val other = Closeness()
        repeat(10) { assertTrue(other.after(.5f) < 1f) }
        assertEquals(1f, likeness(floatArrayOf(.6f, .8f), floatArrayOf(.6f, .8f)), .0001f)
    }

    @Test fun `a dark room and a bare wall make no picture to go by`() {
        val n = 64
        val luck = Random(2)
        fun grey(f: (Int, Int) -> Double) = FloatArray(n * n) { (f(it % n, it / n) + luck.nextDouble(-2.0, 2.0)).toFloat().coerceIn(0f, 255f) }
        assertEquals(Fault.DARK, faultOf(grey { x, _ -> 12.0 + x * .2 }, n))
        assertEquals(Fault.PLAIN, faultOf(grey { _, _ -> 180.0 }, n))
        assertEquals("a wall with a shadow on it", Fault.PLAIN, faultOf(grey { x, _ -> 90.0 + x * 1.5 }, n))
        assertNull(faultOf(grey { x, y -> 120.0 + 60 * sin(x * .5) + if (y in 20..40 && x in 10..30) 70 else 0 }, n))
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/Honest.kt`

```kotlin
package com.amrit.jaago

import android.app.AlarmManager
import android.app.NotificationManager
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowAlarmManager
import org.robolectric.shadows.ShadowNotificationManager

// Two places where the make-believe Android answers differently from a real phone.
// They are named in robolectric.properties.

/** A real phone says which alarm clock rings first, not which one it finds first. */
@Implements(AlarmManager::class)
class HonestAlarmManager : ShadowAlarmManager() {
    @Implementation
    override fun getNextAlarmClock(): AlarmManager.AlarmClockInfo? =
        getScheduledAlarms().mapNotNull { it.getAlarmClockInfo() }.minByOrNull { it.triggerTime }
}

/** Knows the switch for full-screen alarms that came with Android 14. */
@Implements(NotificationManager::class)
class HonestNotificationManager : ShadowNotificationManager() {
    @Implementation(minSdk = 34)
    fun canUseFullScreenIntent(): Boolean = fullScreen

    companion object {
        @JvmField var fullScreen = false
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/LogicTest.kt`

```kotlin
package com.amrit.jaago

import com.amrit.jaago.challenge.MathChallenge
import com.amrit.jaago.challenge.TypingChallenge
import com.amrit.jaago.check.ReadyCheck
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmJson
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.model.WakeEvent
import com.amrit.jaago.sky.Light
import com.amrit.jaago.sky.Places
import com.amrit.jaago.sky.SunPhrase
import com.amrit.jaago.sky.SunTimes
import com.amrit.jaago.ui.WakeStats
import com.amrit.jaago.ui.edit.readTime
import com.amrit.jaago.ui.edit.typedParts
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.ring.Thing
import com.amrit.jaago.ui.ring.sameCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.random.Random

/** Everything that is only arithmetic and words. */
@RunWith(RobolectricTestRunner::class)
class LogicTest {

    @get:Rule val phone = Phone()

    private fun near(expected: String, actual: Int) {
        val (h, m) = expected.split(":").map { it.toInt() }
        assertTrue("expected about $expected but was ${Say.clock(actual, true)}", abs(h * 60 + m - actual) <= 2)
    }

    @Test fun `sunrise matches another way of working it out`() {
        fun place(name: String) = Places.all.first { it.name == name }
        // Worked out separately with the astral library.
        SunTimes.at(at(5, 19, 12, 0), place("Delhi")).let { near("5:28", it.sunrise); near("19:07", it.sunset) }
        SunTimes.at(at(12, 21, 12, 0), place("Delhi")).let { near("7:09", it.sunrise); near("17:28", it.sunset) }
        SunTimes.at(at(6, 21, 12, 0), place("Mumbai")).let { near("6:02", it.sunrise); near("19:18", it.sunset) }
        SunTimes.at(at(3, 20, 12, 0), place("Kolkata")).let { near("5:41", it.sunrise); near("17:47", it.sunset) }
        SunTimes.at(at(5, 19, 12, 0), place("Guwahati")).let { near("4:35", it.sunrise); near("18:04", it.sunset) }
    }

    @Test fun `the light goes through the day in order and dark ink only shows on a bright sky`() {
        val sun = SunTimes(5 * 60 + 28, 19 * 60 + 7)
        assertEquals(Light.NIGHT, Light.at(3 * 60, sun))
        assertEquals(Light.SUNRISE, Light.at(sun.sunrise, sun))
        assertEquals(Light.DAY, Light.at(12 * 60, sun))
        assertEquals(Light.NIGHT, Light.at(23 * 60, sun))
        var last = 0f
        for (m in 3 * 60..19 * 60 + 25) {
            val now = Light.at(m, sun)
            assertTrue("light goes backwards at $m", now >= last - .0001f)
            assertTrue("light jumps at $m", now - last < .2f)
            last = now
        }
        assertFalse(Light.wantsDarkInk(Light.at(4 * 60, sun)))
        assertTrue(Light.wantsDarkInk(Light.at(9 * 60, sun)))
        assertFalse(Light.wantsDarkInk(Light.at(21 * 60, sun)))
    }

    @Test fun `times are told by the sun`() {
        val sun = SunTimes(5 * 60 + 28, 19 * 60 + 7)
        assertEquals("28 minutes before sunrise", SunPhrase.of(5 * 60, sun))
        assertEquals("Exactly at sunrise", SunPhrase.of(5 * 60 + 28, sun))
        assertEquals("1 h 2 min after sunrise", SunPhrase.of(6 * 60 + 30, sun))
        assertEquals("Late in the evening", SunPhrase.of(23 * 60, sun))
    }

    @Test fun `every sum can be typed on the keypad and is right`() {
        val luck = Random(1)
        for (level in MathDifficulty.values()) repeat(20_000) {
            val q = MathChallenge.generate(level, luck)
            assertTrue("${q.prompt} = ${q.answer}", q.answer in 0..99_999_999 && " -" !in q.prompt.replace(" - ", ""))
            // Work the plain sums out again, independently.
            if (q.prompt.all { it in "0123456789 +-x/()" }) assertEquals(q.prompt, work(q.prompt), q.answer)
        }
    }

    private fun work(sum: String): Int {
        val flat = Regex("""\((\d+) \+ (\d+)\)""").replace(sum) { (it.groupValues[1].toInt() + it.groupValues[2].toInt()).toString() }
        val parts = flat.split(" ")
        val terms = ArrayList<Int>()
        var sign = 1
        var now = parts[0].toInt()
        var i = 1
        while (i < parts.size) {
            val n = parts[i + 1].toInt()
            when (parts[i]) {
                "x" -> now *= n
                "/" -> { assertEquals(0, now % n); now /= n }
                else -> { terms += sign * now; sign = if (parts[i] == "-") -1 else 1; now = n }
            }
            i += 2
        }
        return terms.sum() + sign * now
    }

    @Test fun `own notes become something a phone keyboard can type`() {
        assertEquals(
            "\"Rule of law\" - Dicey's idea... Rs 500 fine",
            TypingChallenge.tidy("\u201CRule of law\u201D \u2014 Dicey\u2019s  idea\u2026\n\u20B9500 fine")
        )
        assertEquals("- first > second", TypingChallenge.tidy("\u2022 first \u2192 second \uD83D\uDE00"))
        // Hindi stays Hindi, joiners included.
        val hindi = "\u0909\u0924\u094D\u0924\u093F\u0937\u094D\u0920\u0924 \u091C\u093E\u0917\u094D\u0930\u0924"
        assertEquals(hindi, TypingChallenge.tidy(hindi))
        // Keyboards that print curly quotes by themselves are fine too.
        assertTrue(TypingChallenge.isComplete("dicey\u2019s idea", "Dicey's idea", strictCase = false))
        assertFalse(TypingChallenge.isComplete("dicey's idea", "Dicey's idea", strictCase = true))
        assertEquals(7, TypingChallenge.correctPrefixLength("dicey\u2019sX", "Dicey's idea", false))
    }

    @Test fun `all built-in paragraphs can be typed`() {
        val luck = Random(3)
        for (level in TypingDifficulty.values()) repeat(300) {
            val p = TypingChallenge.pick(level, luck)
            assertTrue(p, p.all { it.code in 32..126 })
        }
        assertEquals(3, TypingChallenge.draw(TypingDifficulty.HARD, 3, luck).toSet().size)
    }

    @Test fun `the keypad reads times the way people write them`() {
        assertEquals(5 * 60 + 30, readTime("530", is24 = false, pm = false))
        assertEquals(17 * 60 + 30, readTime("530", is24 = false, pm = true))
        assertEquals(0, readTime("1200", is24 = false, pm = false))
        assertEquals(12 * 60, readTime("12", is24 = false, pm = true))
        assertEquals(17 * 60 + 45, readTime("1745", is24 = false, pm = false))
        assertEquals(6 * 60, readTime("6", is24 = true, pm = false))
        assertNull(readTime("575", is24 = false, pm = false))
        assertNull(readTime("", is24 = false, pm = false))
        for (typed in listOf("", "5", "12", "45", "530", "1130")) assertNotNull(typedParts(typed, false))
    }

    @Test fun `snoozing costs a question each time`() {
        val a = Alarm(1, 5, 0, challenges = listOf(TYPING, MATHS), snoozeMinutes = 5)
        assertEquals(a.challenges, a.missionsAfter(0))
        assertEquals(5, (a.missionsAfter(2)[1] as ChallengeSpec.Maths).count)
        val typingOnly = a.copy(challenges = listOf(TYPING))
        assertEquals(2, typingOnly.missionsAfter(1).size)
        assertTrue(typingOnly.missionsAfter(1).first() is ChallengeSpec.Maths)
    }

    @Test fun `an alarm survives being written down`() {
        val a = Alarm(
            7, 4, 45, "Polity", days = Alarm.WEEKDAYS, challenges = listOf(MATHS, TYPING, CODE), snoozeMinutes = 5,
            maxSnoozes = 1, strictTyping = true, wallpaper = "photo:abc.jpg", rampSeconds = 60, volumePercent = 80
        )
        assertEquals(a, AlarmJson.alarmFromJson(AlarmJson.alarmToJson(a)))
        assertEquals("photo:abc.jpg", a.photo)
        assertNull(a.copy(wallpaper = "aurora").photo)
    }

    @Test fun `streaks and rhythm`() {
        val h = listOf(16, 17, 18, 19).map { woke(at(5, it, 5, 0), 360) } + woke(at(5, 14, 5, 0), 300)
        assertEquals(4, WakeStats.streak(h, at(5, 19, 9, 0)))
        // Before today's alarm the streak of yesterday still stands.
        assertEquals(4, WakeStats.streak(h, at(5, 20, 3, 0)))
        assertEquals(0, WakeStats.streak(h, at(5, 21, 9, 0)))
        assertEquals(4, WakeStats.bestStreak(h))
        // The first alarm of the day decides: one missed in the afternoon takes nothing away,
        fun missed(day: Int, hour: Int) = WakeEvent(at(5, day, hour, 0), "Notes", "Missed, silenced automatically", 600)
        assertEquals(4, WakeStats.streak(h + missed(18, 15), at(5, 19, 9, 0)))
        assertEquals(4, WakeStats.bestStreak(h + missed(18, 15)))
        // one slept through at four does, even when the one at five was beaten,
        assertEquals(1, WakeStats.streak(h + missed(18, 4), at(5, 19, 9, 0)))
        assertEquals(2, WakeStats.bestStreak(h + missed(18, 4)))
        // and it does so on the same day.
        assertEquals(0, WakeStats.streak(h + missed(20, 5), at(5, 20, 9, 0)))
        val r = WakeStats.rhythm(h)!!
        assertEquals(5 * 60, r.usual)
        assertEquals(6, r.within)
        assertNull(WakeStats.rhythm(h.take(2)))
        // Days with a later alarm are no slips of the early one.
        val late = listOf(12, 13, 15).map { woke(at(5, it, 6, 30), 60) }
        assertEquals(r.recent, WakeStats.rhythm(late + h)!!.recent)
        assertNull(WakeStats.rhythm(late.take(2) + h.take(2)))
        val month = WakeStats.month(h, 2027, 4)
        assertEquals(setOf(14, 16, 17, 18, 19), month.keys)
        assertEquals(5 * 60 + 6, month.getValue(19).up)
        assertTrue(WakeStats.month(h, 2027, 5).isEmpty())
    }

    @Test fun `words for time`() {
        assertEquals("48 s", Say.took(48))
        assertEquals("6 min", Say.took(6 * 60 + 12))
        assertEquals("1 h", Say.took(3600))
        assertEquals("1 h 10 min", Say.took(4210))
        assertEquals("5:05", Say.clock(305, false))
        assertEquals("05:05", Say.clock(305, true))
        assertEquals("12:00 am", Say.full(0, false))
        assertEquals("Today", Say.day(at(5, 19, 23, 0), at(5, 19, 1, 0)))
        assertEquals("Tomorrow", Say.day(at(5, 20, 0, 5), at(5, 19, 23, 50)))
        assertEquals("Friday", Say.day(at(5, 21, 5, 0), at(5, 19, 23, 50)))
        assertEquals("Good morning, Asha", Say.greeting(5 * 60, "Asha"))
    }

    @Test fun `the next alarm is named the way people say it`() {
        // Tuesday 18 May 2027, a quarter to eleven at night
        val now = at(5, 18, 22, 45)
        assertEquals("Tonight", Say.whenIsIt(at(5, 18, 23, 30), now))
        assertEquals("Tonight", Say.whenIsIt(at(5, 19, 2, 0), now))
        assertEquals("Tomorrow morning", Say.whenIsIt(at(5, 19, 5, 0), now))
        assertEquals("Tomorrow afternoon", Say.whenIsIt(at(5, 19, 13, 45), now))
        assertEquals("Tomorrow evening", Say.whenIsIt(at(5, 19, 18, 0), now))
        assertEquals("Tomorrow night", Say.whenIsIt(at(5, 20, 1, 0), now))
        assertEquals("Thursday morning", Say.whenIsIt(at(5, 20, 5, 0), now))
        assertEquals("Early Saturday", Say.whenIsIt(at(5, 22, 3, 0), now))
        assertEquals("Next Tuesday", Say.whenIsIt(at(5, 25, 5, 0), now))
        // Awake after midnight: the same day's morning is this one.
        assertEquals("This morning", Say.whenIsIt(at(5, 19, 5, 0), at(5, 19, 1, 10)))
        assertEquals("This evening", Say.whenIsIt(at(5, 19, 18, 0), at(5, 19, 9, 0)))
    }

    @Test fun `the days of an alarm fit on one line`() {
        fun days(vararg d: Int) = Alarm(1, 5, 0, days = d.toSet()).daysText()
        // 1 is Sunday, 7 is Saturday.
        assertEquals("Once", days())
        assertEquals("Every Sunday", days(1))
        assertEquals("Sat and Sun", days(1, 7))
        assertEquals("Mon and Thu", days(2, 5))
        assertEquals("Mon, Wed, Fri", days(2, 4, 6))
        assertEquals("Mon to Wed", days(2, 3, 4))
        assertEquals("Fri to Sun", days(1, 6, 7))
        assertEquals("Sat to Mon", days(1, 2, 7))
        assertEquals("Mon Tue Thu Fri", days(2, 3, 5, 6))
        assertEquals("Mon to Fri", days(2, 3, 4, 5, 6))
        assertEquals("All but Tue and Sun", days(2, 4, 5, 6, 7))
        assertEquals("Mon to Sat", days(2, 3, 4, 5, 6, 7))
        assertEquals("Every day but Wed", days(1, 2, 3, 5, 6, 7))
        assertEquals("Every day", days(1, 2, 3, 4, 5, 6, 7))
        assertEquals("No missions", Say.missions(emptyList()))
        assertEquals("Maths", Say.missions(listOf(MATHS)))
        assertEquals("Typing, barcode", Say.missions(listOf(TYPING, CODE)))
        assertEquals("2 missions", Say.missions(listOf(MATHS, MATHS)))
        assertEquals("3 missions", Say.missions(listOf(MATHS, TYPING, CODE)))
    }

    @Test fun `what to scan is said like a person would`() {
        assertEquals("the toothpaste", Thing.of("Toothpaste, bathroom shelf")!!.name)
        assertEquals("Bathroom shelf", Thing.of("Toothpaste, bathroom shelf")!!.place)
        assertEquals("my bottle", Thing.of("My bottle")!!.name)
        assertEquals("the NCERT book", Thing.of("NCERT book")!!.name)
        assertNull(Thing.of("  "))
        assertTrue(sameCode("0012345678905", "012345678905"))
        assertFalse(sameCode("012345678905", "012345678912"))
        assertFalse(sameCode("0123", "123"))
    }

    @Test fun `a night needs a sensible amount of battery`() {
        assertEquals(17, ReadyCheck.batteryNeeded(8.0))
        assertEquals(60, ReadyCheck.batteryNeeded(200.0))
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/MissionTest.kt`

```kotlin
package com.amrit.jaago

import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.model.Item
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.MemoryLevel
import com.amrit.jaago.model.MissionJson
import com.amrit.jaago.model.Subject
import com.amrit.jaago.model.Target
import com.amrit.jaago.ui.edit.Kind
import com.amrit.jaago.ui.edit.luxGoal
import com.amrit.jaago.ui.kit.Say
import com.amrit.jaago.ui.ring.Doing
import com.amrit.jaago.ui.ring.isTarget
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.random.Random

/** The twelve missions as they are stored, named and paid for. */
@RunWith(RobolectricTestRunner::class)
class MissionTest {

    private val all = listOf(
        ChallengeSpec.Light(90), CODE, ChallengeSpec.PhotoSpot("s1.jpg", "Washbasin, bathroom"), MATHS, TYPING,
        ChallengeSpec.Quiz(setOf(Subject.POLITY, Subject.ECONOMY), 4), ChallengeSpec.Memory(MemoryLevel.HARD, 2), ChallengeSpec.Targets(2),
        ChallengeSpec.Steps(60), ChallengeSpec.Shake(80), ChallengeSpec.Squats(25), ChallengeSpec.FindIt(setOf(Item.CUP, Item.BOOK, Item.SOFA), 2)
    )

    @Test fun `there are twelve, and each has its own tile`() =
        assertEquals(Kind.values().toList(), all.map { Kind.of(it) }.sorted())

    @Test fun `every mission survives being written down`() {
        for (m in all) assertEquals(m, MissionJson.read(JSONObject(MissionJson.write(m).toString())))
    }

    @Test fun `strange numbers are pulled back into sense`() {
        fun read(s: String) = MissionJson.read(JSONObject(s))
        assertEquals(ChallengeSpec.Light(600), read("{\"type\":\"light\",\"lux\":99999}"))
        assertEquals(ChallengeSpec.Steps(20), read("{\"type\":\"steps\",\"count\":-3}"))
        assertEquals(ChallengeSpec.Quiz(Subject.values().toSet(), 2), read("{\"type\":\"quiz\",\"subjects\":[\"alchemy\"]}"))
        assertEquals(ChallengeSpec.FindIt(setOf(Item.CUP), 1), read("{\"type\":\"find\",\"items\":[\"cup\"],\"count\":3}"))
        assertNull(read("{\"type\":\"spot\"}"))
        assertNull(read("{\"type\":\"from the future\"}"))
    }

    @Test fun `each has a name, a short one and a line that fits`() {
        for (m in all) {
            assertTrue(Say.name(m), Say.name(m).length in 4..16)
            assertTrue(Say.shortName(m), Say.shortName(m).length in 3..11)
            assertTrue(Say.detail(m), Say.detail(m).length in 5..46)
            assertTrue(m.describe().isNotBlank())
        }
        assertEquals("the names tell them apart", 12, all.map { Say.name(it) }.toSet().size)
        assertEquals("so do the pictures", 12, all.map { Say.icon(it) }.toSet().size)
    }

    @Test fun `snoozing costs a question, whatever the missions are`() {
        fun after(n: Int, vararg m: ChallengeSpec) = Alarm(1, 5, 0, challenges = m.toList()).missionsAfter(n)
        val quiz = ChallengeSpec.Quiz(count = 3)
        assertEquals(listOf(quiz.copy(count = 5), TYPING), after(2, quiz, TYPING))
        assertEquals("the sums pay first", listOf(quiz, MATHS.copy(count = 4)), after(1, quiz, MATHS))
        assertEquals(listOf(ChallengeSpec.Maths(MathDifficulty.MEDIUM, 1), ChallengeSpec.Squats(15)), after(1, ChallengeSpec.Squats(15)))
        assertEquals(listOf(quiz), after(0, quiz))
    }

    @Test fun `the light asks for less than the lamp gives`() {
        assertEquals(40, luxGoal(45f))
        assertEquals(60, luxGoal(100f))
        assertEquals(120, luxGoal(200f))
        assertEquals("a very bright lamp seen from below the blanket", 120, luxGoal(900f))
    }

    @Test fun `a target has to be one`() {
        assertTrue(isTarget("Polity, chapter 7", emptyList()))
        assertTrue(isTarget("राजव्यवस्था", emptyList()))
        for (t in listOf("", "   ", "abc", "aaaaaa", "a a a a")) assertFalse(t, isTarget(t, emptyList()))
        assertFalse("twice the same", isTarget(" polity ", listOf("Polity")))
    }

    @Test fun `the targets stay for the day and can be ticked off`() {
        val now = at(5, 19, 5, 6)
        val t = DayTargets(now, listOf(Target("Polity, chapter 7"), Target("Write \"one\" answer")))
        assertEquals(t, DayTargets.from(t.toJson()))
        assertTrue(t.isFresh(now) && t.isFresh(at(5, 20, 0, 40)))
        assertFalse(t.isFresh(at(5, 20, 5, 0)))
        // A clock that was put back does not bring them out again.
        assertFalse(t.isFresh(at(5, 18, 20, 0)))
        assertEquals(1, t.turn(0).left)
        assertEquals(t, t.turn(1).turn(1))
        assertNull(DayTargets.from(null))
        assertNull(DayTargets.from("{}"))
    }

    @Test fun `what is not at home is not asked for again`() {
        val spec = ChallengeSpec.FindIt(setOf(Item.CUP, Item.BOOK, Item.SOFA), 1)
        val doing = Doing()
        val seen = HashSet<Item>()
        doing.nameThings(spec, Random(1))
        seen += doing.things.single()
        while (doing.canNameAnother(spec)) {
            doing.nameAnother(spec, Random(1))
            assertTrue("asked twice", seen.add(doing.things.single()))
        }
        assertEquals(spec.items, seen)
        // Two at once are always two different ones.
        repeat(20) { i ->
            val two = Doing().apply { nameThings(spec.copy(count = 2), Random(i)) }
            assertEquals(2, two.things.toSet().size)
        }
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/OpenTest.kt`

```kotlin
package com.amrit.jaago

import android.content.Intent
import android.os.Looper
import android.provider.Settings
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.alarm.Ringing
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.ui.ring.Phase
import com.amrit.jaago.ui.ring.RingActivity
import com.amrit.jaago.ui.ring.RingSession
import com.amrit.jaago.ui.scan.CameraLeave
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** The two real windows of the app open, live through a rebuild and close. */
@RunWith(RobolectricTestRunner::class)
class OpenTest {

    @get:Rule val phone = Phone()

    /** Stars that twinkle for ever would keep the make-believe phone busy for ever. */
    @Before fun still() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
    }

    @Test fun `the app opens on a new phone and after a turn`() {
        ActivityScenario.launch(MainActivity::class.java).use {
            it.moveToState(Lifecycle.State.RESUMED)
            it.recreate()
            assertEquals(Lifecycle.State.RESUMED, it.state)
        }
    }

    @Test fun `the night check opens its own page`() {
        phone.allow()
        AlarmStore.upsert(alarm(5, 0))
        val intent = Intent(context, MainActivity::class.java).putExtra(MainActivity.EXTRA_PAGE, MainActivity.PAGE_READY)
        ActivityScenario.launch<MainActivity>(intent).use { assertEquals(Lifecycle.State.RESUMED, it.state) }
    }

    @Test fun `the ringing screen opens before the first unlock and leaves when it is quiet`() {
        val a = alarm(5, 0).copy(challenges = listOf(MATHS))
        AlarmStore.upsert(a)
        AlarmService.pretend(Ringing(a, 77L, a.challenges, 0))
        val window = Robolectric.buildActivity(RingActivity::class.java, AlarmService.ringIntent(context, a.id)).setup()
        assertTrue(RingActivity.isShowing)
        window.pause()
        assertTrue(!RingActivity.isShowing)
        AlarmService.pretend(null)
        window.stop().destroy()
    }

    @Test fun `the question of Android about the camera is not chased away`() {
        phone.allow()
        val a = alarm(5, 0).copy(challenges = listOf(CODE))
        AlarmStore.upsert(a)
        AlarmService.pretend(Ringing(a, 79L, a.challenges, 0))
        val window = Robolectric.buildActivity(RingActivity::class.java, AlarmService.ringIntent(context, a.id)).setup()
        assertTrue(RingActivity.isShowing)
        CameraLeave.asking = true
        window.pause()
        assertTrue("The service would jump in front of the question", RingActivity.isShowing)
        window.resume()
        window.pause()
        assertFalse("Something else is in front now", RingActivity.isShowing)
        AlarmService.pretend(null)
        window.stop().destroy()
    }

    @Test fun `put away while it rings it stays, put away on good morning it is gone`() {
        phone.allow()
        val a = alarm(5, 0).copy(challenges = listOf(MATHS))
        AlarmStore.upsert(a)
        val ringing = Ringing(a, 78L, a.challenges, 0)
        AlarmService.pretend(ringing)
        val window = Robolectric.buildActivity(RingActivity::class.java, AlarmService.ringIntent(context, a.id)).setup()
        window.pause().stop()
        assertTrue("It still rings", !window.get().isFinishing)
        window.restart().resume()

        RingSession.of(context, ringing).phase = Phase.MORNING
        AlarmService.pretend(null)
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue("There is time to read good morning", !window.get().isFinishing)
        window.pause().stop()
        assertTrue("It would lie on the lock screen", window.get().isFinishing)
        window.destroy()
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/Phone.kt`

```kotlin
package com.amrit.jaago

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.BatteryManager
import android.os.PowerManager
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.compose.runtime.snapshots.Snapshot
import androidx.test.core.app.ApplicationProvider
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.model.WakeEvent
import org.junit.rules.ExternalResource
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowAlarmManager
import org.robolectric.shadows.ShadowSettings
import java.util.Calendar
import java.util.TimeZone

val context: Context get() = ApplicationProvider.getApplicationContext()

/** A phone in India on 18 May 2027 with nothing on it, given back clean. */
class Phone : ExternalResource() {
    override fun before() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"))
        clock(at(5, 18, 0, 5))
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        HonestNotificationManager.fullScreen = false
        // What an earlier test left unsaid would keep the next screen waiting for ever.
        Snapshot.sendApplyNotifications()
        AlarmStore.forget()
        AlarmStore.init(context)
        // Lets a bare window be opened without putting one into the real app.
        val app = context as Application
        shadowOf(app.packageManager).addOrUpdateActivity(ActivityInfo().apply {
            name = ComponentActivity::class.java.name
            packageName = app.packageName
            theme = R.style.Theme_Jaago
        })
    }

    override fun after() {
        AlarmService.pretend(null)
        AlarmStore.forget()
        Now.fixed = null
        Snapshot.sendApplyNotifications()
    }

    /** Sets the phone's clock. It stands still until it is set again. */
    fun clock(to: Long) {
        SystemClock.setCurrentTimeMillis(to)
        Now.fixed = to
    }

    /** Everything an alarm needs, allowed and in order. */
    fun allow() {
        val app = context as Application
        shadowOf(app).grantPermissions(
            Manifest.permission.POST_NOTIFICATIONS, Manifest.permission.CAMERA, Manifest.permission.USE_FULL_SCREEN_INTENT
        )
        ShadowSettings.setCanDrawOverlays(true)
        HonestNotificationManager.fullScreen = true
        shadowOf(context.getSystemService(Context.POWER_SERVICE) as PowerManager)
            .setIgnoringBatteryOptimizations(context.packageName, true)
        battery(84)
    }

    fun forbid(permission: String) = shadowOf(context as Application).denyPermissions(permission)

    fun battery(percent: Int) {
        @Suppress("DEPRECATION")
        context.sendStickyBroadcast(
            Intent(Intent.ACTION_BATTERY_CHANGED).putExtra(BatteryManager.EXTRA_LEVEL, percent)
                .putExtra(BatteryManager.EXTRA_SCALE, 100).putExtra(BatteryManager.EXTRA_PLUGGED, 0)
        )
    }
}

/** [day] of [month] 2027 (1 is January) at [hour]:[minute], Indian time. */
fun at(month: Int, day: Int, hour: Int, minute: Int, second: Int = 0): Long =
    Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
        clear()
        set(2027, month - 1, day, hour, minute, second)
    }.timeInMillis

val MATHS = ChallengeSpec.Maths(MathDifficulty.HARD, 3)
val TYPING = ChallengeSpec.Typing(TypingDifficulty.HARD, 1)
val CODE = ChallengeSpec.Barcode("8901030865275", "EAN 13", "Toothpaste, bathroom shelf")

fun alarm(hour: Int, minute: Int, label: String = "", id: Int = AlarmStore.newId()) =
    Alarm(id = id, hour = hour, minute = minute, label = label)

fun woke(first: Long, seconds: Int, label: String = "Polity") = WakeEvent(first, label, "Woke up", seconds, first)
```

---

## `app/src/test/java/com/amrit/jaago/Pictures.kt`

```kotlin
package com.amrit.jaago

import android.Manifest
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.alarm.Ringing
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.DayTargets
import com.amrit.jaago.model.Item
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.MemoryLevel
import com.amrit.jaago.model.Now
import com.amrit.jaago.model.Subject
import com.amrit.jaago.model.Target
import com.amrit.jaago.model.TypingDifficulty
import com.amrit.jaago.model.WakeEvent
import com.amrit.jaago.quiz.Memo
import com.amrit.jaago.quiz.Question
import com.amrit.jaago.quiz.QuizBank
import com.amrit.jaago.quiz.QuizLog
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.edit.Setup
import com.amrit.jaago.ui.edit.SpotPage
import com.amrit.jaago.ui.ring.Phase
import com.amrit.jaago.ui.ring.Pretend
import com.amrit.jaago.ui.ring.Recall
import com.amrit.jaago.ui.ring.RingFlow
import com.amrit.jaago.ui.ring.RingSession
import com.amrit.jaago.vision.Sight
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.annotation.Config

typealias Shot = Studio.() -> Unit

private fun shot(name: String, work: Shot): Pair<String, Shot> = name to work

private fun Studio.home(hour: Int, minute: Int) {
    phone.allow()
    time(hour, minute)
    alarms()
    app(Screen.HOME)
}

/** The Set page for a 5:00 alarm that is already there. */
private fun Studio.edit(hour: Int = 5, minute: Int = 0, change: (Alarm) -> Alarm = { it }) {
    phone.allow()
    time(22, 48)
    val a = add(change(alarms().copy(hour = hour, minute = minute)))
    app(Screen.HOME) { edit(a, false) }
}

private fun Studio.missions(vararg list: ChallengeSpec, prepare: AppState.() -> Unit = {}) {
    phone.allow()
    time(22, 49)
    val a = add(alarm(5, 0).copy(challenges = list.toList()))
    app(Screen.HOME) { edit(a, false); open(Screen.MISSIONS); prepare() }
}

/** The missions page with [spec] being set up, as a new one or as the one in place [slot]. */
private fun Studio.setup(spec: ChallengeSpec, slot: Int? = null, vararg list: ChallengeSpec = arrayOf(MATHS)) =
    missions(*list) { setup = Setup(spec, slot) }

/** One mission being tried out in the evening. */
private fun Studio.rehearse(spec: ChallengeSpec) = missions(MATHS) { trial = spec; open(Screen.TRY) }

private fun targets(vararg text: String, done: Int = 0) =
    AlarmStore.setTargets(DayTargets(Now.millis(), text.mapIndexed { i, t -> Target(t, i < done) }))

private val DAY = arrayOf("Polity, chapter 7", "One answer on federalism", "Newspaper, one hour")

val PAGES: Map<String, Shot> = linkedMapOf(
    shot("home_night") { home(22, 48) },
    shot("home_dawn") { home(4, 52) },
    shot("home_sunrise") { home(5, 31) },
    shot("home_noon") { home(12, 30) },
    shot("home_dusk") { home(19, 12) },
    shot("home_buttons") { buttons = true; home(22, 48) },
    shot("home_photo") {
        phone.allow()
        time(21, 5)
        add(alarm(5, 0, "Polity").copy(challenges = listOf(MATHS), wallpaper = photo()))
        app(Screen.HOME)
    },
    shot("home_empty") { phone.allow(); time(18, 40); app(Screen.HOME) },
    shot("home_off") {
        AlarmStore.userName = "Asha"
        time(8, 40)
        add(alarm(5, 0, "Polity").copy(enabled = false))
        add(alarm(6, 0).copy(enabled = false, challenges = listOf(MATHS, TYPING)))
        app(Screen.HOME)
    },
    shot("home_many") {
        phone.allow()
        time(22, 48)
        alarms()
        add(alarm(4, 15, "Current affairs, The Hindu and Yojana").copy(days = setOf(java.util.Calendar.SATURDAY), challenges = listOf(MATHS)))
        add(alarm(8, 0).copy(challenges = listOf(MATHS, TYPING)))
        add(alarm(12, 5).copy(days = Alarm.DAY_ORDER.toSet(), challenges = listOf(MATHS, TYPING, CODE)))
        // Monday, Wednesday, Friday; then four days; then all but two
        add(alarm(16, 45, "Answer writing").copy(days = setOf(2, 4, 6)))
        add(alarm(19, 0).copy(days = setOf(2, 3, 5, 6), challenges = listOf(CODE)))
        add(alarm(21, 30, "Revision").copy(days = setOf(2, 4, 5, 6, 7)))
        app(Screen.HOME)
        shoot()
        scrollDown()
        shoot("low")
    },
    shot("home_new") { home(22, 48); pressIcon("New alarm") },
    shot("home_menu") { home(22, 48); hold("Sunday revision") },
    shot("home_nap") { home(14, 10); pressIcon("New alarm"); press("25 min") },
    shot("home_targets") {
        time(5, 9)
        targets(*DAY, done = 1)
        home(9, 40)
        shoot()
        // On a short phone the row lies below the bar.
        scrollDown()
        press("One answer on federalism")
        shoot("open")
        // One tap ticks it off, a last one and the day is done.
        press("Newspaper, one hour")
        key("One answer on federalism")
        shoot("done")
    },

    shot("edit") { edit() },
    shot("edit_low") { edit(); scrollDown() },
    shot("edit_day") { edit(12, 30) { it.copy(days = emptySet(), challenges = listOf(MATHS), snoozeMinutes = 0) } },
    shot("edit_night") { edit(23, 15) { it.copy(challenges = emptyList(), label = "Revision") } },
    shot("edit_photo") { val p = photo(); edit { it.copy(wallpaper = p) } },
    shot("edit_time") {
        edit()
        pressIcon("5:00 am")
        shoot()
        key("6"); key("4"); key("5")
        shoot("typed")
    },
    shot("edit_sound") { edit(); press("Full volume"); shoot(); scrollDown(); shoot("low") },
    shot("edit_snooze") { edit(); press("Each one costs") },
    shot("edit_view") { edit(); press("What you wake up to") },
    shot("edit_name") { edit(); press("Add a name") },
    shot("edit_give_up") { edit(); press("Gives up after") },
    shot("edit_leave") { edit(); key("pm"); pressIcon("Close") },

    shot("missions") { missions(MATHS, ChallengeSpec.Quiz(), CODE); shoot(); scrollDown(2); shoot("low") },
    shot("missions_none") { missions(); shoot(); scrollDown(2); shoot("low") },
    shot("missions_five") {
        missions(MATHS, ChallengeSpec.Squats(), ChallengeSpec.Quiz(), spot(), ChallengeSpec.Targets())
        shoot()
        scrollDown(2)
        shoot("low")
        // There is room for five.
        scrollDown(-2)
        press("Steps")
        shoot("full")
    },
    shot("missions_blind") { feel.hasLight = false; missions(MATHS); press("Light on") },
    shot("scan") { missions(MATHS); press("Barcode") },

    shot("set_light") { feel.room.value = 212f; missions(MATHS); press("Light on"); shoot(); feel.room.value = 6f; shoot("dark") },
    shot("set_light_day") { missions(MATHS); time(14, 10); feel.room.value = 640f; press("Light on") },
    shot("set_light_less") { feel.room.value = 74f; setup(ChallengeSpec.Light(120), 1, MATHS, ChallengeSpec.Light(120)) },
    shot("set_code") { missions(MATHS, CODE); press("Barcode") },
    shot("set_spot") { missions(MATHS, spot()); press("Photo spot") },
    shot("set_spot_gone") { missions(MATHS, ChallengeSpec.PhotoSpot("gone.jpg", "Washbasin, bathroom")); press("Photo spot") },
    shot("set_maths") { missions(MATHS, TYPING); press("Maths") },
    shot("set_type") { missions(MATHS, TYPING); press("Type it out") },
    shot("set_quiz") {
        // Two went wrong this morning.
        val bank = QuizBank.all(context)
        QuizLog().apply { listOf(3, 80).forEach { answer(bank[it].id, false, Now.day()) } }.save()
        missions(MATHS)
        press("Quiz")
        shoot()
        press("Geography")
        press("Economy")
        shoot("two")
    },
    shot("set_memory") { missions(MATHS); press("Memory"); shoot(); press("Hard"); shoot("hard") },
    shot("set_targets") { missions(MATHS); press("Targets") },
    shot("set_steps") { missions(MATHS); press("Steps"); pressIcon("More"); pressIcon("More") },
    shot("set_shake") { missions(MATHS); press("Shake") },
    shot("set_squats") { missions(MATHS, ChallengeSpec.Squats(20)); press("Squats") },
    shot("set_find") { missions(MATHS); press("Find it"); shoot(); press("Book"); press("Potted plant"); pressIcon("More"); shoot("more") },

    shot("spot") { view = Views.basin(); missions(MATHS); press("Photo spot") },
    shot("spot_taken") {
        phone.allow()
        time(22, 49)
        view = Views.basin()
        val a = add(alarm(5, 0).copy(challenges = listOf(MATHS)))
        val app = AppState(Screen.HOME).apply { edit(a, false) }
        show { SpotPage(app, Views.basin()) }
    },
    shot("spot_refused") { blind = true; missions(MATHS); phone.forbid(Manifest.permission.CAMERA); press("Photo spot") },

    shot("try_maths") { rehearse(MATHS) },
    shot("try_light") { feel.room.value = 212f; rehearse(ChallengeSpec.Light(120)) },
    shot("try_squats") { rehearse(ChallengeSpec.Squats(15)) },
    shot("try_quiz") { rehearse(ChallengeSpec.Quiz()) },
    shot("try_targets") { rehearse(ChallengeSpec.Targets(2)) },
    shot("try_find") { view = Views.table(); rehearse(ChallengeSpec.FindIt()) },

    shot("ready") { phone.allow(); time(22, 48); alarms(); app(Screen.HOME, Screen.READY) },
    shot("ready_not") {
        time(22, 48)
        alarms().let { add(it.copy(volumePercent = 30)) }
        phone.battery(9)
        app(Screen.HOME, Screen.READY)
    },
    shot("ready_spot") {
        time(22, 48)
        phone.allow()
        add(alarm(5, 0).copy(challenges = listOf(ChallengeSpec.PhotoSpot("gone.jpg", "Washbasin"), ChallengeSpec.FindIt())))
        app(Screen.HOME, Screen.READY)
    },
    shot("ready_none") { phone.allow(); time(22, 48); app(Screen.HOME, Screen.READY) },
    shot("setup") {
        time(20, 10)
        app(Screen.HOME, Screen.SETUP)
        shoot()
        // On a short phone the line starts out under the big button.
        scrollDown()
        press("App was denied access")
        shoot("denied")
    },
    shot("setup_done") { phone.allow(); time(20, 10); app(Screen.HOME, Screen.SETUP) },

    shot("settings") {
        phone.allow(); time(22, 48); alarms()
        AlarmStore.userName = "Asha"
        app(Screen.HOME, Screen.SETTINGS)
        shoot()
        scrollDown()
        shoot("low")
    },
    shot("settings_city") { phone.allow(); time(7, 10); app(Screen.HOME, Screen.SETTINGS); press("Sunrise") },
    shot("settings_name") { phone.allow(); time(7, 10); app(Screen.HOME, Screen.SETTINGS); press("Your name") },
    shot("passages") {
        AlarmStore.addPassage("The Constitution is not a mere lawyers' document, it is a vehicle of life, and its spirit is always the spirit of the age.")
        AlarmStore.addPassage("Article 32 is the heart and soul of the Constitution.")
        time(20, 0)
        app(Screen.HOME, Screen.PASSAGES)
    },
    shot("passages_none") { time(20, 0); app(Screen.HOME, Screen.PASSAGES) },
    shot("licences") { time(20, 0); app(Screen.HOME, Screen.LICENCES) },

    shot("mornings") {
        phone.allow(); time(9, 20); alarms(); mornings()
        app(Screen.MORNINGS)
        shoot()
        pressIcon("14 May")
        shoot("day")
    },
    shot("mornings_none") { phone.allow(); time(9, 20); app(Screen.MORNINGS) }
)

// -------------------------------------------------------------------- ringing

/** Every ring in the tests is another one. */
private var rings = 0

private fun Studio.ring(
    alarm: Alarm = alarm(5, 0, "Polity, chapter 7").copy(challenges = listOf(MATHS, TYPING, CODE), snoozeMinutes = 5),
    hour: Int = 5, minute: Int = 0, used: Int = 0, wake: Int? = null, prepare: RingSession.() -> Unit = {}
): RingSession {
    phone.allow()
    time(hour, minute, 19)
    val since = at(5, 19, 5, 0) + ++rings
    val ringing = Ringing(alarm, since, alarm.missionsAfter(used), used)
    AlarmService.pretend(ringing, wake?.let { WakeEvent(since, "Polity", "Woke up", it, since) })
    return RingSession.of(context, ringing, feel).apply(prepare)
}

private fun Studio.flow(pull: Float = 0f, typed: String? = null, passage: String? = null, keyboard: Boolean = false) {
    if (pull != 0f || typed != null || passage != null) pretend = Pretend(pull = pull, typed = typed, passage = passage)
    show(keyboard) { RingFlow({}) }
}

/** A ring that has come to [spec], the second of three missions. */
private fun Studio.during(spec: ChallengeSpec, with: Pretend = Pretend(), keyboard: Boolean = false, prepare: RingSession.() -> Unit = {}) {
    ring(only(MATHS, spec, TYPING)) { at(1); prepare() }
    pretend = with
    flow(keyboard = keyboard)
}

private fun RingSession.at(step: Int) {
    phase = Phase.MISSIONS
    repeat(step) { next() }
}

/** Makes the quiz begin with the question that has the most of something. */
private fun longest(of: (Question) -> Int) {
    val q = QuizBank.all(context).maxBy(of)
    QuizLog(mapOf(q.id to Memo(1, 1, 1))).save()
}

private const val ARTICLE = "Article 21 says that no person shall be deprived of his life or personal liberty except according to procedure " +
    "established by law, and the Supreme Court has read into these few words the right to privacy, to health and to a clean environment."

private fun only(vararg missions: ChallengeSpec) = alarm(5, 0).copy(challenges = missions.toList())

val RINGS: Map<String, Shot> = linkedMapOf(
    shot("ring") { ring(); flow() },
    shot("ring_quarter") { ring(); flow(.25f) },
    shot("ring_half") { ring(); flow(.5f) },
    shot("ring_most") { ring(); flow(.9f) },
    shot("ring_last") { ring(used = 1); flow() },
    shot("ring_plain") { ring(only()); flow() },
    shot("ring_plain_half") { ring(only()); flow(.5f) },
    shot("ring_photo") { ring(only(MATHS).copy(wallpaper = photo(), snoozeMinutes = 5)); flow() },
    shot("ring_test") { ring(only().copy(id = Alarm.TEST_ID)); flow() },

    shot("maths") { ring { at(0) }; flow(typed = "24") },
    shot("maths_easy") { ring(only(ChallengeSpec.Maths(MathDifficulty.EASY, 3))) { at(0) }; seed = 3; flow() },
    shot("maths_words") { ring(only(ChallengeSpec.Maths(MathDifficulty.MEDIUM, 3))) { at(0) }; seed = 21; flow(typed = "7") },
    shot("maths_long") { ring(only(ChallengeSpec.Maths(MathDifficulty.HARD, 3))) { at(0) }; seed = 9; flow(typed = "118") },
    shot("maths_wrong") {
        ring { at(0) }
        flow(typed = "1")
        rule.mainClock.autoAdvance = false
        pressIcon("Done")
        pass(600)
    },
    shot("maths_second") { ring(only(MATHS, CODE)) { at(0) }; seed = 14; flow(typed = "340") },

    shot("type") { ring { at(1) }; flow(typed = ARTICLE.take(61), passage = ARTICLE, keyboard = true) },
    shot("type_start") { ring { at(1) }; flow(passage = ARTICLE, keyboard = true) },
    shot("type_wrong") { ring { at(1) }; flow(typed = ARTICLE.take(140) + "xq", passage = ARTICLE, keyboard = true) },
    shot("type_hindi") {
        ring { at(1) }
        val p = "संविधान की प्रस्तावना में भारत को संप्रभु, समाजवादी, पंथनिरपेक्ष, लोकतांत्रिक गणराज्य घोषित किया गया है।"
        flow(typed = p.take(30), passage = p, keyboard = true)
    },

    shot("look_for") { ring { at(2) }; flow() },
    shot("look_for_long") { ring { at(2); doing.searched = 200 }; flow() },

    shot("light") { feel.room.value = 38f; during(ChallengeSpec.Light(90)) { seeLight(2f) } },
    shot("light_weak") { feel.room.value = 62f; during(ChallengeSpec.Light(90)) { seeLight(2f) }; pass(2600) },
    shot("light_dark") { feel.room.value = 0f; ring(only(ChallengeSpec.Light(90), MATHS)) { at(0) }; flow() },
    shot("light_on") { feel.room.value = 140f; during(ChallengeSpec.Light(90)) { seeLight(2f) }; pass(1500) },
    shot("light_bright") { feel.room.value = 300f; during(ChallengeSpec.Light(90)) },
    shot("spot_go") { view = Views.table(); during(spot(), Pretend(near = .24f)) },
    shot("spot_near") { view = Views.basin(); during(spot(), Pretend(near = .8f)) },
    shot("spot_there") { view = Views.basin(); during(spot(), Pretend(near = 1f)) },
    shot("quiz") { during(ChallengeSpec.Quiz(count = 3)) },
    shot("quiz_wrong") { during(ChallengeSpec.Quiz(count = 3), Pretend(pick = 2)) },
    shot("quiz_right") { seed = 23; during(ChallengeSpec.Quiz(setOf(Subject.GEOGRAPHY), 1), Pretend(pick = 0)) },
    // The longest question, reason and answers there are.
    shot("quiz_long") { longest { it.text.length }; during(ChallengeSpec.Quiz(count = 3)) },
    shot("quiz_long_answers") { longest { q -> q.answers.sumOf { it.length } }; during(ChallengeSpec.Quiz(count = 3)) },
    shot("quiz_long_why") { longest { it.why.length }; during(ChallengeSpec.Quiz(count = 3), Pretend(pick = 1)) },
    shot("memory") { during(ChallengeSpec.Memory(MemoryLevel.MEDIUM, 3)) },
    shot("memory_repeat") { during(ChallengeSpec.Memory(MemoryLevel.MEDIUM, 3), Pretend(recall = Recall.REPEAT)) },
    shot("memory_wrong") { during(ChallengeSpec.Memory(MemoryLevel.HARD, 3), Pretend(recall = Recall.WRONG)) },
    shot("memory_easy") { during(ChallengeSpec.Memory(MemoryLevel.EASY, 1), Pretend(recall = Recall.RIGHT)) },
    shot("targets") { during(ChallengeSpec.Targets(3), keyboard = true) },
    shot("targets_two") { during(ChallengeSpec.Targets(3), Pretend(targets = DAY.take(2)), keyboard = true) },
    shot("targets_done") { during(ChallengeSpec.Targets(3), Pretend(targets = DAY.toList()), keyboard = true) },
    shot("targets_closed") { during(ChallengeSpec.Targets(1)) },
    shot("steps") { during(ChallengeSpec.Steps(30)) { doing.counted = 11; doing.progress = 11 / 30f } },
    shot("steps_start") { ring(only(ChallengeSpec.Steps(30))) { at(0) }; flow() },
    shot("shake") { during(ChallengeSpec.Shake(40)) { doing.counted = 27; doing.progress = 27 / 40f } },
    shot("squats") { during(ChallengeSpec.Squats(15)) { doing.counted = 9; doing.progress = .6f } },
    shot("squats_done") { ring(only(MATHS, ChallengeSpec.Squats(15))) { at(1); doing.counted = 15; doing.progress = 1f }; flow() },
    shot("find") { view = Views.table(); during(ChallengeSpec.FindIt(setOf(Item.CUP), 1)) },
    shot("find_seen") {
        view = Views.table()
        during(ChallengeSpec.FindIt(setOf(Item.CUP), 1), Pretend(sight = Sight(Item.CUP, .6f, .33f, .37f, .70f, .78f)))
    },
    shot("find_found") {
        view = Views.table()
        during(ChallengeSpec.FindIt(setOf(Item.CUP), 1), Pretend(sight = Sight(Item.CUP, .8f, .33f, .37f, .70f, .78f), found = true))
    },
    shot("find_long") { during(ChallengeSpec.FindIt(setOf(Item.MOTORBIKE, Item.FRUIT), 2)) },
    shot("five") {
        ring(only(MATHS, ChallengeSpec.Squats(), ChallengeSpec.Quiz(), ChallengeSpec.Targets(), CODE)) { at(2) }
        flow()
    },

    shot("morning") {
        AlarmStore.userName = "Asha"
        mornings()
        AlarmStore.logEvent(woke(at(5, 19, 5, 0), 380))
        ring(minute = 6, wake = 380) { phase = Phase.MORNING }
        flow()
    },
    shot("morning_first") {
        AlarmStore.logEvent(woke(at(5, 19, 5, 0), 48))
        ring(hour = 7, minute = 1, wake = 48) { phase = Phase.MORNING }
        flow()
    },
    shot("morning_targets") {
        AlarmStore.userName = "Asha"
        mornings()
        AlarmStore.logEvent(woke(at(5, 19, 5, 0), 380))
        ring(minute = 6, wake = 380) { phase = Phase.MORNING }
        targets(*DAY, done = 1)
        flow()
    },
    // A long name on a phone with a tall status bar still leaves the time its room.
    shot("morning_long") {
        head = 52
        AlarmStore.userName = "Chandrasekhar"
        AlarmStore.logEvent(woke(at(5, 19, 13, 0), 380))
        ring(hour = 13, minute = 6, wake = 380) { phase = Phase.MORNING }
        flow()
    },
    shot("snoozed") { ring { phase = Phase.SNOOZED }; flow() },
    shot("tested") { ring(only().copy(id = Alarm.TEST_ID)) { phase = Phase.TESTED }; flow() }
)

/** Every screen that holds a mission, on phones of every shape. */
private val MISSIONS = listOf(
    "light", "spot_go", "quiz", "quiz_long", "quiz_long_why", "memory_repeat", "targets_two", "steps", "squats_done", "find_seen", "find_long"
)

private val SHORT = listOf(
    "home_night", "home_targets", "edit", "edit_time", "missions", "ready", "setup", "mornings", "scan",
    "set_light", "set_quiz", "set_memory", "set_find", "set_spot", "set_type", "spot", "spot_taken", "try_squats",
    "ring", "ring_half", "maths", "maths_words", "type", "look_for", "morning", "morning_targets", "snoozed"
) + MISSIONS

private val TALL = listOf(
    "home_night", "edit", "edit_time", "missions", "ready", "setup", "mornings", "scan", "settings",
    "set_find", "spot", "try_light",
    "ring", "ring_half", "maths", "maths_words", "type", "look_for", "morning", "morning_targets", "snoozed", "tested"
) + MISSIONS

private fun names(shots: Collection<String>) = shots.map { arrayOf<Any>(it) }

@RunWith(ParameterizedRobolectricTestRunner::class)
class PagePictures(private val name: String) : Studio(name) {
    @Test fun picture() = run(PAGES.getValue(name))

    companion object {
        @JvmStatic @Parameters(name = "{0}") fun all() = names(PAGES.keys)
    }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
class RingPictures(private val name: String) : Studio(name) {
    @Test fun picture() = run(RINGS.getValue(name))

    companion object {
        @JvmStatic @Parameters(name = "{0}") fun all() = names(RINGS.keys)
    }
}

/** The same on a short old phone, 360 by 640. */
@Config(qualifiers = "en-rIN-w360dp-h640dp-xhdpi")
@RunWith(ParameterizedRobolectricTestRunner::class)
class ShortPictures(private val name: String) : Studio("short_$name") {
    @Test fun picture() {
        run(PAGES[name] ?: RINGS.getValue(name))
    }

    companion object {
        @JvmStatic @Parameters(name = "{0}") fun all() = names(SHORT)
    }
}

/** The same below a tall status bar, on a phone with a large camera hole. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class TallBarPictures(private val name: String) : Studio("tall_$name") {
    @Test fun picture() {
        head = 52
        run(PAGES[name] ?: RINGS.getValue(name))
    }

    companion object {
        @JvmStatic @Parameters(name = "{0}") fun all() = names(TALL)
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/QuizTest.kt`

```kotlin
package com.amrit.jaago

import com.amrit.jaago.model.Subject
import com.amrit.jaago.quiz.Memo
import com.amrit.jaago.quiz.Question
import com.amrit.jaago.quiz.QuizBank
import com.amrit.jaago.quiz.QuizLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import kotlin.random.Random

/** The questions themselves, and which of them comes when. */
@RunWith(RobolectricTestRunner::class)
class QuizTest {

    private val lines = File("src/main/res/raw/questions.txt").readLines()
    private val bank = QuizBank.parse(lines.asSequence())

    @Test fun `every question can be asked`() {
        val written = lines.filter { it.isNotBlank() && !it.startsWith("#") && !it.startsWith("[") }
        assertEquals("a line was not understood", written.size, bank.size)
        for (q in bank) {
            assertEquals(q.text, 4, q.answers.map { it.lowercase() }.toSet().size)
            assertTrue(q.text, q.answers.all { it.length in 1..46 } && q.text.length in 12..95 && q.why.length in 8..108)
            assertTrue(q.text, q.text.last() in "?…" && q.why.last() == '.')
            // Nothing that the app's letters cannot draw.
            assertTrue(q.text, (q.text + q.answers + q.why).none { it in "\t|\"'" })
        }
        assertEquals("two questions are the same", bank.size, bank.map { it.id }.toSet().size)
        for (s in Subject.values()) assertTrue("too few for $s", bank.count { it.subject == s } >= 60)
    }

    @Test fun `the longest answer is not always the right one`() {
        val longest = bank.count { q -> q.answers.drop(1).all { it.length < q.right.length } }
        assertTrue("$longest of ${bank.size}", longest < bank.size * .4)
    }

    private fun QuizLog.next(today: Int, n: Int = 1) = draw(few, Subject.values().toSet(), n, today, Random(today))
    private val few = (1..6).map { Question(Subject.POLITY, "Question $it?", listOf("a", "b", "c", "d"), "Because.") }

    @Test fun `a wrong one comes back tomorrow, then once more, then it rests`() {
        val log = QuizLog()
        val q = few[2].id
        log.answer(q, right = false, today = 100)
        assertEquals(1, log.waiting)
        // Not again on the same morning, for there are others,
        assertFalse(q in log.next(100, 5).map { it.id })
        // but first thing on the next.
        assertEquals(q, log.next(101).single().id)
        log.answer(q, right = true, today = 101)
        assertFalse(q in log.next(103, 5).map { it.id })
        assertEquals(q, log.next(104).single().id)
        log.answer(q, right = true, today = 104)
        assertEquals(0, log.waiting)
        assertEquals("now it is the last of all", q, log.next(150, 6).last().id)
        // Wrong again after all: it starts from the beginning.
        log.answer(q, right = false, today = 150)
        assertEquals(q, log.next(151).single().id)
    }

    @Test fun `a week without the alarm loses nothing`() {
        val log = QuizLog(mapOf(few[0].id to Memo(100, 101, 1), few[1].id to Memo(99, 100, 1)))
        assertEquals(listOf(few[1].id, few[0].id), log.next(110, 2).map { it.id })
    }

    @Test fun `new ones first, then those that were asked longest ago`() {
        val log = QuizLog()
        few.take(4).forEachIndexed { i, q -> log.answer(q.id, right = true, today = 100 + i) }
        val order = log.next(120, 6).map { it.id }
        assertEquals(few.drop(4).map { it.id }.toSet(), order.take(2).toSet())
        assertEquals(few.take(4).map { it.id }, order.drop(2))
        // Only the subjects that were chosen, and none twice in one morning
        assertTrue(log.draw(few, setOf(Subject.HISTORY), 1, 120, Random(1)).isEmpty())
        assertEquals(5, log.draw(few, setOf(Subject.POLITY), 9, 120, Random(1), setOf(few[5].id)).size)
    }

    @Test fun `what it remembers survives being written down, and a torn note is no crash`() {
        assertEquals(emptyMap<Int, Memo>(), QuizLog.read(""))
        assertEquals(emptyMap<Int, Memo>(), QuizLog.read("{\"12\":[1,"))
        val read = QuizLog.read("{\"-77\":[100,101,1],\"x\":[1,2,3],\"5\":[99,0,0]}")
        assertEquals(setOf(-77, 5), read.keys)
        assertEquals(listOf(100, 101, 1), read.getValue(-77).let { listOf(it.asked, it.due, it.gap) })
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/Studio.kt`

```kotlin
package com.amrit.jaago

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.body.LocalSenses
import com.amrit.jaago.model.Alarm
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.WakeEvent
import com.amrit.jaago.ui.App
import com.amrit.jaago.ui.AppState
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.kit.Frame
import com.amrit.jaago.ui.ring.LocalLuck
import com.amrit.jaago.ui.ring.LocalPretend
import com.amrit.jaago.ui.ring.Pretend
import com.amrit.jaago.ui.scan.LocalPretendCamera
import com.amrit.jaago.ui.scene.LocalStill
import com.amrit.jaago.ui.scene.Paintings
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.robolectric.Shadows.shadowOf
import java.io.File
import kotlin.math.abs
import kotlin.random.Random

/**
 * Opens the real screens on a make-believe phone and photographs them. The
 * pictures land in build/shots; look at them after every change to the looks.
 */
abstract class Studio(private val file: String) {

    @get:Rule(order = 0) val phone = Phone()
    @get:Rule(order = 1) val rule = createAndroidComposeRule<ComponentActivity>()

    /** Where the questions come from. Another number, other questions. */
    var seed = 7

    /** Three buttons at the bottom instead of the gesture bar. */
    var buttons = false

    /** How tall the status bar is. Phones with a large camera hole have more. */
    var head = 36

    /** Off, nothing moves by itself and nothing goes on to the next screen. */
    var still = true

    /** What the sensors feel. */
    val feel = Feel()

    /** What the camera looks at; without it, a bathroom shelf with a barcode. */
    var view: Bitmap? = null

    /** No camera at all, only Android's question whether it may be used. */
    var blind = false

    /** What a mission shows as if somebody had done it. */
    internal var pretend = Pretend()

    private var shot = 0

    fun time(hour: Int, minute: Int, day: Int = 18) = phone.clock(at(5, day, hour, minute))

    // ------------------------------------------------------------- the set

    fun show(keyboard: Boolean = false, content: @Composable () -> Unit) {
        (0..6).forEach { Paintings.loadNow(context, it) }
        // Something always moves on a real phone, so time only passes when it is told to.
        if (!still) rule.mainClock.autoAdvance = false
        rule.setContent {
            CompositionLocalProvider(
                LocalStill provides still,
                LocalLuck provides remember { Random(seed) },
                LocalPretendCamera provides if (blind) null else { modifier ->
                    val picture = view
                    if (picture == null) Shelf(modifier)
                    else Image(remember(picture) { picture.asImageBitmap() }, null, modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                },
                LocalSenses provides feel,
                LocalPretend provides pretend
            ) { Frame { content() } }
        }
        bars(keyboard)
        settle()
    }

    /** What the system bars and the keyboard cover, as on a tall phone with a camera hole. */
    fun bars(keyboard: Boolean = false) = rule.runOnUiThread {
        val px = rule.activity.resources.displayMetrics.density
        val foot = if (buttons) 48 else 24
        val insets = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, (head * px).toInt(), 0, 0))
            .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, (foot * px).toInt()))
            .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, if (keyboard) (316 * px).toInt() else 0))
            .setVisible(WindowInsetsCompat.Type.ime(), keyboard)
            .build()
        ViewCompat.dispatchApplyWindowInsets(rule.activity.findViewById(android.R.id.content), insets)
    }

    fun app(vararg start: Screen, prepare: AppState.() -> Unit = {}): AppState {
        val app = AppState(*start).apply(prepare)
        show { App(app) }
        return app
    }

    /** Pictures are loaded on other threads, so ask a few times. */
    fun settle() {
        repeat(5) {
            rule.waitForIdle()
            Thread.sleep(20)
            shadowOf(Looper.getMainLooper()).idle()
        }
        rule.waitForIdle()
    }

    /** Lets [millis] pass on the screen. */
    fun pass(millis: Long) {
        rule.mainClock.advanceTimeBy(millis)
        settle()
    }

    fun press(words: String) {
        val node = rule.onAllNodesWithText(words, substring = true, useUnmergedTree = true).onFirst()
        runCatching { node.performScrollTo() }
        node.performClick()
        settle()
    }

    /** Something that says exactly this, and is on top. */
    fun key(words: String) {
        rule.onAllNodesWithText(words, useUnmergedTree = true).onLast().performClick()
        settle()
    }

    fun pressIcon(name: String) {
        val node = rule.onAllNodesWithContentDescription(name, substring = true).onFirst()
        runCatching { node.performScrollTo() }
        node.performClick()
        settle()
    }

    fun hold(words: String) {
        rule.onAllNodesWithText(words, substring = true).onFirst().performTouchInput { longClick() }
        settle()
    }

    /** Pushes the page up a few times, or down for less than none. */
    fun scrollDown(times: Int = 1) {
        repeat(abs(times)) {
            rule.onRoot().performTouchInput {
                if (times > 0) swipeUp(startY = height * .8f, endY = height * .2f, durationMillis = 300)
                else swipeDown(startY = height * .3f, endY = height * .8f, durationMillis = 300)
            }
            settle()
        }
    }


    // ------------------------------------------------------------- the camera

    /** One picture. [part] tells several from the same test apart. */
    fun shoot(part: String = "") {
        val name = if (part.isEmpty()) file else "${file}_$part"
        settle()
        val view = rule.activity.window.decorView
        val picture = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        var result = -1
        rule.runOnUiThread {
            PixelCopy.request(rule.activity.window, picture, { result = it }, Handler(Looper.getMainLooper()))
        }
        settle()
        assertTrue("no picture: $result", result == PixelCopy.SUCCESS)
        val folder = File(System.getProperty("arise.shots") ?: "build/shots")
        save(picture, File(folder, "full/$name.jpg"), 92)
        val half = Bitmap.createScaledBitmap(picture, picture.width / 2, picture.height / 2, true)
        save(half, File(folder, "half/$name.jpg"), 84)
        shot++
    }

    private fun save(picture: Bitmap, to: File, quality: Int) {
        to.parentFile!!.mkdirs()
        to.outputStream().use { picture.compress(Bitmap.CompressFormat.JPEG, quality, it) }
    }

    fun run(work: Studio.() -> Unit) {
        work()
        if (shot == 0) shoot()
    }

    // ------------------------------------------------------------- the actors

    fun add(alarm: Alarm): Alarm {
        AlarmStore.upsert(alarm)
        AlarmScheduler.schedule(context, alarm)
        return alarm
    }

    /** The alarms of the approved pictures. */
    fun alarms(): Alarm {
        val main = add(
            alarm(5, 0).copy(days = Alarm.WEEKDAYS + java.util.Calendar.SATURDAY, challenges = listOf(MATHS, TYPING, CODE), snoozeMinutes = 5)
        )
        add(alarm(6, 30, "Sunday revision").copy(days = setOf(java.util.Calendar.SUNDAY), challenges = listOf(MATHS)))
        add(alarm(13, 45, "Power nap").copy(enabled = false))
        return main
    }

    fun mornings() {
        val luck = Random(12)
        for (day in 1..30) if (day % 9 != 4) AlarmStore.logEvent(woke(at(4, day, 5, 0), 200 + luck.nextInt(900)))
        for (day in 1..18) {
            val sunday = day % 7 == 2
            val ring = at(5, day, if (sunday) 6 else 5, if (sunday) 30 else 0)
            if (day == 4) AlarmStore.logEvent(WakeEvent(ring, "Polity", "Missed, silenced automatically", 900, ring))
            else AlarmStore.logEvent(woke(ring, 150 + luck.nextInt(620)))
        }
    }

    /** The evening's picture of the washbasin, kept as the app keeps it. */
    fun spot(): ChallengeSpec.PhotoSpot {
        val to = File(context.filesDir, "spots/basin.jpg").apply { parentFile!!.mkdirs() }
        to.outputStream().use { Views.basin().compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return ChallengeSpec.PhotoSpot(to.name, "Washbasin, bathroom")
    }

    /** A picture of the user's own: hills in the evening. */
    fun photo(): String {
        val b = Bitmap.createBitmap(900, 1600, Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(b)
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        p.shader = android.graphics.LinearGradient(
            0f, 0f, 0f, 1600f, intArrayOf(0xFF365C7D.toInt(), 0xFFE58C5A.toInt(), 0xFF5A3A2E.toInt()), null, android.graphics.Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, 900f, 1600f, p)
        p.shader = null
        listOf(0xFF6B4A44, 0xFF4A3735, 0xFF2C2425).forEachIndexed { i, colour ->
            p.color = colour.toInt()
            c.drawCircle(200f + 260 * i, 1700f + 60 * i, 760f - 90 * i, p)
        }
        val to = File(context.filesDir, "wallpapers/hills.jpg").apply { parentFile!!.mkdirs() }
        to.outputStream().use { b.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return Alarm.PHOTO_PREFIX + to.name
    }
}

/** A bathroom shelf for the camera to look at. */
@Composable
private fun Shelf(modifier: Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val u = size.width / 360f
        drawRect(Brush.verticalGradient(listOf(Color(0xFF5E564C), Color(0xFF8D8271), Color(0xFF4A4238))))
        drawRect(Color(0xFF3B332B), Offset(0f, 560 * u), Size(size.width, 40 * u))
        drawRoundRect(Color(0xFFB9D2D6), Offset(292 * u, 250 * u), Size(90 * u, 310 * u), CornerRadius(20 * u))
        drawRoundRect(Color(0xFFF4F1EA), Offset(48 * u, 330 * u), Size(262 * u, 232 * u), CornerRadius(8 * u))
        drawRect(Color(0xFFC8372D), Offset(48 * u, 330 * u), Size(262 * u, 58 * u))
        val bars = Random(3)
        var x = 96f
        while (x < 262f) {
            val w = 1.2f + bars.nextInt(4) * 1.1f
            drawRect(Color(0xFF15120F), Offset(x * u, 412 * u), Size(w * u, 92 * u))
            x += w + 1.4f + bars.nextInt(3) * 1.2f
        }
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/Views.kt`

```kotlin
package com.amrit.jaago

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import com.amrit.jaago.body.Push
import com.amrit.jaago.body.Senses
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

/** A room and a hand for the phone to feel. The test sets the light and moves the hand. */
class Feel : Senses {
    override var hasLight = true
    override var hasMotion = true
    val room = MutableStateFlow(3f)
    val hand = MutableSharedFlow<Push>(extraBufferCapacity = 50_000)

    override fun light(): Flow<Float> = room
    override fun motion(): Flow<Push> = hand
}

/** What the camera looks at in the pictures: 900 by 900, drawn by hand. */
object Views {

    private fun draw(work: Canvas.(Paint) -> Unit): Bitmap = Bitmap.createBitmap(900, 900, Bitmap.Config.ARGB_8888).also {
        Canvas(it).work(Paint(Paint.ANTI_ALIAS_FLAG))
    }

    private fun Paint.fade(y0: Float, y1: Float, vararg colours: Long): Paint = apply {
        shader = LinearGradient(0f, y0, 0f, y1, colours.map { it.toInt() }.toIntArray(), null, Shader.TileMode.CLAMP)
    }

    private fun Paint.plain(colour: Long): Paint = apply { shader = null; color = colour.toInt() }

    /** A washbasin below a mirror. */
    fun basin(): Bitmap = draw { p ->
        drawRect(0f, 0f, 900f, 900f, p.fade(0f, 900f, 0xFFB9C7C4, 0xFF8EA19F))
        p.plain(0xFFA9BAB7)
        for (i in 0..9) { drawRect(0f, i * 100f, 900f, i * 100f + 4, p); drawRect(i * 100f, 0f, i * 100f + 4, 900f, p) }
        drawRoundRect(230f, 60f, 670f, 470f, 40f, 40f, p.plain(0xFF5B4632))
        drawRoundRect(256f, 86f, 644f, 444f, 26f, 26f, p.fade(86f, 444f, 0xFFDDE8EA, 0xFF9FB6BC))
        p.plain(0x66FFFFFF)
        drawPath(Path().apply { moveTo(300f, 444f); lineTo(470f, 86f); lineTo(540f, 86f); lineTo(370f, 444f); close() }, p)
        drawRect(120f, 520f, 780f, 548f, p.plain(0xFF6E5842))
        // Soap, two brushes in a glass
        drawRoundRect(170f, 448f, 236f, 520f, 14f, 14f, p.plain(0xFFE07A5F))
        drawRoundRect(690f, 430f, 756f, 520f, 10f, 10f, p.plain(0xFFCFE3E8))
        drawRoundRect(702f, 350f, 716f, 500f, 6f, 6f, p.plain(0xFF3D8361))
        drawRoundRect(728f, 336f, 742f, 500f, 6f, 6f, p.plain(0xFFD9A441))
        drawRoundRect(150f, 640f, 750f, 800f, 80f, 80f, p.fade(640f, 800f, 0xFFFFFFFF, 0xFFD3DBDB))
        drawOval(210f, 610f, 690f, 700f, p.plain(0xFFE9EFEF))
        drawOval(250f, 628f, 650f, 690f, p.fade(628f, 690f, 0xFF93A5A6, 0xFFC4D0D0))
        drawRoundRect(432f, 560f, 468f, 640f, 12f, 12f, p.plain(0xFF79878B))
        drawRoundRect(400f, 556f, 500f, 584f, 14f, 14f, p.plain(0xFF8F9DA1))
        drawRoundRect(380f, 800f, 520f, 900f, 10f, 10f, p.fade(800f, 900f, 0xFFD3DBDB, 0xFFA9B5B5))
    }

    /** A cup and a book on a table; the cup stands from .33, .38 to .70, .78. */
    fun table(): Bitmap = draw { p ->
        drawRect(0f, 0f, 900f, 420f, p.fade(0f, 420f, 0xFF7C8D86, 0xFF5E6E69))
        drawRect(0f, 420f, 900f, 900f, p.fade(420f, 900f, 0xFFB07F4F, 0xFF7E5431))
        p.plain(0x33000000)
        for (i in 0..7) drawRect(0f, 470f + i * 58, 900f, 473f + i * 58, p)
        drawRoundRect(40f, 560f, 330f, 640f, 10f, 10f, p.plain(0xFF27566B))
        drawRoundRect(52f, 612f, 322f, 632f, 4f, 4f, p.plain(0xFFF1E9D8))
        drawOval(300f, 660f, 640f, 730f, p.plain(0x55000000))
        p.plain(0xFFF4EFE6)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 30f
        drawOval(520f, 430f, 630f, 580f, p)
        p.style = Paint.Style.FILL
        drawPath(Path().apply { moveTo(310f, 370f); lineTo(566f, 370f); lineTo(530f, 690f); lineTo(346f, 690f); close() }, p.fade(370f, 690f, 0xFFFBF7EF, 0xFFD2C8B6))
        drawOval(310f, 340f, 566f, 402f, p.plain(0xFFFFFFFF))
        drawOval(330f, 352f, 546f, 394f, p.plain(0xFF5A3622))
    }
}
```

---

## `app/src/test/java/com/amrit/jaago/WalkTest.kt`

```kotlin
package com.amrit.jaago

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.amrit.jaago.alarm.AlarmService
import com.amrit.jaago.alarm.Ringing
import com.amrit.jaago.body.Push
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.ChallengeSpec
import com.amrit.jaago.model.MathDifficulty
import com.amrit.jaago.model.MemoryLevel
import com.amrit.jaago.quiz.Question
import com.amrit.jaago.quiz.QuizBank
import com.amrit.jaago.quiz.QuizLog
import com.amrit.jaago.ui.Screen
import com.amrit.jaago.ui.edit.Setup
import com.amrit.jaago.ui.ring.Phase
import com.amrit.jaago.ui.ring.RingFlow
import com.amrit.jaago.ui.ring.RingSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Somebody does the missions, from the first tap to the quiet morning. */
@RunWith(RobolectricTestRunner::class)
class WalkTest : Studio("walk") {

    private lateinit var s: RingSession

    /** An alarm with these missions rings, and the sun has been pulled up. */
    private fun begin(vararg missions: ChallengeSpec) {
        phone.allow()
        time(5, 0, 19)
        val a = alarm(5, 0).copy(challenges = missions.toList())
        val ringing = Ringing(a, at(5, 19, 5, 0) + missions.contentHashCode(), a.challenges, 0)
        AlarmService.pretend(ringing)
        s = RingSession.of(context, ringing, feel)
        s.phase = Phase.MISSIONS
        still = false
        show { RingFlow({}) }
        pass(600)
    }

    private fun sees(words: String) = rule.onAllNodesWithText(words, substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** The sensor's clock only ever runs forward, whatever the hand does next. */
    private var clock = 0.0

    private fun move(pushes: Sequence<Push>) {
        val from = clock
        var first = Double.NaN
        for (p in pushes) {
            if (first.isNaN()) first = p.at
            clock = from + p.at - first + .02
            assertTrue(feel.hand.tryEmit(Push(clock, p.x, p.y, p.z)))
        }
        pass(100)
    }

    private fun question(): Question = QuizBank.all(context).single { sees(it.text) }

    @Test fun `right answers end the quiz, a wrong one costs time and comes back`() {
        begin(ChallengeSpec.Quiz(count = 2))
        val first = question()
        key(first.answers[2])
        pass(300)
        assertTrue("it says why", sees(first.why))
        assertEquals(1, QuizLog.load().waiting)
        assertEquals("no hurry", 0, s.step)
        pass(5200)
        val second = question()
        assertTrue(second.id != first.id)
        key(second.right)
        pass(1300)
        val third = question()
        assertTrue(third.id !in setOf(first.id, second.id))
        assertEquals(Phase.MISSIONS, s.phase)
        key(third.right)
        pass(1300)
        assertEquals(Phase.MORNING, s.phase)
        assertEquals("only the wrong one waits", 1, QuizLog.load().waiting)
    }

    private fun lit(): List<String> = (1..25).map { "Tile $it" }.filter { name ->
        rule.onAllNodesWithContentDescription(name).fetchSemanticsNodes().singleOrNull { it.config.getOrNull(SemanticsProperties.ContentDescription) == listOf(name) }
            ?.config?.getOrNull(SemanticsProperties.Selected) == true
    }

    @Test fun `the lit tiles are tapped again, round after round`() {
        begin(ChallengeSpec.Memory(MemoryLevel.MEDIUM, 3))
        var tiles = 0
        for (round in 1..3) {
            pass(400)
            val lit = lit()
            assertEquals("round $round", if (round == 1) lit.size else tiles + 1, lit.size)
            tiles = lit.size
            pass(700L + 1500 + 280 * tiles)
            assertEquals("they are dark again", emptyList<String>(), lit())
            lit.forEach { rule.onNodeWithContentDescription(it).performClick() }
            pass(300)
            assertTrue(sees("Right"))
            pass(900)
        }
        assertEquals(Phase.MORNING, s.phase)
    }

    @Test fun `a wrong tile shows them once more`() {
        begin(ChallengeSpec.Memory(MemoryLevel.EASY, 1))
        val lit = lit()
        pass(5000)
        val wrong = (1..9).map { "Tile $it" }.first { it !in lit }
        rule.onNodeWithContentDescription(wrong).performClick()
        pass(300)
        assertTrue(sees("Not that one"))
        pass(2200)
        assertTrue("other tiles now", sees("Look closely"))
        assertEquals(Phase.MISSIONS, s.phase)
    }

    @Test fun `the targets of the day are written down and kept`() {
        begin(ChallengeSpec.Targets(2))
        rule.onNodeWithContentDescription("Target 1").performTextInput("Polity, chapter 7")
        pass(200)
        assertTrue(sees("Write 1 more"))
        // The same again is no second target.
        rule.onNodeWithContentDescription("Target 2").performTextInput("Polity, chapter 7")
        pass(200)
        key("Write 1 more")
        assertEquals(Phase.MISSIONS, s.phase)
        rule.onNodeWithContentDescription("Target 2").performTextInput(" and 8")
        pass(200)
        key("That’s my day")
        pass(900)
        assertEquals(Phase.MORNING, s.phase)
        assertEquals(listOf("Polity, chapter 7", "Polity, chapter 7 and 8"), AlarmStore.targets.value!!.list.map { it.text })
        assertTrue("they stand on the morning's page", sees("Polity, chapter 7 and 8"))
        key("Polity, chapter 7")
        assertEquals(1, AlarmStore.targets.value!!.left)
    }

    @Test fun `the light has to come on and stay`() {
        feel.room.value = 2f
        begin(ChallengeSpec.Light(90), MATHS)
        feel.room.value = 60f
        pass(1500)
        assertEquals("not enough", 0, s.step)
        feel.room.value = 200f
        pass(300)
        feel.room.value = 5f
        pass(2500)
        assertEquals("only a car passing by", 0, s.step)
        feel.room.value = 70f
        pass(2600)
        assertTrue(sees("closer to the lamp"))
        assertEquals("nearly is not enough", 0, s.step)
        feel.room.value = 140f
        pass(3000)
        assertEquals(1, s.step)
        assertTrue(s.mission is ChallengeSpec.Maths)
    }

    @Test fun `in a bright room there is no switch to reach`() {
        feel.room.value = 400f
        begin(ChallengeSpec.Light(90))
        assertTrue(sees("It is bright already"))
        pass(4000)
        assertTrue(s.mission is ChallengeSpec.Squats)
        assertEquals(Phase.MISSIONS, s.phase)
    }

    @Test fun `steps, shakes and squats are counted by the phone`() {
        begin(ChallengeSpec.Squats(5), ChallengeSpec.Steps(20), ChallengeSpec.Shake(20))
        move(Moves.squats(3))
        assertEquals(3, s.doing.counted)
        assertTrue(sees("Do 5 squats"))
        move(Moves.squats(3, 30.0))
        pass(2000)
        assertEquals(1, s.step)
        assertEquals("a new mission begins at nothing", 0, s.doing.counted)
        move(Moves.walk(26, 1.8))
        pass(2000)
        assertEquals(2, s.step)
        move(Moves.shake(24, 3.0))
        pass(2000)
        assertEquals(Phase.MORNING, s.phase)
    }

    @Test fun `when it does not count there is another way out`() {
        begin(ChallengeSpec.Squats(5))
        assertFalse(sees("It does not count"))
        pass(26_000)
        key("It does not count? Solve maths")
        pass(600)
        assertEquals(ChallengeSpec.Maths(MathDifficulty.HARD, 5), s.mission)
    }

    @Test fun `a rehearsal writes nothing down and comes back to the sheet`() {
        phone.allow()
        time(22, 49)
        still = false
        val a = add(alarm(5, 0).copy(challenges = listOf(MATHS)))
        val spec = ChallengeSpec.Quiz(count = 1)
        val app = app(Screen.HOME) { edit(a, false); open(Screen.MISSIONS); setup = Setup(spec, null) }
        pass(900)
        key("Try it")
        pass(900)
        assertEquals(Screen.TRY, app.screen)
        assertTrue(sees("Just trying, no noise"))
        val q = question()
        key(q.answers[1])
        pass(6000)
        key(question().right)
        pass(1800)
        assertTrue(sees("It works"))
        assertTrue("the quiz has learnt nothing", QuizLog.load().all.isEmpty())
        key("Good")
        pass(900)
        assertEquals(Screen.MISSIONS, app.screen)
        assertEquals("and the sheet is still open", spec, app.setup?.spec)
        key("Add it")
        pass(900)
        assertEquals(listOf(MATHS, spec), app.draft!!.challenges)
        assertNull(app.setup)
    }

    @Test fun `the light goal follows the lamp until a hand sets it`() {
        phone.allow()
        time(22, 49)
        still = false
        feel.room.value = 5f
        val a = add(alarm(5, 0).copy(challenges = emptyList()))
        val app = app(Screen.HOME) { edit(a, false); open(Screen.MISSIONS); setup = Setup(ChallengeSpec.Light(), null) }
        pass(900)
        assertEquals("a dark room says nothing about the lamp", ChallengeSpec.Light(120), app.setup?.spec)
        feel.room.value = 100f
        pass(300)
        assertEquals(ChallengeSpec.Light(60), app.setup?.spec)
        rule.onNodeWithContentDescription("More").performClick()
        pass(300)
        assertEquals(ChallengeSpec.Light(70), app.setup?.spec)
        key("Try it")
        pass(900)
        assertEquals(Screen.TRY, app.screen)
        rule.onNodeWithContentDescription("Stop trying").performClick()
        pass(900)
        feel.room.value = 300f
        pass(300)
        assertEquals("what a hand has set stays", ChallengeSpec.Light(70), app.setup?.spec)
        key("Add it")
        pass(900)
        assertEquals(listOf(ChallengeSpec.Light(70)), app.draft!!.challenges)
    }

    @Test fun `the sun does not set the light goal`() {
        phone.allow()
        time(14, 10)
        still = false
        feel.room.value = 640f
        val a = add(alarm(5, 0).copy(challenges = emptyList()))
        val app = app(Screen.HOME) { edit(a, false); open(Screen.MISSIONS); setup = Setup(ChallengeSpec.Light(80), null) }
        pass(900)
        assertEquals(ChallengeSpec.Light(80), app.setup?.spec)
        assertTrue(sees("This is daylight"))
        // Curtains closed, lamp on
        feel.room.value = 8f
        pass(300)
        feel.room.value = 150f
        pass(300)
        assertEquals(ChallengeSpec.Light(90), app.setup?.spec)
        assertFalse(sees("This is daylight"))
        key("Try it")
        pass(900)
        rule.onNodeWithContentDescription("Stop trying").performClick()
        pass(900)
        assertFalse("the curtains are still closed", sees("This is daylight"))
    }
}
```

---

## `app/src/test/resources/robolectric.properties`

```properties
sdk=34
graphicsMode=NATIVE
qualifiers=en-rIN-w360dp-h800dp-xxhdpi
shadows=com.amrit.jaago.HonestAlarmManager,com.amrit.jaago.HonestNotificationManager
```

---

## `app/src/main/res/layout/widget_next_alarm.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/widget_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="horizontal"
    android:gravity="center_vertical"
    android:padding="12dp"
    android:background="@drawable/widget_bg">

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:orientation="vertical"
        android:paddingStart="4dp"
        android:paddingEnd="8dp">

        <TextView
            android:id="@+id/widget_time"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="5:00 am"
            android:textColor="#FFFFFFFF"
            android:textSize="28sp"
            android:fontFamily="sans-serif-medium"
            android:maxLines="1" />

        <TextView
            android:id="@+id/widget_sub"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Rings in 6 h 12 min"
            android:textColor="#B3FFFFFF"
            android:textSize="13sp"
            android:maxLines="1" />

    </LinearLayout>

    <ImageView
        android:id="@+id/widget_icon"
        android:layout_width="36dp"
        android:layout_height="36dp"
        android:src="@drawable/ic_alarm_fill"
        android:contentDescription="Alarm"
        android:layout_marginEnd="4dp" />

</LinearLayout>
```

---

## `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background"/>
    <foreground android:drawable="@drawable/ic_launcher_foreground"/>
    <monochrome android:drawable="@drawable/ic_launcher_monochrome"/>
</adaptive-icon>
```

---

## `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background"/>
    <foreground android:drawable="@drawable/ic_launcher_foreground"/>
    <monochrome android:drawable="@drawable/ic_launcher_monochrome"/>
</adaptive-icon>
```

---

## `app/src/main/res/values-v31/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.Jaago" parent="android:Theme.Material.NoActionBar">
        <item name="android:windowBackground">@color/ground</item>
        <item name="android:colorAccent">@color/sun</item>
        <item name="android:statusBarColor">@android:color/transparent</item>
        <item name="android:navigationBarColor">@android:color/transparent</item>
        <item name="android:windowLightStatusBar">false</item>
        <item name="android:windowSplashScreenBackground">@color/ground</item>
        <item name="android:windowSplashScreenAnimatedIcon">@drawable/splash_sun</item>
    </style>
</resources>
```

---

## `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="ground">#0A1820</color>
    <color name="sun">#FFC062</color>
</resources>
```

---

## `app/src/main/res/values/strings.xml`

```xml
<resources>
    <string name="app_name">Arise</string>
    <string name="channel_ring_name">Ringing alarm</string>
    <string name="channel_ring_desc">The full screen alarm that wakes you up</string>
    <string name="channel_info_name">Alarm status</string>
    <string name="channel_info_desc">Missed alarms</string>
    <string name="channel_check_name">Night check</string>
    <string name="channel_check_desc">Tells you in the evening if something would stop your alarm</string>
    <string name="widget_next_name">Next alarm</string>
    <string name="widget_next_desc">Shows when your next alarm rings</string>
</resources>
```

---

## `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.Jaago" parent="android:Theme.Material.NoActionBar">
        <item name="android:windowBackground">@color/ground</item>
        <item name="android:colorAccent">@color/sun</item>
        <item name="android:statusBarColor">@android:color/transparent</item>
        <item name="android:navigationBarColor">@android:color/transparent</item>
        <item name="android:windowLightStatusBar">false</item>
    </style>

    <style name="Theme.Jaago.Ring">
        <item name="android:windowShowWallpaper">false</item>
        <item name="android:windowIsTranslucent">false</item>
    </style>
</resources>
```

---

## `app/src/main/res/xml/backup_rules.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<full-backup-content>
    <exclude domain="sharedpref" path="." />
</full-backup-content>
```

---

## `app/src/main/res/xml/data_extraction_rules.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Nothing moves to a new phone: there the app has to ask for its permissions and
     check the lock screen from the start, not believe it has done so already.
     Lint of this version does not know the device_ names yet, Android does. -->
<data-extraction-rules xmlns:tools="http://schemas.android.com/tools" tools:ignore="FullBackupContent">
    <cloud-backup>
        <exclude domain="root" path="." />
        <exclude domain="file" path="." />
        <exclude domain="database" path="." />
        <exclude domain="sharedpref" path="." />
        <exclude domain="external" path="." />
        <exclude domain="device_root" path="." />
        <exclude domain="device_file" path="." />
        <exclude domain="device_database" path="." />
        <exclude domain="device_sharedpref" path="." />
    </cloud-backup>
    <device-transfer>
        <exclude domain="root" path="." />
        <exclude domain="file" path="." />
        <exclude domain="database" path="." />
        <exclude domain="sharedpref" path="." />
        <exclude domain="external" path="." />
        <exclude domain="device_root" path="." />
        <exclude domain="device_file" path="." />
        <exclude domain="device_database" path="." />
        <exclude domain="device_sharedpref" path="." />
    </device-transfer>
</data-extraction-rules>
```

---

## `app/src/main/res/xml/widget_next_alarm.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:minWidth="250dp"
    android:minHeight="80dp"
    android:targetCellWidth="4"
    android:targetCellHeight="1"
    android:minResizeWidth="180dp"
    android:minResizeHeight="60dp"
    android:resizeMode="horizontal|vertical"
    android:widgetCategory="home_screen"
    android:initialLayout="@layout/widget_next_alarm"
    android:updatePeriodMillis="1800000"
    android:previewLayout="@layout/widget_next_alarm"
    android:description="@string/widget_next_desc" />
```

---

## `phone/make_poster.py`

```python
"""Makes the two pictures that hang in front of the camera of the emulated phone.

arise.png is the barcode of a toothpaste. cup.png is a cup of coffee on a table: a
photograph by Rachel Michetti, given to everybody (CC0) with scikit-image.

Usage: python3 make_poster.py OUT_FOLDER
"""
import sys
from pathlib import Path

from PIL import Image, ImageDraw

CODE = "8901234567890"  # the toothpaste of try_it.py

LEFT = "0001101 0011001 0010011 0111101 0100011 0110001 0101111 0111011 0110111 0001011".split()
PARITY = "LLLLLL LLGLGG LLGGLG LLGGGL LGLLGG LGGLLG LGGGLL LGLGLG LGLGGL LGGLGL".split()


def right(digit):
    return "".join("10"[int(bar)] for bar in LEFT[digit])


def ean13(code):
    """The bars of a product code: 95 modules, 1 is black."""
    d = [int(c) for c in code]
    assert len(d) == 13 and (sum(d[0:12:2]) + 3 * sum(d[1:12:2]) + d[12]) % 10 == 0, "not a product code"
    first = "".join(LEFT[n] if side == "L" else right(n)[::-1] for n, side in zip(d[1:7], PARITY[d[0]]))
    return "101" + first + "01010" + "".join(right(n) for n in d[7:]) + "101"


picture = Image.new("RGB", (1024, 1024), "white")
pen = ImageDraw.Draw(picture)
module = 8
x = (1024 - 95 * module) // 2
for bar in ean13(CODE):
    if bar == "1":
        pen.rectangle((x, 280, x + module - 1, 740), fill="black")
    x += module
out = Path(sys.argv[1])
picture.save(out / "arise.png")
Image.open(Path(__file__).with_name("cup.jpg")).resize((1024, 1024), Image.LANCZOS).save(out / "cup.png")
```

---

## `phone/try_it.py`

```python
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
  missions  An alarm is set in the version of last time and is still there after the
          update. Ten missions are put on it by hand and done on two mornings, above the
          lock screen: the room gets bright, the phone is shaken, walked with and taken
          through squats, and its camera sees a cup and a place it knows.

Usage: python3 try_it.py nights|days|missions NEW.apk OLD.apk OUT_FOLDER   (an emulator
must be running, started with -timezone Asia/Kolkata and with a poster of make_poster.py
in front of its camera, see .github/workflows/alarm-apk.yml)
"""
import contextlib
import datetime
import json
import math
import os
import re
import socket
import struct
import subprocess
import sys
import threading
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


def look(words, wait=12, last=False):
    """The first thing that says exactly [words], or else something that contains them. A sheet comes [last]."""
    def once():
        seen = nodes()[::-1] if last else nodes()
        return next((n for n in seen if words in (n.text, n.desc)), None) \
            or next((n for n in seen if words in n.text or words in n.desc), None)
    return until(once, wait, .3)


def see(*words, wait=12):
    """Which of these is on the screen first?"""
    def once():
        seen = [x for n in nodes() for x in (n.text, n.desc)]
        return next((w for w in words if any(w in x for x in seen)), None)
    return until(once, wait, .2)


def tap(words, wait=12, last=False):
    n = look(words, wait, last)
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


# ------------------------------------------------- the room around the phone

class Room:
    """The light around the emulated phone, the hand that holds it and what its camera sees.

    Everything goes through the emulator's own door, which only opens to those who can
    read a file in its owner's folder.
    """

    def __init__(self):
        self.door = socket.create_connection(("localhost", 5554), 10)
        self.guard = threading.Lock()
        self.left = b""
        self.answer()
        self.tell("auth " + (Path.home() / ".emulator_console_auth_token").read_text().strip())

    def answer(self):
        """Everything up to the line that says OK, or KO and why."""
        while True:
            m = re.search(rb"(?m)^(OK|KO.*?)\r?\n", self.left)
            if m:
                said, self.left = self.left[:m.end()], self.left[m.end():]
                return said.decode("utf-8", "replace").strip()
            more = self.door.recv(4096)
            if not more:
                raise ConnectionError("the emulator closed its door")
            self.left += more

    def tell(self, words):
        with self.guard:
            self.door.sendall((words + "\n").encode())
            return self.answer()

    def light(self, lux):
        said = self.tell(f"sensor set light {lux}")
        if not said.endswith("OK"):
            check(f"the room can be {lux} lux bright", False, said)

    def hang(self, name):
        """Puts another picture in front of the camera."""
        picture = Path(os.environ["ANDROID_HOME"]) / "emulator" / "resources" / name
        said = self.tell(f"virtualscene-image wall {picture}")
        check(f"{name} hangs in front of the camera", said.endswith("OK"), said)
        time.sleep(1.5)

    def move(self, how):
        """While the block runs, somebody moves the phone: [how] gives its push after so many seconds."""
        return Moving(self, how)


class Moving:
    def __init__(self, room, how):
        self.room, self.how, self.going = room, how, True
        self.hand = threading.Thread(target=self.run, daemon=True)

    def run(self):
        start = time.time()
        step = 0
        while self.going:
            self.room.tell("sensor set acceleration %.3f:%.3f:%.3f" % self.how(step * .02))
            step = max(step + 1, int((time.time() - start) / .02))
            time.sleep(max(0.0, start + step * .02 - time.time()))
        self.room.tell("sensor set acceleration 0:0.3:9.8")

    def __enter__(self):
        self.hand.start()

    def __exit__(self, *_):
        self.going = False
        self.hand.join(5)


def squats(t):
    """Down forty centimetres and up again, then a short breath."""
    u = t % 2.4
    push = 0 if u > 1.8 else -.2 * (2 * math.pi / 1.8) ** 2 * math.cos(2 * math.pi * u / 1.8)
    return 0, (9.8 + push) * .8, (9.8 + push) * .6


def walk(t):
    return .5 * math.sin(math.pi * 1.8 * t), 6, 7.75 + 2.6 * math.sin(2 * math.pi * 1.8 * t)


def shakes(t):
    w = 2 * math.pi * 2.5
    return .07 * w * w * math.sin(w * t), 2, 9.5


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


def allow():
    """Everything an alarm needs, as if its owner had gone through the setup."""
    for p in ("POST_NOTIFICATIONS", "CAMERA"):
        sh(f"pm grant {APP} android.permission.{p}")
    for op in ("SYSTEM_ALERT_WINDOW", "USE_FULL_SCREEN_INTENT", "SCHEDULE_EXACT_ALARM"):
        sh(f"appops set {APP} {op} allow")
    sh(f"dumpsys deviceidle whitelist +{APP}")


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
    allow()
    sh(f"am start -W -n {APP}/.MainActivity")
    check("the old version shows its alarms", look("Polity", 20))
    shoot("old_version")
    key("KEYCODE_HOME")


def version(info):
    return " ".join(re.findall(r"versionName=\S+|versionCode=\d+", info)[:2])


def update(at=None):
    at = at or morning(1)
    old = version(sh(f"dumpsys package {APP}"))
    check("the new version installs over it", "Success" in adb("install", "-r", new_apk, wait=180))
    info = sh(f"dumpsys package {APP}")
    check("it is the new one", version(info) != old, f"{old}, now {version(info)}")
    check("it cannot go online", "android.permission.INTERNET" not in info)
    # Nobody opens the app now. The alarm of the next morning must still be set.
    until(lambda: next_alarm() == at, 20)
    got = next_alarm()
    check(f"the {at:%-H:%M} alarm is set without opening the app", got == at, f"{got}, the phone is in {sh('getprop persist.sys.timezone')}")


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
    # The keyboard hands the letters over in its own time, and Enter would come before the last ones.
    check(f"“{words}” is written", look(words, 15))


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


# ------------------------------------------------------------- the missions

def last_time():
    say("--- the version of last time, with an alarm its owner has set")
    check("it installs", "Success" in adb("install", old_apk, wait=180))
    allow()
    sh(f"am start -W -n {APP}/.MainActivity")
    check("Home", look("No alarm yet", 20))
    tap("Wake me at 5:30")
    tap("Save")
    at = morning(1, 5, 30)
    check("its alarm is set", until(lambda: next_alarm() == at, 8), next_alarm())
    look("Rings in", 8)
    shoot("last_time")
    key("KEYCODE_HOME")
    sh(f"locksettings set-pin {PIN}")
    say("--- the update")
    update(at)
    global room
    room = Room()
    say("the emulator's sensors: " + " ".join(room.tell("sensor status").split()))
    say(room.tell("help virtualscene-image"))
    room.light(212)
    room.tell("sensor set acceleration 0:0.3:9.8")
    sh(f"am start -W -n {APP}/.MainActivity")
    check("the alarm is still on Home", look("Next alarm, 5:30 am", 20))


def take_away(*tiles):
    for tile in tiles:
        tap(tile)
        tap("Take it away")
        time.sleep(.5)


def add(tile, *taps, picture=None):
    """Sets one mission up and puts it on the alarm."""
    tap(tile)
    for words in taps:
        tap(words)
    if picture:
        shoot(picture)
    tap("Add it")
    time.sleep(.5)


def set_up_body():
    say("--- five missions for the first morning")
    tap("Next alarm, 5:30 am")
    tap("Mission")
    look("How will you wake?", 8)
    time.sleep(1)
    shoot("twelve")
    take_away("Maths")
    check("an alarm without missions", look("One pull and it stops", 5))
    tap("Light on")
    check("the sheet feels the room", look("212 lux", 8))
    check("and asks for less than that", look("At least 120 lux", 5))
    shoot("set_light")
    tap("Add it")
    tap("Squats")
    tap("Fewer")
    tap("Fewer")
    tap("Try it")
    check("it can be tried in silence", look("Just trying, no noise", 8) and look("Do 5 squats", 3) and not noise())
    shoot("try_squats")
    tap("Stop trying")
    check("the sheet is still as it was", look("5 squats", 5))
    tap("Add it")
    add("Memory", "Fewer", picture="set_memory")
    add("Steps", "Fewer")
    add("Shake", "Fewer", "Fewer")
    tap("Quiz")
    shoot("five")
    check("five is the most", look("5 missions", 5) and not look("Add it", 1))
    tap("Done")
    check("the road to the sun", look("Awake", 5))
    time.sleep(1)
    shoot("set_alarm")
    tap("Save")
    check("the alarm is set", until(lambda: next_alarm() == morning(1, 5, 30), 8), next_alarm())
    check("and ready", look("Ready", 10))
    shoot("home")


def tiles():
    return [n.middle for n in nodes() if re.fullmatch(r"Tile \d+", n.desc)]


def lit(places):
    """Which tiles shine like the sun right now. A picture is faster than asking the screen reader."""
    raw = subprocess.run(["adb", "exec-out", "screencap"], capture_output=True, timeout=60).stdout
    w, h = struct.unpack("<II", raw[:8])
    start = len(raw) - w * h * 4
    found = []
    for x, y in places:
        i = start + 4 * (y * w + x)
        r, g, b = raw[i:i + 3]
        if r > 225 and 160 < g < 215 and 70 < b < 130:
            found.append((x, y))
    return found


def memory(rounds, next_words):
    """Looks at the tiles, waits until they are dark and taps the same ones."""
    places = until(tiles, 15)
    if not check("sixteen tiles", places and len(places) == 16, len(places or [])):
        return

    def steady():
        one = lit(places)
        return one if one and one == lit(places) else None

    right = late = 0
    while right + late < 12:
        seen = until(steady, 7, .05)
        if seen:
            if right == 0:
                shoot("tiles")
            until(lambda: not lit(places), 12, .1)
            time.sleep(.4)
            for x, y in seen:
                sh(f"input tap {x} {y}")
            right += 1
            if right >= rounds and see(*next_words, wait=4):
                break
        else:
            # Too late for this look. A wrong tile, which does not shine when it is tapped, brings new ones.
            late += 1
            for place in places:
                sh("input tap %d %d" % place)
                time.sleep(.5)
                if not lit([place]):
                    break
    check("the tiles are remembered", see(*next_words, wait=5), f"{right} rounds, {late} looked at too late")


def first_morning():
    say("--- the first morning: out of bed")
    room.light(3)
    lock()
    if not rings(morning(1, 5, 30)):
        return
    pull_sun()
    check("first the light", look("Switch on the light", 10))
    room.light(48)
    time.sleep(1.5)
    shoot("light")
    check("a little light is not enough", look("Switch on the light", 1))
    with Film("film_light", 6):
        room.light(300)
        came = see("Do 5 squats", wait=20)
    check("the lamp ends it", came)
    time.sleep(1)
    with room.move(squats):
        time.sleep(6)
        shoot("squats")
        check("the phone counts five squats", see("Look closely", "Now tap", wait=60))
    memory(2, ("Walk 20 steps",))
    with room.move(walk):
        time.sleep(5)
        shoot("steps")
        check("it counts twenty steps", see("Shake the phone", wait=60))
    with room.move(shakes):
        time.sleep(3)
        shoot("shake")
        check("it counts twenty shakes", see("Start the day", wait=60))
    up("good_morning_body")
    keep_log("the first morning")


def questions():
    """Every question of the app and its right answer."""
    book = Path(__file__).resolve().parent.parent / "app/src/main/res/raw/questions.txt"
    lines = [l.split(" | ") for l in book.read_text(encoding="utf-8").splitlines() if " | " in l and not l.startswith("#")]
    return {l[0].strip(): [a.strip() for a in l[1:]] for l in lines}


def set_up_head():
    say("--- five others for the second morning")
    check("the phone opens again", unlock())
    room.light(212)
    sh(f"am start -W -n {APP}/.MainActivity")
    tap("Awake")
    tap("Awake")
    check("the five are still there", look("5 missions", 5))
    take_away("Light on", "Squats", "Memory", "Steps", "Shake")
    tap("Quiz")
    time.sleep(.6)
    shoot("set_quiz")
    tap("Add it")
    # Two that need the keyboard and two that need the camera, one right after the other: the
    # page that leaves must not take them away from the one that comes.
    add("Type it out")
    add("Targets", "Fewer")
    tap("Photo spot")
    check("the camera shows the place", look("Take the picture", 10))
    time.sleep(3)
    shoot("spot")
    tap("Take the picture")
    if check("the picture is taken", look("Got it", 20)):
        tap("Washbasin, bathroom")
        write_down("Kitchen table")
        key("KEYCODE_ENTER")
        time.sleep(1)
        shoot("spot_taken")
        tap("Use this picture")
    add("Find it", "Water bottle", "Washbasin", "Fridge", picture="set_find")
    check("all five are on it", look("5 missions", 5))
    shoot("five_others")
    tap("Done")
    tap("Save")
    check("everything is ready for them", look("Ready", 10))
    check("the alarm is set", until(lambda: next_alarm() == morning(2, 5, 30), 8), next_alarm())


def quiz(count, next_words):
    book = questions()

    def asked():
        return next((n.text for n in nodes() if n.text in book), None)

    first = until(asked, 15)
    if not check("there is a question", first, first or ""):
        return
    shoot("quiz")
    tap(book[first][1])
    # Why it is wrong stands there while the seconds run down. They change too often for the screen reader's helper.
    shoot("quiz_wrong")
    last = first
    for i in range(count):
        q = until(lambda: (lambda x: x if x and x != last else None)(asked()), 25)
        if not check("the next question" if i else "a wrong answer brings another question", q, q or ""):
            return
        tap(book[q][0])
        last = q
    check("the quiz is done", see(*next_words, wait=12))


def second_morning():
    say("--- the second morning: questions, a paragraph, targets, a place and a thing")
    # Somewhere else in the flat
    room.hang("arise.png")
    lock()
    if not rings(morning(2, 5, 30)):
        return
    pull_sun()
    quiz(2, ("Type it out, now",))
    time.sleep(1.5)
    typing(("two targets",))
    time.sleep(1)
    write_down("Polity, chapter 7")
    key("KEYCODE_ENTER")
    write_down("One answer on federalism")
    shoot("targets")
    tap("That’s my day")
    check("now to the place", look("Go to the kitchen table", 12))
    time.sleep(9)
    shoot("not_the_place")
    check("another place does not count", look("Go to the kitchen table", 2))
    with Film("film_place", 10):
        room.hang("cup.png")
        came = see("Find a cup", "Start the day", wait=45)
    check("the place is known again", came)
    if came == "Find a cup":
        shoot("find")
    check("the cup is found", see("Start the day", wait=60))
    up("good_morning_head", button=False)
    check("the phone opens again", unlock())
    sh(f"am start -W -n {APP}/.MainActivity")
    check("the targets stay in sight", look("Polity, chapter 7", 15))
    shoot("home_targets")
    tap("Polity, chapter 7")
    tap("Polity, chapter 7", last=True)
    shoot("ticked")
    key("KEYCODE_BACK")
    check("one is done", look("1 of 2 done", 5))
    keep_log("the second morning")


STORIES = {
    "nights": (before, update, evening, first_night, second_night, health),
    "days": (before, update, pages, every_day, without_camera, new_phone, health),
    "missions": (last_time, set_up_body, first_morning, set_up_head, second_morning, health),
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
```

---

## `app/src/main/res/drawable/`

```xml
<!-- ic_account_balance_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M5 16V11Q5 10.57 5.29 10.29Q5.58 10 6 10Q6.43 10 6.71 10.29Q7 10.57 7 11V16Q7 16.43 6.71 16.71Q6.43 17 6 17Q5.58 17 5.29 16.71Q5 16.43 5 16ZM11 16V11Q11 10.57 11.29 10.29Q11.58 10 12 10Q12.43 10 12.71 10.29Q13 10.57 13 11V16Q13 16.43 12.71 16.71Q12.43 17 12 17Q11.58 17 11.29 16.71Q11 16.43 11 16ZM3 21Q2.58 21 2.29 20.71Q2 20.43 2 20Q2 19.57 2.29 19.29Q2.58 19 3 19H21Q21.43 19 21.71 19.29Q22 19.57 22 20Q22 20.43 21.71 20.71Q21.43 21 21 21ZM17 16V11Q17 10.57 17.29 10.29Q17.57 10 18 10Q18.43 10 18.71 10.29Q19 10.57 19 11V16Q19 16.43 18.71 16.71Q18.43 17 18 17Q17.57 17 17.29 16.71Q17 16.43 17 16ZM21 8H2.9Q2.53 8 2.26 7.74Q2 7.47 2 7.1V6.55Q2 6.27 2.14 6.07Q2.27 5.88 2.5 5.75L11.1 1.45Q11.53 1.25 12 1.25Q12.48 1.25 12.9 1.45L21.45 5.72Q21.73 5.85 21.86 6.1Q22 6.35 22 6.62V7Q22 7.43 21.71 7.71Q21.43 8 21 8Z" /></vector>
<!-- ic_add.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M11 13H6Q5.58 13 5.29 12.71Q5 12.42 5 12Q5 11.57 5.29 11.29Q5.58 11 6 11H11V6Q11 5.57 11.29 5.29Q11.58 5 12 5Q12.43 5 12.71 5.29Q13 5.57 13 6V11H18Q18.43 11 18.71 11.29Q19 11.57 19 12Q19 12.42 18.71 12.71Q18.43 13 18 13H13V18Q13 18.43 12.71 18.71Q12.43 19 12 19Q11.58 19 11.29 18.71Q11 18.43 11 18Z" /></vector>
<!-- ic_alarm.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M13 12.6V9Q13 8.57 12.71 8.29Q12.43 8 12 8Q11.58 8 11.29 8.29Q11 8.57 11 9V12.97Q11 13.17 11.07 13.36Q11.15 13.55 11.3 13.7L14.1 16.5Q14.38 16.77 14.8 16.77Q15.23 16.77 15.5 16.5Q15.78 16.23 15.78 15.8Q15.78 15.38 15.5 15.1ZM3 13Q3 11.12 3.71 9.49Q4.42 7.85 5.64 6.64Q6.85 5.43 8.49 4.71Q10.12 4 12 4Q13.88 4 15.51 4.71Q17.15 5.43 18.36 6.64Q19.58 7.85 20.29 9.49Q21 11.12 21 13Q21 14.88 20.29 16.51Q19.58 18.15 18.36 19.36Q17.15 20.57 15.51 21.29Q13.88 22 12 22Q10.12 22 8.49 21.29Q6.85 20.57 5.64 19.36Q4.42 18.15 3.71 16.51Q3 14.88 3 13ZM12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13ZM2.05 7.3Q1.78 7.02 1.78 6.6Q1.78 6.18 2.05 5.9L4.9 3.05Q5.18 2.77 5.6 2.77Q6.03 2.77 6.3 3.05Q6.58 3.32 6.58 3.75Q6.58 4.17 6.3 4.45L3.45 7.3Q3.18 7.57 2.75 7.57Q2.33 7.57 2.05 7.3ZM21.95 7.3Q21.68 7.57 21.25 7.57Q20.83 7.57 20.55 7.3L17.7 4.45Q17.43 4.17 17.43 3.75Q17.43 3.32 17.7 3.05Q17.98 2.77 18.4 2.77Q18.82 2.77 19.1 3.05L21.95 5.9Q22.23 6.18 22.23 6.6Q22.23 7.02 21.95 7.3ZM12 20Q14.93 20 16.96 17.96Q19 15.92 19 13Q19 10.07 16.96 8.04Q14.93 6 12 6Q9.08 6 7.04 8.04Q5 10.07 5 13Q5 15.92 7.04 17.96Q9.08 20 12 20Z" /></vector>
<!-- ic_alarm_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M13 12.6V9Q13 8.57 12.71 8.29Q12.43 8 12 8Q11.58 8 11.29 8.29Q11 8.57 11 9V12.97Q11 13.17 11.07 13.36Q11.15 13.55 11.3 13.7L14.1 16.5Q14.38 16.77 14.8 16.77Q15.23 16.77 15.5 16.5Q15.78 16.23 15.78 15.8Q15.78 15.38 15.5 15.1ZM3 13Q3 11.12 3.71 9.49Q4.42 7.85 5.64 6.64Q6.85 5.43 8.49 4.71Q10.12 4 12 4Q13.88 4 15.51 4.71Q17.15 5.43 18.36 6.64Q19.58 7.85 20.29 9.49Q21 11.12 21 13Q21 14.88 20.29 16.51Q19.58 18.15 18.36 19.36Q17.15 20.57 15.51 21.29Q13.88 22 12 22Q10.12 22 8.49 21.29Q6.85 20.57 5.64 19.36Q4.42 18.15 3.71 16.51Q3 14.88 3 13ZM2.05 7.3Q1.78 7.02 1.78 6.6Q1.78 6.18 2.05 5.9L4.9 3.05Q5.18 2.77 5.6 2.77Q6.03 2.77 6.3 3.05Q6.58 3.32 6.58 3.75Q6.58 4.17 6.3 4.45L3.45 7.3Q3.18 7.57 2.75 7.57Q2.33 7.57 2.05 7.3ZM21.95 7.3Q21.68 7.57 21.25 7.57Q20.83 7.57 20.55 7.3L17.7 4.45Q17.43 4.17 17.43 3.75Q17.43 3.32 17.7 3.05Q17.98 2.77 18.4 2.77Q18.82 2.77 19.1 3.05L21.95 5.9Q22.23 6.18 22.23 6.6Q22.23 7.02 21.95 7.3Z" /></vector>
<!-- ic_alarm_on_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M10.95 13.7 9.53 12.27Q9.22 11.97 8.82 11.97Q8.43 11.97 8.12 12.27Q7.83 12.57 7.83 12.99Q7.83 13.4 8.12 13.7L10.25 15.85Q10.55 16.15 10.95 16.15Q11.35 16.15 11.65 15.85L15.9 11.6Q16.2 11.3 16.2 10.89Q16.2 10.47 15.9 10.18Q15.6 9.88 15.19 9.88Q14.78 9.88 14.48 10.17ZM3 13Q3 11.12 3.71 9.49Q4.42 7.85 5.64 6.64Q6.85 5.43 8.49 4.71Q10.12 4 12 4Q13.88 4 15.51 4.71Q17.15 5.43 18.36 6.64Q19.58 7.85 20.29 9.49Q21 11.12 21 13Q21 14.88 20.29 16.51Q19.58 18.15 18.36 19.36Q17.15 20.57 15.51 21.29Q13.88 22 12 22Q10.12 22 8.49 21.29Q6.85 20.57 5.64 19.36Q4.42 18.15 3.71 16.51Q3 14.88 3 13ZM2.05 7.3Q1.78 7.02 1.78 6.6Q1.78 6.18 2.05 5.9L4.9 3.05Q5.18 2.77 5.6 2.77Q6.03 2.77 6.3 3.05Q6.58 3.32 6.58 3.75Q6.58 4.17 6.3 4.45L3.45 7.3Q3.18 7.57 2.75 7.57Q2.33 7.57 2.05 7.3ZM21.95 7.3Q21.68 7.57 21.25 7.57Q20.83 7.57 20.55 7.3L17.7 4.45Q17.43 4.17 17.43 3.75Q17.43 3.32 17.7 3.05Q17.98 2.77 18.4 2.77Q18.82 2.77 19.1 3.05L21.95 5.9Q22.23 6.18 22.23 6.6Q22.23 7.02 21.95 7.3Z" /></vector>
<!-- ic_arrow_back.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M7.83 13 12.73 17.9Q13.03 18.2 13.01 18.6Q13 19 12.7 19.3Q12.4 19.57 12 19.59Q11.6 19.6 11.3 19.3L4.7 12.7Q4.55 12.55 4.49 12.38Q4.42 12.2 4.42 12Q4.42 11.8 4.49 11.62Q4.55 11.45 4.7 11.3L11.3 4.7Q11.58 4.42 11.99 4.42Q12.4 4.42 12.7 4.7Q13 5 13 5.41Q13 5.82 12.7 6.12L7.83 11H19Q19.43 11 19.71 11.29Q20 11.57 20 12Q20 12.42 19.71 12.71Q19.43 13 19 13Z" /></vector>
<!-- ic_arrow_forward.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M16.18 13H5Q4.58 13 4.29 12.71Q4 12.42 4 12Q4 11.57 4.29 11.29Q4.58 11 5 11H16.18L11.28 6.1Q10.98 5.8 10.99 5.4Q11 5 11.3 4.7Q11.6 4.42 12 4.41Q12.4 4.4 12.7 4.7L19.3 11.3Q19.45 11.45 19.51 11.62Q19.58 11.8 19.58 12Q19.58 12.2 19.51 12.38Q19.45 12.55 19.3 12.7L12.7 19.3Q12.43 19.57 12.01 19.57Q11.6 19.57 11.3 19.3Q11 19 11 18.59Q11 18.18 11.3 17.88Z" /></vector>
<!-- ic_backspace.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M14 13.4 15.9 15.3Q16.18 15.57 16.6 15.57Q17.03 15.57 17.3 15.3Q17.57 15.03 17.57 14.6Q17.57 14.17 17.3 13.9L15.4 12L17.3 10.1Q17.57 9.82 17.57 9.4Q17.57 8.97 17.3 8.7Q17.03 8.42 16.6 8.42Q16.18 8.42 15.9 8.7L14 10.6L12.1 8.7Q11.83 8.42 11.4 8.42Q10.98 8.42 10.7 8.7Q10.43 8.97 10.43 9.4Q10.43 9.82 10.7 10.1L12.6 12L10.7 13.9Q10.43 14.17 10.43 14.6Q10.43 15.03 10.7 15.3Q10.98 15.57 11.4 15.57Q11.83 15.57 12.1 15.3ZM9 20Q8.53 20 8.1 19.79Q7.68 19.57 7.4 19.2L2.9 13.2Q2.5 12.67 2.5 12Q2.5 11.32 2.9 10.8L7.4 4.8Q7.68 4.42 8.1 4.21Q8.53 4 9 4H20Q20.83 4 21.41 4.59Q22 5.18 22 6V18Q22 18.82 21.41 19.41Q20.83 20 20 20ZM9 18H20Q20 18 20 18Q20 18 20 18V6Q20 6 20 6Q20 6 20 6H9Q9 6 9 6Q9 6 9 6L4.5 12Q4.5 12 4.5 12Q4.5 12 4.5 12L9 18Q9 18 9 18Q9 18 9 18ZM12.25 12Q12.25 12 12.25 12Q12.25 12 12.25 12Q12.25 12 12.25 12Q12.25 12 12.25 12Q12.25 12 12.25 12Q12.25 12 12.25 12Q12.25 12 12.25 12Q12.25 12 12.25 12Q12.25 12 12.25 12Q12.25 12 12.25 12Z" /></vector>
<!-- ic_barcode_scanner.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M5 21H2Q1.58 21 1.29 20.71Q1 20.43 1 20V17Q1 16.57 1.29 16.29Q1.58 16 2 16Q2.43 16 2.71 16.29Q3 16.57 3 17V19H5Q5.43 19 5.71 19.29Q6 19.57 6 20Q6 20.43 5.71 20.71Q5.43 21 5 21ZM23 17V20Q23 20.43 22.71 20.71Q22.43 21 22 21H19Q18.57 21 18.29 20.71Q18 20.43 18 20Q18 19.57 18.29 19.29Q18.57 19 19 19H21V17Q21 16.57 21.29 16.29Q21.58 16 22 16Q22.43 16 22.71 16.29Q23 16.57 23 17ZM4.5 18Q4.3 18 4.15 17.85Q4 17.7 4 17.5V6.5Q4 6.3 4.15 6.15Q4.3 6 4.5 6H5.5Q5.7 6 5.85 6.15Q6 6.3 6 6.5V17.5Q6 17.7 5.85 17.85Q5.7 18 5.5 18ZM7 17.5V6.5Q7 6.3 7.15 6.15Q7.3 6 7.5 6Q7.7 6 7.85 6.15Q8 6.3 8 6.5V17.5Q8 17.7 7.85 17.85Q7.7 18 7.5 18Q7.3 18 7.15 17.85Q7 17.7 7 17.5ZM10.5 18Q10.3 18 10.15 17.85Q10 17.7 10 17.5V6.5Q10 6.3 10.15 6.15Q10.3 6 10.5 6H11.5Q11.7 6 11.85 6.15Q12 6.3 12 6.5V17.5Q12 17.7 11.85 17.85Q11.7 18 11.5 18ZM13.5 18Q13.3 18 13.15 17.85Q13 17.7 13 17.5V6.5Q13 6.3 13.15 6.15Q13.3 6 13.5 6H15.5Q15.7 6 15.85 6.15Q16 6.3 16 6.5V17.5Q16 17.7 15.85 17.85Q15.7 18 15.5 18ZM17 17.5V6.5Q17 6.3 17.15 6.15Q17.3 6 17.5 6Q17.7 6 17.85 6.15Q18 6.3 18 6.5V17.5Q18 17.7 17.85 17.85Q17.7 18 17.5 18Q17.3 18 17.15 17.85Q17 17.7 17 17.5ZM19 17.5V6.5Q19 6.3 19.15 6.15Q19.3 6 19.5 6Q19.7 6 19.85 6.15Q20 6.3 20 6.5V17.5Q20 17.7 19.85 17.85Q19.7 18 19.5 18Q19.3 18 19.15 17.85Q19 17.7 19 17.5ZM5 5H3V7Q3 7.43 2.71 7.71Q2.43 8 2 8Q1.58 8 1.29 7.71Q1 7.43 1 7V4Q1 3.57 1.29 3.29Q1.58 3 2 3H5Q5.43 3 5.71 3.29Q6 3.57 6 4Q6 4.42 5.71 4.71Q5.43 5 5 5ZM19 3H22Q22.43 3 22.71 3.29Q23 3.57 23 4V7Q23 7.43 22.71 7.71Q22.43 8 22 8Q21.58 8 21.29 7.71Q21 7.43 21 7V5H19Q18.57 5 18.29 4.71Q18 4.42 18 4Q18 3.57 18.29 3.29Q18.57 3 19 3Z" /></vector>
<!-- ic_battery_alert_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M8 22Q7.58 22 7.29 21.71Q7 21.43 7 21V5Q7 4.57 7.29 4.29Q7.58 4 8 4H10V3Q10 2.57 10.29 2.29Q10.58 2 11 2H13Q13.43 2 13.71 2.29Q14 2.57 14 3V4H16Q16.43 4 16.71 4.29Q17 4.57 17 5V21Q17 21.43 16.71 21.71Q16.43 22 16 22ZM13 13V9Q13 8.57 12.71 8.29Q12.43 8 12 8Q11.58 8 11.29 8.29Q11 8.57 11 9V13Q11 13.42 11.29 13.71Q11.58 14 12 14Q12.43 14 12.71 13.71Q13 13.42 13 13ZM12 18Q12.43 18 12.71 17.71Q13 17.43 13 17Q13 16.57 12.71 16.29Q12.43 16 12 16Q11.58 16 11.29 16.29Q11 16.57 11 17Q11 17.43 11.29 17.71Q11.58 18 12 18Z" /></vector>
<!-- ic_battery_charging_full_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M16.5 19H14.95Q14.65 19 14.51 18.74Q14.38 18.48 14.55 18.23L17.05 14.65Q17.18 14.5 17.34 14.55Q17.5 14.6 17.5 14.8V17H19.05Q19.35 17 19.49 17.26Q19.62 17.52 19.45 17.77L16.95 21.35Q16.82 21.5 16.66 21.45Q16.5 21.4 16.5 21.2ZM8 22Q7.58 22 7.29 21.71Q7 21.43 7 21V5Q7 4.57 7.29 4.29Q7.58 4 8 4H10V3Q10 2.57 10.29 2.29Q10.58 2 11 2H13Q13.43 2 13.71 2.29Q14 2.57 14 3V4H16Q16.43 4 16.71 4.29Q17 4.57 17 5V11.32Q17 11.6 16.8 11.8Q16.6 12 16.32 12.05Q15.28 12.17 14.38 12.61Q13.48 13.05 12.78 13.75Q11.98 14.55 11.49 15.64Q11 16.73 11 18Q11 18.75 11.18 19.45Q11.35 20.15 11.7 20.8Q11.9 21.23 11.7 21.61Q11.5 22 11.08 22Z" /></vector>
<!-- ic_bedtime_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12.1 22Q10 22 8.16 21.2Q6.33 20.4 4.96 19.04Q3.6 17.68 2.8 15.84Q2 14 2 11.9Q2 8.7 3.8 6.1Q5.6 3.5 8.62 2.45Q9.18 2.25 9.65 2.59Q10.12 2.92 10.1 3.5Q10.03 5.62 10.78 7.55Q11.53 9.47 13.03 10.97Q14.53 12.47 16.45 13.22Q18.38 13.97 20.5 13.9Q21.15 13.88 21.46 14.34Q21.78 14.8 21.58 15.38Q20.48 18.38 17.89 20.19Q15.3 22 12.1 22Z" /></vector>
<!-- ic_bolt_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M9 15H5.9Q5.3 15 5.01 14.46Q4.73 13.92 5.08 13.42L12.55 2.67Q12.8 2.32 13.2 2.19Q13.6 2.05 14.03 2.2Q14.45 2.35 14.65 2.72Q14.85 3.1 14.8 3.52L14 10H17.88Q18.53 10 18.79 10.57Q19.05 11.15 18.62 11.65L10.4 21.5Q10.12 21.82 9.73 21.92Q9.33 22.02 8.95 21.85Q8.58 21.68 8.36 21.31Q8.15 20.95 8.2 20.52Z" /></vector>
<!-- ic_calculate.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M8 16V17.25Q8 17.57 8.21 17.79Q8.43 18 8.75 18Q9.08 18 9.29 17.79Q9.5 17.57 9.5 17.25V16H10.75Q11.08 16 11.29 15.79Q11.5 15.57 11.5 15.25Q11.5 14.92 11.29 14.71Q11.08 14.5 10.75 14.5H9.5V13.25Q9.5 12.92 9.29 12.71Q9.08 12.5 8.75 12.5Q8.43 12.5 8.21 12.71Q8 12.92 8 13.25V14.5H6.75Q6.43 14.5 6.21 14.71Q6 14.92 6 15.25Q6 15.57 6.21 15.79Q6.43 16 6.75 16ZM13.75 17.25H17.25Q17.57 17.25 17.79 17.04Q18 16.82 18 16.5Q18 16.18 17.79 15.96Q17.57 15.75 17.25 15.75H13.75Q13.43 15.75 13.21 15.96Q13 16.18 13 16.5Q13 16.82 13.21 17.04Q13.43 17.25 13.75 17.25ZM13.75 14.75H17.25Q17.57 14.75 17.79 14.54Q18 14.32 18 14Q18 13.67 17.79 13.46Q17.57 13.25 17.25 13.25H13.75Q13.43 13.25 13.21 13.46Q13 13.67 13 14Q13 14.32 13.21 14.54Q13.43 14.75 13.75 14.75ZM7 9.2H10.5Q10.83 9.2 11.04 8.99Q11.25 8.77 11.25 8.45Q11.25 8.12 11.04 7.91Q10.83 7.7 10.5 7.7H7Q6.68 7.7 6.46 7.91Q6.25 8.12 6.25 8.45Q6.25 8.77 6.46 8.99Q6.68 9.2 7 9.2ZM5 21Q4.17 21 3.59 20.41Q3 19.82 3 19V5Q3 4.17 3.59 3.59Q4.17 3 5 3H19Q19.83 3 20.41 3.59Q21 4.17 21 5V19Q21 19.82 20.41 20.41Q19.83 21 19 21ZM5 19H19Q19 19 19 19Q19 19 19 19V5Q19 5 19 5Q19 5 19 5H5Q5 5 5 5Q5 5 5 5V19Q5 19 5 19Q5 19 5 19ZM5 5Q5 5 5 5Q5 5 5 5V19Q5 19 5 19Q5 19 5 19Q5 19 5 19Q5 19 5 19V5Q5 5 5 5Q5 5 5 5ZM15.5 9.55 16.38 10.42Q16.6 10.65 16.9 10.65Q17.2 10.65 17.43 10.42Q17.62 10.22 17.64 9.91Q17.65 9.6 17.45 9.38L16.55 8.45L17.43 7.57Q17.65 7.35 17.65 7.05Q17.65 6.75 17.43 6.52Q17.2 6.3 16.9 6.3Q16.6 6.3 16.38 6.52L15.5 7.4L14.62 6.52Q14.4 6.3 14.1 6.3Q13.8 6.3 13.58 6.53Q13.35 6.75 13.35 7.05Q13.35 7.35 13.58 7.57L14.45 8.45L13.55 9.38Q13.35 9.6 13.35 9.9Q13.35 10.2 13.58 10.42Q13.8 10.65 14.1 10.65Q14.4 10.65 14.62 10.42Z" /></vector>
<!-- ic_calculate_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M8 16V17.25Q8 17.57 8.21 17.79Q8.43 18 8.75 18Q9.08 18 9.29 17.79Q9.5 17.57 9.5 17.25V16H10.75Q11.08 16 11.29 15.79Q11.5 15.57 11.5 15.25Q11.5 14.92 11.29 14.71Q11.08 14.5 10.75 14.5H9.5V13.25Q9.5 12.92 9.29 12.71Q9.08 12.5 8.75 12.5Q8.43 12.5 8.21 12.71Q8 12.92 8 13.25V14.5H6.75Q6.43 14.5 6.21 14.71Q6 14.92 6 15.25Q6 15.57 6.21 15.79Q6.43 16 6.75 16ZM13.75 17.25H17.25Q17.57 17.25 17.79 17.04Q18 16.82 18 16.5Q18 16.18 17.79 15.96Q17.57 15.75 17.25 15.75H13.75Q13.43 15.75 13.21 15.96Q13 16.18 13 16.5Q13 16.82 13.21 17.04Q13.43 17.25 13.75 17.25ZM13.75 14.75H17.25Q17.57 14.75 17.79 14.54Q18 14.32 18 14Q18 13.67 17.79 13.46Q17.57 13.25 17.25 13.25H13.75Q13.43 13.25 13.21 13.46Q13 13.67 13 14Q13 14.32 13.21 14.54Q13.43 14.75 13.75 14.75ZM7 9.2H10.5Q10.83 9.2 11.04 8.99Q11.25 8.77 11.25 8.45Q11.25 8.12 11.04 7.91Q10.83 7.7 10.5 7.7H7Q6.68 7.7 6.46 7.91Q6.25 8.12 6.25 8.45Q6.25 8.77 6.46 8.99Q6.68 9.2 7 9.2ZM5 21Q4.17 21 3.59 20.41Q3 19.82 3 19V5Q3 4.17 3.59 3.59Q4.17 3 5 3H19Q19.83 3 20.41 3.59Q21 4.17 21 5V19Q21 19.82 20.41 20.41Q19.83 21 19 21ZM15.5 9.55 16.38 10.42Q16.6 10.65 16.9 10.65Q17.2 10.65 17.43 10.42Q17.62 10.22 17.64 9.91Q17.65 9.6 17.45 9.38L16.55 8.45L17.43 7.57Q17.65 7.35 17.65 7.05Q17.65 6.75 17.43 6.52Q17.2 6.3 16.9 6.3Q16.6 6.3 16.38 6.52L15.5 7.4L14.62 6.52Q14.4 6.3 14.1 6.3Q13.8 6.3 13.58 6.53Q13.35 6.75 13.35 7.05Q13.35 7.35 13.58 7.57L14.45 8.45L13.55 9.38Q13.35 9.6 13.35 9.9Q13.35 10.2 13.58 10.42Q13.8 10.65 14.1 10.65Q14.4 10.65 14.62 10.42Z" /></vector>
<!-- ic_chat_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="@android:color/white" android:pathData="M20,2H4C2.9,2 2,2.9 2,4v18l4,-4h14c1.1,0 2,-0.9 2,-2V4C22,2.9 21.1,2 20,2z"/></vector>
<!-- ic_check.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M9.55 15.15 18.03 6.68Q18.32 6.38 18.73 6.38Q19.12 6.38 19.43 6.67Q19.73 6.97 19.73 7.39Q19.73 7.8 19.43 8.1L10.25 17.3Q9.95 17.6 9.55 17.6Q9.15 17.6 8.85 17.3L4.55 13Q4.25 12.7 4.26 12.29Q4.28 11.88 4.58 11.57Q4.88 11.27 5.29 11.27Q5.7 11.27 6 11.57Z" /></vector>
<!-- ic_check_circle_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M10.6 13.8 8.45 11.65Q8.18 11.38 7.75 11.38Q7.33 11.38 7.05 11.65Q6.78 11.92 6.78 12.35Q6.78 12.77 7.05 13.05L9.9 15.9Q10.2 16.2 10.6 16.2Q11 16.2 11.3 15.9L16.95 10.25Q17.23 9.97 17.23 9.55Q17.23 9.12 16.95 8.85Q16.68 8.57 16.25 8.57Q15.83 8.57 15.55 8.85ZM12 22Q9.93 22 8.1 21.21Q6.28 20.43 4.93 19.08Q3.58 17.73 2.79 15.9Q2 14.07 2 12Q2 9.92 2.79 8.1Q3.58 6.27 4.93 4.92Q6.28 3.57 8.1 2.79Q9.93 2 12 2Q14.08 2 15.9 2.79Q17.73 3.57 19.08 4.92Q20.43 6.27 21.21 8.1Q22 9.92 22 12Q22 14.07 21.21 15.9Q20.43 17.73 19.08 19.08Q17.73 20.43 15.9 21.21Q14.08 22 12 22Z" /></vector>
<!-- ic_checklist.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M5.53 16.18 9.08 12.62Q9.38 12.32 9.78 12.34Q10.18 12.35 10.48 12.65Q10.75 12.95 10.75 13.35Q10.75 13.75 10.48 14.05L6.25 18.3Q5.95 18.6 5.55 18.6Q5.15 18.6 4.85 18.3L2.7 16.15Q2.43 15.88 2.43 15.45Q2.43 15.03 2.7 14.75Q2.98 14.47 3.4 14.47Q3.83 14.47 4.1 14.75ZM5.53 8.17 9.08 4.62Q9.38 4.32 9.78 4.34Q10.18 4.35 10.48 4.65Q10.75 4.95 10.75 5.35Q10.75 5.75 10.48 6.05L6.25 10.3Q5.95 10.6 5.55 10.6Q5.15 10.6 4.85 10.3L2.7 8.15Q2.43 7.88 2.43 7.45Q2.43 7.02 2.7 6.75Q2.98 6.47 3.4 6.47Q3.83 6.47 4.1 6.75ZM14 17Q13.58 17 13.29 16.71Q13 16.43 13 16Q13 15.57 13.29 15.29Q13.58 15 14 15H21Q21.43 15 21.71 15.29Q22 15.57 22 16Q22 16.43 21.71 16.71Q21.43 17 21 17ZM14 9Q13.58 9 13.29 8.71Q13 8.42 13 8Q13 7.57 13.29 7.29Q13.58 7 14 7H21Q21.43 7 21.71 7.29Q22 7.57 22 8Q22 8.42 21.71 8.71Q21.43 9 21 9Z" /></vector>
<!-- ic_chevron_right.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12.6 12 8.7 8.1Q8.43 7.82 8.43 7.4Q8.43 6.97 8.7 6.7Q8.97 6.43 9.4 6.43Q9.83 6.43 10.1 6.7L14.7 11.3Q14.85 11.45 14.91 11.62Q14.98 11.8 14.98 12Q14.98 12.2 14.91 12.38Q14.85 12.55 14.7 12.7L10.1 17.3Q9.83 17.57 9.4 17.57Q8.97 17.57 8.7 17.3Q8.43 17.02 8.43 16.6Q8.43 16.18 8.7 15.9Z" /></vector>
<!-- ic_close.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12 13.4 7.1 18.3Q6.83 18.57 6.4 18.57Q5.98 18.57 5.7 18.3Q5.43 18.02 5.43 17.6Q5.43 17.18 5.7 16.9L10.6 12L5.7 7.1Q5.43 6.82 5.43 6.4Q5.43 5.97 5.7 5.7Q5.98 5.43 6.4 5.43Q6.83 5.43 7.1 5.7L12 10.6L16.9 5.7Q17.18 5.43 17.6 5.43Q18.03 5.43 18.3 5.7Q18.57 5.97 18.57 6.4Q18.57 6.82 18.3 7.1L13.4 12L18.3 16.9Q18.57 17.18 18.57 17.6Q18.57 18.02 18.3 18.3Q18.03 18.57 17.6 18.57Q17.18 18.57 16.9 18.3Z" /></vector>
<!-- ic_content_copy.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M9 18Q8.18 18 7.59 17.41Q7 16.82 7 16V4Q7 3.17 7.59 2.59Q8.18 2 9 2H18Q18.82 2 19.41 2.59Q20 3.17 20 4V16Q20 16.82 19.41 17.41Q18.82 18 18 18ZM9 16H18Q18 16 18 16Q18 16 18 16V4Q18 4 18 4Q18 4 18 4H9Q9 4 9 4Q9 4 9 4V16Q9 16 9 16Q9 16 9 16ZM5 22Q4.17 22 3.59 21.41Q3 20.82 3 20V7Q3 6.57 3.29 6.29Q3.58 6 4 6Q4.42 6 4.71 6.29Q5 6.57 5 7V20Q5 20 5 20Q5 20 5 20H15Q15.43 20 15.71 20.29Q16 20.57 16 21Q16 21.43 15.71 21.71Q15.43 22 15 22ZM9 16Q9 16 9 16Q9 16 9 16V4Q9 4 9 4Q9 4 9 4Q9 4 9 4Q9 4 9 4V16Q9 16 9 16Q9 16 9 16Z" /></vector>
<!-- ic_delete.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M7 21Q6.18 21 5.59 20.41Q5 19.82 5 19V6Q4.58 6 4.29 5.71Q4 5.43 4 5Q4 4.57 4.29 4.29Q4.58 4 5 4H9Q9 3.57 9.29 3.29Q9.58 3 10 3H14Q14.43 3 14.71 3.29Q15 3.57 15 4H19Q19.43 4 19.71 4.29Q20 4.57 20 5Q20 5.43 19.71 5.71Q19.43 6 19 6V19Q19 19.82 18.41 20.41Q17.82 21 17 21ZM17 6H7V19Q7 19 7 19Q7 19 7 19H17Q17 19 17 19Q17 19 17 19ZM11 16V9Q11 8.57 10.71 8.29Q10.43 8 10 8Q9.58 8 9.29 8.29Q9 8.57 9 9V16Q9 16.43 9.29 16.71Q9.58 17 10 17Q10.43 17 10.71 16.71Q11 16.43 11 16ZM15 16V9Q15 8.57 14.71 8.29Q14.43 8 14 8Q13.58 8 13.29 8.29Q13 8.57 13 9V16Q13 16.43 13.29 16.71Q13.58 17 14 17Q14.43 17 14.71 16.71Q15 16.43 15 16ZM7 6V19Q7 19 7 19Q7 19 7 19Q7 19 7 19Q7 19 7 19Z" /></vector>
<!-- ic_do_not_disturb_off_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12 22Q9.93 22 8.1 21.21Q6.28 20.43 4.93 19.08Q3.58 17.73 2.79 15.9Q2 14.07 2 12Q2 10.5 2.42 9.11Q2.85 7.72 3.65 6.5L2.08 4.93Q1.78 4.62 1.78 4.21Q1.78 3.8 2.08 3.5Q2.38 3.2 2.79 3.2Q3.2 3.2 3.5 3.5L20.5 20.5Q20.8 20.8 20.8 21.2Q20.8 21.6 20.5 21.9Q20.2 22.2 19.79 22.2Q19.38 22.2 19.07 21.9L17.5 20.35Q16.28 21.15 14.89 21.57Q13.5 22 12 22ZM8.15 11H8Q7.58 11 7.29 11.29Q7 11.57 7 12Q7 12.42 7.28 12.71Q7.55 13 7.98 13H10.15ZM19.18 16.32 15.85 13H16Q16.43 13 16.71 12.71Q17 12.42 17 12Q17 11.57 16.73 11.29Q16.45 11 16.03 11H13.85L7.68 4.82Q7.23 4.38 7.31 3.75Q7.4 3.12 7.98 2.85Q8.93 2.42 9.94 2.21Q10.95 2 12 2Q14.08 2 15.9 2.79Q17.73 3.57 19.08 4.92Q20.43 6.27 21.21 8.1Q22 9.92 22 12Q22 13.05 21.79 14.06Q21.58 15.07 21.15 16.02Q20.88 16.6 20.26 16.7Q19.65 16.8 19.18 16.32Z" /></vector>
<!-- ic_error_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12 17Q12.43 17 12.71 16.71Q13 16.43 13 16Q13 15.57 12.71 15.29Q12.43 15 12 15Q11.58 15 11.29 15.29Q11 15.57 11 16Q11 16.43 11.29 16.71Q11.58 17 12 17ZM13 12V8Q13 7.57 12.71 7.29Q12.43 7 12 7Q11.58 7 11.29 7.29Q11 7.57 11 8V12Q11 12.42 11.29 12.71Q11.58 13 12 13Q12.43 13 12.71 12.71Q13 12.42 13 12ZM12 22Q9.93 22 8.1 21.21Q6.28 20.43 4.93 19.08Q3.58 17.73 2.79 15.9Q2 14.07 2 12Q2 9.92 2.79 8.1Q3.58 6.27 4.93 4.92Q6.28 3.57 8.1 2.79Q9.93 2 12 2Q14.08 2 15.9 2.79Q17.73 3.57 19.08 4.92Q20.43 6.27 21.21 8.1Q22 9.92 22 12Q22 14.07 21.21 15.9Q20.43 17.73 19.08 19.08Q17.73 20.43 15.9 21.21Q14.08 22 12 22Z" /></vector>
<!-- ic_flashlight_on_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M6 5V4Q6 3.17 6.59 2.59Q7.18 2 8 2H16Q16.82 2 17.41 2.59Q18 3.17 18 4V5ZM12 15.5Q12.62 15.5 13.06 15.06Q13.5 14.62 13.5 14Q13.5 13.38 13.06 12.94Q12.62 12.5 12 12.5Q11.38 12.5 10.94 12.94Q10.5 13.38 10.5 14Q10.5 14.62 10.94 15.06Q11.38 15.5 12 15.5ZM8 20V11L6.33 8.5Q6.15 8.25 6.08 7.97Q6 7.7 6 7.4V7H18V7.4Q18 7.7 17.93 7.97Q17.85 8.25 17.68 8.5L16 11V20Q16 20.82 15.41 21.41Q14.83 22 14 22H10Q9.18 22 8.59 21.41Q8 20.82 8 20Z" /></vector>
<!-- ic_footprint.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M6.5 3Q5.38 3 4.69 4.25Q4 5.5 4 7Q4 8.57 4.44 9.79Q4.88 11 5.25 11.6L8 11.05Q8.33 10.25 8.66 9.22Q9 8.2 9 7Q9 5.5 8.31 4.25Q7.62 3 6.5 3ZM7.88 16Q8.35 16 8.68 15.65Q9 15.3 9 14.67Q9 14.25 8.8 13.8Q8.6 13.35 8.4 13L6 13.5Q6 14.5 6.44 15.25Q6.88 16 7.88 16ZM17.5 8Q16.38 8 15.69 9.25Q15 10.5 15 12Q15 13.2 15.34 14.21Q15.68 15.22 16 16.05L18.75 16.6Q19.12 16 19.56 14.8Q20 13.6 20 12Q20 10.5 19.31 9.25Q18.62 8 17.5 8ZM16.12 21Q17.12 21 17.56 20.25Q18 19.5 18 18.5L15.6 18Q15.4 18.35 15.2 18.8Q15 19.25 15 19.68Q15 20.18 15.31 20.59Q15.62 21 16.12 21ZM7.88 18Q5.95 18 4.95 16.57Q3.95 15.15 4 13.38L3.55 12.7Q3.28 12.27 2.64 10.77Q2 9.27 2 7Q2 4.42 3.27 2.71Q4.55 1 6.5 1Q8.62 1 9.81 2.89Q11 4.77 11 7Q11 8.45 10.6 9.67Q10.2 10.9 9.9 11.65L10.1 11.97Q10.3 12.32 10.65 13.09Q11 13.85 11 14.67Q11 16.1 10.11 17.05Q9.22 18 7.88 18ZM16.12 23Q14.78 23 13.89 22.05Q13 21.1 13 19.68Q13 18.85 13.35 18.09Q13.7 17.32 13.9 16.98L14.1 16.65Q13.8 15.9 13.4 14.68Q13 13.45 13 12Q13 9.77 14.19 7.89Q15.38 6 17.5 6Q19.45 6 20.73 7.71Q22 9.42 22 12Q22 14.27 21.36 15.76Q20.73 17.25 20.45 17.68L20 18.38Q20.03 20.15 19.04 21.57Q18.05 23 16.12 23Z" /></vector>
<!-- ic_footprint_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M6.5 1Q8.62 1 9.81 2.89Q11 4.77 11 7Q11 8.02 10.79 8.95Q10.58 9.88 10.3 10.6L3.18 12.02Q2.8 11.3 2.4 10.01Q2 8.72 2 7Q2 4.42 3.27 2.71Q4.55 1 6.5 1ZM7.88 18Q6.1 18 5.11 16.76Q4.12 15.53 4 13.9L10.45 12.6Q10.65 13.02 10.82 13.56Q11 14.1 11 14.67Q11 16.1 10.11 17.05Q9.22 18 7.88 18ZM17.5 6Q19.45 6 20.73 7.71Q22 9.42 22 12Q22 13.72 21.6 15.01Q21.2 16.3 20.83 17.02L13.7 15.6Q13.43 14.88 13.21 13.95Q13 13.02 13 12Q13 9.77 14.19 7.89Q15.38 6 17.5 6ZM16.12 23Q14.78 23 13.89 22.05Q13 21.1 13 19.68Q13 19.1 13.18 18.56Q13.35 18.02 13.55 17.6L19.98 18.9Q19.85 20.52 18.88 21.76Q17.9 23 16.12 23Z" /></vector>
<!-- ic_gavel.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M5 19H15Q15.43 19 15.71 19.29Q16 19.57 16 20Q16 20.43 15.71 20.71Q15.43 21 15 21H5Q4.58 21 4.29 20.71Q4 20.43 4 20Q4 19.57 4.29 19.29Q4.58 19 5 19ZM8.22 14.72 5.4 11.9Q4.83 11.32 4.81 10.49Q4.8 9.65 5.38 9.07L6.1 8.35L11.8 14L11.08 14.72Q10.5 15.3 9.65 15.3Q8.8 15.3 8.22 14.72ZM16 9.8 10.35 4.1 11.08 3.38Q11.65 2.8 12.49 2.81Q13.33 2.82 13.9 3.4L16.73 6.22Q17.3 6.8 17.3 7.65Q17.3 8.5 16.73 9.07ZM19.9 19.3 7.55 6.95 8.95 5.55 21.3 17.9Q21.58 18.18 21.58 18.6Q21.58 19.02 21.3 19.3Q21.03 19.57 20.6 19.57Q20.18 19.57 19.9 19.3Z" /></vector>
<!-- ic_grid_view.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M5 11Q4.17 11 3.59 10.41Q3 9.82 3 9V5Q3 4.17 3.59 3.59Q4.17 3 5 3H9Q9.83 3 10.41 3.59Q11 4.17 11 5V9Q11 9.82 10.41 10.41Q9.83 11 9 11ZM5 21Q4.17 21 3.59 20.41Q3 19.82 3 19V15Q3 14.17 3.59 13.59Q4.17 13 5 13H9Q9.83 13 10.41 13.59Q11 14.17 11 15V19Q11 19.82 10.41 20.41Q9.83 21 9 21ZM15 11Q14.18 11 13.59 10.41Q13 9.82 13 9V5Q13 4.17 13.59 3.59Q14.18 3 15 3H19Q19.83 3 20.41 3.59Q21 4.17 21 5V9Q21 9.82 20.41 10.41Q19.83 11 19 11ZM15 21Q14.18 21 13.59 20.41Q13 19.82 13 19V15Q13 14.17 13.59 13.59Q14.18 13 15 13H19Q19.83 13 20.41 13.59Q21 14.17 21 15V19Q21 19.82 20.41 20.41Q19.83 21 19 21ZM5 9H9V5H5ZM15 9H19V5H15ZM15 19H19V15H15ZM5 19H9V15H5ZM15 9ZM15 15ZM9 15ZM9 9Z" /></vector>
<!-- ic_grid_view_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M5 11Q4.17 11 3.59 10.41Q3 9.82 3 9V5Q3 4.17 3.59 3.59Q4.17 3 5 3H9Q9.83 3 10.41 3.59Q11 4.17 11 5V9Q11 9.82 10.41 10.41Q9.83 11 9 11ZM5 21Q4.17 21 3.59 20.41Q3 19.82 3 19V15Q3 14.17 3.59 13.59Q4.17 13 5 13H9Q9.83 13 10.41 13.59Q11 14.17 11 15V19Q11 19.82 10.41 20.41Q9.83 21 9 21ZM15 11Q14.18 11 13.59 10.41Q13 9.82 13 9V5Q13 4.17 13.59 3.59Q14.18 3 15 3H19Q19.83 3 20.41 3.59Q21 4.17 21 5V9Q21 9.82 20.41 10.41Q19.83 11 19 11ZM15 21Q14.18 21 13.59 20.41Q13 19.82 13 19V15Q13 14.17 13.59 13.59Q14.18 13 15 13H19Q19.83 13 20.41 13.59Q21 14.17 21 15V19Q21 19.82 20.41 20.41Q19.83 21 19 21Z" /></vector>
<!-- ic_history.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12 21Q8.85 21 6.42 19.09Q4 17.18 3.28 14.2Q3.18 13.82 3.43 13.51Q3.68 13.2 4.1 13.15Q4.5 13.1 4.83 13.3Q5.15 13.5 5.28 13.9Q5.88 16.15 7.75 17.57Q9.62 19 12 19Q14.93 19 16.96 16.96Q19 14.92 19 12Q19 9.07 16.96 7.04Q14.93 5 12 5Q10.28 5 8.78 5.8Q7.28 6.6 6.25 8H8Q8.43 8 8.71 8.29Q9 8.57 9 9Q9 9.42 8.71 9.71Q8.43 10 8 10H4Q3.58 10 3.29 9.71Q3 9.42 3 9V5Q3 4.57 3.29 4.29Q3.58 4 4 4Q4.42 4 4.71 4.29Q5 4.57 5 5V6.35Q6.28 4.75 8.11 3.88Q9.95 3 12 3Q13.88 3 15.51 3.71Q17.15 4.42 18.36 5.64Q19.58 6.85 20.29 8.49Q21 10.12 21 12Q21 13.88 20.29 15.51Q19.58 17.15 18.36 18.36Q17.15 19.57 15.51 20.29Q13.88 21 12 21ZM13 11.6 15.5 14.1Q15.78 14.38 15.78 14.8Q15.78 15.22 15.5 15.5Q15.23 15.78 14.8 15.78Q14.38 15.78 14.1 15.5L11.3 12.7Q11.15 12.55 11.07 12.36Q11 12.17 11 11.97V8Q11 7.57 11.29 7.29Q11.58 7 12 7Q12.43 7 12.71 7.29Q13 7.57 13 8Z" /></vector>
<!-- ic_history_edu_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M8 20Q7.18 20 6.59 19.41Q6 18.82 6 18V16Q6 15.57 6.29 15.29Q6.58 15 7 15H9V12.75Q8.25 12.7 7.51 12.44Q6.78 12.17 6.23 11.65Q6.08 11.5 5.99 11.31Q5.9 11.12 5.9 10.92V10.25H5.18Q4.98 10.25 4.79 10.18Q4.6 10.1 4.45 9.95L2.2 7.7Q1.9 7.4 1.9 7Q1.9 6.6 2.2 6.3Q2.93 5.57 4.15 5.24Q5.38 4.9 6.4 4.9Q7.08 4.9 7.71 5Q8.35 5.1 9 5.38Q9 4.8 9.4 4.4Q9.8 4 10.38 4H19Q19.83 4 20.41 4.59Q21 5.18 21 6V17Q21 18.25 20.12 19.12Q19.25 20 18 20ZM11 15H16Q16.43 15 16.71 15.29Q17 15.57 17 16V17Q17 17.43 17.29 17.71Q17.57 18 18 18Q18.43 18 18.71 17.71Q19 17.43 19 17V6Q19 6 19 6Q19 6 19 6H11Q11 6 11 6Q11 6 11 6V6.6L16.73 12.32Q16.95 12.55 17 12.84Q17.05 13.12 16.93 13.4Q16.8 13.67 16.58 13.84Q16.35 14 16 14Q15.8 14 15.61 13.91Q15.43 13.82 15.3 13.7L12.75 11.15L12.55 11.35Q12.2 11.7 11.81 11.97Q11.43 12.25 11 12.4ZM5.6 8.25H6.9Q7.33 8.25 7.61 8.54Q7.9 8.82 7.9 9.25V10.4Q8.2 10.6 8.53 10.68Q8.85 10.75 9.2 10.75Q9.78 10.75 10.24 10.57Q10.7 10.4 11.15 9.95L11.35 9.75L9.95 8.35Q9.22 7.62 8.32 7.26Q7.43 6.9 6.4 6.9Q5.9 6.9 5.45 6.97Q5 7.05 4.55 7.2Z" /></vector>
<!-- ic_image_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M5 21Q4.17 21 3.59 20.41Q3 19.82 3 19V5Q3 4.17 3.59 3.59Q4.17 3 5 3H19Q19.83 3 20.41 3.59Q21 4.17 21 5V19Q21 19.82 20.41 20.41Q19.83 21 19 21ZM7 17H17Q17.3 17 17.45 16.73Q17.6 16.45 17.4 16.2L14.65 12.52Q14.5 12.32 14.25 12.32Q14 12.32 13.85 12.52L11.25 16L9.4 13.52Q9.25 13.32 9 13.32Q8.75 13.32 8.6 13.52L6.6 16.2Q6.4 16.45 6.55 16.73Q6.7 17 7 17Z" /></vector>
<!-- ic_image_search.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M11.25 16 9.6 13.8Q9.38 13.5 9 13.5Q8.62 13.5 8.4 13.8L6.6 16.2Q6.4 16.45 6.55 16.73Q6.7 17 7 17H17Q17.3 17 17.45 16.73Q17.6 16.45 17.4 16.2L14.93 12.9Q14.65 12.85 14.36 12.77Q14.08 12.7 13.8 12.6ZM5 21Q4.17 21 3.59 20.41Q3 19.82 3 19V5Q3 4.17 3.59 3.59Q4.17 3 5 3H9Q9.43 3 9.71 3.29Q10 3.57 10 4Q10 4.42 9.71 4.71Q9.43 5 9 5H5Q5 5 5 5Q5 5 5 5V19Q5 19 5 19Q5 19 5 19H19Q19 19 19 19Q19 19 19 19V15.67Q19 15.25 19.29 14.96Q19.58 14.67 20 14.67Q20.43 14.67 20.71 14.96Q21 15.25 21 15.67V19Q21 19.82 20.41 20.41Q19.83 21 19 21ZM12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12ZM16.05 11Q14.2 11 12.9 9.69Q11.6 8.38 11.6 6.5Q11.6 4.62 12.91 3.31Q14.23 2 16.1 2Q17.98 2 19.29 3.31Q20.6 4.62 20.6 6.5Q20.6 7.18 20.4 7.8Q20.2 8.42 19.9 8.95L22.25 11.3Q22.53 11.57 22.53 12Q22.53 12.42 22.25 12.7Q21.98 12.97 21.55 12.97Q21.12 12.97 20.85 12.7L18.45 10.3Q17.93 10.65 17.33 10.82Q16.73 11 16.05 11ZM16.1 9Q17.15 9 17.88 8.28Q18.6 7.55 18.6 6.5Q18.6 5.45 17.88 4.72Q17.15 4 16.1 4Q15.05 4 14.33 4.72Q13.6 5.45 13.6 6.5Q13.6 7.55 14.33 8.28Q15.05 9 16.1 9Z" /></vector>
<!-- ic_image_search_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M5 21Q4.17 21 3.59 20.41Q3 19.82 3 19V5Q3 4.17 3.59 3.59Q4.17 3 5 3H9.1Q9.6 3 9.88 3.42Q10.15 3.85 9.95 4.35Q9.78 4.88 9.69 5.41Q9.6 5.95 9.6 6.5Q9.6 9.22 11.49 11.11Q13.38 13 16.05 13Q16.57 13 17.06 12.93Q17.55 12.85 18.03 12.7L20.43 15.1Q20.7 15.38 20.85 15.74Q21 16.1 21 16.5V19Q21 19.82 20.41 20.41Q19.83 21 19 21ZM20.85 12.7 18.45 10.3Q17.93 10.65 17.33 10.82Q16.73 11 16.05 11Q14.2 11 12.9 9.69Q11.6 8.38 11.6 6.5Q11.6 4.62 12.91 3.31Q14.23 2 16.1 2Q17.98 2 19.29 3.31Q20.6 4.62 20.6 6.5Q20.6 7.18 20.4 7.8Q20.2 8.42 19.9 8.95L22.25 11.3Q22.53 11.57 22.53 12Q22.53 12.42 22.25 12.7Q21.98 12.97 21.55 12.97Q21.12 12.97 20.85 12.7ZM16.1 9Q17.15 9 17.88 8.28Q18.6 7.55 18.6 6.5Q18.6 5.45 17.88 4.72Q17.15 4 16.1 4Q15.05 4 14.33 4.72Q13.6 5.45 13.6 6.5Q13.6 7.55 14.33 8.28Q15.05 9 16.1 9ZM11.25 16 9.6 13.8Q9.38 13.5 9 13.5Q8.62 13.5 8.4 13.8L6.6 16.2Q6.4 16.45 6.55 16.73Q6.7 17 7 17H17Q17.3 17 17.45 16.73Q17.6 16.45 17.4 16.2L14.93 12.9Q14.65 12.85 14.36 12.77Q14.08 12.7 13.8 12.6Z" /></vector>
<!-- ic_info.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M13 16V12Q13 11.57 12.71 11.29Q12.43 11 12 11Q11.58 11 11.29 11.29Q11 11.57 11 12V16Q11 16.43 11.29 16.71Q11.58 17 12 17Q12.43 17 12.71 16.71Q13 16.43 13 16ZM13 8Q13 7.57 12.71 7.29Q12.43 7 12 7Q11.58 7 11.29 7.29Q11 7.57 11 8Q11 8.42 11.29 8.71Q11.58 9 12 9Q12.43 9 12.71 8.71Q13 8.42 13 8ZM12 22Q9.93 22 8.1 21.21Q6.28 20.43 4.93 19.08Q3.58 17.73 2.79 15.9Q2 14.07 2 12Q2 9.92 2.79 8.1Q3.58 6.27 4.93 4.92Q6.28 3.57 8.1 2.79Q9.93 2 12 2Q14.08 2 15.9 2.79Q17.73 3.57 19.08 4.92Q20.43 6.27 21.21 8.1Q22 9.92 22 12Q22 14.07 21.21 15.9Q20.43 17.73 19.08 19.08Q17.73 20.43 15.9 21.21Q14.08 22 12 22ZM12 20Q15.35 20 17.68 17.68Q20 15.35 20 12Q20 8.65 17.68 6.32Q15.35 4 12 4Q8.65 4 6.33 6.32Q4 8.65 4 12Q4 15.35 6.33 17.68Q8.65 20 12 20ZM12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Q12 12 12 12Z" /></vector>
<!-- ic_keyboard.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M4 19Q3.18 19 2.59 18.41Q2 17.82 2 17V7Q2 6.18 2.59 5.59Q3.18 5 4 5H20Q20.83 5 21.41 5.59Q22 6.18 22 7V17Q22 17.82 21.41 18.41Q20.83 19 20 19ZM4 17H20Q20 17 20 17Q20 17 20 17V7Q20 7 20 7Q20 7 20 7H4Q4 7 4 7Q4 7 4 7V17Q4 17 4 17Q4 17 4 17ZM9 16H15Q15.43 16 15.71 15.71Q16 15.42 16 15Q16 14.57 15.71 14.29Q15.43 14 15 14H9Q8.58 14 8.29 14.29Q8 14.57 8 15Q8 15.42 8.29 15.71Q8.58 16 9 16ZM4 17Q4 17 4 17Q4 17 4 17V7Q4 7 4 7Q4 7 4 7Q4 7 4 7Q4 7 4 7V17Q4 17 4 17Q4 17 4 17ZM6 10Q6.43 10 6.71 9.71Q7 9.42 7 9Q7 8.57 6.71 8.29Q6.43 8 6 8Q5.58 8 5.29 8.29Q5 8.57 5 9Q5 9.42 5.29 9.71Q5.58 10 6 10ZM9 10Q9.43 10 9.71 9.71Q10 9.42 10 9Q10 8.57 9.71 8.29Q9.43 8 9 8Q8.58 8 8.29 8.29Q8 8.57 8 9Q8 9.42 8.29 9.71Q8.58 10 9 10ZM12 10Q12.43 10 12.71 9.71Q13 9.42 13 9Q13 8.57 12.71 8.29Q12.43 8 12 8Q11.58 8 11.29 8.29Q11 8.57 11 9Q11 9.42 11.29 9.71Q11.58 10 12 10ZM15 10Q15.43 10 15.71 9.71Q16 9.42 16 9Q16 8.57 15.71 8.29Q15.43 8 15 8Q14.58 8 14.29 8.29Q14 8.57 14 9Q14 9.42 14.29 9.71Q14.58 10 15 10ZM18 10Q18.43 10 18.71 9.71Q19 9.42 19 9Q19 8.57 18.71 8.29Q18.43 8 18 8Q17.57 8 17.29 8.29Q17 8.57 17 9Q17 9.42 17.29 9.71Q17.57 10 18 10ZM6 13Q6.43 13 6.71 12.71Q7 12.42 7 12Q7 11.57 6.71 11.29Q6.43 11 6 11Q5.58 11 5.29 11.29Q5 11.57 5 12Q5 12.42 5.29 12.71Q5.58 13 6 13ZM9 13Q9.43 13 9.71 12.71Q10 12.42 10 12Q10 11.57 9.71 11.29Q9.43 11 9 11Q8.58 11 8.29 11.29Q8 11.57 8 12Q8 12.42 8.29 12.71Q8.58 13 9 13ZM12 13Q12.43 13 12.71 12.71Q13 12.42 13 12Q13 11.57 12.71 11.29Q12.43 11 12 11Q11.58 11 11.29 11.29Q11 11.57 11 12Q11 12.42 11.29 12.71Q11.58 13 12 13ZM15 13Q15.43 13 15.71 12.71Q16 12.42 16 12Q16 11.57 15.71 11.29Q15.43 11 15 11Q14.58 11 14.29 11.29Q14 11.57 14 12Q14 12.42 14.29 12.71Q14.58 13 15 13ZM18 13Q18.43 13 18.71 12.71Q19 12.42 19 12Q19 11.57 18.71 11.29Q18.43 11 18 11Q17.57 11 17.29 11.29Q17 11.57 17 12Q17 12.42 17.29 12.71Q17.57 13 18 13Z" /></vector>
<!-- ic_keyboard_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M4 19Q3.18 19 2.59 18.41Q2 17.82 2 17V7Q2 6.18 2.59 5.59Q3.18 5 4 5H20Q20.83 5 21.41 5.59Q22 6.18 22 7V17Q22 17.82 21.41 18.41Q20.83 19 20 19ZM9 16H15Q15.43 16 15.71 15.71Q16 15.42 16 15Q16 14.57 15.71 14.29Q15.43 14 15 14H9Q8.58 14 8.29 14.29Q8 14.57 8 15Q8 15.42 8.29 15.71Q8.58 16 9 16ZM6 10Q6.43 10 6.71 9.71Q7 9.42 7 9Q7 8.57 6.71 8.29Q6.43 8 6 8Q5.58 8 5.29 8.29Q5 8.57 5 9Q5 9.42 5.29 9.71Q5.58 10 6 10ZM9 10Q9.43 10 9.71 9.71Q10 9.42 10 9Q10 8.57 9.71 8.29Q9.43 8 9 8Q8.58 8 8.29 8.29Q8 8.57 8 9Q8 9.42 8.29 9.71Q8.58 10 9 10ZM12 10Q12.43 10 12.71 9.71Q13 9.42 13 9Q13 8.57 12.71 8.29Q12.43 8 12 8Q11.58 8 11.29 8.29Q11 8.57 11 9Q11 9.42 11.29 9.71Q11.58 10 12 10ZM15 10Q15.43 10 15.71 9.71Q16 9.42 16 9Q16 8.57 15.71 8.29Q15.43 8 15 8Q14.58 8 14.29 8.29Q14 8.57 14 9Q14 9.42 14.29 9.71Q14.58 10 15 10ZM18 10Q18.43 10 18.71 9.71Q19 9.42 19 9Q19 8.57 18.71 8.29Q18.43 8 18 8Q17.57 8 17.29 8.29Q17 8.57 17 9Q17 9.42 17.29 9.71Q17.57 10 18 10ZM6 13Q6.43 13 6.71 12.71Q7 12.42 7 12Q7 11.57 6.71 11.29Q6.43 11 6 11Q5.58 11 5.29 11.29Q5 11.57 5 12Q5 12.42 5.29 12.71Q5.58 13 6 13ZM9 13Q9.43 13 9.71 12.71Q10 12.42 10 12Q10 11.57 9.71 11.29Q9.43 11 9 11Q8.58 11 8.29 11.29Q8 11.57 8 12Q8 12.42 8.29 12.71Q8.58 13 9 13ZM12 13Q12.43 13 12.71 12.71Q13 12.42 13 12Q13 11.57 12.71 11.29Q12.43 11 12 11Q11.58 11 11.29 11.29Q11 11.57 11 12Q11 12.42 11.29 12.71Q11.58 13 12 13ZM15 13Q15.43 13 15.71 12.71Q16 12.42 16 12Q16 11.57 15.71 11.29Q15.43 11 15 11Q14.58 11 14.29 11.29Q14 11.57 14 12Q14 12.42 14.29 12.71Q14.58 13 15 13ZM18 13Q18.43 13 18.71 12.71Q19 12.42 19 12Q19 11.57 18.71 11.29Q18.43 11 18 11Q17.57 11 17.29 11.29Q17 11.57 17 12Q17 12.42 17.29 12.71Q17.57 13 18 13Z" /></vector>
<!-- ic_label.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M4 20Q3.18 20 2.59 19.41Q2 18.82 2 18V6Q2 5.18 2.59 4.59Q3.18 4 4 4H15Q15.48 4 15.9 4.21Q16.32 4.42 16.6 4.8L21.1 10.8Q21.5 11.32 21.5 12Q21.5 12.67 21.1 13.2L16.6 19.2Q16.32 19.57 15.9 19.79Q15.48 20 15 20ZM4 18H15Q15 18 15 18Q15 18 15 18L19.5 12Q19.5 12 19.5 12Q19.5 12 19.5 12L15 6Q15 6 15 6Q15 6 15 6H4Q4 6 4 6Q4 6 4 6V18Q4 18 4 18Q4 18 4 18ZM11.75 12Q11.75 12 11.75 12Q11.75 12 11.75 12Q11.75 12 11.75 12Q11.75 12 11.75 12Q11.75 12 11.75 12Q11.75 12 11.75 12Q11.75 12 11.75 12Q11.75 12 11.75 12Q11.75 12 11.75 12Q11.75 12 11.75 12Z" /></vector>
<!-- ic_label_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M4 20Q3.18 20 2.59 19.41Q2 18.82 2 18V6Q2 5.18 2.59 4.59Q3.18 4 4 4H15Q15.48 4 15.9 4.21Q16.32 4.42 16.6 4.8L21.1 10.8Q21.5 11.32 21.5 12Q21.5 12.67 21.1 13.2L16.6 19.2Q16.32 19.57 15.9 19.79Q15.48 20 15 20Z" /></vector>
<!-- ic_landscape_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M2.2 16.4 6.2 11.07Q6.35 10.88 6.56 10.77Q6.78 10.67 7 10.67Q7.23 10.67 7.44 10.77Q7.65 10.88 7.8 11.07L11.2 15.6Q11.35 15.8 11.55 15.9Q11.75 16 12 16Q12.62 16 12.9 15.44Q13.18 14.88 12.8 14.38L10.7 11.6Q10.5 11.32 10.5 11Q10.5 10.67 10.7 10.4L13.2 7.07Q13.35 6.88 13.56 6.78Q13.78 6.68 14 6.68Q14.23 6.68 14.44 6.78Q14.65 6.88 14.8 7.07L21.8 16.4Q22.18 16.9 21.9 17.45Q21.62 18 21 18H3Q2.38 18 2.1 17.45Q1.83 16.9 2.2 16.4Z" /></vector>
<!-- ic_launcher_background.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" xmlns:aapt="http://schemas.android.com/aapt" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108"><path android:pathData="M0,0h108v108h-108z"><aapt:attr name="android:fillColor"><gradient android:type="linear" android:startX="54" android:startY="18" android:endX="54" android:endY="90"><item android:offset="0" android:color="#FF14405E" /><item android:offset="0.42" android:color="#FF5E6F8C" /><item android:offset="0.66" android:color="#FFF0906A" /><item android:offset="0.86" android:color="#FFFFC062" /><item android:offset="1" android:color="#FFFFC062" /></gradient></aapt:attr></path></vector>
<!-- ic_launcher_foreground.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" xmlns:aapt="http://schemas.android.com/aapt" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108"><path android:pathData="M34.56,50.40a19.44,19.44 0 1,0 38.88,0a19.44,19.44 0 1,0 -38.88,0Z"><aapt:attr name="android:fillColor"><gradient android:type="linear" android:startX="54.0" android:startY="30.96" android:endX="54.0" android:endY="69.84"><item android:offset="0" android:color="#FFFFFBEF" /><item android:offset="1" android:color="#FFFFD48A" /></gradient></aapt:attr></path><path android:pathData="M0.00,108.00L0.00,91.44L15.12,78.48L30.96,62.64L37.44,68.40L56.88,46.80L77.04,68.40L82.80,63.36L92.88,72.72L108.00,85.68L108.00,108.00Z"><aapt:attr name="android:fillColor"><gradient android:type="linear" android:startX="15" android:startY="46" android:endX="93" android:endY="93"><item android:offset="0" android:color="#FF17384B" /><item android:offset="1" android:color="#FF0A1C27" /></gradient></aapt:attr></path><path android:fillColor="#FFFFF6E4" android:pathData="M56.88,46.80L68.76,59.54L63.72,63.72L59.76,59.40L55.80,65.52L51.12,60.12L46.22,62.50L44.06,61.06Z" /></vector>
<!-- ic_launcher_monochrome.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108"><path android:fillColor="#FFFFFFFF" android:pathData="M73.44,50.4L73.37,52.09L73.14,53.78L72.78,55.43L72.27,57.05L71.62,58.62L71.27,59.29L58.34,45.44Q58.28,45.37 58.22,45.31Q57.6,44.76 56.77,44.8Q55.95,44.85 55.39,45.46L39.41,63.22L39.11,62.9L38.08,61.55L37.16,60.12L36.38,58.62L35.73,57.05L35.22,55.43L34.86,53.78L34.63,52.09L34.56,50.4L34.63,48.71L34.86,47.02L35.22,45.37L35.73,43.75L36.38,42.18L37.16,40.68L38.08,39.25L39.11,37.9L40.25,36.65L41.5,35.51L42.85,34.48L44.28,33.56L45.78,32.78L47.35,32.13L48.97,31.62L50.62,31.26L52.31,31.03L54,30.96L55.69,31.03L57.38,31.26L59.03,31.62L60.65,32.13L62.22,32.78L63.72,33.56L65.15,34.48L66.5,35.51L67.75,36.65L68.89,37.9L69.92,39.25L70.84,40.68L71.62,42.18L72.27,43.75L72.78,45.37L73.14,47.02L73.37,48.71Z" /><path android:fillColor="#FFFFFFFF" android:pathData="M0,108L0,91.44L15.12,78.48L30.96,62.64L37.44,68.4L56.88,46.8L77.04,68.4L82.8,63.36L92.88,72.72L108,85.68L108,108ZM56.88,46.8L44.06,61.06L46.22,62.5L51.12,60.12L55.8,65.52L59.76,59.4L63.72,63.72L68.76,59.54L56.88,46.8Z" /></vector>
<!-- ic_light_mode_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12 17Q9.93 17 8.46 15.54Q7 14.07 7 12Q7 9.92 8.46 8.46Q9.93 7 12 7Q14.08 7 15.54 8.46Q17 9.92 17 12Q17 14.07 15.54 15.54Q14.08 17 12 17ZM2 13Q1.58 13 1.29 12.71Q1 12.42 1 12Q1 11.57 1.29 11.29Q1.58 11 2 11H4Q4.42 11 4.71 11.29Q5 11.57 5 12Q5 12.42 4.71 12.71Q4.42 13 4 13ZM20 13Q19.58 13 19.29 12.71Q19 12.42 19 12Q19 11.57 19.29 11.29Q19.58 11 20 11H22Q22.43 11 22.71 11.29Q23 11.57 23 12Q23 12.42 22.71 12.71Q22.43 13 22 13ZM11 4V2Q11 1.57 11.29 1.29Q11.58 1 12 1Q12.43 1 12.71 1.29Q13 1.57 13 2V4Q13 4.42 12.71 4.71Q12.43 5 12 5Q11.58 5 11.29 4.71Q11 4.42 11 4ZM11 22V20Q11 19.57 11.29 19.29Q11.58 19 12 19Q12.43 19 12.71 19.29Q13 19.57 13 20V22Q13 22.43 12.71 22.71Q12.43 23 12 23Q11.58 23 11.29 22.71Q11 22.43 11 22ZM5.65 7.05 4.58 6Q4.28 5.72 4.29 5.3Q4.3 4.88 4.58 4.57Q4.88 4.27 5.3 4.27Q5.73 4.27 6 4.57L7.05 5.65Q7.33 5.95 7.33 6.35Q7.33 6.75 7.05 7.05Q6.78 7.35 6.36 7.34Q5.95 7.32 5.65 7.05ZM18 19.43 16.95 18.35Q16.68 18.05 16.68 17.64Q16.68 17.23 16.95 16.95Q17.23 16.65 17.64 16.66Q18.05 16.68 18.35 16.95L19.43 18Q19.73 18.27 19.71 18.7Q19.7 19.12 19.43 19.43Q19.12 19.73 18.7 19.73Q18.28 19.73 18 19.43ZM16.95 7.05Q16.65 6.77 16.66 6.36Q16.68 5.95 16.95 5.65L18 4.57Q18.28 4.27 18.7 4.29Q19.12 4.3 19.43 4.57Q19.73 4.88 19.73 5.3Q19.73 5.72 19.43 6L18.35 7.05Q18.05 7.32 17.65 7.32Q17.25 7.32 16.95 7.05ZM4.58 19.43Q4.28 19.12 4.28 18.7Q4.28 18.27 4.58 18L5.65 16.95Q5.95 16.68 6.36 16.68Q6.78 16.68 7.05 16.95Q7.35 17.23 7.34 17.64Q7.33 18.05 7.05 18.35L6 19.43Q5.73 19.73 5.3 19.71Q4.88 19.7 4.58 19.43Z" /></vector>
<!-- ic_lightbulb.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M10 20H14Q14 20.82 13.41 21.41Q12.83 22 12 22Q11.18 22 10.59 21.41Q10 20.82 10 20ZM9 19Q8.58 19 8.29 18.71Q8 18.43 8 18Q8 17.57 8.29 17.29Q8.58 17 9 17H15Q15.43 17 15.71 17.29Q16 17.57 16 18Q16 18.43 15.71 18.71Q15.43 19 15 19ZM8.25 16Q6.53 14.97 5.51 13.25Q4.5 11.52 4.5 9.5Q4.5 6.38 6.69 4.19Q8.88 2 12 2Q15.12 2 17.31 4.19Q19.5 6.38 19.5 9.5Q19.5 11.52 18.49 13.25Q17.48 14.97 15.75 16ZM8.85 14H15.15Q16.28 13.2 16.89 12.02Q17.5 10.85 17.5 9.5Q17.5 7.2 15.9 5.6Q14.3 4 12 4Q9.7 4 8.1 5.6Q6.5 7.2 6.5 9.5Q6.5 10.85 7.11 12.02Q7.73 13.2 8.85 14ZM12 14Q12 14 12 14Q12 14 12 14Q12 14 12 14Q12 14 12 14Q12 14 12 14Q12 14 12 14Q12 14 12 14Q12 14 12 14Z" /></vector>
<!-- ic_lightbulb_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M10 20H14Q14 20.82 13.41 21.41Q12.83 22 12 22Q11.18 22 10.59 21.41Q10 20.82 10 20ZM9 19Q8.58 19 8.29 18.71Q8 18.43 8 18Q8 17.57 8.29 17.29Q8.58 17 9 17H15Q15.43 17 15.71 17.29Q16 17.57 16 18Q16 18.43 15.71 18.71Q15.43 19 15 19ZM8.25 16Q6.53 14.97 5.51 13.25Q4.5 11.52 4.5 9.5Q4.5 6.38 6.69 4.19Q8.88 2 12 2Q15.12 2 17.31 4.19Q19.5 6.38 19.5 9.5Q19.5 11.52 18.49 13.25Q17.48 14.97 15.75 16Z" /></vector>
<!-- ic_lock_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M6 22Q5.18 22 4.59 21.41Q4 20.82 4 20V10Q4 9.17 4.59 8.59Q5.18 8 6 8H7V6Q7 3.92 8.46 2.46Q9.93 1 12 1Q14.08 1 15.54 2.46Q17 3.92 17 6V8H18Q18.82 8 19.41 8.59Q20 9.17 20 10V20Q20 20.82 19.41 21.41Q18.82 22 18 22ZM14 15Q14 14.17 13.41 13.59Q12.83 13 12 13Q11.18 13 10.59 13.59Q10 14.17 10 15Q10 15.82 10.59 16.41Q11.18 17 12 17Q12.83 17 13.41 16.41Q14 15.82 14 15ZM9 8H15V6Q15 4.75 14.12 3.88Q13.25 3 12 3Q10.75 3 9.88 3.88Q9 4.75 9 6Z" /></vector>
<!-- ic_menu_book.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M6.5 16Q7.68 16 8.79 16.26Q9.9 16.52 11 17.05V7.2Q9.98 6.6 8.83 6.3Q7.68 6 6.5 6Q5.6 6 4.71 6.17Q3.83 6.35 3 6.7Q3 6.7 3 6.7Q3 6.7 3 6.7V16.6Q3 16.6 3 16.6Q3 16.6 3 16.6Q3.88 16.3 4.74 16.15Q5.6 16 6.5 16ZM13 17.05Q14.1 16.52 15.21 16.26Q16.32 16 17.5 16Q18.4 16 19.26 16.15Q20.12 16.3 21 16.6Q21 16.6 21 16.6Q21 16.6 21 16.6V6.7Q21 6.7 21 6.7Q21 6.7 21 6.7Q20.18 6.35 19.29 6.17Q18.4 6 17.5 6Q16.32 6 15.18 6.3Q14.03 6.6 13 7.2ZM10.75 19.15Q9.78 18.57 8.7 18.29Q7.62 18 6.5 18Q5.45 18 4.44 18.27Q3.43 18.55 2.5 19.05Q1.98 19.32 1.49 19.02Q1 18.73 1 18.15V6.1Q1 5.82 1.14 5.57Q1.28 5.32 1.55 5.2Q2.7 4.6 3.95 4.3Q5.2 4 6.5 4Q7.95 4 9.34 4.38Q10.73 4.75 12 5.5Q13.28 4.75 14.66 4.38Q16.05 4 17.5 4Q18.8 4 20.05 4.3Q21.3 4.6 22.45 5.2Q22.73 5.32 22.86 5.57Q23 5.82 23 6.1V18.15Q23 18.73 22.51 19.02Q22.03 19.32 21.5 19.05Q20.58 18.55 19.56 18.27Q18.55 18 17.5 18Q16.38 18 15.3 18.29Q14.23 18.57 13.25 19.15Q12.98 19.3 12.66 19.39Q12.35 19.48 12 19.48Q11.65 19.48 11.34 19.39Q11.03 19.3 10.75 19.15ZM7 11.65Q7 11.65 7 11.65Q7 11.65 7 11.65Q7 11.65 7 11.65Q7 11.65 7 11.65Q7 11.65 7 11.65Q7 11.65 7 11.65Q7 11.65 7 11.65Q7 11.65 7 11.65Q7 11.65 7 11.65Q7 11.65 7 11.65Q7 11.65 7 11.65Q7 11.65 7 11.65ZM14 8.77Q14 8.55 14.16 8.31Q14.33 8.07 14.53 8Q15.25 7.75 15.97 7.62Q16.7 7.5 17.5 7.5Q18 7.5 18.49 7.56Q18.98 7.62 19.45 7.72Q19.68 7.77 19.84 7.97Q20 8.17 20 8.42Q20 8.85 19.73 9.05Q19.45 9.25 19.03 9.15Q18.68 9.07 18.29 9.04Q17.9 9 17.5 9Q16.85 9 16.23 9.12Q15.6 9.25 15.03 9.45Q14.58 9.62 14.29 9.43Q14 9.22 14 8.77ZM14 14.27Q14 14.05 14.16 13.81Q14.33 13.57 14.53 13.5Q15.25 13.25 15.97 13.12Q16.7 13 17.5 13Q18 13 18.49 13.06Q18.98 13.12 19.45 13.22Q19.68 13.27 19.84 13.47Q20 13.67 20 13.92Q20 14.35 19.73 14.55Q19.45 14.75 19.03 14.65Q18.68 14.57 18.29 14.54Q17.9 14.5 17.5 14.5Q16.85 14.5 16.23 14.61Q15.6 14.72 15.03 14.92Q14.58 15.1 14.29 14.91Q14 14.72 14 14.27ZM14 11.52Q14 11.3 14.16 11.06Q14.33 10.82 14.53 10.75Q15.25 10.5 15.97 10.38Q16.7 10.25 17.5 10.25Q18 10.25 18.49 10.31Q18.98 10.38 19.45 10.47Q19.68 10.52 19.84 10.72Q20 10.92 20 11.17Q20 11.6 19.73 11.8Q19.45 12 19.03 11.9Q18.68 11.82 18.29 11.79Q17.9 11.75 17.5 11.75Q16.85 11.75 16.23 11.88Q15.6 12 15.03 12.2Q14.58 12.38 14.29 12.18Q14 11.97 14 11.52Z" /></vector>
<!-- ic_mobile_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M7 23Q6.18 23 5.59 22.41Q5 21.82 5 21V3Q5 2.17 5.59 1.59Q6.18 1 7 1H17Q17.82 1 18.41 1.59Q19 2.17 19 3V6.1Q19.45 6.27 19.73 6.65Q20 7.02 20 7.5V9.5Q20 9.97 19.73 10.35Q19.45 10.72 19 10.9V21Q19 21.82 18.41 22.41Q17.82 23 17 23ZM12 6Q12.43 6 12.71 5.71Q13 5.43 13 5Q13 4.57 12.71 4.29Q12.43 4 12 4Q11.58 4 11.29 4.29Q11 4.57 11 5Q11 5.43 11.29 5.71Q11.58 6 12 6Z" /></vector>
<!-- ic_mobile_vibrate.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M8 21Q7.18 21 6.59 20.41Q6 19.82 6 19V5Q6 4.17 6.59 3.59Q7.18 3 8 3H16Q16.82 3 17.41 3.59Q18 4.17 18 5V19Q18 19.82 17.41 20.41Q16.82 21 16 21ZM16 19V5Q16 5 16 5Q16 5 16 5H8Q8 5 8 5Q8 5 8 5V19Q8 19 8 19Q8 19 8 19H16Q16 19 16 19Q16 19 16 19ZM12 8Q12.43 8 12.71 7.71Q13 7.43 13 7Q13 6.57 12.71 6.29Q12.43 6 12 6Q11.58 6 11.29 6.29Q11 6.57 11 7Q11 7.43 11.29 7.71Q11.58 8 12 8ZM0 14V10Q0 9.57 0.29 9.29Q0.58 9 1 9Q1.43 9 1.71 9.29Q2 9.57 2 10V14Q2 14.42 1.71 14.71Q1.43 15 1 15Q0.58 15 0.29 14.71Q0 14.42 0 14ZM3 16V8Q3 7.57 3.29 7.29Q3.58 7 4 7Q4.42 7 4.71 7.29Q5 7.57 5 8V16Q5 16.43 4.71 16.71Q4.42 17 4 17Q3.58 17 3.29 16.71Q3 16.43 3 16ZM22 14V10Q22 9.57 22.29 9.29Q22.58 9 23 9Q23.43 9 23.71 9.29Q24 9.57 24 10V14Q24 14.42 23.71 14.71Q23.43 15 23 15Q22.58 15 22.29 14.71Q22 14.42 22 14ZM19 16V8Q19 7.57 19.29 7.29Q19.58 7 20 7Q20.43 7 20.71 7.29Q21 7.57 21 8V16Q21 16.43 20.71 16.71Q20.43 17 20 17Q19.58 17 19.29 16.71Q19 16.43 19 16ZM8 19Q8 19 8 19Q8 19 8 19Q8 19 8 19Q8 19 8 19V5Q8 5 8 5Q8 5 8 5Q8 5 8 5Q8 5 8 5Z" /></vector>
<!-- ic_mobile_vibrate_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M8 21Q7.18 21 6.59 20.41Q6 19.82 6 19V5Q6 4.17 6.59 3.59Q7.18 3 8 3H16Q16.82 3 17.41 3.59Q18 4.17 18 5V19Q18 19.82 17.41 20.41Q16.82 21 16 21ZM12 8Q12.43 8 12.71 7.71Q13 7.43 13 7Q13 6.57 12.71 6.29Q12.43 6 12 6Q11.58 6 11.29 6.29Q11 6.57 11 7Q11 7.43 11.29 7.71Q11.58 8 12 8ZM0 14V10Q0 9.57 0.29 9.29Q0.58 9 1 9Q1.43 9 1.71 9.29Q2 9.57 2 10V14Q2 14.42 1.71 14.71Q1.43 15 1 15Q0.58 15 0.29 14.71Q0 14.42 0 14ZM3 16V8Q3 7.57 3.29 7.29Q3.58 7 4 7Q4.42 7 4.71 7.29Q5 7.57 5 8V16Q5 16.43 4.71 16.71Q4.42 17 4 17Q3.58 17 3.29 16.71Q3 16.43 3 16ZM22 14V10Q22 9.57 22.29 9.29Q22.58 9 23 9Q23.43 9 23.71 9.29Q24 9.57 24 10V14Q24 14.42 23.71 14.71Q23.43 15 23 15Q22.58 15 22.29 14.71Q22 14.42 22 14ZM19 16V8Q19 7.57 19.29 7.29Q19.58 7 20 7Q20.43 7 20.71 7.29Q21 7.57 21 8V16Q21 16.43 20.71 16.71Q20.43 17 20 17Q19.58 17 19.29 16.71Q19 16.43 19 16Z" /></vector>
<!-- ic_notifications_active_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M5 19Q4.58 19 4.29 18.71Q4 18.43 4 18Q4 17.57 4.29 17.29Q4.58 17 5 17H6V10Q6 7.93 7.25 6.31Q8.5 4.7 10.5 4.2V3.5Q10.5 2.88 10.94 2.44Q11.38 2 12 2Q12.62 2 13.06 2.44Q13.5 2.88 13.5 3.5V4.2Q15.5 4.7 16.75 6.31Q18 7.93 18 10V17H19Q19.43 17 19.71 17.29Q20 17.57 20 18Q20 18.43 19.71 18.71Q19.43 19 19 19ZM12 22Q11.18 22 10.59 21.41Q10 20.82 10 20H14Q14 20.82 13.41 21.41Q12.83 22 12 22ZM3 10Q2.58 10 2.29 9.68Q2 9.35 2.05 8.92Q2.25 7.05 3.1 5.44Q3.95 3.82 5.28 2.62Q5.6 2.35 6.01 2.37Q6.43 2.4 6.68 2.75Q6.93 3.1 6.88 3.5Q6.83 3.9 6.5 4.2Q5.53 5.12 4.9 6.35Q4.28 7.57 4.08 9Q4.03 9.42 3.73 9.71Q3.43 10 3 10ZM21 10Q20.58 10 20.28 9.71Q19.98 9.42 19.93 9Q19.73 7.57 19.1 6.35Q18.48 5.12 17.5 4.2Q17.18 3.9 17.12 3.5Q17.07 3.1 17.32 2.75Q17.57 2.4 17.99 2.37Q18.4 2.35 18.73 2.62Q20.05 3.82 20.9 5.44Q21.75 7.05 21.95 8.92Q22 9.35 21.71 9.68Q21.43 10 21 10Z" /></vector>
<!-- ic_payments_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M3 20Q2.18 20 1.59 19.41Q1 18.82 1 18V8Q1 7.57 1.29 7.29Q1.58 7 2 7Q2.43 7 2.71 7.29Q3 7.57 3 8V18Q3 18 3 18Q3 18 3 18H19Q19.43 18 19.71 18.29Q20 18.57 20 19Q20 19.43 19.71 19.71Q19.43 20 19 20ZM7 16Q6.18 16 5.59 15.41Q5 14.82 5 14V6Q5 5.18 5.59 4.59Q6.18 4 7 4H21Q21.83 4 22.41 4.59Q23 5.18 23 6V14Q23 14.82 22.41 15.41Q21.83 16 21 16ZM9 14Q9 13.17 8.41 12.59Q7.83 12 7 12V14Q7 14 7 14Q7 14 7 14ZM19 14H21Q21 14 21 14Q21 14 21 14V12Q20.18 12 19.59 12.59Q19 13.17 19 14ZM14 13Q15.25 13 16.12 12.12Q17 11.25 17 10Q17 8.75 16.12 7.88Q15.25 7 14 7Q12.75 7 11.88 7.88Q11 8.75 11 10Q11 11.25 11.88 12.12Q12.75 13 14 13ZM7 8Q7.83 8 8.41 7.41Q9 6.82 9 6H7Q7 6 7 6Q7 6 7 6ZM21 8V6Q21 6 21 6Q21 6 21 6H19Q19 6.82 19.59 7.41Q20.18 8 21 8Z" /></vector>
<!-- ic_person.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12 12Q10.35 12 9.18 10.82Q8 9.65 8 8Q8 6.35 9.18 5.17Q10.35 4 12 4Q13.65 4 14.82 5.17Q16 6.35 16 8Q16 9.65 14.82 10.82Q13.65 12 12 12ZM4 18V17.2Q4 16.35 4.44 15.64Q4.88 14.92 5.6 14.55Q7.15 13.77 8.75 13.39Q10.35 13 12 13Q13.65 13 15.25 13.39Q16.85 13.77 18.4 14.55Q19.12 14.92 19.56 15.64Q20 16.35 20 17.2V18Q20 18.82 19.41 19.41Q18.82 20 18 20H6Q5.18 20 4.59 19.41Q4 18.82 4 18ZM6 18H18V17.2Q18 16.93 17.86 16.7Q17.73 16.48 17.5 16.35Q16.15 15.67 14.78 15.34Q13.4 15 12 15Q10.6 15 9.23 15.34Q7.85 15.67 6.5 16.35Q6.28 16.48 6.14 16.7Q6 16.93 6 17.2ZM12 10Q12.83 10 13.41 9.41Q14 8.82 14 8Q14 7.18 13.41 6.59Q12.83 6 12 6Q11.18 6 10.59 6.59Q10 7.18 10 8Q10 8.82 10.59 9.41Q11.18 10 12 10ZM12 8Q12 8 12 8Q12 8 12 8Q12 8 12 8Q12 8 12 8Q12 8 12 8Q12 8 12 8Q12 8 12 8Q12 8 12 8ZM12 18Q12 18 12 18Q12 18 12 18Q12 18 12 18Q12 18 12 18Q12 18 12 18Q12 18 12 18Q12 18 12 18Q12 18 12 18Z" /></vector>
<!-- ic_photo_camera.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12 17.5Q13.88 17.5 15.19 16.19Q16.5 14.88 16.5 13Q16.5 11.12 15.19 9.81Q13.88 8.5 12 8.5Q10.12 8.5 8.81 9.81Q7.5 11.12 7.5 13Q7.5 14.88 8.81 16.19Q10.12 17.5 12 17.5ZM12 15.5Q10.95 15.5 10.23 14.77Q9.5 14.05 9.5 13Q9.5 11.95 10.23 11.22Q10.95 10.5 12 10.5Q13.05 10.5 13.78 11.22Q14.5 11.95 14.5 13Q14.5 14.05 13.78 14.77Q13.05 15.5 12 15.5ZM4 21Q3.18 21 2.59 20.41Q2 19.82 2 19V7Q2 6.18 2.59 5.59Q3.18 5 4 5H7.15L8.4 3.65Q8.68 3.35 9.06 3.17Q9.45 3 9.88 3H14.12Q14.55 3 14.94 3.17Q15.33 3.35 15.6 3.65L16.85 5H20Q20.83 5 21.41 5.59Q22 6.18 22 7V19Q22 19.82 21.41 20.41Q20.83 21 20 21ZM4 19H20Q20 19 20 19Q20 19 20 19V7Q20 7 20 7Q20 7 20 7H15.95L14.12 5H9.88L8.05 7H4Q4 7 4 7Q4 7 4 7V19Q4 19 4 19Q4 19 4 19ZM12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Z" /></vector>
<!-- ic_photo_camera_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12 17.5Q13.88 17.5 15.19 16.19Q16.5 14.88 16.5 13Q16.5 11.12 15.19 9.81Q13.88 8.5 12 8.5Q10.12 8.5 8.81 9.81Q7.5 11.12 7.5 13Q7.5 14.88 8.81 16.19Q10.12 17.5 12 17.5ZM12 15.5Q10.95 15.5 10.23 14.77Q9.5 14.05 9.5 13Q9.5 11.95 10.23 11.22Q10.95 10.5 12 10.5Q13.05 10.5 13.78 11.22Q14.5 11.95 14.5 13Q14.5 14.05 13.78 14.77Q13.05 15.5 12 15.5ZM4 21Q3.18 21 2.59 20.41Q2 19.82 2 19V7Q2 6.18 2.59 5.59Q3.18 5 4 5H7.15L8.4 3.65Q8.68 3.35 9.06 3.17Q9.45 3 9.88 3H14.12Q14.55 3 14.94 3.17Q15.33 3.35 15.6 3.65L16.85 5H20Q20.83 5 21.41 5.59Q22 6.18 22 7V19Q22 19.82 21.41 20.41Q20.83 21 20 21Z" /></vector>
<!-- ic_place_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M10.68 20.82Q9.05 19.32 7.8 17.9Q6.55 16.48 5.71 15.14Q4.88 13.8 4.44 12.56Q4 11.32 4 10.2Q4 6.45 6.41 4.22Q8.83 2 12 2Q15.18 2 17.59 4.22Q20 6.45 20 10.2Q20 11.32 19.56 12.56Q19.12 13.8 18.29 15.14Q17.45 16.48 16.2 17.9Q14.95 19.32 13.33 20.82Q13.05 21.07 12.7 21.2Q12.35 21.32 12 21.32Q11.65 21.32 11.3 21.2Q10.95 21.07 10.68 20.82ZM12 12Q12.83 12 13.41 11.41Q14 10.82 14 10Q14 9.17 13.41 8.59Q12.83 8 12 8Q11.18 8 10.59 8.59Q10 9.17 10 10Q10 10.82 10.59 11.41Q11.18 12 12 12Z" /></vector>
<!-- ic_play_arrow_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M8 17.18V6.82Q8 6.4 8.3 6.11Q8.6 5.82 9 5.82Q9.12 5.82 9.26 5.86Q9.4 5.9 9.53 5.97L17.68 11.15Q17.9 11.3 18.01 11.52Q18.12 11.75 18.12 12Q18.12 12.25 18.01 12.47Q17.9 12.7 17.68 12.85L9.53 18.02Q9.4 18.1 9.26 18.14Q9.12 18.18 9 18.18Q8.6 18.18 8.3 17.89Q8 17.6 8 17.18Z" /></vector>
<!-- ic_public_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12 22Q9.93 22 8.1 21.21Q6.28 20.43 4.93 19.08Q3.58 17.73 2.79 15.9Q2 14.07 2 12Q2 9.92 2.79 8.1Q3.58 6.27 4.93 4.92Q6.28 3.57 8.1 2.79Q9.93 2 12 2Q14.08 2 15.9 2.79Q17.73 3.57 19.08 4.92Q20.43 6.27 21.21 8.1Q22 9.92 22 12Q22 14.07 21.21 15.9Q20.43 17.73 19.08 19.08Q17.73 20.43 15.9 21.21Q14.08 22 12 22ZM11 19.95V18Q10.18 18 9.59 17.41Q9 16.82 9 16V15L4.2 10.2Q4.12 10.65 4.06 11.1Q4 11.55 4 12Q4 15.03 5.99 17.3Q7.98 19.57 11 19.95ZM17.9 17.4Q18.93 16.27 19.46 14.89Q20 13.5 20 12Q20 9.55 18.64 7.52Q17.28 5.5 15 4.6V5Q15 5.82 14.41 6.41Q13.83 7 13 7H11V9Q11 9.42 10.71 9.71Q10.43 10 10 10H8V12H14Q14.43 12 14.71 12.29Q15 12.57 15 13V16H16Q16.65 16 17.18 16.39Q17.7 16.77 17.9 17.4Z" /></vector>
<!-- ic_quiz.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M14 15Q14.43 15 14.74 14.69Q15.05 14.38 15.05 13.95Q15.05 13.52 14.74 13.21Q14.43 12.9 14 12.9Q13.58 12.9 13.26 13.21Q12.95 13.52 12.95 13.95Q12.95 14.38 13.26 14.69Q13.58 15 14 15ZM14 11.8Q14.28 11.8 14.51 11.6Q14.75 11.4 14.8 11.07Q14.85 10.77 15.01 10.52Q15.18 10.27 15.6 9.85Q16.35 9.1 16.6 8.64Q16.85 8.17 16.85 7.55Q16.85 6.43 16.06 5.71Q15.28 5 14 5Q13.18 5 12.5 5.38Q11.83 5.75 11.43 6.45Q11.28 6.7 11.4 6.97Q11.53 7.25 11.83 7.38Q12.1 7.5 12.36 7.4Q12.62 7.3 12.8 7.05Q13.03 6.72 13.32 6.56Q13.62 6.4 14 6.4Q14.6 6.4 14.98 6.74Q15.35 7.07 15.35 7.65Q15.35 8 15.15 8.31Q14.95 8.62 14.45 9.1Q13.73 9.72 13.53 10.06Q13.33 10.4 13.28 11.05Q13.25 11.35 13.46 11.57Q13.68 11.8 14 11.8ZM8 18Q7.18 18 6.59 17.41Q6 16.82 6 16V4Q6 3.17 6.59 2.59Q7.18 2 8 2H20Q20.83 2 21.41 2.59Q22 3.17 22 4V16Q22 16.82 21.41 17.41Q20.83 18 20 18ZM8 16H20Q20 16 20 16Q20 16 20 16V4Q20 4 20 4Q20 4 20 4H8Q8 4 8 4Q8 4 8 4V16Q8 16 8 16Q8 16 8 16ZM4 22Q3.18 22 2.59 21.41Q2 20.82 2 20V7Q2 6.57 2.29 6.29Q2.58 6 3 6Q3.43 6 3.71 6.29Q4 6.57 4 7V20Q4 20 4 20Q4 20 4 20H17Q17.43 20 17.71 20.29Q18 20.57 18 21Q18 21.43 17.71 21.71Q17.43 22 17 22ZM8 4Q8 4 8 4Q8 4 8 4V16Q8 16 8 16Q8 16 8 16Q8 16 8 16Q8 16 8 16V4Q8 4 8 4Q8 4 8 4Z" /></vector>
<!-- ic_quiz_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M14 15Q14.43 15 14.74 14.69Q15.05 14.38 15.05 13.95Q15.05 13.52 14.74 13.21Q14.43 12.9 14 12.9Q13.58 12.9 13.26 13.21Q12.95 13.52 12.95 13.95Q12.95 14.38 13.26 14.69Q13.58 15 14 15ZM14 11.8Q14.28 11.8 14.51 11.6Q14.75 11.4 14.8 11.07Q14.85 10.77 15.01 10.52Q15.18 10.27 15.6 9.85Q16.35 9.1 16.6 8.64Q16.85 8.17 16.85 7.55Q16.85 6.43 16.06 5.71Q15.28 5 14 5Q13.18 5 12.5 5.38Q11.83 5.75 11.43 6.45Q11.28 6.7 11.4 6.97Q11.53 7.25 11.83 7.38Q12.1 7.5 12.36 7.4Q12.62 7.3 12.8 7.05Q13.03 6.72 13.32 6.56Q13.62 6.4 14 6.4Q14.6 6.4 14.98 6.74Q15.35 7.07 15.35 7.65Q15.35 8 15.15 8.31Q14.95 8.62 14.45 9.1Q13.73 9.72 13.53 10.06Q13.33 10.4 13.28 11.05Q13.25 11.35 13.46 11.57Q13.68 11.8 14 11.8ZM8 18Q7.18 18 6.59 17.41Q6 16.82 6 16V4Q6 3.17 6.59 2.59Q7.18 2 8 2H20Q20.83 2 21.41 2.59Q22 3.17 22 4V16Q22 16.82 21.41 17.41Q20.83 18 20 18ZM4 22Q3.18 22 2.59 21.41Q2 20.82 2 20V7Q2 6.57 2.29 6.29Q2.58 6 3 6Q3.43 6 3.71 6.29Q4 6.57 4 7V20Q4 20 4 20Q4 20 4 20H17Q17.43 20 17.71 20.29Q18 20.57 18 21Q18 21.43 17.71 21.71Q17.43 22 17 22Z" /></vector>
<!-- ic_radio_button_unchecked.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12 22Q9.93 22 8.1 21.21Q6.28 20.43 4.93 19.08Q3.58 17.73 2.79 15.9Q2 14.07 2 12Q2 9.92 2.79 8.1Q3.58 6.27 4.93 4.92Q6.28 3.57 8.1 2.79Q9.93 2 12 2Q14.08 2 15.9 2.79Q17.73 3.57 19.08 4.92Q20.43 6.27 21.21 8.1Q22 9.92 22 12Q22 14.07 21.21 15.9Q20.43 17.73 19.08 19.08Q17.73 20.43 15.9 21.21Q14.08 22 12 22ZM12 20Q15.35 20 17.68 17.68Q20 15.35 20 12Q20 8.65 17.68 6.32Q15.35 4 12 4Q8.65 4 6.33 6.32Q4 8.65 4 12Q4 15.35 6.33 17.68Q8.65 20 12 20Z" /></vector>
<!-- ic_refresh.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M12 20Q8.65 20 6.33 17.68Q4 15.35 4 12Q4 8.65 6.33 6.32Q8.65 4 12 4Q13.73 4 15.3 4.71Q16.88 5.43 18 6.75V5Q18 4.57 18.29 4.29Q18.57 4 19 4Q19.43 4 19.71 4.29Q20 4.57 20 5V10Q20 10.42 19.71 10.71Q19.43 11 19 11H14Q13.58 11 13.29 10.71Q13 10.42 13 10Q13 9.57 13.29 9.29Q13.58 9 14 9H17.2Q16.4 7.6 15.01 6.8Q13.62 6 12 6Q9.5 6 7.75 7.75Q6 9.5 6 12Q6 14.5 7.75 16.25Q9.5 18 12 18Q13.7 18 15.11 17.14Q16.53 16.27 17.3 14.82Q17.5 14.47 17.86 14.34Q18.23 14.2 18.6 14.32Q19 14.45 19.18 14.85Q19.35 15.25 19.15 15.6Q18.12 17.6 16.23 18.8Q14.33 20 12 20Z" /></vector>
<!-- ic_restart_alt.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M9.83 20.7Q7.25 19.98 5.62 17.86Q4 15.75 4 13Q4 11.57 4.47 10.29Q4.95 9 5.83 7.93Q6.1 7.62 6.5 7.61Q6.9 7.6 7.23 7.93Q7.5 8.2 7.51 8.6Q7.53 9 7.25 9.35Q6.65 10.12 6.33 11.05Q6 11.97 6 13Q6 15.03 7.19 16.61Q8.38 18.2 10.25 18.77Q10.58 18.88 10.79 19.15Q11 19.43 11 19.75Q11 20.25 10.65 20.54Q10.3 20.82 9.83 20.7ZM14.18 20.7Q13.7 20.82 13.35 20.52Q13 20.23 13 19.73Q13 19.43 13.21 19.15Q13.43 18.88 13.75 18.77Q15.62 18.18 16.81 16.6Q18 15.03 18 13Q18 10.5 16.25 8.75Q14.5 7 12 7H11.93L12.33 7.4Q12.6 7.68 12.6 8.1Q12.6 8.52 12.33 8.8Q12.05 9.07 11.62 9.07Q11.2 9.07 10.93 8.8L8.83 6.7Q8.68 6.55 8.61 6.38Q8.55 6.2 8.55 6Q8.55 5.8 8.61 5.62Q8.68 5.45 8.83 5.3L10.93 3.2Q11.2 2.92 11.62 2.92Q12.05 2.92 12.33 3.2Q12.6 3.47 12.6 3.9Q12.6 4.32 12.33 4.6L11.93 5H12Q15.35 5 17.68 7.32Q20 9.65 20 13Q20 15.72 18.38 17.85Q16.75 19.98 14.18 20.7Z" /></vector>
<!-- ic_search.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M9.5 16Q6.78 16 4.89 14.11Q3 12.22 3 9.5Q3 6.77 4.89 4.89Q6.78 3 9.5 3Q12.23 3 14.11 4.89Q16 6.77 16 9.5Q16 10.6 15.65 11.57Q15.3 12.55 14.7 13.3L20.3 18.9Q20.58 19.18 20.58 19.6Q20.58 20.02 20.3 20.3Q20.03 20.57 19.6 20.57Q19.18 20.57 18.9 20.3L13.3 14.7Q12.55 15.3 11.58 15.65Q10.6 16 9.5 16ZM9.5 14Q11.38 14 12.69 12.69Q14 11.38 14 9.5Q14 7.62 12.69 6.31Q11.38 5 9.5 5Q7.62 5 6.31 6.31Q5 7.62 5 9.5Q5 11.38 6.31 12.69Q7.62 14 9.5 14Z" /></vector>
<!-- ic_snooze.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M11.7 14.15 14.38 11.15Q14.4 11.12 14.5 10.8V10.4Q14.5 10.07 14.29 9.86Q14.08 9.65 13.75 9.65H10.25Q9.93 9.65 9.71 9.86Q9.5 10.07 9.5 10.4Q9.5 10.72 9.71 10.94Q9.93 11.15 10.25 11.15H12.35L9.62 14.2Q9.6 14.22 9.5 14.55V14.9Q9.5 15.22 9.71 15.44Q9.93 15.65 10.25 15.65H13.75Q14.08 15.65 14.29 15.44Q14.5 15.22 14.5 14.9Q14.5 14.57 14.29 14.36Q14.08 14.15 13.75 14.15ZM3 13Q3 11.12 3.71 9.49Q4.42 7.85 5.64 6.64Q6.85 5.43 8.49 4.71Q10.12 4 12 4Q13.88 4 15.51 4.71Q17.15 5.43 18.36 6.64Q19.58 7.85 20.29 9.49Q21 11.12 21 13Q21 14.88 20.29 16.51Q19.58 18.15 18.36 19.36Q17.15 20.57 15.51 21.29Q13.88 22 12 22Q10.12 22 8.49 21.29Q6.85 20.57 5.64 19.36Q4.42 18.15 3.71 16.51Q3 14.88 3 13ZM12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13ZM2.05 7.3Q1.78 7.02 1.78 6.6Q1.78 6.18 2.05 5.9L4.9 3.05Q5.18 2.77 5.6 2.77Q6.03 2.77 6.3 3.05Q6.58 3.32 6.58 3.75Q6.58 4.17 6.3 4.45L3.45 7.3Q3.18 7.57 2.75 7.57Q2.33 7.57 2.05 7.3ZM21.95 7.3Q21.68 7.57 21.25 7.57Q20.83 7.57 20.55 7.3L17.7 4.45Q17.43 4.17 17.43 3.75Q17.43 3.32 17.7 3.05Q17.98 2.77 18.4 2.77Q18.82 2.77 19.1 3.05L21.95 5.9Q22.23 6.18 22.23 6.6Q22.23 7.02 21.95 7.3ZM12 20Q14.93 20 16.96 17.96Q19 15.92 19 13Q19 10.07 16.96 8.04Q14.93 6 12 6Q9.08 6 7.04 8.04Q5 10.07 5 13Q5 15.92 7.04 17.96Q9.08 20 12 20Z" /></vector>
<!-- ic_speaker_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="@android:color/white" android:pathData="M17,2H7C5.9,2 5,2.9 5,4v16c0,1.1 0.9,2 2,2h10c1.1,0 2,-0.9 2,-2V4C19,2.9 18.1,2 17,2zM12,4c1.1,0 2,0.9 2,2s-0.9,2 -2,2 -2,-0.9 -2,-2 0.9,-2 2,-2zM12,20c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5zM12,12c-1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3 -1.34,-3 -3,-3z"/></vector>
<!-- ic_squat.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M8 4.4a2.7 2.7 0 1 1 5.400 0a2.7 2.7 0 1 1 -5.400 0z" /><path android:strokeColor="#FFFFFFFF" android:strokeWidth="2.3" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M9.800 9.100l-1.900 6 6.300 0.700 -0.700 5.300M9.500 10.500l6.700 -1.100" /></vector>
<!-- ic_stat_alarm.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M18.1,10.77L18.08,11.3L18.01,11.82L17.89,12.34L17.73,12.85L17.53,13.34L17.47,13.45L13.66,9.37Q13.63,9.33 13.59,9.3Q13.24,8.98 12.76,9Q12.28,9.03 11.97,9.38L7.26,14.6L7,14.26L6.72,13.81L6.47,13.34L6.27,12.85L6.11,12.34L5.99,11.82L5.92,11.3L5.9,10.77L5.92,10.23L5.99,9.71L6.11,9.19L6.27,8.68L6.47,8.19L6.72,7.72L7,7.27L7.33,6.84L7.69,6.45L8.08,6.09L8.5,5.77L8.95,5.48L9.42,5.24L9.91,5.03L10.42,4.87L10.94,4.76L11.47,4.69L12,4.66L12.53,4.69L13.06,4.76L13.58,4.87L14.09,5.03L14.58,5.24L15.05,5.48L15.5,5.77L15.92,6.09L16.31,6.45L16.67,6.84L17,7.27L17.28,7.72L17.53,8.19L17.73,8.68L17.89,9.19L18.01,9.71L18.08,10.23Z" /><path android:fillColor="#FFFFFFFF" android:pathData="M1.54,19.17L5.44,14.66L7.28,16.3L12.82,10.15L18.56,16.3L20.2,14.86L22.45,17.12L22.45,19.99L1.54,19.99Z" /></vector>
<!-- ic_stop_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M6 16V8Q6 7.18 6.59 6.59Q7.18 6 8 6H16Q16.82 6 17.41 6.59Q18 7.18 18 8V16Q18 16.82 17.41 17.41Q16.82 18 16 18H8Q7.18 18 6.59 17.41Q6 16.82 6 16Z" /></vector>
<!-- ic_timer.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M10 3Q9.58 3 9.29 2.71Q9 2.42 9 2Q9 1.57 9.29 1.29Q9.58 1 10 1H14Q14.43 1 14.71 1.29Q15 1.57 15 2Q15 2.42 14.71 2.71Q14.43 3 14 3ZM13 13V9Q13 8.57 12.71 8.29Q12.43 8 12 8Q11.58 8 11.29 8.29Q11 8.57 11 9V13Q11 13.42 11.29 13.71Q11.58 14 12 14Q12.43 14 12.71 13.71Q13 13.42 13 13ZM12 4Q13.55 4 14.98 4.5Q16.4 5 17.65 5.95L18.35 5.25Q18.62 4.97 19.05 4.97Q19.48 4.97 19.75 5.25Q20.03 5.52 20.03 5.95Q20.03 6.38 19.75 6.65L19.05 7.35Q20 8.6 20.5 10.02Q21 11.45 21 13Q21 14.85 20.29 16.49Q19.58 18.12 18.35 19.35Q17.12 20.57 15.49 21.29Q13.85 22 12 22Q10.15 22 8.51 21.29Q6.88 20.57 5.65 19.35Q4.42 18.12 3.71 16.49Q3 14.85 3 13Q3 11.15 3.71 9.51Q4.42 7.88 5.65 6.65Q6.88 5.43 8.51 4.71Q10.15 4 12 4ZM12 20Q14.9 20 16.95 17.95Q19 15.9 19 13Q19 10.1 16.95 8.05Q14.9 6 12 6Q9.1 6 7.05 8.05Q5 10.1 5 13Q5 15.9 7.05 17.95Q9.1 20 12 20ZM12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Q12 13 12 13Z" /></vector>
<!-- ic_tune.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M11 20V16Q11 15.57 11.29 15.29Q11.58 15 12 15Q12.43 15 12.71 15.29Q13 15.57 13 16V17H20Q20.43 17 20.71 17.29Q21 17.57 21 18Q21 18.43 20.71 18.71Q20.43 19 20 19H13V20Q13 20.43 12.71 20.71Q12.43 21 12 21Q11.58 21 11.29 20.71Q11 20.43 11 20ZM4 19Q3.58 19 3.29 18.71Q3 18.43 3 18Q3 17.57 3.29 17.29Q3.58 17 4 17H8Q8.43 17 8.71 17.29Q9 17.57 9 18Q9 18.43 8.71 18.71Q8.43 19 8 19ZM7 14V13H4Q3.58 13 3.29 12.71Q3 12.42 3 12Q3 11.57 3.29 11.29Q3.58 11 4 11H7V10Q7 9.57 7.29 9.29Q7.58 9 8 9Q8.43 9 8.71 9.29Q9 9.57 9 10V14Q9 14.42 8.71 14.71Q8.43 15 8 15Q7.58 15 7.29 14.71Q7 14.42 7 14ZM12 13Q11.58 13 11.29 12.71Q11 12.42 11 12Q11 11.57 11.29 11.29Q11.58 11 12 11H20Q20.43 11 20.71 11.29Q21 11.57 21 12Q21 12.42 20.71 12.71Q20.43 13 20 13ZM15 8V4Q15 3.57 15.29 3.29Q15.58 3 16 3Q16.43 3 16.71 3.29Q17 3.57 17 4V5H20Q20.43 5 20.71 5.29Q21 5.57 21 6Q21 6.43 20.71 6.71Q20.43 7 20 7H17V8Q17 8.42 16.71 8.71Q16.43 9 16 9Q15.58 9 15.29 8.71Q15 8.42 15 8ZM4 7Q3.58 7 3.29 6.71Q3 6.43 3 6Q3 5.57 3.29 5.29Q3.58 5 4 5H12Q12.43 5 12.71 5.29Q13 5.57 13 6Q13 6.43 12.71 6.71Q12.43 7 12 7Z" /></vector>
<!-- ic_volume_up_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M19 11.97Q19 9.9 17.9 8.19Q16.8 6.47 14.95 5.62Q14.58 5.45 14.4 5.09Q14.23 4.72 14.35 4.35Q14.5 3.95 14.89 3.77Q15.28 3.6 15.68 3.77Q18.1 4.85 19.55 7.06Q21 9.27 21 11.97Q21 14.67 19.55 16.89Q18.1 19.1 15.68 20.18Q15.28 20.35 14.89 20.18Q14.5 20 14.35 19.6Q14.23 19.23 14.4 18.86Q14.58 18.5 14.95 18.32Q16.8 17.48 17.9 15.76Q19 14.05 19 11.97ZM7 15H4Q3.58 15 3.29 14.71Q3 14.42 3 14V10Q3 9.57 3.29 9.29Q3.58 9 4 9H7L10.3 5.7Q10.78 5.22 11.39 5.49Q12 5.75 12 6.43V17.57Q12 18.25 11.39 18.51Q10.78 18.77 10.3 18.3ZM16.5 12Q16.5 13.05 16.02 13.99Q15.55 14.92 14.78 15.53Q14.53 15.67 14.26 15.54Q14 15.4 14 15.1V8.85Q14 8.55 14.26 8.41Q14.53 8.27 14.78 8.42Q15.55 9.05 16.02 10Q16.5 10.95 16.5 12Z" /></vector>
<!-- ic_wb_twilight.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M19.8 7.25Q20.08 7.52 20.08 7.95Q20.08 8.38 19.8 8.65L19.07 9.38Q18.78 9.67 18.36 9.67Q17.95 9.67 17.65 9.38Q17.35 9.07 17.36 8.66Q17.38 8.25 17.68 7.95L18.4 7.22Q18.7 6.95 19.11 6.96Q19.53 6.97 19.8 7.25ZM3 20Q2.58 20 2.29 19.71Q2 19.43 2 19Q2 18.57 2.29 18.29Q2.58 18 3 18H21Q21.43 18 21.71 18.29Q22 18.57 22 19Q22 19.43 21.71 19.71Q21.43 20 21 20ZM13 5V6Q13 6.43 12.71 6.71Q12.43 7 12 7Q11.58 7 11.29 6.71Q11 6.43 11 6V5Q11 4.57 11.29 4.29Q11.58 4 12 4Q12.43 4 12.71 4.29Q13 4.57 13 5ZM4.25 7.2Q4.53 6.93 4.95 6.93Q5.38 6.93 5.65 7.2L6.38 7.93Q6.68 8.22 6.68 8.64Q6.68 9.05 6.38 9.35Q6.08 9.62 5.65 9.62Q5.23 9.62 4.95 9.32L4.23 8.6Q3.95 8.3 3.96 7.89Q3.98 7.47 4.25 7.2ZM7.43 14H16.57Q16 12.65 14.78 11.82Q13.55 11 12 11Q10.45 11 9.23 11.82Q8 12.65 7.43 14ZM5 16Q5 13.07 7.04 11.04Q9.08 9 12 9Q14.93 9 16.96 11.04Q19 13.07 19 16ZM12 14Q12 14 12 14Q12 14 12 14Q12 14 12 14Q12 14 12 14Z" /></vector>
<!-- ic_wb_twilight_fill.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#FFFFFFFF" android:pathData="M19.8 7.25Q20.08 7.52 20.08 7.95Q20.08 8.38 19.8 8.65L19.07 9.38Q18.78 9.67 18.36 9.67Q17.95 9.67 17.65 9.38Q17.35 9.07 17.36 8.66Q17.38 8.25 17.68 7.95L18.4 7.22Q18.7 6.95 19.11 6.96Q19.53 6.97 19.8 7.25ZM3 20Q2.58 20 2.29 19.71Q2 19.43 2 19Q2 18.57 2.29 18.29Q2.58 18 3 18H21Q21.43 18 21.71 18.29Q22 18.57 22 19Q22 19.43 21.71 19.71Q21.43 20 21 20ZM13 5V6Q13 6.43 12.71 6.71Q12.43 7 12 7Q11.58 7 11.29 6.71Q11 6.43 11 6V5Q11 4.57 11.29 4.29Q11.58 4 12 4Q12.43 4 12.71 4.29Q13 4.57 13 5ZM4.25 7.2Q4.53 6.93 4.95 6.93Q5.38 6.93 5.65 7.2L6.38 7.93Q6.68 8.22 6.68 8.64Q6.68 9.05 6.38 9.35Q6.08 9.62 5.65 9.62Q5.23 9.62 4.95 9.32L4.23 8.6Q3.95 8.3 3.96 7.89Q3.98 7.47 4.25 7.2ZM5 16Q5 13.07 7.04 11.04Q9.08 9 12 9Q14.93 9 16.96 11.04Q19 13.07 19 16Z" /></vector>
<!-- splash_sun.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108"><path android:fillColor="#FFC062" android:pathData="M54,54m-17,0a17,17 0,1 1,34 0a17,17 0,1 1,-34 0" /></vector>
<!-- widget_bg.xml -->
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle"><solid android:color="#CC1A1A2E" /><corners android:radius="20dp" /></shape>
```

---

## `.github/workflows/alarm-apk.yml`

```yaml
name: Build Arise APK

on:
  push:
    branches:
      - main
      - 'ccr-**'
    paths:
      - 'alarm-app/**'
      - '.github/workflows/alarm-apk.yml'
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '17'

      - name: Set up Gradle
        uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: '8.5'
          cache-read-only: false

      - name: Build the APK
        working-directory: alarm-app
        run: |
          gradle assembleRelease --no-daemon
          mkdir -p out
          cp app/build/outputs/apk/release/app-release.apk out/Arise.apk
          ls -l out

      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: Arise-APK
          path: alarm-app/out/Arise.apk
          if-no-files-found: error
          retention-days: 30

      # Files cannot be downloaded from where this branch is worked on, but logs can be read.
      - name: Print the APK
        if: github.ref_name != 'main'
        working-directory: alarm-app/out
        run: |
          sha256sum Arise.apk
          echo "=====APK"
          base64 -w 6000 Arise.apk
          echo "=====DONE"

  # The version that was handed over last, 2.0.32, built once more from its own commit.
  last:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout
        uses: actions/checkout@v4
        with:
          ref: adfdc8e4a0ee135195f98a9abded14803e74108d

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '17'

      - name: Set up Gradle
        uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: '8.5'
          cache-read-only: false

      - name: Build the APK of last time
        working-directory: alarm-app
        run: |
          GITHUB_RUN_NUMBER=32 gradle assembleRelease --no-daemon
          mkdir -p out
          cp app/build/outputs/apk/release/app-release.apk out/last.apk
          sha256sum out/last.apk

      - name: Hand it to the phone
        uses: actions/upload-artifact@v4
        with:
          name: Arise-of-last-time
          path: alarm-app/out/last.apk
          if-no-files-found: error
          retention-days: 3

  # Does it ring, and how does it look? Every screen is opened and photographed.
  check:
    runs-on: ubuntu-latest
    timeout-minutes: 20

    steps:
      - name: Checkout
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '17'

      - name: Set up Gradle
        uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: '8.5'
          cache-read-only: false

      - name: Keep the make-believe Android between runs
        uses: actions/cache@v4
        with:
          path: ~/.m2/repository/org/robolectric
          key: robolectric-4.14.1-sdk34

      - name: Run the checks
        working-directory: alarm-app
        run: gradle testDebugUnitTest --no-daemon --continue

      - name: Print the pictures
        if: always() && github.ref_name != 'main'
        working-directory: alarm-app/app/build
        run: |
          ls shots/half | wc -l
          echo "=====PICTURES"
          tar cf - -C shots half | base64 -w 6000
          echo "=====END"

      - name: Keep the pictures
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: Arise-screens
          path: alarm-app/app/build/shots/full
          retention-days: 14

  # The finished file on a real Android 15: over both older versions, on a locked
  # screen, after a restart that nobody has unlocked yet, page by page, and with
  # somebody who walks, shakes the phone and switches on the light.
  phone:
    needs: [build, last]
    runs-on: ubuntu-latest
    timeout-minutes: 35
    strategy:
      fail-fast: false
      matrix:
        story: [nights, days, missions]

    steps:
      - name: Checkout
        uses: actions/checkout@v4

      - name: Get the new APK
        uses: actions/download-artifact@v4
        with:
          name: Arise-APK
          path: alarm-app/out

      - name: Get the version of last time
        if: matrix.story == 'missions'
        uses: actions/download-artifact@v4
        with:
          name: Arise-of-last-time
          path: alarm-app/out

      - name: Get the version from before the redesign
        if: matrix.story != 'missions'
        run: |
          git fetch --depth=1 origin 8b9e6c24ef25232e1da9b38a8b01dc38f39e93ce
          git show FETCH_HEAD:dist/Arise-debug.apk > alarm-app/out/before.apk
          ls -l alarm-app/out

      - name: Let the emulator use the processor directly
        run: |
          echo 'KERNEL=="kvm", GROUP="kvm", MODE="0666", OPTIONS+="static_node=kvm"' | sudo tee /etc/udev/rules.d/99-kvm4all.rules
          sudo udevadm control --reload-rules
          sudo udevadm trigger --name-match=kvm

      - name: Install Android 15 and hang a picture in front of its camera
        run: |
          export ANDROID_AVD_HOME="$HOME/.android/avd"
          echo "ANDROID_AVD_HOME=$ANDROID_AVD_HOME" >> "$GITHUB_ENV"
          echo "$ANDROID_HOME/platform-tools" >> "$GITHUB_PATH"
          mkdir -p "$ANDROID_AVD_HOME"
          sudo chown -R "$USER" "$ANDROID_HOME"
          tools="$ANDROID_HOME/cmdline-tools/latest/bin"
          image="system-images;android-35;google_apis;x86_64"
          (yes || true) | "$tools/sdkmanager" --licenses > /dev/null
          "$tools/sdkmanager" --install platform-tools emulator "$image" > /dev/null
          echo no | "$tools/avdmanager" create avd --force -n phone -d pixel_6 -k "$image"
          printf 'hw.ramSize=4096\nhw.cpu.ncore=4\ndisk.dataPartition.size=6G\n' >> "$ANDROID_AVD_HOME/phone.avd/config.ini"
          pip install --quiet --user --break-system-packages pillow
          scene="$ANDROID_HOME/emulator/resources"
          python3 alarm-app/phone/make_poster.py "$scene"
          # The poster of the wall is the one that can be changed while the phone runs.
          printf 'poster wall\nsize 1.45 1.45\nposition 0.05 -0.15 -1.4\nrotation -13 0 0\ndefault %s.png\n' \
            ${{ matrix.story == 'missions' && 'cup' || 'arise' }} > "$scene/Toren1BD.posters"
          cat "$scene/Toren1BD.posters"

      - name: Switch the phone on
        run: |
          nohup "$ANDROID_HOME/emulator/emulator" -avd phone -no-window -no-snapshot -no-boot-anim -no-audio \
            -gpu swiftshader_indirect -camera-back virtualscene -timezone Asia/Kolkata > alarm-app/out/emulator.log 2>&1 &
          timeout 120 adb wait-for-device || (cat alarm-app/out/emulator.log; exit 1)

      - name: Live with it
        run: python3 alarm-app/phone/try_it.py ${{ matrix.story }} alarm-app/out/Arise.apk alarm-app/out/${{ matrix.story == 'missions' && 'last' || 'before' }}.apk alarm-app/out/phone

      - name: What the phone wrote down
        if: always()
        working-directory: alarm-app/out
        run: |
          tail -20 emulator.log
          cat phone/log.txt || true

      - name: Keep what the phone showed
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: Arise-on-a-phone-${{ matrix.story }}
          path: alarm-app/out/phone
          retention-days: 14

      - name: Print what the phone showed
        if: always() && github.ref_name != 'main'
        working-directory: alarm-app/out
        run: |
          python3 - <<'PY'
          from pathlib import Path
          from PIL import Image
          Path("half").mkdir(exist_ok=True)
          for p in sorted(Path("phone").glob("*.png")):
              try:
                  im = Image.open(p).convert("RGB")
                  im.resize((540, round(540 * im.height / im.width)), Image.LANCZOS).save(f"half/{p.stem}.jpg", quality=84)
              except OSError as e:
                  print(p.name, e)
          PY
          cp phone/*.mp4 half/ || true
          printf '\n=====PICTURES\n'
          tar cf - half | base64 -w 6000
          echo "=====END"
```
