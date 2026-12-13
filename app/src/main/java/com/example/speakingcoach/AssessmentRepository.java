package com.example.speakingcoach;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

final class AssessmentRepository {
    private static JSONArray questions;
    private AssessmentRepository() { }
    static JSONArray sample(Context c, String skill, int perBand) throws IOException, JSONException {
        JSONArray all = questions(c), result = new JSONArray();
        android.content.SharedPreferences history = c.getSharedPreferences("placement_rotation", Context.MODE_PRIVATE);
        for (String level : AssessmentEngine.LEVELS) for (String band : AssessmentEngine.SKILLS) {
            if (skill != null && !skill.equals(band)) continue;
            java.util.ArrayList<JSONObject> pool = new java.util.ArrayList<>();
            for (int i=0; i<all.length(); i++) {
                JSONObject q=all.getJSONObject(i);
                if (level.equals(q.optString("level")) && band.equals(q.optString("skill"))) pool.add(q);
            }
            java.util.Collections.shuffle(pool);
            java.util.Collections.sort(pool, (a,b) -> Long.compare(history.getLong(a.optString("id"),0),history.getLong(b.optString("id"),0)));
            android.content.SharedPreferences.Editor e=history.edit();
            for (int i=0; i<Math.min(perBand,pool.size()); i++) { JSONObject q=pool.get(i); result.put(q); e.putLong(q.optString("id"),System.currentTimeMillis()); }
            e.apply();
        }
        return result;
    }

    static synchronized JSONArray questions(Context context) throws IOException, JSONException {
        if (questions != null) return questions;
        try (InputStream input = context.getAssets().open("placement_test.json");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int n;
            while ((n = input.read(buffer)) != -1) output.write(buffer, 0, n);
            JSONObject data = new JSONObject(new String(output.toByteArray(), StandardCharsets.UTF_8));
            questions = data.getJSONArray("questions");
            return questions;
        }
    }
}
