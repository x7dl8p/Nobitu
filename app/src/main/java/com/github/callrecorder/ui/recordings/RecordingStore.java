package com.github.callrecorder.ui.recordings;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Local index of saved recordings. The list screens read from here instead of scanning the
 * folder, and the recorder writes to it the moment a file is saved.
 */
public final class RecordingStore extends SQLiteOpenHelper {

    /** Notified on the thread that changed the store. */
    public interface Listener {
        void onRecordingsChanged();
    }

    private static final String DATABASE = "recordings.db";
    private static final int VERSION = 1;
    private static final String TABLE = "recordings";
    private static final String PATH = "path";
    private static final String CALLER = "caller";
    private static final String DATE_LABEL = "date_label";
    private static final String DURATION = "duration";
    private static final String TIMESTAMP = "timestamp_ms";

    private static RecordingStore instance;
    private static volatile Listener listener;

    public static synchronized RecordingStore get(Context context) {
        if (instance == null) {
            instance = new RecordingStore(context.getApplicationContext());
        }
        return instance;
    }

    public static void setListener(Listener value) {
        listener = value;
    }

    private RecordingStore(Context context) {
        super(context, DATABASE, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" + PATH + " TEXT PRIMARY KEY, " + CALLER
                + " TEXT, " + DATE_LABEL + " TEXT, " + DURATION + " TEXT, "
                + TIMESTAMP + " INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX recordings_time ON " + TABLE + "(" + TIMESTAMP + " DESC)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the first schema.
    }

    /** All recordings, newest first. */
    public List<RecordingItem> all() {
        List<RecordingItem> items = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE, null, null, null, null, null,
                TIMESTAMP + " DESC")) {
            while (c.moveToNext()) {
                items.add(new RecordingItem(new File(c.getString(c.getColumnIndexOrThrow(PATH))),
                        c.getString(c.getColumnIndexOrThrow(CALLER)),
                        c.getString(c.getColumnIndexOrThrow(DATE_LABEL)),
                        c.getString(c.getColumnIndexOrThrow(DURATION)),
                        c.getLong(c.getColumnIndexOrThrow(TIMESTAMP))));
            }
        }
        return items;
    }

    public Set<String> paths() {
        Set<String> paths = new HashSet<>();
        try (Cursor c = getReadableDatabase().query(TABLE, new String[]{PATH}, null, null,
                null, null, null)) {
            while (c.moveToNext()) {
                paths.add(c.getString(0));
            }
        }
        return paths;
    }

    public void upsert(RecordingItem item) {
        upsertAll(java.util.Collections.singletonList(item));
    }

    public void upsertAll(List<RecordingItem> items) {
        if (items.isEmpty()) {
            return;
        }
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (RecordingItem item : items) {
                ContentValues values = new ContentValues();
                values.put(PATH, item.getFile().getAbsolutePath());
                values.put(CALLER, item.getCallerName());
                values.put(DATE_LABEL, item.getDateString());
                values.put(DURATION, item.getDuration());
                values.put(TIMESTAMP, item.getTimestampMs());
                db.insertWithOnConflict(TABLE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        notifyChanged();
    }

    public void delete(String path) {
        deleteAll(java.util.Collections.singleton(path));
    }

    public void deleteAll(java.util.Collection<String> paths) {
        if (paths.isEmpty()) {
            return;
        }
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (String path : paths) {
                db.delete(TABLE, PATH + "=?", new String[]{path});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        notifyChanged();
    }

    private static void notifyChanged() {
        Listener current = listener;
        if (current != null) {
            current.onRecordingsChanged();
        }
    }
}
