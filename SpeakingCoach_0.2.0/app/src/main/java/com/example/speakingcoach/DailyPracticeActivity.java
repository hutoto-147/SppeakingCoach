package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

public class DailyPracticeActivity extends Activity {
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
        LinearLayout hero = Ui.card(this, Ui.NAVY);
        hero.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF376AA2, 22));
        Ui.add(hero, Ui.text(this, "DAILY PRACTICE", 12, 0xFFBFD7FF, true));
        Ui.gap(hero, 8);
        Ui.add(hero, Ui.text(this, "۱۵ دقیقه برای پیشرفت هر روز", 22, Ui.WHITE, true));
        Ui.gap(hero, 5);
        Ui.add(hero, Ui.text(this, "جلسه روزانه قرار است چهار مهارت را در یک مسیر کوتاه ترکیب کند و با یک آزمون کوچک پایان یابد.", 13, 0xFFE3EDFF, false));
        Ui.add(page, hero);
        Ui.gap(page, 18);
        Ui.section(page, "ساختار جلسه روزانه", "برنامه ثابت و قابل پیگیری");
        addBlock(page, "01", "مرور هوشمند", "۲ دقیقه", "مرور پاسخ‌های اشتباه و واژگان موعددار", 0xFFE9F1FF, Ui.BLUE);
        addBlock(page, "02", "آموزش اصلی", "۵ دقیقه", "یک موضوع گرامر یا واژگان متناسب با سطح", 0xFFF1ECFB, Ui.PURPLE);
        addBlock(page, "03", "تمرین فعال", "۵ دقیقه", "Listening یا Speaking یا تمرین ترکیبی", 0xFFEAF6EF, Ui.GREEN);
        addBlock(page, "04", "آزمون پایانی", "۳ دقیقه", "سنجش یادگیری و ثبت نتیجه جلسه", 0xFFFFF2E4, Ui.ORANGE);
        LinearLayout note = Ui.card(this, 0xFFFFF6E8);
        Ui.add(note, Ui.text(this, "محتوای کامل جلسات در فاز بعدی ساخته می‌شود.", 14, 0xFF8A5A20, true));
        Ui.gap(note, 5);
        Ui.add(note, Ui.text(this, "در این نسخه، ساختار ۱۵ دقیقه‌ای و آزمون تعیین سطح فعال است؛ هنوز درس‌های روزانه B1 و موتور مرور هوشمند کامل نشده‌اند.", 12, 0xFF805D35, false));
        Ui.add(page, note);
        Ui.gap(page, 14);
        Button assessment = Ui.button(this, "رفتن به مرکز ارزیابی", true);
        assessment.setOnClickListener(v -> startActivity(new Intent(this, AssessmentCenterActivity.class)));
        Ui.add(page, assessment);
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
        Ui.add(card, row);
        Ui.add(page, card);
        Ui.gap(page, 9);
    }
}
