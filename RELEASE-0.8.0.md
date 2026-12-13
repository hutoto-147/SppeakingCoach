# English Coach 0.8.0

## Product structure
- Four fixed destinations: Home, Journey, Practice, Library.
- Home is simplified to the next lesson, daily plan and four quick actions.
- Journey contains the visual course map and a direct progress-report entry.
- Practice and Library have dedicated category hubs.

## Speech input recovery
- Vosk remains the offline recognizer.
- The microphone screen keeps the phone's Android speech recognizer available as a fallback if the Vosk model cannot load.
- Runtime microphone permission is requested explicitly.
- Partial Vosk hypotheses are shown while the user speaks.
- Pronunciation Lab now receives the transcript result correctly.

## Learning and architecture
- Room database added for vocabulary review and learning events.
- One-time migration imports review intervals from `flash_review_v1` SharedPreferences.
- Offline topic concept matching expanded for the five speaking scenarios.
- CMUdict guide shows phonemes, syllable count and primary stress.
- Material 3 theme foundation and Material Buttons added.
- New level and achievement vector assets.

## Offline audio
GitHub Actions generates up to 1,800 unique English reference clips for each synthetic voice (female and male) using eSpeak and LAME. Long-tail text falls back to Android TextToSpeech. The generated clip count and Vosk model files are verified before the APK build.

## Important limitations
This is not a certified CEFR test. Vosk transcript recognition is not acoustic pronunciation scoring. Topic matching is a transparent offline lexical heuristic, not deep semantic AI. Android system recognition fallback may need a downloaded speech pack or network. Room currently covers vocabulary review/events; the existing broader progress store remains compatible in SharedPreferences. Build and device tests must pass in GitHub Actions before release approval.

## Build
Upload the contents of this folder, including `.github`, to the root of the existing GitHub repository. Commit and open Actions. Download the `EnglishCoach-APK` artifact after all steps pass. Keep the existing application ID and do not uninstall the previous app unless signing requires it; back up data before any uninstall.
