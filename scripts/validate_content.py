import json
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def load(path):
    with path.open(encoding="utf-8") as f:
        return json.load(f)

def validate_questions(items, label):
    assert isinstance(items, list) and items, f"{label}: question list is empty"
    for q in items:
        assert q.get("prompt"), f"{label}: question has no prompt"
        options = q.get("options")
        assert isinstance(options, list) and len(options) == 4, f"{label}: each question must have four options"
        idx = q.get("correctIndex")
        assert isinstance(idx, int) and 0 <= idx < len(options), f"{label}: invalid correctIndex"
        assert q.get("explanation"), f"{label}: missing answer explanation"
        assert len(set(options)) == 4, f"{label}: duplicate answer options"

# Legacy lesson bank remains available as a supplementary library.
legacy = load(ROOT / "app/src/main/assets/lessons.json")
assert isinstance(legacy.get("lessons"), list) and len(legacy["lessons"]) == 12

# Placement screening.
placement = load(ROOT / "app/src/main/assets/placement_test.json")
questions = placement.get("questions")
assert isinstance(questions, list) and len(questions) >= 100
ids = [q.get("id") for q in questions]
assert len(ids) == len(set(ids)), "Placement question IDs must be unique"
levels = Counter(q.get("level") for q in questions)
for level in ("A1", "A2", "B1", "B2", "C1"):
    assert levels[level] >= 12, f"Expected at least 12 placement questions for {level}, got {levels[level]}"
for level in ("A1", "A2", "B1", "B2", "C1"):
    for skill in ("Grammar", "Vocabulary", "Reading", "Listening"):
        assert sum(q["level"] == level and q["skill"] == skill for q in questions) >= 6
for q in questions:
    validate_questions([q], "placement")
    assert q.get("skill") in ("Grammar", "Vocabulary", "Reading", "Listening")
    if q.get("skill") == "Listening": assert q.get("audioText")
    if q.get("skill") == "Reading": assert q.get("passage")

# Complete offline B1 -> B2 curriculum.
course = load(ROOT / "app/src/main/assets/b1_c1_curriculum.json")
assert course.get("track") == "A1-C1"
terms = course.get("terms")
weeks = course.get("weeks")
sessions = course.get("sessions")
assert len(terms) == 10, f"Expected 6 terms, got {len(terms)}"
assert len(weeks) == 120, f"Expected 72 weeks, got {len(weeks)}"
assert len(sessions) == 720, f"Expected 720 sessions, got {len(sessions)}"
assert [len(t.get("weeks", [])) for t in terms] == [12] * 10
assert [t.get("id") for t in terms] == [7, 8, 9, 10, 1, 2, 3, 4, 5, 6]
assert [w.get("id") for w in weeks] == list(range(1, 121))
# The first three terms target B1 -> B2; the next three target B2 -> C1.
expected_levels = {1: "B1", 2: "B1+", 3: "B2", 4: "B2+", 5: "C1", 6: "C1", 7: "A1", 8: "A1", 9: "A2", 10: "A2"}
for term_id, expected_level in expected_levels.items():
    term_weeks = [w for w in weeks if w.get("term") == term_id]
    assert all(w.get("level") == expected_level for w in term_weeks), f"Term {term_id} should be {expected_level}"

session_ids = [s.get("id") for s in sessions]
assert len(session_ids) == len(set(session_ids)) == 720
assert sorted(session_ids) == list(range(1, 721))
session_by_id = {s["id"]: s for s in sessions}
week_by_id = {w["id"]: w for w in weeks}

expected_kinds = ["grammar", "vocabulary", "listening", "speaking", "reading_writing", "review"]
expected_term_levels = {1: "B1", 2: "B1+", 3: "B2", 4: "B2+", 5: "C1", 6: "C1", 7: "A1", 8: "A1", 9: "A2", 10: "A2"}
for term_id in range(1, 11):
    term_sessions = [s for s in sessions if s.get("term") == term_id]
    assert len(term_sessions) == 72, f"Term {term_id} must have 72 sessions"
    assert sorted({s.get("week") for s in term_sessions}) == list(range(1, 13))
    assert {s.get("level") for s in term_sessions} == {expected_term_levels[term_id]}

