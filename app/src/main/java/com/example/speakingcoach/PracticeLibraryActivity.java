package com.example.speakingcoach;
import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class PracticeLibraryActivity extends Activity {
    private JSONArray cards; private final List<JSONObject> deck=new ArrayList<>(); private int index; private SpeechHelper speech; private SharedPreferences review;
    private String level="A1";
    @Override public void onCreate(Bundle b){super.onCreate(b); speech=new SpeechHelper(this); review=getSharedPreferences("flash_review_v1",MODE_PRIVATE); if(b!=null)level=b.getString("level","A1"); try(InputStream in=getAssets().open("flashcards.json"); ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);cards=new JSONArray(new String(out.toByteArray(),StandardCharsets.UTF_8));}catch(Exception e){cards=new JSONArray();} renderPicker();}
    private void renderPicker(){LinearLayout p=Ui.page(this);Ui.add(p,Ui.title(this,"Vocabulary Trainer",24));Ui.add(p,Ui.text(this,"مرور فعال واژه‌ها؛ ابتدا معنی را حدس بزن، سپس پاسخ را ببین. مرور بعدی بر اساس نتیجه تنظیم می‌شود.",13,Ui.MUTED,false)); for(String l:new String[]{"A1","A2","B1","B2","C1"}){Button b=Ui.button(this,l+" · Review due cards",false);b.setOnClickListener(v->{level=l;loadDeck();renderCard();});Ui.add(p,b);Ui.gap(p,8);} }
    private String key(JSONObject c){return c.optString("level")+"|"+c.optString("word");}
    private void loadDeck(){deck.clear();index=0;long now=System.currentTimeMillis();for(int i=0;i<cards.length();i++){JSONObject c=cards.optJSONObject(i);if(c!=null&&c.optString("level").startsWith(level)&&review.getLong(key(c)+".due",0)<=now)deck.add(c);} Collections.sort(deck,(a,b)->Long.compare(review.getLong(key(a)+".due",0),review.getLong(key(b)+".due",0)));if(deck.size()>20)deck.subList(20,deck.size()).clear();}
    private void renderCard(){LinearLayout p=Ui.page(this);Ui.add(p,Ui.title(this,level+" · Flashcards",24));if(index>=deck.size()){Ui.add(p,Ui.text(this,"No more cards in this review session.",16,Ui.GREEN,true));Button b=Ui.button(this,"Choose level",true);b.setOnClickListener(v->renderPicker());Ui.add(p,b);return;}JSONObject c=deck.get(index);Ui.add(p,Ui.progress(this,deck.size(),index+1,Ui.BLUE));Ui.add(p,Ui.title(this,c.optString("word"),30));Button listen=Ui.button(this,"Listen",false);listen.setOnClickListener(v->speech.speak(c.optString("word")));Ui.add(p,listen);Button reveal=Ui.button(this,"Reveal meaning",true);Ui.add(p,reveal);LinearLayout details=Ui.column(this);details.setVisibility(android.view.View.GONE);Ui.add(details,Ui.title(this,c.optString("meaning"),20));Ui.add(details,Ui.english(this,c.optString("example"),16,Ui.INK,false));for(boolean good:new boolean[]{false,true}){Button b=Ui.button(this,good?"Remembered":"Need practice",good);b.setOnClickListener(v->{String k=key(c);int stage=good?Math.min(5,review.getInt(k+".stage",0)+1):0;long[] days={0,1,3,7,14,30};long delay=good?days[stage]*86400000L:600000L;review.edit().putInt(k+".stage",stage).putLong(k+".due",System.currentTimeMillis()+delay).apply();index++;renderCard();});Ui.add(details,b);}Ui.add(p,details);reveal.setOnClickListener(v->{details.setVisibility(android.view.View.VISIBLE);reveal.setEnabled(false);});}
    @Override protected void onSaveInstanceState(Bundle b){b.putString("level",level);super.onSaveInstanceState(b);}
    @Override protected void onDestroy(){if(speech!=null)speech.shutdown();super.onDestroy();}
}
