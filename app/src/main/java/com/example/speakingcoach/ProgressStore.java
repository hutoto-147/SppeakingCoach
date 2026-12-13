package com.example.speakingcoach;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

final class ProgressStore {
    private static final String PREFS = "speaking_coach_progress_v1";
    private ProgressStore() { }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // Legacy lesson library progress.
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

    // Placement test.
    static boolean hasPlacement(Context c) { return prefs(c).getBoolean("placement_done", false); }
    static void savePlacement(Context c, String level, int score, String report) {
        boolean firstPlacement = !hasPlacement(c);
        prefs(c).edit().putBoolean("placement_done", true).putString("placement_level", level)
                .putInt("placement_score", score).putString("placement_report", report)
                .putLong("placement_time", System.currentTimeMillis()).apply();
        LearningHistory.record(c, "placement", level, score);
        if (firstPlacement) addXp(c, 25);
        recordActivity(c);
    }
    static String placementLevel(Context c) { return prefs(c).getString("placement_level", "Not assessed"); }
    static String currentLevel(Context c) {
        String[] levels = {"Below A1", "A1", "A2", "B1", "B1+", "B2", "B2+", "C1"};
        String placed = placementLevel(c);
        int rank = java.util.Arrays.asList(levels).indexOf(placed);
        int[] ids = {7,8,9,10,1,2,3,4,5,6};
        int[] ranks = {1,1,2,2,3,4,5,6,7,7};
        for (int i=0; i<ids.length; i++) if (termPassed(c,ids[i])) rank=Math.max(rank,ranks[i]);
        return rank < 0 ? placed : levels[rank];
    }
    static int placementScore(Context c) { return prefs(c).getInt("placement_score", 0); }
    static String placementReport(Context c) { return prefs(c).getString("placement_report", ""); }

