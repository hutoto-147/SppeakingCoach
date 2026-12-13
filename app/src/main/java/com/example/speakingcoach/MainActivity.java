package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

/** Calm dashboard: one next action, two compact sections and no repeated feature catalogue. */
public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle state) { super.onCreate(state); }
    @Override protected void onResume() { super.onResume(); render(); }

    private void render() {
        LinearLayout page = Ui.tabPage(this, 0);
        LinearLayout top = Ui.row(this);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.english_coach_icon);
        logo.setContentDescription("English Coach");
        top.addView(logo, new LinearLayout.LayoutParams(Ui.dp(this, 46), Ui.dp(this, 46)));
        Ui.horizontalGap(top, 10);
        LinearLayout brand = Ui.column(this);
        Ui.add(brand, Ui.text(this, "ENGLISH COACH", 10, Ui.BLUE, true));
        Ui.add(brand, Ui.title(this, "Your learning space", 21));
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1f));
        Button settings = Ui.button(this, "⚙", false);
        settings.setMinWidth(Ui.dp(this, 44));
        settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        top.addView(settings);
        Ui.add(page, top);
        Ui.gap(page, 16);

        String level = ProgressStore.hasPlacement(this) ? ProgressStore.currentLevel(this) : "Not assessed";
        LinearLayout hero = Ui.card(this, Ui.NAVY);
        hero.setBackground(Ui.gradient(this, 0xFF17345F, 0xFF3977C5, 22));
        Ui.add(hero, Ui.text(this, "YOUR PERSONAL ENGLISH COACH", 10, 0xFFBED7FF, true));
        Ui.gap(hero, 7);
        Ui.add(hero, Ui.text(this, ProgressStore.hasPlacement(this) ? "Welcome back!" : "Start your English journey", 23, Ui.WHITE, true));
        Ui.gap(hero, 4);
        Ui.add(hero, Ui.text(this, ProgressStore.hasPlacement(this)
                ? "سطح فعلی تخمینی: " + level + "  ·  " + ProgressStore.completedCourseSessions(this) + " از ۷۲۰ جلسه تکمیل شده"
                : "با یک آزمون کوتاه یا جامع، نقطه شروع مناسب خودت را پیدا کن.", 12, 0xFFE2ECFC, false));
        Ui.gap(hero, 13);
        Button continueButton = Ui.button(this, ProgressStore.hasPlacement(this) ? "ادامه برنامه امروز  ←" : "شروع تعیین سطح  ←", true);
        continueButton.setOnClickListener(v -> startActivity(new Intent(this,
                ProgressStore.hasPlacement(this) ? DailyPracticeActivity.class : AssessmentCenterActivity.class)));
        Ui.add(hero, continueButton);
        Ui.add(page, hero);
        Ui.gap(page, 17);

        Ui.section(page, "Today", "یک هدف کوچک و پیوسته، بهتر از تمرین پراکنده است.");
        LinearLayout daily = Ui.outlinedCard(this);
        LinearLayout dailyRow = Ui.row(this);
        LinearLayout dailyText = Ui.column(this);
        Ui.add(dailyText, Ui.title(this, "Daily learning plan", 17));
        Ui.add(dailyText, Ui.text(this, "۱۵ تا ۲۰ دقیقه · چهار مهارت · مرور هوشمند", 11, Ui.MUTED, false));
        dailyRow.addView(dailyText, new LinearLayout.LayoutParams(0, -2, 1f));
        Ui.addWrap(dailyRow, Ui.chip(this, "TODAY", 0xFFE7F1FF, Ui.BLUE));
        Ui.add(daily, dailyRow);
        Ui.gap(daily, 10);
        Button dailyButton = Ui.button(this, "مشاهده برنامه روزانه", true);
        dailyButton.setOnClickListener(v -> startActivity(new Intent(this, DailyPracticeActivity.class)));
        Ui.add(daily, dailyButton);
        Ui.add(page, daily);
        Ui.gap(page, 18);

        Ui.section(page, "Quick access", "چهار میان‌بر اصلی؛ سایر امکانات در بخش‌های اختصاصی قرار دارند.");
        LinearLayout first = Ui.row(this);
        addQuick(first, "🧭", "Placement test", "آزمون تعیین سطح", 0xFFE9F0FF, Ui.BLUE,
                () -> startActivity(new Intent(this, AssessmentCenterActivity.class)));
        Ui.horizontalGap(first, 10);
        addQuick(first, "🎙", "Speaking studio", "مکالمه پنج‌مرحله‌ای", 0xFFE8F5EF, Ui.GREEN,
                () -> startActivity(new Intent(this, ConversationActivity.class)));
        Ui.add(page, first);
        Ui.gap(page, 10);
        LinearLayout second = Ui.row(this);
        addQuick(second, "🔁", "Mistake review", "مرور اشتباهات", 0xFFFFF1E3, Ui.ORANGE,
                () -> startActivity(new Intent(this, MistakeReviewActivity.class)));
        Ui.horizontalGap(second, 10);
        addQuick(second, "🏆", "Daily challenge", "چالش و تمرین امروز", 0xFFF0EBFA, Ui.PURPLE,
                () -> startActivity(new Intent(this, DailyPracticeActivity.class)));
        Ui.add(page, second);
        Ui.gap(page, 16);
        LinearLayout snapshot = Ui.row(this);
        Ui.addWeighted(snapshot, Ui.text(this, "🔥  " + ProgressStore.streak(this) + " روز استمرار", 12, Ui.INK, true), 1f);
        Ui.addWrap(snapshot, Ui.text(this, "⚡  " + ProgressStore.xp(this) + " XP", 12, Ui.BLUE, true));
        Ui.add(page, snapshot);
        Ui.gap(page, 8);
        Ui.add(page, Ui.text(this, "Offline-first · Your learning data stays on this device", 10, Ui.MUTED, false));
    }

    private void addQuick(LinearLayout row, String icon, String title, String subtitle, int background,
                          int foreground, Runnable action) {
        LinearLayout card = Ui.card(this, background);
        card.setPadding(Ui.dp(this, 13), Ui.dp(this, 14), Ui.dp(this, 13), Ui.dp(this, 14));
        Ui.add(card, Ui.text(this, icon, 23, foreground, true));
        Ui.gap(card, 7);
        Ui.add(card, Ui.text(this, title, 14, foreground, true));
        Ui.gap(card, 2);
        Ui.add(card, Ui.text(this, subtitle, 10, Ui.INK, false));
        card.setClickable(true);
        card.setOnClickListener(v -> action.run());
        row.addView(card, new LinearLayout.LayoutParams(0, Ui.dp(this, 112), 1f));
    }
}
