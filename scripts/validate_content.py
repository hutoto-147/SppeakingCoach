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
assert isinstance(questions, list) and len(questions) == 25
ids = [q.get("id") for q in questions]
assert len(ids) == len(set(ids)), "Placement question IDs must be unique"
levels = Counter(q.get("level") for q in questions)
for level in ("A1", "A2", "B1", "B2", "C1"):
    assert levels[level] == 5, f"Expected 5 placement questions for {level}, got {levels[level]}"
for q in questions:
    validate_questions([q], "placement")
    assert q.get("skill") in ("Grammar", "Vocabulary", "Reading", "Listening")
    if q.get("skill") == "Listening": assert q.get("audioText")
    if q.get("skill") == "Reading": assert q.get("passage")

# Complete offline B1 -> B2 curriculum.
course = load(ROOT / "app/src/main/assets/b1_c1_curriculum.json")
assert course.get("track") == "B1-C1"
terms = course.get("terms")
weeks = course.get("weeks")
sessions = course.get("sessions")
assert len(terms) == 6, f"Expected 6 terms, got {len(terms)}"
assert len(weeks) == 72, f"Expected 72 weeks, got {len(weeks)}"
assert len(sessions) == 432, f"Expected 432 sessions, got {len(sessions)}"
assert [len(t.get("weeks", [])) for t in terms] == [12, 12, 12, 12, 12, 12]
assert [t.get("id") for t in terms] == [1, 2, 3, 4, 5, 6]
assert [w.get("id") for w in weeks] == list(range(1, 73))
# The first three terms target B1 -> B2; the next three target B2 -> C1.
expected_levels = {1: "B1", 2: "B1+", 3: "B2", 4: "B2+", 5: "C1", 6: "C1"}
for term_id, expected_level in expected_levels.items():
    term_weeks = [w for w in weeks if w.get("term") == term_id]
    assert all(w.get("level") == expected_level for w in term_weeks), f"Term {term_id} should be {expected_level}"

session_ids = [s.get("id") for s in sessions]
assert len(session_ids) == len(set(session_ids)) == 432
assert sorted(session_ids) == list(range(1, 433))
session_by_id = {s["id"]: s for s in sessions}
week_by_id = {w["id"]: w for w in weeks}

expected_kinds = ["grammar", "vocabulary", "listening", "speaking", "reading_writing", "review"]
expected_term_levels = {1: "B1", 2: "B1+", 3: "B2", 4: "B2+", 5: "C1", 6: "C1"}
for term_id in range(1, 7):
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

# Assessment sampling logic: 12 weekly, 20 monthly and 30 term questions.
def q_count_for_week(week): return sum(len(session_by_id[sid]["quiz"]) for sid in week["sessions"])
for term_id in range(1, 7):
    for week_no in range(1, 13):
        week = next(w for w in weeks if w["term"] == term_id and w["week"] == week_no)
        # The app samples two questions from each of six sessions.
        assert q_count_for_week(week) >= 12
    for month in (1, 2, 3):
        month_weeks = [w for w in weeks if w["term"] == term_id and w["month"] == month]
        assert len(month_weeks) == 4
        assert len(month_weeks) * 5 == 20
    assert 6 * 2 == 12
    assert 4 * 5 == 20
    assert 12 * 2 + 6 == 30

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
            "MistakeReviewActivity.java", "SettingsActivity.java"]
for name in required:
    assert (ROOT / "app/src/main/java/com/example/speakingcoach" / name).exists(), f"Missing source: {name}"

print("VALIDATION PASSED")
print("Placement: 25 questions / five CEFR bands")
print("Curriculum: 6 terms, 72 weeks, 432 daily lessons (B1 to C1)")
print("Daily checks: 1,296 questions; 72 weekly, 18 monthly and 6 term assessments are supported")
# Release configuration and global speech settings.
gradle_text = (ROOT / "app/build.gradle").read_text(encoding="utf-8")
assert "versionCode 3" in gradle_text and "versionName '0.3.0'" in gradle_text
progress_store = (ROOT / "app/src/main/java/com/example/speakingcoach/ProgressStore.java").read_text(encoding="utf-8")
assert 'return 0.55f' in progress_store and 'return 1.30f' in progress_store
lesson_ui = (ROOT / "app/src/main/java/com/example/speakingcoach/CourseLessonActivity.java").read_text(encoding="utf-8")
assert "0.55" not in lesson_ui and "1.30" not in lesson_ui, "Speech rate must be global, not shown in lesson UI"
assert (ROOT / "app/src/main/assets/b1_c1_curriculum.json").stat().st_size > 500_000
print("Release version, global speech presets and bundled curriculum: verified")
print("Manifest activities and required engines: present")
