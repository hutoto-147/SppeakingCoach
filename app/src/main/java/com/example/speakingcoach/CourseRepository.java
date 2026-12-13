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
    private static final java.util.Map<Integer, JSONObject> sessionIndex = new java.util.HashMap<>();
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
            for (int i=0; i<sessions.length(); i++) { JSONObject item=sessions.getJSONObject(i); sessionIndex.put(item.getInt("id"),item); }
        }
    }

    static JSONArray allSessions(Context context) throws IOException, JSONException { load(context); return sessions; }
    static JSONArray allWeeks(Context context) throws IOException, JSONException { load(context); return weeks; }
    static JSONArray allTerms(Context context) throws IOException, JSONException { load(context); return terms; }

    static JSONObject session(Context context, int id) throws IOException, JSONException {
        load(context);
        return sessionIndex.get(id);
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
            // The weekly check uses days 1–5 (10 questions). Day 6 is reserved
            // for independent monthly/term checkpoint sampling.
            for (int i = 0; i < Math.min(5, ids.length()); i++) {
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
                    appendQuestion(result, s.getJSONArray("quiz").getJSONObject(2), s, 2);
                }
            }
            return result;
        }
        // Term exam: use the sixth-day review bank only. This keeps it independent
        // from weekly (days 1–5, quiz items 0–1) and monthly (days 1–5, item 2) checks.
        for (int w = 1; w <= 12; w++) {
            JSONObject week = week(context, term, w);
            JSONArray ids = week.getJSONArray("sessions");
            JSONObject reviewDay = session(context, ids.getInt(5));
            JSONArray quiz = reviewDay.getJSONArray("quiz");
            appendQuestion(result, quiz.getJSONObject(0), reviewDay, 0);
            appendQuestion(result, quiz.getJSONObject(1), reviewDay, 1);
            if (w <= 6) appendQuestion(result, quiz.getJSONObject(2), reviewDay, 2);
        }
        // 12 weeks yield 30 questions exactly (2 per week + 1 extra for six weeks).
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
    private static JSONObject checkpoints;
    static synchronized JSONArray vocabularyCheckpointQuestions(Context context, String type, int term, int period) throws IOException, JSONException {
        if (checkpoints == null) {
            try (InputStream input = context.getAssets().open("checkpoint_bank.json"); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192]; int n;
                while ((n = input.read(buf)) != -1) output.write(buf, 0, n);
                checkpoints = new JSONObject(new String(output.toByteArray(), StandardCharsets.UTF_8));
            }
        }
        JSONArray found = checkpoints.optJSONArray(type + ":" + term + ":" + ("term".equals(type) ? 1 : period));
        return found == null ? new JSONArray() : new JSONArray(found.toString());
    }
}