    // Gamification.
    static int xp(Context c) { return prefs(c).getInt("xp_total", 0); }
    static void addXp(Context c, int amount) {
        prefs(c).edit().putInt("xp_total", Math.max(0, xp(c) + Math.max(0, amount))).apply();
    }
    static int streak(Context c) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        Calendar yesterday = Calendar.getInstance(); yesterday.add(Calendar.DAY_OF_YEAR, -1);
        String last = prefs(c).getString("last_activity_date", "");
        return last.equals(f.format(new Date())) || last.equals(f.format(yesterday.getTime())) ? prefs(c).getInt("streak_days", 0) : 0;
    }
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

    // Course sessions: 10 terms x 12 weeks x 6 study days = 720 sessions.
    private static String sessionKey(int id) { return "course_session_done_" + id; }
    private static String sessionScoreKey(int id) { return "course_session_score_" + id; }
    static boolean courseSessionCompleted(Context c, int id) { return prefs(c).getBoolean(sessionKey(id), false); }
    static int courseSessionScore(Context c, int id) { return prefs(c).getInt(sessionScoreKey(id), -1); }
    static void completeCourseSession(Context c, int id, int score) {
        boolean wasDone = courseSessionCompleted(c, id);
        prefs(c).edit().putBoolean(sessionKey(id), true).putInt(sessionScoreKey(id), score).apply();
        LearningHistory.record(c, "lesson", String.valueOf(id), score);
        if (!wasDone) addXp(c, 10);
        recordActivity(c);
    }
    static int completedCourseSessions(Context c) {
        int count = 0;
        for (int i = 1; i <= 720; i++) if (courseSessionCompleted(c, i)) count++;
        return count;
    }
    static int completedSessionsInWeek(Context c, int term, int week) {
        int count = 0;
        int firstId = ((term - 1) * 72) + ((week - 1) * 6) + 1;
        for (int i = firstId; i < firstId + 6; i++) if (courseSessionCompleted(c, i)) count++;
        return count;
    }
    static int completedSessionsInTerm(Context c, int term) {
        int count = 0;
        int firstId = (term - 1) * 72 + 1;
        for (int i = firstId; i < firstId + 72; i++) if (courseSessionCompleted(c, i)) count++;
        return count;
    }
    static int nextIncompleteSession(Context c) {
        for (int i = startIndex(c); i < TERM_ORDER.length; i++) {
            int term = TERM_ORDER[i];
            if (!isTermUnlocked(c, term)) return -1;
            int start = (term - 1) * 72 + 1;
            for (int id = start; id < start + 72; id++) if (!courseSessionCompleted(c, id)) return id;
        }
        return 0;
    }

    // Course assessment scores.
    private static String weekKey(int term, int week) { return "course_week_score_t" + term + "_w" + week; }
    private static String monthKey(int term, int month) { return "course_month_score_t" + term + "_m" + month; }
    private static String termKey(int term) { return "course_term_score_t" + term; }
    static int weekAssessmentScore(Context c, int term, int week) { return prefs(c).getInt(weekKey(term, week), -1); }
    static int monthAssessmentScore(Context c, int term, int month) { return prefs(c).getInt(monthKey(term, month), -1); }
    static int termAssessmentScore(Context c, int term) { return prefs(c).getInt(termKey(term), -1); }
    static boolean weekPassed(Context c, int term, int week) { return weekAssessmentScore(c, term, week) >= 70; }
    static boolean monthPassed(Context c, int term, int month) { return monthAssessmentScore(c, term, month) >= 70; }
    static boolean termPassed(Context c, int term) { return termAssessmentScore(c, term) >= 70; }

    static void saveCourseAssessment(Context c, String type, int term, int period, int percent, int correct, int total) {
        SharedPreferences p = prefs(c);
        String key;
        int reward;
        if ("week".equals(type)) { key = weekKey(term, period); reward = 12; }
        else if ("month".equals(type)) { key = monthKey(term, period); reward = 25; }
        else { key = termKey(term); reward = 50; }
        int old = p.getInt(key, -1);
        int best = Math.max(old, percent);
        p.edit().putInt(key, best)
                .putInt(key + "_latest", percent)
                .putInt(key + "_correct", correct)
                .putInt(key + "_total", total)
                .putLong(key + "_time", System.currentTimeMillis()).apply();
        LearningHistory.record(c, type + "_exam", "Term " + term + " / " + period, percent);
        if (percent >= 70 && old < 70) addXp(c, reward);
        recordActivity(c);
    }

    static boolean isCourseSessionUnlocked(Context c, int term, int week, int day) {
        if (day < 1 || day > 6 || !isWeekUnlocked(c, term, week)) return false;
        int firstId = ((term - 1) * 72) + ((week - 1) * 6) + 1;
        for (int previousDay = 1; previousDay < day; previousDay++) {
            if (!courseSessionCompleted(c, firstId + previousDay - 1)) return false;
        }
        return true;
    }

    static boolean isWeekUnlocked(Context c, int term, int week) {
        if (week < 1 || week > 12 || !isTermUnlocked(c, term)) return false;
        if (week == 1) return true;
        if (!weekPassed(c, term, week - 1)) return false;
        // At the start of a new month, the previous month's checkpoint must also be passed.
        if (week == 5) return monthPassed(c, term, 1);
        if (week == 9) return monthPassed(c, term, 2);
        return true;
    }
    static boolean canTakeWeeklyAssessment(Context c, int term, int week) {
        return isWeekUnlocked(c, term, week) && completedSessionsInWeek(c, term, week) == 6;
    }
    static boolean canTakeMonthlyAssessment(Context c, int term, int month) {
        if (!isTermUnlocked(c, term)) return false;
        int firstWeek = (month - 1) * 4 + 1;
        for (int w = firstWeek; w < firstWeek + 4; w++) {
            if (completedSessionsInWeek(c, term, w) < 6 || !weekPassed(c, term, w)) return false;
        }
        return true;
    }
    static boolean canTakeTermAssessment(Context c, int term) {
        if (!isTermUnlocked(c, term)) return false;
        for (int w = 1; w <= 12; w++) {
            if (completedSessionsInWeek(c, term, w) < 6 || !weekPassed(c, term, w)) return false;
        }
        for (int m = 1; m <= 3; m++) if (!monthPassed(c, term, m)) return false;
        return true;
    }
    static final int[] TERM_ORDER = {7,8,9,10,1,2,3,4,5,6};
    static int startIndex(Context c) {
        String level = placementLevel(c);
        if ("C1".equals(level)) return 8;
        if (level.startsWith("B2")) return 6;
        if (level.startsWith("B1")) return 4;
        if ("A2".equals(level)) return 2;
        return 0;
    }
    static boolean isTermUnlocked(Context c, int term) {
        if (!hasPlacement(c)) return false;
        for (int i=0; i<TERM_ORDER.length; i++) if (TERM_ORDER[i]==term)
            return i <= startIndex(c) || termPassed(c, TERM_ORDER[i-1]);
        return false;
    }

    // User responses to speaking/writing prompts are kept locally.
    static void saveCourseResponse(Context c, int sessionId, String response) {
        prefs(c).edit().putString("course_response_" + sessionId, response == null ? "" : response).apply();
    }
    static String courseResponse(Context c, int sessionId) {
        return prefs(c).getString("course_response_" + sessionId, "");
    }

    static void saveConversationResult(Context c, int score, String transcript) {
        SharedPreferences p = prefs(c);
        int count = p.getInt("conversation_count", 0);
        p.edit().putInt("conversation_count", count + 1)
                .putInt("conversation_last_score", score)
                .putString("conversation_last_transcript", transcript == null ? "" : transcript)
                .putLong("conversation_last_time", System.currentTimeMillis()).apply();
        LearningHistory.record(c, "conversation", "Speaking", score);
        addXp(c, 5);
        recordActivity(c);
    }
    static int conversationCount(Context c) { return prefs(c).getInt("conversation_count", 0); }
    static int conversationLastScore(Context c) { return prefs(c).getInt("conversation_last_score", -1); }

    // Spaced repetition mistake bank. Correct reviews move through 1, 3, 7, 14 and 30-day intervals.
    private static JSONArray mistakeArray(Context c) {
        try { return new JSONArray(prefs(c).getString("mistake_bank", "[]")); }
        catch (Exception e) { return new JSONArray(); }
    }
    private static void saveMistakeArray(Context c, JSONArray array) {
        prefs(c).edit().putString("mistake_bank", array.toString()).apply();
    }
    static void recordMistake(Context c, JSONObject question, int sessionId, int questionIndex) {
        try {
            JSONArray bank = mistakeArray(c);
            String key = sessionId + "_" + question.optString("prompt").hashCode();
            for (int i = 0; i < bank.length(); i++) {
                JSONObject old = bank.getJSONObject(i);
                if (key.equals(old.optString("key"))) {
                    old.put("stage", 0);
                    old.put("dueAt", System.currentTimeMillis() + 24L * 60L * 60L * 1000L);
                    saveMistakeArray(c, bank);
                    return;
                }
            }
            JSONObject item = new JSONObject(question.toString());
            item.put("key", key);
            item.put("sessionId", sessionId);
            item.put("questionIndex", questionIndex);
            item.put("stage", 0);
            item.put("attempts", 0);
            item.put("dueAt", System.currentTimeMillis() + 24L * 60L * 60L * 1000L);
            bank.put(item);
            saveMistakeArray(c, bank);
        } catch (Exception ignored) { }
    }
    static JSONArray dueMistakes(Context c) {
        JSONArray bank = mistakeArray(c);
        JSONArray due = new JSONArray();
        long now = System.currentTimeMillis();
        for (int i = 0; i < bank.length(); i++) {
            JSONObject item = bank.optJSONObject(i);
            if (item != null && item.optLong("dueAt", 0) <= now) due.put(item);
        }
        return due;
    }
    static int dueMistakeCount(Context c) { return dueMistakes(c).length(); }
    static int totalMistakeCount(Context c) { return mistakeArray(c).length(); }
    static void reviewMistake(Context c, String key, boolean correct) {
        JSONArray bank = mistakeArray(c);
        int[] intervals = {1, 3, 7, 14, 30};
        long now = System.currentTimeMillis();
        for (int i = 0; i < bank.length(); i++) {
            JSONObject item = bank.optJSONObject(i);
            if (item == null || !key.equals(item.optString("key"))) continue;
            int stage = item.optInt("stage", 0);
            if (correct) stage = Math.min(intervals.length - 1, stage + 1); else stage = 0;
            try {
                item.put("stage", stage);
                item.put("attempts", item.optInt("attempts", 0) + 1);
                item.put("lastReviewedAt", now);
                item.put("dueAt", now + intervals[stage] * 24L * 60L * 60L * 1000L);
            } catch (Exception ignored) { }
            break;
        }
        saveMistakeArray(c, bank);
        if (correct) addXp(c, 2);
        recordActivity(c);
    }

    // General app settings.
    static String speechSpeed(Context c) { return prefs(c).getString("speech_speed", "normal"); }
    static void setSpeechSpeed(Context c, String speed) {
        if (!"slow".equals(speed) && !"normal".equals(speed) && !"fast".equals(speed)) speed = "normal";
        prefs(c).edit().putString("speech_speed", speed).apply();
    }
    static float speechRate(Context c) {
        String speed = speechSpeed(c);
        if ("slow".equals(speed)) return 0.55f;
        if ("fast".equals(speed)) return 1.30f;
        return 1.0f;
    }
    static String voiceGender(Context c) { return prefs(c).getString("voice_gender", "female"); }
    static void setVoiceGender(Context c, String value) {
        if (!"system".equals(value) && !"female".equals(value) && !"male".equals(value)) value = "system";
        prefs(c).edit().putString("voice_gender", value).apply();
    }
    static String theme(Context c) { return prefs(c).getString("theme_mode", "light"); }
    static void setTheme(Context c, String value) {
        if (!"light".equals(value) && !"dark".equals(value) && !"system".equals(value)) value = "light";
        prefs(c).edit().putString("theme_mode", value).apply();
    }
    static String accent(Context c) { return prefs(c).getString("accent_color", "blue"); }
    static void setAccent(Context c, String value) {
        if (!"blue".equals(value) && !"green".equals(value) && !"purple".equals(value) && !"rose".equals(value)) value = "blue";
        prefs(c).edit().putString("accent_color", value).apply();
    }
    static float fontScale(Context c) { return prefs(c).getFloat("font_scale", 1.0f); }
    static void setFontScale(Context c, float value) {
        if (value < 0.85f) value = 0.85f;
        if (value > 1.25f) value = 1.25f;
        prefs(c).edit().putFloat("font_scale", value).apply();
    }
}
