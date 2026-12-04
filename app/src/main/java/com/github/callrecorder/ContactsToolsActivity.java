package com.github.callrecorder;

import android.Manifest;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.github.callrecorder.contact.ContactsExporter;
import com.github.callrecorder.contact.ContactsImporter;
import com.github.callrecorder.contact.DuplicateContacts;
import com.github.callrecorder.contact.DuplicateGrouper;
import com.github.callrecorder.databinding.ActivityContactsToolsBinding;
import com.github.callrecorder.util.ThemeHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Settings sub-page for exporting, importing and de-duplicating the phone's contacts. */
public class ContactsToolsActivity extends AppCompatActivity {

    private static final String[] REQUIRED_PERMISSIONS = {
            Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS};
    private static final String[] VCARD_MIME_TYPES = {
            "text/x-vcard", "text/vcard", "text/directory", "application/octet-stream"};
    private static final int PREVIEW_GROUPS = 12;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ActivityContactsToolsBinding binding;
    private Runnable pendingAction;

    private final ActivityResultLauncher<String> exportPicker = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("text/x-vcard"), this::exportTo);
    private final ActivityResultLauncher<String[]> importPicker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), this::importFrom);
    private final ActivityResultLauncher<String[]> permissionRequest = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> onPermissionResult());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityContactsToolsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnExport.setOnClickListener(v -> withPermissions(
                () -> exportPicker.launch(defaultExportName())));
        binding.btnImport.setOnClickListener(v -> withPermissions(
                () -> importPicker.launch(VCARD_MIME_TYPES)));
        binding.btnMerge.setOnClickListener(v -> withPermissions(this::findDuplicates));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        worker.shutdownNow();
    }

    private static String defaultExportName() {
        return "contacts-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date())
                + ".vcf";
    }

    // ------------------------------------------------------------------ permissions

    private void withPermissions(Runnable action) {
        if (hasRequiredPermissions()) {
            action.run();
            return;
        }
        pendingAction = action;
        permissionRequest.launch(REQUIRED_PERMISSIONS);
    }

    private boolean hasRequiredPermissions() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (checkSelfPermission(permission)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private void onPermissionResult() {
        Runnable action = pendingAction;
        pendingAction = null;
        if (action != null && hasRequiredPermissions()) {
            action.run();
        } else {
            showStatus("Contacts permission is required for this.");
        }
    }

    // ------------------------------------------------------------------------ actions

    private void exportTo(Uri target) {
        if (target == null) {
            return;
        }
        runTask("Exporting…", () -> {
            int count = ContactsExporter.export(this, target);
            return count == 0 ? "No contacts to export." : "Exported " + count + " contacts.";
        });
    }

    private void importFrom(Uri source) {
        if (source == null) {
            return;
        }
        runTask("Importing…", () -> {
            ContactsImporter.Result result = ContactsImporter.importFrom(this, source);
            return "Imported " + result.added + " contacts, skipped " + result.skipped
                    + " already saved.";
        });
    }

    private void findDuplicates() {
        setBusy(true);
        showStatus("Looking for duplicates…");
        worker.execute(() -> {
            List<DuplicateGrouper.Group> groups = DuplicateContacts.find(this);
            mainHandler.post(() -> {
                setBusy(false);
                if (groups.isEmpty()) {
                    showStatus("No duplicates found.");
                } else {
                    confirmMerge(groups);
                }
            });
        });
    }

    private void confirmMerge(List<DuplicateGrouper.Group> groups) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(groups.size() + " duplicate groups")
                .setMessage(describe(groups)
                        + "\n\nMerging joins each group into one contact. Nothing is deleted, "
                        + "and your contacts app can separate them again.")
                .setPositiveButton("Merge all", (dialog, which) -> runTask("Merging…", () -> {
                    DuplicateContacts.merge(this, groups);
                    return "Merged " + groups.size() + " duplicate groups.";
                }))
                .setNegativeButton("Cancel", (dialog, which) -> showStatus("Merge cancelled."))
                .show();
    }

    private static String describe(List<DuplicateGrouper.Group> groups) {
        StringBuilder preview = new StringBuilder();
        for (int i = 0; i < Math.min(groups.size(), PREVIEW_GROUPS); i++) {
            preview.append("• ")
                    .append(String.join("  +  ", new LinkedHashSet<>(groups.get(i).names)))
                    .append('\n');
        }
        if (groups.size() > PREVIEW_GROUPS) {
            preview.append("…and ").append(groups.size() - PREVIEW_GROUPS).append(" more");
        }
        return preview.toString().trim();
    }

    // ------------------------------------------------------------------------ plumbing

    /** Runs {@code task} off the main thread and shows its returned message. */
    private void runTask(String progress, Callable<String> task) {
        setBusy(true);
        showStatus(progress);
        worker.execute(() -> {
            String message;
            try {
                message = task.call();
            } catch (Exception e) {
                message = "Failed: " + e.getMessage();
            }
            String result = message;
            mainHandler.post(() -> {
                setBusy(false);
                showStatus(result);
            });
        });
    }

    private void setBusy(boolean busy) {
        binding.btnExport.setEnabled(!busy);
        binding.btnImport.setEnabled(!busy);
        binding.btnMerge.setEnabled(!busy);
    }

    private void showStatus(String message) {
        binding.textStatus.setText(message);
        binding.textStatus.setVisibility(View.VISIBLE);
    }
}
