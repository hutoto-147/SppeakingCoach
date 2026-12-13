package com.example.speakingcoach;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import org.json.JSONObject;

public class ProgressActivity extends Activity {
    private boolean firstResume = true;
    @Override protected void onCreate(Bundle state) { super.onCreate(state); render(); }
    @Override protected void onResume() {
        super.onResume();
        if (firstResume) firstResume = false;
        else render();
    }

    private void render() {
        LinearLayout page = Ui.page(this);
        Ui.add(page, Ui.title(this, "Progress Report", 25));
        Ui.add(page, Ui.text(this, "گزارش پیشرفت و عملکرد یادگیری روی همین دستگاه", 12, Ui.MUTED, false));
        Ui.gap(page, 15);

        LinearLayout overview = Ui.card(this, Ui.NAVY);
        overview.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF376AA2, 20));
        Ui.add(overview, Ui.text(this, "YOUR LEARNING PROGRESS", 11, 0xFFBFD7FF, true));
        Ui.gap(overview, 8);
        Ui.add(overview, Ui.text(this, ProgressStore.hasPlacement(this) ? ProgressStore.currentLevel(this) : "Not assessed", 29, Ui.WHITE, true));
        Ui.add(overview, Ui.text(this, "سطح فعلی براساس مسیر و ارزیابی‌ها", 12, 0xFFE3EDFF, false));
        Ui.gap(overview, 12);
        Ui.add(overview, Ui.progress(this, 720, ProgressStore.completedCourseSessions(this), Ui.GREEN));
        Ui.gap(overview, 5);
        Ui.add(overview, Ui.text(this, ProgressStore.completedCourseSessions(this) + " از ۷۲۰ جلسه · " + Math.round(ProgressStore.completedCourseSessions(this) * 100f / 720f) + "%", 12, 0xFFE3EDFF, false));
        Ui.add(page, overview); Ui.gap(page, 12);

        LinearLayout stats = Ui.row(this);
        addStat(stats, "⚡ " + ProgressStore.xp(this), "XP", 1f);
        Ui.horizontalGap(stats, 7);
        addStat(stats, "🔥 " + ProgressStore.streak(this), "Streak", 1f);
        Ui.horizontalGap(stats, 7);
        addStat(stats, String.valueOf(ProgressStore.conversationCount(this)), "Speaking", 1f);
        Ui.add(page, stats); Ui.gap(page, 16);

        Ui.section(page, "Placement skill profile", "سطح آزمون اولیه: " + ProgressStore.placementLevel(this) + " · درصد پاسخ درست در مهارت‌های پوشش‌داده‌شده در آزمون.");
        if (ProgressStore.hasPlacement(this)) {
            try {
                JSONObject report = new JSONObject(ProgressStore.placementReport(this));
                JSONObject breakdown = report.optJSONObject("skillBreakdown");
                if (breakdown != null) {
                    String[] names = {"Grammar", "Vocabulary", "Reading", "Listening"};
                    for (String name : names) {
                        JSONObject item = breakdown.optJSONObject(name);
                        if (item == null) continue;
                        int percent = item.optInt("percent", 0);
                        LinearLayout r = Ui.row(this);
                        Ui.addWeighted(r, Ui.text(this, name, 13, Ui.INK, true), 1f);
                        Ui.addWrap(r, Ui.text(this, percent + "%", 13, Ui.BLUE, true));
                        Ui.add(page, r); Ui.gap(page, 4);
                        Ui.add(page, Ui.progress(this, 100, percent, Ui.GREEN)); Ui.gap(page, 10);
                    }
                }
            } catch (Exception e) {
                Ui.add(page, Ui.text(this, "گزارش آزمون اولیه در دسترس نیست.", 12, Ui.MUTED, false));
            }
        } else {
            Ui.add(page, Ui.text(this, "برای نمایش پروفایل مهارت‌ها ابتدا آزمون تعیین سطح را انجام بده.", 12, Ui.MUTED, false));
        }
        Ui.gap(page, 14);

        Ui.section(page, "Term progress", "ده ترم از A1 تا C1؛ هر ترم ۷۲ جلسه دارد و با آزمون جامع ارزیابی می‌شود.");
        for (int term : ProgressStore.TERM_ORDER) {
            int done = ProgressStore.completedSessionsInTerm(this, term);
            int score = ProgressStore.termAssessmentScore(this, term);
            LinearLayout card = Ui.outlinedCard(this);
            Ui.add(card, Ui.text(this, "Term " + term + " · " + new String[]{"Foundation","Development","Advancement","Expansion","Mastery","C1 Capstone","A1 Essentials","A1 Everyday","A2 Practical","A2 Independence"}[term-1], 15, Ui.INK, true));
            if (term == 3) Ui.add(card, Ui.text(this, "نقطه عطف: احراز سطح B2", 11, Ui.GREEN, true));
            if (term == 6) Ui.add(card, Ui.text(this, "هدف نهایی: احراز سطح C1", 11, Ui.GREEN, true));
            Ui.gap(card, 5);
            Ui.add(card, Ui.text(this, done + "/72 جلسه · آزمون جامع: " + (score < 0 ? "انجام نشده" : score + "%"), 12, Ui.MUTED, false));
            Ui.gap(card, 7);
            Ui.add(card, Ui.progress(this, 72, done, Ui.GREEN));
            Ui.add(page, card); Ui.gap(page, 9);
        }
        Ui.gap(page, 12);
        Ui.section(page, "Assessment history", "نمره‌های هفتگی، ماهانه و جامع ترمی.");
        for (int term : ProgressStore.TERM_ORDER) {
            LinearLayout history = Ui.outlinedCard(this);
            Ui.add(history, Ui.text(this, "Term " + term, 15, Ui.INK, true));
            Ui.gap(history, 6);
            for (int week = 1; week <= 12; week++) {
                int score = ProgressStore.weekAssessmentScore(this, term, week);
                if (score >= 0) Ui.add(history, Ui.text(this, "Week " + week + " · " + score + "%", 11, score >= 70 ? Ui.GREEN : Ui.ORANGE, false));
            }
            for (int month = 1; month <= 3; month++) {
                int score = ProgressStore.monthAssessmentScore(this, term, month);
                if (score >= 0) Ui.add(history, Ui.text(this, "Month " + month + " · " + score + "%", 12, score >= 70 ? Ui.GREEN : Ui.ORANGE, true));
            }
            int termScore = ProgressStore.termAssessmentScore(this, term);
            if (termScore >= 0) Ui.add(history, Ui.text(this, "Term final · " + termScore + "%", 12, termScore >= 70 ? Ui.GREEN : Ui.ORANGE, true));
            if (ProgressStore.completedSessionsInTerm(this, term) == 0 && termScore < 0) Ui.add(history, Ui.text(this, "هنوز ارزیابی ثبت نشده است.", 11, Ui.MUTED, false));
            Ui.add(page, history); Ui.gap(page, 8);
        }
        Ui.gap(page, 12);
        Ui.section(page, "Speaking practice", "مکالمه‌های پنج‌مرحله‌ای و بازخورد قانون‌محور.");
        int last = ProgressStore.conversationLastScore(this);
        Ui.add(page, Ui.text(this, "تعداد مکالمه‌ها: " + ProgressStore.conversationCount(this) + " · آخرین بازخورد: " + (last < 0 ? "—" : last + "/100"), 13, Ui.INK, true));
        Ui.gap(page, 5);
        Ui.add(page, Ui.text(this, "امتیاز مکالمه براساس متن پاسخ‌ها محاسبه می‌شود و نمره تلفظ یا ارزیابی رسمی CEFR نیست.", 11, Ui.MUTED, false));
        Ui.gap(page, 16);
        Ui.section(page, "Recent activity", "تاریخچه تلاش‌ها از نسخه جدید؛ نمره‌های قدیمی در گزارش بالا حفظ شده‌اند.");
        LinearLayout events = Ui.column(this); Ui.add(page, events);
        Ui.add(events, Ui.text(this, "Loading…", 12, Ui.MUTED, false));
        LearningHistory.load(this, rows -> {
            if (isFinishing() || isDestroyed()) return;
            events.removeAllViews();
            if (rows == null || rows.isEmpty()) Ui.add(events, Ui.text(this, rows == null ? "History unavailable" : "No recent attempts yet", 13, Ui.MUTED, false));
            else for (LearningEventEntity event : rows) {
                String score = "vocabulary_review".equals(event.eventType) ? (event.score == 1 ? "Remembered" : "Review again") : event.score + "/100";
                Ui.add(events, Ui.text(this, event.eventType + " · " + event.itemKey + " · " + score, 13, Ui.INK, true));
                Ui.add(events, Ui.text(this, android.text.format.DateFormat.getDateFormat(this).format(new java.util.Date(event.createdAt)), 11, Ui.MUTED, false)); Ui.gap(events, 8);
            }
        });
        Ui.addBottomBack(this, page, "بازگشت");
    }

    private void addStat(LinearLayout row, String value, String label, float weight) {
        LinearLayout card = Ui.card(this, Ui.WHITE);
        card.setPadding(Ui.dp(this, 10), Ui.dp(this, 11), Ui.dp(this, 10), Ui.dp(this, 11));
        Ui.add(card, Ui.text(this, value, 16, Ui.INK, true));
        Ui.gap(card, 3);
        Ui.add(card, Ui.text(this, label, 10, Ui.MUTED, false));
        row.addView(card, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight));
    }
}
