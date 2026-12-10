package com.example.speakingcoach;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import org.json.JSONArray;
import org.json.JSONObject;

public class MistakeReviewActivity extends Activity {
    private JSONArray due;
    private int index;
    private int selected = -1;
    private boolean checked;
    private boolean answeredCurrent;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        due = ProgressStore.dueMistakes(this);
        if (state != null) {
            index = state.getInt("index", 0);
            selected = state.getInt("selected", -1);
            checked = state.getBoolean("checked", false);
            answeredCurrent = state.getBoolean("answeredCurrent", false);
        }
        render();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("index", index); out.putInt("selected", selected);
        out.putBoolean("checked", checked); out.putBoolean("answeredCurrent", answeredCurrent);
        super.onSaveInstanceState(out);
    }

    private void render() {
        LinearLayout page = Ui.page(this);
        Button back = Ui.button(this, "← بازگشت", false);
        back.setOnClickListener(v -> finish());
        Ui.add(page, back); Ui.gap(page, 15);
        Ui.add(page, Ui.title(this, "Mistake Review", 24));
        Ui.add(page, Ui.text(this, "مرور فاصله‌دار اشتباهات قبلی", 12, Ui.MUTED, false));
        Ui.gap(page, 14);

        if (due.length() == 0 || index >= due.length()) {
            LinearLayout card = Ui.card(this, 0xFFEAF6EF);
            Ui.add(card, Ui.text(this, "فعلاً اشتباه موعددار نداری!", 18, Ui.GREEN, true));
            Ui.gap(card, 5);
            Ui.add(card, Ui.text(this, "بانک مرور تو " + ProgressStore.totalMistakeCount(this) + " سؤال دارد. سؤال‌ها طبق فاصله‌های ۱، ۳، ۷، ۱۴ و ۳۰ روزه دوباره نمایش داده می‌شوند.", 13, Ui.INK, false));
            Ui.add(page, card);
            return;
        }
        try {
            JSONObject q = due.getJSONObject(index);
            Ui.add(page, Ui.text(this, "سؤال " + (index + 1) + " از " + due.length(), 12, Ui.BLUE, true));
            Ui.gap(page, 7);
            Ui.add(page, Ui.progress(this, due.length(), index + 1, Ui.BLUE));
            Ui.gap(page, 14);
            LinearLayout card = Ui.outlinedCard(this);
            Ui.add(card, Ui.english(this, q.optString("prompt"), 17, Ui.NAVY, true));
            Ui.gap(card, 12);
            JSONArray options = q.getJSONArray("options");
            for (int i = 0; i < options.length(); i++) {
                final int choice = i;
                Button b = Ui.button(this, (char)('A' + i) + "   " + options.getString(i), selected == i);
                b.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
                b.setOnClickListener(v -> { if (!checked) { selected = choice; render(); } });
                Ui.add(card, b); Ui.gap(card, 6);
            }
            if (checked) {
                boolean correct = selected == q.optInt("correctIndex", -1);
                LinearLayout feedback = Ui.card(this, correct ? 0xFFEAF6EF : 0xFFFFF2E7);
                Ui.add(feedback, Ui.text(this, correct ? "✓ درست؛ فاصله مرور بعدی افزایش یافت." : "پاسخ درست: " + options.optString(q.optInt("correctIndex", 0)), 13, correct ? Ui.GREEN : Ui.ORANGE, true));
                Ui.gap(feedback, 4);
                Ui.add(feedback, Ui.text(this, q.optString("explanation"), 12, Ui.MUTED, false));
                Ui.add(card, feedback);
            }
            Ui.add(page, card); Ui.gap(page, 12);
            if (!checked) {
                Button check = Ui.button(this, "بررسی پاسخ", true);
                check.setEnabled(selected >= 0);
                check.setOnClickListener(v -> {
                    if (selected < 0) return;
                    boolean correct = selected == q.optInt("correctIndex", -1);
                    ProgressStore.reviewMistake(this, q.optString("key"), correct);
                    answeredCurrent = true;
                    checked = true;
                    render();
                });
                Ui.add(page, check);
            } else {
                Button next = Ui.button(this, index == due.length() - 1 ? "پایان مرور" : "سؤال بعدی  ←", true);
                next.setOnClickListener(v -> { index++; selected = -1; checked = false; render(); });
                Ui.add(page, next);
            }
        } catch (Exception e) {
            Ui.add(page, Ui.text(this, "سؤال مرور بارگذاری نشد.", 13, Ui.ORANGE, false));
        }
    }
}
