package com.github.callrecorder.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.github.callrecorder.R;

public final class ThemeHelper {

    public static final String PREFS = "CallRecorderPrefs";
    public static final String KEY_ACCENT = "theme_accent";
    public static final String DEFAULT_ACCENT = "green";

    public static final String[] ACCENT_KEYS = {
            "green", "blue", "teal", "slate", "rose"
    };

    public static final String[] ACCENT_LABELS = {
            "Green", "Blue", "Teal", "Slate", "Rose"
    };

    private ThemeHelper() {}

    public static void followSystemNightMode() {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public static String getAccent(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String accent = prefs.getString(KEY_ACCENT, DEFAULT_ACCENT);
        return normalizeAccent(accent);
    }

    public static String normalizeAccent(String accent) {
        if (accent == null) return DEFAULT_ACCENT;
        switch (accent) {
            case "green":
            case "blue":
            case "teal":
            case "slate":
            case "rose":
                return accent;
            // Migrate old Kotatsu character keys
            case "totoro":
            case "mamimi":
            case "kotatsu":
                return "blue";
            case "miku":
            case "mion":
                return "teal";
            case "kanade":
                return "slate";
            case "asuka":
            case "itsuka":
            case "sakura":
            case "rikka":
                return "rose";
            default:
                return DEFAULT_ACCENT;
        }
    }

    public static int indexOfAccent(String accent) {
        String key = normalizeAccent(accent);
        for (int i = 0; i < ACCENT_KEYS.length; i++) {
            if (ACCENT_KEYS[i].equals(key)) return i;
        }
        return 0;
    }

    public static String labelForAccent(String accent) {
        return ACCENT_LABELS[indexOfAccent(accent)];
    }

    public static void applyTheme(Activity activity) {
        followSystemNightMode();
        activity.setTheme(styleForAccent(getAccent(activity)));
    }

    public static int styleForAccent(String accent) {
        switch (normalizeAccent(accent)) {
            case "blue":
                return R.style.Theme_CallRecorder_Blue;
            case "teal":
                return R.style.Theme_CallRecorder_Teal;
            case "slate":
                return R.style.Theme_CallRecorder_Slate;
            case "rose":
                return R.style.Theme_CallRecorder_Rose;
            case "green":
            default:
                return R.style.Theme_CallRecorder_Green;
        }
    }

    public static void saveAccent(Context context, String accent) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ACCENT, normalizeAccent(accent))
                .apply();
    }
}
