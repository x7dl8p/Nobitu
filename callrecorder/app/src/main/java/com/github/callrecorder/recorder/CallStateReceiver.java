package com.github.callrecorder.recorder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import rikka.shizuku.Shizuku;
import com.github.callrecorder.contact.ContactResolver;
import com.github.callrecorder.shell.ShellManager;
import com.github.callrecorder.util.LogStore;

public class CallStateReceiver extends BroadcastReceiver {
    private static final String TAG = "CallStateReceiver";
    
    private static String savedNumber = "Unknown";
    private static boolean isRecordingActive = false;

    public interface CallStateListener {
        void onCallStateChanged(String state, String number, String logMessage);
    }

    private static boolean isOutgoingCall = false;
    private static CallStateListener stateListener = null;

    public static void setListener(CallStateListener listener) {
        stateListener = listener;
    }

    private static void toast(Context context, String message) {
        LogStore.append(message);
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(context.getApplicationContext(), message, Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        LogStore.init(context);
        String action = intent.getAction();
        if (action == null) return;

        if (action.equals(Intent.ACTION_NEW_OUTGOING_CALL)) {
            String number = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER);
            if (number != null && !number.isEmpty()) {
                savedNumber = number;
            }
            isOutgoingCall = true;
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
                isOutgoingCall = false;
                notifyListener("RINGING", savedNumber, "Phone ringing: " + savedNumber);
            } else if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(stateStr)) {
                notifyListener("OFFHOOK", savedNumber, "Call connected: " + savedNumber);
                autoStartRecording(context);
            } else if (TelephonyManager.EXTRA_STATE_IDLE.equals(stateStr)) {
                notifyListener("IDLE", savedNumber, "Call ended");
                autoStopRecording(context);
            }
        }
    }

    private void notifyListener(String state, String number, String msg) {
        LogStore.append(msg);
        if (stateListener != null) {
            stateListener.onCallStateChanged(state, number, msg);
        }
    }

    private static synchronized void autoStartRecording(Context context) {
        if (isRecordingActive) return;
        try {
            SharedPreferences prefs = context.getSharedPreferences("CallRecorderPrefs", Context.MODE_PRIVATE);
            boolean recordingEnabled = prefs.getBoolean("recording_enabled", true);
            if (!recordingEnabled) {
                Log.d(TAG, "Recording disabled in settings. Skipping.");
                return;
            }

            if (isOutgoingCall) {
                if (!prefs.getBoolean("auto_outgoing", true)) {
                    Log.d(TAG, "Auto-record outgoing calls disabled. Skipping.");
                    return;
                }
            } else {
                if (!prefs.getBoolean("auto_incoming", true)) {
                    Log.d(TAG, "Auto-record incoming calls disabled. Skipping.");
                    return;
                }
            }

            java.util.Set<String> ignored = prefs.getStringSet("ignored_numbers", new java.util.HashSet<>());
            if (savedNumber != null && !savedNumber.equals("Unknown")) {
                String cleanSaved = savedNumber.replaceAll("[^0-9]", "");
                for (String ign : ignored) {
                    String cleanIgn = ign.replaceAll("[^0-9]", "");
                    if (cleanSaved.equals(cleanIgn) || (cleanSaved.length() > 6 && cleanIgn.length() > 6 && 
                            (cleanSaved.endsWith(cleanIgn) || cleanIgn.endsWith(cleanSaved)))) {
                        Log.d(TAG, "Call number " + savedNumber + " is ignored. Skipping recording.");
                        return;
                    }
                }
            }

            if (Shizuku.pingBinder()) {
                if (stateListener != null) {
                    stateListener.onCallStateChanged("STARTING", savedNumber, "Auto-starting recording for: " + savedNumber);
                }
                Log.d(TAG, "Auto-starting recording via shell...");
                RecordingService.start(context, savedNumber);

                String result = ShellManager.startRecording();
                Log.d(TAG, "Start recording result: " + result);
                if (result.contains("SUCCESS")) {
                    isRecordingActive = true;
                    toast(context, "Recording started");
                    if (stateListener != null) {
                        stateListener.onCallStateChanged("STARTED", savedNumber, "Call recording active.");
                    }
                } else {
                    RecordingService.stop(context);
                    toast(context, "Recording failed");
                    if (stateListener != null) {
                        stateListener.onCallStateChanged("ERROR", savedNumber, "Failed to start: " + result);
                    }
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
                if (stateListener != null) {
                    stateListener.onCallStateChanged("STOPPING", savedNumber, "Stopping and saving recording...");
                }
                
                String name = ContactResolver.getContactName(context, savedNumber);
                name = name.replaceAll("[\\\\/:*?\"<>|]", "_");
                String dateStr = new SimpleDateFormat("dd-MM-yyyy_HH-mm-ss", Locale.US).format(new Date());
                
                SharedPreferences prefs = context.getSharedPreferences("CallRecorderPrefs", Context.MODE_PRIVATE);
                String template = prefs.getString("filename_template", "{date}_{direction}_{phone_number}");
                String directionStr = isOutgoingCall ? "Outgoing" : "Incoming";

                String finalName = template
                        .replace("{name}", name)
                        .replace("{date}", dateStr)
                        .replace("{direction}", directionStr)
                        .replace("{phone_number}", savedNumber);

                finalName = finalName.replaceAll("[\\\\/:*?\"<>|]", "_") + ".wav";
                String saveFolder = prefs.getString("save_folder", "/sdcard/CallRecordings");

                String result = ShellManager.stopRecording(saveFolder, finalName);
                Log.d(TAG, "Stop recording result: " + result);
                
                isRecordingActive = false;
                isOutgoingCall = false; // Reset direction state
                savedNumber = "Unknown"; // Reset number
                
                String fullPath = saveFolder + "/" + finalName;

                toast(context, "Recording saved");
                RecordingNotificationManager.showSavedNotification(context, fullPath, finalName);

                if (stateListener != null) {
                    stateListener.onCallStateChanged("SAVED", fullPath, "Saved file: " + finalName);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to auto-stop recording", e);
        } finally {
            isRecordingActive = false;
            RecordingService.stop(context);
        }
    }
}
