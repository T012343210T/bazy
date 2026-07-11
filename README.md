# Paradox (Android)

A puzzle game: you're a white square, the goal is a black square. Every move
you make gets recorded, and after a delay a "echo" of your past self appears
and repeats those same moves. Some levels require you to pause on a pressure
plate on purpose, so your echo holds it down later while you walk through a door.

## How to open in Android Studio

1. Unzip this project.
2. Open Android Studio → **Open** → select the `ParadoxAndroid` folder (the
   one containing `settings.gradle`).
3. Android Studio will detect it's missing a Gradle wrapper and will offer to
   generate one automatically — accept that. (If it doesn't ask, go to
   **File → Sync Project with Gradle Files**.)
4. Wait for Gradle sync to finish (first time can take a few minutes — it
   needs to download the Android Gradle Plugin and dependencies).
5. Press **Run ▶** with an emulator or a phone connected over USB (with USB
   debugging enabled).

## Requirements

- Android Studio (recent version, e.g. Hedgehog/Koala or newer)
- Uses `compileSdk 34` / `minSdk 21` — if your Android Studio is older and
  complains, lower `compileSdk`/`targetSdk` in `app/build.gradle` to match
  what your SDK Manager has installed, or update your SDK platforms.

## Project structure

```
app/src/main/java/com/paradox/game/
  Pt.java          - simple grid coordinate
  Level.java        - level data (grid, start/goal, buttons) + the 3 built-in levels
  GameView.java      - custom View: drawing, game loop (Handler tick), input
  MainActivity.java  - wires the on-screen D-pad buttons to the GameView
app/src/main/res/layout/activity_main.xml - screen layout (game view + buttons)
```

## Adding a new level

Open `Level.java`, and inside `buildLevels()` add another
`levels.add(new Level(name, hint, grid, echoCount, delaySeconds))` block.

Grid symbols:
- `#` wall
- `.` floor
- `S` start
- `G` goal
- `1`-`9` pressure button (id)
- `A`-`Z` door, matched to the button with the same index (button `1` ↔ door `A`, `2` ↔ `B`, ...)

## Controls

On-screen arrow buttons under the game area, plus **Restart** and
**Next Level** buttons. No keyboard needed — this is the touch version of
the same game as the desktop (Java Swing) build.
