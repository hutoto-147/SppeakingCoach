package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AssessmentCenterActivity extends Activity {
    @Override protected void onCreate(Bundle state) { super.onCreate(state); render(); }
    @Override protected void onResume() { super.onResume(); render(); }

    private void render() {
        LinearLayout page = Ui.page(this);
        Button back = Ui.button(this, "← بازگشت", false);
        back.setOnClickListener(v -> finish());
        Ui.add(page, back);
        Ui.gap(page, 15);
        Ui.add(page, Ui.title(this, "Assessment Center", 26));
        Ui.add(page, Ui.text(this, "مرکز تعیین سطح، سنجش مهارت و ارزیابی پیشرفت", 13, Ui.MUTED, false));
        Ui.gap(page, 17);

        LinearLayout placement = Ui.card(this, Ui.NAVY);
        placement.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF315C91, 20));
        Ui.add(placement, Ui.text(this, "🎯  PLACEMENT TEST", 12, 0xFFBFD7FF, true));
        Ui.gap(placement, 8);
        Ui.add(placement, Ui.text(this, "سطح واقعی زبانت را پیدا کن", 21, Ui.WHITE, true));
        Ui.gap(placement, 6);
        Ui.add(placement, Ui.text(this, "آزمون غربالگری آفلاین A1 تا C1 · ۲۵ سؤال · گرامر، واژگان، خواندن و شنیدار.", 12, 0xFFE3EDFF, false));
        if (ProgressStore.hasPlacement(this)) {
            Ui.gap(placement, 7);
            Ui.add(placement, Ui.text(this, "نتیجه آخر: " + ProgressStore.placementLevel(this) + " · " + ProgressStore.placementScore(this) + "%", 13, Ui.WHITE, true));
        }
        Ui.gap(placement, 11);
        Button start = Ui.button(this, ProgressStore.hasPlacement(this) ? "تکرار آزمون تعیین سطح" : "شروع آزمون تعیین سطح  ←", true);
        start.setOnClickListener(v -> startTest("placement", null));
        Ui.add(placement, start);
        Ui.add(page, placement);
        Ui.gap(page, 17);

        Ui.section(page, "ارزیابی سطح انتخابی", "آمادگی اولیه خودت را برای سطح مشخص‌شده بررسی کن.");
        String[] levels = {"A1", "A2", "B1", "B2", "C1"};
        LinearLayout row1 = Ui.row(this);
        for (int i = 0; i < levels.length; i++) {
            final String level = levels[i];
            Button b = Ui.button(this, level, level.equals("B1"));
            b.setTextSize(11);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1f);
            if (i > 0) p.leftMargin = Ui.dp(this, 4);
            row1.addView(b, p);
            b.setOnClickListener(v -> startTest("level", level));
        }
        Ui.add(page, row1);
        Ui.gap(page, 17);

        Ui.section(page, "Skill checks", "آزمون مستقل برای مهارت‌های دارای بانک سؤال فعلی.");
        addSkill(page, "Grammar", "ساختار و قواعد زبان");
        addSkill(page, "Vocabulary", "واژگان و کاربرد");
        addSkill(page, "Reading", "درک مطلب");
        addSkill(page, "Listening", "درک شنیداری با متن صوتی TTS");
        LinearLayout speaking = Ui.outlinedCard(this);
        Ui.add(speaking, Ui.text(this, "Speaking · ارزیابی گفتار", 15, Ui.INK, true));
        Ui.gap(speaking, 4);
        Ui.add(speaking, Ui.text(this, "مکالمه پنج‌مرحله‌ای شاخه‌ای با بازخورد قانون‌محور آفلاین. این نمره تلفظ یا تحلیل معنایی عمیق نیست.", 12, Ui.MUTED, false));
        Ui.gap(speaking, 7);
        Button speak = Ui.button(this, "شروع مکالمه پنج‌مرحله‌ای", true);
        speak.setOnClickListener(v -> startActivity(new Intent(this, ConversationActivity.class)));
        Ui.add(speaking, speak);
        Ui.add(page, speaking);
        Ui.gap(page, 17);

        Ui.section(page, "Course assessments", "آزمون‌های هفتگی، ماهانه و ترمی براساس تکمیل واقعی جلسات باز می‌شوند.");
        LinearLayout course = Ui.card(this, 0xFFEAF6EF);
        Ui.add(course, Ui.text(this, "۷۲ آزمون هفتگی · ۱۸ ارزیابی ماهانه · ۶ آزمون جامع ترمی", 14, Ui.GREEN, true));
        Ui.gap(course, 5);
        Ui.add(course, Ui.text(this, "حدنصاب قبولی ۷۰٪ است. در صورت نیاز می‌توانی آزمون را تکرار کنی؛ اشتباه‌ها همراه با توضیح نمایش داده می‌شوند.", 12, 0xFF476D5B, false));
        Ui.gap(course, 9);
        Button path = Ui.button(this, "مشاهده تقویم آزمون‌ها و مسیر یادگیری  ←", true);
        path.setOnClickListener(v -> startActivity(new Intent(this, LearningPathActivity.class)));
        Ui.add(course, path);
        Ui.add(page, course);
    }

    private void addSkill(LinearLayout page, String skill, String desc) {
        LinearLayout card = Ui.outlinedCard(this);
        Ui.add(card, Ui.text(this, skill, 15, Ui.INK, true));
        Ui.gap(card, 3);
        Ui.add(card, Ui.text(this, desc, 12, Ui.MUTED, false));
        Ui.gap(card, 7);
        Button test = Ui.button(this, "شروع آزمون مهارت", false);
        test.setOnClickListener(v -> startTest("skill", skill));
        Ui.add(card, test);
        Ui.add(page, card);
        Ui.gap(page, 8);
    }

    private void startTest(String mode, String target) {
        Intent intent = new Intent(this, AssessmentActivity.class);
        intent.putExtra("mode", mode);
        if (target != null) intent.putExtra("target_level", target);
        startActivity(intent);
    }
}
