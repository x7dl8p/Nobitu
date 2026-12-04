package com.github.callrecorder;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.github.callrecorder.contact.DuplicateContacts;
import com.github.callrecorder.contact.DuplicateGrouper;
import com.github.callrecorder.databinding.ActivityDuplicateContactsBinding;
import com.github.callrecorder.ui.contacts.DuplicateGroupAdapter;
import com.github.callrecorder.util.ThemeHelper;
import com.github.callrecorder.util.Toasts;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Review page for duplicate contacts. Likely duplicates start selected, groups that need a human
 * look start unselected, and every contact can be ticked or unticked before merging.
 */
public class DuplicateContactsActivity extends AppCompatActivity {

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<DuplicateGrouper.Group> groups = new ArrayList<>();
    private ActivityDuplicateContactsBinding binding;
    private DuplicateGroupAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityDuplicateContactsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        adapter = new DuplicateGroupAdapter(groups, this::updateSelectionUi);
        binding.recyclerGroups.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerGroups.setAdapter(adapter);

        binding.btnSelectAll.setOnClickListener(v -> setAllSelected(true));
        binding.btnSelectNone.setOnClickListener(v -> setAllSelected(false));
        binding.btnMerge.setOnClickListener(v -> confirmMerge());

        scan();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        worker.shutdownNow();
    }

    private void scan() {
        binding.progress.setVisibility(View.VISIBLE);
        binding.textEmpty.setVisibility(View.GONE);
        worker.execute(() -> {
            List<DuplicateGrouper.Group> found = DuplicateContacts.find(this);
            mainHandler.post(() -> showGroups(found));
        });
    }

    private void showGroups(List<DuplicateGrouper.Group> found) {
        if (isFinishing() || isDestroyed()) return;
        groups.clear();
        groups.addAll(found);
        adapter.notifyDataSetChanged();

        binding.progress.setVisibility(View.GONE);
        boolean empty = groups.isEmpty();
        binding.textEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.rowSummary.setVisibility(empty ? View.GONE : View.VISIBLE);
        binding.btnMerge.setVisibility(empty ? View.GONE : View.VISIBLE);
        updateSelectionUi();
    }

    private void setAllSelected(boolean selected) {
        for (DuplicateGrouper.Group group : groups) {
            group.selected.clear();
            if (selected) {
                for (DuplicateGrouper.Member member : group.members) {
                    group.selected.add(member.contactId);
                }
            }
        }
        adapter.notifyDataSetChanged();
        updateSelectionUi();
    }

    private int mergeableCount() {
        int count = 0;
        for (DuplicateGrouper.Group group : groups) {
            if (group.isMergeable()) count++;
        }
        return count;
    }

    private void updateSelectionUi() {
        int likely = 0;
        for (DuplicateGrouper.Group group : groups) {
            if (group.confidence == DuplicateGrouper.Confidence.LIKELY) likely++;
        }
        int review = groups.size() - likely;
        binding.textSummary.setText(likely + " likely, " + review + " to check");

        int selected = mergeableCount();
        binding.btnMerge.setEnabled(selected > 0);
        binding.btnMerge.setText(selected == 0 ? "Select contacts to merge"
                : "Merge " + selected + (selected == 1 ? " group" : " groups"));
    }

    private void confirmMerge() {
        int count = mergeableCount();
        new MaterialAlertDialogBuilder(this)
                .setTitle("Merge " + count + (count == 1 ? " group?" : " groups?"))
                .setMessage("The selected contacts in each group are joined into one. "
                        + "Nothing is deleted, and your contacts app can separate them again.")
                .setPositiveButton("Merge", (dialog, which) -> runMerge())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void runMerge() {
        binding.btnMerge.setEnabled(false);
        binding.progress.setVisibility(View.VISIBLE);
        List<DuplicateGrouper.Group> snapshot = new ArrayList<>(groups);
        worker.execute(() -> {
            String message;
            try {
                int merged = DuplicateContacts.merge(this, snapshot);
                message = "Merged " + merged + (merged == 1 ? " group" : " groups");
            } catch (Exception e) {
                message = "Merge failed";
            }
            String result = message;
            mainHandler.post(() -> {
                Toasts.show(this, result);
                scan();
            });
        });
    }
}
