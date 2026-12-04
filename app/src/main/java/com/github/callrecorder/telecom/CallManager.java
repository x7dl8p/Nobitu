package com.github.callrecorder.telecom;

import android.telecom.Call;
import android.telecom.InCallService;
import android.telecom.VideoProfile;

import java.util.ArrayList;
import java.util.List;

import com.github.callrecorder.util.LogStore;

public final class CallManager {

    public interface Listener {
        void onCallsChanged();
    }

    private static final List<Call> calls = new ArrayList<>();
    private static InCallService service;
    private static Listener listener;

    private static final Call.Callback CALLBACK = new Call.Callback() {
        @Override
        public void onStateChanged(Call call, int state) {
            notifyListener();
        }

        @Override
        public void onDetailsChanged(Call call, Call.Details details) {
            LogStore.append("Call capabilities: "
                    + Call.Details.capabilitiesToString(details.getCallCapabilities()));
            notifyListener();
        }
    };

    private CallManager() {}

    public static void attach(InCallService inCallService) {
        service = inCallService;
    }

    public static void detach() {
        service = null;
    }

    public static void setListener(Listener value) {
        listener = value;
    }

    public static void clearListener(Listener value) {
        if (listener == value) {
            listener = null;
        }
    }

    public static void add(Call call) {
        if (!calls.contains(call)) {
            call.registerCallback(CALLBACK);
            calls.add(call);
        }
        notifyListener();
    }

    public static void remove(Call call) {
        call.unregisterCallback(CALLBACK);
        calls.remove(call);
        notifyListener();
    }

    public static Call primary() {
        Call ringing = firstWithState(Call.STATE_RINGING);
        if (ringing != null) {
            return ringing;
        }
        Call conference = firstConference();
        if (conference != null) {
            return conference;
        }
        Call active = firstWithState(Call.STATE_ACTIVE);
        if (active != null) {
            return active;
        }
        return calls.isEmpty() ? null : calls.get(0);
    }

    public static Call secondary() {
        Call main = primary();
        for (Call call : calls) {
            if (call == main || call.getParent() != null) {
                continue;
            }
            return call;
        }
        return null;
    }

    public static boolean isConference(Call call) {
        return call != null
                && (!call.getChildren().isEmpty()
                        || call.getDetails().hasProperty(Call.Details.PROPERTY_CONFERENCE));
    }

    public static int conferenceSize() {
        Call call = primary();
        return call == null ? 0 : call.getChildren().size();
    }

    private static Call firstConference() {
        for (Call call : calls) {
            if (isConference(call) && call.getState() != Call.STATE_DISCONNECTED) {
                return call;
            }
        }
        return null;
    }

    public static boolean hasCalls() {
        return !calls.isEmpty();
    }

    public static void answer() {
        Call call = firstWithState(Call.STATE_RINGING);
        if (call != null) {
            call.answer(VideoProfile.STATE_AUDIO_ONLY);
        }
    }

    public static void reject() {
        Call call = firstWithState(Call.STATE_RINGING);
        if (call != null) {
            call.reject(false, null);
        }
    }

    public static void hangUp() {
        Call call = primary();
        if (call == null) {
            return;
        }
        if (call.getState() == Call.STATE_RINGING) {
            call.reject(false, null);
        } else {
            call.disconnect();
        }
    }

    public static void setHold(boolean hold) {
        Call call = primary();
        if (call == null) {
            return;
        }
        if (hold) {
            call.hold();
        } else {
            call.unhold();
        }
    }

    public static void startDtmf(char digit) {
        Call call = primary();
        if (call != null) {
            call.playDtmfTone(digit);
        }
    }

    public static void stopDtmf() {
        Call call = primary();
        if (call != null) {
            call.stopDtmfTone();
        }
    }

    public static boolean canMerge() {
        Call call = primary();
        if (call == null || isConference(call)) {
            return false;
        }
        if (call.getDetails().can(Call.Details.CAPABILITY_MERGE_CONFERENCE)) {
            return true;
        }
        if (!call.getConferenceableCalls().isEmpty()) {
            return true;
        }
        // Some networks advertise only MANAGE_CONFERENCE while still accepting a merge
        // of one active and one held call.
        return call.getDetails().can(Call.Details.CAPABILITY_MANAGE_CONFERENCE)
                && firstWithState(Call.STATE_ACTIVE) != null
                && firstWithState(Call.STATE_HOLDING) != null;
    }

