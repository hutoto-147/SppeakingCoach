package com.example.speakingcoach;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

public class SettingsActivity extends Activity {
    private SpeechHelper speech;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        speech = new SpeechHelper(this);
        render();
    }
    @Override protected void onResume() { super.onResume(); render(); }

    private void render() {
        LinearLayout page = Ui.page(this);
        Ui.add(page, Ui.title(this, "Settings", 27));
        Ui.add(page, Ui.text(this, "تنظیمات کلی تجربه یادگیری؛ تغییرات بلافاصله در کل برنامه اعمال می‌شوند.", 13, Ui.MUTED, false));
        Ui.gap(page, 18);

        Ui.section(page, "Appearance · تم برنامه", "ظاهر دلخواهت را انتخاب کن.");
        LinearLayout themeRow = Ui.row(this);
        addChoice(themeRow, "روشن", "light", ProgressStore.theme(this), "theme", 1f);
        Ui.horizontalGap(themeRow, 6);
        addChoice(themeRow, "تیره", "dark", ProgressStore.theme(this), "theme", 1f);
        Ui.horizontalGap(themeRow, 6);
        addChoice(themeRow, "سیستم", "system", ProgressStore.theme(this), "theme", 1f);
        Ui.add(page, themeRow);
        Ui.gap(page, 16);

        Ui.section(page, "Accent colour · رنگ اصلی", "رنگ دکمه‌ها و عناصر اصلی برنامه.");
        LinearLayout colorRow1 = Ui.row(this);
        addChoice(colorRow1, "آبی", "blue", ProgressStore.accent(this), "accent", 1f);
        Ui.horizontalGap(colorRow1, 6);
        addChoice(colorRow1, "سبز", "green", ProgressStore.accent(this), "accent", 1f);
        Ui.add(page, colorRow1);
        Ui.gap(page, 6);
        LinearLayout colorRow2 = Ui.row(this);
        addChoice(colorRow2, "بنفش", "purple", ProgressStore.accent(this), "accent", 1f);
        Ui.horizontalGap(colorRow2, 6);
        addChoice(colorRow2, "صورتی", "rose", ProgressStore.accent(this), "accent", 1f);
        Ui.add(page, colorRow2);
        Ui.gap(page, 16);

        Ui.section(page, "Reading · اندازه فونت", "برای خوانایی بیشتر می‌توانی متن‌ها را بزرگ‌تر کنی.");
        LinearLayout fontRow = Ui.row(this);
        addFontChoice(fontRow, "کوچک", 0.9f);
        Ui.horizontalGap(fontRow, 5);
        addFontChoice(fontRow, "معمولی", 1.0f);
        Ui.horizontalGap(fontRow, 5);
        addFontChoice(fontRow, "بزرگ", 1.1f);
        Ui.horizontalGap(fontRow, 5);
        addFontChoice(fontRow, "خیلی بزرگ", 1.2f);
        Ui.add(page, fontRow);
        Ui.gap(page, 16);

        Ui.section(page, "Audio · سرعت پخش", "سرعت دلخواه را یک‌بار انتخاب کن؛ در تمام درس‌ها و مکالمه‌ها اعمال می‌شود.");
        LinearLayout speed = Ui.row(this);
        addChoice(speed, "آهسته و شمرده 0.55×", "slow", ProgressStore.speechSpeed(this), "speed", 1f);
        Ui.horizontalGap(speed, 6);
        addChoice(speed, "معمولی 1×", "normal", ProgressStore.speechSpeed(this), "speed", 1f);
        Ui.add(page, speed);
        Ui.gap(page, 6);
        LinearLayout speed2 = Ui.row(this);
        addChoice(speed2, "تند 1.30×", "fast", ProgressStore.speechSpeed(this), "speed", 1f);
        Ui.add(page, speed2);
        Ui.gap(page, 8);
        Ui.section(page, "Voice · نوع صدای انگلیسی", "صدای زنانه و مردانه مصنوعی آفلاین برای محتوای ثابت؛ برای متن آزاد از موتور گوشی استفاده می‌شود.");
        LinearLayout voiceRow = Ui.row(this);
        addChoice(voiceRow, "پیش‌فرض", "system", ProgressStore.voiceGender(this), "voice", 1f);
        Ui.horizontalGap(voiceRow, 6);
        addChoice(voiceRow, "زنانه", "female", ProgressStore.voiceGender(this), "voice", 1f);
        Ui.horizontalGap(voiceRow, 6);
        addChoice(voiceRow, "مردانه", "male", ProgressStore.voiceGender(this), "voice", 1f);
        Ui.add(page, voiceRow);
        Ui.gap(page, 8);

        Button preview = Ui.button(this, "▶  شنیدن نمونه با سرعت انتخاب‌شده", true);
        preview.setOnClickListener(v -> speech.speak("Good morning. Today, we are going to practise a useful English conversation. Listen carefully and repeat the key expressions."));
        Ui.add(page, preview);
        Ui.gap(page, 17);

        LinearLayout info = Ui.card(this, 0xFFEAF5EF);
        Ui.add(info, Ui.text(this, "تنظیمات به‌صورت محلی ذخیره می‌شوند.", 14, Ui.GREEN, true));
        Ui.gap(info, 4);
        Ui.add(info, Ui.text(this, "محتوای دوره، نمرات و پیشرفت نیز روی همین گوشی باقی می‌مانند و برای استفاده از درس‌های موجود به اینترنت نیاز نداری.", 12, 0xFF476D5B, false));
        Ui.add(page, info);
        Ui.addBottomBack(this, page, "بازگشت");
    }

    private void addChoice(LinearLayout row, String label, String value, String current, String type, float weight) {
        Button b = Ui.button(this, (value.equals(current) ? "✓ " : "") + label, value.equals(current));
        b.setTextSize(11 * ProgressStore.fontScale(this));
        row.addView(b, new LinearLayout.LayoutParams(0, Ui.dp(this, 44), weight));
        b.setOnClickListener(v -> {
            if ("theme".equals(type)) ProgressStore.setTheme(this, value);
            else if ("accent".equals(type)) ProgressStore.setAccent(this, value);
            else if ("speed".equals(type)) ProgressStore.setSpeechSpeed(this, value);
            else if ("voice".equals(type)) {
                ProgressStore.setVoiceGender(this, value);
                if (speech != null) speech.refreshVoice();
            }
            render();
        });
    }

    private void addFontChoice(LinearLayout row, String label, float scale) {
        boolean selected = Math.abs(ProgressStore.fontScale(this) - scale) < 0.01f;
        Button b = Ui.button(this, (selected ? "✓ " : "") + label, selected);
        b.setTextSize(10 * ProgressStore.fontScale(this));
        row.addView(b, new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1f));
        b.setOnClickListener(v -> {
            ProgressStore.setFontScale(this, scale);
            render();
        });
    }

    @Override protected void onDestroy() {
        if (speech != null) speech.shutdown();
        super.onDestroy();
    }
}
