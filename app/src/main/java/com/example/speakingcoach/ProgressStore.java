package com.example.speakingcoach;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

final class ProgressStore {
    private static final String PREFS = "speaking_coach_progress_v1";
    private ProgressStore() { }
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean completed(Context c, int id) { return prefs(c).getBoolean("completed_" + id, false); }
    static void setCompleted(Context c, int id) { prefs(c).edit().putBoolean("completed_" + id, true).apply(); }
    static String getAnswer(Context c, int lessonId, int questionIndex) {
        return prefs(c).getString("answer_" + lessonId + "_" + questionIndex, "");
    }
    static void saveAnswer(Context c, int lessonId, int questionIndex, String text) {
        prefs(c).edit().putString("answer_" + lessonId + "_" + questionIndex, text).apply();
    }
    static boolean hasAnswer(Context c, int lessonId, int numQuestions) {
        for (int i = 0; i < numQuestions; i++) if (!getAnswer(c, lessonId, i).trim().isEmpty()) return true;
        return false;
    }

    static boolean hasPlacement(Context c) { return prefs(c).getBoolean("placement_done", false); }
    static void savePlacement(Context c, String level, int score, String report) {
        boolean firstPlacement = !hasPlacement(c);
        prefs(c).edit().putBoolean("placement_done", true).putString("placement_level", level)
                .putInt("placement_score", score).putString("placement_report", report)
                .putLong("placement_time", System.currentTimeMillis()).apply();
        if (firstPlacement) addXp(c, 25);
        recordActivity(c);
    }
    static String currentLevel(Context c) { return prefs(c).getString("placement_level", "Not assessed"); }
    static int placementScore(Context c) { return prefs(c).getInt("placement_score", 0); }
    static String placementReport(Context c) { return prefs(c).getString("placement_report", ""); }

    static int xp(Context c) { return prefs(c).getInt("xp_total", 0); }
    static void addXp(Context c, int amount) {
        prefs(c).edit().putInt("xp_total", Math.max(0, xp(c) + Math.max(0, amount))).apply();
    }
    static int streak(Context c) { return prefs(c).getInt("streak_days", 0); }
    static void setStreak(Context c, int value) { prefs(c).edit().putInt("streak_days", Math.max(0, value)).apply(); }

    static void recordActivity(Context c) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String today = format.format(new Date());
        SharedPreferences p = prefs(c);
        String last = p.getString("last_activity_date", "");
        if (today.equals(last)) return;
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        String yesterdayText = format.format(yesterday.getTime());
        int nextStreak = today.equals(yesterdayText) ? streak(c) + 1 : 1;
        p.edit().putInt("streak_days", nextStreak).putString("last_activity_date", today).apply();
    }

    static String speechSpeed(Context c) { return prefs(c).getString("speech_speed", "normal"); }
    static void setSpeechSpeed(Context c, String speed) {
        if (!"slow".equals(speed) && !"normal".equals(speed) && !"fast".equals(speed)) speed = "normal";
        prefs(c).edit().putString("speech_speed", speed).apply();
    }
    static float speechRate(Context c) {
        String speed = speechSpeed(c);
        if ("slow".equals(speed)) return 0.78f;
        if ("fast".equals(speed)) return 1.18f;
        return 1.0f;
    }
}
