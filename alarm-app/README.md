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
