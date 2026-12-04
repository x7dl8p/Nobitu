package com.github.callrecorder.recorder;

import com.github.callrecorder.util.Toasts;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.provider.CallLog;
import android.os.Handler;
import android.os.Looper;
import android.telephony.TelephonyManager;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import rikka.shizuku.Shizuku;
import com.github.callrecorder.contact.ContactResolver;
import com.github.callrecorder.shell.ShellManager;
import com.github.callrecorder.ui.recordings.RecordingLabels;
import com.github.callrecorder.ui.recordings.RecordingStore;
import com.github.callrecorder.util.LogStore;

public class CallStateReceiver extends BroadcastReceiver {
    private static final String TAG = "CallStateReceiver";
    
    private static String savedNumber = "Unknown";
    private static boolean isRecordingActive = false;
    private static String lastHandledState = "";
    private static long lastHandledAt = 0L;

    private static synchronized boolean isDuplicate(String state, String number) {
        String key = state + "|" + (number == null ? "" : number);
        long now = System.currentTimeMillis();
        if (key.equals(lastHandledState) && now - lastHandledAt < 3000) {
            return true;
        }
        lastHandledState = key;
        lastHandledAt = now;
        return false;
    }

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
                Toasts.show(context.getApplicationContext(), message));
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

            if (isDuplicate(stateStr, savedNumber)) {
                Log.d(TAG, "Duplicate broadcast ignored: " + stateStr);
                return;
            }

            if (TelephonyManager.EXTRA_STATE_RINGING.equals(stateStr)) {
                isOutgoingCall = false;
                notifyListener("RINGING", savedNumber, "Phone ringing: " + savedNumber);
            } else if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(stateStr)) {
                notifyListener("OFFHOOK", savedNumber, "Call connected: " + savedNumber);
                autoStartRecording(context);
            } else if (TelephonyManager.EXTRA_STATE_IDLE.equals(stateStr)) {
                notifyListener("IDLE", savedNumber, "Call ended");
                autoStopRecording(context, true);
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
                    toast(context, "Recording failed: " + result);
                    if (stateListener != null) {
                        stateListener.onCallStateChanged("ERROR", savedNumber, "Failed to start: " + result);
                    }
                }
            } else {
                toast(context, "Shizuku not running");
                if (stateListener != null) {
                    stateListener.onCallStateChanged("ERROR", savedNumber,
                            "Shizuku unavailable, recording skipped");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to auto-start recording", e);
        }
    }

    /** Starts recording now, mid-call, ignoring the auto-record settings. Blocks; run off the UI thread. */
    public static synchronized boolean startNow(Context context) {
        if (isRecordingActive) return true;
        if (!Shizuku.pingBinder()) {
            toast(context, "Shizuku not running");
            return false;
        }
        RecordingService.start(context, savedNumber);
        String result = ShellManager.startRecording();
        if (result.contains("SUCCESS")) {
            isRecordingActive = true;
            toast(context, "Recording started");
            return true;
        }
        RecordingService.stop(context);
        toast(context, "Recording failed");
        return false;
    }

    public static boolean isRecording() {
        return isRecordingActive;
    }

    /** Stops and saves the recording now, mid-call. Blocks on shell calls, so run it off the UI thread. */
    public static void stopNow(Context context) {
        autoStopRecording(context, false);
    }

    private static synchronized void autoStopRecording(Context context, boolean checkAnswered) {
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

                final String numberForCheck = savedNumber;
                isRecordingActive = false;
                if (checkAnswered) {
                    // Call is over; a manual mid-call stop keeps them for a restart.
                    isOutgoingCall = false;
                    savedNumber = "Unknown";
                }
                
                String fullPath = saveFolder + "/" + finalName;

                keepRecordingIfAnswered(context, numberForCheck, fullPath, finalName, checkAnswered);
                return;
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to auto-stop recording", e);
        } finally {
            isRecordingActive = false;
        }
        RecordingService.stop(context);
    }

    private static void keepRecordingIfAnswered(Context context, String number,
                                                String fullPath, String fileName,
                                                boolean checkAnswered) {
        final Context appContext = context.getApplicationContext();
        new Thread(() -> {
            int[] info = null;
            for (int attempt = 0; checkAnswered && attempt < 6 && info == null; attempt++) {
                try {
                    Thread.sleep(700);
                } catch (InterruptedException ignored) {
                    break;
                }
                info = lastCallInfo(appContext, number);
            }

            String skipReason = checkAnswered ? skipReason(info) : null;
            if (skipReason != null) {
                ShellManager.deleteFile(fullPath);
                toast(appContext, skipReason + ", not saved");
                Log.d(TAG, "Discarded recording (" + skipReason + "): " + fileName);
            } else {
                indexSavedRecording(appContext, fullPath);
                toast(appContext, "Recording saved");
                RecordingNotificationManager.showSavedNotification(appContext, fullPath, fileName);
                if (stateListener != null) {
                    stateListener.onCallStateChanged("SAVED", fullPath, "Saved file: " + fileName);
                }
            }

            RecordingService.stop(appContext);
        }).start();
    }

    /** Adds the new file to the local index so the list already has it when the toast shows. */
    private static void indexSavedRecording(Context context, String fullPath) {
        long[] stat = ShellManager.statFile(fullPath);
        if (stat == null) {
            return;
        }
        RecordingStore.get(context).upsert(
                RecordingLabels.build(context, new java.io.File(fullPath), stat[0], stat[1]));
    }

    private static String skipReason(int[] info) {
        if (info == null) {
            return null;
        }
        int type = info[0];
        int duration = info[1];

        if (type == CallLog.Calls.MISSED_TYPE) {
            return "Missed call";
        }
        if (type == CallLog.Calls.REJECTED_TYPE) {
            return "Call rejected";
        }
        if (type == CallLog.Calls.BLOCKED_TYPE) {
            return "Call blocked";
        }
        if (type == CallLog.Calls.ANSWERED_EXTERNALLY_TYPE) {
            return "Answered elsewhere";
        }
        if (duration == 0) {
            return "No answer";
        }
        return null;
    }

    private static int[] lastCallInfo(Context context, String number) {
        if (context.checkSelfPermission(android.Manifest.permission.READ_CALL_LOG)
                != PackageManager.PERMISSION_GRANTED) {
            return null;
        }

        String wanted = lastTenDigits(number);
        if (wanted.isEmpty()) {
            return null;
        }

        String[] projection = {CallLog.Calls.NUMBER, CallLog.Calls.DURATION,
                CallLog.Calls.DATE, CallLog.Calls.TYPE};
        try (Cursor cursor = context.getContentResolver().query(
                CallLog.Calls.CONTENT_URI, projection, null, null,
                CallLog.Calls.DATE + " DESC")) {

            if (cursor == null) {
                return null;
            }
            int numberIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER);
            int durationIdx = cursor.getColumnIndex(CallLog.Calls.DURATION);
            int dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE);
            int typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE);

            int scanned = 0;
            while (cursor.moveToNext() && scanned < 10) {
                scanned++;
                long date = cursor.getLong(dateIdx);
                if (System.currentTimeMillis() - date > 5 * 60 * 1000L) {
                    break;
                }
                if (lastTenDigits(cursor.getString(numberIdx)).equals(wanted)) {
                    return new int[]{cursor.getInt(typeIdx), cursor.getInt(durationIdx)};
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Call log lookup failed", e);
        }
        return null;
    }

    private static String lastTenDigits(String number) {
        if (number == null) {
            return "";
        }
        StringBuilder digits = new StringBuilder();
        for (char c : number.toCharArray()) {
            if (Character.isDigit(c)) {
                digits.append(c);
            }
        }
        String value = digits.toString();
        return value.length() > 10 ? value.substring(value.length() - 10) : value;
    }
}
