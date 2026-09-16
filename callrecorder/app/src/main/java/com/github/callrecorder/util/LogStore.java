package com.github.callrecorder.util;

import android.content.Context;
import android.util.Log;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LogStore {

    private static final String TAG = "LogStore";
    private static final String FILE_NAME = "nobitu.log";
    private static final long MAX_BYTES = 512 * 1024;
    private static final long KEEP_BYTES = 256 * 1024;

    private static final SimpleDateFormat STAMP =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);

    private static File logFile;

    public static synchronized void init(Context context) {
        if (logFile == null) {
            logFile = new File(context.getApplicationContext().getFilesDir(), FILE_NAME);
        }
    }

    public static synchronized void append(String message) {
        if (logFile == null || message == null) {
            return;
        }
        String line = "[" + STAMP.format(new Date()) + "] " + message + "\n";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
            writer.write(line);
        } catch (IOException e) {
            Log.e(TAG, "Failed to write log", e);
        }
        trimIfNeeded();
    }

    private static void trimIfNeeded() {
        if (logFile == null || logFile.length() <= MAX_BYTES) {
            return;
        }
        try (RandomAccessFile raf = new RandomAccessFile(logFile, "rw")) {
            long start = raf.length() - KEEP_BYTES;
            raf.seek(start);
            raf.readLine();
            byte[] tail = new byte[(int) (raf.length() - raf.getFilePointer())];
            raf.readFully(tail);
            raf.setLength(0);
            raf.seek(0);
            raf.write(tail);
        } catch (IOException e) {
            Log.e(TAG, "Failed to trim log", e);
        }
    }

    public static synchronized String read() {
        if (logFile == null || !logFile.exists()) {
            return "";
        }
        try (RandomAccessFile raf = new RandomAccessFile(logFile, "r")) {
            byte[] data = new byte[(int) raf.length()];
            raf.readFully(data);
            return new String(data, StandardCharsets.UTF_8);
        } catch (IOException e) {
            Log.e(TAG, "Failed to read log", e);
            return "";
        }
    }

    public static synchronized void clear() {
        if (logFile == null) {
            return;
        }
        try (FileWriter writer = new FileWriter(logFile, false)) {
            writer.write("");
        } catch (IOException e) {
            Log.e(TAG, "Failed to clear log", e);
        }
    }

    public static synchronized long sizeBytes() {
        return logFile == null || !logFile.exists() ? 0 : logFile.length();
    }

    private static long cachedLength = -1;
    private static long cachedModified = -1;
    private static int cachedLines = 0;

    public static synchronized int lineCount() {
        if (logFile == null || !logFile.exists()) {
            return 0;
        }
        long length = logFile.length();
        long modified = logFile.lastModified();
        if (length == cachedLength && modified == cachedModified) {
            return cachedLines;
        }

        int lines = 0;
        try (java.io.BufferedInputStream in =
                     new java.io.BufferedInputStream(new java.io.FileInputStream(logFile), 32768)) {
            byte[] buffer = new byte[32768];
            int read;
            while ((read = in.read(buffer)) > 0) {
                for (int i = 0; i < read; i++) {
                    if (buffer[i] == '\n') {
                        lines++;
                    }
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to count lines", e);
            return cachedLines;
        }

        cachedLength = length;
        cachedModified = modified;
        cachedLines = lines;
        return lines;
    }

    public static synchronized String readTail(int maxBytes) {
        if (logFile == null || !logFile.exists()) {
            return "";
        }
        try (RandomAccessFile raf = new RandomAccessFile(logFile, "r")) {
            long length = raf.length();
            long start = Math.max(0, length - maxBytes);
            raf.seek(start);
            if (start > 0) {
                raf.readLine();
            }
            byte[] data = new byte[(int) (raf.length() - raf.getFilePointer())];
            raf.readFully(data);
            return new String(data, StandardCharsets.UTF_8);
        } catch (IOException e) {
            Log.e(TAG, "Failed to read tail", e);
            return "";
        }
    }

    public static File exportTo(File directory) {
        if (logFile == null || !logFile.exists()) {
            return null;
        }
        String name = "nobitu-logs-"
                + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".txt";
        File target = new File(directory, name);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(target, false))) {
            writer.write(read());
            return target;
        } catch (IOException e) {
            Log.e(TAG, "Failed to export log", e);
            return null;
        }
    }
}
