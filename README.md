# Speaking Coach 0.4.0

Offline-first native Android English-learning app, built with Java. APK builds run only through GitHub Actions; Android Studio is not required on the user's computer.

## Complete learning journey

- 18-month B1-to-C1 track: six 3-month terms and 72 weeks.
- Terms 1–3: B1 consolidation → B1+ development → B2 milestone assessment.
- Terms 4–6: B2 development → B2+ → C1 milestone assessment.
- 432 offline daily lessons: six 15-minute study days per week, followed by a weekly assessment day.
- Every daily lesson contains an objective, instruction, examples, vocabulary, dialogue, active practice and a three-question check. Day seven is the weekly 10-question assessment; each four-week month ends with a 20-question assessment, and each term ends with a 30-question final.
- 72 weekly assessments (10 questions), 18 monthly assessments (20 questions), and six term finals (30 questions); 70% pass threshold and retakes.
- All course data is bundled in the APK; course lessons and tests work offline.

## Features

- Duolingo-inspired learning path, daily practice and staged progression.
- Assessment Center: one A1–C1 screening entry point plus independent skill checks; users do not choose a target level.
- XP, streaks, progress reporting and spaced review of mistakes.
- Global settings: light/dark/system theme, accent colour, font size, speech rate and selectable installed English TTS voice (system/female/male where available).
- TTS presets: slow 0.55x, normal 1.0x, fast 1.30x; a single replay control appears in lesson audio areas.
- Five-turn offline branching conversation and limited rule-based feedback for free responses.
- Local persistence for progress, answers, scores, settings and mistakes.

## Honest assessment limits

- The current 25-question placement test is a screening estimate, not an official CEFR certificate. A large rotating no-repeat bank and separate writing/speaking placement tasks remain in the next development phase.
- Version 0.4.0 still contains the 432-session B1–C1 course. The full A1/A2 content and approved 720-session five-level curriculum are not yet included.
- Weekly, monthly and term assessments now use different source slots, but exact prompt uniqueness is not guaranteed because some generic prompts are repeated in the legacy curriculum.
- Independent skill checks use the current screening bank and are not a validated standardized exam.
- Conversation practice is scripted and branching, not generative AI.
- Free-response feedback is rule-based and limited; it does not provide deep semantic analysis or comprehensive grammar correction.
- Speech-to-text relies on the device recognizer and may require connectivity on some devices. TTS quality/rate depends on the installed English voice.
- No phoneme-level pronunciation, accent or intonation score is claimed.

## Build APK using GitHub Actions

1. Extract the ZIP.
2. Open the extracted project folder and select all its contents, including `.github`, `app`, `scripts` and Gradle files.
3. Upload those contents directly to the repository root (do not upload the enclosing version folder).
4. Commit to `main`.
5. Open Actions and run `Build Speaking Coach APK`.
6. Download the `SpeakingCoach-APK` artifact and extract `app-debug.apk`.

Repository: https://github.com/hutoto-147/SppeakingCoach
Actions: https://github.com/hutoto-147/SppeakingCoach/actions

## Technical details

- Android Native / Java; applicationId `com.example.speakingcoach`
- versionCode 4; versionName `0.4.0`; minSdk 24; compileSdk 35; targetSdk 34
- Android Gradle Plugin 8.7.3; Gradle 8.9; JDK 17 in CI
- Main curriculum: `app/src/main/assets/b1_c1_curriculum.json`
- Curriculum generator: `scripts/build_curriculum.py`
- CI validation: `python3 scripts/validate_content.py`

The workflow caches `~/.android/debug.keystore` under `speakingcoach-debug-keystore-<repository>-v1` so subsequent debug APKs can remain update-compatible. Do not delete this cache.
