package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

/** One home for all active practice modes. */
public class PracticeHubActivity extends Activity {
    @Override protected void onCreate(Bundle state) { super.onCreate(state); render(); }

    private void render() {
        LinearLayout page = Ui.tabPage(this, 2);
        Ui.add(page, Ui.title(this, "Practice Studio", 26));
        Ui.add(page, Ui.text(this, "تمرین‌ها را براساس هدف امروز یا مهارتی که می‌خواهی تقویت کنی انتخاب کن.", 13, Ui.MUTED, false));
        Ui.gap(page, 16);
        Ui.section(page, "Daily routine", "برنامه روزانه، مرور و تکالیف موعددار.");
        addCard(page, "📅  Daily practice", "برنامه کامل امروز و تمرین‌های مرحله‌ای", DailyPracticeActivity.class, true);
        addCard(page, "🔁  Mistake review", "اشتباهات قبلی و مرور فاصله‌دار", MistakeReviewActivity.class, false);
        Ui.gap(page, 10);
        Ui.section(page, "Speaking & listening", "گفتار، شنیدار و تمرین تلفظ.");
        addCard(page, "🎙  Speaking studio", "مکالمه پنج‌مرحله‌ای با بازخورد موضوعی", ConversationActivity.class, true);
        addCard(page, "🎧  Offline microphone", "تشخیص گفتار روی گوشی یا تشخیص گفتار سیستم", OfflineSpeechActivity.class, false);
        addCard(page, "🗣  Pronunciation lab", "فونم‌ها، تکیه واژه و مقایسه متن شنیده‌شده", PronunciationActivity.class, false);
        addCard(page, "Sound contrasts", "تمرین تفاوت آواهای نزدیک انگلیسی", SoundContrastActivity.class, false);
        addCard(page, "📖  Reading & shadowing", "داستان سطح‌بندی‌شده، شنیدن و تکرار", StoryActivity.class, false);
        Ui.gap(page, 10);
        Ui.section(page, "Skill assessments", "آزمون‌های مستقل برای شناخت نقاط قوت و ضعف.");
        addCard(page, "📝  Assessment center", "تعیین سطح کوتاه و جامع و آزمون مهارت‌ها", AssessmentCenterActivity.class, true);
    }

    private void addCard(LinearLayout page, String title, String description, Class<?> target, boolean primary) {
        LinearLayout card = Ui.outlinedCard(this);
        Ui.add(card, Ui.title(this, title, 16));
        Ui.gap(card, 4);
        Ui.add(card, Ui.text(this, description, 12, Ui.MUTED, false));
        Ui.gap(card, 8);
        android.widget.Button open = Ui.button(this, "باز کردن  ←", primary);
        open.setOnClickListener(v -> startActivity(new Intent(this, target)));
        Ui.add(card, open);
        Ui.add(page, card);
        Ui.gap(page, 9);
    }
}
