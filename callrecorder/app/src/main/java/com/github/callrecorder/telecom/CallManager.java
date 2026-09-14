package com.github.callrecorder.telecom;

import android.telecom.Call;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class CallManager {

    public interface Listener {
        void onCallStateChanged(int state);
        void onCallRemoved();
    }

    private static Call activeCall;
    private static final List<Listener> listeners = new CopyOnWriteArrayList<>();

    private static final Call.Callback CALL_CALLBACK = new Call.Callback() {
        @Override
        public void onStateChanged(Call call, int state) {
            for (Listener listener : listeners) {
                listener.onCallStateChanged(state);
            }
        }
    };

    public static void setActiveCall(Call call) {
        if (activeCall != null) {
            activeCall.unregisterCallback(CALL_CALLBACK);
        }
        activeCall = call;
        if (activeCall != null) {
            activeCall.registerCallback(CALL_CALLBACK);
        }
    }

    public static void clearActiveCall() {
        if (activeCall != null) {
            activeCall.unregisterCallback(CALL_CALLBACK);
        }
        activeCall = null;
        for (Listener listener : listeners) {
            listener.onCallRemoved();
        }
    }

    public static Call getActiveCall() {
        return activeCall;
    }

    public static void addListener(Listener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    public static void answer() {
        if (activeCall != null) {
            activeCall.answer(0);
        }
    }

    public static void reject() {
        if (activeCall != null) {
            activeCall.reject(false, null);
        }
    }

    public static void hangup() {
        if (activeCall != null) {
            activeCall.disconnect();
        }
    }

    public static String getNumber() {
        if (activeCall == null || activeCall.getDetails() == null || activeCall.getDetails().getHandle() == null) {
            return null;
        }
        return activeCall.getDetails().getHandle().getSchemeSpecificPart();
    }

    public static int getState() {
        return activeCall == null ? -1 : activeCall.getState();
    }

    public static boolean isRinging() {
        return getState() == Call.STATE_RINGING;
    }
}
