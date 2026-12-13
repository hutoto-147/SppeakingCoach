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
    private android.media.MediaPlayer player;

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
        stopPlayer();
        if (tts != null) tts.stop();
        String gender = ProgressStore.voiceGender(context);
        if (!"system".equals(gender) && playAsset(english, gender)) return;
        if (!ready || tts == null) {
            if (playAsset(english, "male")) return;
            Toast.makeText(context, "موتور تلفظ انگلیسی آماده نیست؛ صدای انگلیسی Text-to-Speech را در تنظیمات گوشی بررسی کن.", Toast.LENGTH_LONG).show();
            return;
        }
        refreshVoice();
        if (!requestedVoiceAvailable) {
            String genderLabel = "female".equals(ProgressStore.voiceGender(context)) ? "زنانه" : "مردانه";
            Toast.makeText(context, "صدای انگلیسی " + genderLabel + " برای این متن آزاد موجود نیست؛ صدای پیش‌فرض پخش می‌شود.", Toast.LENGTH_LONG).show();
            if (defaultVoice != null) tts.setVoice(defaultVoice);
        }
        tts.setSpeechRate(ProgressStore.speechRate(context));
        tts.speak(english, TextToSpeech.QUEUE_FLUSH, null, "speak_" + System.nanoTime());
    }

    private boolean playAsset(String text, String gender) {
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256").digest(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) hex.append(String.format(Locale.ROOT,"%02x", b & 255));
            try (android.content.res.AssetFileDescriptor fd = context.getAssets().openFd("audio/"+gender+"/"+hex+".mp3")) {
                player = new android.media.MediaPlayer();
                player.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());
                player.prepare();
                player.setPlaybackParams(player.getPlaybackParams().setSpeed(ProgressStore.speechRate(context)));
                player.start(); return true;
            }
        } catch (Exception e) { stopPlayer(); return false; }
    }
    private void stopPlayer() { if (player != null) { player.release(); player = null; } }
    void stop() { stopPlayer(); if(tts != null) tts.stop(); }
    void shutdown() {
        stopPlayer();
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        ready = false;
    }
}
