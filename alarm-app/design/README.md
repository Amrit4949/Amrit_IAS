# Arise redesign: design plan

Status: **approved. Stages 1 and 2 are built into the app (version 2.0); stages 3 and 4 are not yet.**
The pictures and the clip in `plan/` are the mock-ups that were approved, not the real app.

## The idea

The time rises with the sun. The alarm time stands as huge numerals behind a real
landscape. At night the numerals are half sunk and moonlit. While the alarm rings,
each solved mission lifts the sun and the numerals, until it is morning.

## Rules to keep while building

- One landscape fills the top of the screen. The dark land below it is the surface for
  lists and controls. No glass cards, no navy and coral.
- Accent colour is sun marigold `#FFC062`, text on it `#2A1803`. Text `#F7F1E6`,
  ground `#0A1820`, done `#A5D6AE`, warning `#FF9477`.
- Typeface: Google Sans Flex (OFL 1.1), `ROND` 100. Numerals keep a fixed height and the
  width axis (`wdth` 25 to 151) stretches them to the screen width. Sanskrit line:
  Tiro Devanagari Sanskrit (OFL 1.1). Icons: Material Symbols Rounded.
- A switch that is on shows a sun, off shows a moon.
- Numerals and header text flip from cream to dark ink at once, about 14 minutes before
  sunrise. Never fade them slowly through grey: they disappear against the sky.
- Time is set by sliding a sun along a ruler at the horizon. Tapping the time lets you type it.
- Every real screen is rendered and looked at before an APK is handed over.

## Build stages

1. **Built.** New look (Himalaya, Home, Set alarm, ringing with the rising sun, icon), alarms
   that survive a restart before the first unlock, night check.
2. **Built.** The nine new missions: light, quiz, memory, targets, steps, shake, squats, photo
   spot, find it.
3. Two-stage sound, voice and torch, Good morning, Still up?, wind-down sounds, bedside clock.
4. Sky calendar, all six places, widgets, lock-screen card, skip or move one day.

## How the missions were tried

The numbers in the code come from these trials, not from guessing. None of the recordings and
pictures is in this repository.

**Squats, steps and shakes** (`body/Motion.kt`) were run over real recordings:

| What | Result |
|---|---|
| 39 sets of ten squats, felt by a phone that was worn ([MM-Fit](https://mmfit.github.io)) | 89 % of the sets counted exactly, none more than one off |
| The same sets, felt at the ear | 94 % exactly, none more than one off |
| The same sets, felt at the wrist | 41 % exactly, 79 % at most one off |
| Eight walks, their steps measured in the shoes and with cameras ([mobgap](https://pypi.org/project/mobgap/)), felt at the back | Real and counted: 10 and 10, 9 and 11, 60 and 67, 6 and 6, 28 and 46, 9 and 10, 9 and 10, 94 and 77 |
| A phone that lies still, is turned over, or lies there while it buzzes softly (worked out, not recorded) | 0 |

So the page asks you to hold the phone in front of you and to use your legs, not your arms. A
hard buzz can be felt as steps, and that is why the phone does not vibrate during these
missions. Somebody who wants to cheat can tap out a rhythm. It takes as long as walking.

**Things** (`vision/ThingReader.kt`, EfficientDet-Lite0) were looked for in 2,019 photographs
from [Open Images](https://storage.googleapis.com/openimages/web/index.html), cut to the square
that the camera shows, at the certainty the app asks for:

| | Seen in one picture | Wrongly seen, in 1,000 pictures without it |
|---|---|---|
| Bicycle | 98 % | 3 |
| Fruit | 91 % | 8 |
| Television | 91 % | 12 |
| Motorbike | 89 % | 5 |
| Cup | 82 % | 25 |
| Fridge | 82 % | 4 |
| Backpack | 78 % | 8 |
| Laptop | 78 % | 8 |
| Sofa | 78 % | 5 |
| Washbasin | 76 % | 3 |
| Scissors (four pictures only) | 75 % | 14 |
| Chair | 73 % | 17 |
| Water bottle | 69 % | 14 |
| Wall clock | 62 % | 9 |
| Book | 53 % | 14 |
| Potted plant | 51 % | 17 |

The camera looks several times a second while you move, so a thing that is missed in one picture
is mostly seen in one of the next, and it has to be seen more than once before it counts. If
something is not found after twenty seconds, the app names another thing.

**Places** (`vision/PlaceReader.kt`, MobileNetV3) were compared in 84 phone films from
[Objectron](https://github.com/google-research-datasets/Objectron), each of another place. Two
pictures of different places are alike to 0.06 as a rule and hardly ever to more than 0.36, two
different washbasins hardly ever to more than 0.52. The same place under another lamp and from a
step aside reaches 0.75. The app asks for 0.55 over three pictures.

**Questions** (`res/raw/questions.txt`): the answers that change or are often taught wrongly were
checked against their sources before they went in, and a test sees to it that every question has
four different answers and fits its page.

## Rendering again

Artwork (needs numpy, numba, scipy, pillow), from `art/`:

    python himalaya_final.py night,first,civil,sunrise,morning,day,dusk
    python kanya.py 1.0 night,first,civil,sunrise,morning kanF
    python thar.py 1.0 civil,sunrise,dusk tharF
    python ghats.py 1.0 monsoon,sunrise,dusk ghatsF
    python rann.py 1.0 rannF
    python hanle.py 1.0 hanleF

Screens and boards (needs Playwright with Chromium), from `ui/`:

    npm install && mkdir -p ../out ../boards
    node shots.js s1.html ../out 3        # also s2 to s5
    node bshots.js boards.html ../boards 2
    python export.py ../boards ../plan

Clip (`plan/arise-in-motion.mp4`, 28.9 s, 867 frames), from `ui/`, then join with ffmpeg:

    mkdir -p ../mo && node mshots.js ../mo 2.4 0 867
    ffmpeg -framerate 30 -i ../mo/f%04d.jpg -c:v libx264 -crf 20 -pix_fmt yuv420p ../plan/arise-in-motion.mp4