    public static void merge() {
        Call call = primary();
        if (call == null) {
            return;
        }
        List<Call> conferenceable = call.getConferenceableCalls();
        if (!conferenceable.isEmpty()) {
            call.conference(conferenceable.get(0));
            return;
        }
        if (call.getDetails().can(Call.Details.CAPABILITY_MERGE_CONFERENCE)) {
            call.mergeConference();
            return;
        }
        Call other = secondary();
        if (other != null) {
            call.conference(other);
        }
    }

    public static boolean canSwap() {
        Call call = primary();
        if (call != null && call.getDetails().can(Call.Details.CAPABILITY_SWAP_CONFERENCE)) {
            return true;
        }
        return firstWithState(Call.STATE_ACTIVE) != null
                && firstWithState(Call.STATE_HOLDING) != null;
    }

    public static boolean canHold() {
        Call call = primary();
        return call != null
                && call.getDetails().can(Call.Details.CAPABILITY_SUPPORT_HOLD)
                && call.getDetails().can(Call.Details.CAPABILITY_HOLD);
    }

    public static void swap() {
        Call call = primary();
        if (call != null && call.getDetails().can(Call.Details.CAPABILITY_SWAP_CONFERENCE)) {
            call.swapConference();
            return;
        }

        Call held = firstWithState(Call.STATE_HOLDING);
        if (held != null) {
            held.unhold();
        }
    }

    public static void setMuted(boolean muted) {
        if (service != null) {
            service.setMuted(muted);
        }
    }

    public static boolean isMuted() {
        return service != null && service.getCallAudioState() != null
                && service.getCallAudioState().isMuted();
    }

    public static boolean isSpeakerOn() {
        return service != null && service.getCallAudioState() != null
                && service.getCallAudioState().getRoute() == android.telecom.CallAudioState.ROUTE_SPEAKER;
    }

    public static void setSpeaker(boolean on) {
        if (service != null) {
            service.setAudioRoute(on
                    ? android.telecom.CallAudioState.ROUTE_SPEAKER
                    : android.telecom.CallAudioState.ROUTE_WIRED_OR_EARPIECE);
        }
    }

    /** Routes the current call can use (earpiece, speaker, wired headset, Bluetooth). */
    public static int supportedRoutes() {
        android.telecom.CallAudioState state = audioState();
        return state == null ? 0 : state.getSupportedRouteMask();
    }

    public static int currentRoute() {
        android.telecom.CallAudioState state = audioState();
        return state == null ? android.telecom.CallAudioState.ROUTE_EARPIECE : state.getRoute();
    }

    /** True when anything besides earpiece and speaker is available. */
    public static boolean hasExtraRoutes() {
        int extra = android.telecom.CallAudioState.ROUTE_BLUETOOTH
                | android.telecom.CallAudioState.ROUTE_WIRED_HEADSET;
        return (supportedRoutes() & extra) != 0;
    }

    public static java.util.Collection<android.bluetooth.BluetoothDevice> bluetoothDevices() {
        android.telecom.CallAudioState state = audioState();
        if (state == null || android.os.Build.VERSION.SDK_INT < 28) {
            return java.util.Collections.emptyList();
        }
        return state.getSupportedBluetoothDevices();
    }

    public static android.bluetooth.BluetoothDevice activeBluetoothDevice() {
        android.telecom.CallAudioState state = audioState();
        if (state == null || android.os.Build.VERSION.SDK_INT < 28) {
            return null;
        }
        return state.getActiveBluetoothDevice();
    }

    public static void setRoute(int route) {
        if (service != null) {
            service.setAudioRoute(route);
        }
    }

    public static void requestBluetoothDevice(android.bluetooth.BluetoothDevice device) {
        if (service != null && android.os.Build.VERSION.SDK_INT >= 28) {
            service.requestBluetoothAudio(device);
        }
    }

    public static void audioStateChanged() {
        notifyListener();
    }

    private static android.telecom.CallAudioState audioState() {
        return service == null ? null : service.getCallAudioState();
    }

    private static Call firstWithState(int state) {
        for (Call call : calls) {
            if (call.getState() == state) {
                return call;
            }
        }
        return null;
    }

    private static void notifyListener() {
        if (service instanceof NobituInCallService) {
            ((NobituInCallService) service).refreshNotification();
        }
        if (listener != null) {
            listener.onCallsChanged();
        }
    }
}
