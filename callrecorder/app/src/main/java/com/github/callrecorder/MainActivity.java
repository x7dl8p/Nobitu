package com.github.callrecorder;

import static android.content.pm.PackageManager.PERMISSION_GRANTED;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import rikka.shizuku.Shizuku;
import com.github.callrecorder.contact.ContactResolver;
import com.github.callrecorder.databinding.MainActivityBinding;
import com.github.callrecorder.recorder.CallStateReceiver;
import com.github.callrecorder.shell.ShellManager;
import com.github.callrecorder.util.ApplicationUtils;

@SuppressLint({"SetTextI18n", "MissingPermission"})
public class MainActivity extends Activity implements CallStateReceiver.CallStateListener {

    private static final String TAG = "CallRecorderMainActivity";
    private static final int REQUEST_CODE_SHIZUKU = 100;
    private static final int REQUEST_CODE_PERMISSIONS = 200;
    private static final int REQUEST_CODE_FOLDER = 300;

    private MainActivityBinding binding;
    private final StringBuilder activityLog = new StringBuilder();
    private String saveFolder = "/sdcard/CallRecordings";
    private boolean isRecordingActive = false;
    private String currentCallNumber = "Unknown";
    private SharedPreferences prefs;

    // ─── Shizuku Listeners ────────────────────────────────────────────────────

    private final Shizuku.OnBinderReceivedListener BINDER_RECEIVED_LISTENER = () ->
            runOnUiThread(() -> {
                uiLog("Shizuku binder received.");
                if (Shizuku.isPreV11()) {
                    binding.text1.setText("Shizuku pre-v11 not supported");
                    updateShizukuIndicator(false);
                } else {
                    binding.text1.setText("Shizuku connected (v" + Shizuku.getVersion() + ")");
                    checkAndRequestShizukuPermission();
                }
            });

    private final Shizuku.OnBinderDeadListener BINDER_DEAD_LISTENER = () ->
            runOnUiThread(() -> {
                binding.text1.setText("Shizuku binder died");
                updateShizukuIndicator(false);
                updateServiceStatus("Service: Shizuku died");
            });

    private final Shizuku.OnRequestPermissionResultListener PERM_RESULT_LISTENER = (requestCode, grantResult) ->
            runOnUiThread(() -> {
                if (requestCode == REQUEST_CODE_SHIZUKU) {
                    if (grantResult == PERMISSION_GRANTED) {
                        uiLog("Shizuku permission GRANTED.");
                        updateShizukuIndicator(true);
                        updateServiceStatus("Service: Ready via Shell Wrapper");
                    } else {
                        uiLog("Shizuku permission DENIED.");
                        updateShizukuIndicator(false);
                    }
                }
            });

    // ─── Activity Lifecycle ───────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate | Process=" + ApplicationUtils.getProcessName());

        binding = MainActivityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = getSharedPreferences("CallRecorderPrefs", MODE_PRIVATE);
        saveFolder = prefs.getString("save_folder", "/sdcard/CallRecordings");

        binding.text2.setText(CallRecorderApplication.isSui() ? "Using Sui" : "Using Shizuku");
        binding.textSaveFolder.setText("Save folder: " + saveFolder);
        
        binding.btnBindService.setText("Shell Service Mode Active");
        binding.btnBindService.setEnabled(false);
        binding.btnForceRebind.setText("Check Status");
        binding.btnForceRebind.setOnClickListener(v -> checkShellStatus());

        // Buttons
        binding.btnGrantShizuku.setOnClickListener(v -> checkAndRequestShizukuPermission());
        binding.btnReqPermissions.setOnClickListener(v -> requestAppPermissions());
        binding.btnPickFolder.setOnClickListener(v -> pickSaveFolder());
        binding.btnStartRecording.setOnClickListener(v -> startRecordingManual());
        binding.btnStopRecording.setOnClickListener(v -> stopRecordingManual());
        binding.btnCopyLogs.setOnClickListener(v -> copyLogsToClipboard());
        binding.btnClearLogs.setOnClickListener(v -> clearLogs());

