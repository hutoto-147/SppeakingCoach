package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import org.json.JSONArray;
import org.json.JSONObject;

public class LessonLibraryActivity extends Activity {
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
        Ui.add(page, Ui.title(this, "Advanced Lesson Library", 23));
        Ui.gap(page, 4);
        Ui.add(page, Ui.text(this, "۱۲ درس پیشرفته نسخه قبلی (B2–C1). این مجموعه مسیر اصلی جدید B1 نیست.", 12, Ui.MUTED, false));
        Ui.gap(page, 14);
        try {
            JSONArray lessons = LessonRepository.all(this);
            for (int i = 0; i < lessons.length(); i++) {
                JSONObject lesson = lessons.getJSONObject(i);
                int id = lesson.getInt("id");
                boolean done = ProgressStore.completed(this, id);
                LinearLayout card = Ui.outlinedCard(this);
                Ui.add(card, Ui.text(this, (done ? "✓  " : "○  ") + lesson.getString("title"), 16, done ? Ui.GREEN : Ui.NAVY, true));
                Ui.gap(card, 5);
                Ui.add(card, Ui.text(this, "Lesson " + id + " · " + lesson.getString("level"), 11, Ui.BLUE, true));
                Ui.gap(card, 4);
                Ui.add(card, Ui.text(this, lesson.getString("subtitle"), 12, Ui.MUTED, false));
                card.setClickable(true);
                card.setOnClickListener(v -> {
                    Intent intent = new Intent(this, LessonActivity.class);
                    intent.putExtra("lesson_id", id);
                    startActivity(intent);
                });
                Ui.add(page, card);
                Ui.gap(page, 9);
            }
        } catch (Exception e) {
            Ui.add(page, Ui.text(this, "خطا در بارگذاری درس‌ها: " + e.getMessage(), 14, Ui.INK, false));
        }
    }
}
