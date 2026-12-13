package com.example.speakingcoach;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.android.RecognitionListener;
import org.vosk.android.SpeechService;
import org.vosk.android.StorageService;

import java.util.ArrayList;

/** Offline Vosk recognition with an explicit Android speech-recognition fallback. */
public class OfflineSpeechActivity extends Activity implements RecognitionListener {
    private static final int REQUEST_MICROPHONE = 72;
    private static final int REQUEST_SYSTEM_RECOGNIZER = 73;
    private static final int ACTION_NONE = 0;
    private static final int ACTION_VOSK = 1;
    private static final int ACTION_SYSTEM = 2;
    private static final int ACTION_AUTO = 3;

    private Model model;
    private Recognizer recognizer;
    private SpeechService service;
    private TextView status;
    private TextView liveText;
    private EditText transcript;
    private Button offlineStart;
    private Button stop;
    private Button systemStart;
    private boolean closed;
    private boolean recording;
    private boolean modelLoading = true;
    private int pendingAction = ACTION_NONE;
    private String expected;
    private String lastCommitted = "";
    private SpeechHelper speech;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        expected = getIntent().getStringExtra("expected");
        speech = new SpeechHelper(this);

        LinearLayout page = Ui.page(this);
        Ui.add(page, Ui.title(this, "Speaking & Microphone", 24));
        Ui.add(page, Ui.text(this,
                "تشخیص آفلاین Vosk یا تشخیص گفتار سرویس گوشی. اگر مدل آفلاین آماده نباشد، گزینه جایگزین همچنان فعال می‌ماند.",
                13, Ui.MUTED, false));
        Ui.gap(page, 12);

        if (expected != null && !expected.trim().isEmpty()) {
            LinearLayout reference = Ui.outlinedCard(this);
            Ui.add(reference, Ui.text(this, "REFERENCE TEXT", 10, Ui.BLUE, true));
            Ui.gap(reference, 5);
            Ui.add(reference, Ui.english(this, expected, 18, Ui.INK, true));
            Button play = Ui.button(this, "▶  شنیدن صدای نمونه", false);
            play.setOnClickListener(v -> speech.speak(expected));
            Ui.gap(reference, 8);
            Ui.add(reference, play);
            Ui.add(page, reference);
            Ui.gap(page, 12);
        }

        status = Ui.text(this, "در حال آماده‌سازی مدل گفتار آفلاین…", 13, Ui.BLUE, true);
        Ui.add(page, status);
        Ui.gap(page, 6);
        liveText = Ui.text(this, "", 12, Ui.MUTED, false);
        Ui.add(page, liveText);
        transcript = new EditText(this);
        transcript.setMinLines(4);
        transcript.setMaxLines(9);
        transcript.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        transcript.setTextDirection(android.view.View.TEXT_DIRECTION_LTR);
        transcript.setHint("Recognized English speech appears here. You can edit it.");
        transcript.setTextColor(Ui.resolveTextColor(this, Ui.INK));
        Ui.add(page, transcript);
        Ui.gap(page, 9);

        offlineStart = Ui.button(this, "🎙  شروع میکروفون", true);
        // Never leave the main microphone action disabled: use Vosk when ready,
        // otherwise fall back to the device speech recognizer.
        offlineStart.setEnabled(true);
        offlineStart.setOnClickListener(v -> requestMicThen(ACTION_AUTO));
        Ui.add(page, offlineStart);

        systemStart = Ui.button(this, "🎤  استفاده از تشخیص گفتار گوشی", false);
        systemStart.setEnabled(true);
        systemStart.setOnClickListener(v -> requestMicThen(ACTION_SYSTEM));
        Ui.add(page, systemStart);
        Ui.add(page, Ui.text(this,
                "گزینه گوشی ممکن است به سرویس Google Speech یا بسته زبان آفلاین نصب‌شده روی دستگاه نیاز داشته باشد. گزینه Vosk کاملاً محلی است.",
                11, Ui.MUTED, false));

