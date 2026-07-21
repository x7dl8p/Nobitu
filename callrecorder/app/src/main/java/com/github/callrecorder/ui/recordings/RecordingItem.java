package com.github.callrecorder.ui.recordings;

import java.io.File;

public class RecordingItem {
    private final File file;
    private final String callerName;
    private final String dateString;
    private final String details;

    public RecordingItem(File file, String callerName, String dateString, String details) {
        this.file = file;
        this.callerName = callerName;
        this.dateString = dateString;
        this.details = details;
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

    public String getDetails() {
        return details;
    }
}
