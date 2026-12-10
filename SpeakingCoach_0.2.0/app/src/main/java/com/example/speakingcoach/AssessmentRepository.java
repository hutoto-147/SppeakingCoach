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
