package com.example.speakingcoach;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {VocabularyReviewEntity.class, LearningEventEntity.class}, version = 1, exportSchema = false)
public abstract class LearningDatabase extends RoomDatabase {
    private static volatile LearningDatabase INSTANCE;
    public abstract LearningDao learningDao();

    public static LearningDatabase get(Context context) {
        if (INSTANCE == null) {
            synchronized (LearningDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), LearningDatabase.class,
                            "english_coach_learning.db").build();
                }
            }
        }
        return INSTANCE;
    }
}
