package com.example.speakingcoach;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

public class LearningPathActivity extends Activity {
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
        String level = ProgressStore.currentLevel(this);
        String target = "B2";
        boolean needsBridge = "A1".equals(level) || "A2".equals(level) || "Below A1".equals(level) || "Not assessed".equals(level);
        if ("B2".equals(level) || "C1".equals(level)) target = "C1";
        if ("A1".equals(level) || "A2".equals(level) || "Below A1".equals(level) || "Not assessed".equals(level)) target = "B2";
        LinearLayout hero = Ui.card(this, Ui.NAVY);
        hero.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF315C91, 22));
        Ui.add(hero, Ui.text(this, "YOUR LEARNING JOURNEY", 12, 0xFFBFD7FF, true));
        Ui.gap(hero, 7);
        String levelLabel = ProgressStore.hasPlacement(this) ? level : "تعیین سطح نشده";
        Ui.add(hero, Ui.text(this, levelLabel + "  →  " + target, 25, Ui.WHITE, true));
        Ui.gap(hero, 5);
        Ui.add(hero, Ui.text(this, "برنامه هدف‌گذاری‌شده شامل سه ترم سه‌ماهه، ۱۲ هفته در هر ترم و شش جلسه تمرین به‌علاوه یک روز مرور در هر هفته است.", 13, 0xFFE3EDFF, false));
        Ui.add(page, hero);
        Ui.gap(page, 14);
        if (!ProgressStore.hasPlacement(this)) {
            LinearLayout assess = Ui.card(this, 0xFFE9F1FF);
            Ui.add(assess, Ui.text(this, "اول مسیرت را شخصی‌سازی کنیم", 15, Ui.BLUE, true));
            Ui.gap(assess, 5);
            Ui.add(assess, Ui.text(this, "با انجام آزمون تعیین سطح، نقطه شروع و مرحله آماده‌سازی مناسب مشخص می‌شود.", 12, Ui.INK, false));
            Ui.gap(assess, 8);
            Button assessButton = Ui.button(this, "شروع تعیین سطح", true);
            assessButton.setOnClickListener(v -> startActivity(new android.content.Intent(this, AssessmentCenterActivity.class)));
            Ui.add(assess, assessButton);
            Ui.add(page, assess);
            Ui.gap(page, 14);
        }
        if (needsBridge) {
            LinearLayout bridge = Ui.card(this, 0xFFFFF2E4);
            Ui.add(bridge, Ui.text(this, "مرحله آماده‌سازی پیش از B1", 15, 0xFF9B6224, true));
            Ui.gap(bridge, 5);
            Ui.add(bridge, Ui.text(this, "بر اساس تعیین سطح، ابتدا مباحث پایه و ضعف‌های A1/A2 مرور می‌شوند. پس از احراز B1، برنامه سه‌ترمی B1 تا B2 شروع می‌شود.", 12, 0xFF805D35, false));
            Ui.add(page, bridge);
            Ui.gap(page, 15);
        }
        Ui.section(page, "برنامه سه‌ترمی", "هر ترم پس از ارزیابی جامع قابل تمدید یا تأیید می‌شود.");
        addTerm(page, 1, "Foundation", "ماه ۱ تا ۳", "تثبیت B1، واژگان پرتکرار و ساختارهای اصلی", "۱۲ هفته · ۷۲ جلسه · ۱۲ آزمون هفتگی · ۳ ارزیابی ماهانه");
        addTerm(page, 2, "Development", "ماه ۴ تا ۶", "گسترش ساختارها، درک شنیداری و مکالمه طولانی‌تر", "۱۲ هفته · ۷۲ جلسه · ۱۲ آزمون هفتگی · ۳ ارزیابی ماهانه");
        addTerm(page, 3, "Advancement", "ماه ۷ تا ۹", "کاربرد طبیعی زبان، استدلال و آمادگی آزمون سطح بعد", "۱۲ هفته · ۷۲ جلسه · ۱۲ آزمون هفتگی · ۳ ارزیابی ماهانه");
        LinearLayout note = Ui.card(this, 0xFFEAF5EF);
        Ui.add(note, Ui.text(this, "هدف روزانه: حداقل ۱۵ دقیقه", 15, Ui.GREEN, true));
        Ui.gap(note, 4);
        Ui.add(note, Ui.text(this, "برای رسیدن مطمئن‌تر به سطح بعد، تمرین تکمیلی اختیاری ۳۰ تا ۴۵ دقیقه‌ای هم در برنامه قرار می‌گیرد. زمان‌بندی سه ترم یک هدف اولیه است و ارتقا فقط با ارزیابی مهارت‌ها انجام می‌شود.", 12, 0xFF476D5B, false));
        Ui.add(page, note);
    }

    private void addTerm(LinearLayout page, int n, String title, String months, String desc, String meta) {
        LinearLayout card = Ui.outlinedCard(this);
        LinearLayout row = Ui.row(this);
        LinearLayout number = Ui.card(this, 0xFFE9F0FF);
        number.setPadding(Ui.dp(this, 11), Ui.dp(this, 8), Ui.dp(this, 11), Ui.dp(this, 8));
        Ui.add(number, Ui.text(this, "T" + n, 16, Ui.BLUE, true));
        row.addView(number, new LinearLayout.LayoutParams(Ui.dp(this, 52), Ui.dp(this, 48)));
        Ui.horizontalGap(row, 11);
        LinearLayout details = Ui.column(this);
        Ui.add(details, Ui.text(this, title, 16, Ui.INK, true));
        Ui.add(details, Ui.text(this, months, 11, Ui.BLUE, true));
        row.addView(details, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Ui.add(card, row);
        Ui.gap(card, 8);
        Ui.add(card, Ui.text(this, desc, 13, Ui.MUTED, false));
        Ui.gap(card, 7);
        Ui.add(card, Ui.text(this, meta, 11, Ui.MUTED, true));
        Ui.gap(card, 8);
        Ui.add(card, Ui.progress(this, 100, 0, Ui.GREEN));
        Ui.add(page, card);
        Ui.gap(page, 10);
    }
}
