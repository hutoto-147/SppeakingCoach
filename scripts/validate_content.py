import json
from collections import Counter
from pathlib import Path

root = Path(__file__).resolve().parents[1]

def load(path):
    with path.open(encoding="utf-8") as f:
        return json.load(f)

lessons = load(root / "app/src/main/assets/lessons.json")
assert isinstance(lessons.get("lessons"), list), "lessons.json must contain a lessons array"

assessment = load(root / "app/src/main/assets/placement_test.json")
questions = assessment.get("questions")
assert isinstance(questions, list), "placement_test.json must contain a questions array"
assert len(questions) == 25, f"Expected 25 placement questions, got {len(questions)}"
ids = [q.get("id") for q in questions]
assert len(ids) == len(set(ids)), "Question IDs must be unique"
levels = Counter(q.get("level") for q in questions)
for level in ("A1", "A2", "B1", "B2", "C1"):
    assert levels[level] == 5, f"Expected 5 questions for {level}, got {levels[level]}"
for q in questions:
    options = q.get("options")
    assert isinstance(options, list) and len(options) >= 2, f"Question {q.get('id')} has invalid options"
    idx = q.get("correctIndex")
    assert isinstance(idx, int) and 0 <= idx < len(options), f"Question {q.get('id')} has invalid correctIndex"
    assert q.get("skill") in ("Grammar", "Vocabulary", "Reading", "Listening"), f"Question {q.get('id')} has unknown skill"
    assert q.get("prompt"), f"Question {q.get('id')} has no prompt"
    if q.get("skill") == "Listening":
        assert q.get("audioText"), f"Listening question {q.get('id')} has no audioText"
    if q.get("skill") == "Reading":
        assert q.get("passage"), f"Reading question {q.get('id')} has no passage"

# Every non-framework activity declared in the manifest must have a Java source file.
import xml.etree.ElementTree as ET
manifest = ET.parse(root / "app/src/main/AndroidManifest.xml").getroot()
ns = "{http://schemas.android.com/apk/res/android}"
for activity in manifest.findall(".//activity"):
    name = activity.attrib.get(ns + "name", "")
    if name.startswith("."):
        java_name = name[1:] + ".java"
        assert (root / "app/src/main/java/com/example/speakingcoach" / java_name).exists(), f"Missing Activity source: {java_name}"

print(f"Content validation passed: {len(lessons['lessons'])} legacy lessons, {len(questions)} assessment questions, manifest activities present.")
