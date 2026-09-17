package com.github.callrecorder.ui.calls;

import android.content.Context;
import android.database.Cursor;
import android.provider.CallLog;

import com.github.callrecorder.contact.ContactNameIndex;
import com.github.callrecorder.util.PhoneKey;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TopContactsRepository {

    public enum Sort { CALLS, DURATION }

    private static final int MAX_ROWS = 1500;

    private TopContactsRepository() {}

    public static List<TopContact> load(Context context, Sort sort) {
        Map<String, int[]> counts = new LinkedHashMap<>();
        Map<String, long[]> durations = new LinkedHashMap<>();
        Map<String, String> numbers = new LinkedHashMap<>();

        String[] projection = {
                CallLog.Calls.NUMBER,
                CallLog.Calls.DURATION
        };

        try (Cursor cursor = context.getContentResolver().query(
                CallLog.Calls.CONTENT_URI, projection, null, null,
                CallLog.Calls.DATE + " DESC")) {

            if (cursor == null) {
                return new ArrayList<>();
            }

            int numberIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER);
            int durationIdx = cursor.getColumnIndex(CallLog.Calls.DURATION);
            int scanned = 0;

            while (cursor.moveToNext() && scanned < MAX_ROWS) {
                scanned++;
                String number = cursor.getString(numberIdx);
                String key = PhoneKey.of(number);
                if (key.isEmpty()) {
                    continue;
                }
                numbers.putIfAbsent(key, number);

                int[] count = counts.get(key);
                if (count == null) {
                    counts.put(key, new int[]{1});
                } else {
                    count[0]++;
                }

                long[] total = durations.get(key);
                long duration = cursor.getLong(durationIdx);
                if (total == null) {
                    durations.put(key, new long[]{duration});
                } else {
                    total[0] += duration;
                }
            }
        } catch (SecurityException e) {
            return new ArrayList<>();
        }

        ContactNameIndex names = ContactNameIndex.load(context);
        List<TopContact> people = new ArrayList<>();
        for (Map.Entry<String, int[]> entry : counts.entrySet()) {
            String key = entry.getKey();
            long[] total = durations.get(key);
            String number = numbers.get(key);
            people.add(new TopContact(names.nameFor(number), number,
                    entry.getValue()[0], total == null ? 0 : total[0]));
        }

        people.sort(sort == Sort.DURATION
                ? Comparator.comparingLong(TopContact::getTotalSeconds).reversed()
                : Comparator.comparingInt(TopContact::getCallCount).reversed());
        return people;
    }
}
