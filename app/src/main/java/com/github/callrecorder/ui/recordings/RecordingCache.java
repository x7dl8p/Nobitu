package com.github.callrecorder.ui.recordings;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Remembers the last recordings list on disk so the screen can show it instantly on the next
 * launch while a fresh scan runs in the background.
 */
public final class RecordingCache {

    private static final String SEPARATOR = "\t";
    private static final int FIELDS = 5;

    private RecordingCache() {}

    public static List<RecordingItem> read(File cacheFile) {
        List<RecordingItem> items = new ArrayList<>();
        if (!cacheFile.isFile()) {
            return items;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(cacheFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(SEPARATOR, -1);
                if (parts.length != FIELDS) {
                    continue;
                }
                items.add(new RecordingItem(new File(parts[0]), parts[1], parts[2], parts[3],
                        Long.parseLong(parts[4])));
            }
        } catch (IOException | NumberFormatException e) {
            items.clear();
        }
        return items;
    }

    public static void write(File cacheFile, List<RecordingItem> items) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(cacheFile))) {
            for (RecordingItem item : items) {
                writer.write(String.join(SEPARATOR, item.getFile().getAbsolutePath(),
                        clean(item.getCallerName()), clean(item.getDateString()),
                        clean(item.getDuration()), String.valueOf(item.getTimestampMs())));
                writer.newLine();
            }
        } catch (IOException ignored) {
            // The cache is only an optimisation.
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.replace('\t', ' ').replace('\n', ' ');
    }
}
