package com.github.callrecorder;

import static android.content.pm.PackageManager.PERMISSION_GRANTED;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import rikka.shizuku.Shizuku;
import com.github.callrecorder.databinding.MainActivityBinding;
import com.github.callrecorder.recorder.CallStateReceiver;
import com.github.callrecorder.ui.recordings.RecordingAdapter;
import com.github.callrecorder.ui.recordings.RecordingItem;
import com.github.callrecorder.ui.ignorelist.IgnoreListAdapter;
import com.github.callrecorder.shell.ShellManager;
import com.github.callrecorder.util.ApplicationUtils;
import com.github.callrecorder.util.ThemeHelper;

@SuppressLint({"SetTextI18n", "MissingPermission"})
public class MainActivity extends AppCompatActivity implements CallStateReceiver.CallStateListener {

    private static final String TAG = "CallRecorderMainActivity";
    private static final int REQUEST_CODE_SHIZUKU = 100;
    private static final int REQUEST_CODE_PERMISSIONS = 200;
    private static final int REQUEST_CODE_FOLDER = 300;

    private MainActivityBinding binding;
    private static final StringBuilder activityLog = new StringBuilder();
    private String saveFolder = "/sdcard/CallRecordings";
    private SharedPreferences prefs;

    private List<RecordingItem> recordingItems = new ArrayList<>();
    private RecordingAdapter adapter;

    private final List<String> ignoreList = new ArrayList<>();
    private IgnoreListAdapter ignoreAdapter;

    // ─── Shizuku Listeners ────────────────────────────────────────────────────

    private final Shizuku.OnBinderReceivedListener BINDER_RECEIVED_LISTENER = () ->
            runOnUiThread(() -> {
                uiLog("Shizuku binder received.");
                updateServiceStatus();
            });

    private final Shizuku.OnBinderDeadListener BINDER_DEAD_LISTENER = () ->
            runOnUiThread(() -> {
                uiLog("Shizuku binder died.");
                updateServiceStatus();
            });

    private final Shizuku.OnRequestPermissionResultListener PERM_RESULT_LISTENER = (requestCode, grantResult) ->
            runOnUiThread(() -> {
                if (requestCode == REQUEST_CODE_SHIZUKU) {
                    if (grantResult == PERMISSION_GRANTED) {
                        uiLog("Shizuku permission GRANTED.");
                    } else {
                        uiLog("Shizuku permission DENIED.");
                    }
                    updateServiceStatus();
                }
            });