        stop = Ui.button(this, "توقف ضبط", false);
        stop.setEnabled(false);
        stop.setOnClickListener(v -> stopRecording());
        Ui.add(page, stop);

        Button use = Ui.button(this, "استفاده از متن و بازگشت", true);
        use.setOnClickListener(v -> deliverTranscript());
        Ui.add(page, use);

        loadOfflineModel();
    }

    private void loadOfflineModel() {
        modelLoading = true;
        StorageService.unpack(this, "vosk-model", "vosk-model",
                loaded -> {
                    if (closed) { loaded.close(); return; }
                    model = loaded;
                    modelLoading = false;
                    offlineStart.setEnabled(true);
                    offlineStart.setText("🎙  شروع میکروفون آفلاین (Vosk)");
                    status.setText("مدل آفلاین آماده است · Vosk is ready");
                    status.setTextColor(Ui.GREEN);
                }, error -> {
                    if (closed) return;
                    modelLoading = false;
                    offlineStart.setEnabled(true);
                    offlineStart.setText("🎙  شروع میکروفون با سرویس گوشی");
                    status.setText("مدل آفلاین بارگذاری نشد؛ دکمه اصلی از سرویس تشخیص گفتار گوشی استفاده می‌کند. " + error.getMessage());
                    status.setTextColor(Ui.ORANGE);
                });
    }

    private void requestMicThen(int action) {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            runAction(action);
            return;
        }
        pendingAction = action;
        requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_MICROPHONE);
    }

    private void runAction(int action) {
        if (action == ACTION_VOSK) beginOffline();
        else if (action == ACTION_SYSTEM) launchSystemRecognizer();
        else if (action == ACTION_AUTO) {
            if (model != null) beginOffline();
            else launchSystemRecognizer();
        }
    }

    private void beginOffline() {
        if (recording) return;
        if (model == null) {
            status.setText(modelLoading ? "مدل هنوز آماده نیست؛ از تشخیص گفتار گوشی استفاده می‌شود." : "مدل آفلاین در دسترس نیست؛ تشخیص گفتار گوشی فعال می‌شود.");
            launchSystemRecognizer();
            return;
        }
        speech.stop();
        try {
            if (service != null) { service.shutdown(); service = null; }
            if (recognizer != null) { recognizer.close(); recognizer = null; }
            recognizer = new Recognizer(model, 16000.0f);
            service = new SpeechService(recognizer, 16000.0f);
            recording = true;
            lastCommitted = "";
            offlineStart.setEnabled(false);
            systemStart.setEnabled(false);
            stop.setEnabled(true);
            status.setText("میکروفون فعال است؛ انگلیسی صحبت کن…");
            liveText.setText("Listening…");
            boolean started = service.startListening(this);
            if (!started) throw new IllegalStateException("Vosk could not start audio capture");
        } catch (Exception e) {
            recording = false;
            if (service != null) { service.cancel(); service.shutdown(); service = null; }
            if (recognizer != null) { recognizer.close(); recognizer = null; }
            offlineStart.setEnabled(model != null);
            systemStart.setEnabled(true);
            stop.setEnabled(false);
            status.setText("خطای میکروفون آفلاین: " + e.getMessage());
        }
    }

    private void launchSystemRecognizer() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-US");
        intent.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false);
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak in English");
        try {
            startActivityForResult(intent, REQUEST_SYSTEM_RECOGNIZER);
        } catch (Exception e) {
            status.setText("سرویس تشخیص گفتار روی این گوشی پیدا نشد. مدل Vosk را بررسی کن یا پاسخ را تایپ کن.");
            Toast.makeText(this, "Speech recognition service is unavailable", Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grants) {
        super.onRequestPermissionsResult(requestCode, permissions, grants);
        if (requestCode == REQUEST_MICROPHONE) {
            int action = pendingAction;
            pendingAction = ACTION_NONE;
            if (grants.length > 0 && grants[0] == PackageManager.PERMISSION_GRANTED) runAction(action);
            else status.setText("دسترسی میکروفون داده نشد. از تنظیمات گوشی مجوز Microphone را فعال کن یا پاسخ را تایپ کن.");
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_SYSTEM_RECOGNIZER || resultCode != RESULT_OK || data == null) return;
        ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (results == null || results.isEmpty()) {
            status.setText("گفتاری تشخیص داده نشد؛ دوباره امتحان کن.");
            return;
        }
        String recognized = results.get(0).trim();
        if (!recognized.isEmpty()) {
            String old = transcript.getText().toString().trim();
            transcript.setText(old.isEmpty() ? recognized : old + " " + recognized);
            transcript.setSelection(transcript.length());
            status.setText("گفتار با سرویس گوشی به متن تبدیل شد.");
            showReferenceMatch(recognized);
            if (getIntent().getBooleanExtra("return_text", false)) deliverTranscript();
        }
    }

    private void appendFinal(String json) {
        if (closed) return;
        try {
            String text = new JSONObject(json).optString("text").trim();
            if (text.isEmpty() || text.equalsIgnoreCase(lastCommitted)) return;
            lastCommitted = text;
            String old = transcript.getText().toString().trim();
            transcript.setText(old.isEmpty() ? text : old + " " + text);
            transcript.setSelection(transcript.length());
            liveText.setText("Recognized: " + text);
            showReferenceMatch(text);
        } catch (Exception ignored) { }
    }

    private void showReferenceMatch(String recognized) {
        if (expected != null && !expected.trim().isEmpty()) {
            status.setText("میزان تطابق متن تشخیص‌داده‌شده: " + WordMatch.percent(expected, recognized) + "% · این نمره آکوستیکی تلفظ نیست.");
        }
    }

    @Override public void onPartialResult(String hypothesis) {
        if (closed || !recording) return;
        try {
            String partial = new JSONObject(hypothesis).optString("partial").trim();
            liveText.setText(partial.isEmpty() ? "Listening…" : "در حال تشخیص: " + partial);
        } catch (Exception ignored) { liveText.setText("Listening…"); }
    }
    @Override public void onResult(String hypothesis) { appendFinal(hypothesis); }
    @Override public void onFinalResult(String hypothesis) { appendFinal(hypothesis); }
    @Override public void onError(Exception error) {
        if (!closed) {
            stopRecording();
            status.setText("خطای تشخیص گفتار: " + error.getMessage() + " · گزینه تشخیص گفتار گوشی را هم امتحان کن.");
        }
    }
    @Override public void onTimeout() { if (!closed) stopRecording(); }

    private void stopRecording() {
        recording = false;
        if (service != null) service.stop();
        offlineStart.setEnabled(true);
        systemStart.setEnabled(true);
        stop.setEnabled(false);
        status.setText("ضبط متوقف شد · متن را بررسی کن.");
    }

    private void deliverTranscript() {
        if (recording) { status.setText("ابتدا ضبط را متوقف کن."); return; }
        String text = transcript.getText().toString().trim();
        if (expected != null && !expected.trim().isEmpty() && !text.isEmpty()) showReferenceMatch(text);
        if (getIntent().getBooleanExtra("return_text", false)) {
            Intent result = new Intent().putExtra("transcript", text);
            setResult(RESULT_OK, result);
            finish();
        }
    }

    @Override protected void onStop() {
        if (recording) stopRecording();
        if (speech != null) speech.stop();
        super.onStop();
    }

    @Override protected void onDestroy() {
        closed = true;
        if (service != null) { service.cancel(); service.shutdown(); service = null; }
        if (recognizer != null) { recognizer.close(); recognizer = null; }
        if (model != null) { model.close(); model = null; }
        if (speech != null) { speech.shutdown(); speech = null; }
        super.onDestroy();
    }
}
