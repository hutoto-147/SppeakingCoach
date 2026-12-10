package com.example.speakingcoach;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;

public class AssessmentActivity extends Activity {
    private JSONArray questions;
    private int[] answers;
    private int index = 0;
    private String mode = "placement";
    private String targetLevel;
    private SpeechHelper speech;
    private LinearLayout page;
    private TextView progressText;
    private android.widget.ProgressBar progressBar;
    private LinearLayout questionCard;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        mode = getIntent().getStringExtra("mode");
        if (mode == null) mode = "placement";
        targetLevel = getIntent().getStringExtra("target_level");
        speech = new SpeechHelper(this);
        try {
            questions = AssessmentRepository.questions(this);
            if ("skill".equals(mode)) questions = filterBySkill(questions, getIntent().getStringExtra("skill"));
            if (questions.length() == 0) throw new IllegalStateException("برای این مهارت سؤال آماده نیست.");
            answers = new int[questions.length()];
            java.util.Arrays.fill(answers, -1);
            if (state != null) {
                index = state.getInt("index", 0);
                int[] saved = state.getIntArray("answers");
                if (saved != null && saved.length == answers.length) answers = saved;
            }
            renderQuestion();
        } catch (Exception e) {
            page = Ui.page(this);
            Ui.add(page, Ui.text(this, "آزمون بارگذاری نشد: " + e.getMessage(), 15, Ui.INK, false));
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("index", index);
        out.putIntArray("answers", answers);
        super.onSaveInstanceState(out);
    }

