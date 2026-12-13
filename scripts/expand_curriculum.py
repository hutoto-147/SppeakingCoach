"""Extend the original curriculum without renumbering existing progress IDs."""
import json, random
from pathlib import Path
A=Path(__file__).resolve().parents[1]/'app/src/main/assets'
P=A/'b1_c1_curriculum.json'
c=json.loads(P.read_text()); c['sessions']=[s for s in c['sessions'] if s['term']<=6]; c['weeks']=[w for w in c['weeks'] if w['term']<=6]; c['terms']=[t for t in c['terms'] if t['id']<=6]
# Topic | target grammar | model sentence with blank | answer | distractors | six words with translations | contextual sentence
rows='''Introductions|be: am/is/are|I ___ a student.|am|is,are,be|name:نام,student:دانشجو,teacher:معلم,friend:دوست,city:شهر,country:کشور|My name is Mina and I live in Tehran.
Family|possessive adjectives|This is ___ sister. I love her.|my|me,I,mine|mother:مادر,father:پدر,sister:خواهر,brother:برادر,parents:والدین,child:کودک|My brother is ten years old.
Numbers and age|how old|How old ___ you?|are|is,am,be|one:یک,ten:ده,twenty:بیست,age:سن,number:عدد,year:سال|Ali is twenty years old.
Classroom|a/an|This is ___ apple.|an|a,the two,are|book:کتاب,pen:خودکار,desk:میز,chair:صندلی,apple:سیب,bag:کیف|There is a blue pen on my desk.
Home|there is/are|There ___ two rooms.|are|is,am,be|room:اتاق,kitchen:آشپزخانه,door:در,window:پنجره,bed:تخت,house:خانه|Our kitchen has a small window.
Daily routine|present simple|She ___ at seven.|gets up|get up,getting up,getted up|morning:صبح,breakfast:صبحانه,work:کار,sleep:خوابیدن,evening:عصر,clock:ساعت|I eat breakfast at eight.
Food|like + noun|He ___ rice.|likes|like,liking,liked to|rice:برنج,bread:نان,milk:شیر,egg:تخم مرغ,cheese:پنیر,soup:سوپ|We have soup for lunch.
Drinks|would like|I ___ like some tea.|would|am,have,do|tea:چای,coffee:قهوه,water:آب,juice:آبمیوه,cup:فنجان,glass:لیوان|Sara orders a cup of tea.
Shopping|how much|How much ___ this shirt?|is|are,am,be|shirt:پیراهن,price:قیمت,shop:فروشگاه,money:پول,cheap:ارزان,buy:خریدن|The shirt costs ten dollars.
Colors|adjective before noun|It is a ___ bag.|red|reds,redly,red is|red:قرمز,blue:آبی,green:سبز,black:سیاه,white:سفید,yellow:زرد|My school bag is blue.
Days and time|on/at|We meet ___ Monday.|on|at,in,to|Monday:دوشنبه,Friday:جمعه,week:هفته,today:امروز,tomorrow:فردا,hour:ساعت|The class starts at nine on Monday.
Abilities|can + base verb|She can ___ well.|swim|swims,swimming,to swim|swim:شنا کردن,run:دویدن,read:خواندن,write:نوشتن,sing:آواز خواندن,dance:رقصیدن|Reza can swim but he cannot dance.
Places|prepositions of place|The bank is next ___ the shop.|to|at,on,from|bank:بانک,park:پارک,school:مدرسه,street:خیابان,hospital:بیمارستان,market:بازار|The park is near the school.
Directions|imperatives|___ left at the bank.|Turn|Turns,Turning,To turn|left:چپ,right:راست,straight:مستقیم,corner:گوشه,road:جاده,bridge:پل|Walk straight and turn right.
Transport|by + transport|I go to work ___ bus.|by|on a,at,with a|bus:اتوبوس,train:قطار,car:ماشین,taxi:تاکسی,ticket:بلیط,station:ایستگاه|The bus leaves at eight.
Weather|it is|___ is cold today.|It|They,We,There are|cold:سرد,hot:گرم,rain:باران,snow:برف,wind:باد,sun:خورشید|It is sunny but cold today.
Clothes|plural nouns|These ___ are new.|shoes|shoe,shoed,shoe is|shoes:کفش,coat:کت,hat:کلاه,dress:لباس,jeans:شلوار جین,socks:جوراب|I wear a warm coat in winter.
Hobbies|like + ing|I like ___ books.|reading|reads,readed,to reading|music:موسیقی,film:فیلم,game:بازی,painting:نقاشی,sport:ورزش,reading:مطالعه|Nina likes playing games after school.
Animals|has/have|A cat ___ four legs.|has|have,having,are|cat:گربه,dog:سگ,bird:پرنده,fish:ماهی,horse:اسب,leg:پا|The bird has a small nest.
Body|this/these|___ are my hands.|These|This,That is,It|hand:دست,head:سر,eye:چشم,ear:گوش,nose:بینی,foot:پا|I have two hands and two feet.
Jobs|do/does|Where ___ your father work?|does|do,is,has|doctor:پزشک,nurse:پرستار,driver:راننده,cook:آشپز,office:دفتر,job:شغل|My mother works in a hospital.
Free time|frequency adverbs|I ___ play football on Fridays.|usually|usual,am usual,using|often:اغلب,always:همیشه,never:هرگز,sometimes:گاهی,weekend:آخر هفته,football:فوتبال|We often visit friends on Friday.
Requests|can I|___ I open the window?|Can|Am,Have,Does|please:لطفاً,help:کمک,open:باز کردن,close:بستن,wait:صبر کردن,thank:تشکر|Can I have a glass of water, please?
Plans|going to|I am going ___ visit my aunt.|to|for,at,with|visit:دیدن,aunt:خاله,plan:برنامه,trip:سفر,holiday:تعطیلات,meet:ملاقات|We are going to visit our aunt tomorrow.
Past weekend|past simple|We ___ a film yesterday.|watched|watch,watching,have watch|yesterday:دیروز,weekend:آخر هفته,film:فیلم,visit:دیدار,walk:پیاده روی,stay:ماندن|We watched a comedy on Saturday.
Travel experiences|irregular past|She ___ to Tabriz last week.|went|go,goed,going|journey:سفر,hotel:هتل,luggage:چمدان,airport:فرودگاه,flight:پرواز,arrive:رسیدن|Her flight arrived at noon.
Restaurant|some/any|Do you have ___ soup?|any|a,an,many|menu:منو,order:سفارش,meal:وعده,waiter:پیشخدمت,bill:صورتحساب,dessert:دسر|The waiter brings the menu first.
Health|should|You ___ rest if you feel ill.|should|are,have,should to|fever:تب,cough:سرفه,rest:استراحت,medicine:دارو,clinic:درمانگاه,pain:درد|The doctor tells Amir to rest.
Comparisons|comparative|This train is ___ than the bus.|faster|fastest,more fast,fastly|fast:سریع,slow:کند,heavy:سنگین,light:سبک,near:نزدیک,far:دور|The train is faster but more expensive.
City guide|superlative|This is the ___ park in town.|largest|larger,large,more large|museum:موزه,square:میدان,library:کتابخانه,theatre:تئاتر,centre:مرکز,building:ساختمان|The museum closes at five.
Appointments|present continuous future|I ___ the dentist tomorrow.|am seeing|see yesterday,seeing,am see|appointment:قرار,dentist:دندانپزشک,calendar:تقویم,available:در دسترس,cancel:لغو,reschedule:تغییر زمان|My appointment is at ten on Tuesday.
Housework|have to|We ___ to clean the kitchen.|have|has,are,must|clean:تمیز کردن,wash:شستن,tidy:مرتب کردن,floor:کف,laundry:لباسشویی,dishes:ظرف ها|I wash the dishes after dinner.
Cooking|countable and uncountable|How ___ flour do we need?|much|many,few,several|flour:آرد,sugar:شکر,salt:نمک,oil:روغن,recipe:دستور پخت,bowl:کاسه|Add two eggs and a little salt.
Shopping online|too/enough|These shoes are ___ small.|too|enough,very much,many|size:اندازه,return:مرجوع کردن,delivery:تحویل,parcel:بسته,receipt:رسید,refund:بازپرداخت|The parcel arrived on Wednesday.
Phone calls|could|___ you repeat that, please?|Could|Are,Have,Did to|message:پیام,call:تماس,repeat:تکرار,signal:آنتن,number:شماره,answer:پاسخ|Please leave a message after the tone.
Learning|because|I study English ___ I need it for work.|because|but to,although of,so that of|practice:تمرین,lesson:درس,improve:بهبود,remember:به خاطر سپردن,mistake:اشتباه,language:زبان|I practise English for twenty minutes daily.
Life changes|used to|I ___ to live in a small town.|used|use,using,was use|move:نقل مکان,change:تغییر,neighbour:همسایه,village:روستا,habit:عادت,childhood:کودکی|We moved to the city two years ago.
Experiences|present perfect|I have never ___ sushi.|tried|try,trying,tries|experience:تجربه,abroad:خارج,ever:تا به حال,never:هرگز,already:قبلاً,yet:هنوز|Sara has visited three countries.
Stories|past continuous|I ___ reading when you called.|was|were,am,have|story:داستان,suddenly:ناگهان,while:در حالی که,noise:صدا,happen:رخ دادن,phone:تلفن|I was cooking when the lights went out.
Future predictions|will|I think it ___ rain tomorrow.|will|is,has,will to|forecast:پیش بینی,cloud:ابر,storm:طوفان,temperature:دما,weather:هوا,umbrella:چتر|The forecast says it will rain tonight.
Invitations|would you like|Would you like ___ join us?|to|for,at,joining|invite:دعوت,party:مهمانی,guest:مهمان,accept:پذیرفتن,decline:رد کردن,celebrate:جشن گرفتن|We are having a party on Friday.
Work|must/must not|You ___ wear a helmet here.|must|must to,are must,have|meeting:جلسه,manager:مدیر,rule:قانون,helmet:کلاه ایمنی,task:وظیفه,shift:شیفت|Staff must arrive before nine.
Money|first conditional|If I save enough, I ___ buy a bike.|will|would to,am,have|save:پس انداز,spend:خرج کردن,budget:بودجه,earn:درآمد داشتن,borrow:قرض گرفتن,lend:قرض دادن|I save a little money every week.
Environment|should not|We should not ___ water.|waste|wastes,wasting,to waste|recycle:بازیافت,plastic:پلاستیک,waste:هدر دادن,energy:انرژی,pollution:آلودگی,bin:سطل|We recycle paper at home.
News|reported statements|He said he ___ tired.|was|are,be,were|news:خبر,report:گزارش,event:رویداد,article:مقاله,headline:تیتر,interview:مصاحبه|The report says the road is closed.
Technology|relative clauses|A charger is a device ___ gives power.|that|who,where,when|device:دستگاه,charger:شارژر,screen:صفحه,keyboard:صفحه کلید,download:بارگیری,password:رمز|My phone needs a new charger.
Opinions|although|___ it was expensive, I bought it.|Although|Because of,Despite of,However of|opinion:نظر,agree:موافق بودن,reason:دلیل,choice:انتخاب,prefer:ترجیح دادن,advantage:مزیت|I prefer trains because they are comfortable.
Goals|want to|I want ___ speak more clearly.|to|for,at,with|goal:هدف,progress:پیشرفت,skill:مهارت,effort:تلاش,success:موفقیت,challenge:چالش|My goal is to speak English every day.'''.splitlines()
assert len(rows)==48