    // ─── Activity Lifecycle ───────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE);
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);

        boolean agreementAccepted = prefs.getBoolean("agreement_accepted", false);
        if (!agreementAccepted) {
            startActivity(new Intent(this, AgreementActivity.class));
            finish();
            return;
        }

        boolean permissionsConfigured = prefs.getBoolean("permissions_configured", false);
        if (!permissionsConfigured) {
            startActivity(new Intent(this, PermissionsActivity.class));
            finish();
            return;
        }

        Log.d(TAG, "onCreate | Process=" + ApplicationUtils.getProcessName());

        binding = MainActivityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        saveFolder = prefs.getString("save_folder", "/sdcard/CallRecordings");

        setupBottomNavigation();
        setupRecordingsPanel();
        setupStatusPanel();
        setupIgnorePanel();
        setupSettingsPanel();

        Shizuku.addBinderReceivedListenerSticky(BINDER_RECEIVED_LISTENER);
        Shizuku.addBinderDeadListener(BINDER_DEAD_LISTENER);
        Shizuku.addRequestPermissionResultListener(PERM_RESULT_LISTENER);

        CallStateReceiver.setListener(this);

        uiLog("App started. Nobitu initialized.");
        updateServiceStatus();
        loadRecordings();
        showTab(R.id.nav_recordings);
    }

    private void setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        binding.bottomNav.setSelectedItemId(R.id.nav_recordings);
    }

    private void showTab(int itemId) {
        binding.panelRecordings.getRoot().setVisibility(itemId == R.id.nav_recordings ? View.VISIBLE : View.GONE);
        binding.panelStatus.getRoot().setVisibility(itemId == R.id.nav_status ? View.VISIBLE : View.GONE);
        binding.panelIgnore.getRoot().setVisibility(itemId == R.id.nav_ignore_list ? View.VISIBLE : View.GONE);
        binding.panelSettings.getRoot().setVisibility(itemId == R.id.nav_settings ? View.VISIBLE : View.GONE);

        if (itemId == R.id.nav_recordings) {
            binding.toolbar.setTitle("Recordings");
        } else if (itemId == R.id.nav_status) {
            binding.toolbar.setTitle("Status");
            refreshStatusPanel();
        } else if (itemId == R.id.nav_ignore_list) {
            binding.toolbar.setTitle("Ignore List");
            refreshIgnorePanel();
        } else if (itemId == R.id.nav_settings) {
            binding.toolbar.setTitle("Settings");
        }
    }

    private void setupRecordingsPanel() {
        binding.panelRecordings.recyclerRecordings.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecordingAdapter(recordingItems, new RecordingAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(RecordingItem item, int position) {
                openRecordingFile(item);
            }

            @Override
            public void onDeleteClick(RecordingItem item, int position) {
                showDeleteConfirmDialog(item);
            }

            @Override
            public void onShareClick(RecordingItem item) {
                shareRecording(item);
            }
        });
        binding.panelRecordings.recyclerRecordings.setAdapter(adapter);
    }

    private void setupStatusPanel() {
        binding.panelStatus.btnCopyLogs.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("NobituLogs", getActivityLog()));
                Toast.makeText(this, "Logs copied!", Toast.LENGTH_SHORT).show();
            }
        });
        binding.panelStatus.btnClearLogs.setOnClickListener(v -> {
            clearLogs();
            binding.panelStatus.textLogs.setText("Logs cleared.");
        });
        refreshStatusPanel();
    }

    private void refreshStatusPanel() {
        if (binding == null) return;
        binding.panelStatus.textLogs.setText(getActivityLog());
        binding.panelStatus.textStatusFolder.setText(saveFolder);
        boolean enabled = prefs.getBoolean("recording_enabled", true);
        binding.panelStatus.textRecordingStatus.setText(enabled ? "Enabled" : "Disabled");
        int recordingColor = enabled ? 0xFF4CAF50 : 0xFFF44336;
        binding.panelStatus.indicatorRecording.setBackgroundTintList(ColorStateList.valueOf(recordingColor));
        updateServiceStatus();
    }

    private void setupIgnorePanel() {
        binding.panelIgnore.recyclerIgnore.setLayoutManager(new LinearLayoutManager(this));
        ignoreAdapter = new IgnoreListAdapter(ignoreList, number -> {
            Set<String> s = prefs.getStringSet("ignored_numbers", new HashSet<>());
            Set<String> newSet = new HashSet<>(s);
            newSet.remove(number);
            prefs.edit().putStringSet("ignored_numbers", newSet).apply();

            ignoreList.remove(number);
            ignoreAdapter.notifyDataSetChanged();
            updateIgnoreEmptyState();
        });
        binding.panelIgnore.recyclerIgnore.setAdapter(ignoreAdapter);

        binding.panelIgnore.fabAdd.setOnClickListener(v -> {
            EditText input = new EditText(this);
            input.setHint("e.g. +123456789");
            input.setSingleLine(true);

            FrameLayout container = new FrameLayout(this);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.leftMargin = (int) (24 * getResources().getDisplayMetrics().density);
            params.rightMargin = (int) (24 * getResources().getDisplayMetrics().density);
            params.topMargin = (int) (8 * getResources().getDisplayMetrics().density);
            input.setLayoutParams(params);
            container.addView(input);

            new MaterialAlertDialogBuilder(this)
                    .setTitle("Add Ignored Number")
                    .setMessage("Enter phone number to ignore from call recording:")
                    .setView(container)
                    .setPositiveButton("Add", (dialog, which) -> {
                        String number = input.getText().toString().trim();
                        if (!number.isEmpty()) {
                            Set<String> s = prefs.getStringSet("ignored_numbers", new HashSet<>());
                            Set<String> newSet = new HashSet<>(s);
                            newSet.add(number);
                            prefs.edit().putStringSet("ignored_numbers", newSet).apply();
                            refreshIgnorePanel();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        refreshIgnorePanel();
    }

    private void refreshIgnorePanel() {
        if (binding == null) return;
        ignoreList.clear();
        Set<String> set = prefs.getStringSet("ignored_numbers", new HashSet<>());
        ignoreList.addAll(set);
        if (ignoreAdapter != null) {
            ignoreAdapter.notifyDataSetChanged();
        }
        updateIgnoreEmptyState();
    }

    private void updateIgnoreEmptyState() {
        if (ignoreList.isEmpty()) {
            binding.panelIgnore.textEmpty.setVisibility(View.VISIBLE);
            binding.panelIgnore.recyclerIgnore.setVisibility(View.GONE);
        } else {
            binding.panelIgnore.textEmpty.setVisibility(View.GONE);
            binding.panelIgnore.recyclerIgnore.setVisibility(View.VISIBLE);
        }
    }

    private void setupSettingsPanel() {
        boolean isEnabled = prefs.getBoolean("recording_enabled", true);
        binding.panelSettings.switchEnableRecording.setChecked(isEnabled);
        binding.panelSettings.switchEnableRecording.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("recording_enabled", isChecked).apply();
            refreshStatusPanel();
        });

        String folder = prefs.getString("save_folder", "/sdcard/CallRecordings");
        if (folder.contains("/")) {
            binding.panelSettings.textSaveFolder.setText(folder.substring(folder.lastIndexOf("/") + 1));
        } else {
            binding.panelSettings.textSaveFolder.setText(folder);
        }
        binding.panelSettings.btnPickFolder.setOnClickListener(v -> pickSaveFolder());

        String template = prefs.getString("filename_template", "{date}_{direction}_{phone_number}");
        binding.panelSettings.textTemplate.setText(template);
        binding.panelSettings.btnTemplate.setOnClickListener(v -> showTemplateDialog());

        binding.panelSettings.switchVibrate.setChecked(prefs.getBoolean("vibrate", true));
        binding.panelSettings.switchVibrate.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean("vibrate", isChecked).apply());

        binding.panelSettings.switchAutoIncoming.setChecked(prefs.getBoolean("auto_incoming", true));
        binding.panelSettings.switchAutoIncoming.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean("auto_incoming", isChecked).apply());

        binding.panelSettings.switchAutoOutgoing.setChecked(prefs.getBoolean("auto_outgoing", true));
        binding.panelSettings.switchAutoOutgoing.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean("auto_outgoing", isChecked).apply());

        binding.panelSettings.textThemeColor.setText(ThemeHelper.labelForAccent(ThemeHelper.getAccent(this)));
        binding.panelSettings.btnThemeColor.setOnClickListener(v -> showAccentPicker());
        binding.panelSettings.btnAbout.setOnClickListener(v -> showAboutDialog());
    }

    private void showAccentPicker() {
        String current = ThemeHelper.getAccent(this);
        int checked = ThemeHelper.indexOfAccent(current);
        new MaterialAlertDialogBuilder(this)
                .setTitle("Accent color")
                .setSingleChoiceItems(ThemeHelper.ACCENT_LABELS, checked, (dialog, which) -> {
                    String selected = ThemeHelper.ACCENT_KEYS[which];
                    if (!selected.equals(current)) {
                        ThemeHelper.saveAccent(this, selected);
                        dialog.dismiss();
                        recreate();
                    } else {
                        dialog.dismiss();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAboutDialog() {
        String version = BuildConfig.VERSION_NAME;
        new MaterialAlertDialogBuilder(this)
                .setTitle("About Nobitu")
                .setMessage("Nobitu Call Recorder\nVersion " + version + "\n\nLocal call recording powered by Shizuku.\nRecordings stay on your device.\n\nFollows your system light/dark theme.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void updateServiceStatus() {
        boolean shizukuConnected = false;
        try {
            shizukuConnected = Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PERMISSION_GRANTED;
        } catch (Exception ignored) {}

        if (binding != null) {
            int color = shizukuConnected ? 0xFF4CAF50 : 0xFFF44336;
            binding.panelStatus.indicatorShizuku.setBackgroundTintList(ColorStateList.valueOf(color));
            binding.panelStatus.textShizukuStatus.setText(shizukuConnected ? "Connected" : "Disconnected");
            binding.panelStatus.textLogs.setText(getActivityLog());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateServiceStatus();
        loadRecordings();
        refreshStatusPanel();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Shizuku.removeBinderReceivedListener(BINDER_RECEIVED_LISTENER);
        Shizuku.removeBinderDeadListener(BINDER_DEAD_LISTENER);
        Shizuku.removeRequestPermissionResultListener(PERM_RESULT_LISTENER);
        CallStateReceiver.setListener(null);
    }

    private void loadRecordings() {
        if (binding == null) return;

        saveFolder = prefs.getString("save_folder", "/sdcard/CallRecordings");
        List<String> rawFiles = ShellManager.listFiles(saveFolder);

        recordingItems.clear();
        for (String raw : rawFiles) {
            String[] parts = raw.split("\\|");
            if (parts.length >= 3) {
                File file = new File(parts[0]);
                String name = file.getName();
                long size = 0;
                long modifiedSec = 0;
                try {
                    size = Long.parseLong(parts[1]);
                    modifiedSec = Long.parseLong(parts[2]);
                } catch (Exception ignored) {}

                String caller = "Unknown Caller";
                String dateStr = "";

                String nameWithoutExt = name.replace(".wav", "");
                int lastUnderscore = nameWithoutExt.lastIndexOf('_');
                if (lastUnderscore > 0) {
                    int dateUnderscore = nameWithoutExt.substring(0, lastUnderscore).lastIndexOf('_');
                    if (dateUnderscore > 0) {
                        caller = nameWithoutExt.substring(0, dateUnderscore);
                        dateStr = nameWithoutExt.substring(dateUnderscore + 1).replace('_', ' ');
                    } else {
                        caller = nameWithoutExt.substring(0, lastUnderscore);
                        dateStr = nameWithoutExt.substring(lastUnderscore + 1).replace('-', ':');
                    }
                } else {
                    caller = nameWithoutExt;
                }

                if (dateStr.isEmpty() && modifiedSec > 0) {
                    dateStr = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US).format(new Date(modifiedSec * 1000));
                }

                long durationSec = size / 32000;
                long min = durationSec / 60;
                long sec = durationSec % 60;
                String durationFormatted = String.format(Locale.US, "%02d:%02d", min, sec);
                String sizeFormatted = String.format(Locale.US, "%.1f MB", (double) size / (1024 * 1024));

                String details = "WAV • " + durationFormatted + " • " + sizeFormatted;
                recordingItems.add(new RecordingItem(file, caller, dateStr, details));
            }
        }

        Collections.sort(recordingItems, (a, b) -> b.getFile().getName().compareTo(a.getFile().getName()));
        adapter.notifyDataSetChanged();

        if (recordingItems.isEmpty()) {
            binding.panelRecordings.textEmptyState.setVisibility(View.VISIBLE);
            binding.panelRecordings.recyclerRecordings.setVisibility(View.GONE);
        } else {
            binding.panelRecordings.textEmptyState.setVisibility(View.GONE);
            binding.panelRecordings.recyclerRecordings.setVisibility(View.VISIBLE);
        }
    }

    // ─── External Playback ──────────────────────────────────────────────────

    private void openRecordingFile(RecordingItem item) {
        File cacheFile = new File(getCacheDir(), "temp_open.wav");
        if (cacheFile.exists()) {
            cacheFile.delete();
        }

        boolean copied = ShellManager.copyFile(item.getFile().getAbsolutePath(), cacheFile.getAbsolutePath());
        if (!copied || !cacheFile.exists()) {
            Toast.makeText(this, "Failed to load recording file", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Uri contentUri = FileProvider.getUriForFile(
                    this, "com.github.callrecorder.fileprovider", cacheFile);
            Intent viewIntent = new Intent(Intent.ACTION_VIEW);
            viewIntent.setDataAndType(contentUri, "audio/wav");
            viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(viewIntent);
        } catch (Exception e) {
            Toast.makeText(this, "No application found to play this file", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteConfirmDialog(RecordingItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Recording")
                .setMessage("Are you sure you want to permanently delete the recording of " + item.getCallerName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = ShellManager.deleteFile(item.getFile().getAbsolutePath());
                    if (deleted) {
                        Toast.makeText(this, "Recording deleted", Toast.LENGTH_SHORT).show();
                        loadRecordings();
                    } else {
                        Toast.makeText(this, "Failed to delete file", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void shareRecording(RecordingItem item) {
        File cacheFile = new File(getCacheDir(), "temp_share.wav");
        if (cacheFile.exists()) {
            cacheFile.delete();
        }

        boolean copied = ShellManager.copyFile(item.getFile().getAbsolutePath(), cacheFile.getAbsolutePath());
        if (!copied || !cacheFile.exists()) {
            Toast.makeText(this, "Failed to prepare file for sharing", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Uri contentUri = FileProvider.getUriForFile(
                    this, "com.github.callrecorder.fileprovider", cacheFile);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("audio/wav");
            shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(shareIntent, "Share Call Recording"));
        } catch (Exception e) {
            Toast.makeText(this, "Error sharing file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showTemplateDialog() {
        EditText input = new EditText(this);
        String currentTemplate = prefs.getString("filename_template", "{date}_{direction}_{phone_number}");
        input.setText(currentTemplate);
        input.setSingleLine(true);

        FrameLayout container = new FrameLayout(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = (int) (24 * getResources().getDisplayMetrics().density);
        params.rightMargin = (int) (24 * getResources().getDisplayMetrics().density);
        params.topMargin = (int) (8 * getResources().getDisplayMetrics().density);
        input.setLayoutParams(params);
        container.addView(input);

        new MaterialAlertDialogBuilder(this)
                .setTitle("File Name Template")
                .setMessage("Define the naming format using tags {date}, {direction}, {phone_number}, and {name}:")
                .setView(container)
                .setPositiveButton("Save", (dialog, which) -> {
                    String value = input.getText().toString().trim();
                    if (!value.isEmpty()) {
                        prefs.edit().putString("filename_template", value).apply();
                        binding.panelSettings.textTemplate.setText(value);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── Callback interface for telephony broadcasts ─────────────────────────

    @Override
    public void onCallStateChanged(String state, String number, String logMessage) {
        runOnUiThread(() -> {
            uiLog(logMessage);
            if (binding != null) {
                binding.panelStatus.textLogs.setText(getActivityLog());
            }
            if (state.equals("SAVED")) {
                loadRecordings();
            }
        });
    }

    public void pickSaveFolder() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION |
                Intent.FLAG_GRANT_READ_URI_PERMISSION |
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        startActivityForResult(intent, REQUEST_CODE_FOLDER);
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
                prefs.edit().putString("save_folder_uri", treeUri.toString()).apply();

                uiLog("Save folder set to: " + saveFolder);
                loadRecordings();
                refreshStatusPanel();

                if (saveFolder.contains("/")) {
                    binding.panelSettings.textSaveFolder.setText(saveFolder.substring(saveFolder.lastIndexOf("/") + 1));
                } else {
                    binding.panelSettings.textSaveFolder.setText(saveFolder);
                }
            }
        }
    }

    // ─── Logging ─────────────────────────────────────────────────────────────

    public void uiLog(String message) {
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        String line = "[" + ts + "] " + message + "\n";
        activityLog.append(line);
        Log.d(TAG, message);
    }

    public static void uiLogStatic(String message) {
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        String line = "[" + ts + "] " + message + "\n";
        activityLog.append(line);
        Log.d(TAG, message);
    }

    public String getActivityLog() {
        return activityLog.toString();
    }

    public void clearLogs() {
        activityLog.setLength(0);
    }
}
