package com.github.callrecorder.ui.recordings;

import android.content.Context;

import com.github.callrecorder.contact.ContactResolver;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns a saved file's name, size and timestamp into the labels shown in the list. */
public final class RecordingLabels {

    /** 16 kHz, 16 bit, mono PCM. */
    private static final int BYTES_PER_SECOND = 32000;
    private static final Pattern FILE_DATE = Pattern.compile("\\d{2}-\\d{2}-\\d{4}_\\d{2}-\\d{2}-\\d{2}");
    private static final Pattern PHONE = Pattern.compile("\\+?\\d[\\d -]{4,}\\d");
    private static final Map<String, String> CONTACT_NAMES = new ConcurrentHashMap<>();

    private RecordingLabels() {}

    public static RecordingItem build(Context context, File file, long sizeBytes, long modifiedSec) {
        long seconds = sizeBytes / BYTES_PER_SECOND;
        return new RecordingItem(file, caller(context, file.getName()),
                date(file.getName(), modifiedSec),
                String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60),
                modifiedSec * 1000);
    }

    private static String caller(Context context, String fileName) {
        String remainder = stripTags(fileName);
        if (remainder.isEmpty()) {
            return "Unknown Caller";
        }
        Matcher phone = PHONE.matcher(remainder);
        if (!phone.find()) {
            return remainder;
        }
        String number = phone.group().replaceAll("[ -]", "");
        String rest = (remainder.substring(0, phone.start()) + " " + remainder.substring(phone.end()))
                .replaceAll("\\s+", " ").trim();
        if (!rest.isEmpty()) {
            return rest;
        }
        String name = CONTACT_NAMES.get(number);
        if (name == null) {
            name = ContactResolver.getContactName(context, number);
            CONTACT_NAMES.put(number, name);
        }
        return name;
    }

    private static String date(String fileName, long modifiedSec) {
        SimpleDateFormat display = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US);
        Matcher matcher = FILE_DATE.matcher(fileName);
        if (matcher.find()) {
            try {
                Date parsed = new SimpleDateFormat("dd-MM-yyyy_HH-mm-ss", Locale.US)
                        .parse(matcher.group());
                if (parsed != null) {
                    return display.format(parsed);
                }
            } catch (java.text.ParseException ignored) {
                // Fall back to the modified time below.
            }
        }
        return modifiedSec > 0 ? display.format(new Date(modifiedSec * 1000)) : "";
    }

    private static String stripTags(String fileName) {
        String base = fileName.endsWith(".wav")
                ? fileName.substring(0, fileName.length() - 4) : fileName;
        return FILE_DATE.matcher(base).replaceAll(" ")
                .replaceAll("(?i)(incoming|outgoing)", " ")
                .replace('_', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }
}
