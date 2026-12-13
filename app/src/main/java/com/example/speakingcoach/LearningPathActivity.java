package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import org.json.JSONArray;
import org.json.JSONObject;

public class LearningPathActivity extends Activity {
    private final boolean[] expanded = new boolean[]{true, false, false, false, false, false};
    private boolean firstResume = true;

    @Override protected void onCreate(Bundle state) { super.onCreate(state); render(); }
    @Override protected void onResume() {
        super.onResume();
        if (firstResume) firstResume = false;
        else render();
    }

    private void render() {
        LinearLayout page = Ui.page(this);
        int completed = ProgressStore.completedCourseSessions(this);
        LinearLayout hero = Ui.card(this, Ui.NAVY);
        hero.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF376AA2, 22));
        Ui.add(hero, Ui.text(this, "YOUR LEARNING JOURNEY", 11, 0xFFBFD7FF, true));
        Ui.gap(hero, 7);
        Ui.add(hero, Ui.text(this, "B1  →  C1", 27, Ui.WHITE, true));
        Ui.gap(hero, 5);
        Ui.add(hero, Ui.text(this, "۹ ماه تا B2 + ۹ ماه تا C1 · ۶ ترم · ۷۲ هفته · ۴۳۲ جلسه", 12, 0xFFE3EDFF, false));
        Ui.gap(hero, 12);
        Ui.add(hero, Ui.progress(this, 432, completed, Ui.GREEN));
        Ui.gap(hero, 5);
        Ui.add(hero, Ui.text(this, completed + " / 432 sessions completed", 12, 0xFFE3EDFF, false));
        Ui.add(page, hero);
        Ui.gap(page, 15);

        if (!ProgressStore.hasPlacement(this)) {
            LinearLayout notice = Ui.card(this, 0xFFFFF2E4);
            Ui.add(notice, Ui.text(this, "ابتدا آزمون تعیین سطح را انجام بده.", 15, Ui.ORANGE, true));
            Button test = Ui.button(this, "رفتن به مرکز ارزیابی", true);
            test.setOnClickListener(v -> startActivity(new Intent(this, AssessmentCenterActivity.class)));
            Ui.add(notice, test); Ui.add(page, notice);
            Ui.addBottomBack(this, page, "بازگشت");
            return;
        }

        try {
            JSONArray terms = CourseRepository.allTerms(this);
            for (int i = 0; i < terms.length(); i++) {
                JSONObject term = terms.getJSONObject(i);
                int termId = term.optInt("id");
                boolean unlocked = ProgressStore.isTermUnlocked(this, termId);
                int termDone = ProgressStore.completedSessionsInTerm(this, termId);
                int termScore = ProgressStore.termAssessmentScore(this, termId);
                LinearLayout termCard = Ui.outlinedCard(this);
                LinearLayout header = Ui.row(this);
                LinearLayout badge = Ui.card(this, unlocked ? 0xFFE9F0FF : 0xFFF0F2F6);
                Ui.add(badge, Ui.text(this, "T" + termId, 17, unlocked ? Ui.BLUE : Ui.MUTED, true));
                header.addView(badge, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 46)));
                Ui.horizontalGap(header, 10);
                LinearLayout info = Ui.column(this);
                Ui.add(info, Ui.text(this, term.optString("title"), 17, Ui.INK, true));
                Ui.add(info, Ui.text(this, "ماه " + term.optString("months") + " · " + termDone + "/72 جلسه", 11, Ui.MUTED, false));
                if (termId == 3) Ui.add(info, Ui.text(this, "نقطه عطف: آزمون احراز سطح B2", 11, Ui.GREEN, true));
                if (termId == 6) Ui.add(info, Ui.text(this, "هدف نهایی: آزمون احراز سطح C1", 11, Ui.GREEN, true));
                header.addView(info, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                Ui.addWrap(header, Ui.chip(this, !unlocked ? "قفل" : (termScore >= 70 ? "قبول" : "فعال"), !unlocked ? 0xFFF0F2F6 : (termScore >= 70 ? 0xFFEAF6EF : 0xFFE9F0FF), !unlocked ? Ui.MUTED : (termScore >= 70 ? Ui.GREEN : Ui.BLUE)));
                Ui.add(termCard, header);
                Ui.gap(termCard, 7);
                Ui.add(termCard, Ui.text(this, term.optString("goal"), 12, Ui.MUTED, false));
                Ui.gap(termCard, 8);
                Ui.add(termCard, Ui.progress(this, 72, termDone, Ui.GREEN));
                Ui.gap(termCard, 8);
                Button expand = Ui.button(this, expanded[i] ? "بستن جزئیات ترم" : "مشاهده ۱۲ هفته و جلسات  ←", false);
                expand.setEnabled(unlocked);
                expand.setAlpha(unlocked ? 1f : 0.5f);
                final int idx = i;
                expand.setOnClickListener(v -> { expanded[idx] = !expanded[idx]; render(); });
                Ui.add(termCard, expand);
                Ui.add(page, termCard);
                Ui.gap(page, 10);

                if (expanded[i] && unlocked) renderTermWeeks(page, termId);
            }
        } catch (Exception e) {
            Ui.add(page, Ui.text(this, "مسیر آموزشی بارگذاری نشد: " + e.getMessage(), 13, Ui.ORANGE, false));
        }
        Ui.addBottomBack(this, page, "بازگشت");
    }

    private void renderTermWeeks(LinearLayout page, int term) throws Exception {
        for (int month = 1; month <= 3; month++) {
            LinearLayout monthCard = Ui.card(this, 0xFFF1F5FB);
            Ui.add(monthCard, Ui.text(this, "MONTH " + month + "  ·  ماه " + month, 15, Ui.BLUE, true));
            Ui.gap(monthCard, 8);
            int firstWeek = (month - 1) * 4 + 1;
            for (int weekNo = firstWeek; weekNo < firstWeek + 4; weekNo++) {
                JSONObject week = CourseRepository.week(this, term, weekNo);
                int done = ProgressStore.completedSessionsInWeek(this, term, weekNo);
                int score = ProgressStore.weekAssessmentScore(this, term, weekNo);
                boolean weekUnlocked = ProgressStore.isWeekUnlocked(this, term, weekNo);
                LinearLayout weekCard = Ui.outlinedCard(this);
                LinearLayout top = Ui.row(this);
                Ui.addWeighted(top, Ui.text(this, "WEEK " + weekNo + " · " + week.optString("title"), 14, Ui.INK, true), 1f);
                Ui.addWrap(top, Ui.chip(this, !weekUnlocked ? "قفل" : done + "/6", !weekUnlocked ? 0xFFF0F2F6 : (done == 6 ? 0xFFEAF6EF : 0xFFE9F0FF), !weekUnlocked ? Ui.MUTED : (done == 6 ? Ui.GREEN : Ui.BLUE)));
                Ui.add(weekCard, top);
                Ui.gap(weekCard, 5);
                Ui.add(weekCard, Ui.text(this, week.optString("goal"), 11, Ui.MUTED, false));
                Ui.gap(weekCard, 7);
                Ui.add(weekCard, Ui.progress(this, 6, done, Ui.GREEN));
                Ui.gap(weekCard, 8);
                JSONArray ids = week.getJSONArray("sessions");
                for (int day = 0; day < ids.length(); day++) {
                    int sessionId = ids.getInt(day);
                    JSONObject session = CourseRepository.session(this, sessionId);
                    boolean isDone = ProgressStore.courseSessionCompleted(this, sessionId);
                    boolean dayUnlocked = ProgressStore.isCourseSessionUnlocked(this, termId, weekNo, day + 1);
                    Button lesson = Ui.button(this, (isDone ? "✓  " : (dayUnlocked ? "○  " : "🔒  ")) + "روز " + (day + 1) + " · " + session.optString("kindFa"), isDone);
                    lesson.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
                    lesson.setTextSize(12);
                    lesson.setEnabled(dayUnlocked || isDone);
                    lesson.setAlpha(dayUnlocked || isDone ? 1f : 0.45f);
                    lesson.setOnClickListener(v -> openLesson(sessionId));
                    Ui.add(weekCard, lesson);
                    Ui.gap(weekCard, 5);
                }
                final int selectedWeek = weekNo;
                Button weekly = Ui.button(this, score >= 70 ? "✓ آزمون هفتگی · قبول" : (score >= 0 ? "تکرار آزمون هفتگی" : "آزمون هفتگی · ۱۰ سؤال"), score >= 70);
                boolean canWeek = ProgressStore.canTakeWeeklyAssessment(this, term, selectedWeek) || score >= 0;
                weekly.setEnabled(canWeek);
                weekly.setAlpha(canWeek ? 1f : 0.45f);
                weekly.setOnClickListener(v -> openAssessment("week", term, selectedWeek));
                Ui.add(weekCard, weekly);
                Ui.add(monthCard, weekCard);
                Ui.gap(monthCard, 8);
            }
            int monthScore = ProgressStore.monthAssessmentScore(this, term, month);
            final int selectedMonth = month;
            Button monthly = Ui.button(this, monthScore >= 70 ? "✓ ارزیابی ماهانه · قبول" : (monthScore >= 0 ? "تکرار ارزیابی ماهانه" : "آزمون ماهانه · ۲۰ سؤال"), monthScore >= 70);
            boolean canMonth = ProgressStore.canTakeMonthlyAssessment(this, term, selectedMonth) || monthScore >= 0;
            monthly.setEnabled(canMonth);
            monthly.setAlpha(canMonth ? 1f : 0.45f);
            monthly.setOnClickListener(v -> openAssessment("month", term, selectedMonth));
            Ui.add(monthCard, monthly);
            Ui.add(page, monthCard);
            Ui.gap(page, 12);
        }
        int termScore = ProgressStore.termAssessmentScore(this, term);
        Button finalExam = Ui.button(this, termScore >= 70 ? "✓ آزمون جامع ترم · قبول" : (termScore >= 0 ? "تکرار آزمون جامع ترم" : "آزمون جامع ترم · ۳۰ سؤال"), termScore >= 70);
        boolean canTerm = ProgressStore.canTakeTermAssessment(this, term) || termScore >= 0;
        finalExam.setEnabled(canTerm);
        finalExam.setAlpha(canTerm ? 1f : 0.45f);
        finalExam.setOnClickListener(v -> openAssessment("term", term, term));
        Ui.add(page, finalExam);
        Ui.gap(page, 15);
    }

    private void openLesson(int id) {
        Intent intent = new Intent(this, CourseLessonActivity.class);
        intent.putExtra("session_id", id);
        startActivity(intent);
    }
    private void openAssessment(String type, int term, int period) {
        Intent intent = new Intent(this, CourseAssessmentActivity.class);
        intent.putExtra("assessment_type", type);
        intent.putExtra("term", term);
        intent.putExtra("period", period);
        startActivity(intent);
    }
}
