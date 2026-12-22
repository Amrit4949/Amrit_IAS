# Arise redesign: design plan

Status: **approved. Stage 1 is built into the app (version 2.0); stages 2 to 4 are not yet.**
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
2. The nine new missions: light, quiz, memory, targets, steps, shake, squats, photo spot, find it.
3. Two-stage sound, voice and torch, Good morning, Still up?, wind-down sounds, bedside clock.
4. Sky calendar, all six places, widgets, lock-screen card, skip or move one day.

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
