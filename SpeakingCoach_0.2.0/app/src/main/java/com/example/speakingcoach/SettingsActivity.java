package com.example.speakingcoach;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

public class SettingsActivity extends Activity {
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
        Ui.add(page, Ui.title(this, "Settings", 26));
        Ui.gap(page, 5);
        Ui.add(page, Ui.text(this, "تنظیمات تجربه یادگیری", 13, Ui.MUTED, false));
        Ui.gap(page, 18);
        Ui.section(page, "سرعت پخش صدا", "این تنظیم روی پخش متن انگلیسی در درس‌ها و بانک عبارت‌ها اعمال می‌شود.");
        LinearLayout card = Ui.outlinedCard(this);
        addSpeed(card, "slow", "آهسته", "0.78×");
        Ui.gap(card, 8);
        addSpeed(card, "normal", "معمولی", "1.0×");
        Ui.gap(card, 8);
        addSpeed(card, "fast", "تند", "1.18×");
        Ui.add(page, card);
        Ui.gap(page, 17);
        Ui.section(page, "وضعیت برنامه", "Speaking Coach در حالت آفلاین هم قابل استفاده است.");
        LinearLayout offline = Ui.card(this, 0xFFEAF5EF);
        Ui.add(offline, Ui.text(this, "✓  محتوای داخلی و پیشرفت روی گوشی ذخیره می‌شوند.", 13, Ui.GREEN, true));
        Ui.gap(offline, 5);
        Ui.add(offline, Ui.text(this, "دانلود بسته‌های جدید از فضای ابری و قابلیت‌های هوش مصنوعی در نسخه‌های بعدی اضافه می‌شوند.", 12, 0xFF476D5B, false));
        Ui.add(page, offline);
    }

    private void addSpeed(LinearLayout parent, String value, String label, String rate) {
        boolean selected = value.equals(ProgressStore.speechSpeed(this));
        Button b = Ui.button(this, (selected ? "✓  " : "   ") + label + "   " + rate, selected);
        b.setOnClickListener(v -> {
            ProgressStore.setSpeechSpeed(this, value);
            render();
        });
        Ui.add(parent, b);
    }
}
