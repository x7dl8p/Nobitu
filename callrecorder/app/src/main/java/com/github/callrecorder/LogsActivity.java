package com.github.callrecorder;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.util.Locale;

import com.github.callrecorder.databinding.ActivityLogsBinding;
import com.github.callrecorder.util.LogStore;
import com.github.callrecorder.util.ThemeHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

@SuppressLint("SetTextI18n")
public class LogsActivity extends AppCompatActivity {

    private static final int TAIL_BYTES = 48 * 1024;

    private ActivityLogsBinding binding;
    private boolean showingAll;
    private final java.util.concurrent.ExecutorService ioExecutor =
            java.util.concurrent.Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        LogStore.init(this);

        binding = ActivityLogsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.btnCopy.setOnClickListener(v -> copyLogs());
        binding.btnClear.setOnClickListener(v -> confirmClear());
        binding.btnExport.setOnClickListener(v -> exportLogs());
        binding.btnLoadAll.setOnClickListener(v -> {
            showingAll = true;
            render();
        });

        render();
    }

    private void render() {
        final boolean all = showingAll;
        ioExecutor.execute(() -> {
            long size = LogStore.sizeBytes();
            int total = LogStore.lineCount();
            boolean truncated = !all && size > TAIL_BYTES;
            String body = truncated ? LogStore.readTail(TAIL_BYTES) : LogStore.read();

            final String content = truncated
                    ? "… showing the most recent entries of " + total + "\n\n" + body
                    : body;

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                binding.btnLoadAll.setVisibility(
                        truncated ? android.view.View.VISIBLE : android.view.View.GONE);
                binding.textLogs.setText(content.isEmpty() ? "No logs recorded yet." : content);
                binding.textSummary.setText(String.format(Locale.US, "%d entries · %.1f KB",
                        total, size / 1024f));
                binding.scrollLogs.post(
                        () -> binding.scrollLogs.fullScroll(android.view.View.FOCUS_DOWN));
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ioExecutor.shutdownNow();
    }

    private void copyLogs() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("NobituLogs", LogStore.read()));
            Toast.makeText(this, "Logs copied", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmClear() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Clear logs")
                .setMessage("Delete all recorded logs? This cannot be undone.")
                .setPositiveButton("Clear", (dialog, which) -> {
                    LogStore.clear();
                    LogStore.append("Logs cleared by user.");
                    render();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void exportLogs() {
        File exported = LogStore.exportTo(getCacheDir());
        if (exported == null) {
            Toast.makeText(this, "Nothing to export", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Uri uri = FileProvider.getUriForFile(this, "com.github.callrecorder.fileprovider", exported);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.putExtra(Intent.EXTRA_SUBJECT, exported.getName());
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "Export logs"));
        } catch (Exception e) {
            Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
