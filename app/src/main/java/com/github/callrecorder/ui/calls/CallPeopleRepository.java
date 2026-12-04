package com.github.callrecorder.ui.calls;

import android.content.Context;

import com.github.callrecorder.contact.ContactNameIndex;
import com.github.callrecorder.util.PhoneKey;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CallPeopleRepository {

    /** Call log rows read for a full history; covers months of calls for most people. */
    public static final int FULL_SCAN = 2000;

    public static List<CallPerson> loadPeople(Context context, int scanLimit) {
        List<CallHistoryItem> raw = CallHistoryRepository.loadRecent(context, scanLimit);
        ContactNameIndex names = ContactNameIndex.load(context);

        Map<String, CallPerson> byKey = new LinkedHashMap<>();
        Map<String, Integer> counts = new LinkedHashMap<>();

        for (CallHistoryItem item : raw) {
            String key = normalize(item.getNumber());
            if (key.isEmpty()) {
                continue;
            }
            Integer seen = counts.get(key);
            counts.put(key, seen == null ? 1 : seen + 1);

            CallPerson existing = byKey.get(key);
            if (existing == null || item.getTimestampMs() > existing.getLastCallMs()) {
                byKey.put(key, new CallPerson(names.nameFor(item.getNumber()), item.getNumber(),
                        item.getTimestampMs(), item.getCallType(), 0));
            }
        }

        List<CallPerson> people = new ArrayList<>();
        for (Map.Entry<String, CallPerson> entry : byKey.entrySet()) {
            CallPerson base = entry.getValue();
            Integer count = counts.get(entry.getKey());
            people.add(new CallPerson(base.getName(), base.getNumber(),
                    base.getLastCallMs(), base.getLastCallType(), count == null ? 1 : count));
        }

        people.sort(Comparator.comparingLong(CallPerson::getLastCallMs).reversed());
        return people;
    }

    /** Newest call time already reflected in {@code people}, or 0 when there is none. */
    public static long newestCallMs(List<CallPerson> people) {
        long newest = 0;
        for (CallPerson person : people) {
            newest = Math.max(newest, person.getLastCallMs());
        }
        return newest;
    }

    /**
     * Folds calls made since the last load into the people already known, so the full call log
     * does not have to be read again. Counts grow by the number of new calls.
     */
    public static List<CallPerson> applyNewCalls(Context context, List<CallPerson> known,
            List<CallHistoryItem> newCalls) {
        if (newCalls.isEmpty()) {
            return known;
        }
        ContactNameIndex names = ContactNameIndex.load(context);
        Map<String, CallPerson> byKey = new LinkedHashMap<>();
        for (CallPerson person : known) {
            byKey.put(normalize(person.getNumber()), person);
        }
        // Oldest first so the final entry per person is the latest call.
        for (int i = newCalls.size() - 1; i >= 0; i--) {
            CallHistoryItem call = newCalls.get(i);
            String key = normalize(call.getNumber());
            if (key.isEmpty()) {
                continue;
            }
            CallPerson old = byKey.get(key);
            String name = old != null ? old.getName() : names.nameFor(call.getNumber());
            int count = old == null ? 1 : old.getCallCount() + 1;
            byKey.put(key, new CallPerson(name, call.getNumber(), call.getTimestampMs(),
                    call.getCallType(), count));
        }
        List<CallPerson> merged = new ArrayList<>(byKey.values());
        merged.sort(Comparator.comparingLong(CallPerson::getLastCallMs).reversed());
        return merged;
    }

    public static List<CallPerson> withMissingPins(Context context, List<CallPerson> people,
                                                   List<String> pinnedOrder) {
        List<CallPerson> result = new ArrayList<>(people);
        ContactNameIndex names = ContactNameIndex.load(context);
        for (String key : pinnedOrder) {
            if (key == null || key.isEmpty()) {
                continue;
            }
            boolean present = false;
            for (CallPerson person : people) {
                if (normalize(person.getNumber()).equals(key)) {
                    present = true;
                    break;
                }
            }
            if (!present) {
                result.add(new CallPerson(names.nameFor(key), key, 0L,
                        CallHistoryItem.TYPE_INCOMING, 0));
            }
        }
        return result;
    }

    public static List<CallPerson> applyPinning(List<CallPerson> people, List<String> pinnedOrder) {
        List<CallPerson> pinned = new ArrayList<>();
        List<CallPerson> rest = new ArrayList<>();

        for (CallPerson person : people) {
            if (pinnedOrder.contains(normalize(person.getNumber()))) {
                person.setPinned(true);
                pinned.add(person);
            } else {
                person.setPinned(false);
                rest.add(person);
            }
        }

        pinned.sort(Comparator.comparingInt(p -> pinnedOrder.indexOf(normalize(p.getNumber()))));

        List<CallPerson> ordered = new ArrayList<>(pinned);
        ordered.addAll(rest);
        return ordered;
    }

    /** Call history per number, keyed by {@link #normalize}. Reads the call log; call off the UI thread. */
    public static Map<String, CallPerson> statsByNumber(Context context) {
        Map<String, CallPerson> stats = new java.util.HashMap<>();
        if (context.checkSelfPermission(android.Manifest.permission.READ_CALL_LOG)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            return stats;
        }
        for (CallPerson person : loadPeople(context, FULL_SCAN)) {
            stats.put(normalize(person.getNumber()), person);
        }
        return stats;
    }

    public static String normalize(String number) {
        return PhoneKey.of(number);
    }
}
