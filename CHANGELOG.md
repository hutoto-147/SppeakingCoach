# Changelog

## 0.4.0 — Assessment, navigation and CI corrections
- Removed manual target-level selection from the placement flow; the placement test is the single level-entry route.
- Fixed skill-check navigation to pass the `skill` intent key expected by the assessment screen.
- Placement completion now opens the learning path without leaving the assessment centre underneath it in the back stack.
- Enforced day-by-day lesson unlocking inside an unlocked week.
- Reworked the daily practice screen to show a session-specific 15-minute routine, vocabulary, dialogue playback, speaking/writing prompts and a sample check question.
- Moved common back controls to the bottom and introduced a smaller blue theme-matched style.
- Improved dark-mode handling for legacy pastel cards and low-contrast text.
- Added installed English TTS voice preference (system/female/male); availability depends on the voices installed on the device.
- Separated weekly, monthly and term checkpoint question slots: 10 weekly, 20 monthly and 30 term questions.
- Added curriculum validation to GitHub Actions and a cache for the debug signing key.
- Bumped app version to 0.4.0 (versionCode 4).

## 0.3.0 — Complete offline B1-to-C1 curriculum
- Added the 18-month B1-to-C1 journey: six terms, 72 weeks and 432 daily lessons.
- Added 1,296 daily quiz items and weekly/monthly/term checkpoint pools.
- Added daily next-step routing, staged progression, settings, local progress, branching conversation and spaced mistake review.

## 0.2.0
- Introduced redesigned dashboard, placement screening, learning-path shell and initial assessment screens.
