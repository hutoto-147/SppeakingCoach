package com.example.speakingcoach;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

final class CourseRepository {
    private static JSONObject data;
    private static JSONArray sessions;
    private static JSONArray weeks;
    private static JSONArray terms;
    private CourseRepository() { }

    private static synchronized void load(Context context) throws IOException, JSONException {
        if (data != null) return;
        try (InputStream input = context.getAssets().open("b1_c1_curriculum.json");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = input.read(buffer)) != -1) output.write(buffer, 0, n);
            data = new JSONObject(new String(output.toByteArray(), StandardCharsets.UTF_8));
            sessions = data.getJSONArray("sessions");
            weeks = data.getJSONArray("weeks");
            terms = data.getJSONArray("terms");
        }
    }

    static JSONArray allSessions(Context context) throws IOException, JSONException { load(context); return sessions; }
    static JSONArray allWeeks(Context context) throws IOException, JSONException { load(context); return weeks; }
    static JSONArray allTerms(Context context) throws IOException, JSONException { load(context); return terms; }

    static JSONObject session(Context context, int id) throws IOException, JSONException {
        load(context);
        for (int i = 0; i < sessions.length(); i++) {
            JSONObject item = sessions.getJSONObject(i);
            if (item.optInt("id") == id) return item;
        }
        return null;
    }

    static JSONObject week(Context context, int term, int week) throws IOException, JSONException {
        load(context);
        for (int i = 0; i < weeks.length(); i++) {
            JSONObject item = weeks.getJSONObject(i);
            if (item.optInt("term") == term && item.optInt("week") == week) return item;
        }
        return null;
    }

    static JSONObject term(Context context, int termId) throws IOException, JSONException {
        load(context);
        for (int i = 0; i < terms.length(); i++) {
            JSONObject item = terms.getJSONObject(i);
            if (item.optInt("id") == termId) return item;
        }
        return null;
    }

    static JSONArray assessmentQuestions(Context context, String type, int term, int period) throws IOException, JSONException {
        load(context);
        JSONArray result = new JSONArray();
        if ("week".equals(type)) {
            JSONObject w = week(context, term, period);
            if (w == null) return result;
            JSONArray ids = w.getJSONArray("sessions");
            for (int i = 0; i < ids.length(); i++) {
                JSONObject s = session(context, ids.getInt(i));
                JSONArray quiz = s.getJSONArray("quiz");
                appendQuestion(result, quiz.getJSONObject(0), s, 0);
                appendQuestion(result, quiz.getJSONObject(1), s, 1);
            }
            return result;
        }
        if ("month".equals(type)) {
            int firstWeek = (period - 1) * 4 + 1;
            for (int w = firstWeek; w < firstWeek + 4; w++) {
                JSONObject week = week(context, term, w);
                JSONArray ids = week.getJSONArray("sessions");
                for (int day = 0; day < 5; day++) {
                    JSONObject s = session(context, ids.getInt(day));
                    appendQuestion(result, s.getJSONArray("quiz").getJSONObject(0), s, 0);
                }
            }
            return result;
        }
        // Term exam: 2 questions from every week plus 6 extra reading/review questions.
        for (int w = 1; w <= 12; w++) {
            JSONObject week = week(context, term, w);
            JSONArray ids = week.getJSONArray("sessions");
            JSONObject day1 = session(context, ids.getInt(0));
            JSONObject day3 = session(context, ids.getInt(2));
            appendQuestion(result, day1.getJSONArray("quiz").getJSONObject(0), day1, 0);
            appendQuestion(result, day3.getJSONArray("quiz").getJSONObject(0), day3, 0);
            if (w % 2 == 1) {
                JSONObject day5 = session(context, ids.getInt(4));
                appendQuestion(result, day5.getJSONArray("quiz").getJSONObject(1), day5, 1);
            }
        }
        // 12 weeks yield 30 questions exactly (2 per week + 1 extra for six odd weeks).
        return result;
    }

    private static void appendQuestion(JSONArray target, JSONObject source, JSONObject session, int questionIndex) throws JSONException {
        JSONObject copy = new JSONObject(source.toString());
        copy.put("sourceSession", session.optInt("id"));
        copy.put("sourceTitle", session.optString("weekTitle"));
        copy.put("sourceDay", session.optInt("day"));
        copy.put("questionIndex", questionIndex);
        target.put(copy);
    }
}
