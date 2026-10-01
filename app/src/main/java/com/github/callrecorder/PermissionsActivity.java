package com.github.callrecorder;

import com.github.callrecorder.util.Toasts;

import static android.content.pm.PackageManager.PERMISSION_GRANTED;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.util.ArrayList;
import java.util.List;

import com.github.callrecorder.databinding.ActivityPermissionsBinding;
import com.github.callrecorder.databinding.ItemPermissionRowBinding;
import com.github.callrecorder.util.AutoStartHelper;
import com.github.callrecorder.util.BatteryOptimizationHelper;
import com.github.callrecorder.util.MiuiPopupHelper;
import com.github.callrecorder.util.DialerRoleHelper;
import com.github.callrecorder.util.ThemeHelper;

import rikka.shizuku.Shizuku;

@SuppressLint("SetTextI18n")
public class PermissionsActivity extends AppCompatActivity {

    public static final String EXTRA_FROM_SETTINGS = "from_settings";

    private interface Step {
        boolean isDone();
        void run();
    }

    private ActivityPermissionsBinding binding;
    private SharedPreferences prefs;

    private static final int REQ_CONTACTS = 201;
    private static final int REQ_PHONE = 202;
    private static final int REQ_MIC = 203;
    private static final int REQ_CALL_LOG = 204;
    private static final int REQ_STORAGE = 205;
    private static final int REQ_NOTIFICATIONS = 206;
    private static final int REQ_FOLDER = 300;
    private static final int REQ_SHIZUKU = 100;

    private final List<Step> steps = new ArrayList<>();
    private int chainIndex;
    private boolean chainActive;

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
        setupRow(binding.rowCallLog, "Call log", "Show recent calls");
        setupRow(binding.rowNotifications, "Notifications", "Show the incoming call banner");
        setupRow(binding.rowStorage, "Storage", "Browse saved recordings without Shizuku");
        setupRow(binding.rowBattery, "Battery optimization", "Keep listener alive in background");
        setupRow(binding.rowAutostart, "Autostart", "Allow launching in background (OEM setting)");
        setupRow(binding.rowMiuiPopup, "Background pop-ups",
                "MIUI: lets the call screen open during calls");
        setupRow(binding.rowOverlay, "Display over other apps",
                "Lets the call screen open over whatever you are using");
        setupRow(binding.rowFullScreen, "Full screen call alerts",
                "Lets the call screen take over the lock screen");
        setupRow(binding.rowDefaultDialer, "Default phone app",
                "Required for the Nobitu call screen, merge and hold");
        setupRow(binding.rowFolder, "Save folder", "Choose where recordings are stored");

        buildSteps();
        bindRowClicks();

        binding.btnSkip.setText(getIntent().getBooleanExtra(EXTRA_FROM_SETTINGS, false) ? "Done" : "Skip");
        binding.btnSkip.setOnClickListener(v -> finishSetup());
        binding.btnProceed.setOnClickListener(v -> {
            if (allStepsDone()) {
                finishSetup();
            } else {
                startChain();
            }
        });

