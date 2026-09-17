package com.github.callrecorder;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Locale;

import com.github.callrecorder.databinding.ActivityDeveloperBinding;
import com.github.callrecorder.shell.ShellManager;
import com.github.callrecorder.util.LogStore;
import com.github.callrecorder.util.ThemeHelper;

@SuppressLint("SetTextI18n")
public class DeveloperActivity extends AppCompatActivity {

    private ActivityDeveloperBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityDeveloperBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setTitle("Developer");
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.groupDev.rowLogs.setOnClickListener(v ->
                startActivity(new Intent(this, LogsActivity.class)));
        binding.groupDev.rowStatusFolder.setOnClickListener(v -> openSaveFolder());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        boolean shellReady = ShellManager.isShellAvailable();
        binding.groupDev.textShizukuStatus.setText(shellReady ? "Connected" : "Disconnected");
        setIndicator(binding.groupDev.indicatorShizuku, shellReady);

        boolean recordingEnabled = getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE)
                .getBoolean("recording_enabled", true);
        binding.groupDev.textRecordingStatus.setText(recordingEnabled ? "Enabled" : "Disabled");
        setIndicator(binding.groupDev.indicatorRecording, recordingEnabled);

        binding.groupDev.textStatusFolder.setText(
                getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE)
                        .getString("save_folder", "/sdcard/CallRecordings"));

        binding.groupDev.textDeviceInfo.setText(Build.MANUFACTURER.toUpperCase(Locale.US)
                + " " + Build.MODEL + " · Android " + Build.VERSION.RELEASE
                + " (API " + Build.VERSION.SDK_INT + ")");

        binding.groupDev.textShizukuUid.setText(shellReady
                ? "Shell UID Context: 2000"
                : "Shell Context: Authorization Required");

        LogStore.init(this);
        binding.groupDev.textLogsSummary.setText(String.format(Locale.US, "%d entries · %.1f KB",
                LogStore.lineCount(), LogStore.sizeBytes() / 1024f));
    }

    private void setIndicator(android.view.View view, boolean ok) {
        int color = ContextCompat.getColor(this,
                ok ? R.color.status_connected : R.color.status_disconnected);
        view.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    private void openSaveFolder() {
        String folder = getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE)
                .getString("save_folder", "/sdcard/CallRecordings");
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(android.net.Uri.parse("content://com.android.externalstorage.documents/root/primary"),
                    "vnd.android.document/directory");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            android.widget.Toast.makeText(this, folder, android.widget.Toast.LENGTH_LONG).show();
        }
    }
}
