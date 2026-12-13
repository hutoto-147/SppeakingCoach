package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

/** Curated sample shelf for the selected offline voice pack. */
public class AudioLibraryActivity extends Activity {
    private SpeechHelper speech;
    private static final String[] GROUPS = {
            "Everyday English", "Learning & study", "Travel & experiences", "Work & technology"
    };
    private static final String[][] CLIPS = {
            {"Good morning. How are you today?", "Could you please repeat that more slowly?", "I would like to order a cup of coffee."},
            {"I am learning English every day.", "Practice makes progress.", "Could you give me a specific example?"},
            {"I visited a beautiful city last summer.", "I enjoy learning about different cultures.", "The journey was long, but it was worth it."},
            {"Teamwork helps us solve difficult problems.", "Technology has changed the way we communicate.", "In my opinion, privacy is very important."}
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        speech = new SpeechHelper(this);
        render();
    }

    private void render() {
        LinearLayout page = Ui.page(this);
        Ui.add(page, Ui.title(this, "Offline Audio Library", 25));
        Ui.add(page, Ui.text(this, "نمونه‌های شنیداری با صدای انتخاب‌شده در تنظیمات. برای تغییر صدای زنانه یا مردانه وارد تنظیمات شو.", 13, Ui.MUTED, false));
        Ui.gap(page, 10);
        Button settings = Ui.button(this, "تنظیم صدای زنانه / مردانه", false);
        settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        Ui.add(page, settings);
        Ui.gap(page, 12);
        for (int i = 0; i < GROUPS.length; i++) {
            final String[] clips = CLIPS[i];
            Ui.section(page, GROUPS[i], "برای شنیدن جمله روی دکمه پخش بزن.");
            for (String clip : clips) {
                LinearLayout card = Ui.outlinedCard(this);
                Ui.add(card, Ui.english(this, clip, 14, Ui.INK, true));
                Ui.gap(card, 6);
                Button play = Ui.button(this, "▶  پخش جمله", false);
                play.setOnClickListener(v -> speech.speak(clip));
                Ui.add(card, play);
                Ui.add(page, card);
                Ui.gap(page, 7);
            }
        }
    }

    @Override protected void onStop() { if (speech != null) speech.stop(); super.onStop(); }
    @Override protected void onDestroy() { if (speech != null) speech.shutdown(); super.onDestroy(); }
}
