package com.example.speakingcoach;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "vocabulary_reviews")
public class VocabularyReviewEntity {
    @PrimaryKey @NonNull public String key;
    @NonNull public String level;
    @NonNull public String word;
    public int stage;
    public long dueAt;
    public long updatedAt;

    public VocabularyReviewEntity(@NonNull String key, @NonNull String level, @NonNull String word,
                                  int stage, long dueAt, long updatedAt) {
        this.key = key; this.level = level; this.word = word;
        this.stage = stage; this.dueAt = dueAt; this.updatedAt = updatedAt;
    }
}
