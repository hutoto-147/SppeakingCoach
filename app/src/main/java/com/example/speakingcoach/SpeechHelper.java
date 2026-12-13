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
    private String pendingText;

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
                if (ready && pendingText != null && !pendingText.isEmpty()) {
                    String queued = pendingText;
                    pendingText = null;
                    speak(queued);
                }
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
        String spoken = english == null ? "" : english.trim();
        if (spoken.isEmpty()) return;
        stopPlayer();
        if (tts != null) tts.stop();
        String gender = ProgressStore.voiceGender(context);
        if (!"system".equals(gender) && playAsset(spoken, gender)) return;
        if (!ready || tts == null) {
            if (playAsset(spoken, "male")) return;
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
        tts.speak(spoken, TextToSpeech.QUEUE_FLUSH, null, "speak_" + System.nanoTime());
    }

    private boolean playAsset(String text, String gender) {
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) hex.append(String.format(Locale.ROOT, "%02x", b & 255));
            java.io.File folder = new java.io.File(context.getCacheDir(), "english-audio/" + gender);
            if (!folder.exists() && !folder.mkdirs()) return false;
            java.io.File cached = new java.io.File(folder, hex + ".mp3");
            if (!cached.exists() || cached.length() == 0) {
                try (java.io.InputStream in = context.getAssets().open("audio/" + gender + "/" + hex + ".mp3");
                     java.io.FileOutputStream out = new java.io.FileOutputStream(cached)) {
                    byte[] buffer = new byte[8192]; int count;
                    while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                }
            }
            android.media.MediaPlayer mp = new android.media.MediaPlayer();
            player = mp;
            mp.setDataSource(cached.getAbsolutePath());
            mp.setOnPreparedListener(prepared -> {
                try {
                    if (android.os.Build.VERSION.SDK_INT >= 23) {
                        prepared.setPlaybackParams(prepared.getPlaybackParams().setSpeed(ProgressStore.speechRate(context)));
                    }
                    prepared.start();
                } catch (Exception e) { stopPlayer(); }
            });
            mp.setOnCompletionListener(completed -> {
                if (player == completed) { completed.release(); player = null; }
            });
            mp.setOnErrorListener((failed, what, extra) -> {
                if (player == failed) { failed.release(); player = null; }
                return true;
            });
            mp.prepareAsync();
            return true;
        } catch (Exception e) {
            stopPlayer();
            return false;
        }
    }
    private void stopPlayer() { if (player != null) { player.release(); player = null; } }
    void stop() { pendingText = null; stopPlayer(); if(tts != null) tts.stop(); }
    void shutdown() {
        stopPlayer();
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        ready = false;
    }
}
