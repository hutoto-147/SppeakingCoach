package com.example.speakingcoach;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface LearningDao {
    @Query("SELECT * FROM vocabulary_reviews")
    List<VocabularyReviewEntity> allVocabularyReviews();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void saveVocabularyReview(VocabularyReviewEntity review);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void saveVocabularyReviews(List<VocabularyReviewEntity> reviews);

    @Insert
    void addEvent(LearningEventEntity event);

    @Query("SELECT * FROM learning_events ORDER BY createdAt DESC LIMIT :limit")
    List<LearningEventEntity> recentEvents(int limit);
}
