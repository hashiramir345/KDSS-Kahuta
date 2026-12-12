package com.kdss.portal.ai;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.widget.EditText;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class VoiceManager {
    private SpeechRecognizer speechRecognizer;
    private final Context context;
    private final EditText targetEditText;
    private boolean isListening = false;

    public interface VoiceCallback {
        void onResult(String spokenText);
    }

    public VoiceManager(Context context, EditText targetEditText) {
        this.context = context;
        this.targetEditText = targetEditText;
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context);
        }
    }

    public void startListening(VoiceCallback callback) {
        if (speechRecognizer == null) {
            Toast.makeText(context, "Speech recognition not available on this device", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isListening) return;
        isListening = true;

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your question to KDSS AI...");

        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle params) { isListening = true; }
            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float rmsdB) {}
            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onEndOfSpeech() {}
            @Override
            public void onError(int error) {
                isListening = false;
                Toast.makeText(context, "Voice recognition error (" + error + ")", Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onResults(Bundle results) {
                isListening = false;
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    String text = matches.get(0);
                    if (targetEditText != null) {
                        targetEditText.setText(text);
                    }
                    if (callback != null) {
                        callback.onResult(text);
                    }
                }
            }
            @Override public void onPartialResults(Bundle partialResults) {}
            @Override public void onEvent(int eventType, Bundle params) {}
        });

        try { speechRecognizer.startListening(intent); } catch (RuntimeException e) { isListening=false; Toast.makeText(context,"Speech input unavailable",Toast.LENGTH_SHORT).show(); return; }
        Toast.makeText(context, "Listening...", Toast.LENGTH_SHORT).show();
    }

    public void cancel() { if (speechRecognizer != null) speechRecognizer.cancel(); isListening=false; }

    public void destroy() {
        cancel();
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
            speechRecognizer = null;
        }
    }
}
