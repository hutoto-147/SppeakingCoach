package com.example.speakingcoach;
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.*;
import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.android.RecognitionListener;
import org.vosk.android.SpeechService;
import org.vosk.android.StorageService;

public class OfflineSpeechActivity extends Activity implements RecognitionListener {
    private Model model; private SpeechService service; private TextView status; private EditText transcript; private Button start,stop; private boolean closed, recording; private String expected; private SpeechHelper speech;
    @Override public void onCreate(Bundle b){super.onCreate(b);expected=getIntent().getStringExtra("expected");speech=new SpeechHelper(this);LinearLayout p=Ui.page(this);Ui.add(p,Ui.title(this,"Offline Speaking & Shadowing",23));Ui.add(p,Ui.text(this,"Vosk · recognition runs on this device. Transcript matching is not a phoneme or accent score.",13,Ui.MUTED,false));if(expected!=null&&!expected.isEmpty()){Ui.add(p,Ui.english(this,expected,19,Ui.INK,true));Button play=Ui.button(this,"Listen to reference",false);play.setOnClickListener(v->speech.speak(expected));Ui.add(p,play);}status=Ui.text(this,"Preparing offline speech model…",14,Ui.MUTED,false);Ui.add(p,status);transcript=new EditText(this);transcript.setHint("Recognized speech / edit transcript");transcript.setTextColor(Ui.resolveTextColor(this,Ui.INK));Ui.add(p,transcript);start=Ui.button(this,"Start microphone",true);start.setEnabled(false);start.setOnClickListener(v->{if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},72);else begin();});Ui.add(p,start);stop=Ui.button(this,"Stop",false);stop.setEnabled(false);stop.setOnClickListener(v->stopRecording());Ui.add(p,stop);Button done=Ui.button(this,"Use transcript / compare",true);done.setOnClickListener(v->{if(recording){status.setText("Stop recording first.");return;}String text=transcript.getText().toString().trim();if(expected!=null&&!expected.isEmpty()){status.setText("Reference word match: "+WordMatch.percent(expected,text)+"% (transcript only)");}if(getIntent().getBooleanExtra("return_text",false)){setResult(RESULT_OK,new Intent().putExtra("transcript",text));finish();}});Ui.add(p,done);StorageService.unpack(this,"vosk-model","vosk-model",m->{if(closed){m.close();return;}model=m;status.setText("Offline model ready");start.setEnabled(true);},e->{if(!closed)status.setText("Model unavailable: "+e.getMessage());});}
    private void begin(){if(model==null||recording)return;speech.stop();try{if(service!=null){service.shutdown();service=null;}service=new SpeechService(new Recognizer(model,16000.0f),16000.0f);recording=true;start.setEnabled(false);stop.setEnabled(true);status.setText("Listening…");service.startListening(this);}catch(Exception e){recording=false;start.setEnabled(true);stop.setEnabled(false);status.setText("Microphone error: "+e.getMessage());}}
    private void stopRecording(){if(service!=null)service.stop();recording=false;start.setEnabled(model!=null);stop.setEnabled(false);status.setText("Stopped · check the transcript");}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==72&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)begin();else status.setText("Microphone permission denied; you can type instead.");}
    private void append(String json){if(closed)return;try{String t=new JSONObject(json).optString("text").trim();if(!t.isEmpty()){String old=transcript.getText().toString().trim();transcript.setText(old.isEmpty()?t:old+" "+t);}}catch(Exception ignored){}}
    @Override public void onPartialResult(String h){if(!closed&&recording)status.setText("Listening…");}
    @Override public void onResult(String h){append(h);}
    @Override public void onFinalResult(String h){append(h);}
    @Override public void onError(Exception e){if(!closed){stopRecording();status.setText("Recognition error: "+e.getMessage());}}
    @Override public void onTimeout(){if(!closed)stopRecording();}
    @Override protected void onStop(){if(recording)stopRecording();if(speech!=null)speech.stop();super.onStop();}
    @Override protected void onDestroy(){closed=true;if(service!=null){service.shutdown();service=null;}if(model!=null)model.close();if(speech!=null)speech.shutdown();super.onDestroy();}
}
