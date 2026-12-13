package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import org.json.*;

public class JourneyActivity extends Activity {
    private int selected = 0;
    @Override public void onCreate(Bundle state) { super.onCreate(state); selected = state == null ? ProgressStore.startIndex(this) : state.getInt("term"); }
    @Override protected void onSaveInstanceState(Bundle state) { state.putInt("term",selected); super.onSaveInstanceState(state); }
    @Override protected void onResume() { super.onResume(); render(); }
    private void render() {
        LinearLayout page=Ui.tabPage(this,1);
        Ui.add(page,Ui.title(this,"Your English Journey",26));
        Ui.add(page,Ui.text(this,"A1 → C1 · 720 days · 120 weeks · 10 terms",13,Ui.MUTED,false));
        Ui.add(page,Ui.progress(this,720,ProgressStore.completedCourseSessions(this),Ui.GREEN));
        Button report=Ui.button(this,"مشاهده گزارش نمرات و پیشرفت  ←",true);
        report.setOnClickListener(v->startActivity(new Intent(this,ProgressActivity.class)));
        Ui.add(page,report); Ui.gap(page,10);
        LinearLayout badges=Ui.row(this);
        int[] badgeIds={R.drawable.ic_level_a1,R.drawable.ic_level_a2,R.drawable.ic_level_b1,R.drawable.ic_level_b2,R.drawable.ic_level_c1};
        for(int i=0;i<5;i++){
            android.widget.ImageView badge=new android.widget.ImageView(this);
            badge.setImageResource(badgeIds[i]);
            badge.setContentDescription(new String[]{"A1","A2","B1","B2","C1"}[i]);
            LinearLayout holder=Ui.column(this); holder.setGravity(Gravity.CENTER);
            holder.addView(badge,new LinearLayout.LayoutParams(Ui.dp(this,38),Ui.dp(this,38)));
            Ui.add(holder,Ui.text(this,new String[]{"A1","A2","B1","B2","C1"}[i],10,Ui.MUTED,true));
            badges.addView(holder,new LinearLayout.LayoutParams(0,Ui.dp(this,58),1f));
        }
        Ui.add(page,badges);
        LinearLayout levels=Ui.row(this);
        String[] names={"A1","A2","B1","B2","C1"};
        for(int i=0;i<5;i++){ final int n=i*2; Button b=Ui.button(this,names[i],selected/2==i); Ui.addWeighted(levels,b,1); b.setOnClickListener(v->{selected=n;render();}); }
        Ui.add(page,levels);
        LinearLayout terms=Ui.row(this);
        for(int i=0;i<2;i++){final int n=(selected/2)*2+i;Button b=Ui.button(this,"Term "+(n+1),selected==n);Ui.addWeighted(terms,b,1);b.setOnClickListener(v->{selected=n;render();});}
        Ui.add(page,terms);Ui.gap(page,12);
        int term=ProgressStore.TERM_ORDER[selected];
        try {
            JSONObject t=CourseRepository.term(this,term);
            Ui.add(page,Ui.title(this,t.optString("title"),20));
            for(int w=1;w<=12;w++){
                JSONObject week=CourseRepository.week(this,term,w);
                LinearLayout card=Ui.outlinedCard(this);
                Ui.add(card,Ui.text(this,"WEEK "+w+" · "+week.optString("title"),15,Ui.BLUE,true));
                JSONArray ids=week.getJSONArray("sessions");
                for(int d=1;d<=6;d++){
                    final int id=ids.getInt(d-1); boolean done=ProgressStore.courseSessionCompleted(this,id), open=ProgressStore.isCourseSessionUnlocked(this,term,w,d);
                    LinearLayout row=Ui.row(this); row.setGravity(d%4==1?Gravity.START:d%4==3?Gravity.END:Gravity.CENTER);
                    Button node=Ui.button(this,(done?"✓ ":open?"▶ ":"🔒 ")+"Day "+d,open&&!done);
                    node.setEnabled(open||done);node.setAlpha(open||done?1f:.55f);node.setContentDescription("Week "+w+" day "+d+(done?" completed":open?" available":" locked"));
                    node.setOnClickListener(v->{Intent in=new Intent(this,CourseLessonActivity.class);in.putExtra("session_id",id);startActivity(in);});
                    row.addView(node,new LinearLayout.LayoutParams(Ui.dp(this,116),Ui.dp(this,50)));Ui.add(card,row);
                    if(d<6){TextView dots=Ui.text(this,"⋮",19,Ui.MUTED,true);dots.setGravity(Gravity.CENTER);Ui.add(card,dots);}
                }
                final int weekNo=w;Button exam=Ui.button(this,ProgressStore.weekPassed(this,term,w)?"✓ Weekly checkpoint":"★ Weekly checkpoint",false);
                exam.setEnabled(ProgressStore.canTakeWeeklyAssessment(this,term,w)||ProgressStore.weekPassed(this,term,w));exam.setOnClickListener(v->exam("week",term,weekNo));Ui.add(card,exam);Ui.add(page,card);Ui.gap(page,8);
                if(w%4==0){final int month=w/4;Button b=Ui.button(this,"◆ Month "+month+" checkpoint",true);b.setEnabled(ProgressStore.canTakeMonthlyAssessment(this,term,month)||ProgressStore.monthPassed(this,term,month));b.setOnClickListener(v->exam("month",term,month));Ui.add(page,b);}
            }
            Button end=Ui.button(this,"🏆 Term final",true);end.setEnabled(ProgressStore.canTakeTermAssessment(this,term)||ProgressStore.termPassed(this,term));end.setOnClickListener(v->exam("term",term,term));Ui.add(page,end);
        }catch(Exception e){Ui.add(page,Ui.text(this,"Journey unavailable: "+e.getMessage(),14,Ui.ORANGE,false));}
    }
    private void exam(String type,int term,int period){Intent i=new Intent(this,CourseAssessmentActivity.class);i.putExtra("assessment_type",type);i.putExtra("term",term);i.putExtra("period",period);startActivity(i);}
}
