package com.github.callrecorder;

import static android.content.pm.PackageManager.PERMISSION_GRANTED;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.github.callrecorder.databinding.ActivityPermissionsBinding;
import com.github.callrecorder.databinding.ItemPermissionRowBinding;
import com.github.callrecorder.util.AutoStartHelper;
import com.github.callrecorder.util.ThemeHelper;

import rikka.shizuku.Shizuku;

@SuppressLint("SetTextI18n")
public class PermissionsActivity extends AppCompatActivity {

    private ActivityPermissionsBinding binding;
    private SharedPreferences prefs;

    private static final int REQ_CONTACTS = 201;
    private static final int REQ_PHONE = 202;
    private static final int REQ_MIC = 203;
    private static final int REQ_CALL_LOG = 204;
    private static final int REQ_FOLDER = 300;
    private static final int REQ_SHIZUKU = 100;
    private static final int REQ_STORAGE = 205;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE);
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityPermissionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRow(binding.rowShizuku, "Shizuku", "Authorize privileged recording service");
        setupRow(binding.rowContacts, "Contacts", "Resolve caller names");
        setupRow(binding.rowPhone, "Phone state", "Detect incoming and outgoing calls");
        setupRow(binding.rowMicrophone, "Microphone", "Capture call audio");
        setupRow(binding.rowCallLog, "Call log", "Match call details securely");
        setupRow(binding.rowStorage, "Storage", "Browse saved recordings without Shizuku");
        setupRow(binding.rowBattery, "Battery optimization", "Keep listener alive in background");
        setupRow(binding.rowAutostart, "Autostart", "Allow launching in background (OEM setting)");
        setupRow(binding.rowFolder, "Save folder", "Choose where recordings are stored");

        binding.rowShizuku.getRoot().setOnClickListener(v -> requestShizuku());
        binding.rowContacts.getRoot().setOnClickListener(v ->
                requestOne(android.Manifest.permission.READ_CONTACTS, REQ_CONTACTS));
        binding.rowPhone.getRoot().setOnClickListener(v ->
                requestOne(android.Manifest.permission.READ_PHONE_STATE, REQ_PHONE));
        binding.rowMicrophone.getRoot().setOnClickListener(v ->
                requestOne(android.Manifest.permission.RECORD_AUDIO, REQ_MIC));
        binding.rowCallLog.getRoot().setOnClickListener(v ->
                requestOne(android.Manifest.permission.READ_CALL_LOG, REQ_CALL_LOG));
        binding.rowStorage.getRoot().setOnClickListener(v -> requestOne(storagePermission(), REQ_STORAGE));
        binding.rowBattery.getRoot().setOnClickListener(v -> requestBatteryOptimizationBypass());
        binding.rowAutostart.getRoot().setOnClickListener(v -> {
            prefs.edit().putBoolean("autostart_visited", true).apply();
            AutoStartHelper.open(this);
        });
        binding.rowFolder.getRoot().setOnClickListener(v -> pickFolder());

        binding.btnSkip.setOnClickListener(v -> {
            prefs.edit().putBoolean("permissions_configured", true).apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        binding.btnProceed.setOnClickListener(v -> {
            if (!allPermissionsGranted()) {
                Toast.makeText(this, "Grant each permission first", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putBoolean("permissions_configured", true).apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        updateStatusIndicators();
    }

    private void setupRow(ItemPermissionRowBinding row, String title, String subtitle) {
        row.textTitle.setText(title);
        row.textSubtitle.setText(subtitle);
    }

    private boolean isGranted(String permission) {
        return checkSelfPermission(permission) == PERMISSION_GRANTED;
    }

    private boolean isShizukuOk() {
        try {
            return Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PERMISSION_GRANTED;
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean isBatteryOk() {
        return com.github.callrecorder.util.BatteryOptimizationHelper.isIgnoringBatteryOptimizations(this);
    }

    private boolean isFolderOk() {
        String saveFolder = prefs.getString("save_folder", "");
        return saveFolder != null && !saveFolder.isEmpty();
    }

    private boolean allPermissionsGranted() {
        return isShizukuOk()
                && isGranted(android.Manifest.permission.READ_CONTACTS)
                && isGranted(android.Manifest.permission.READ_PHONE_STATE)
                && isGranted(android.Manifest.permission.RECORD_AUDIO)
                && isGranted(android.Manifest.permission.READ_CALL_LOG)
                && isBatteryOk()
                && isFolderOk();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatusIndicators();
    }

    private void updateStatusIndicators() {
        setIndicator(binding.rowShizuku, isShizukuOk());
        setIndicator(binding.rowContacts, isGranted(android.Manifest.permission.READ_CONTACTS));
        setIndicator(binding.rowPhone, isGranted(android.Manifest.permission.READ_PHONE_STATE));
        setIndicator(binding.rowMicrophone, isGranted(android.Manifest.permission.RECORD_AUDIO));
        setIndicator(binding.rowCallLog, isGranted(android.Manifest.permission.READ_CALL_LOG));
        setIndicator(binding.rowStorage, isGranted(storagePermission()));
        setIndicator(binding.rowBattery, isBatteryOk());
        setIndicator(binding.rowAutostart, prefs.getBoolean("autostart_visited", false));
        binding.rowAutostart.getRoot().setVisibility(
                AutoStartHelper.hasAutoStartSettings(this) ? android.view.View.VISIBLE : android.view.View.GONE);

        boolean folderOk = isFolderOk();
        setIndicator(binding.rowFolder, folderOk);
        String folder = prefs.getString("save_folder", "Tap to choose folder");
        binding.rowFolder.textSubtitle.setText(folderOk ? folder : "Tap to choose folder");

        boolean allOk = allPermissionsGranted();
        binding.btnProceed.setEnabled(allOk);
        binding.btnProceed.setText(allOk ? "Continue" : "Grant required access");
    }

    private void setIndicator(ItemPermissionRowBinding row, boolean success) {
        int color = getColor(success ? R.color.status_connected : R.color.status_disconnected);
        row.statusIndicator.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    private final Shizuku.OnRequestPermissionResultListener shizukuListener = (requestCode, grantResult) -> {
        if (requestCode == REQ_SHIZUKU) {
            runOnUiThread(this::updateStatusIndicators);
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            Shizuku.removeRequestPermissionResultListener(shizukuListener);
        } catch (Exception ignored) {}
    }

    private void requestShizuku() {
        try {
            if (Shizuku.isPreV11()) {
                Toast.makeText(this, "Shizuku pre-v11 not supported", Toast.LENGTH_SHORT).show();
                return;
            }
            if (Shizuku.checkSelfPermission() == PERMISSION_GRANTED) {
                Toast.makeText(this, "Already authorized", Toast.LENGTH_SHORT).show();
            } else {
                Shizuku.addRequestPermissionResultListener(shizukuListener);
                Shizuku.requestPermission(REQ_SHIZUKU);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Shizuku not installed or not running", Toast.LENGTH_SHORT).show();
        }
    }

    private void requestOne(String permission, int requestCode) {
        if (isGranted(permission)) {
            Toast.makeText(this, "Already granted", Toast.LENGTH_SHORT).show();
            return;
        }
        ActivityCompat.requestPermissions(this, new String[]{permission}, requestCode);
    }

    private String storagePermission() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? android.Manifest.permission.READ_MEDIA_AUDIO
                : android.Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    private void requestBatteryOptimizationBypass() {
        com.github.callrecorder.util.BatteryOptimizationHelper.requestBypass(this);
    }

    private void pickFolder() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION |
                Intent.FLAG_GRANT_READ_URI_PERMISSION |
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        startActivityForResult(intent, REQ_FOLDER);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_FOLDER && resultCode == RESULT_OK && data != null) {
            Uri treeUri = data.getData();
            if (treeUri != null) {
                getContentResolver().takePersistableUriPermission(
                        treeUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                );
                String path = treeUri.getPath();
                String saveFolder;
                if (path != null && path.contains("primary:")) {
                    saveFolder = "/sdcard/" + path.substring(path.indexOf("primary:") + 8);
                } else if (path != null && path.contains("tree/")) {
                    saveFolder = "/sdcard/" + path.substring(path.indexOf("tree/") + 5).replace("primary:", "");
                } else {
                    saveFolder = "/sdcard/CallRecordings";
                }
                prefs.edit()
                        .putString("save_folder", saveFolder)
                        .putString("save_folder_uri", treeUri.toString())
                        .apply();
                updateStatusIndicators();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        updateStatusIndicators();
    }
}
