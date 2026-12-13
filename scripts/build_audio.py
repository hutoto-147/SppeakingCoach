import json, hashlib, pathlib, subprocess, concurrent.futures
root=pathlib.Path(__file__).resolve().parents[1]/'app/src/main/assets'
texts=set()
def visit(x):
 if isinstance(x,dict):
  for k,v in x.items():
   if k in {'dialogue','conversation','word','en','audioText','speakingPrompt','writingPrompt','reading'} and isinstance(v,str) and v.strip(): texts.add(v)
   if k=='examples' and isinstance(v,list): texts.update(t for t in v if isinstance(t,str) and t.strip())
   visit(v)
 elif isinstance(x,list):
  for v in x: visit(v)
for p in root.glob('*.json'): visit(json.loads(p.read_text()))
texts.update(['How do you organise a typical weekday, and what would you like to improve?', 'What skill are you currently learning, and what has been the most challenging part?', 'Describe a memorable trip and explain what you learned from the experience.', 'What makes teamwork effective, and how do you contribute to a team?', 'Which technology has changed your daily life the most, and why?', 'Could you give me a specific example?', 'Why is this important to you?', 'What is one possible challenge or disadvantage?', 'What is the main reason behind your view?', 'What would you do if your first plan did not work?', 'To summarise, what is your main point and one practical next step?'])
texts.add('Good morning. Today, we are going to practise a useful English conversation. Listen carefully and repeat the key expressions.')
for gender in ['male','female']: (root/'audio'/gender).mkdir(parents=True,exist_ok=True)
def generate(task):
 gender,t=task; p=root/'audio'/gender/(hashlib.sha256(t.encode()).hexdigest()+'.mp3')
 if p.exists() and p.stat().st_size>100: return
 wav=subprocess.run(['espeak','-v','en-us+'+('f3' if gender=='female' else 'm3'),'-s','155','--stdout','--stdin'],input=t.encode(),stdout=subprocess.PIPE,check=True).stdout
 subprocess.run(['lame','--silent','-m','m','-b','32','-',str(p)],input=wav,check=True)
with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool: list(pool.map(generate,[(g,t) for t in sorted(texts) for g in ['male','female']]))
print('Generated',len(texts)*2,'audio files; bytes:',sum(p.stat().st_size for p in (root/'audio').rglob('*.mp3')))
