package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import org.json.JSONObject;

public class DailyPracticeActivity extends Activity {
    private String actionType = "lesson";
    private int actionTerm = 1;
    private int actionPeriod = 1;
    private int sessionId = -1;

    @Override protected void onCreate(Bundle state) { super.onCreate(state); render(); }
    @Override protected void onResume() { super.onResume(); render(); }

    private void render() {
        LinearLayout page = Ui.page(this);
        Button back = Ui.button(this, "← بازگشت", false);
        back.setOnClickListener(v -> finish());
        Ui.add(page, back);
        Ui.gap(page, 15);

        actionType = "lesson"; sessionId = -1;
        findNextAction();
        LinearLayout hero = Ui.card(this, Ui.NAVY);
        hero.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF376AA2, 22));
        Ui.add(hero, Ui.text(this, "DAILY PRACTICE", 11, 0xFFBFD7FF, true));
        Ui.gap(hero, 8);
        Ui.add(hero, Ui.text(this, "۱۵ دقیقه برای پیشرفت هر روز", 22, Ui.WHITE, true));
        Ui.gap(hero, 6);
        Ui.add(hero, Ui.text(this, "مسیر B1 تا C1 · سه ترم تا B2 و سه ترم تا C1 · ۴۳۲ جلسه", 13, 0xFFE3EDFF, false));
        Ui.gap(hero, 12);
        int completed = ProgressStore.completedCourseSessions(this);
        Ui.add(hero, Ui.progress(this, 432, completed, Ui.GREEN));
        Ui.gap(hero, 5);
        Ui.add(hero, Ui.text(this, completed + " از ۴۳۲ جلسه تکمیل شده", 12, 0xFFE3EDFF, false));
        Ui.add(page, hero);
        Ui.gap(page, 12);
        if (ProgressStore.dueMistakeCount(this) > 0) {
            LinearLayout review = Ui.card(this, 0xFFFFF2E4);
            Ui.add(review, Ui.text(this, "🔁 مرور اشتباهات موعددار · " + ProgressStore.dueMistakeCount(this) + " سؤال", 14, Ui.ORANGE, true));
            Ui.gap(review, 5);
            Ui.add(review, Ui.text(this, "قبل از درس جدید، سؤال‌هایی را که زمان مرورشان رسیده دوباره تمرین کن.", 12, Ui.INK, false));
            Ui.gap(review, 8);
            Button reviewButton = Ui.button(this, "شروع مرور", true);
            reviewButton.setOnClickListener(v -> startActivity(new Intent(this, MistakeReviewActivity.class)));
            Ui.add(review, reviewButton);
            Ui.add(page, review);
            Ui.gap(page, 12);
        }
        Ui.gap(page, 4);

        if (!ProgressStore.hasPlacement(this)) {
            LinearLayout card = Ui.outlinedCard(this);
            Ui.add(card, Ui.text(this, "ابتدا تعیین سطح انجام بده", 17, Ui.INK, true));
            Ui.gap(card, 5);
            Ui.add(card, Ui.text(this, "برای مشخص‌شدن نقطه شروع، آزمون اولیه را تکمیل کن.", 13, Ui.MUTED, false));
            Button b = Ui.button(this, "رفتن به مرکز ارزیابی", true);
            b.setOnClickListener(v -> startActivity(new Intent(this, AssessmentCenterActivity.class)));
            Ui.add(card, b); Ui.add(page, card); return;
        }

        if ("lesson".equals(actionType) && sessionId > 0) {
            try {
                JSONObject s = CourseRepository.session(this, sessionId);
                Ui.section(page, "جلسه پیشنهادی امروز", "جلسه بعدی بر اساس ترتیب دوره انتخاب شده است.");
                LinearLayout card = Ui.outlinedCard(this);
                Ui.add(card, Ui.chip(this, "TERM " + s.optInt("term") + " · WEEK " + s.optInt("week") + " · DAY " + s.optInt("day"), 0xFFE9F0FF, Ui.BLUE));
                Ui.gap(card, 9);
                Ui.add(card, Ui.title(this, s.optString("weekTitle"), 18));
                Ui.gap(card, 4);
                Ui.add(card, Ui.text(this, s.optString("kindFa") + " · " + s.optString("level"), 12, Ui.MUTED, true));
                Ui.gap(card, 6);
                Ui.add(card, Ui.text(this, s.optString("goal"), 13, Ui.INK, false));
                Ui.gap(card, 11);
                Button start = Ui.button(this, "شروع جلسه ۱۵ دقیقه‌ای  ←", true);
                start.setOnClickListener(v -> openLesson(sessionId));
                Ui.add(card, start);
                Ui.add(page, card);
            } catch (Exception e) { Ui.add(page, Ui.text(this, "جلسه بعدی بارگذاری نشد.", 13, Ui.ORANGE, false)); }
        } else if ("week".equals(actionType) || "month".equals(actionType) || "term".equals(actionType)) {
            String title = "week".equals(actionType) ? "آزمون پایان هفته" : ("month".equals(actionType) ? "ارزیابی ماهانه" : "آزمون جامع ترم");
            String desc = "week".equals(actionType) ? "۶ جلسه را تمام کردی؛ حالا ۱۲ سؤال مرور کن." : ("month".equals(actionType) ? "چهار هفته ماه را کامل کردی؛ ۲۰ سؤال جمع‌بندی در انتظار توست." : "تمام هفته‌ها و ارزیابی‌های ماهانه تکمیل شده‌اند؛ آزمون جامع ۳۰ سؤالی را انجام بده.");
            Ui.section(page, "گام بعدی مسیر", "آزمون بعدی براساس پیشرفتت انتخاب شده است.");
            LinearLayout card = Ui.card(this, 0xFFEAF6EF);
            Ui.add(card, Ui.text(this, title, 19, Ui.GREEN, true));
            Ui.gap(card, 5);
            Ui.add(card, Ui.text(this, desc, 13, Ui.INK, false));
            Ui.gap(card, 11);
            Button start = Ui.button(this, "شروع ارزیابی  ←", true);
            start.setOnClickListener(v -> openAssessment(actionType, actionTerm, actionPeriod));
            Ui.add(card, start);
            Ui.add(page, card);
        } else {
            LinearLayout done = Ui.card(this, 0xFFEAF6EF);
            Ui.add(done, Ui.text(this, "تبریک! تمام ۴۳۲ جلسه را تکمیل کردی.", 18, Ui.GREEN, true));
            Ui.gap(done, 6);
            Ui.add(done, Ui.text(this, "برای ثبت موفقیت نهایی، نتیجه آزمون جامع ترم ششم و احراز سطح C1 را بررسی کن.", 13, Ui.INK, false));
            Ui.add(page, done);
        }

        Ui.gap(page, 16);
        Ui.section(page, "ساختار هر جلسه", "برنامه ثابت ۱۵ دقیقه‌ای");
        addBlock(page, "01", "مرور", "۲ دقیقه", "مرور اشتباهات و واژگان موعددار", 0xFFE9F1FF, Ui.BLUE);
        addBlock(page, "02", "یادگیری", "۵ دقیقه", "قانون، واژه، متن یا مکالمه روز", 0xFFF1ECFB, Ui.PURPLE);
        addBlock(page, "03", "تمرین فعال", "۵ دقیقه", "تمرین شنیداری، گفتاری، خواندن یا نوشتن", 0xFFEAF6EF, Ui.GREEN);
        addBlock(page, "04", "آزمون", "۳ دقیقه", "سه سؤال و بازخورد پاسخ‌ها", 0xFFFFF2E4, Ui.ORANGE);
    }

    private void findNextAction() {
        for (int term = 1; term <= 6; term++) {
            if (!ProgressStore.isTermUnlocked(this, term)) return;
            for (int week = 1; week <= 12; week++) {
                if (ProgressStore.completedSessionsInWeek(this, term, week) < 6) {
                    int firstId = (term - 1) * 72 + (week - 1) * 6 + 1;
                    for (int id = firstId; id < firstId + 6; id++) {
                        if (!ProgressStore.courseSessionCompleted(this, id)) { actionType = "lesson"; sessionId = id; actionTerm = term; actionPeriod = week; return; }
                    }
                }
                if (!ProgressStore.weekPassed(this, term, week)) { actionType = "week"; actionTerm = term; actionPeriod = week; return; }
                if (week % 4 == 0) {
                    int month = week / 4;
                    if (!ProgressStore.monthPassed(this, term, month)) { actionType = "month"; actionTerm = term; actionPeriod = month; return; }
                }
            }
            if (!ProgressStore.termPassed(this, term)) { actionType = "term"; actionTerm = term; actionPeriod = term; return; }
        }
        actionType = "done";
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
    private void addBlock(LinearLayout page, String number, String title, String duration, String desc, int background, int foreground) {
        LinearLayout card = Ui.card(this, background);
        LinearLayout row = Ui.row(this);
        LinearLayout badge = Ui.card(this, foreground);
        badge.setPadding(Ui.dp(this, 9), Ui.dp(this, 8), Ui.dp(this, 9), Ui.dp(this, 8));
        Ui.add(badge, Ui.text(this, number, 14, Ui.WHITE, true));
        row.addView(badge, new LinearLayout.LayoutParams(Ui.dp(this, 46), Ui.dp(this, 42)));
        Ui.horizontalGap(row, 10);
        LinearLayout info = Ui.column(this);
        Ui.add(info, Ui.text(this, title, 15, Ui.INK, true));
        Ui.add(info, Ui.text(this, desc, 11, Ui.MUTED, false));
        row.addView(info, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Ui.addWrap(row, Ui.chip(this, duration, Ui.WHITE, foreground));
        Ui.add(card, row); Ui.add(page, card); Ui.gap(page, 8);
    }
}
