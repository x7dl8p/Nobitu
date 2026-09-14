package com.github.callrecorder.telecom;

import android.content.Intent;
import android.telecom.Call;
import android.telecom.InCallService;
import android.util.Log;

import com.github.callrecorder.contact.ContactResolver;

public class NobituInCallService extends InCallService implements CallManager.Listener {

    private static final String TAG = "NobituInCallService";

    private static NobituInCallService instance;
    private CallNotificationManager notifications;

    public static NobituInCallService getInstance() {
        return instance;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        notifications = new CallNotificationManager(this);
        CallManager.addListener(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        CallManager.removeListener(this);
        if (instance == this) {
            instance = null;
        }
    }

    @Override
    public void onCallAdded(Call call) {
        super.onCallAdded(call);
        CallManager.setActiveCall(call);
        Log.d(TAG, "onCallAdded state=" + call.getState());
        publish(call.getState());
        launchUi(call.getState());
    }

    @Override
    public void onCallRemoved(Call call) {
        super.onCallRemoved(call);
        notifications.cancel();
        CallManager.clearActiveCall();
    }

    @Override
    public void onCallStateChanged(int state) {
        publish(state);
    }

    @Override
    public void onCallRemoved() {
        notifications.cancel();
    }

    private void publish(int state) {
        String number = CallManager.getNumber();
        String displayName = number == null
                ? "Unknown"
                : ContactResolver.getContactName(this, number);

        if (state == Call.STATE_RINGING) {
            notifications.showIncoming(displayName, number);
        } else if (state == Call.STATE_DISCONNECTED || state == Call.STATE_DISCONNECTING) {
            notifications.cancel();
        } else {
            notifications.showOngoing(displayName, number);
        }
    }

    private void launchUi(int state) {
        if (state == Call.STATE_RINGING && !notifications.canUseFullScreenIntent()) {
            Log.w(TAG, "Full screen intent not permitted, relying on heads-up notification");
        }
        Intent intent = new Intent(this, InCallActivity.class);
        intent.setAction(InCallActivity.ACTION_SHOW);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Log.w(TAG, "Direct activity launch blocked, notification will carry the UI", e);
        }
    }
}
