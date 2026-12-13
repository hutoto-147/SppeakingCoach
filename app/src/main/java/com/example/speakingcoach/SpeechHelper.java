package com.example.speakingcoach;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.widget.Toast;
import java.util.Locale;
import java.util.Set;

final class SpeechHelper {
    private final Context context;
    private TextToSpeech tts;
    private boolean ready;
    private boolean requestedVoiceAvailable = true;
    private Voice defaultVoice;

    SpeechHelper(Context context) {
        this.context = context.getApplicationContext();
        tts = new TextToSpeech(this.context, status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                int result = tts.setLanguage(Locale.US);
                ready = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED;
                if (ready) {
                    defaultVoice = tts.getVoice();
                    refreshVoice();
                }
                if (tts != null) tts.setSpeechRate(ProgressStore.speechRate(this.context));
            }
        });
    }

    void refreshVoice() {
        if (tts == null || !ready) return;
        String requested = ProgressStore.voiceGender(context);
        requestedVoiceAvailable = true;
        if ("system".equals(requested)) {
            if (defaultVoice != null) tts.setVoice(defaultVoice);
            return;
        }
        Set<Voice> voices = tts.getVoices();
        if (voices == null) {
            requestedVoiceAvailable = false;
            return;
        }
        Voice match = null;
        for (Voice voice : voices) {
            if (voice == null || voice.getLocale() == null || !"en".equals(voice.getLocale().getLanguage())) continue;
            String name = voice.getName() == null ? "" : voice.getName().toLowerCase(Locale.ROOT);
            boolean female = name.contains("female") || name.contains("-f_") || name.endsWith("#f");
            boolean male = !female && (name.contains("male") || name.contains("-m_") || name.endsWith("#m"));
            if (("female".equals(requested) && female) || ("male".equals(requested) && male)) {
                match = voice;
                // Prefer a locally installed voice when the engine exposes that metadata.
                if (voice.getFeatures() == null || !voice.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NETWORK_SYNTHESIS)) break;
            }
        }
        if (match == null) {
            requestedVoiceAvailable = false;
            return;
        }
        tts.setVoice(match);
    }

    void speak(String english) {
        if (!ready || tts == null) {
            Toast.makeText(context, "موتور تلفظ انگلیسی آماده نیست؛ صدای انگلیسی Text-to-Speech را در تنظیمات گوشی بررسی کن.", Toast.LENGTH_LONG).show();
            return;
        }
        refreshVoice();
        if (!requestedVoiceAvailable) {
            String gender = "female".equals(ProgressStore.voiceGender(context)) ? "زنانه" : "مردانه";
            Toast.makeText(context, "صدای انگلیسی " + gender + " در موتور گفتار گوشی نصب نیست؛ از تنظیمات تبدیل متن به گفتار گوشی آن را نصب کن یا حالت پیش‌فرض را انتخاب کن.", Toast.LENGTH_LONG).show();
            return;
        }
        tts.setSpeechRate(ProgressStore.speechRate(context));
        tts.speak(english, TextToSpeech.QUEUE_FLUSH, null, "speak_" + System.nanoTime());
    }

    void shutdown() {
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        ready = false;
    }
}
