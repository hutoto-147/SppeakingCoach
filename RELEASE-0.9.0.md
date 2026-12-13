# English Coach 0.9.0

- Keeps the four-tab navigation, application ID, existing preferences and signing-cache key from 0.8.0.
- Adds Visual English (24 illustrated spatial-preposition exercises) under Library.
- Adds Sound contrasts (20 minimal-pair listening trials) under Practice, with male/female reference clips prioritized by the existing audio generator. This is listening discrimination, not acoustic scoring.
- Adds 10 original graded readings, for 20 total; their short passages are prioritized for bundled audio.
- Records new placement, course, conversation, independent vocabulary, visual and sound practice attempts in the existing Room learning-events table. Progress Report shows the latest 100. Historical scores remain in SharedPreferences; no destructive migration or fabricated attempt history.
- Adds topic-specific conversation follow-ups, preserves unsent drafts on rotation, rejects empty/copied prompts, and caps keyword-list scores. Still a heuristic, not a neural semantic model.
- Improves primary button contrast in dark mode and fixes stale streak display.

## Verification
Run `python scripts/validate_content.py`, the Java rubric and WordMatch tests, and GitHub Actions. Android build and runtime testing are required. No API key is needed. The complete audio pack and Vosk model are generated/downloaded by CI as before. Full Room migration, neural language model, acoustic phoneme scoring, and independent comprehensive course exams remain open.
