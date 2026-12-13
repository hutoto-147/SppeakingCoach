package com.example.speakingcoach;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.graphics.*;
import android.view.View;
import android.widget.*;
public class VisualEnglishActivity extends Activity {
    private static final String[] WORDS={"above","below","to the left of","to the right of","inside","on"};
    private static final String[] OBJECTS={"circle","triangle","star","square"};
    private int index, score; private boolean answered;
    @Override protected void onCreate(Bundle b){super.onCreate(b);if(b!=null){index=b.getInt("index");score=b.getInt("score");answered=b.getBoolean("answered");}render();}
    @Override protected void onSaveInstanceState(Bundle b){b.putInt("index",index);b.putInt("score",score);b.putBoolean("answered",answered);super.onSaveInstanceState(b);}
    private void render(){LinearLayout p=Ui.page(this);Ui.add(p,Ui.title(this,"Visual English",25));Ui.add(p,Ui.text(this,"A1–A2 · Learn spatial prepositions from pictures.",13,Ui.MUTED,false));Ui.gap(p,12);
        if(index>=24){Ui.add(p,Ui.title(this,score+" / 24",30));Button restart=Ui.button(this,"Restart",true);restart.setOnClickListener(v->{index=score=0;answered=false;render();});Ui.add(p,restart);return;}
        int relation=(index*5+index/6)%6, shape=index/6;Ui.add(p,Ui.progress(this,24,index+1,Ui.BLUE));Scene scene=new Scene(this,relation,shape);scene.setContentDescription("Spatial relationship diagram");p.addView(scene,new LinearLayout.LayoutParams(-1,Ui.dp(this,220)));Ui.add(p,Ui.english(this,"The "+OBJECTS[shape]+" is ___ the box.",19,Ui.INK,true));
        for(int i=0;i<6;i++){final int choice=(i+index)%6;Button b=Ui.button(this,WORDS[choice],false);b.setEnabled(!answered);b.setOnClickListener(v->{if(answered)return;answered=true;if(choice==relation)score++;render();});Ui.add(p,b);}
        if(answered){Ui.add(p,Ui.english(this,"The "+OBJECTS[shape]+" is "+WORDS[relation]+" the box.",16,Ui.GREEN,true));Button next=Ui.button(this,"Next picture",true);next.setOnClickListener(v->{index++;if(index==24)LearningHistory.record(this,"visual_english","Prepositions",score*100/24);answered=false;render();});Ui.add(p,next);}}
    private static class Scene extends View {final int relation,shape;final Paint paint=new Paint(3);Scene(Context c,int r,int s){super(c);relation=r;shape=s;}
        @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);canvas.save();float scale=Math.min(getWidth()/320f,getHeight()/220f);canvas.translate((getWidth()-320*scale)/2,(getHeight()-220*scale)/2);canvas.scale(scale,scale);paint.setColor(0xffe8f0ff);canvas.drawRoundRect(0,0,320,220,18,18,paint);paint.setColor(0xff375c92);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(4);canvas.drawRoundRect(115,90,205,150,5,5,paint);paint.setStyle(Paint.Style.FILL);float[][] points={{160,50},{160,185},{75,120},{245,120},{160,120},{160,72}};float x=points[relation][0],y=points[relation][1];paint.setColor(0xffe88a39);if(shape==0)canvas.drawCircle(x,y,18,paint);else if(shape==3)canvas.drawRect(x-18,y-18,x+18,y+18,paint);else {Path path=new Path();int n=shape==1?3:10;for(int i=0;i<n;i++){double a=-Math.PI/2+2*Math.PI*i/n;float r=shape==2&&i%2==1?8:18;float px=x+(float)Math.cos(a)*r,py=y+(float)Math.sin(a)*r;if(i==0)path.moveTo(px,py);else path.lineTo(px,py);}path.close();canvas.drawPath(path,paint);}canvas.restore();}
    }
}
