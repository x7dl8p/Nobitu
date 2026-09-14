package com.github.callrecorder.ui.recordings;

import java.io.File;
import java.io.Serializable;

public class RecordingItem implements Serializable {
    private final File file;
    private final String callerName;
    private final String dateString;
    private final String duration;
    private final long timestampMs;

    public RecordingItem(File file, String callerName, String dateString,
                         String duration, long timestampMs) {
        this.file = file;
        this.callerName = callerName;
        this.dateString = dateString;
        this.duration = duration;
        this.timestampMs = timestampMs;
    }

    public File getFile() {
        return file;
    }

    public String getCallerName() {
        return callerName;
    }

    public String getDateString() {
        return dateString;
    }

    public String getDuration() {
        return duration;
    }

    public long getTimestampMs() {
        return timestampMs;
    }
}
