package com.example.speakingcoach;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;

public class CourseAssessmentActivity extends Activity {
    private String type;
    private boolean vocabularyOnly;
    private int term;
    private int period;
    private int index;
    private JSONArray questions;
    private int[] answers;
    private LinearLayout page;
    private boolean finished;
    private int finalPercent;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        vocabularyOnly = getIntent().getBooleanExtra("vocabulary_only", false);
        type = getIntent().getStringExtra("assessment_type");
        if (type == null) type = "week";
        term = getIntent().getIntExtra("term", 1);
        period = getIntent().getIntExtra("period", 1);
        try {
            questions = vocabularyOnly ? CourseRepository.vocabularyCheckpointQuestions(this, type, term, period) : CourseRepository.assessmentQuestions(this, type, term, period);
            if (questions.length() == 0) throw new IllegalStateException("سؤال‌های این ارزیابی پیدا نشد.");
            answers = new int[questions.length()];
            java.util.Arrays.fill(answers, -1);
            if (state != null) {
                index = state.getInt("index", 0);
                int[] old = state.getIntArray("answers");
                if (old != null && old.length == answers.length) answers = old;
                finished = state.getBoolean("finished", false);
                finalPercent = state.getInt("finalPercent", 0);
            }
            if (finished) renderResult(); else renderQuestion();
        } catch (Exception e) {
            page = Ui.page(this);
            Ui.add(page, Ui.text(this, "ارزیابی بارگذاری نشد: " + e.getMessage(), 15, Ui.ORANGE, false));
            Ui.addBottomBack(this, page, "بازگشت");
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("index", index);
        out.putIntArray("answers", answers);
        out.putBoolean("finished", finished);
        out.putInt("finalPercent", finalPercent);
        super.onSaveInstanceState(out);
    }

    private String title() {
        if(vocabularyOnly) return "Independent vocabulary · " + type;
        if ("week".equals(type)) return "Weekly Check · Week " + period;
        if ("month".equals(type)) return "Monthly Assessment · Month " + period;
        if (term == 3) return "B2 Milestone · Term 3";
        if (term == 6) return "C1 Graduation · Term 6";
        return "Term Final · Term " + term;
    }

    private String subtitle() {
        if(vocabularyOnly) return "تمرین مستقل واژگان؛ در قفل مسیر آموزشی تأثیر ندارد.";
        if ("week".equals(type)) return "۱۰ سؤال برای مرور مطالب هفته";
        if ("month".equals(type)) return "۲۰ سؤال از چهار هفته ماه";
        if (term == 3) return "۳۰ سؤال جامع برای بررسی آمادگی احراز B2";
        if (term == 6) return "۳۰ سؤال جامع برای بررسی آمادگی احراز C1";
        return "۳۰ سؤال جامع از محتوای ترم";
    }

