package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle state) { super.onCreate(state); }
    @Override protected void onResume() { super.onResume(); render(); }

    private void render() {
        LinearLayout page = Ui.page(this);
        LinearLayout top = Ui.row(this);
        android.widget.ImageView logo = new android.widget.ImageView(this);
        logo.setImageResource(R.drawable.english_coach_icon);
        logo.setContentDescription("English Coach");
        top.addView(logo, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        Ui.horizontalGap(top, 10);
        LinearLayout brand = Ui.column(this);
        Ui.add(brand, Ui.text(this, "ENGLISH COACH", 11, Ui.BLUE, true));
        Ui.add(brand, Ui.title(this, "Your English Journey", 22));
        top.addView(brand, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button settings = Ui.button(this, "⚙", false);
        settings.setMinWidth(Ui.dp(this, 48));
        settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        top.addView(settings);
        Ui.add(page, top);
        Ui.gap(page, 15);

        String level = ProgressStore.hasPlacement(this) ? ProgressStore.currentLevel(this) : "Not assessed";
        LinearLayout hero = Ui.card(this, Ui.NAVY);
        hero.setBackground(Ui.gradient(this, 0xFF1A345B, 0xFF376AA2, 24));
        Ui.add(hero, Ui.text(this, "YOUR PERSONAL ENGLISH COACH", 11, 0xFFBFD7FF, true));
        Ui.gap(hero, 9);
        Ui.add(hero, Ui.text(this, ProgressStore.hasPlacement(this) ? "Welcome back!" : "Start with your real level", 22, Ui.WHITE, true));
        Ui.gap(hero, 5);
        Ui.add(hero, Ui.text(this, ProgressStore.hasPlacement(this)
                ? "سطح فعلی تخمینی: " + level + "  ·  هدف بعدی: " + nextLevel(level)
                : "قبل از شروع مسیر، سطح زبانت را با یک آزمون اولیه مشخص می‌کنیم.", 13, 0xFFE5EEFC, false));
        Ui.gap(hero, 14);
        Button heroButton = Ui.button(this, ProgressStore.hasPlacement(this) ? "ادامه برنامه روزانه  ←" : "شروع تعیین سطح  ←", true);
        heroButton.setOnClickListener(v -> startActivity(new Intent(this, ProgressStore.hasPlacement(this) ? DailyPracticeActivity.class : AssessmentCenterActivity.class)));
        Ui.add(hero, heroButton);
        Ui.add(page, hero);
        Ui.gap(page, 14);

        LinearLayout stats = Ui.row(this);
        addStat(stats, "🔥", String.valueOf(ProgressStore.streak(this)), "Day streak", 1f);
        Ui.horizontalGap(stats, 8);
        addStat(stats, "⚡", String.valueOf(ProgressStore.xp(this)), "Total XP", 1f);
        Ui.horizontalGap(stats, 8);
        addStat(stats, "🎯", ProgressStore.hasPlacement(this) ? ProgressStore.placementScore(this) + "%" : "—", "Placement", 1f);
        Ui.add(page, stats);
        Ui.gap(page, 20);

        Ui.section(page, "Skill checks", "آزمون‌های مستقل چهار مهارت و مکالمه پنج‌مرحله‌ای با بازخورد آفلاین.");
        LinearLayout row1 = Ui.row(this);
        addSkill(row1, "🎧", "Listening", "درک شنیداری", 0xFFE9F1FF, Ui.BLUE, "Listening");
        Ui.horizontalGap(row1, 9);
        addSkill(row1, "🎙", "Speaking", "مکالمه و بیان", 0xFFEAF6EF, Ui.GREEN, "Speaking");
        Ui.add(page, row1);
        Ui.gap(page, 9);
        LinearLayout row2 = Ui.row(this);
        addSkill(row2, "📘", "Grammar", "ساختار زبان", 0xFFF1ECFB, Ui.PURPLE, "Grammar");
        Ui.horizontalGap(row2, 9);
        addSkill(row2, "🔤", "Vocabulary", "واژگان کاربردی", 0xFFFFF2E4, Ui.ORANGE, "Vocabulary");
        Ui.add(page, row2);
        Ui.gap(page, 18);

        LinearLayout daily = Ui.outlinedCard(this);
        LinearLayout dailyTop = Ui.row(this);
        Ui.addWeighted(dailyTop, Ui.text(this, "🌞  Daily Practice", 17, Ui.INK, true), 1f);
        Ui.addWrap(dailyTop, Ui.chip(this, "۱۵ دقیقه", 0xFFE8F5EE, Ui.GREEN));
        Ui.add(daily, dailyTop);
        Ui.gap(daily, 5);
        Ui.add(daily, Ui.text(this, "۷۲۰ جلسه A1 تا C1، با تمرین روزانه، آزمون پایان جلسه و مرور هفتگی.", 12, Ui.MUTED, false));
        Ui.gap(daily, 10);
        Button dailyButton = Ui.button(this, "مشاهده برنامه روزانه", true);
        dailyButton.setOnClickListener(v -> startActivity(new Intent(this, DailyPracticeActivity.class)));
        Ui.add(daily, dailyButton);
        Ui.add(page, daily);
        Ui.gap(page, 18);

        Ui.section(page, "Learning & assessment", "مسیر، تعیین سطح و ارزیابی پیشرفت.");
        addNavigationCard(page, "✦ Journey Map", "نقشه تصویری پیشرفت از A1 تا C1", JourneyActivity.class);
        addNavigationCard(page, "Reading & Shadowing", "داستان سطح بندی شده و تمرین شنیدن و تکرار", StoryActivity.class);
        addNavigationCard(page, "Vocabulary Trainer", "فلش کارت و مرور فاصله‌دار", PracticeLibraryActivity.class);
        addNavigationCard(page, "Offline Speaking", "تشخیص گفتار بدون اینترنت", OfflineSpeechActivity.class);
        addNavigationCard(page, "Pronunciation Lab", "فرهنگ تلفظ آفلاین و تمرین شنیدن", PronunciationActivity.class);
        addNavigationCard(page, "🧭  Learning Path", "ده ترم، ۱۲۰ هفته، ۷۲۰ جلسه و آزمون‌های مرحله‌ای", LearningPathActivity.class);
        addNavigationCard(page, "📝  Assessment Center", "تعیین سطح یکپارچه و آزمون مستقل مهارت‌ها", AssessmentCenterActivity.class);
        addNavigationCard(page, "📈  Progress Report", "گزارش نمرات، استمرار و میزان پیشرفت مهارت‌ها", ProgressActivity.class);
        addNavigationCard(page, "🔁  Mistake Review", "مرور فاصله‌دار اشتباهات موعددار · " + ProgressStore.dueMistakeCount(this) + " سؤال آماده", MistakeReviewActivity.class);
        addNavigationCard(page, "📚  Advanced Lessons", "کتابخانه تکمیلی ۱۲ درس نسخه قبلی B2–C1", LessonLibraryActivity.class);
        addNavigationCard(page, "🗂  Phrase Library", "بانک عبارت‌های پیشرفته نسخه قبلی", PhraseBankActivity.class);
        Ui.gap(page, 12);
        Ui.add(page, Ui.text(this, "Offline-first · Progress saved on this device", 11, Ui.MUTED, false));
    }

    private String nextLevel(String level) {
        if ("A1".equals(level) || "Below A1".equals(level)) return "A2 / B1";
        if ("A2".equals(level)) return "B1";
        if ("B1".equals(level) || "B1+".equals(level)) return "B2";
        if ("B2".equals(level) || "B2+".equals(level)) return "C1";
        return "C1 mastery";
    }

    private void addStat(LinearLayout row, String emoji, String value, String label, float weight) {
        LinearLayout card = Ui.card(this, Ui.WHITE);
        card.setPadding(Ui.dp(this, 10), Ui.dp(this, 11), Ui.dp(this, 10), Ui.dp(this, 11));
        Ui.add(card, Ui.text(this, emoji + "  " + value, 17, Ui.INK, true));
        Ui.gap(card, 3);
        Ui.add(card, Ui.text(this, label, 10, Ui.MUTED, false));
        row.addView(card, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight));
    }

    private void addSkill(LinearLayout row, String icon, String title, String desc, int bg, int fg, String skill) {
        LinearLayout card = Ui.card(this, bg);
        card.setPadding(Ui.dp(this, 13), Ui.dp(this, 14), Ui.dp(this, 13), Ui.dp(this, 14));
        Ui.add(card, Ui.text(this, icon, 24, fg, true));
        Ui.gap(card, 7);
        Ui.add(card, Ui.text(this, title, 15, fg, true));
        Ui.gap(card, 2);
        Ui.add(card, Ui.text(this, desc, 11, Ui.INK, false));
        card.setClickable(true);
        card.setOnClickListener(v -> {
            if ("Speaking".equals(skill)) {
                startActivity(new Intent(this, ConversationActivity.class));
                return;
            }
            Intent intent = new Intent(this, AssessmentActivity.class);
            intent.putExtra("mode", "skill");
            intent.putExtra("skill", skill);
            startActivity(intent);
        });
        row.addView(card, new LinearLayout.LayoutParams(0, Ui.dp(this, 116), 1f));
    }

    private void addNavigationCard(LinearLayout page, String title, String desc, Class<?> activity) {
        LinearLayout card = Ui.outlinedCard(this);
        Ui.add(card, Ui.text(this, title, 16, Ui.INK, true));
        Ui.gap(card, 4);
        Ui.add(card, Ui.text(this, desc, 12, Ui.MUTED, false));
        card.setClickable(true);
        card.setOnClickListener(v -> startActivity(new Intent(this, activity)));
        Ui.add(page, card);
        Ui.gap(page, 9);
    }

}
