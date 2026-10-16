package com.github.callrecorder;

import com.github.callrecorder.util.Toasts;
import com.github.callrecorder.util.RecordingSharer;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.github.callrecorder.databinding.ActivityContactRecordingsBinding;
import com.github.callrecorder.shell.ShellManager;
import com.github.callrecorder.ui.calls.CallPeopleRepository;
import com.github.callrecorder.ui.calls.CallPerson;
import com.github.callrecorder.ui.recordings.PlayerBottomSheetDialog;
import com.github.callrecorder.ui.recordings.RecordingAdapter;
import com.github.callrecorder.ui.recordings.RecordingItem;
import com.github.callrecorder.util.ThemeHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

@SuppressLint({"SetTextI18n", "NotifyDataSetChanged"})
public class ContactRecordingsActivity extends AppCompatActivity {

    public static final String EXTRA_NUMBER = "number";
    public static final String EXTRA_NAME = "name";

    private static final SimpleDateFormat DISPLAY_DATE =
            new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US);

    private ActivityContactRecordingsBinding binding;
    private final List<RecordingItem> items = new ArrayList<>();
    private RecordingAdapter adapter;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private String number;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityContactRecordingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        number = getIntent().getStringExtra(EXTRA_NUMBER);
        String name = getIntent().getStringExtra(EXTRA_NAME);

        binding.toolbar.setTitle(name == null || name.trim().isEmpty() ? number : name);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.toolbar.setSubtitle(number);

        binding.recyclerRecordings.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecordingAdapter(items, new RecordingAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(RecordingItem item, int position) {
                PlayerBottomSheetDialog.newInstance(item, items)
                        .show(getSupportFragmentManager(), "PlayerBottomSheet");
            }

            @Override
            public void onDeleteClick(RecordingItem item, int position) {
                confirmDelete(item);
            }

            @Override
            public void onShareClick(RecordingItem item) {
                RecordingSharer.share(ContactRecordingsActivity.this, item.getFile());
            }
        });
        binding.recyclerRecordings.setAdapter(adapter);

        load();
    }

    private void load() {
        String folder = getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE)
                .getString("save_folder", "/sdcard/CallRecordings");
        String key = CallPeopleRepository.normalize(number);

        if (items.isEmpty()) {
            binding.progressLoading.setVisibility(View.VISIBLE);
            binding.textEmpty.setVisibility(View.GONE);
        }

        ioExecutor.execute(() -> {
            List<RecordingItem> found = scan(folder, key);
            CallPerson history = key.isEmpty() ? null : CallPeopleRepository.statsByNumber(this).get(key);
            int calls = history == null ? 0 : history.getCallCount();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                items.clear();
                items.addAll(found);
                adapter.notifyDataSetChanged();

                binding.progressLoading.setVisibility(View.GONE);
                boolean empty = items.isEmpty();
                binding.textEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
                binding.recyclerRecordings.setVisibility(empty ? View.GONE : View.VISIBLE);
                binding.toolbar.setSubtitle(number
                        + " · " + calls + (calls == 1 ? " call" : " calls")
                        + " · " + items.size() + (items.size() == 1 ? " recording" : " recordings"));
            });
        });
    }

    private List<RecordingItem> scan(String folder, String key) {
        List<RecordingItem> found = new ArrayList<>();
        if (key.isEmpty()) {
            return found;
        }

        for (String raw : ShellManager.listFiles(folder)) {
            String[] parts = raw.split("\\|");
            if (parts.length < 3) continue;

            File file = new File(parts[0]);
            if (!CallPeopleRepository.normalize(file.getName()).contains(key)) {
                continue;
            }

            long size = 0;
            long modifiedSec = 0;
            try {
                size = Long.parseLong(parts[1]);
                modifiedSec = Long.parseLong(parts[2]);
            } catch (Exception ignored) {}

            long durationSec = size / 32000;
            String duration = String.format(Locale.US, "%02d:%02d", durationSec / 60, durationSec % 60);
            String dateStr = modifiedSec > 0 ? DISPLAY_DATE.format(new Date(modifiedSec * 1000)) : "";

            found.add(new RecordingItem(file, file.getName(), dateStr, duration, modifiedSec * 1000));
        }

        Collections.sort(found, (a, b) -> Long.compare(b.getTimestampMs(), a.getTimestampMs()));
        return found;
    }

    private void confirmDelete(RecordingItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Recording")
                .setMessage("Permanently delete this recording?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (ShellManager.deleteFile(item.getFile().getAbsolutePath())) {
                        Toasts.show(this, "Recording deleted");
                        load();
                    } else {
                        Toasts.show(this, "Failed to delete file");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ioExecutor.shutdownNow();
    }
}
