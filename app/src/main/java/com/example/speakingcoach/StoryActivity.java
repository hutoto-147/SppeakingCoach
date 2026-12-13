package com.example.speakingcoach;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class StoryActivity extends Activity {
 private JSONArray stories; private SpeechHelper speech;
 @Override public void onCreate(Bundle b){super.onCreate(b);speech=new SpeechHelper(this);try(InputStream in=getAssets().open("stories.json");ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);stories=new JSONArray(new String(out.toByteArray(),StandardCharsets.UTF_8));}catch(Exception e){stories=new JSONArray();}picker();}
 private void picker(){LinearLayout p=Ui.page(this);Ui.add(p,Ui.title(this,"Reading & Shadowing",25));Ui.add(p,Ui.text(this,"Read, listen, repeat aloud, and check comprehension.",14,Ui.MUTED,false));for(int i=0;i<stories.length();i++){JSONObject s=stories.optJSONObject(i);if(s==null)continue;Button b=Ui.button(this,s.optString("level")+" · "+s.optString("title"),false);b.setOnClickListener(v->show(s));Ui.add(p,b);Ui.gap(p,8);}}
 private void show(JSONObject s){LinearLayout p=Ui.page(this);Ui.add(p,Ui.title(this,s.optString("title"),25));String text=s.optString("reading");Ui.add(p,Ui.english(this,text,18,Ui.INK,false));Button listen=Ui.button(this,"Listen to story",true);listen.setOnClickListener(v->speech.speak(text));Ui.add(p,listen);Button repeat=Ui.button(this,"Shadowing · repeat aloud",false);repeat.setOnClickListener(v->{Intent i=new Intent(this,OfflineSpeechActivity.class);i.putExtra("expected",text);startActivity(i);});Ui.add(p,repeat);Ui.gap(p,16);Ui.add(p,Ui.title(this,s.optString("prompt"),18));TextView result=Ui.text(this,"",14,Ui.INK,true);JSONArray options=s.optJSONArray("options");if(options!=null)for(int i=0;i<options.length();i++){final int choice=i;Button b=Ui.button(this,options.optString(i),false);b.setOnClickListener(v->result.setText(choice==s.optInt("correctIndex")?"Correct!":"Try again. Read the passage for evidence."));Ui.add(p,b);}Ui.add(p,result);Button more=Ui.button(this,"All stories",false);more.setOnClickListener(v->picker());Ui.add(p,more);}
 @Override protected void onStop(){if(speech!=null)speech.stop();super.onStop();}
 @Override protected void onDestroy(){if(speech!=null)speech.shutdown();super.onDestroy();}
}
