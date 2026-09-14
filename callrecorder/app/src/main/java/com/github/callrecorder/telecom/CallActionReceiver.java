package com.github.callrecorder.telecom;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class CallActionReceiver extends BroadcastReceiver {

    public static final String ACTION_DECLINE = "com.github.callrecorder.action.DECLINE_CALL";
    public static final String ACTION_HANGUP = "com.github.callrecorder.action.HANGUP_CALL";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent == null ? null : intent.getAction();
        if (ACTION_DECLINE.equals(action)) {
            CallManager.reject();
        } else if (ACTION_HANGUP.equals(action)) {
            CallManager.hangup();
        }
    }
}
