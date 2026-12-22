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
| How will you wake? | Pick missions and drag them into order. |
| Ready | The evening check: lock screen, exact alarms, volume, battery, Do Not Disturb, restart. |
| Mornings | A calendar coloured like the sky you got up under, your streak, and how close to the alarm you get up. |
| Settings | City for the sunrise, your name, night check, phone setup, a ten-second test, your own paragraphs. |

## Missions

Up to five for each alarm, in any order.

| Mission | What it does |
|---|---|
| **Barcode** | Scan any barcode or QR code while setting the alarm. Only that exact code stops it. Keep the thing in the bathroom or kitchen and you are out of bed before you are awake. If it is lost, another way opens after three minutes: five hard sums and a very hard paragraph. |
| **Maths** | Easy, medium or hard, and as many in a row as you choose. Medium and hard use what turns up in competitive papers: percentages, averages, ratios, simple interest, series. A wrong answer costs three seconds and brings a new question, so thinking is faster than guessing. |
| **Type it out** | One long sentence, or a dense paragraph. No pasting, no autocorrect, every letter is checked. The built-in passages are polity, economy and geography; you can add your own notes. |

Every snooze adds one question.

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
the camera and your own photo cannot be used, so a barcode mission becomes three hard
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
check, sums and typing. They also open every screen on a make-believe phone and photograph
it into `app/build/shots`. Look at those pictures before an APK is handed over. In GitHub
Actions they are the **Arise-screens** download.

`phone/try_it.py` then takes the finished APK to an Android 15 emulator and installs it over
the version from before the redesign. It has two stories, and GitHub Actions runs both for
every push:

- `nights`: ringing on a locked and sleeping phone, a snooze, a sum, a typed paragraph, a real
  barcode in front of the camera, and a restart that nobody unlocks.
- `days`: every page once, a new alarm, the ten-second test, a nap, a morning on which the
  camera was never allowed, and the first start on a phone that has never seen the app.

What no test here can tell: how loud a real speaker is, and how one maker's phone treats
apps in the background. That needs a night with the phone itself.

## Where things are

| Folder in `app/src/main/java/com/amrit/jaago` | |
|---|---|
| `model/` | Alarms, missions, the wake-up log, storage |
| `alarm/` | Scheduler, receivers, the ringing service, the sound |
| `check/` | What could stop tomorrow's alarm, and the evening check |
| `sky/` | Sunrise, cities, and the light at any minute |
| `challenge/` | Sums and paragraphs |
| `ui/scene/` | The landscape, the numerals, the light |
| `ui/kit/` | Type, colours, switches, sheets, the ruler |
| `ui/home` `edit` `ready` `mornings` `settings` `scan` | The pages |
| `ui/ring/` | From the first noise to the quiet morning |
