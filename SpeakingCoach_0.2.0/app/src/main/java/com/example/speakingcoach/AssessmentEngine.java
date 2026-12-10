package com.example.speakingcoach;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.LinkedHashMap;
import java.util.Map;

final class AssessmentEngine {
    static final String[] LEVELS = {"A1", "A2", "B1", "B2", "C1"};
    static final String[] SKILLS = {"Grammar", "Vocabulary", "Reading", "Listening"};
    private AssessmentEngine() { }

    static JSONObject evaluate(JSONArray questions, int[] answers) throws Exception {
        int correct = 0;
        int answered = 0;
        Map<String, Integer> levelTotal = new LinkedHashMap<>();
        Map<String, Integer> levelCorrect = new LinkedHashMap<>();
        Map<String, Integer> skillTotal = new LinkedHashMap<>();
        Map<String, Integer> skillCorrect = new LinkedHashMap<>();
        for (String level : LEVELS) { levelTotal.put(level, 0); levelCorrect.put(level, 0); }
        for (String skill : SKILLS) { skillTotal.put(skill, 0); skillCorrect.put(skill, 0); }

        JSONArray detail = new JSONArray();
        for (int i = 0; i < questions.length(); i++) {
            JSONObject q = questions.getJSONObject(i);
            String level = q.optString("level", "A1");
            String skill = q.optString("skill", "Grammar");
            int selected = i < answers.length ? answers[i] : -1;
            int right = q.optInt("correctIndex", -2);
            boolean isCorrect = selected >= 0 && selected == right;
            if (selected >= 0) answered++;
            if (isCorrect) correct++;
            levelTotal.put(level, levelTotal.containsKey(level) ? levelTotal.get(level) + 1 : 1);
            skillTotal.put(skill, skillTotal.containsKey(skill) ? skillTotal.get(skill) + 1 : 1);
            if (isCorrect) {
                levelCorrect.put(level, levelCorrect.containsKey(level) ? levelCorrect.get(level) + 1 : 1);
                skillCorrect.put(skill, skillCorrect.containsKey(skill) ? skillCorrect.get(skill) + 1 : 1);
            }
            JSONObject item = new JSONObject();
            item.put("id", q.optString("id"));
            item.put("selected", selected);
            item.put("correct", right);
            item.put("isCorrect", isCorrect);
            detail.put(item);
        }

        String estimated = "Below A1";
        for (String level : LEVELS) {
            int total = levelTotal.get(level);
            int score = levelCorrect.get(level);
            if (total > 0 && score >= Math.ceil(total * 0.60)) estimated = level;
            else break;
        }

        JSONObject levelBreakdown = new JSONObject();
        for (String level : LEVELS) {
            int total = levelTotal.get(level);
            int score = levelCorrect.get(level);
            JSONObject item = new JSONObject();
            item.put("correct", score);
            item.put("total", total);
            item.put("percent", total == 0 ? 0 : Math.round(score * 100f / total));
            levelBreakdown.put(level, item);
        }
        JSONObject skillBreakdown = new JSONObject();
        for (String skill : SKILLS) {
            int total = skillTotal.get(skill);
            int score = skillCorrect.get(skill);
            JSONObject item = new JSONObject();
            item.put("correct", score);
            item.put("total", total);
            item.put("percent", total == 0 ? 0 : Math.round(score * 100f / total));
            skillBreakdown.put(skill, item);
        }

        JSONObject result = new JSONObject();
        result.put("correct", correct);
        result.put("answered", answered);
        result.put("total", questions.length());
        result.put("percent", questions.length() == 0 ? 0 : Math.round(correct * 100f / questions.length()));
        result.put("estimatedLevel", estimated);
        result.put("levelBreakdown", levelBreakdown);
        result.put("skillBreakdown", skillBreakdown);
        result.put("details", detail);
        result.put("assessmentType", "offline_screening");
        return result;
    }

    static boolean meetsLevel(JSONObject result, String target) {
        int targetIndex = -1;
        for (int i = 0; i < LEVELS.length; i++) if (LEVELS[i].equals(target)) targetIndex = i;
        String estimated = result.optString("estimatedLevel", "Below A1");
        int actualIndex = -1;
        for (int i = 0; i < LEVELS.length; i++) if (LEVELS[i].equals(estimated)) actualIndex = i;
        return targetIndex >= 0 && actualIndex >= targetIndex;
    }
}
