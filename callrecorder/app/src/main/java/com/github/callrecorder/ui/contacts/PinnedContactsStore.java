package com.github.callrecorder.ui.contacts;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

import com.github.callrecorder.util.ThemeHelper;

public class PinnedContactsStore {

    private static final String KEY_PINNED = "pinned_contacts";

    private final SharedPreferences prefs;

    public PinnedContactsStore(Context context) {
        this.prefs = context.getSharedPreferences(ThemeHelper.PREFS, Context.MODE_PRIVATE);
    }

    public Set<String> getAll() {
        return new HashSet<>(prefs.getStringSet(KEY_PINNED, new HashSet<>()));
    }

    public boolean isPinned(String lookupKey) {
        return getAll().contains(lookupKey);
    }

    public void setPinned(String lookupKey, boolean pinned) {
        Set<String> current = getAll();
        if (pinned) {
            current.add(lookupKey);
        } else {
            current.remove(lookupKey);
        }
        prefs.edit().putStringSet(KEY_PINNED, current).apply();
    }
}