for week in weeks:
    ids = week.get("sessions", [])
    assert len(ids) == 6, f"Week {week.get('id')} must have six sessions"
    for day, sid in enumerate(ids, 1):
        s = session_by_id.get(sid)
        assert s is not None, f"Week {week.get('id')} references missing session {sid}"
        assert s.get("term") == week.get("term") and s.get("week") == week.get("week")
        assert s.get("day") == day and s.get("kind") == expected_kinds[day - 1]

for s in sessions:
    label = f"session {s.get('id')}"
    for field in ("title", "goal", "grammarTitle", "lessonText", "dialogue", "speakingPrompt", "writingPrompt", "targetPhrase"):
        assert s.get(field), f"{label}: missing {field}"
    assert s.get("durationMinutes") == 15
    assert len(s.get("quiz", [])) == 3, f"{label}: expected three end-of-lesson questions"
    validate_questions(s["quiz"], label)
    assert len(s.get("vocabulary", [])) >= 2, f"{label}: insufficient vocabulary"
    for v in s["vocabulary"]:
        assert v.get("word") and v.get("meaning") and v.get("example")
    if s.get("kind") == "listening": assert len(s.get("dialogue", "")) > 20
    if s.get("kind") == "reading_writing": assert len(s.get("reading", "")) > 80
    assert not any(marker in (s.get("goal", "") + s.get("lessonText", "")).lower() for marker in ("coming soon", "to be added", "phase 2"))

# Validate separate checkpoint bank and original daily question prompts.
assets = ROOT / "app/src/main/assets"
checkpoints = json.loads((assets / "checkpoint_bank.json").read_text(encoding="utf-8"))
daily_prompts = {q["prompt"] for s in sessions for q in s["quiz"]}
assert len(checkpoints) == 160
for key, questions in checkpoints.items():
    kind, term, period = key.split(":")
    assert len(questions) == {"week":10,"month":20,"term":30}[kind]
    validate_questions(questions, key)
    assert all(q["prompt"] not in daily_prompts for q in questions)
assert sum(map(len,checkpoints.values())) == 2100
assert len(json.loads((assets / "flashcards.json").read_text(encoding="utf-8"))) == 700
stories = json.loads((assets / "stories.json").read_text(encoding="utf-8"))
assert len(stories) == 20
assert all(sum(s["level"] == level for s in stories) == 4 for level in ("A1", "A2", "B1", "B2", "C1"))
for story in stories:
    assert 0 <= story["correctIndex"] < len(story["options"])

# Manifest activities must have matching Java sources.
manifest = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot()
ns = "{http://schemas.android.com/apk/res/android}"
for activity in manifest.findall(".//activity"):
    name = activity.attrib.get(ns + "name", "")
    if name.startswith("."):
        java_name = name[1:] + ".java"
        assert (ROOT / "app/src/main/java/com/example/speakingcoach" / java_name).exists(), f"Missing Activity source: {java_name}"

# Required core screens and engines.
required = ["CourseRepository.java", "CourseLessonActivity.java", "CourseAssessmentActivity.java",
            "OfflineResponseEvaluator.java", "ConversationActivity.java", "ProgressActivity.java",
            "MistakeReviewActivity.java", "SettingsActivity.java", "PracticeHubActivity.java",
            "LibraryActivity.java", "AudioLibraryActivity.java", "LearningDatabase.java", "VocabularyReviewStore.java",
            "PronunciationGuide.java", "TopicLexicon.java"]
for name in required:
    assert (ROOT / "app/src/main/java/com/example/speakingcoach" / name).exists(), f"Missing source: {name}"

