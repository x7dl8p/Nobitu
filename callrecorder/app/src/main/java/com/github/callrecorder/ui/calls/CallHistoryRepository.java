package com.github.callrecorder.ui.calls;

import android.content.Context;
import android.database.Cursor;
import android.provider.CallLog;

import java.util.ArrayList;
import java.util.List;

public class CallHistoryRepository {

    public static List<CallHistoryItem> loadRecent(Context context, int limit) {
        List<CallHistoryItem> items = new ArrayList<>();

        String[] projection = new String[]{
                CallLog.Calls.CACHED_NAME,
                CallLog.Calls.NUMBER,
                CallLog.Calls.TYPE,
                CallLog.Calls.DATE,
                CallLog.Calls.DURATION
        };

        try (Cursor cursor = context.getContentResolver().query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                CallLog.Calls.DATE + " DESC")) {

            if (cursor == null) {
                return items;
            }

            int nameIdx = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME);
            int numberIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER);
            int typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE);
            int dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE);
            int durationIdx = cursor.getColumnIndex(CallLog.Calls.DURATION);

            while (cursor.moveToNext() && items.size() < limit) {
                String name = cursor.getString(nameIdx);
                String number = cursor.getString(numberIdx);
                int rawType = cursor.getInt(typeIdx);
                long date = cursor.getLong(dateIdx);
                long duration = cursor.getLong(durationIdx);

                items.add(new CallHistoryItem(name, number, mapType(rawType), date, duration));
            }
        } catch (SecurityException ignored) {
            return items;
        }

        return items;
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
