package com.github.callrecorder;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.github.callrecorder.databinding.ActivitySettingsDetailBinding;
import com.github.callrecorder.telecom.CallRinger;
import com.github.callrecorder.ui.calls.ScanModel;
import com.github.callrecorder.util.DialerRoleHelper;
import com.github.callrecorder.util.ThemeHelper;
import com.github.callrecorder.util.Toasts;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

@SuppressLint("SetTextI18n")
public class SettingsDetailActivity extends AppCompatActivity {

    public static final String EXTRA_SECTION = "section";
    public static final String SECTION_RECORDING = "recording";
    public static final String SECTION_CALLS = "calls";
    public static final String SECTION_APPEARANCE = "appearance";

    private static final int REQUEST_CODE_FOLDER = 310;

    private ActivitySettingsDetailBinding binding;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        String section = getIntent().getStringExtra(EXTRA_SECTION);
        if (SECTION_CALLS.equals(section)) {
            binding.toolbar.setTitle("Calls and dialer");
            binding.groupCalls.getRoot().setVisibility(View.VISIBLE);
            bindCalls();
        } else if (SECTION_APPEARANCE.equals(section)) {
            binding.toolbar.setTitle("Appearance");
            binding.groupAppearance.getRoot().setVisibility(View.VISIBLE);
            bindAppearance();
        } else {
            binding.toolbar.setTitle("Recording");
            binding.groupRecording.getRoot().setVisibility(View.VISIBLE);
            bindRecording();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (binding.groupCalls.getRoot().getVisibility() == View.VISIBLE) {
            refreshDialerRow();
            refreshWhitelistCount();
        }
        if (binding.groupAppearance.getRoot().getVisibility() == View.VISIBLE) {
            binding.groupAppearance.textThemeColor.setText(ThemeHelper.describeTheme(this));
        }
    }

    private void bindRecording() {
        binding.groupRecording.switchEnableRecording.setChecked(
                prefs.getBoolean("recording_enabled", true));
        binding.groupRecording.switchEnableRecording.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean("recording_enabled", checked).apply());

        showFolder(prefs.getString("save_folder", "/sdcard/CallRecordings"));
        binding.groupRecording.btnPickFolder.setOnClickListener(v -> pickSaveFolder());

        binding.groupRecording.textTemplate.setText(
                prefs.getString("filename_template", "{date}_{direction}_{phone_number}"));
        binding.groupRecording.btnTemplate.setOnClickListener(v -> showTemplateDialog());

