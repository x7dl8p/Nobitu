package com.github.callrecorder.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatDelegate;

import com.github.callrecorder.R;

public final class ThemeHelper {

    public static final String PREFS = "CallRecorderPrefs";
    public static final String KEY_ACCENT = "theme_accent";
    public static final String KEY_CUSTOM_HUE = "theme_custom_hue";
    public static final String KEY_NIGHT_MODE = "theme_night_mode";
    public static final String DEFAULT_ACCENT = "green";

    public static final String ACCENT_CUSTOM = "custom";

    public static final int HUE_STEP = 12;
    public static final int HUE_COUNT = 360 / HUE_STEP;

    public static final String[] ACCENT_KEYS = {
            "green", "blue", "teal", "slate", "rose"
    };

    public static final String[] ACCENT_LABELS = {
            "Green", "Blue", "Teal", "Slate", "Rose"
    };

    private static final int[] HUE_STYLES = {
            R.style.Theme_CallRecorder_Hue000, R.style.Theme_CallRecorder_Hue012,
            R.style.Theme_CallRecorder_Hue024, R.style.Theme_CallRecorder_Hue036,
            R.style.Theme_CallRecorder_Hue048, R.style.Theme_CallRecorder_Hue060,
            R.style.Theme_CallRecorder_Hue072, R.style.Theme_CallRecorder_Hue084,
            R.style.Theme_CallRecorder_Hue096, R.style.Theme_CallRecorder_Hue108,
            R.style.Theme_CallRecorder_Hue120, R.style.Theme_CallRecorder_Hue132,
            R.style.Theme_CallRecorder_Hue144, R.style.Theme_CallRecorder_Hue156,
            R.style.Theme_CallRecorder_Hue168, R.style.Theme_CallRecorder_Hue180,
            R.style.Theme_CallRecorder_Hue192, R.style.Theme_CallRecorder_Hue204,
            R.style.Theme_CallRecorder_Hue216, R.style.Theme_CallRecorder_Hue228,
            R.style.Theme_CallRecorder_Hue240, R.style.Theme_CallRecorder_Hue252,
            R.style.Theme_CallRecorder_Hue264, R.style.Theme_CallRecorder_Hue276,
            R.style.Theme_CallRecorder_Hue288, R.style.Theme_CallRecorder_Hue300,
            R.style.Theme_CallRecorder_Hue312, R.style.Theme_CallRecorder_Hue324,
            R.style.Theme_CallRecorder_Hue336, R.style.Theme_CallRecorder_Hue348,
    };

    private ThemeHelper() {}

    public static boolean isDarkMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!prefs.contains(KEY_NIGHT_MODE)) {
            return isSystemInDarkMode(context);
        }
        return prefs.getBoolean(KEY_NIGHT_MODE, false);
    }

    private static boolean isSystemInDarkMode(Context context) {
        int nightFlags = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return nightFlags == Configuration.UI_MODE_NIGHT_YES;
    }

    public static void setDarkMode(Context context, boolean dark) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_NIGHT_MODE, dark)
                .apply();
        applyNightMode(dark);
    }

    public static void applyNightMode(boolean dark) {
        AppCompatDelegate.setDefaultNightMode(
                dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    public static int getCustomHue(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getInt(KEY_CUSTOM_HUE, 144);
    }

    public static void saveCustomHue(Context context, int hueDegrees) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_CUSTOM_HUE, snapHue(hueDegrees))
                .putString(KEY_ACCENT, ACCENT_CUSTOM)
                .apply();
    }

    public static int snapHue(int hueDegrees) {
        int normalized = ((hueDegrees % 360) + 360) % 360;
        return (indexForHue(normalized) % HUE_COUNT) * HUE_STEP;
    }

    private static int indexForHue(int normalizedHue) {
        return Math.round(normalizedHue / (float) HUE_STEP);
    }

    public static String getAccent(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return normalizeAccent(prefs.getString(KEY_ACCENT, DEFAULT_ACCENT));
    }

    public static String normalizeAccent(String accent) {
        if (accent == null) return DEFAULT_ACCENT;
        if (ACCENT_CUSTOM.equals(accent)) return ACCENT_CUSTOM;
        switch (accent) {
            case "green":
            case "blue":
            case "teal":
            case "slate":
            case "rose":
                return accent;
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

    public static String describeTheme(Context context) {
        String accent = getAccent(context);
        if (ACCENT_CUSTOM.equals(accent)) {
            return "Custom (" + getCustomHue(context) + "\u00B0)";
        }
        return labelForAccent(accent);
    }

    public static String currentThemeKey(Context context) {
        String accent = getAccent(context);
        String suffix = ACCENT_CUSTOM.equals(accent) ? String.valueOf(getCustomHue(context)) : "";
        return accent + suffix + "|" + isDarkMode(context);
    }

    public static void applyTheme(Activity activity) {
        applyNightMode(isDarkMode(activity));
        activity.setTheme(styleForAccent(activity, getAccent(activity)));
    }

    public static int styleForAccent(Context context, String accent) {
        if (ACCENT_CUSTOM.equals(accent)) {
            return styleForHue(getCustomHue(context));
        }
        return styleForAccent(accent);
    }

    public static int styleForHue(int hueDegrees) {
        int index = (indexForHue(((hueDegrees % 360) + 360) % 360)) % HUE_COUNT;
        return HUE_STYLES[index];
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
