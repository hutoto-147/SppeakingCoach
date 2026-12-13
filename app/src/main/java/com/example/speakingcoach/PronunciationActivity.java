package com.example.speakingcoach;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class PronunciationActivity extends Activity {
    private SpeechHelper speech;
    private EditText target;
    private TextView comparison;
    private TextView guide;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        speech = new SpeechHelper(this);
        LinearLayout page = Ui.page(this);
        Ui.add(page, Ui.title(this, "Pronunciation Lab", 25));
        Ui.add(page, Ui.text(this,
                "فرهنگ تلفظ CMU · فونم‌های ARPAbet، تعداد هجا و تکیه واژه. امتیاز آکوستیکی از روی متن تشخیص گفتار ساخته نمی‌شود.",
                13, Ui.MUTED, false));
        Ui.gap(page, 12);
        target = new EditText(this);
        target.setSingleLine(true);
        target.setHint("Enter one English word");
        target.setTextColor(Ui.resolveTextColor(this, Ui.INK));
        target.setTextDirection(android.view.View.TEXT_DIRECTION_LTR);
        Ui.add(page, target);
        Button search = Ui.button(this, "Find pronunciation", true);
        Ui.add(page, search);
        guide = Ui.text(this, "تلفظ یک واژه را جست‌وجو کن.", 14, Ui.INK, false);
        Ui.add(page, guide);
        search.setOnClickListener(v -> showGuide());

        Button listen = Ui.button(this, "🔊  Listen to reference", false);
        listen.setOnClickListener(v -> speech.speak(target.getText().toString().trim()));
        Ui.add(page, listen);
        Button record = Ui.button(this, "🎙  Speak & compare", true);
        Ui.add(page, record);
        comparison = Ui.text(this, "", 13, Ui.INK, false);
        Ui.add(page, comparison);
        record.setOnClickListener(v -> {
            String word = target.getText().toString().trim();
            if (word.isEmpty()) return;
            Intent intent = new Intent(this, OfflineSpeechActivity.class);
            intent.putExtra("expected", word);
            intent.putExtra("return_text", true);
            startActivityForResult(intent, 81);
        });
        Ui.gap(page, 10);
        Ui.add(page, Ui.text(this,
                "این ابزار تکیه و ساختار آوایی مرجع را نشان می‌دهد و متن شنیده‌شده را با واژه مقایسه می‌کند. برای سنجش دقیق کیفیت صدا به مدل آکوستیکی واج‌محور نیاز است.",
                11, Ui.MUTED, false));
    }

    private void showGuide() {
        String word = target.getText().toString().trim();
        PronunciationGuide.Entry entry = PronunciationGuide.lookup(this, word);
        if (entry == null) guide.setText("واژه در فرهنگ تلفظ پیدا نشد یا باید فقط یک واژه وارد کنی.");
        else guide.setText(entry.summary());
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 81 || result != RESULT_OK || data == null || comparison == null) return;
        String heard = data.getStringExtra("transcript");
        if (heard == null || heard.trim().isEmpty()) return;
        String expected = target.getText().toString().trim();
        comparison.setText("Target: " + expected + "\nRecognized: " + heard + "\nTranscript similarity: "
                + WordMatch.percent(expected, heard) + "%\nاین درصد تطابق متن است، نه نمره واقعی تلفظ.");
    }

    @Override protected void onDestroy() {
        if (speech != null) speech.shutdown();
        super.onDestroy();
    }
}
