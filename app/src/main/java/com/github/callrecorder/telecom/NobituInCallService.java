package com.github.callrecorder.telecom;

import android.app.Notification;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.telecom.Call;
import android.telecom.InCallService;

import java.util.HashMap;
import java.util.Map;

import com.github.callrecorder.contact.ContactResolver;
import com.github.callrecorder.ui.callscreen.CallScreenNotifier;
import com.github.callrecorder.ui.callscreen.InCallActivity;
import com.github.callrecorder.util.LogStore;

public class NobituInCallService extends InCallService {

    private final Map<String, String> names = new HashMap<>();
    private boolean foreground;
    private boolean routeChecked;
    private CallRinger ringer;

    @Override
    public void onCallAdded(Call call) {
        super.onCallAdded(call);
        CallManager.attach(this);

        String number = numberOf(call);
        String name = nameOf(number);
        LogStore.init(this);
        LogStore.append("InCallService bound for " + number + " state " + call.getState());

        if (call.getState() == Call.STATE_RINGING) {
            CallScreenNotifier.show(this, name, number, true);
            if (!CallManager.hasCalls()) {
                ringer().start();
            }
        }
        CallManager.add(call);
        startActivity(InCallActivity.intent(this, name, number));
    }

    @Override
    public void onCallRemoved(Call call) {
        super.onCallRemoved(call);
        CallManager.remove(call);
        if (!CallManager.hasCalls()) {
            LogStore.append("Last call removed, closing the call screen");
            ringer().stop();
            stopOngoing();
            routeChecked = false;
            CallScreenNotifier.cancel(this);
            CallManager.detach();
            InCallActivity.closeIfOpen();
        }
    }

    @Override
    public void onCallAudioStateChanged(android.telecom.CallAudioState audioState) {
        super.onCallAudioStateChanged(audioState);
        // Calls start on the earpiece; some devices default to the speaker otherwise.
        if (!routeChecked && CallManager.hasCalls()) {
            routeChecked = true;
            if (audioState.getRoute() == android.telecom.CallAudioState.ROUTE_SPEAKER) {
                setAudioRoute(android.telecom.CallAudioState.ROUTE_WIRED_OR_EARPIECE);
            }
        }
        refreshNotification();
        CallManager.audioStateChanged();
    }

    /** Keeps the ongoing-call notification in sync with the primary call. */
    void refreshNotification() {
        Call call = CallManager.primary();
        if (call == null || call.getState() != Call.STATE_RINGING) {
            ringer().stop();
        }
        if (call == null || call.getState() == Call.STATE_DISCONNECTED) {
            return;
        }
        if (call.getState() == Call.STATE_RINGING) {
            // The incoming-call notification is already showing.
            return;
        }

        String number = numberOf(call);
        String name = CallManager.isConference(call) ? "Conference call" : nameOf(number);
        long connectedAt = call.getState() == Call.STATE_ACTIVE
                ? call.getDetails().getConnectTimeMillis() : 0;
        Notification notification = CallScreenNotifier.ongoing(
                this, name, number, stateLabel(call.getState()), connectedAt,
                CallManager.isMuted(), call.getState() == Call.STATE_HOLDING,
                CallManager.canHold() || call.getState() == Call.STATE_HOLDING);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(CallScreenNotifier.NOTIFICATION_ID, notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL);
            } else {
                startForeground(CallScreenNotifier.NOTIFICATION_ID, notification);
            }
            foreground = true;
        } catch (RuntimeException e) {
            LogStore.append("Ongoing call notification failed: " + e.getMessage());
        }
    }

    private CallRinger ringer() {
        if (ringer == null) {
            ringer = new CallRinger(this);
        }
        return ringer;
    }

    private void stopOngoing() {
        if (foreground) {
            stopForeground(STOP_FOREGROUND_REMOVE);
            foreground = false;
        }
    }

    private String nameOf(String number) {
        String name = names.get(number);
        if (name == null) {
            name = ContactResolver.getContactName(this, number);
            names.put(number, name);
        }
        return name;
    }

    private static String stateLabel(int state) {
        switch (state) {
            case Call.STATE_DIALING:
            case Call.STATE_CONNECTING:
                return "Calling…";
            case Call.STATE_HOLDING:
                return "On hold";
            default:
                return "Ongoing call";
        }
    }

    private static String numberOf(Call call) {
        if (call.getDetails() == null || call.getDetails().getHandle() == null) {
            return "";
        }
        return call.getDetails().getHandle().getSchemeSpecificPart();
    }
}