    private void renderQuestion() {
        page = Ui.page(this);
        Ui.add(page, Ui.title(this, title(), 23));
        Ui.add(page, Ui.text(this, subtitle(), 12, Ui.MUTED, false));
        Ui.gap(page, 14);
        if(!vocabularyOnly && index==0){Button extra=Ui.button(this,"Independent vocabulary practice",false);extra.setOnClickListener(v->{android.content.Intent i=new android.content.Intent(this,CourseAssessmentActivity.class);i.putExtra("vocabulary_only",true);i.putExtra("assessment_type",type);i.putExtra("term",term);i.putExtra("period",period);startActivity(i);});Ui.add(page,extra);}
        LinearLayout row = Ui.row(this);
        Ui.addWeighted(row, Ui.text(this, "Question " + (index + 1) + " / " + questions.length(), 12, Ui.BLUE, true), 1f);
        Ui.addWrap(row, Ui.chip(this, "آفلاین", 0xFFE8F5EE, Ui.GREEN));
        Ui.add(page, row);
        Ui.gap(page, 7);
        Ui.add(page, Ui.progress(this, questions.length(), index + 1, Ui.BLUE));
        Ui.gap(page, 15);
        try {
            JSONObject q = questions.getJSONObject(index);
            LinearLayout card = Ui.outlinedCard(this);
            Ui.add(card, Ui.chip(this, q.optString("sourceTitle", "Course review"), 0xFFE9F0FF, Ui.BLUE));
            Ui.gap(card, 12);
            Ui.add(card, Ui.english(this, q.optString("prompt"), 18, Ui.NAVY, true));
            Ui.gap(card, 14);
            JSONArray options = q.getJSONArray("options");
            for (int i = 0; i < options.length(); i++) {
                final int choice = i;
                Button b = Ui.button(this, (char)('A' + i) + "   " + options.getString(i), answers[index] == i);
                b.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
                b.setOnClickListener(v -> { answers[index] = choice; renderQuestion(); });
                Ui.add(card, b);
                Ui.gap(card, 7);
            }
            Ui.add(page, card);
            Ui.gap(page, 15);
            LinearLayout nav = Ui.row(this);
            Button prev = Ui.button(this, "قبلی", false);
            prev.setEnabled(index > 0);
            prev.setAlpha(index > 0 ? 1f : 0.4f);
            prev.setOnClickListener(v -> { if (index > 0) { index--; renderQuestion(); } });
            nav.addView(prev, new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1f));
            Ui.horizontalGap(nav, 8);
            Button next = Ui.button(this, index == questions.length() - 1 ? "ثبت نهایی" : "بعدی ←", true);
            next.setOnClickListener(v -> {
                if (index < questions.length() - 1) { index++; renderQuestion(); }
                else finishAssessment();
            });
            nav.addView(next, new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1f));
            Ui.add(page, nav);
            Ui.gap(page, 9);
            Ui.add(page, Ui.text(this, "می‌توانی به سؤال‌های قبلی برگردی. همه سؤال‌ها باید پاسخ داده شوند.", 11, Ui.MUTED, false));
            Ui.addBottomBack(this, page, "خروج از ارزیابی");
        } catch (Exception e) {
            Ui.add(page, Ui.text(this, "خطا در نمایش سؤال: " + e.getMessage(), 14, Ui.ORANGE, false));
        }
    }

    private void finishAssessment() {
        for (int a : answers) if (a < 0) {
            Toast.makeText(this, "لطفاً به همه سؤال‌ها پاسخ بده.", Toast.LENGTH_SHORT).show();
            return;
        }
        int correct = 0;
        try {
            for (int i = 0; i < questions.length(); i++) if (answers[i] == questions.getJSONObject(i).optInt("correctIndex", -1)) correct++;
            finalPercent = Math.round(correct * 100f / questions.length());
            for (int i = 0; i < questions.length(); i++) {
                JSONObject q = questions.getJSONObject(i);
                if (answers[i] != q.optInt("correctIndex", -1)) ProgressStore.recordMistake(this, q, q.optInt("sourceSession", 0), q.optInt("questionIndex", i));
            }
            if(!vocabularyOnly) ProgressStore.saveCourseAssessment(this, type, term, period, finalPercent, correct, questions.length());
            else LearningHistory.record(this, "vocabulary_exam", "Term " + term + " / " + type + " / " + period, finalPercent);
            finished = true;
            renderResult();
        } catch (Exception e) {
            Toast.makeText(this, "محاسبه نتیجه با خطا روبه‌رو شد.", Toast.LENGTH_LONG).show();
        }
    }

    private void renderResult() {
        page = Ui.page(this);
        int correct = 0;
        try { for (int i = 0; i < questions.length(); i++) if (answers[i] == questions.getJSONObject(i).optInt("correctIndex", -1)) correct++; }
        catch (Exception ignored) { }
        boolean passed = finalPercent >= 70;
        LinearLayout hero = Ui.card(this, Ui.NAVY);
        hero.setBackground(Ui.gradient(this, 0xFF1B355D, 0xFF376AA2, 22));
        String resultLabel = vocabularyOnly ? "VOCABULARY PRACTICE COMPLETE" : "term".equals(type) && term == 3 ? "B2 MILESTONE ASSESSMENT" : ("term".equals(type) && term == 6 ? "C1 GRADUATION ASSESSMENT" : "ASSESSMENT COMPLETE");
        Ui.add(hero, Ui.text(this, resultLabel, 11, 0xFFBFD7FF, true));
        Ui.gap(hero, 8);
        Ui.add(hero, Ui.text(this, finalPercent + "%", 38, Ui.WHITE, true));
        Ui.add(hero, Ui.text(this, correct + " پاسخ درست از " + questions.length(), 14, 0xFFE3EDFF, false));
        Ui.gap(hero, 10);
        Ui.add(hero, Ui.chip(this, passed ? "PASSED · قبول شدی" : "REVIEW REQUIRED · نیاز به مرور", passed ? 0xFFEAF6EF : 0xFFFFF2E7, passed ? Ui.GREEN : Ui.ORANGE));
        Ui.add(page, hero);
        Ui.gap(page, 15);
        String passedMessage = vocabularyOnly ? "مرور مستقل واژگان تکمیل شد." : ("term".equals(type) && term == 3) ? "تبریک! ارزیابی جامع B2 را با موفقیت پشت سر گذاشتی." : (("term".equals(type) && term == 6) ? "تبریک! ارزیابی جامع C1 را با موفقیت پشت سر گذاشتی." : "تبریک! این مرحله با موفقیت ثبت شد.");
        Ui.add(page, Ui.text(this, passed ? passedMessage : "برای عبور از این مرحله حداقل ۷۰٪ لازم است. اشتباه‌ها را مرور کن و دوباره آزمون بده.", 14, passed ? Ui.GREEN : Ui.ORANGE, true));
        Ui.gap(page, 13);
        Ui.section(page, "Answer review", "پاسخ‌های اشتباه را مرور کن.");
        try {
            for (int i = 0; i < questions.length(); i++) {
                JSONObject q = questions.getJSONObject(i);
                int right = q.optInt("correctIndex", -1);
                if (answers[i] == right) continue;
                JSONArray options = q.getJSONArray("options");
                LinearLayout review = Ui.outlinedCard(this);
                Ui.add(review, Ui.english(this, q.optString("prompt"), 14, Ui.INK, true));
                Ui.gap(review, 5);
                Ui.add(review, Ui.text(this, "پاسخ درست: " + options.optString(right), 12, Ui.GREEN, true));
                Ui.add(review, Ui.text(this, "پاسخ تو: " + options.optString(answers[i]), 12, Ui.ORANGE, false));
                Ui.gap(review, 4);
                Ui.add(review, Ui.text(this, q.optString("explanation"), 12, Ui.MUTED, false));
                Ui.add(page, review);
                Ui.gap(page, 8);
            }
        } catch (Exception ignored) { }
        Ui.gap(page, 12);
        Button back = Ui.button(this, "بازگشت به مسیر یادگیری", true);
        back.setOnClickListener(v -> finish());
        Ui.add(page, back);
        if (!passed) {
            Ui.gap(page, 8);
            Button retry = Ui.button(this, "تکرار آزمون", false);
            retry.setOnClickListener(v -> {
                java.util.Arrays.fill(answers, -1);
                index = 0;
                finished = false;
                finalPercent = 0;
                renderQuestion();
            });
            Ui.add(page, retry);
        }
        Ui.addBottomBack(this, page, "بازگشت به مسیر");
    }
}
