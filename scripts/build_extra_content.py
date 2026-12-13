import json, pathlib, random, re
root=pathlib.Path(__file__).resolve().parents[1]/'app/src/main/assets'
c=json.loads((root/'b1_c1_curriculum.json').read_text()); sessions={s['id']:s for s in c['sessions']}; rng=random.Random(701)
bank={}; flash={}; daily={q['prompt'] for s in sessions.values() for q in s['quiz']}
def question(prompt, correct, pool, s, explanation):
    wrong=list(dict.fromkeys(x for x in pool if x!=correct)); assert len(wrong)>=3
    opts=[correct]+rng.sample(wrong,3); rng.shuffle(opts)
    assert prompt not in daily
    return dict(prompt=prompt,options=opts,correctIndex=opts.index(correct),explanation=explanation,sourceSession=s['id'],sourceTitle=s['weekTitle'])
for t in c['terms']:
    tid=t['id']; weeks=sorted((w for w in c['weeks'] if w['term']==tid),key=lambda w:w['week']); monthly=[]; final=[]
    for w in weeks:
        s=sessions[w['sessions'][1]]; vs=s['vocabulary']; assert len(vs)>=6
        words=[v['word'] for v in vs]; meanings=[v['meaning'] for v in vs];
        for v in vs: flash.setdefault(s['level']+'|'+v['word'],dict(v,level=s['level']))
        weekly=[]
        for i,v in enumerate(vs[:5]):
            weekly.append(question('Choose the Persian meaning of “'+v['word']+'”.',v['meaning'],meanings,s,v['word']+' = '+v['meaning']))
            weekly.append(question('Match this Persian meaning to an English term: '+v['meaning'],v['word'],words,s,v['word']+' = '+v['meaning']))
        bank[f'week:{tid}:{w["week"]}']=weekly
        for v in vs[:5]:
            ex=v['example']; pattern=r'(?<!\w)'+re.escape(v['word'])+r'(?!\w)'; blank=re.sub(pattern,'____',ex,flags=re.I)
            if blank==ex or ex.startswith('Topic:'): blank='Complete the glossary entry: ____ = '+v['meaning']
            monthly.append(question(blank,v['word'],words,s,v['word']+' = '+v['meaning']))
        for v in vs[3:3+(3 if w['week']<=6 else 2)]:
            final.append(question('In the topic '+w['title']+', which definition matches “'+v['word']+'”?',v['meaning'],meanings,s,v['word']+' = '+v['meaning']))
    for m in range(3): bank[f'month:{tid}:{m+1}']=monthly[m*20:(m+1)*20]
    bank[f'term:{tid}:1']=final
(root/'checkpoint_bank.json').write_text(json.dumps(bank,ensure_ascii=False,indent=1))
(root/'flashcards.json').write_text(json.dumps(list(flash.values()),ensure_ascii=False,indent=1))
print(len(bank),sum(map(len,bank.values())),len(flash))
