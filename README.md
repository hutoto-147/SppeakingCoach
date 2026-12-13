# English Coach 0.9.0

An offline-first Android English-learning app built in Java. The repository is designed to build APKs through GitHub Actions; Android Studio is not required for the user's workflow.

## Primary navigation
- Home: next lesson, today's plan, placement test and quick actions.
- Journey: A1–C1 map, terms, weeks, sessions and progress report.
- Practice: daily plan, five-turn speaking, Vosk microphone, phone recognizer fallback, shadowing and mistake review.
- Library: vocabulary, spaced repetition, stories, lessons, phrase bank and pronunciation dictionary.

## Learning content
- 720 daily lessons across A1–C1.
- 865 placement items; quick (20) and full (60) placement modes.
- 2,160 daily practice questions and 2,100 independent checkpoint items.
- 700 vocabulary flashcards and 20 graded stories.

## Offline speech and audio
- Vosk small English model is downloaded and bundled during GitHub Actions.
- The microphone screen has explicit runtime permission handling, live partial results and an Android system-recognition fallback.
- GitHub Actions generates up to 1,800 unique English reference clips for each synthetic eSpeak voice. Free-form text falls back to Android TextToSpeech.
- CMUdict provides lexical phonemes, syllable counts and stress positions. Transcript similarity is not acoustic pronunciation scoring.

## Data and architecture
- Room stores vocabulary review schedules and learning events.
- A one-time migration imports legacy flashcard intervals from `flash_review_v1` SharedPreferences.
- Existing ProgressStore keys remain in SharedPreferences to preserve progress compatibility while broader migration is planned.
- Material 3 theme foundation and Material Buttons are used.

## Build through GitHub
Upload the contents of this folder, including hidden `.github`, into the root of the existing repository. Commit to `main`, open Actions and download the `EnglishCoach-APK` artifact after all checks pass. Keep `applicationId` unchanged. Do not uninstall the existing app unless signing requires it; back up local progress before uninstalling.

## Current limitations
The conversation evaluator uses an explainable offline topic lexicon, not a generative language model. Vosk recognizes words but does not score phoneme acoustics. Android's system recognition fallback may need a speech pack or network. Room currently covers vocabulary review/events, not every progress record. Device testing and full Android build must pass in GitHub Actions before release approval.

See RELEASE-0.9.0.md for the new visual practice, sound contrasts and history.
