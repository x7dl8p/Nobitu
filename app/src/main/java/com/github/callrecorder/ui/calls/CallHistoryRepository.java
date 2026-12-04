package com.github.callrecorder.ui.calls;

import android.content.Context;
import android.database.Cursor;
import android.provider.CallLog;

import java.util.ArrayList;
import java.util.List;

public class CallHistoryRepository {

    public static List<CallHistoryItem> loadRecent(Context context, int limit) {
        return query(context, null, null, limit);
    }

    /** Only calls after {@code sinceMs}; a cheap query that touches just the new rows. */
    public static List<CallHistoryItem> loadSince(Context context, long sinceMs) {
        return query(context, CallLog.Calls.DATE + " > ?",
                new String[]{String.valueOf(sinceMs)}, Integer.MAX_VALUE);
    }

    private static List<CallHistoryItem> query(Context context, String selection,
            String[] selectionArgs, int limit) {
        List<CallHistoryItem> items = new ArrayList<>();

        String[] projection = new String[]{
                CallLog.Calls.NUMBER,
                CallLog.Calls.TYPE,
                CallLog.Calls.DATE,
                CallLog.Calls.DURATION
        };

        try (Cursor cursor = context.getContentResolver().query(
                CallLog.Calls.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                CallLog.Calls.DATE + " DESC")) {

            if (cursor == null) {
                return items;
            }

            int numberIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER);
            int typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE);
            int dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE);
            int durationIdx = cursor.getColumnIndex(CallLog.Calls.DURATION);

            while (cursor.moveToNext() && items.size() < limit) {
                String number = cursor.getString(numberIdx);
                int rawType = cursor.getInt(typeIdx);
                long date = cursor.getLong(dateIdx);
                long duration = cursor.getLong(durationIdx);

                items.add(new CallHistoryItem(number, mapType(rawType), date, duration));
            }
        } catch (SecurityException ignored) {
            return items;
        }

        return items;
    }

    /** Most recent calls with {@code number}, matched loosely so +91 and local formats agree. */
    public static List<CallHistoryItem> loadForNumber(Context context, String number, int limit) {
        List<CallHistoryItem> matches = new ArrayList<>();
        if (number == null || number.trim().isEmpty()) {
            return matches;
        }
        for (CallHistoryItem item : loadRecent(context, 500)) {
            if (android.telephony.PhoneNumberUtils.compare(number, item.getNumber())) {
                matches.add(item);
                if (matches.size() >= limit) {
                    break;
                }
            }
        }
        return matches;
    }

    private static int mapType(int rawType) {
        switch (rawType) {
            case CallLog.Calls.OUTGOING_TYPE:
                return CallHistoryItem.TYPE_OUTGOING;
            case CallLog.Calls.MISSED_TYPE:
                return CallHistoryItem.TYPE_MISSED;
            case CallLog.Calls.INCOMING_TYPE:
            default:
                return CallHistoryItem.TYPE_INCOMING;
        }
    }
}