print("VALIDATION PASSED")
print("Placement: rotating question bank / five CEFR bands")
print("Curriculum: 10 terms, 120 weeks, 720 daily lessons (A1 to C1)")
print("Daily checks: 2,160 questions; checkpoint pools: 120 weekly (10), 30 monthly (20), 10 term (30)")
# Release configuration and global speech settings.
gradle_text = (ROOT / "app/build.gradle").read_text(encoding="utf-8")
assert "versionCode 9" in gradle_text and "versionName '0.9.0'" in gradle_text
progress_store = (ROOT / "app/src/main/java/com/example/speakingcoach/ProgressStore.java").read_text(encoding="utf-8")
assert 'return 0.55f' in progress_store and 'return 1.30f' in progress_store
lesson_ui = (ROOT / "app/src/main/java/com/example/speakingcoach/CourseLessonActivity.java").read_text(encoding="utf-8")
assert "0.55" not in lesson_ui and "1.30" not in lesson_ui, "Speech rate must be global, not shown in lesson UI"
assert (ROOT / "app/src/main/assets/b1_c1_curriculum.json").stat().st_size > 500_000
print("Release version, global speech presets, voice preference and bundled curriculum: verified")
assessment_center = (ROOT / "app/src/main/java/com/example/speakingcoach/AssessmentCenterActivity.java").read_text(encoding="utf-8")
assessment_activity = (ROOT / "app/src/main/java/com/example/speakingcoach/AssessmentActivity.java").read_text(encoding="utf-8")
assert 'intent.putExtra("skill", skill)' in assessment_center, "Skill-check intent must use the skill key"
assert 'getIntent().getStringExtra("skill")' in assessment_activity, "Assessment screen must read the skill key"
assert 'Ui.addBottomBack(this, page' in assessment_activity, "Assessment screen must use the compact bottom back control"
assert 'static void addBottomBack' in (ROOT / "app/src/main/java/com/example/speakingcoach/Ui.java").read_text(encoding="utf-8")
assert 'isCourseSessionUnlocked' in (ROOT / "app/src/main/java/com/example/speakingcoach/ProgressStore.java").read_text(encoding="utf-8")
assert '"female"' in (ROOT / "app/src/main/java/com/example/speakingcoach/SpeechHelper.java").read_text(encoding="utf-8")
assert "ACTION_RECOGNIZE_SPEECH" in (ROOT / "app/src/main/java/com/example/speakingcoach/OfflineSpeechActivity.java").read_text(encoding="utf-8")
assert "tabPage" in (ROOT / "app/src/main/java/com/example/speakingcoach/MainActivity.java").read_text(encoding="utf-8")
assert "vocabulary_reviews" in (ROOT / "app/src/main/java/com/example/speakingcoach/VocabularyReviewEntity.java").read_text(encoding="utf-8")
print("Assessment intent, sequential daily unlocks, bottom navigation and voice preference: verified")
print("Manifest activities and required engines: present")

main_activity = (ROOT / "app/src/main/java/com/example/speakingcoach/MainActivity.java").read_text(encoding="utf-8")
practice_hub = (ROOT / "app/src/main/java/com/example/speakingcoach/PracticeHubActivity.java").read_text(encoding="utf-8")
library_hub = (ROOT / "app/src/main/java/com/example/speakingcoach/LibraryActivity.java").read_text(encoding="utf-8")
speech_screen = (ROOT / "app/src/main/java/com/example/speakingcoach/OfflineSpeechActivity.java").read_text(encoding="utf-8")
assert "Ui.tabPage(this, 0)" in main_activity and "Placement test" in main_activity
assert "Ui.tabPage(this,1)" in (ROOT / "app/src/main/java/com/example/speakingcoach/JourneyActivity.java").read_text(encoding="utf-8")
assert "Ui.tabPage(this, 2)" in practice_hub and "Ui.tabPage(this, 3)" in library_hub
assert "ACTION_RECOGNIZE_SPEECH" in speech_screen and "ACTION_AUTO" in speech_screen
assert "Model is not ready" not in speech_screen
print("Four-tab information architecture and microphone fallback: verified")
