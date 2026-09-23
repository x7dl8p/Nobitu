package com.github.callrecorder.util;

import android.content.Context;
import android.widget.Toast;

/** Short, single-line toasts. Long messages are trimmed so they never fill the screen. */
public final class Toasts {

    private static final int MAX_LENGTH = 40;

    private Toasts() {}

    public static void show(Context context, CharSequence message) {
        if (context == null || message == null) {
            return;
        }
        Toast.makeText(context.getApplicationContext(), shorten(message.toString()),
                Toast.LENGTH_SHORT).show();
    }

    static String shorten(String message) {
        String text = message.trim();
        int newline = text.indexOf('\n');
        if (newline > 0) {
            text = text.substring(0, newline).trim();
        }
        if (text.length() <= MAX_LENGTH) {
            return text;
        }
        return text.substring(0, MAX_LENGTH - 1).trim() + "…";
    }
}
