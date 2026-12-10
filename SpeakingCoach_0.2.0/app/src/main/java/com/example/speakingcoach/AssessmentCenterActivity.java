package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AssessmentCenterActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        render();
    }

    private void render() {
        LinearLayout page = Ui.page(this);
        Button back = Ui.button(this, "←  بازگشت", false);
        back.setOnClickListener(v -> finish());
        Ui.add(page, back);
        Ui.gap(page, 16);
        Ui.add(page, Ui.title(this, "Assessment Center", 26));
        Ui.gap(page, 4);
        Ui.add(page, Ui.text(this, "مرکز تعیین سطح و ارزیابی مهارت‌های زبان", 13, Ui.MUTED, false));
        Ui.gap(page, 18);

        LinearLayout placement = Ui.card(this, Ui.NAVY);
        placement.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF315C91, 20));
        Ui.add(placement, Ui.text(this, "🎯  PLACEMENT TEST", 12, 0xFFBFD7FF, true));
        Ui.gap(placement, 8);
        Ui.add(placement, Ui.text(this, "سطح واقعی زبانت را پیدا کن", 21, Ui.WHITE, true));
        Ui.gap(placement, 6);
        Ui.add(placement, Ui.text(this, "۲۵ سؤال از A1 تا C1 · حدود ۱۰ تا ۱۵ دقیقه · گرامر، واژگان، درک مطلب و شنیدار TTS.", 13, 0xFFE3EDFF, false));
        Ui.gap(placement, 13);
        Button start = Ui.button(this, ProgressStore.hasPlacement(this) ? "تکرار آزمون تعیین سطح" : "شروع آزمون تعیین سطح  ←", true);
        start.setOnClickListener(v -> startTest("placement", null));
        Ui.add(placement, start);
        Ui.add(page, placement);
        Ui.gap(page, 18);

        Ui.section(page, "ارزیابی سطح انتخابی", "اگر می‌خواهی آمادگی خودت را برای یک سطح مشخص بسنجی.");
        String[] levels = {"A1", "A2", "B1", "B2", "C1"};
        LinearLayout row = Ui.row(this);
        for (int i = 0; i < levels.length; i++) {
            final String level = levels[i];
            Button b = Ui.button(this, level, level.equals("B1"));
            b.setTextSize(12);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, 46), 1f);
            if (i > 0) p.leftMargin = Ui.dp(this, 5);
            row.addView(b, p);
            b.setOnClickListener(v -> startTest("level", level));
        }
        Ui.add(page, row);
        Ui.gap(page, 18);

        Ui.section(page, "آزمون‌های مسیر یادگیری", "پس از شروع برنامه آموزشی، این ارزیابی‌ها به‌صورت خودکار فعال می‌شوند.");
        addLocked(page, "🗓  آزمون هفتگی", "مرور و سنجش شش جلسه گذشته");
        addLocked(page, "📊  ارزیابی ماهانه", "جمع‌بندی چهار هفته تمرین");
        addLocked(page, "🏅  آزمون جامع ترمی", "ارزیابی پایان سه ماه و بررسی آمادگی ارتقا");
        addLocked(page, "🎓  آزمون احراز سطح", "مقایسه با آزمون اولیه و بررسی رسیدن به سطح بعدی");
    }

    private void addLocked(LinearLayout page, String title, String desc) {
        LinearLayout card = Ui.outlinedCard(this);
        TextView t = Ui.text(this, title, 16, Ui.INK, true);
        Ui.add(card, t);
        Ui.gap(card, 4);
        Ui.add(card, Ui.text(this, desc, 12, Ui.MUTED, false));
        Ui.gap(card, 7);
        Ui.add(card, Ui.chip(this, "پس از آماده‌شدن برنامه آموزشی فعال می‌شود", 0xFFF0F2F6, Ui.MUTED));
        Ui.add(page, card);
        Ui.gap(page, 9);
    }

    private void startTest(String mode, String target) {
        Intent intent = new Intent(this, AssessmentActivity.class);
        intent.putExtra("mode", mode);
        if (target != null) intent.putExtra("target_level", target);
        startActivity(intent);
    }
}
