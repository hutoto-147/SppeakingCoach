package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

/** Curated library: vocabulary, graded reading, reference lessons and phrase resources. */
public class LibraryActivity extends Activity {
    @Override protected void onCreate(Bundle state) { super.onCreate(state); render(); }

    private void render() {
        LinearLayout page = Ui.tabPage(this, 3);
        Ui.add(page, Ui.title(this, "Learning Library", 26));
        Ui.add(page, Ui.text(this, "منابع آموزشی را براساس سطح، موضوع و نوع مهارت پیدا کن.", 13, Ui.MUTED, false));
        Ui.gap(page, 15);
        Ui.section(page, "Build your vocabulary", "واژه‌ها، عبارت‌ها و تلفظ.");
        LinearLayout row1 = Ui.row(this);
        addTile(row1, "🔤", "Vocabulary", "فلش‌کارت و مرور", 0xFFE9F0FF, Ui.BLUE, PracticeLibraryActivity.class);
        Ui.horizontalGap(row1, 10);
        addTile(row1, "🗣", "Pronunciation", "فرهنگ تلفظ", 0xFFE8F5EF, Ui.GREEN, PronunciationActivity.class);
        Ui.add(page, row1);
        Ui.gap(page, 10);
        Ui.section(page, "Read & explore", "متن‌های سطح‌بندی‌شده و آموزش تکمیلی.");
        LinearLayout row2 = Ui.row(this);
        addTile(row2, "📚", "Stories", "داستان و Shadowing", 0xFFFFF1E3, Ui.ORANGE, StoryActivity.class);
        Ui.horizontalGap(row2, 10);
        addTile(row2, "📘", "Lessons", "درس‌های مرجع", 0xFFF0EBFA, Ui.PURPLE, LessonLibraryActivity.class);
        Ui.add(page, row2);
        Ui.gap(page, 10);
        Ui.section(page, "Useful language", "عبارت‌های آماده و کاربردی در موقعیت‌های واقعی.");
        addCard(page, "Visual English", "تمرین تصویری حروف اضافه و موقعیت اشیا", VisualEnglishActivity.class);
        addCard(page, "Phrase bank", "عبارت‌های کاربردی، ساختارها و نمونه‌های پیشرفته", PhraseBankActivity.class);
        addCard(page, "Offline audio", "نمونه‌های شنیداری با صدای انتخاب‌شده زنانه یا مردانه", AudioLibraryActivity.class);
    }

    private void addTile(LinearLayout row, String icon, String title, String subtitle, int color, int foreground, Class<?> target) {
        LinearLayout tile = Ui.card(this, color);
        tile.setPadding(Ui.dp(this, 13), Ui.dp(this, 14), Ui.dp(this, 13), Ui.dp(this, 14));
        Ui.add(tile, Ui.text(this, icon, 25, foreground, true));
        Ui.gap(tile, 8);
        Ui.add(tile, Ui.text(this, title, 14, foreground, true));
        Ui.add(tile, Ui.text(this, subtitle, 10, Ui.INK, false));
        tile.setClickable(true);
        tile.setOnClickListener(v -> startActivity(new Intent(this, target)));
        row.addView(tile, new LinearLayout.LayoutParams(0, Ui.dp(this, 112), 1f));
    }

    private void addCard(LinearLayout page, String title, String desc, Class<?> target) {
        LinearLayout card = Ui.outlinedCard(this);
        Ui.add(card, Ui.title(this, title, 16));
        Ui.gap(card, 4);
        Ui.add(card, Ui.text(this, desc, 12, Ui.MUTED, false));
        card.setClickable(true);
        card.setOnClickListener(v -> startActivity(new Intent(this, target)));
        Ui.add(page, card);
        Ui.gap(page, 9);
    }
}
