package com.github.callrecorder.ui.callscreen;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telecom.Call;

import com.github.callrecorder.telecom.CallManager;

/** Handles the hang-up, mute and hold buttons on the ongoing call notification. */
public class CallActionReceiver extends BroadcastReceiver {

    static final String ACTION_HANG_UP = "com.github.callrecorder.HANG_UP";
    static final String ACTION_MUTE = "com.github.callrecorder.TOGGLE_MUTE";
    static final String ACTION_HOLD = "com.github.callrecorder.TOGGLE_HOLD";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (ACTION_HANG_UP.equals(action)) {
            CallManager.hangUp();
        } else if (ACTION_MUTE.equals(action)) {
            CallManager.setMuted(!CallManager.isMuted());
        } else if (ACTION_HOLD.equals(action)) {
            Call call = CallManager.primary();
            CallManager.setHold(call == null || call.getState() != Call.STATE_HOLDING);
        }
    }
}