        updateStatusIndicators();
    }

    private void buildSteps() {
        steps.clear();
        steps.add(step(this::isShizukuOk, this::requestShizuku));
        steps.add(permissionStep(android.Manifest.permission.READ_CONTACTS, REQ_CONTACTS));
        steps.add(permissionStep(android.Manifest.permission.READ_PHONE_STATE, REQ_PHONE));
        steps.add(permissionStep(android.Manifest.permission.RECORD_AUDIO, REQ_MIC));
        steps.add(permissionStep(android.Manifest.permission.READ_CALL_LOG, REQ_CALL_LOG));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            steps.add(permissionStep(android.Manifest.permission.POST_NOTIFICATIONS, REQ_NOTIFICATIONS));
        }
        steps.add(permissionStep(storagePermission(), REQ_STORAGE));
        steps.add(step(this::isBatteryOk, () -> BatteryOptimizationHelper.requestBypass(this)));
        steps.add(step(this::isOverlayOk, this::requestOverlay));
        steps.add(step(() -> MiuiPopupHelper.canStartFromBackground(this),
                () -> MiuiPopupHelper.open(this)));
        steps.add(step(this::isFullScreenOk, this::requestFullScreen));
        steps.add(step(this::isDefaultDialerOk, () -> DialerRoleHelper.request(this)));
        steps.add(step(this::isFolderOk, this::pickFolder));
    }

    private Step step(java.util.concurrent.Callable<Boolean> done, Runnable action) {
        return new Step() {
            @Override
            public boolean isDone() {
                try {
                    return Boolean.TRUE.equals(done.call());
                } catch (Exception e) {
                    return false;
                }
            }

            @Override
            public void run() {
                action.run();
            }
        };
    }

    private boolean isOverlayOk() {
        return android.provider.Settings.canDrawOverlays(this);
    }

    private void requestOverlay() {
        startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:" + getPackageName())));
    }

    private boolean isFullScreenOk() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return true;
        }
        android.app.NotificationManager manager =
                getSystemService(android.app.NotificationManager.class);
        return manager != null && manager.canUseFullScreenIntent();
    }

    private void requestFullScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivity(new Intent(
                    android.provider.Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                    android.net.Uri.parse("package:" + getPackageName())));
        }
    }

    private boolean isDefaultDialerOk() {
        return DialerRoleHelper.isDefaultDialer(this);
    }

    private Step permissionStep(String permission, int requestCode) {
        return step(() -> isGranted(permission),
                () -> ActivityCompat.requestPermissions(this, new String[]{permission}, requestCode));
    }

    private void bindRowClicks() {
        binding.rowShizuku.getRoot().setOnClickListener(v -> requestShizuku());
        binding.rowContacts.getRoot().setOnClickListener(v ->
                forceRequest(android.Manifest.permission.READ_CONTACTS, REQ_CONTACTS));
        binding.rowPhone.getRoot().setOnClickListener(v ->
                forceRequest(android.Manifest.permission.READ_PHONE_STATE, REQ_PHONE));
        binding.rowMicrophone.getRoot().setOnClickListener(v ->
                forceRequest(android.Manifest.permission.RECORD_AUDIO, REQ_MIC));
        binding.rowCallLog.getRoot().setOnClickListener(v ->
                forceRequest(android.Manifest.permission.READ_CALL_LOG, REQ_CALL_LOG));
        binding.rowNotifications.getRoot().setOnClickListener(v -> requestNotifications());
        binding.rowStorage.getRoot().setOnClickListener(v ->
                forceRequest(storagePermission(), REQ_STORAGE));
        binding.rowBattery.getRoot().setOnClickListener(v -> BatteryOptimizationHelper.requestBypass(this));
        binding.rowAutostart.getRoot().setOnClickListener(v -> {
            prefs.edit().putBoolean("autostart_visited", true).apply();
            AutoStartHelper.open(this);
        });
        binding.rowOverlay.getRoot().setOnClickListener(v -> requestOverlay());
        binding.rowMiuiPopup.getRoot().setOnClickListener(v -> MiuiPopupHelper.open(this));
        binding.rowFullScreen.getRoot().setOnClickListener(v -> requestFullScreen());
        binding.rowDefaultDialer.getRoot().setOnClickListener(v -> DialerRoleHelper.request(this));
        binding.rowFolder.getRoot().setOnClickListener(v -> pickFolder());
    }

    private void startChain() {
        chainIndex = 0;
        chainActive = true;
        advanceChain();
    }

    private void advanceChain() {
        if (!chainActive) {
            return;
        }
        while (chainIndex < steps.size()) {
            Step next = steps.get(chainIndex);
            chainIndex++;
            if (!next.isDone()) {
                next.run();
                return;
            }
        }
        chainActive = false;
        updateStatusIndicators();
        if (allStepsDone()) {
            Toasts.show(this, "All set");
        }
    }

    private boolean allStepsDone() {
        for (Step step : steps) {
            if (!step.isDone()) {
                return false;
            }
        }
        return true;
    }

    private void finishSetup() {
        prefs.edit().putBoolean("permissions_configured", true).apply();
        if (!getIntent().getBooleanExtra(EXTRA_FROM_SETTINGS, false)) {
            startActivity(new Intent(this, MainActivity.class));
        }
        finish();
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
        return BatteryOptimizationHelper.isIgnoringBatteryOptimizations(this);
    }

    private boolean isFolderOk() {
        String saveFolder = prefs.getString("save_folder", "");
        return saveFolder != null && !saveFolder.isEmpty();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatusIndicators();
        advanceChain();
    }

    private void updateStatusIndicators() {
        setIndicator(binding.rowShizuku, isShizukuOk());
        setIndicator(binding.rowContacts, isGranted(android.Manifest.permission.READ_CONTACTS));
        setIndicator(binding.rowPhone, isGranted(android.Manifest.permission.READ_PHONE_STATE));
        setIndicator(binding.rowMicrophone, isGranted(android.Manifest.permission.RECORD_AUDIO));
        setIndicator(binding.rowCallLog, isGranted(android.Manifest.permission.READ_CALL_LOG));
        setIndicator(binding.rowNotifications, notificationsEnabled());
        setIndicator(binding.rowStorage, isGranted(storagePermission()));
        setIndicator(binding.rowBattery, isBatteryOk());
        setIndicator(binding.rowAutostart, prefs.getBoolean("autostart_visited", false));

        binding.rowAutostart.getRoot().setVisibility(
                AutoStartHelper.hasAutoStartSettings(this) ? View.VISIBLE : View.GONE);

        setIndicator(binding.rowMiuiPopup, MiuiPopupHelper.canStartFromBackground(this));
        binding.rowMiuiPopup.getRoot().setVisibility(
                MiuiPopupHelper.isMiui() ? View.VISIBLE : View.GONE);

        boolean folderOk = isFolderOk();
        setIndicator(binding.rowOverlay, isOverlayOk());
        setIndicator(binding.rowFullScreen, isFullScreenOk());
        setIndicator(binding.rowDefaultDialer, isDefaultDialerOk());
        setIndicator(binding.rowFolder, folderOk);
        String folder = prefs.getString("save_folder", "Tap to choose folder");
        binding.rowFolder.textSubtitle.setText(folderOk ? folder : "Tap to choose folder");

        binding.btnProceed.setText(allStepsDone() ? "Continue" : "Allow");
    }

    private boolean notificationsEnabled() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return isGranted(android.Manifest.permission.POST_NOTIFICATIONS);
    }

    private void setIndicator(ItemPermissionRowBinding row, boolean success) {
        int color = getColor(success ? R.color.status_connected : R.color.status_disconnected);
        row.statusIndicator.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    private final Shizuku.OnRequestPermissionResultListener shizukuListener = (requestCode, grantResult) -> {
        if (requestCode == REQ_SHIZUKU) {
            runOnUiThread(() -> {
                updateStatusIndicators();
                advanceChain();
            });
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
                Toasts.show(this, "Shizuku pre-v11 not supported");
                advanceChain();
                return;
            }
            if (Shizuku.checkSelfPermission() == PERMISSION_GRANTED) {
                advanceChain();
            } else {
                Shizuku.addRequestPermissionResultListener(shizukuListener);
                Shizuku.requestPermission(REQ_SHIZUKU);
            }
        } catch (Exception e) {
            Toasts.show(this, "Shizuku not running");
            advanceChain();
        }
    }

    private void requestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && !isGranted(android.Manifest.permission.POST_NOTIFICATIONS)) {
            forceRequest(android.Manifest.permission.POST_NOTIFICATIONS, REQ_NOTIFICATIONS);
            return;
        }
        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
        intent.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
        startActivity(intent);
    }

    private void forceRequest(String permission, int requestCode) {
        if (!isGranted(permission) && shouldShowRequestPermissionRationale(permission)) {
            ActivityCompat.requestPermissions(this, new String[]{permission}, requestCode);
            return;
        }
        if (!isGranted(permission) && !prefs.getBoolean("asked_" + permission, false)) {
            prefs.edit().putBoolean("asked_" + permission, true).apply();
            ActivityCompat.requestPermissions(this, new String[]{permission}, requestCode);
            return;
        }
        openAppSettings();
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }

    private String storagePermission() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? android.Manifest.permission.READ_MEDIA_AUDIO
                : android.Manifest.permission.READ_EXTERNAL_STORAGE;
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
            }
        }
        updateStatusIndicators();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        for (String permission : permissions) {
            prefs.edit().putBoolean("asked_" + permission, true).apply();
        }
        updateStatusIndicators();
        advanceChain();
    }
}
