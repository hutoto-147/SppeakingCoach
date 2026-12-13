package com.example.speakingcoach;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import java.util.Random;
public class SoundContrastActivity extends Activity {
    private static final String[][] PAIRS = {{"ship","sheep","/ɪ/ vs /iː/"},{"live","leave","/ɪ/ vs /iː/"},{"full","fool","/ʊ/ vs /uː/"},{"pull","pool","/ʊ/ vs /uː/"},{"bed","bad","/ɛ/ vs /æ/"},{"pen","pan","/ɛ/ vs /æ/"},{"thin","tin","/θ/ vs /t/"},{"three","tree","/θ/ vs /t/"},{"then","den","/ð/ vs /d/"},{"vest","west","/v/ vs /w/"},{"vine","wine","/v/ vs /w/"},{"light","right","/l/ vs /r/"},{"rice","lice","/r/ vs /l/"},{"fan","van","/f/ vs /v/"},{"safe","save","/f/ vs /v/"},{"sip","zip","/s/ vs /z/"},{"cheap","jeep","/tʃ/ vs /dʒ/"},{"cap","cab","/p/ vs /b/"},{"coat","goat","/k/ vs /g/"},{"bet","bat","/ɛ/ vs /æ/"}};
    private SpeechHelper speech; private int index, correct, target; private boolean answered, played; private final Random random=new Random();
    @Override protected void onCreate(Bundle state){super.onCreate(state);speech=new SpeechHelper(this); if(state!=null){index=state.getInt("index");correct=state.getInt("correct");target=state.getInt("target");answered=state.getBoolean("answered");played=state.getBoolean("played");}else target=random.nextInt(2);render();}
    @Override protected void onSaveInstanceState(Bundle out){out.putInt("index",index);out.putInt("correct",correct);out.putInt("target",target);out.putBoolean("answered",answered);out.putBoolean("played",played);super.onSaveInstanceState(out);}
    private void render(){LinearLayout p=Ui.page(this);Ui.add(p,Ui.title(this,"Sound contrasts",25));Ui.add(p,Ui.text(this,"Listen and identify the word. This measures listening discrimination, not pronunciation accuracy.",13,Ui.MUTED,false));Ui.gap(p,12);
        if(index>=PAIRS.length){Ui.add(p,Ui.title(this,correct+" / "+PAIRS.length,30));Button restart=Ui.button(this,"Try again",true);restart.setOnClickListener(v->{index=correct=0;target=random.nextInt(2);answered=played=false;render();});Ui.add(p,restart);return;}
        String[] pair=PAIRS[index];Ui.add(p,Ui.progress(this,PAIRS.length,index+1,Ui.BLUE));Ui.add(p,Ui.title(this,pair[2],22));Button listen=Ui.button(this,"Listen to the mystery word",true);listen.setOnClickListener(v->{played=true;speech.speak(pair[target]);});Ui.add(p,listen);TextView feedback=Ui.text(this,answered?"Answer: "+pair[target]:"",16,Ui.INK,true);
        for(int i=0;i<2;i++){final int choice=i;Button b=Ui.button(this,pair[i],false);b.setEnabled(!answered);b.setOnClickListener(v->{if(answered)return;if(!played){feedback.setText("Listen first.");return;}answered=true;if(choice==target)correct++;render();});Ui.add(p,b);}
        Ui.add(p,feedback);if(answered){for(int i=0;i<2;i++){final String word=pair[i];Button sample=Ui.button(this,"Listen: "+word,false);sample.setOnClickListener(v->speech.speak(word));Ui.add(p,sample);}Button next=Ui.button(this,"Next",true);next.setOnClickListener(v->{index++;if(index==PAIRS.length)LearningHistory.record(this,"sound_contrasts","Listening",correct*100/PAIRS.length);target=random.nextInt(2);answered=played=false;render();});Ui.add(p,next);}}
    @Override protected void onStop(){if(speech!=null)speech.stop();super.onStop();}
    @Override protected void onDestroy(){if(speech!=null)speech.shutdown();super.onDestroy();}
}
