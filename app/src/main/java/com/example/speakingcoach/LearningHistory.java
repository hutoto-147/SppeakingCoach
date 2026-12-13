package com.example.speakingcoach;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
final class LearningHistory {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    interface Callback { void done(List<LearningEventEntity> rows); }
    static void record(Context c, String type, String key, int score) {
        Context app = c.getApplicationContext(); long now = System.currentTimeMillis();
        IO.execute(() -> { try { LearningDatabase.get(app).learningDao().addEvent(new LearningEventEntity(type,key,score,now)); } catch (RuntimeException e) { android.util.Log.e("LearningHistory", "Cannot save event", e); } });
    }
    static void load(Context c, Callback callback) {
        Context app = c.getApplicationContext();
        IO.execute(() -> { List<LearningEventEntity> rows; try { rows=LearningDatabase.get(app).learningDao().recentEvents(100); } catch (RuntimeException e) { rows=null; } final List<LearningEventEntity> result=rows; new Handler(Looper.getMainLooper()).post(() -> callback.done(result)); });
    }
}
