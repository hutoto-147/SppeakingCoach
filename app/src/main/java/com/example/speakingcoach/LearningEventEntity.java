package com.example.speakingcoach;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "learning_events")
public class LearningEventEntity {
    @PrimaryKey(autoGenerate = true) public long id;
    public String eventType;
    public String itemKey;
    public int score;
    public long createdAt;

    public LearningEventEntity(String eventType, String itemKey, int score, long createdAt) {
        this.eventType = eventType; this.itemKey = itemKey; this.score = score; this.createdAt = createdAt;
    }
}
