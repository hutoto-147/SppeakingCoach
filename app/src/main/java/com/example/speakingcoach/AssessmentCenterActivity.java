package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

public class AssessmentCenterActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        render();
    }

    private void render() {
        LinearLayout page = Ui.page(this);
        Ui.add(page, Ui.title(this, "Assessment Center", 26));
        Ui.add(page, Ui.text(this, "تعیین سطح، سنجش مهارت‌ها و ارزیابی پیشرفت", 13, Ui.MUTED, false));
        Ui.gap(page, 17);

        LinearLayout placement = Ui.card(this, Ui.NAVY);
        placement.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF315C91, 20));
        Ui.add(placement, Ui.text(this, "PLACEMENT TEST", 12, 0xFFBFD7FF, true));
        Ui.gap(placement, 8);
        Ui.add(placement, Ui.text(this, "سطح زبانت را با یک آزمون واحد مشخص کن", 21, Ui.WHITE, true));
        Ui.gap(placement, 6);
        Ui.add(placement, Ui.text(this,
                "آزمون تعیین سطح از A1 تا C1؛ سطح را خود آزمون مشخص می‌کند و نیازی به انتخاب دستی سطح نداری.",
                12, 0xFFE3EDFF, false));
        if (ProgressStore.hasPlacement(this)) {
            Ui.gap(placement, 7);
            Ui.add(placement, Ui.text(this, "آخرین نتیجه: " + ProgressStore.placementLevel(this)
                    + " · " + ProgressStore.placementScore(this) + "%", 13, Ui.WHITE, true));
        }
        Ui.gap(placement, 11);
        Button start = Ui.button(this,
                ProgressStore.hasPlacement(this) ? "تکرار آزمون تعیین سطح" : "شروع آزمون تعیین سطح  ←", true);
        start.setText("آزمون کامل · ۶۰ سؤال");
        start.setOnClickListener(v -> startPlacement(3));
        Ui.add(placement, start);
        Ui.gap(placement, 8);
        Button quick = Ui.button(this, "آزمون سریع · ۲۰ سؤال (تخمینی)", false);
        quick.setOnClickListener(v -> startPlacement(1)); Ui.add(placement, quick);
        Ui.add(page, placement);
        Ui.gap(page, 18);

        Ui.section(page, "ارزیابی مستقل مهارت‌ها", "این آزمون‌ها برای تشخیص نقاط قوت و ضعف هستند و جای آزمون جامع تعیین سطح را نمی‌گیرند.");
        addSkill(page, "Grammar", "ساختار و قواعد زبان");
        addSkill(page, "Vocabulary", "واژگان و کاربرد");
        addSkill(page, "Reading", "درک مطلب");
        addSkill(page, "Listening", "درک شنیداری با صدای انتخاب‌شده دستگاه");

        LinearLayout speaking = Ui.outlinedCard(this);
        Ui.add(speaking, Ui.text(this, "Speaking · ارزیابی گفتار", 15, Ui.INK, true));
        Ui.gap(speaking, 4);
        Ui.add(speaking, Ui.text(this,
                "تمرین مکالمه پنج‌مرحله‌ای با بازخورد متنی. این نسخه هنوز نمره معتبر تلفظ یا تحلیل معنایی عمیق ارائه نمی‌کند.",
                12, Ui.MUTED, false));
        Ui.gap(speaking, 7);
        Button speak = Ui.button(this, "شروع تمرین مکالمه", true);
        speak.setOnClickListener(v -> startActivity(new Intent(this, ConversationActivity.class)));
        Ui.add(speaking, speak);
        Ui.add(page, speaking);
        Ui.gap(page, 17);

        Ui.section(page, "ارزیابی‌های دوره", "آزمون‌های هفتگی، ماهانه و ترمی براساس تکمیل واقعی جلسات باز می‌شوند.");
        LinearLayout course = Ui.card(this, 0xFFEAF6EF);
        Ui.add(course, Ui.text(this, "۱۲۰ آزمون هفتگی · ۳۰ ارزیابی ماهانه · ۱۰ آزمون جامع ترمی", 14, Ui.GREEN, true));
        Ui.gap(course, 5);
        Ui.add(course, Ui.text(this,
                "حدنصاب قبولی ۷۰٪ است. اشتباه‌ها همراه با پاسخ صحیح و توضیح نمایش داده می‌شوند.",
                12, 0xFF476D5B, false));
        Ui.gap(course, 9);
        Button path = Ui.button(this, "مشاهده مسیر یادگیری و آزمون‌ها  ←", true);
        path.setOnClickListener(v -> startActivity(new Intent(this, LearningPathActivity.class)));
        Ui.add(course, path);
        Ui.add(page, course);
        Ui.addBottomBack(this, page, "بازگشت");
    }

    private void addSkill(LinearLayout page, String skill, String desc) {
        LinearLayout card = Ui.outlinedCard(this);
        Ui.add(card, Ui.text(this, skill, 15, Ui.INK, true));
        Ui.gap(card, 3);
        Ui.add(card, Ui.text(this, desc, 12, Ui.MUTED, false));
        Ui.gap(card, 7);
        Button test = Ui.button(this, "شروع آزمون مهارت", false);
        test.setOnClickListener(v -> startSkillTest(skill));
        Ui.add(card, test);
        Ui.add(page, card);
        Ui.gap(page, 8);
    }

    private void startPlacement(int perBand) {
        Intent intent = new Intent(this, AssessmentActivity.class);
        intent.putExtra("mode", "placement");
        intent.putExtra("per_band", perBand);
        startActivity(intent);
        // Keep the assessment centre out of the return stack while the user enters the course.
        finish();
    }

    private void startSkillTest(String skill) {
        Intent intent = new Intent(this, AssessmentActivity.class);
        intent.putExtra("mode", "skill");
        intent.putExtra("skill", skill);
        startActivity(intent);
    }
}
