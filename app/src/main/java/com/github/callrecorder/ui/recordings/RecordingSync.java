package com.github.callrecorder.ui.recordings;

import android.content.Context;
import android.content.SharedPreferences;

import com.github.callrecorder.shell.ShellManager;
import com.github.callrecorder.util.ThemeHelper;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Reconciles the recordings database with the folder. This is the only place the folder is
 * scanned: once per save folder, and when the user pulls to refresh. Only files the database
 * does not know yet are labelled.
 */
public final class RecordingSync {

    private static final String PREF_SYNCED_FOLDER = "recordings_synced_folder";

    private RecordingSync() {}

    public static boolean isSynced(Context context, String folder) {
        return folder.equals(prefs(context).getString(PREF_SYNCED_FOLDER, null));
    }

    /** Blocking; run off the main thread. */
    public static void sync(Context context, String folder) {
        RecordingStore store = RecordingStore.get(context);
        Set<String> known = store.paths();
        Set<String> onDisk = new HashSet<>();
        List<RecordingItem> added = new ArrayList<>();

        for (String raw : ShellManager.listFiles(folder)) {
            String[] parts = raw.split("\\|");
            if (parts.length < 3) {
                continue;
            }
            onDisk.add(parts[0]);
            if (!known.contains(parts[0])) {
                added.add(RecordingLabels.build(context, new File(parts[0]),
                        parseLong(parts[1]), parseLong(parts[2])));
            }
        }

        List<String> removed = new ArrayList<>();
        for (String path : known) {
            if (!onDisk.contains(path)) {
                removed.add(path);
            }
        }
        // An empty listing may just mean the shell was unavailable; never wipe on that alone.
        if (!onDisk.isEmpty()) {
            store.deleteAll(removed);
        }
        store.upsertAll(added);
        prefs(context).edit().putString(PREF_SYNCED_FOLDER, folder).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(ThemeHelper.PREFS, Context.MODE_PRIVATE);
    }

    private static long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
