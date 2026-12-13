# English Coach 0.5.0
Android Java offline-first learning app. Build using GitHub Actions, no Android Studio required.

- 720 sessions, 120 weeks, 10 terms, A1–C1; 288 new beginner sessions generated from 48 authored topic units. Existing B1–C1 session and term IDs remain unchanged for local progress compatibility.
- 865 placement items, sampled by level and skill, least-recently-used first; up to 60 per placement and 15 per skill check. Screening only, not a certified CEFR test.
- Placement selects the starting level. Earlier terms remain accessible for review. Existing package ID and signing-cache key retained.
- English Coach name and new launcher icon; daily-practice home CTA; improved input contrast and assessment state restoration.

## Build
Upload the contents of this directory (including hidden `.github`) into the existing repository root. Commit to main, open Actions, run Build English Coach APK, download EnglishCoach-APK artifact. Do not delete the installed app if the new APK installs normally. If signing fails, back up progress before removing anything (there is no built-in export in this version).

## Validation
`python scripts/validate_content.py` checks data structure, counts, answer indexes, question options, level/skill pool sizes and source references. `python scripts/expand_curriculum.py` regenerates the beginner extension from the bundled original curriculum. Running the original `build_curriculum.py` alone resets the curriculum to B1–C1; run the expansion afterward. The expanded placement bank is bundled as JSON.

## Remaining limitations
Not a production-final release: Android build/device tests pending GitHub Actions. Beginner content uses weekly topic templates and needs editorial review; checkpoint pools still draw from daily quiz items. Speaking/writing evaluation is rule-based, not semantic or acoustic. TTS voice availability depends on the device. No external AI service, Room migration, release signing, full accessibility audit or Material 3 migration is included. Debug APK only.

## 0.6.0 update
GitHub Actions generates the offline MP3 pack using eSpeak and LAME before building. CMUdict is bundled with its license. The short placement is a 20-item screening; the long one uses 60 items. The pronunciation lab uses dictionary phonemes and optional Android recognition, not acoustic scoring. Conversation feedback is heuristic, not generative AI. See README-FA.md and CHANGELOG.md.