        binding.groupRecording.switchAutoIncoming.setChecked(
                prefs.getBoolean("auto_incoming", true));
        binding.groupRecording.switchAutoIncoming.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean("auto_incoming", checked).apply());

        binding.groupRecording.switchAutoOutgoing.setChecked(
                prefs.getBoolean("auto_outgoing", true));
        binding.groupRecording.switchAutoOutgoing.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean("auto_outgoing", checked).apply());

        binding.groupRecording.switchVibrate.setChecked(prefs.getBoolean("vibrate", true));
        binding.groupRecording.switchVibrate.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean("vibrate", checked).apply());
    }

    private void bindCalls() {
        binding.groupCalls.btnDefaultDialer.setOnClickListener(v -> DialerRoleHelper.request(this));
        binding.groupCalls.btnWhitelist.setOnClickListener(v ->
                startActivity(new Intent(this, WhitelistActivity.class)));
        binding.groupCalls.switchVolumeSilence.setChecked(
                prefs.getBoolean(CallRinger.PREF_VOLUME_SILENCE, true));
        binding.groupCalls.switchVolumeSilence.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean(CallRinger.PREF_VOLUME_SILENCE, checked).apply());

        binding.groupCalls.switchScan.setChecked(prefs.getBoolean(ScanModel.PREF_ENABLED, true));
        binding.groupCalls.switchScan.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean(ScanModel.PREF_ENABLED, checked).apply());
        binding.groupCalls.btnScanDownload.setOnClickListener(v -> downloadScanModel());
        binding.groupCalls.rowScan.setOnLongClickListener(v -> {
            if (!ScanModel.isDownloaded(this)) return false;
            confirmRemoveScanModel();
            return true;
        });
        renderScanRow(false);
        ScanModel.refresh(this, () -> renderScanRow(false));
        refreshDialerRow();
        refreshWhitelistCount();
    }

    private void renderScanRow(boolean downloading) {
        if (isFinishing() || isDestroyed()) return;
        boolean ready = ScanModel.isDownloaded(this);
        binding.groupCalls.switchScan.setVisibility(ready ? View.VISIBLE : View.GONE);
        binding.groupCalls.btnScanDownload.setVisibility(ready ? View.GONE : View.VISIBLE);
        binding.groupCalls.btnScanDownload.setEnabled(!downloading);
        if (ready) {
            binding.groupCalls.textScanStatus.setText("Downloaded · hold to remove");
        } else if (!downloading) {
            binding.groupCalls.textScanStatus.setText("Read numbers from photos · needs a download");
        }
    }

    private void confirmRemoveScanModel() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Remove number scanner?")
                .setMessage("The camera button is hidden until you download it again.")
                .setPositiveButton("Remove", (d, w) ->
                        ScanModel.remove(this, () -> renderScanRow(false)))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void downloadScanModel() {
        binding.groupCalls.textScanStatus.setText("Downloading…");
        renderScanRow(true);
        ScanModel.download(this, new ScanModel.Listener() {
            @Override
            public void onProgress(int percent) {
                runOnUiThread(() -> binding.groupCalls.textScanStatus.setText("Downloading " + percent + "%"));
            }

            @Override
            public void onDone(boolean ready) {
                runOnUiThread(() -> {
                    if (!ready) Toasts.show(SettingsDetailActivity.this, "Download failed");
                    renderScanRow(false);
                });
            }
        });
    }

    private void bindAppearance() {
        binding.groupAppearance.textThemeColor.setText(ThemeHelper.describeTheme(this));
        binding.groupAppearance.btnThemeColor.setOnClickListener(v ->
                startActivity(new Intent(this, ThemeActivity.class)));

        binding.groupAppearance.switchNavLabels.setChecked(
                prefs.getBoolean("show_nav_labels", true));
        binding.groupAppearance.switchNavLabels.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean("show_nav_labels", checked).apply());
    }

    private void refreshDialerRow() {
        binding.groupCalls.textDefaultDialer.setText(
                DialerRoleHelper.isDefaultDialer(this) ? "Active" : "Not set");
    }

    private void refreshWhitelistCount() {
        int count = prefs.getStringSet("ignored_numbers", new java.util.HashSet<>()).size();
        binding.groupCalls.textWhitelistCount.setText(
                count == 0 ? "No numbers excluded" : count + " numbers excluded");
    }

    private void showFolder(String folder) {
        binding.groupRecording.textSaveFolder.setText(
                folder.contains("/") ? folder.substring(folder.lastIndexOf("/") + 1) : folder);
    }

    private void pickSaveFolder() {
        startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), REQUEST_CODE_FOLDER);
    }

    private void showTemplateDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(prefs.getString("filename_template", "{date}_{direction}_{phone_number}"));

        new MaterialAlertDialogBuilder(this)
                .setTitle("File Name Template")
                .setMessage("Available: {date} {direction} {phone_number} {name}")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String value = input.getText().toString().trim();
                    if (!value.isEmpty()) {
                        prefs.edit().putString("filename_template", value).apply();
                        binding.groupRecording.textTemplate.setText(value);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_CODE_FOLDER || resultCode != RESULT_OK || data == null) {
            return;
        }
        Uri treeUri = data.getData();
        if (treeUri == null) {
            return;
        }
        try {
            getContentResolver().takePersistableUriPermission(treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        } catch (SecurityException ignored) {
        }
        String folder = toSaveFolder(treeUri);
        prefs.edit()
                .putString("save_folder", folder)
                .putString("save_folder_uri", treeUri.toString())
                .apply();
        showFolder(folder);
    }

    private static String toSaveFolder(Uri treeUri) {
        String path = treeUri.getPath();
        if (path == null) {
            return "/sdcard/CallRecordings";
        }
        if (path.contains("primary:")) {
            return "/sdcard/" + path.substring(path.indexOf("primary:") + 8);
        }
        if (path.contains("tree/")) {
            return "/sdcard/" + path.substring(path.indexOf("tree/") + 5).replace("primary:", "");
        }
        return "/sdcard/CallRecordings";
    }
}