        // Register Shizuku listeners
        Shizuku.addBinderReceivedListenerSticky(BINDER_RECEIVED_LISTENER);
        Shizuku.addBinderDeadListener(BINDER_DEAD_LISTENER);
        Shizuku.addRequestPermissionResultListener(PERM_RESULT_LISTENER);

        // Register custom broadcast callback listener
        CallStateReceiver.setListener(this);

        uiLog("App started. Waiting for Shizuku...");
        requestAppPermissions();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Shizuku.removeBinderReceivedListener(BINDER_RECEIVED_LISTENER);
        Shizuku.removeBinderDeadListener(BINDER_DEAD_LISTENER);
        Shizuku.removeRequestPermissionResultListener(PERM_RESULT_LISTENER);
        CallStateReceiver.setListener(null);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_FOLDER && resultCode == RESULT_OK && data != null) {
            Uri treeUri = data.getData();
            if (treeUri != null) {
                getContentResolver().takePersistableUriPermission(
                        treeUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                );
                String path = treeUri.getPath();
                if (path != null && path.contains("primary:")) {
                    String relativePath = path.substring(path.indexOf("primary:") + 8);
                    saveFolder = "/sdcard/" + relativePath;
                } else if (path != null && path.contains("tree/")) {
                    String relativePath = path.substring(path.indexOf("tree/") + 5)
                            .replace("primary:", "");
                    saveFolder = "/sdcard/" + relativePath;
                } else {
                    saveFolder = "/sdcard/CallRecordings";
                }
                prefs.edit().putString("save_folder", saveFolder).apply();
                binding.textSaveFolder.setText("Save folder: " + saveFolder);
                uiLog("Save folder set to: " + saveFolder);
            }
        }
    }

    // ─── Shizuku Helpers ─────────────────────────────────────────────────────

    private void checkAndRequestShizukuPermission() {
        if (Shizuku.isPreV11()) {
            uiLog("Shizuku pre-v11 not supported.");
            return;
        }
        try {
            if (Shizuku.checkSelfPermission() == PERMISSION_GRANTED) {
                uiLog("Shizuku permission already granted.");
                updateShizukuIndicator(true);
                updateServiceStatus("Service: Ready via Shell Wrapper");
            } else if (Shizuku.shouldShowRequestPermissionRationale()) {
                uiLog("Shizuku: user denied before. Open Shizuku app to re-grant.");
                updateShizukuIndicator(false);
                Toast.makeText(this, "Go to Shizuku app and allow this app.", Toast.LENGTH_LONG).show();
            } else {
                uiLog("Requesting Shizuku permission...");
                updateShizukuIndicator(false);
                Shizuku.requestPermission(REQUEST_CODE_SHIZUKU);
            }
        } catch (Throwable e) {
            uiLog("Shizuku not installed or not running: " + e.getMessage());
            updateShizukuIndicator(false);
        }
    }

    private void checkShellStatus() {
        if (Shizuku.checkSelfPermission() != PERMISSION_GRANTED) {
            uiLog("Cannot check status: Shizuku permission missing.");
            return;
        }
        uiLog("Checking recorder status...");
        String result = ShellManager.checkStatus();
        uiLog("Status Result: " + result);
        updateServiceStatus(result);
        if (result.contains("Recording in progress")) {
            isRecordingActive = true;
            updateRecordingStatus("Recording ● active");
        } else {
            isRecordingActive = false;
            updateRecordingStatus("Recording: Idle");
        }
    }

    // ─── App Permissions ─────────────────────────────────────────────────────

    private void requestAppPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(new String[]{
                    android.Manifest.permission.READ_PHONE_STATE,
                    android.Manifest.permission.RECORD_AUDIO,
                    android.Manifest.permission.READ_CONTACTS,
                    android.Manifest.permission.READ_CALL_LOG,
                    "android.permission.PROCESS_OUTGOING_CALLS"
            }, REQUEST_CODE_PERMISSIONS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            boolean allGranted = true;
            for (int r : grantResults) if (r != PERMISSION_GRANTED) { allGranted = false; break; }
            if (allGranted) {
                uiLog("App permissions granted.");
                binding.textTelephonyStatus.setText("Call listener: ACTIVE ✓");
                Toast.makeText(this, "Permissions granted!", Toast.LENGTH_SHORT).show();
            } else {
                uiLog("Some app permissions were denied.");
                binding.textTelephonyStatus.setText("Call listener: Permission missing!");
            }
        }
    }

    // ─── Callback interface for telephony broadcasts ─────────────────────────

    @Override
    public void onCallStateChanged(String state, String number, String logMessage) {
        runOnUiThread(() -> {
            uiLog(logMessage);
            binding.textTelephonyStatus.setText("Call state: " + state);
            if (number != null && !number.equals("Unknown")) {
                currentCallNumber = number;
            }
            if (state.equals("RINGING") || state.equals("OFFHOOK")) {
                isRecordingActive = true;
                updateRecordingStatus("Recording ● active (auto)");
            } else if (state.equals("IDLE")) {
                isRecordingActive = false;
                updateRecordingStatus("Recording stopped.");
                checkShellStatus();
            }
        });
    }

    // ─── Manual Controls ─────────────────────────────────────────────────────

    private void startRecordingManual() {
        if (Shizuku.checkSelfPermission() != PERMISSION_GRANTED) {
            uiLog("Cannot start: Shizuku permission missing.");
            return;
        }
        uiLog("Manually starting call recording...");
        String result = ShellManager.startRecording();
        uiLog("Start: " + result);
        if (result.contains("SUCCESS")) {
            isRecordingActive = true;
            updateRecordingStatus("Recording ● active");
        }
    }

    private void stopRecordingManual() {
        if (Shizuku.checkSelfPermission() != PERMISSION_GRANTED) {
            uiLog("Cannot stop: Shizuku permission missing.");
            return;
        }
        
        String name = ContactResolver.getContactName(this, currentCallNumber);
        name = name.replaceAll("[\\\\/:*?\"<>|]", "_");
        String dateStr = new SimpleDateFormat("dd-MM-yyyy_HH-mm-ss", Locale.US).format(new Date());
        String finalName = name + "_" + dateStr + ".wav";

        uiLog("Manually stopping and saving recording to: " + finalName);
        String result = ShellManager.stopRecording(saveFolder, finalName);
        uiLog("Stop & Save: " + result);
        
        isRecordingActive = false;
        updateRecordingStatus("Recording stopped.");
        currentCallNumber = "Unknown";
        checkShellStatus();
    }

    private void pickSaveFolder() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION |
                Intent.FLAG_GRANT_READ_URI_PERMISSION |
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        startActivityForResult(intent, REQUEST_CODE_FOLDER);
    }

    // ─── Logging ─────────────────────────────────────────────────────────────

    private void uiLog(String message) {
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        String line = "[" + ts + "] " + message + "\n";
        activityLog.append(line);
        Log.d(TAG, message);
        runOnUiThread(() -> binding.text3.setText(activityLog.toString()));
    }

    private void copyLogsToClipboard() {
        String fullLog = activityLog.toString();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("CallRecorderLogs", fullLog));
            Toast.makeText(this, "Full session logs copied! (" + fullLog.length() + " chars)", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearLogs() {
        activityLog.setLength(0);
        binding.text3.setText("Logs cleared.");
    }

    // ─── UI Helpers ───────────────────────────────────────────────────────────

    private void updateShizukuIndicator(boolean granted) {
        if (granted) {
            binding.btnGrantShizuku.setText("✓ Shizuku Permission GRANTED");
            binding.btnGrantShizuku.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(0xFF4CAF50));
            binding.btnGrantShizuku.setTextColor(0xFFFFFFFF);
        } else {
            binding.btnGrantShizuku.setText("Request Shizuku Permission");
            binding.btnGrantShizuku.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(0xFFF44336));
            binding.btnGrantShizuku.setTextColor(0xFFFFFFFF);
        }
    }

    private void updateServiceStatus(String msg) {
        binding.textServiceStatus.setText(msg);
    }

    private void updateRecordingStatus(String msg) {
        binding.textRecordingStatus.setText(msg);
    }
}
