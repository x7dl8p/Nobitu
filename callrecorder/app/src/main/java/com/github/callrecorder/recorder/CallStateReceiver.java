package com.github.callrecorder.recorder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.telephony.TelephonyManager;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import rikka.shizuku.Shizuku;
import com.github.callrecorder.contact.ContactResolver;
import com.github.callrecorder.shell.ShellManager;

public class CallStateReceiver extends BroadcastReceiver {
    private static final String TAG = "CallStateReceiver";
    
    private static String savedNumber = "Unknown";
    private static boolean isRecordingActive = false;

    public interface CallStateListener {
        void onCallStateChanged(String state, String number, String logMessage);
    }

    private static CallStateListener stateListener = null;

    public static void setListener(CallStateListener listener) {
        stateListener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null) return;

        if (action.equals(Intent.ACTION_NEW_OUTGOING_CALL)) {
            String number = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER);
            if (number != null && !number.isEmpty()) {
                savedNumber = number;
            }
            Log.d(TAG, "Outgoing call detected: " + savedNumber);
            notifyListener("OUTGOING", savedNumber, "Outgoing call initiated: " + savedNumber);
            return;
        }

        if (action.equals(TelephonyManager.ACTION_PHONE_STATE_CHANGED)) {
            String stateStr = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
            String incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
            
            if (incomingNumber != null && !incomingNumber.isEmpty()) {
                savedNumber = incomingNumber;
            }

            Log.d(TAG, "Phone state changed: " + stateStr + " | incomingNumber: " + incomingNumber);

            if (TelephonyManager.EXTRA_STATE_RINGING.equals(stateStr)) {
                notifyListener("RINGING", savedNumber, "Phone ringing: " + savedNumber);
                autoStartRecording(context);
            } else if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(stateStr)) {
                notifyListener("OFFHOOK", savedNumber, "Call offhook (connected): " + savedNumber);
                autoStartRecording(context);
            } else if (TelephonyManager.EXTRA_STATE_IDLE.equals(stateStr)) {
                notifyListener("IDLE", savedNumber, "Call idle (ended)");
                autoStopRecording(context);
            }
        }
    }

    private void notifyListener(String state, String number, String msg) {
        if (stateListener != null) {
            stateListener.onCallStateChanged(state, number, msg);
        }
    }

    private static synchronized void autoStartRecording(Context context) {
        if (isRecordingActive) return;
        try {
            if (Shizuku.pingBinder()) {
                Log.d(TAG, "Auto-starting recording via shell...");
                String result = ShellManager.startRecording();
                Log.d(TAG, "Start recording result: " + result);
                if (result.contains("SUCCESS")) {
                    isRecordingActive = true;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to auto-start recording", e);
        }
    }

    private static synchronized void autoStopRecording(Context context) {
        if (!isRecordingActive) return;
        try {
            if (Shizuku.pingBinder()) {
                Log.d(TAG, "Auto-stopping recording via shell...");
                
                String name = ContactResolver.getContactName(context, savedNumber);
                name = name.replaceAll("[\\\\/:*?\"<>|]", "_");
                String dateStr = new SimpleDateFormat("dd-MM-yyyy_HH-mm-ss", Locale.US).format(new Date());
                String finalName = name + "_" + dateStr + ".wav";
                
                SharedPreferences prefs = context.getSharedPreferences("CallRecorderPrefs", Context.MODE_PRIVATE);
                String saveFolder = prefs.getString("save_folder", "/sdcard/CallRecordings");

                String result = ShellManager.stopRecording(saveFolder, finalName);
                Log.d(TAG, "Stop recording result: " + result);
                
                isRecordingActive = false;
                savedNumber = "Unknown"; // reset
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to auto-stop recording", e);
        }
    }
}
