package com.example.speakingcoach;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class ConversationActivity extends Activity {
    private static final int SPEECH_REQUEST = 410;
    private static final String[] SCENARIO_NAMES = {"Daily life", "Learning", "Travel", "Work", "Technology"};
    private static final String[] SCENARIO_PROMPTS = {
            "How do you organise a typical weekday, and what would you like to improve?",
            "What skill are you currently learning, and what has been the most challenging part?",
            "Describe a memorable trip and explain what you learned from the experience.",
            "What makes teamwork effective, and how do you contribute to a team?",
            "Which technology has changed your daily life the most, and why?"
    };
    private int scenario = -1;
    private int turn = 0;
    private String[] responses = new String[5];
    private EditText answer;
    private SpeechHelper speech;
    private LinearLayout page;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        speech = new SpeechHelper(this);
        if (state != null) {
            scenario = state.getInt("scenario", -1);
            turn = state.getInt("turn", 0);
            String[] saved = state.getStringArray("responses");
            if (saved != null && saved.length == 5) responses = saved;
        }
        if (scenario < 0) renderScenarioPicker(); else { renderTurn(); if (state != null && state.containsKey("draft")) answer.setText(state.getString("draft")); }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("scenario", scenario);
        out.putInt("turn", turn);
        out.putStringArray("responses", responses);
        if (answer != null) out.putString("draft", answer.getText().toString());
        super.onSaveInstanceState(out);
    }

    private void renderScenarioPicker() {
        page = Ui.page(this);
        Ui.add(page, Ui.title(this, "Speaking Studio", 25));
        Ui.add(page, Ui.text(this, "یک موضوع انتخاب کن و در پنج رفت‌وبرگشت به انگلیسی صحبت کن. سؤال‌ها براساس پاسخ قبلی تغییر می‌کنند.", 13, Ui.MUTED, false));
        Ui.gap(page, 15);
        for (int i = 0; i < SCENARIO_NAMES.length; i++) {
            final int selectedScenario = i;
            LinearLayout card = Ui.outlinedCard(this);
            Ui.add(card, Ui.text(this, SCENARIO_NAMES[i], 16, Ui.INK, true));
            Ui.gap(card, 5);
            Ui.add(card, Ui.english(this, SCENARIO_PROMPTS[i], 13, Ui.MUTED, false));
            Ui.gap(card, 8);
            Button start = Ui.button(this, "شروع مکالمه پنج‌مرحله‌ای  ←", true);
            start.setOnClickListener(v -> { scenario = selectedScenario; turn = 0; responses = new String[5]; renderTurn(); });
            Ui.add(card, start);
            Ui.add(page, card); Ui.gap(page, 9);
        }
        Ui.addBottomBack(this, page, "بازگشت");
    }

    private String currentPrompt() {
        if (turn == 0) return SCENARIO_PROMPTS[scenario];
        String previous = responses[turn - 1] == null ? "" : responses[turn - 1].trim();
        int words = previous.isEmpty() ? 0 : previous.split("\\s+").length;
        String lower = previous.toLowerCase(Locale.US);
        if (turn == 1) return words < 8 ? "Could you give me a specific example?" : "Why is this important to you?";
        if (turn == 2) {
            if (lower.contains("because") || lower.contains("since") || lower.contains("for example") || lower.contains("so "))
                return "What is one possible challenge or disadvantage?";
            return "What is the main reason behind your view?";
        }
        if (turn == 3) return new String[]{"What would you change about your daily routine?", "How would you practise this skill next week?", "What would you do differently on your next trip?", "How would you resolve a disagreement in your team?", "How would you reduce the disadvantages of this technology?"}[scenario];
        return new String[]{"Summarise your ideal weekday and one practical next step.", "Summarise what you learned and your next learning goal.", "Summarise the lesson from your trip and give one travel tip.", "Summarise your advice for effective teamwork.", "Summarise how this technology helps you and one responsible habit."}[scenario];
    }

    private void renderTurn() {
        page = Ui.page(this);
        Ui.add(page, Ui.title(this, "Speaking Studio · " + SCENARIO_NAMES[scenario], 21));
        Ui.gap(page, 5);
        Ui.add(page, Ui.text(this, "مرحله " + (turn + 1) + " از ۵", 12, Ui.BLUE, true));
        Ui.gap(page, 7);
        Ui.add(page, Ui.progress(this, 5, turn + 1, Ui.BLUE));
        Ui.gap(page, 15);
        LinearLayout question = Ui.card(this, Ui.NAVY);
        question.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF376AA2, 20));
        Ui.add(question, Ui.text(this, "YOUR TURN", 11, 0xFFBFD7FF, true));
        Ui.gap(question, 8);
        String prompt = currentPrompt();
        Ui.add(question, Ui.english(this, prompt, 19, Ui.WHITE, true));
        Ui.gap(question, 10);
        Button play = Ui.button(this, "▶  شنیدن سؤال", true);
        play.setOnClickListener(v -> speech.speak(prompt));
        Ui.add(question, play);
        Ui.add(page, question); Ui.gap(page, 15);

        Ui.section(page, "Your answer", "با چند جمله کامل پاسخ بده؛ می‌توانی تایپ کنی یا از میکروفون استفاده کنی.");
        answer = new EditText(this);
        answer.setTextColor(Ui.resolveTextColor(this, Ui.INK));
        answer.setHintTextColor(Ui.resolveTextColor(this, Ui.MUTED));
        answer.setTextSize(16 * ProgressStore.fontScale(this));
        answer.setMinLines(4); answer.setMaxLines(8);
        answer.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        answer.setTextDirection(View.TEXT_DIRECTION_LTR);
        answer.setHint("Speak or type your answer in English...");
        answer.setBackground(Ui.bg(this, Ui.BG, 12));
        answer.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        if (responses[turn] != null) answer.setText(responses[turn]);
        Ui.add(page, answer); Ui.gap(page, 9);
        Button mic = Ui.button(this, "🎙 پاسخ با میکروفون", false);
        mic.setOnClickListener(v -> startSpeech());
        Ui.add(page, mic); Ui.gap(page, 12);
        Button next = Ui.button(this, turn == 4 ? "پایان مکالمه و دریافت بازخورد" : "ثبت پاسخ و ادامه  ←", true);
        next.setOnClickListener(v -> {
            String response = answer.getText().toString().trim();
            if (response.split("\\s+").length < 3) {
                Toast.makeText(this, "لطفاً حداقل سه واژه انگلیسی بنویس یا بیان کن.", Toast.LENGTH_LONG).show();
                return;
            }
            responses[turn] = response;
            if (turn < 4) { turn++; renderTurn(); }
            else finishConversation();
        });
        Ui.add(page, next);
        Ui.gap(page, 8);
        Ui.add(page, Ui.text(this, "مکالمه با سناریو و قواعد شاخه‌ای آفلاین پیش می‌رود؛ این نسخه مکالمه مولد هوش مصنوعی نیست.", 11, Ui.MUTED, false));
        Ui.addBottomBack(this, page, "خروج از مکالمه");
    }

    private void finishConversation() {
        int total = 0;
        StringBuilder report = new StringBuilder();
        StringBuilder transcript = new StringBuilder();
        int finalTurn = turn;
        for (int i = 0; i < 5; i++) {
            turn = i;
            OfflineResponseEvaluator.Result r = ConversationRubric.evaluate(responses[i], currentPrompt(), scenario, i);
            total += r.score;
            transcript.append("Q").append(i + 1).append(": ").append(currentPrompt()).append("\nA: ").append(responses[i]).append("\n");
            report.append("مرحله ").append(i + 1).append(": ").append(r.score).append("/100 · ").append(r.wordCount).append(" واژه\n");
            for (String feedback : r.feedback) report.append("• ").append(feedback).append("\n");
            report.append("\n");
        }
        turn = finalTurn;
        int average = Math.round(total / 5f);
        ProgressStore.saveConversationResult(this, average, transcript.toString());
        LinearLayout result = Ui.page(this);
        Ui.add(result, Ui.title(this, "Conversation report", 24));
        Ui.gap(result, 10);
        LinearLayout hero = Ui.card(this, Ui.NAVY);
        hero.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF376AA2, 20));
        Ui.add(hero, Ui.text(this, average + "/100", 34, Ui.WHITE, true));
        Ui.add(hero, Ui.text(this, "میانگین بازخورد پاسخ‌ها", 13, 0xFFE3EDFF, false));
        Ui.add(result, hero); Ui.gap(result, 14);
        Ui.add(result, Ui.text(this, report.toString(), 12, Ui.INK, false));
        Ui.gap(result, 10);
        Ui.add(result, Ui.text(this, "بازخورد آفلاین براساس موضوع، نوع سؤال، واژه‌های مرتبط و قواعد ساده است؛ تحلیل معنایی عمیق و نمره تلفظ نیست.", 11, Ui.MUTED, false));
        Ui.gap(result, 14);
        Button done = Ui.button(this, "بازگشت به صفحه اصلی", true);
        done.setOnClickListener(v -> finish());
        Ui.add(result, done);
        Ui.addBottomBack(this, result, "بازگشت");
    }

    private void startSpeech() {
        Intent intent = new Intent(this, OfflineSpeechActivity.class);
        intent.putExtra("return_text", true);
        startActivityForResult(intent, SPEECH_REQUEST);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SPEECH_REQUEST && resultCode == RESULT_OK && data != null && answer != null) {
            String text = data.getStringExtra("transcript");
            ArrayList<String> results = new ArrayList<>();
            if(text != null && !text.trim().isEmpty()) results.add(text);
            if (results != null && !results.isEmpty()) {
                String old = answer.getText().toString().trim();
                answer.setText(old.isEmpty() ? results.get(0) : old + " " + results.get(0));
                answer.setSelection(answer.length());
            }
        }
    }

    @Override protected void onDestroy() {
        if (speech != null) speech.shutdown();
        super.onDestroy();
    }
}
