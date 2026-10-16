package com.github.callrecorder.ui.calls;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Finds Indian mobile numbers in a photo with on-device ML Kit text recognition. */
public final class NumberScanner {

    public interface Callback {
        void onNumbers(List<String> numbers);
        void onError();
    }

    private static final String TAG = "NumberScanner";
    private static final Pattern PHONE =
            Pattern.compile("(?<!\\d)(?:\\+?91|0)?([6-9]\\d{9})(?!\\d)");

    private final TextRecognizer recognizer =
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

    public void scan(Context context, Uri uri, Callback callback) {
        InputImage image;
        try {
            image = InputImage.fromFilePath(context, uri);
        } catch (Exception e) {
            Log.e(TAG, "Could not read image", e);
            callback.onError();
            return;
        }
        scan(image, callback);
    }

    public void scan(InputImage image, Callback callback) {
        recognizer.process(image)
                .addOnSuccessListener(result -> callback.onNumbers(extract(result)))
                .addOnFailureListener(e -> {
                    Log.e(TAG, "OCR failed", e);
                    callback.onError();
                });
    }

    /** Matches per line so nearby numbers aren't glued; falls back to the full text for split numbers. */
    static List<String> extract(Text result) {
        Set<String> out = new LinkedHashSet<>();
        for (Text.TextBlock block : result.getTextBlocks()) {
            for (Text.Line line : block.getLines()) {
                collect(line.getText(), out);
            }
        }
        if (out.isEmpty()) {
            collect(result.getText().replace("\n", ""), out);
        }
        return new ArrayList<>(out);
    }

    // Letters OCR commonly returns for digits, especially in handwriting.
    private static final String LOOKALIKES = "OoDQIl|iZzSsbGTBgq";
    private static final String AS_DIGITS  = "000011112255667899";
    private static final Pattern NUMERIC_RUN =
            Pattern.compile("[0-9OoDQIl|iZzSsbGTBgq+]{10,}");

    private static void collect(String text, Set<String> out) {
        String cleaned = toDigits(text.replaceAll("[\\s\\-().]", ""));
        Matcher m = PHONE.matcher(cleaned);
        while (m.find()) {
            out.add(m.group(1));
        }
    }

    /**
     * Converts lookalike letters to digits, but only inside runs that are already at least half
     * digits, so ordinary words never turn into numbers.
     */
    static String toDigits(String text) {
        StringBuilder result = new StringBuilder(text);
        Matcher run = NUMERIC_RUN.matcher(text);
        while (run.find()) {
            String s = run.group();
            int digits = 0;
            for (int i = 0; i < s.length(); i++) {
                if (Character.isDigit(s.charAt(i))) digits++;
            }
            if (digits * 2 < s.length()) continue;
            for (int i = run.start(); i < run.end(); i++) {
                int idx = LOOKALIKES.indexOf(text.charAt(i));
                if (idx >= 0) result.setCharAt(i, AS_DIGITS.charAt(idx));
            }
        }
        return result.toString();
    }

    public void close() {
        recognizer.close();
    }
}