def q(prompt,ans,wrong,ex,seed):
    opts=[ans]+wrong; random.Random(seed).shuffle(opts); return dict(prompt=prompt,options=opts,correctIndex=opts.index(ans),explanation=ex)
for i,row in enumerate(rows):
    topic,grammar,cloze,answer,wrong,words,context=row.split('|'); term=7+i//12; week=i%12+1; level='A1' if i<24 else 'A2'; vocab=[dict(word=w.split(':')[0],meaning=w.split(':')[1],example='Topic: '+topic+' · '+w.split(':')[0]) for w in words.split(',')]; sentence=cloze.replace('___',answer); ids=[]
    for day,kind in enumerate(['grammar','vocabulary','listening','speaking','reading_writing','review'],1):
        sid=(term-1)*72+(week-1)*6+day; ids.append(sid); v=vocab[(day-1)%6]; others=[x for x in vocab if x!=v]; quiz=[q(cloze,answer,wrong.split(','),'ساختار هدف: '+grammar+'؛ '+sentence,sid),q('Which word means «'+v['meaning']+'»?',v['word'],[x['word'] for x in others[:3]],v['word']+' = '+v['meaning'],sid+1),q('Which sentence did you hear or read?',context,[sentence,'I do not know the answer.','They are at the airport now.'],'جمله نمونه: '+context,sid+2)]
        c['sessions'].append(dict(id=sid,term=term,month=(week-1)//4+1,week=week,day=day,level=level,kind=kind,kindFa=['گرامر','واژگان','شنیدار','مکالمه','خواندن و نوشتن','مرور'][day-1],title=topic+' · '+kind.replace('_',' ').title(),weekTitle=topic,goal='تمرین کاربردی '+topic+' با ساختار '+grammar,grammarTitle=grammar,lessonText=['جمله نمونه را بخوان و جای خالی را کامل کن.','واژه‌ها را مرور کن و با هر واژه جمله بساز.','ابتدا به جمله‌ها گوش بده و سپس متن را بررسی کن.','با جمله‌های کوتاه درباره موضوع صحبت کن.','متن را بخوان و یک پاسخ شخصی بنویس.','بدون نگاه به نمونه‌ها، ساختار و واژه‌ها را مرور کن.'][day-1]+'\n'+sentence,form=grammar,examples=[sentence,context],vocabulary=vocab if day==2 else [v,others[0]],dialogue='A: Can you give me an example about '+topic.lower()+'?\nB: '+context+'\nA: Thank you. Can you say that again?\nB: '+sentence,reading=context+' '+sentence+' Read both examples and think about how they relate to the topic: '+topic+'.',speakingPrompt='Talk about '+topic.lower()+'. Use '+grammar+' and the word '+v['word']+'.',writingPrompt='Write '+str(2 if level=='A1' else 4)+' sentences about '+topic.lower()+'. Include '+v['word']+' and '+others[0]['word']+'.',targetPhrase=sentence,quiz=quiz,durationMinutes=15))
    c['weeks'].append(dict(id=(term-1)*12+week,term=term,week=week,month=(week-1)//4+1,title=topic,goal='تمرین '+topic,level=level,sessions=ids))
for t in range(7,11): c['terms'].append(dict(id=t,title=['A1 · Essentials','A1 · Everyday English','A2 · Practical English','A2 · Independence'][t-7],months=f'{(t-7)*3+1}–{(t-6)*3}',goal='آموزش پایه و تمرین روزانه',weeks=list(range((t-1)*12+1,t*12+1))))
order=[7,8,9,10,1,2,3,4,5,6]; c['terms'].sort(key=lambda t:order.index(t['id']))
for i,t in enumerate(c['terms']): t['months']=f'{i*3+1}–{i*3+3}'
c.update(track='A1-C1',title='English Coach · A1 to C1',description='720 daily sessions across 10 terms and 120 weeks.')
P.write_text(json.dumps(c,ensure_ascii=False,indent=2))
