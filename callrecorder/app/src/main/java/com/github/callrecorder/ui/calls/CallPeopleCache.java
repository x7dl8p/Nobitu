package com.github.callrecorder.ui.calls;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class CallPeopleCache {

    private static final String TAG = "CallPeopleCache";
    private static final String FILE_NAME = "calls_cache.tsv";
    private static final int MAX_ROWS = 200;

    private CallPeopleCache() {}

    public static synchronized List<CallPerson> read(Context context) {
        List<CallPerson> people = new ArrayList<>();
        File file = cacheFile(context);
        if (!file.exists()) {
            return people;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null && people.size() < MAX_ROWS) {
                CallPerson person = parse(line);
                if (person != null) {
                    people.add(person);
                }
            }
        } catch (IOException e) {
            Log.w(TAG, "Failed to read cache", e);
            return new ArrayList<>();
        }
        return people;
    }

    public static synchronized void write(Context context, List<CallPerson> people) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(cacheFile(context), false))) {
            int count = Math.min(people.size(), MAX_ROWS);
            for (int i = 0; i < count; i++) {
                writer.write(format(people.get(i)));
                writer.write("\n");
            }
        } catch (IOException e) {
            Log.w(TAG, "Failed to write cache", e);
        }
    }

    private static String format(CallPerson person) {
        return clean(person.getName()) + "\t"
                + clean(person.getNumber()) + "\t"
                + person.getLastCallMs() + "\t"
                + person.getLastCallType() + "\t"
                + person.getCallCount();
    }

    private static CallPerson parse(String line) {
        String[] parts = line.split("\t", -1);
        if (parts.length < 5) {
            return null;
        }
        try {
            String name = parts[0].isEmpty() ? null : parts[0];
            return new CallPerson(name, parts[1], Long.parseLong(parts[2]),
                    Integer.parseInt(parts[3]), Integer.parseInt(parts[4]));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.replace("\t", " ").replace("\n", " ");
    }

    private static File cacheFile(Context context) {
        return new File(context.getApplicationContext().getFilesDir(), FILE_NAME);
    }
}
