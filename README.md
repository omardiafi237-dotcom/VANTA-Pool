# VANTA Pool Android — Screenshot analysis build

Standalone Android helper for practicing 2-D pool trajectories.

## Added in this revision
- Choose a game screenshot from Android's photo/file picker.
- Estimate the blue/cyan cloth bounds.
- Detect candidate colored/white ball regions and report approximate pixel centers.
- Provisionally choose a cue-ball candidate and point the trajectory guide toward the nearest other candidate.
- Manual power, angle, spin and approximate cushion-reflection model remain available.
- Optional overlay after the user grants Android's overlay permission.

## Important limitations
- Screenshot detection is heuristic. Striped balls, touching balls, shadows, table themes, compression, and UI graphics can cause missed or duplicate candidates. It does not reliably identify ball numbers or groups.
- Cue-ball selection is a rough left-side heuristic, not guaranteed. Review the reported positions before trusting the suggested angle.
- The overlay currently draws in a normalized full-screen area; it is not automatically registered to the exact table rectangle on the live game screen. Calibrate/align it manually.
- The trajectory model is illustrative, not Miniclip's proprietary physics. It does not predict full object-ball collisions, spin transfer, or pocket outcomes.
- No game-memory access, code injection, automated gameplay, or protected game-data access is performed.

## Build
Open this folder in Android Studio, allow Gradle sync, then Build > Build APK(s). This source package has not been compiled in this environment; a successful APK build still needs verification in Android Studio with Android SDK installed.
