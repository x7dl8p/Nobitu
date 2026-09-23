package com.github.callrecorder.ui.calls;

public class TopContact {

    private final String name;
    private final String number;
    private final int callCount;
    private final long totalSeconds;

    public TopContact(String name, String number, int callCount, long totalSeconds) {
        this.name = name;
        this.number = number;
        this.callCount = callCount;
        this.totalSeconds = totalSeconds;
    }

    public String getNumber() {
        return number;
    }

    public String getDisplayName() {
        return name == null || name.trim().isEmpty() ? number : name;
    }

    public int getCallCount() {
        return callCount;
    }

    public long getTotalSeconds() {
        return totalSeconds;
    }
}
