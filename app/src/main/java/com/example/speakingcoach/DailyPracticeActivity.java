package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import org.json.JSONArray;
import org.json.JSONObject;

public class DailyPracticeActivity extends Activity {
    private String actionType = "lesson";
    private int actionTerm = 1;
    private int actionPeriod = 1;
    private int sessionId = -1;
    private SpeechHelper speech;
    private boolean firstResume = true;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        speech = new SpeechHelper(this);
        render();
    }

    @Override protected void onResume() {
        super.onResume();
        if (speech == null) speech = new SpeechHelper(this);
        if (firstResume) firstResume = false;
        else render();
    }

    private void render() {
        LinearLayout page = Ui.page(this);
        actionType = "lesson";
        sessionId = -1;
        findNextAction();

        LinearLayout hero = Ui.card(this, Ui.NAVY);
        hero.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF376AA2, 22));
        Ui.add(hero, Ui.text(this, "YOUR DAILY LEARNING PLAN", 11, 0xFFBFD7FF, true));
        Ui.gap(hero, 8);
        Ui.add(hero, Ui.text(this, "برنامه امروزت، قدم‌به‌قدم", 22, Ui.WHITE, true));
        Ui.gap(hero, 6);
        Ui.add(hero, Ui.text(this, "برنامه بر اساس مرحله بعدی مسیر آموزشی ساخته می‌شود؛ هر فعالیت هدف و زمان مشخص دارد.", 12, 0xFFE3EDFF, false));
        Ui.gap(hero, 12);
        int completed = ProgressStore.completedCourseSessions(this);
        Ui.add(hero, Ui.progress(this, 720, completed, Ui.GREEN));
        Ui.gap(hero, 5);
        Ui.add(hero, Ui.text(this, completed + " از ۷۲۰ جلسه تکمیل شده", 12, 0xFFE3EDFF, false));
        Ui.add(page, hero);
        Ui.gap(page, 13);

        if (!ProgressStore.hasPlacement(this)) {
            LinearLayout card = Ui.outlinedCard(this);
            Ui.add(card, Ui.text(this, "برای ساخت برنامه شخصی، ابتدا تعیین سطح را کامل کن.", 16, Ui.INK, true));
            Ui.gap(card, 6);
            Ui.add(card, Ui.text(this, "پس از تعیین سطح، برنامه آموزشی متناسب با نقطه شروع تو نمایش داده می‌شود.", 13, Ui.MUTED, false));
            Button b = Ui.button(this, "شروع تعیین سطح  ←", true);
            b.setOnClickListener(v -> startActivity(new Intent(this, AssessmentCenterActivity.class)));
            Ui.add(card, b);
            Ui.add(page, card);
            Ui.addBottomBack(this, page, "بازگشت");
            return;
        }

        if (ProgressStore.dueMistakeCount(this) > 0) {
            LinearLayout review = Ui.card(this, 0xFFFFF2E4);
            Ui.add(review, Ui.text(this, "مرور هوشمند · " + ProgressStore.dueMistakeCount(this) + " سؤال موعددار", 14, Ui.ORANGE, true));
            Ui.gap(review, 5);
            Ui.add(review, Ui.text(this, "این سؤال‌ها از اشتباهات قبلی تو انتخاب شده‌اند. مرورشان به تثبیت مطالب کمک می‌کند.", 12, Ui.INK, false));
            Ui.gap(review, 8);
            Button reviewButton = Ui.button(this, "شروع مرور", false);
            reviewButton.setOnClickListener(v -> startActivity(new Intent(this, MistakeReviewActivity.class)));
            Ui.add(review, reviewButton);
            Ui.add(page, review);
            Ui.gap(page, 12);
        }

        if ("lesson".equals(actionType) && sessionId > 0) {
            try {
                JSONObject session = CourseRepository.session(this, sessionId);
                renderDailySession(page, session);
            } catch (Exception e) {
                Ui.add(page, Ui.text(this, "برنامه امروز بارگذاری نشد: " + e.getMessage(), 13, Ui.ORANGE, false));
            }
        } else if ("week".equals(actionType) || "month".equals(actionType) || "term".equals(actionType)) {
            renderAssessmentPlan(page);
        } else {
            LinearLayout done = Ui.card(this, 0xFFEAF6EF);
            Ui.add(done, Ui.text(this, "تمام جلسات این مسیر تکمیل شده‌اند.", 18, Ui.GREEN, true));
            Ui.gap(done, 6);
            Ui.add(done, Ui.text(this, "اکنون نتیجه آزمون جامع ترم آخر و سطح نهایی را بررسی کن.", 13, Ui.INK, false));
            Ui.add(page, done);
        }
        Ui.addBottomBack(this, page, "بازگشت");
    }

    private void renderDailySession(LinearLayout page, JSONObject s) throws Exception {
        Ui.section(page, "جلسه پیشنهادی امروز", "جلسه بعدی بر اساس ترتیب دوره و پیشرفت ثبت‌شده انتخاب شده است.");
        LinearLayout card = Ui.outlinedCard(this);
        Ui.add(card, Ui.chip(this, "TERM " + s.optInt("term") + " · WEEK " + s.optInt("week")
                + " · DAY " + s.optInt("day"), 0xFFE9F0FF, Ui.BLUE));
        Ui.gap(card, 9);
        Ui.add(card, Ui.title(this, s.optString("title"), 19));
        Ui.gap(card, 4);
        Ui.add(card, Ui.text(this, s.optString("kindFa") + " · " + s.optString("level") + " · ۱۵ دقیقه", 12, Ui.MUTED, true));
        Ui.gap(card, 7);
        Ui.add(card, Ui.text(this, s.optString("goal"), 13, Ui.INK, false));
        Ui.gap(card, 10);
        Button start = Ui.button(this, "شروع جلسه کامل  ←", true);
        start.setOnClickListener(v -> openLesson(sessionId));
        Ui.add(card, start);
        Ui.add(page, card);
        Ui.gap(page, 15);

        Ui.section(page, "روتین ۱۵ دقیقه‌ای امروز", "هر بخش به محتوای همین جلسه متصل است.");
        addRoutine(page, "۰۱", "مرور فعال", "۲ دقیقه", "بدون نگاه‌کردن به یادداشت‌ها، سه نکته‌ای را که از جلسه قبل به خاطر داری بیان کن.", 0xFFE9F1FF, Ui.BLUE);
        addRoutine(page, "۰۲", "یادگیری هدفمند", "۴ دقیقه", s.optString("grammarTitle") + " — " + s.optString("lessonText"), 0xFFF1ECFB, Ui.PURPLE);

        JSONArray vocabulary = s.optJSONArray("vocabulary");
        if (vocabulary != null && vocabulary.length() > 0) {
            LinearLayout vocabCard = Ui.outlinedCard(this);
            Ui.add(vocabCard, Ui.text(this, "واژگان امروز", 15, Ui.INK, true));
            Ui.gap(vocabCard, 6);
            for (int i = 0; i < vocabulary.length(); i++) {
                JSONObject word = vocabulary.getJSONObject(i);
                Ui.add(vocabCard, Ui.english(this, word.optString("word") + " — " + word.optString("meaning"), 13, Ui.BLUE, true));
                Ui.add(vocabCard, Ui.english(this, word.optString("example"), 12, Ui.MUTED, false));
                if (i < vocabulary.length() - 1) Ui.gap(vocabCard, 6);
            }
            Ui.add(page, vocabCard);
            Ui.gap(page, 8);
        }
        addRoutine(page, "۰۳", "شنیدن و تکرار", "۳ دقیقه", "مکالمه همین درس را یک‌بار کامل گوش بده و بار دوم جمله‌های کلیدی را با صدای بلند تکرار کن.", 0xFFEAF6EF, Ui.GREEN);
        Button listen = Ui.button(this, "▶ شنیدن مکالمه امروز", false);
        String dialogue = s.optString("dialogue", "");
        listen.setOnClickListener(v -> { if (speech != null) speech.speak(dialogue); });
        Ui.add(page, listen);
        Ui.gap(page, 8);

        LinearLayout output = Ui.outlinedCard(this);
        Ui.add(output, Ui.text(this, "تمرین تولید زبان", 15, Ui.INK, true));
        Ui.gap(output, 6);
        Ui.add(output, Ui.text(this, "Speaking", 12, Ui.GREEN, true));
        Ui.add(output, Ui.english(this, s.optString("speakingPrompt"), 13, Ui.INK, false));
        Ui.gap(output, 8);
        Ui.add(output, Ui.text(this, "Writing", 12, Ui.PURPLE, true));
        Ui.add(output, Ui.english(this, s.optString("writingPrompt"), 13, Ui.INK, false));
        Ui.gap(output, 8);
        Ui.add(output, Ui.text(this, "عبارت هدف", 12, Ui.MUTED, true));
        Ui.add(output, Ui.english(this, s.optString("targetPhrase"), 13, Ui.BLUE, true));
        Ui.add(page, output);
        Ui.gap(page, 8);
        addRoutine(page, "۰۴", "آزمون و تثبیت", "۳ دقیقه", "سه سؤال کوتاه جلسه را پاسخ بده؛ پاسخ درست و توضیح هر سؤال را بررسی کن.", 0xFFFFF2E4, Ui.ORANGE);
        JSONArray quiz = s.optJSONArray("quiz");
        if (quiz != null && quiz.length() > 0) {
            JSONObject q = quiz.getJSONObject(0);
            LinearLayout check = Ui.outlinedCard(this);
            Ui.add(check, Ui.chip(this, "نمونه سؤال امروز", 0xFFFFF2E4, Ui.ORANGE));
            Ui.gap(check, 7);
            Ui.add(check, Ui.english(this, q.optString("prompt"), 14, Ui.INK, true));
            Ui.add(page, check);
        }
    }

    private void renderAssessmentPlan(LinearLayout page) {
        String title = "week".equals(actionType) ? "آزمون پایان هفته" : ("month".equals(actionType) ? "ارزیابی ماهانه" : "آزمون جامع ترم");
        String desc = "week".equals(actionType)
                ? "۶ جلسه را تکمیل کرده‌ای؛ حالا ۱۰ سؤال برای مرور مطالب هفته پاسخ بده."
                : ("month".equals(actionType)
                ? "چهار هفته این ماه تکمیل شده‌اند؛ ارزیابی ۲۰ سؤالی برای سنجش ماندگاری یادگیری آماده است."
                : "جلسات و ارزیابی‌های ماهانه تکمیل شده‌اند؛ آزمون جامع ۳۰ سؤالی را انجام بده.");
        Ui.section(page, "گام بعدی مسیر", "این فعالیت بر اساس پیشرفت واقعی تو انتخاب شده است.");
        LinearLayout card = Ui.card(this, 0xFFEAF6EF);
        Ui.add(card, Ui.text(this, title, 19, Ui.GREEN, true));
        Ui.gap(card, 5);
        Ui.add(card, Ui.text(this, desc, 13, Ui.INK, false));
        Ui.gap(card, 11);
        Button start = Ui.button(this, "شروع ارزیابی  ←", true);
        start.setOnClickListener(v -> openAssessment(actionType, actionTerm, actionPeriod));
        Ui.add(card, start);
        Ui.add(page, card);
    }

    private void findNextAction() {
        for (int i = ProgressStore.startIndex(this); i < ProgressStore.TERM_ORDER.length; i++) {
            int term = ProgressStore.TERM_ORDER[i];
            if (!ProgressStore.isTermUnlocked(this, term)) return;
            for (int week = 1; week <= 12; week++) {
                if (ProgressStore.completedSessionsInWeek(this, term, week) < 6) {
                    int firstId = (term - 1) * 72 + (week - 1) * 6 + 1;
                    for (int id = firstId; id < firstId + 6; id++) {
                        if (!ProgressStore.courseSessionCompleted(this, id)) {
                            actionType = "lesson"; sessionId = id; actionTerm = term; actionPeriod = week; return;
                        }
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

    private void addRoutine(LinearLayout page, String number, String title, String duration,
                            String desc, int background, int foreground) {
        LinearLayout card = Ui.card(this, background);
        LinearLayout row = Ui.row(this);
        LinearLayout badge = Ui.card(this, foreground);
        badge.setPadding(Ui.dp(this, 8), Ui.dp(this, 7), Ui.dp(this, 8), Ui.dp(this, 7));
        Ui.add(badge, Ui.text(this, number, 13, Ui.WHITE, true));
        row.addView(badge, new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 38)));
        Ui.horizontalGap(row, 10);
        LinearLayout info = Ui.column(this);
        Ui.add(info, Ui.text(this, title, 14, Ui.INK, true));
        Ui.add(info, Ui.text(this, duration + " · " + desc, 11, Ui.MUTED, false));
        row.addView(info, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Ui.add(card, row);
        Ui.add(page, card);
        Ui.gap(page, 8);
    }

    @Override protected void onDestroy() {
        if (speech != null) speech.shutdown();
        super.onDestroy();
    }
}
