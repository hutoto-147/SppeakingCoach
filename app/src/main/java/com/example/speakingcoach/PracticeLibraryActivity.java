package com.example.speakingcoach;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Room-backed spaced repetition vocabulary trainer. */
public class PracticeLibraryActivity extends Activity {
    private final List<JSONObject> deck = new ArrayList<>();
    private final Map<String, VocabularyReviewEntity> reviews = new HashMap<>();
    private JSONArray cards;
    private int index;
    private String level = "A1";
    private SpeechHelper speech;
    private boolean destroyed;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        speech = new SpeechHelper(this);
        if (state != null) level = state.getString("level", "A1");
        try (InputStream in = getAssets().open("flashcards.json"); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096]; int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            cards = new JSONArray(new String(out.toByteArray(), StandardCharsets.UTF_8));
        } catch (Exception e) { cards = new JSONArray(); }
        renderPicker();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putString("level", level);
        super.onSaveInstanceState(state);
    }

    private String key(JSONObject card) { return card.optString("level") + "|" + card.optString("word"); }

    private void renderPicker() {
        LinearLayout page = Ui.page(this);
        Ui.add(page, Ui.title(this, "Vocabulary Trainer", 25));
        Ui.add(page, Ui.text(this, "فلش‌کارت‌ها با مرور فاصله‌دار ذخیره می‌شوند. پیشرفت مرور در پایگاه داده محلی Room نگهداری می‌شود.", 13, Ui.MUTED, false));
        Ui.gap(page, 14);
        for (String item : new String[]{"A1", "A2", "B1", "B2", "C1"}) {
            Button b = Ui.button(this, item + " · شروع مرور واژگان", item.equals(level));
            b.setOnClickListener(v -> { level = item; loadDeck(); });
            Ui.add(page, b); Ui.gap(page, 8);
        }
        Ui.add(page, Ui.text(this, "فاصله‌های مرور: ۱، ۳، ۷، ۱۴ و ۳۰ روز · پاسخ نادرست: مرور مجدد پس از ۱۰ دقیقه.", 11, Ui.MUTED, false));
    }

    private void loadDeck() {
        LinearLayout loading = Ui.page(this);
        Ui.add(loading, Ui.title(this, "Loading vocabulary…", 20));
        VocabularyReviewStore.loadAll(this, rows -> {
            if (destroyed) return;
            reviews.clear();
            for (VocabularyReviewEntity row : rows) reviews.put(row.key, row);
            deck.clear(); index = 0;
            long now = System.currentTimeMillis();
            for (int i = 0; i < cards.length(); i++) {
                JSONObject card = cards.optJSONObject(i);
                if (card == null || !level.equals(card.optString("level"))) continue;
                VocabularyReviewEntity review = reviews.get(key(card));
                if (review == null || review.dueAt <= now) deck.add(card);
            }
            Collections.sort(deck, Comparator.comparingLong(card -> {
                VocabularyReviewEntity review = reviews.get(key(card));
                return review == null ? 0L : review.dueAt;
            }));
            if (deck.size() > 25) deck.subList(25, deck.size()).clear();
            renderCard();
        });
    }

    private void renderCard() {
        LinearLayout page = Ui.page(this);
        Ui.add(page, Ui.title(this, level + " · Flashcards", 24));
        if (index >= deck.size()) {
            Ui.add(page, Ui.text(this, "آفرین! کارت‌های موعددار این نوبت تمام شدند.", 16, Ui.GREEN, true));
            Button again = Ui.button(this, "بازگشت به انتخاب سطح", true);
            again.setOnClickListener(v -> renderPicker()); Ui.add(page, again);
            return;
        }
        JSONObject card = deck.get(index);
        Ui.add(page, Ui.text(this, "کارت " + (index + 1) + " از " + deck.size(), 12, Ui.MUTED, false));
        Ui.add(page, Ui.progress(this, deck.size(), index + 1, Ui.BLUE));
        Ui.gap(page, 15);
        LinearLayout face = Ui.card(this, Ui.NAVY);
        face.setBackground(Ui.gradient(this, 0xFF19375C, 0xFF3970B8, 20));
        Ui.add(face, Ui.text(this, "ENGLISH WORD", 10, 0xFFBFD7FF, true));
        Ui.gap(face, 8);
        Ui.add(face, Ui.english(this, card.optString("word"), 29, Ui.WHITE, true));
        Ui.add(page, face); Ui.gap(page, 12);
        Button listen = Ui.button(this, "🔊  شنیدن تلفظ", false);
        listen.setOnClickListener(v -> speech.speak(card.optString("word")));
        Ui.add(page, listen); Ui.gap(page, 8);
        Button reveal = Ui.button(this, "نمایش معنی و مثال", true);
        Ui.add(page, reveal);
        LinearLayout details = Ui.outlinedCard(this);
        details.setVisibility(android.view.View.GONE);
        Ui.gap(details, 5);
        Ui.add(details, Ui.title(this, card.optString("meaning"), 20));
        Ui.gap(details, 5);
        Ui.add(details, Ui.english(this, card.optString("example"), 16, Ui.INK, false));
        Ui.gap(details, 12);
        Button remembered = Ui.button(this, "بلدم · مرور بعدی با فاصله بیشتر", true);
        remembered.setOnClickListener(v -> saveReview(card, true));
        Ui.add(details, remembered); Ui.gap(details, 7);
        Button again = Ui.button(this, "نیاز به تمرین دارم", false);
        again.setOnClickListener(v -> saveReview(card, false));
        Ui.add(details, again);
        Ui.add(page, details);
        reveal.setOnClickListener(v -> { details.setVisibility(android.view.View.VISIBLE); reveal.setEnabled(false); });
    }

    private void saveReview(JSONObject card, boolean remembered) {
        String key = key(card);
        VocabularyReviewEntity old = reviews.get(key);
        int stage = old == null ? 0 : old.stage;
        if (remembered) stage = Math.min(5, stage + 1); else stage = 0;
        long[] intervals = {0, 1, 3, 7, 14, 30};
        long delay = remembered ? intervals[stage] * 86400000L : 600000L;
        VocabularyReviewEntity next = new VocabularyReviewEntity(key, card.optString("level"),
                card.optString("word"), stage, System.currentTimeMillis() + delay, System.currentTimeMillis());
        reviews.put(key, next);
        VocabularyReviewStore.save(this, next, remembered);
        index++;
        renderCard();
    }

    @Override protected void onDestroy() {
        destroyed = true;
        if (speech != null) speech.shutdown();
        super.onDestroy();
    }
}
