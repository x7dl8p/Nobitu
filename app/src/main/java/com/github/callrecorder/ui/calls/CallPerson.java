package com.github.callrecorder.ui.calls;

public class CallPerson {

    private final String name;
    private final String number;
    private final long lastCallMs;
    private final int lastCallType;
    private final int callCount;
    private boolean pinned;

    public CallPerson(String name, String number, long lastCallMs, int lastCallType, int callCount) {
        this.name = name;
        this.number = number;
        this.lastCallMs = lastCallMs;
        this.lastCallType = lastCallType;
        this.callCount = callCount;
    }

    public String getName() {
        return name;
    }

    public String getNumber() {
        return number;
    }

    public String getDisplayName() {
        return name == null || name.trim().isEmpty() ? number : name;
    }

    public long getLastCallMs() {
        return lastCallMs;
    }

    public int getLastCallType() {
        return lastCallType;
    }

    public int getCallCount() {
        return callCount;
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }
}