    private void renderQuestion() {
        page = Ui.page(this);
        Button back = Ui.button(this, "←  خروج از آزمون", false);
        back.setOnClickListener(v -> finish());
        Ui.add(page, back);
        Ui.gap(page, 16);

        String title = "Placement Test";
        if ("level".equals(mode)) title = "Level Readiness · " + targetLevel;
        if ("skill".equals(mode)) title = "Skill Check · " + getIntent().getStringExtra("skill");
        Ui.add(page, Ui.title(this, title, 23));
        Ui.gap(page, 4);
        Ui.add(page, Ui.text(this, "پاسخ‌ها را با دقت انتخاب کن. می‌توانی به سؤال قبلی برگردی.", 12, Ui.MUTED, false));
        Ui.gap(page, 13);

        LinearLayout progressRow = Ui.row(this);
        progressText = Ui.text(this, "Question " + (index + 1) + " / " + questions.length(), 12, Ui.BLUE, true);
        Ui.addWeighted(progressRow, progressText, 1f);
        Ui.addWrap(progressRow, Ui.chip(this, "آفلاین", 0xFFE8F5EE, Ui.GREEN));
        Ui.add(page, progressRow);
        Ui.gap(page, 7);
        progressBar = Ui.progress(this, questions.length(), index + 1, Ui.BLUE);
        Ui.add(page, progressBar);
        Ui.gap(page, 16);

        try {
            JSONObject q = questions.getJSONObject(index);
            String skill = q.optString("skill", "Grammar");
            LinearLayout meta = Ui.row(this);
            Ui.addWrap(meta, Ui.chip(this, skill, 0xFFE9F0FF, Ui.BLUE));
            Ui.add(page, meta);
            Ui.gap(page, 12);

            questionCard = Ui.outlinedCard(this);
            if (q.has("passage")) {
                LinearLayout passage = Ui.card(this, 0xFFF2F6FC);
                Ui.add(passage, Ui.english(this, q.getString("passage"), 14, Ui.INK, false));
                Ui.add(questionCard, passage);
                Ui.gap(questionCard, 12);
            }
            if (q.has("audioText")) {
                LinearLayout listen = Ui.card(this, 0xFFEAF4FF);
                Ui.add(listen, Ui.text(this, "🎧  Listening task", 13, Ui.BLUE, true));
                Ui.gap(listen, 6);
                Ui.add(listen, Ui.text(this, "به فایل صوتی گوش بده و سپس پاسخ را انتخاب کن.", 12, Ui.MUTED, false));
                Ui.gap(listen, 8);
                Button play = Ui.button(this, "▶  پخش صوت", true);
                String audio = q.getString("audioText");
                play.setOnClickListener(v -> speech.speak(audio));
                Ui.add(listen, play);
                Ui.gap(listen, 7);
                LinearLayout speedRow = Ui.row(this);
                addSpeedButton(speedRow, "slow", "آهسته");
                Ui.horizontalGap(speedRow, 5);
                addSpeedButton(speedRow, "normal", "معمولی");
                Ui.horizontalGap(speedRow, 5);
                addSpeedButton(speedRow, "fast", "تند");
                Ui.add(listen, speedRow);
                Ui.add(questionCard, listen);
                Ui.gap(questionCard, 12);
            }
            Ui.add(questionCard, Ui.english(this, q.getString("prompt"), 18, Ui.NAVY, true));
            Ui.gap(questionCard, 13);
            JSONArray options = q.getJSONArray("options");
            for (int i = 0; i < options.length(); i++) {
                final int choice = i;
                Button option = Ui.button(this, (char)('A' + i) + "   " + options.getString(i), answers[index] == i);
                option.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
                option.setTextSize(14);
                option.setBackground(Ui.bg(this, answers[index] == i ? 0xFFDDEAFF : 0xFFF5F7FA, 12));
                option.setTextColor(answers[index] == i ? Ui.BLUE : Ui.INK);
                option.setOnClickListener(v -> {
                    answers[index] = choice;
                    renderQuestion();
                });
                Ui.add(questionCard, option);
                Ui.gap(questionCard, 7);
            }
            Ui.add(page, questionCard);
            Ui.gap(page, 16);

            LinearLayout nav = Ui.row(this);
            Button previous = Ui.button(this, "قبلی", false);
            previous.setEnabled(index > 0);
            previous.setAlpha(index > 0 ? 1f : 0.45f);
            previous.setOnClickListener(v -> { if (index > 0) { index--; renderQuestion(); } });
            nav.addView(previous, new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1f));
            Ui.horizontalGap(nav, 9);
            Button next = Ui.button(this, index == questions.length() - 1 ? "پایان آزمون ✓" : "سؤال بعدی  ←", true);
            next.setOnClickListener(v -> {
                if (index < questions.length() - 1) { index++; renderQuestion(); }
                else finishAssessment();
            });
            nav.addView(next, new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1f));
            Ui.add(page, nav);
            Ui.gap(page, 8);
            Ui.add(page, Ui.text(this, answers[index] < 0 ? "این سؤال هنوز پاسخ داده نشده است؛ در صورت نیاز می‌توانی رد شوی." : "پاسخ انتخاب‌شده ذخیره شده است.", 11, Ui.MUTED, false));
        } catch (Exception e) {
            Ui.add(page, Ui.text(this, "خطا در نمایش سؤال: " + e.getMessage(), 14, Ui.INK, false));
        }
    }

    private void addSpeedButton(LinearLayout row, String speed, String label) {
        boolean selected = speed.equals(ProgressStore.speechSpeed(this));
        Button b = Ui.button(this, label, selected);
        b.setTextSize(11);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, 40), 1f);
        row.addView(b, p);
        b.setOnClickListener(v -> {
            speech.setSpeed(speed);
            renderQuestion();
        });
    }

    private JSONArray filterBySkill(JSONArray source, String skill) throws Exception {
        JSONArray filtered = new JSONArray();
        if (skill == null) return filtered;
        for (int i = 0; i < source.length(); i++) {
            JSONObject q = source.getJSONObject(i);
            if (skill.equalsIgnoreCase(q.optString("skill"))) filtered.put(q);
        }
        return filtered;
    }

    private void finishAssessment() {
        try {
            JSONObject result = AssessmentEngine.evaluate(questions, answers);
            String level = result.optString("estimatedLevel", "Below A1");
            if ("placement".equals(mode)) ProgressStore.savePlacement(this, level, result.optInt("percent"), result.toString());
            else {
                ProgressStore.recordActivity(this);
            }
            renderResult(result);
        } catch (Exception e) {
            Toast.makeText(this, "محاسبه نتیجه با خطا روبه‌رو شد.", Toast.LENGTH_LONG).show();
        }
    }

    private void renderResult(JSONObject result) throws Exception {
        page = Ui.page(this);
        String level = result.optString("estimatedLevel", "Below A1");
        int percent = result.optInt("percent", 0);
        boolean skillMode = "skill".equals(mode);
        LinearLayout hero = Ui.card(this, Ui.NAVY);
        hero.setBackground(Ui.gradient(this, 0xFF1C365E, 0xFF315F92, 22));
        Ui.add(hero, Ui.text(this, skillMode ? "SKILL CHECK COMPLETE" : "ASSESSMENT COMPLETE", 12, 0xFFBFD7FF, true));
        Ui.gap(hero, 8);
        Ui.add(hero, Ui.text(this, skillMode ? percent + "%" : level, 36, Ui.WHITE, true));
        Ui.add(hero, Ui.text(this, skillMode ? "عملکرد در این مهارت" : "سطح تخمینی فعلی", 13, 0xFFE3EDFF, false));
        Ui.gap(hero, 12);
        Ui.add(hero, Ui.text(this, percent + "%  ·  " + result.optInt("correct") + " پاسخ درست از " + result.optInt("total"), 16, Ui.WHITE, true));
        Ui.add(page, hero);
        Ui.gap(page, 16);

        if ("level".equals(mode) && targetLevel != null) {
            boolean met = AssessmentEngine.meetsLevel(result, targetLevel);
            LinearLayout target = Ui.card(this, met ? 0xFFE9F6EF : 0xFFFFF3E3);
            Ui.add(target, Ui.text(this, met ? "آمادگی اولیه برای " + targetLevel + " مشاهده شد." : "برای رسیدن به " + targetLevel + " هنوز به تمرین بیشتری نیاز داری.", 15, met ? Ui.GREEN : Ui.ORANGE, true));
            Ui.add(page, target);
            Ui.gap(page, 14);
        }

        Ui.section(page, skillMode ? "نتیجه مهارت" : "عملکرد مهارت‌ها", skillMode ? "نتیجه این آزمون فقط همین مهارت را نشان می‌دهد." : "درصد پاسخ‌های درست در هر بخش آزمون");
        JSONObject skills = result.getJSONObject("skillBreakdown");
        String[] names = {"Grammar", "Vocabulary", "Reading", "Listening"};
        for (String name : names) {
            if (skillMode && !name.equals(getIntent().getStringExtra("skill"))) continue;
            JSONObject s = skills.getJSONObject(name);
            LinearLayout row = Ui.row(this);
            Ui.addWeighted(row, Ui.text(this, name, 13, Ui.INK, true), 1f);
            Ui.addWrap(row, Ui.text(this, s.optInt("percent") + "%", 13, Ui.BLUE, true));
            Ui.add(page, row);
            Ui.gap(page, 4);
            Ui.add(page, Ui.progress(this, 100, s.optInt("percent"), Ui.GREEN));
            Ui.gap(page, 11);
        }

        if (!skillMode) {
            LinearLayout note = Ui.card(this, 0xFFFFF6E8);
            Ui.add(note, Ui.text(this, "نکته درباره دقت آزمون", 14, 0xFF8A5A20, true));
            Ui.gap(note, 5);
            Ui.add(note, Ui.text(this, "این نسخه یک آزمون غربالگری آفلاین است، نه مدرک رسمی CEFR. نتیجه فعلی بر پایه گرامر، واژگان، خواندن و شنیدن متن با TTS محاسبه شده است. ارزیابی دقیق Writing، Speaking و تلفظ در مرحله بعد اضافه می‌شود.", 12, 0xFF805D35, false));
            Ui.add(page, note);
        }
        Ui.gap(page, 15);
        Ui.section(page, "مرور پاسخ‌ها", "سؤال‌های اشتباه یا بدون پاسخ را دوباره بررسی کن.");
        int wrongCount = 0;
        for (int i = 0; i < questions.length(); i++) {
            JSONObject q = questions.getJSONObject(i);
            int correctIndex = q.optInt("correctIndex", -1);
            if (i < answers.length && answers[i] == correctIndex) continue;
            wrongCount++;
            JSONArray options = q.getJSONArray("options");
            LinearLayout review = Ui.outlinedCard(this);
            Ui.add(review, Ui.english(this, q.optString("prompt"), 14, Ui.NAVY, true));
            Ui.gap(review, 6);
            String correctAnswer = correctIndex >= 0 && correctIndex < options.length() ? options.getString(correctIndex) : "—";
            Ui.add(review, Ui.text(this, "پاسخ درست: " + correctAnswer, 12, Ui.GREEN, true));
            if (i < answers.length && answers[i] >= 0 && answers[i] < options.length()) {
                Ui.add(review, Ui.text(this, "پاسخ تو: " + options.getString(answers[i]), 11, Ui.ORANGE, false));
            } else {
                Ui.add(review, Ui.text(this, "بدون پاسخ", 11, Ui.MUTED, false));
            }
            Ui.gap(review, 5);
            Ui.add(review, Ui.text(this, q.optString("explanation", ""), 12, Ui.MUTED, false));
            Ui.add(page, review);
            Ui.gap(page, 8);
        }
        if (wrongCount == 0) {
            LinearLayout perfect = Ui.card(this, 0xFFEAF5EF);
            Ui.add(perfect, Ui.text(this, "عالی! همه پاسخ‌ها درست بودند.", 14, Ui.GREEN, true));
            Ui.add(page, perfect);
        }
        Ui.gap(page, 16);

        Button path = Ui.button(this, skillMode ? "بازگشت به صفحه اصلی" : "مشاهده مسیر یادگیری  ←", true);
        path.setOnClickListener(v -> {
            if (!skillMode) startActivity(new android.content.Intent(this, LearningPathActivity.class));
            finish();
        });
        Ui.add(page, path);
        Ui.gap(page, 9);
        Button home = Ui.button(this, "بازگشت به صفحه اصلی", false);
        home.setOnClickListener(v -> finish());
        Ui.add(page, home);
    }

    @Override protected void onDestroy() {
        if (speech != null) speech.shutdown();
        super.onDestroy();
    }
}
