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
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Locale;

public class CourseLessonActivity extends Activity {
    private static final int SPEECH_REQUEST = 310;
    private int sessionId;
    private JSONObject session;
    private JSONArray quiz;
    private int[] selected;
    private boolean checked;
    private SpeechHelper speech;
    private EditText responseInput;
    private LinearLayout quizArea;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        sessionId = getIntent().getIntExtra("session_id", -1);
        speech = new SpeechHelper(this);
        try {
            session = CourseRepository.session(this, sessionId);
            if (session == null) throw new IllegalArgumentException("جلسه پیدا نشد.");
            quiz = session.getJSONArray("quiz");
            selected = new int[quiz.length()];
            java.util.Arrays.fill(selected, -1);
            if (state != null) {
                int[] saved = state.getIntArray("selected");
                if (saved != null && saved.length == selected.length) selected = saved;
                checked = state.getBoolean("checked", false);
            }
            render();
        } catch (Exception e) {
            LinearLayout page = Ui.page(this);
            Ui.add(page, Ui.text(this, "خطا در بارگذاری جلسه: " + e.getMessage(), 15, Ui.INK, false));
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putIntArray("selected", selected);
        out.putBoolean("checked", checked);
        super.onSaveInstanceState(out);
    }

    private void render() throws Exception {
        LinearLayout page = Ui.page(this);
        Button back = Ui.button(this, "← بازگشت به مسیر", false);
        back.setOnClickListener(v -> finish());
        Ui.add(page, back);
        Ui.gap(page, 14);

        int term = session.optInt("term");
        int week = session.optInt("week");
        int day = session.optInt("day");
        String kind = session.optString("kind");
        LinearLayout hero = Ui.card(this, Ui.NAVY);
        hero.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF376AA2, 22));
        Ui.add(hero, Ui.text(this, "TERM " + term + "  ·  WEEK " + week + "  ·  DAY " + day, 11, 0xFFBFD7FF, true));
        Ui.gap(hero, 7);
        Ui.add(hero, Ui.text(this, session.optString("title"), 21, Ui.WHITE, true));
        Ui.gap(hero, 7);
        Ui.add(hero, Ui.text(this, session.optString("goal"), 13, 0xFFE3EDFF, false));
        Ui.gap(hero, 10);
        LinearLayout meta = Ui.row(this);
        Ui.addWeighted(meta, Ui.chip(this, session.optString("level"), 0xFFE8F0FF, Ui.BLUE), 1f);
        Ui.addWrap(meta, Ui.chip(this, "۱۵ دقیقه", 0xFFE8F5EE, Ui.GREEN));
        Ui.add(hero, meta);
        Ui.add(page, hero);
        Ui.gap(page, 16);

        if ("grammar".equals(kind) || "review".equals(kind)) {
            Ui.section(page, "Grammar lesson", session.optString("grammarTitle"));
            LinearLayout grammar = Ui.outlinedCard(this);
            Ui.add(grammar, Ui.text(this, session.optString("lessonText"), 14, Ui.INK, false));
            if (session.has("form")) {
                Ui.gap(grammar, 9);
                Ui.add(grammar, Ui.english(this, session.optString("form"), 13, Ui.BLUE, true));
            }
            JSONArray examples = session.optJSONArray("examples");
            if (examples != null && examples.length() > 0) {
                Ui.gap(grammar, 10);
                Ui.add(grammar, Ui.text(this, "Examples", 13, Ui.MUTED, true));
                for (int i = 0; i < examples.length(); i++) {
                    Ui.gap(grammar, 5);
                    Ui.add(grammar, Ui.english(this, "• " + examples.getString(i), 14, Ui.INK, false));
                }
            }
            Ui.add(page, grammar);
            Ui.gap(page, 15);
        } else {
            Ui.section(page, session.optString("grammarTitle"), session.optString("lessonText"));
            if (session.has("form")) Ui.add(page, Ui.text(this, session.optString("form"), 13, Ui.BLUE, true));
            Ui.gap(page, 10);
        }

        JSONArray vocab = session.optJSONArray("vocabulary");
        if (vocab != null && vocab.length() > 0) {
            Ui.section(page, "Vocabulary", "روی هر واژه بزن تا تلفظ آن را بشنوی.");
            for (int i = 0; i < vocab.length(); i++) {
                JSONObject word = vocab.getJSONObject(i);
                LinearLayout card = Ui.outlinedCard(this);
                Button playWord = Ui.button(this, "🔊  " + word.optString("word"), false);
                playWord.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
                playWord.setOnClickListener(v -> speech.speak(word.optString("word")));
                Ui.add(card, playWord);
                Ui.gap(card, 4);
                Ui.add(card, Ui.text(this, word.optString("meaning"), 13, Ui.MUTED, false));
                Ui.gap(card, 4);
                Ui.add(card, Ui.english(this, word.optString("example"), 13, Ui.INK, false));
                Ui.add(page, card);
                Ui.gap(page, 8);
            }
        }

        String dialogue = session.optString("dialogue", "");
        if (!dialogue.trim().isEmpty()) {
            Ui.section(page, "Listening & conversation", "ابتدا گوش بده؛ سپس نکته‌های اصلی را پیدا کن.");
            LinearLayout audio = Ui.card(this, 0xFFEAF3FF);
            Button play = Ui.button(this, "▶  پخش مکالمه", true);
            play.setOnClickListener(v -> speech.speak(dialogue));
            Ui.add(audio, play);
            Ui.gap(audio, 8);
            if ("listening".equals(kind)) {
                Button reveal = Ui.button(this, "نمایش متن مکالمه", false);
                TextView transcript = Ui.english(this, dialogue, 14, Ui.INK, false);
                transcript.setVisibility(View.GONE);
                reveal.setOnClickListener(v -> {
                    boolean visible = transcript.getVisibility() == View.VISIBLE;
                    transcript.setVisibility(visible ? View.GONE : View.VISIBLE);
                    reveal.setText(visible ? "نمایش متن مکالمه" : "پنهان کردن متن مکالمه");
                });
                Ui.add(audio, reveal);
                Ui.gap(audio, 7);
                Ui.add(audio, transcript);
            } else {
                Ui.add(audio, Ui.english(this, dialogue, 14, Ui.INK, false));
            }
            Ui.add(page, audio);
            Ui.gap(page, 15);
        }

        String reading = session.optString("reading", "");
        if (!reading.trim().isEmpty()) {
            Ui.section(page, "Reading passage", "بار اول برای ایده اصلی و بار دوم برای جزئیات بخوان.");
            LinearLayout readCard = Ui.outlinedCard(this);
            Ui.add(readCard, Ui.english(this, reading, 15, Ui.INK, false));
            Ui.add(page, readCard);
            Ui.gap(page, 15);
        }

        if ("speaking".equals(kind) || "reading_writing".equals(kind)) {
            boolean speaking = "speaking".equals(kind);
            Ui.section(page, speaking ? "Speaking task" : "Writing task", speaking ? "پاسخ را با صدای بلند بگو یا با میکروفون وارد کن." : "یک پاسخ کوتاه و منسجم بنویس.");
            LinearLayout task = Ui.card(this, 0xFFEAF6EF);
            Ui.add(task, Ui.text(this, speaking ? session.optString("speakingPrompt") : session.optString("writingPrompt"), 15, Ui.INK, true));
            Ui.gap(task, 8);
            Ui.add(task, Ui.text(this, "عبارت پیشنهادی: " + session.optString("targetPhrase"), 13, Ui.GREEN, true));
            Ui.gap(task, 8);
            responseInput = new android.widget.EditText(this);
            responseInput.setTextSize(15 * ProgressStore.fontScale(this));
            responseInput.setMinLines(3);
            responseInput.setMaxLines(6);
            responseInput.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
            responseInput.setTextDirection(View.TEXT_DIRECTION_LTR);
            responseInput.setHint("Write or dictate your answer in English...");
            responseInput.setBackground(Ui.bg(this, Ui.BG, 12));
            responseInput.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
            responseInput.setText(ProgressStore.courseResponse(this, sessionId));
            Ui.add(task, responseInput);
            if (speaking) {
                Ui.gap(task, 8);
                Button mic = Ui.button(this, "🎙 ورود پاسخ با میکروفون", false);
                mic.setOnClickListener(v -> startSpeech());
                Ui.add(task, mic);
            }
            Ui.gap(task, 8);
            Button feedback = Ui.button(this, "بررسی اولیه پاسخ من", false);
            feedback.setOnClickListener(v -> showResponseFeedback(speaking ? session.optString("speakingPrompt") : session.optString("writingPrompt")));
            Ui.add(task, feedback);
            Ui.add(page, task);
            Ui.gap(page, 15);
        }

        Ui.section(page, "Quick check", "برای ثبت جلسه دست‌کم ۲ پاسخ از ۳ پاسخ را درست انتخاب کن.");
        quizArea = Ui.column(this);
        renderQuiz();
        Ui.add(page, quizArea);
        Ui.gap(page, 16);
        Ui.add(page, Ui.text(this, "پاسخ‌ها و پیشرفت در حافظه همین گوشی ذخیره می‌شوند. ارزیابی این جلسه آفلاین و مبتنی بر سؤال‌های مشخص است؛ پاسخ آزاد هنوز توسط هوش مصنوعی نمره‌دهی نمی‌شود.", 11, Ui.MUTED, false));
    }

    private void renderQuiz() {
        quizArea.removeAllViews();
        try {
            int correct = 0;
            for (int i = 0; i < quiz.length(); i++) {
                JSONObject q = quiz.getJSONObject(i);
                LinearLayout card = Ui.outlinedCard(this);
                Ui.add(card, Ui.text(this, "QUESTION " + (i + 1) + " / " + quiz.length(), 11, Ui.BLUE, true));
                Ui.gap(card, 7);
                Ui.add(card, Ui.english(this, q.optString("prompt"), 15, Ui.INK, true));
                Ui.gap(card, 9);
                JSONArray options = q.getJSONArray("options");
                for (int j = 0; j < options.length(); j++) {
                    final int qIndex = i;
                    final int optionIndex = j;
                    Button option = Ui.button(this, (char)('A' + j) + "   " + options.getString(j), selected[i] == j);
                    option.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
                    option.setTextSize(13 * ProgressStore.fontScale(this));
                    option.setOnClickListener(v -> {
                        if (checked) return;
                        selected[qIndex] = optionIndex;
                        renderQuiz();
                    });
                    Ui.add(card, option);
                    Ui.gap(card, 5);
                }
                if (checked) {
                    boolean isRight = selected[i] == q.optInt("correctIndex", -1);
                    if (isRight) correct++;
                    LinearLayout feedback = Ui.card(this, isRight ? 0xFFEAF6EF : 0xFFFFF2E7);
                    Ui.add(feedback, Ui.text(this, isRight ? "✓ پاسخ درست" : "✕ پاسخ درست: " + correctAnswer(q), 12, isRight ? Ui.GREEN : Ui.ORANGE, true));
                    Ui.gap(feedback, 4);
                    Ui.add(feedback, Ui.text(this, q.optString("explanation"), 12, Ui.MUTED, false));
                    Ui.add(card, feedback);
                }
                Ui.add(quizArea, card);
                Ui.gap(quizArea, 9);
            }
            if (!checked) {
                Button check = Ui.button(this, "بررسی پاسخ‌ها و ثبت آزمون", true);
                check.setOnClickListener(v -> {
                    for (int value : selected) if (value < 0) {
                        Toast.makeText(this, "لطفاً به همه سؤال‌ها پاسخ بده.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    checked = true;
                    recordMistakes();
                    renderQuiz();
                });
                Ui.add(quizArea, check);
            } else {
                correct = calculateCorrect();
                int percent = Math.round(correct * 100f / Math.max(1, quiz.length()));
                LinearLayout result = Ui.card(this, percent >= 67 ? 0xFFEAF6EF : 0xFFFFF2E7);
                Ui.add(result, Ui.text(this, percent >= 67 ? "آفرین! جلسه را با موفقیت گذراندی." : "هنوز نیاز به مرور داری؛ دوباره تلاش کن.", 15, percent >= 67 ? Ui.GREEN : Ui.ORANGE, true));
                Ui.gap(result, 5);
                Ui.add(result, Ui.text(this, correct + " از " + quiz.length() + " پاسخ درست · " + percent + "%", 13, Ui.INK, false));
                Ui.add(quizArea, result);
                Ui.gap(quizArea, 9);
                if (percent >= 67) {
                    Button complete = Ui.button(this, "ثبت جلسه و بازگشت به مسیر  ←", true);
                    complete.setOnClickListener(v -> completeSession(percent));
                    Ui.add(quizArea, complete);
                } else {
                    Button retry = Ui.button(this, "تلاش دوباره", true);
                    retry.setOnClickListener(v -> {
                        checked = false;
                        java.util.Arrays.fill(selected, -1);
                        renderQuiz();
                    });
                    Ui.add(quizArea, retry);
                }
            }
        } catch (Exception e) {
            Ui.add(quizArea, Ui.text(this, "خطا در آزمون: " + e.getMessage(), 13, Ui.ORANGE, false));
        }
    }

    private void recordMistakes() {
        try {
            for (int i = 0; i < quiz.length(); i++) {
                JSONObject q = quiz.getJSONObject(i);
                if (selected[i] != q.optInt("correctIndex", -1)) ProgressStore.recordMistake(this, q, sessionId, i);
            }
        } catch (Exception ignored) { }
    }

    private String correctAnswer(JSONObject q) throws Exception {
        JSONArray options = q.getJSONArray("options");
        int idx = q.optInt("correctIndex", -1);
        return idx >= 0 && idx < options.length() ? options.getString(idx) : "—";
    }

    private int calculateCorrect() {
        int score = 0;
        try {
            for (int i = 0; i < quiz.length(); i++) if (selected[i] == quiz.getJSONObject(i).optInt("correctIndex", -1)) score++;
        } catch (Exception ignored) { }
        return score;
    }

    private void completeSession(int percent) {
        if (responseInput != null) {
            String written = responseInput.getText().toString().trim();
            if (written.split("\\s+").length < 3) {
                Toast.makeText(this, "برای ثبت این جلسه، پاسخ گفتاری یا نوشتاری را هم وارد کن.", Toast.LENGTH_LONG).show();
                return;
            }
            ProgressStore.saveCourseResponse(this, sessionId, written);
        }
        ProgressStore.completeCourseSession(this, sessionId, percent);
        Toast.makeText(this, "جلسه ثبت شد؛ ۱۰ XP دریافت کردی.", Toast.LENGTH_LONG).show();
        finish();
    }


    private void showResponseFeedback(String prompt) {
        if (responseInput == null) return;
        String response = responseInput.getText().toString().trim();
        ProgressStore.saveCourseResponse(this, sessionId, response);
        OfflineResponseEvaluator.Result result = OfflineResponseEvaluator.evaluate(response, prompt, session.optString("targetPhrase"));
        StringBuilder message = new StringBuilder();
        message.append("امتیاز اولیه: ").append(result.score).append(" از ۱۰۰\n");
        message.append("تعداد واژه‌ها: ").append(result.wordCount).append("\n\n");
        for (String item : result.feedback) message.append("• ").append(item).append("\n");
        message.append("\nاین بررسی قانون‌محور و محدود است؛ معنی عمیق پاسخ و تلفظ واقعی را به‌طور کامل ارزیابی نمی‌کند.");
        new android.app.AlertDialog.Builder(this).setTitle("بازخورد آفلاین پاسخ").setMessage(message.toString()).setPositiveButton("متوجه شدم", null).show();
    }

    private void startSpeech() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US.toLanguageTag());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your answer in English");
        try { startActivityForResult(intent, SPEECH_REQUEST); }
        catch (ActivityNotFoundException e) { Toast.makeText(this, "سرویس تشخیص گفتار پیدا نشد؛ پاسخ را تایپ کن.", Toast.LENGTH_LONG).show(); }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SPEECH_REQUEST && resultCode == RESULT_OK && data != null && responseInput != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                String old = responseInput.getText().toString().trim();
                responseInput.setText(old.isEmpty() ? results.get(0) : old + " " + results.get(0));
                responseInput.setSelection(responseInput.length());
                ProgressStore.saveCourseResponse(this, sessionId, responseInput.getText().toString());
            }
        }
    }

    @Override protected void onPause() {
        if (responseInput != null) ProgressStore.saveCourseResponse(this, sessionId, responseInput.getText().toString());
        super.onPause();
    }

    @Override protected void onDestroy() {
        if (speech != null) speech.shutdown();
        super.onDestroy();
    }
}
