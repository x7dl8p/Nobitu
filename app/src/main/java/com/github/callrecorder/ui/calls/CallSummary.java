package com.github.callrecorder.ui.calls;

import android.content.Context;
import android.text.format.DateUtils;

/** "Outgoing · Yesterday, 10:35 PM · 22 calls" for a number's call history. */
public final class CallSummary {

    private CallSummary() {}

    /** Null when the number has never called or been called. */
    public static String describe(Context context, CallPerson stats) {
        if (stats == null || stats.getLastCallMs() <= 0) return null;
        String type;
        switch (stats.getLastCallType()) {
            case CallHistoryItem.TYPE_OUTGOING: type = "Outgoing"; break;
            case CallHistoryItem.TYPE_MISSED: type = "Missed"; break;
            default: type = "Incoming"; break;
        }
        CharSequence when = DateUtils.getRelativeTimeSpanString(stats.getLastCallMs(),
                System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
        String time = DateUtils.formatDateTime(context, stats.getLastCallMs(), DateUtils.FORMAT_SHOW_TIME);
        int count = stats.getCallCount();
        return type + " · " + when + ", " + time + " · " + count + (count == 1 ? " call" : " calls");
    }
}
