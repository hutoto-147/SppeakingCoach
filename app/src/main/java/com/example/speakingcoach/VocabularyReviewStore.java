package com.example.speakingcoach;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Room-backed review store with a one-time migration from the 0.7 SharedPreferences keys. */
final class VocabularyReviewStore {
    interface Callback<T> { void onResult(T value); }
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private VocabularyReviewStore() { }

    static void loadAll(Context context, Callback<List<VocabularyReviewEntity>> callback) {
        Context app = context.getApplicationContext();
        IO.execute(() -> {
            migrateLegacy(app);
            List<VocabularyReviewEntity> rows = LearningDatabase.get(app).learningDao().allVocabularyReviews();
            MAIN.post(() -> callback.onResult(rows));
        });
    }

    static void save(Context context, VocabularyReviewEntity review, boolean remembered) {
        Context app = context.getApplicationContext();
        IO.execute(() -> {
            LearningDao dao = LearningDatabase.get(app).learningDao();
            dao.saveVocabularyReview(review);
            dao.addEvent(new LearningEventEntity("vocabulary_review", review.key, remembered ? 1 : 0, System.currentTimeMillis()));
        });
    }

    private static void migrateLegacy(Context context) {
        SharedPreferences marker = context.getSharedPreferences("english_coach_room_migration", Context.MODE_PRIVATE);
        if (marker.getBoolean("flash_review_v1_migrated", false)) return;
        SharedPreferences old = context.getSharedPreferences("flash_review_v1", Context.MODE_PRIVATE);
        Map<String, ?> values = old.getAll();
        List<VocabularyReviewEntity> rows = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (Map.Entry<String, ?> entry : values.entrySet()) {
            String prefKey = entry.getKey();
            if (!prefKey.endsWith(".stage") || !(entry.getValue() instanceof Integer)) continue;
            String key = prefKey.substring(0, prefKey.length() - 6);
            int split = key.indexOf('|');
            if (split <= 0 || split >= key.length() - 1) continue;
            String level = key.substring(0, split);
            String word = key.substring(split + 1);
            int stage = (Integer) entry.getValue();
            long due = old.getLong(key + ".due", now);
            rows.add(new VocabularyReviewEntity(key, level, word, Math.max(0, Math.min(5, stage)), due, now));
        }
        if (!rows.isEmpty()) LearningDatabase.get(context).learningDao().saveVocabularyReviews(rows);
        marker.edit().putBoolean("flash_review_v1_migrated", true).apply();
    }
}
