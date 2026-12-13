"""Build a curated offline English audio pack for female and male eSpeak voices.

The full APK gets a compact but useful bank of the most frequently played items.
Long-tail/free-form text continues to use the device's configured TTS engine.
SHA-256 filenames exactly match SpeechHelper.playAsset().
"""
import argparse
import concurrent.futures
import hashlib
import json
import pathlib
import re
import subprocess

ROOT = pathlib.Path(__file__).resolve().parents[1] / "app" / "src" / "main" / "assets"
MAX_CHARS = 420
MAX_UNIQUE_CLIPS = 1800
PRIORITY = {
    "word": 110, "dialogue": 105, "speakingPrompt": 100, "audioText": 98,
    "targetPhrase": 95, "example": 92, "reading": 88, "en": 85,
    "prompt": 80, "passage": 72, "phrases": 70, "examples": 68,
    "conversation": 65, "writingPrompt": 60, "lessonText": 55,
    "title": 35, "subtitle": 25, "goal": 20, "tip": 15,
}
clips = {}


def add_text(value, priority):
    if not isinstance(value, str):
        return
    value = value.strip()
    if not value or len(value) > MAX_CHARS:
        return
    letters = re.findall(r"[A-Za-z]", value)
    if len(letters) < 2:
        return
    if sum(1 for ch in value if ord(ch) < 128) / max(1, len(value)) < 0.9:
        return
    clips[value] = max(priority, clips.get(value, 0))


def visit(value):
    if isinstance(value, dict):
        for key, child in value.items():
            priority = PRIORITY.get(key)
            if priority:
                if isinstance(child, str):
                    add_text(child, priority)
                elif isinstance(child, list):
                    for item in child:
                        add_text(item, priority)
            visit(child)
    elif isinstance(value, list):
        for child in value:
            visit(child)


for path in ROOT.glob("*.json"):
    data = json.loads(path.read_text(encoding="utf-8"))
    visit(data)
    if path.name == "stories.json":
        for story in data:
            add_text(story["reading"], 125)

for phrase in [
    "What would you change about your daily routine?", "How would you practise this skill next week?", "What would you do differently on your next trip?", "How would you resolve a disagreement in your team?", "How would you reduce the disadvantages of this technology?", "Summarise your ideal weekday and one practical next step.", "Summarise what you learned and your next learning goal.", "Summarise the lesson from your trip and give one travel tip.", "Summarise your advice for effective teamwork.", "Summarise how this technology helps you and one responsible habit.",
    "ship", "sheep", "live", "leave", "full", "fool", "pull", "pool", "bed", "bad", "pen", "pan", "thin", "tin", "three", "tree", "then", "den", "vest", "west", "vine", "wine", "light", "right", "rice", "lice", "fan", "van", "safe", "save", "sip", "zip", "cheap", "jeep", "cap", "cab", "coat", "goat", "bet", "bat",
    "Good morning. Today, we are going to practise a useful English conversation. Listen carefully and repeat the key expressions.",
    "Could you give me a specific example?", "Why is this important to you?",
    "What is one possible challenge or disadvantage?", "What is the main reason behind your view?",
    "What would you do if your first plan did not work?",
    "To summarise, what is your main point and one practical next step?",
    "Please speak clearly and naturally.",
    "Good morning. How are you today?",
    "Could you please repeat that more slowly?",
    "I would like to order a cup of coffee.",
    "I am learning English every day.",
    "Practice makes progress.",
    "I visited a beautiful city last summer.",
    "I enjoy learning about different cultures.",
    "The journey was long, but it was worth it.",
    "Teamwork helps us solve difficult problems.",
    "Technology has changed the way we communicate.",
    "In my opinion, privacy is very important.",
]:
    add_text(phrase, 120)

parser = argparse.ArgumentParser()
parser.add_argument("--limit", type=int, default=MAX_UNIQUE_CLIPS)
args = parser.parse_args()
selected = sorted(clips.items(), key=lambda item: (-item[1], len(item[0]), item[0]))[:max(1, args.limit)]
texts = [text for text, _ in selected]

for gender in ("male", "female"):
    (ROOT / "audio" / gender).mkdir(parents=True, exist_ok=True)


def generate(task):
    gender, text = task
    digest = hashlib.sha256(text.encode("utf-8")).hexdigest()
    output = ROOT / "audio" / gender / (digest + ".mp3")
    if output.exists() and output.stat().st_size > 100:
        return output.stat().st_size
    voice = "f3" if gender == "female" else "m3"
    wav = subprocess.run(
        ["espeak", "-v", "en-us+" + voice, "-s", "155", "--stdout", "--stdin"],
        input=text.encode("utf-8"), stdout=subprocess.PIPE, check=True
    ).stdout
    subprocess.run(
        ["lame", "--silent", "-m", "m", "-b", "24", "-", str(output)],
        input=wav, check=True
    )
    return output.stat().st_size


jobs = [(gender, text) for text in texts for gender in ("male", "female")]
with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
    sizes = list(pool.map(generate, jobs))
print("Unique English clips:", len(texts))
print("Generated male/female clips:", len(jobs))
print("Audio bytes:", sum(sizes))
print("Audio MB:", round(sum(sizes) / (1024 * 1024), 1))
