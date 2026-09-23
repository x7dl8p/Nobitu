package com.github.callrecorder.ui.calls;

public class CallHistoryItem {

    public static final int TYPE_INCOMING = 1;
    public static final int TYPE_OUTGOING = 2;
    public static final int TYPE_MISSED = 3;

    private final String number;
    private final int callType;
    private final long timestampMs;
    private final long durationSec;

    public CallHistoryItem(String number, int callType, long timestampMs, long durationSec) {
        this.number = number;
        this.callType = callType;
        this.timestampMs = timestampMs;
        this.durationSec = durationSec;
    }

    public String getNumber() {
        return number;
    }

    public int getCallType() {
        return callType;
    }

    public long getTimestampMs() {
        return timestampMs;
    }

    public long getDurationSec() {
        return durationSec;
    }
}
