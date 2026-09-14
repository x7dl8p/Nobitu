package com.github.callrecorder;

import static android.content.pm.PackageManager.PERMISSION_GRANTED;

import android.animation.TimeInterpolator;
import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import rikka.shizuku.Shizuku;
import com.github.callrecorder.contact.ContactResolver;
import com.github.callrecorder.databinding.DialogAboutBinding;
import com.github.callrecorder.databinding.MainActivityBinding;
import com.github.callrecorder.recorder.CallStateReceiver;
import com.github.callrecorder.recorder.RecordingNotificationManager;
import com.github.callrecorder.ui.recordings.RecordingAdapter;
import com.github.callrecorder.ui.recordings.RecordingItem;
import com.github.callrecorder.ui.recordings.DateRangePickerBottomSheet;
import com.github.callrecorder.ui.recordings.PlayerBottomSheetDialog;
import com.github.callrecorder.ui.calls.CallHistoryAdapter;
import com.github.callrecorder.ui.calls.CallHistoryItem;
import com.github.callrecorder.ui.calls.CallHistoryRepository;
import com.github.callrecorder.ui.dialer.DialpadBottomSheet;
import com.github.callrecorder.shell.ShellManager;
import com.github.callrecorder.util.ApplicationUtils;
import com.github.callrecorder.util.DialerRoleHelper;
import com.github.callrecorder.util.ThemeHelper;

@SuppressLint({"SetTextI18n", "MissingPermission"})
public class MainActivity extends AppCompatActivity implements CallStateReceiver.CallStateListener {

    private static final String TAG = "CallRecorderMainActivity";
    private static final int REQUEST_CODE_SHIZUKU = 100;
    private static final int REQUEST_CODE_PERMISSIONS = 200;
    private static final int REQUEST_CODE_FOLDER = 300;
    private static final int REQUEST_CODE_CALL_PHONE = 400;
    private static final int REQUEST_CODE_DEFAULT_DIALER = 500;

    private MainActivityBinding binding;
    private static final StringBuilder activityLog = new StringBuilder();
    private String saveFolder = "/sdcard/CallRecordings";
    private SharedPreferences prefs;

    private final List<RecordingItem> allRecordings = new ArrayList<>();
    private List<RecordingItem> recordingItems = new ArrayList<>();
    private Long rangeFrom;
    private Long rangeTo;
    private final java.util.concurrent.ExecutorService ioExecutor =
            java.util.concurrent.Executors.newSingleThreadExecutor();
    private RecordingAdapter adapter;
    private String appliedThemeKey;

    private final List<CallHistoryItem> callHistoryItems = new ArrayList<>();
    private CallHistoryAdapter callHistoryAdapter;
    private String pendingDialNumber;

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
        appliedThemeKey = ThemeHelper.currentThemeKey(this);

        setupBottomNavigation();
        setupContactsPanel();
        setupRecordingsPanel();
        setupDateFilter();
        setupStatusPanel();
        setupSettingsPanel();

        Shizuku.addBinderReceivedListenerSticky(BINDER_RECEIVED_LISTENER);
        Shizuku.addBinderDeadListener(BINDER_DEAD_LISTENER);
        Shizuku.addRequestPermissionResultListener(PERM_RESULT_LISTENER);

        CallStateReceiver.setListener(this);

        ensureStoragePermission();

        uiLog("App started. Nobitu initialized.");
        updateServiceStatus();
        showTab(R.id.nav_contacts);
        handlePlayIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handlePlayIntent(intent);
    }

    private void handlePlayIntent(Intent intent) {
        if (intent == null) return;
        String path = intent.getStringExtra(RecordingNotificationManager.EXTRA_PLAY_FILE_PATH);
        if (path == null) return;
        intent.removeExtra(RecordingNotificationManager.EXTRA_PLAY_FILE_PATH);

        for (RecordingItem item : recordingItems) {
            if (item.getFile().getAbsolutePath().equals(path)) {
                showInAppPlayer(item);
                return;
            }
        }
        File file = new File(path);
        PlayerBottomSheetDialog dialog = PlayerBottomSheetDialog.newInstance(path, file.getName(), "");
        dialog.show(getSupportFragmentManager(), "NotificationPlayerBottomSheet");
    }

    private void ensureStoragePermission() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? android.Manifest.permission.READ_MEDIA_AUDIO
                : android.Manifest.permission.READ_EXTERNAL_STORAGE;
        if (checkSelfPermission(permission) != PERMISSION_GRANTED) {
            requestPermissions(new String[]{permission}, REQUEST_CODE_PERMISSIONS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            loadRecordings();
            loadCallHistory();
        } else if (requestCode == REQUEST_CODE_CALL_PHONE) {
            if (grantResults.length > 0 && grantResults[0] == PERMISSION_GRANTED && pendingDialNumber != null) {
                dialNumber(pendingDialNumber);
            }
            pendingDialNumber = null;
        }
    }

    private void setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            springIcon(item.getItemId());
            return true;
        });
        binding.bottomNav.setSelectedItemId(R.id.nav_contacts);
    }

    private static final TimeInterpolator SPRING = input ->
            (float) (1 - Math.exp(-5 * input) * Math.cos(9 * input));

    private void springIcon(int itemId) {
        View item = binding.bottomNav.findViewById(itemId);
        if (item == null) return;
        View icon = item.findViewById(com.google.android.material.R.id.navigation_bar_item_icon_view);
        if (icon == null) return;

        icon.animate().cancel();
        icon.setScaleX(1.38f);
        icon.setScaleY(1.38f);
        icon.animate().scaleX(1f).scaleY(1f).setDuration(720).setInterpolator(SPRING);
    }

    private void showTab(int itemId) {
        binding.panelContacts.getRoot().setVisibility(itemId == R.id.nav_contacts ? View.VISIBLE : View.GONE);
        binding.panelRecordings.getRoot().setVisibility(itemId == R.id.nav_recordings ? View.VISIBLE : View.GONE);
        binding.panelStatus.getRoot().setVisibility(itemId == R.id.nav_status ? View.VISIBLE : View.GONE);
        binding.panelSettings.getRoot().setVisibility(itemId == R.id.nav_settings ? View.VISIBLE : View.GONE);

        binding.dateFilterButton.setVisibility(
                itemId == R.id.nav_recordings ? View.VISIBLE : View.GONE);

        if (itemId == R.id.nav_contacts) {
            loadCallHistory();
        } else if (itemId == R.id.nav_status) {
            refreshStatusPanel();
        }
    }

    private void setupRecordingsPanel() {
        binding.panelRecordings.recyclerRecordings.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecordingAdapter(recordingItems, new RecordingAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(RecordingItem item, int position) {
                showInAppPlayer(item);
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

    private void showInAppPlayer(RecordingItem item) {
        PlayerBottomSheetDialog dialog = PlayerBottomSheetDialog.newInstance(item, recordingItems);
        dialog.show(getSupportFragmentManager(), "PlayerBottomSheet");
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
        binding.panelStatus.rowStatusFolder.setOnClickListener(v -> openSaveFolderInFileManager());
        refreshStatusPanel();
    }

    private void openSaveFolderInFileManager() {
        String treeUriString = prefs.getString("save_folder_uri", null);
        if (treeUriString != null) {
            try {
                Uri treeUri = Uri.parse(treeUriString);
                Uri docUri = android.provider.DocumentsContract.buildDocumentUriUsingTree(
                        treeUri, android.provider.DocumentsContract.getTreeDocumentId(treeUri));
                Intent viewIntent = new Intent(Intent.ACTION_VIEW);
                viewIntent.setDataAndType(docUri, "vnd.android.document/directory");
                viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(viewIntent);
                return;
            } catch (Exception ignored) {}
        }
        try {
            Intent fallback = new Intent(Intent.ACTION_VIEW);
            fallback.setDataAndType(Uri.parse("content://com.android.externalstorage.documents/root/primary"), "vnd.android.document/root");
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(fallback);
        } catch (Exception e) {
            Toast.makeText(this, "Save folder: " + saveFolder, Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshStatusPanel() {
        if (binding == null) return;

        String deviceName = Build.MANUFACTURER.toUpperCase(Locale.US) + " " + Build.MODEL + " • Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";
        binding.panelStatus.textDeviceInfo.setText(deviceName);

        binding.panelStatus.textLogs.setText(getActivityLog());
        binding.panelStatus.textStatusFolder.setText(saveFolder);
        boolean enabled = prefs.getBoolean("recording_enabled", true);
        binding.panelStatus.textRecordingStatus.setText(enabled ? "Enabled" : "Disabled");
        int recordingColor = enabled ? 0xFF4CAF50 : 0xFFF44336;
        binding.panelStatus.indicatorRecording.setBackgroundTintList(ColorStateList.valueOf(recordingColor));
        updateServiceStatus();
    }

    private void setupContactsPanel() {
        binding.panelContacts.recyclerContacts.setLayoutManager(new LinearLayoutManager(this));
        callHistoryAdapter = new CallHistoryAdapter(callHistoryItems, item -> dialNumber(item.getNumber()));
        binding.panelContacts.recyclerContacts.setAdapter(callHistoryAdapter);

        binding.panelContacts.btnSearch.setOnClickListener(v ->
                startActivity(new Intent(this, ContactSearchActivity.class)));

        binding.panelContacts.fabDialpad.setOnClickListener(v -> {
            DialpadBottomSheet sheet = DialpadBottomSheet.newInstance();
            sheet.setListener(this::dialNumber);
            sheet.show(getSupportFragmentManager(), "DialpadBottomSheet");
        });

        ensureCallLogPermission();
    }

    private void ensureCallLogPermission() {
        List<String> missing = new ArrayList<>();
        if (checkSelfPermission(android.Manifest.permission.READ_CALL_LOG) != PERMISSION_GRANTED) {
            missing.add(android.Manifest.permission.READ_CALL_LOG);
        }
        if (checkSelfPermission(android.Manifest.permission.READ_CONTACTS) != PERMISSION_GRANTED) {
            missing.add(android.Manifest.permission.READ_CONTACTS);
        }
        if (!missing.isEmpty()) {
            requestPermissions(missing.toArray(new String[0]), REQUEST_CODE_PERMISSIONS);
            return;
        }
        loadCallHistory();
    }

    private void loadCallHistory() {
        if (binding == null) return;
        if (checkSelfPermission(android.Manifest.permission.READ_CALL_LOG) != PERMISSION_GRANTED) {
            return;
        }

        binding.panelContacts.progressLoadingContacts.setVisibility(View.VISIBLE);
        ioExecutor.execute(() -> {
            List<CallHistoryItem> scanned = CallHistoryRepository.loadRecent(this, 100);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed() || binding == null) return;
                callHistoryItems.clear();
                callHistoryItems.addAll(scanned);
                callHistoryAdapter.notifyDataSetChanged();
                binding.panelContacts.progressLoadingContacts.setVisibility(View.GONE);

                boolean empty = callHistoryItems.isEmpty();
                binding.panelContacts.textEmptyContacts.setVisibility(empty ? View.VISIBLE : View.GONE);
                binding.panelContacts.recyclerContacts.setVisibility(empty ? View.GONE : View.VISIBLE);
            });
        });
    }

    private void dialNumber(String number) {
        if (number == null || number.trim().isEmpty()) return;
        Uri uri = Uri.fromParts("tel", number, null);
        if (checkSelfPermission(android.Manifest.permission.CALL_PHONE) == PERMISSION_GRANTED) {
            startActivity(new Intent(Intent.ACTION_CALL, uri));
        } else {
            pendingDialNumber = number;
            requestPermissions(new String[]{android.Manifest.permission.CALL_PHONE}, REQUEST_CODE_CALL_PHONE);
        }
    }

    private void refreshDefaultDialerStatus() {
        if (binding == null) return;
        boolean active = DialerRoleHelper.isDefaultDialer(this);
        binding.panelSettings.textDefaultDialerStatus.setText(active ? "Active" : "Not set");
    }

    private void refreshWhitelistCount() {
        if (binding == null) return;
        int count = prefs.getStringSet("ignored_numbers", new HashSet<>()).size();
        binding.panelSettings.textWhitelistCount.setText(
                count == 0 ? "No numbers excluded" : count + " number" + (count == 1 ? "" : "s") + " excluded");
    }

    private static final int NAV_HEIGHT_LABELLED_DP = 80;
    private static final int NAV_HEIGHT_UNLABELLED_DP = Math.round(NAV_HEIGHT_LABELLED_DP * 0.70f);

    private void applyNavLabelVisibility(boolean showLabels) {
        binding.bottomNav.setLabelVisibilityMode(showLabels
                ? com.google.android.material.navigation.NavigationBarView.LABEL_VISIBILITY_LABELED
                : com.google.android.material.navigation.NavigationBarView.LABEL_VISIBILITY_UNLABELED);

        int heightDp = showLabels ? NAV_HEIGHT_LABELLED_DP : NAV_HEIGHT_UNLABELLED_DP;
        ViewGroup.LayoutParams params = binding.bottomNav.getLayoutParams();
        params.height = Math.round(heightDp * getResources().getDisplayMetrics().density);
        binding.bottomNav.setLayoutParams(params);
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

        boolean showNavLabels = prefs.getBoolean("show_nav_labels", true);
        binding.panelSettings.switchNavLabels.setChecked(showNavLabels);
        applyNavLabelVisibility(showNavLabels);
        binding.panelSettings.switchNavLabels.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("show_nav_labels", isChecked).apply();
            applyNavLabelVisibility(isChecked);
        });

        binding.panelSettings.switchAutoIncoming.setChecked(prefs.getBoolean("auto_incoming", true));
        binding.panelSettings.switchAutoIncoming.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean("auto_incoming", isChecked).apply());

        binding.panelSettings.switchAutoOutgoing.setChecked(prefs.getBoolean("auto_outgoing", true));
        binding.panelSettings.switchAutoOutgoing.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean("auto_outgoing", isChecked).apply());

        binding.panelSettings.btnPermissions.setOnClickListener(v -> {
            Intent intent = new Intent(this, PermissionsActivity.class);
            intent.putExtra(PermissionsActivity.EXTRA_FROM_SETTINGS, true);
            startActivity(intent);
        });

        binding.panelSettings.btnWhitelist.setOnClickListener(v ->
                startActivity(new Intent(this, WhitelistActivity.class)));
        refreshWhitelistCount();

        binding.panelSettings.btnDefaultDialer.setOnClickListener(v -> {
            if (!DialerRoleHelper.isDefaultDialer(this)) {
                DialerRoleHelper.requestRole(this, REQUEST_CODE_DEFAULT_DIALER);
            }
        });
        refreshDefaultDialerStatus();

        binding.panelSettings.textThemeColor.setText(ThemeHelper.describeTheme(this));
        binding.panelSettings.btnThemeColor.setOnClickListener(v ->
                startActivity(new Intent(this, ThemeActivity.class)));
        binding.panelSettings.btnAbout.setOnClickListener(v -> showAboutDialog());
    }

    private static final String DEVELOPER_URL = "https://github.com/x7dl8p";

    private void showAboutDialog() {
        DialogAboutBinding aboutBinding = DialogAboutBinding.inflate(getLayoutInflater());
        aboutBinding.aboutTextVersion.setText(
                "Nobitu Call Recorder\nVersion " + BuildConfig.VERSION_NAME
                        + "\n\nLocal call recording powered by Shizuku."
                        + "\nRecordings stay on your device.");
        aboutBinding.aboutRowDeveloper.setOnClickListener(v -> openUrl(DEVELOPER_URL));

        new MaterialAlertDialogBuilder(this)
                .setTitle("About Nobitu")
                .setView(aboutBinding.getRoot())
                .setPositiveButton("OK", null)
                .show();
    }

    private void openUrl(String url) {
        try {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(browserIntent);
        } catch (Exception e) {
            Toast.makeText(this, "No browser available to open " + url, Toast.LENGTH_SHORT).show();
        }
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
            binding.panelStatus.textShizukuUid.setText(shizukuConnected ?
                    "Shell Context: Authorized (UID 2000 Privileged)" :
                    "Shell Context: Authorization Required");
            binding.panelStatus.textLogs.setText(getActivityLog());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (appliedThemeKey != null && !appliedThemeKey.equals(ThemeHelper.currentThemeKey(this))) {
            recreate();
            return;
        }
        updateServiceStatus();
        loadRecordings();
        refreshStatusPanel();
        refreshWhitelistCount();
        refreshDefaultDialerStatus();
        if (binding.panelContacts.getRoot().getVisibility() == View.VISIBLE) {
            loadCallHistory();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ioExecutor.shutdownNow();
        Shizuku.removeBinderReceivedListener(BINDER_RECEIVED_LISTENER);
        Shizuku.removeBinderDeadListener(BINDER_DEAD_LISTENER);
        Shizuku.removeRequestPermissionResultListener(PERM_RESULT_LISTENER);
        CallStateReceiver.setListener(null);
    }

    private void loadRecordings() {
        if (binding == null) return;

        saveFolder = prefs.getString("save_folder", "/sdcard/CallRecordings");
        String folder = saveFolder;

        binding.panelRecordings.progressLoading.setVisibility(View.VISIBLE);
        ioExecutor.execute(() -> {
            List<RecordingItem> scanned = scanRecordings(folder);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed() || binding == null) return;
                allRecordings.clear();
                allRecordings.addAll(scanned);
                binding.panelRecordings.progressLoading.setVisibility(View.GONE);
                applyDateFilter();
            });
        });
    }

    private void setupDateFilter() {
        binding.dateFilterButton.setOnClickListener(v -> {
            Set<Long> days = new HashSet<>();
            for (RecordingItem item : allRecordings) {
                days.add(DateRangePickerBottomSheet.startOfDay(item.getTimestampMs()));
            }
            DateRangePickerBottomSheet sheet =
                    DateRangePickerBottomSheet.newInstance(days, rangeFrom, rangeTo);
            sheet.setOnRangeSelectedListener((from, to) -> {
                rangeFrom = from;
                rangeTo = to;
                applyDateFilter();
            });
            sheet.show(getSupportFragmentManager(), "DateRangePicker");
        });
    }

    private void applyDateFilter() {
        if (binding == null) return;

        recordingItems.clear();
        for (RecordingItem item : allRecordings) {
            long day = DateRangePickerBottomSheet.startOfDay(item.getTimestampMs());
            if (rangeFrom == null || (day >= rangeFrom && day <= rangeTo)) {
                recordingItems.add(item);
            }
        }
        adapter.notifyDataSetChanged();
        binding.dateFilterButton.setText(rangeLabel());

        boolean empty = recordingItems.isEmpty();
        binding.panelRecordings.textEmptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.panelRecordings.recyclerRecordings.setVisibility(empty ? View.GONE : View.VISIBLE);
        binding.panelRecordings.emptyTitle.setText(rangeFrom == null
                ? "No recordings yet" : "Nothing in this range");
        binding.panelRecordings.emptyBody.setText(rangeFrom == null
                ? "Incoming and outgoing calls are recorded automatically and will show up here."
                : "Pick another range, or show all dates.");
    }

    private String rangeLabel() {
        if (rangeFrom == null) return "All dates";
        SimpleDateFormat day = new SimpleDateFormat("d MMM", Locale.US);
        if (rangeFrom.equals(rangeTo)) return day.format(new Date(rangeFrom));
        return day.format(new Date(rangeFrom)) + " – " + day.format(new Date(rangeTo));
    }

    private List<RecordingItem> scanRecordings(String folder) {
        List<RecordingItem> items = new ArrayList<>();
        for (String raw : ShellManager.listFiles(folder)) {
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

                String caller = resolveCallerLabel(name);
                String dateStr = resolveDateLabel(name, modifiedSec);

                long durationSec = size / 32000;
                long min = durationSec / 60;
                long sec = durationSec % 60;
                String durationFormatted = String.format(Locale.US, "%02d:%02d", min, sec);

                items.add(new RecordingItem(file, caller, dateStr,
                        durationFormatted, modifiedSec * 1000));
            }
        }
        Collections.sort(items, (a, b) -> Long.compare(b.getTimestampMs(), a.getTimestampMs()));
        return items;
    }

    private static final Pattern FILE_DATE_PATTERN =
            Pattern.compile("\\d{2}-\\d{2}-\\d{4}_\\d{2}-\\d{2}-\\d{2}");
    private static final Pattern PHONE_PATTERN = Pattern.compile("\\+?\\d[\\d -]{4,}\\d");

    private static final java.util.Map<String, String> contactNameCache =
            new java.util.concurrent.ConcurrentHashMap<>();

    private String resolveCallerLabel(String fileName) {
        String remainder = stripKnownTags(fileName);
        if (remainder.isEmpty()) return "Unknown Caller";

        Matcher phone = PHONE_PATTERN.matcher(remainder);
        if (!phone.find()) return remainder;

        String number = phone.group().replaceAll("[ -]", "");
        String rest = (remainder.substring(0, phone.start()) + " " + remainder.substring(phone.end()))
                .replaceAll("\\s+", " ").trim();
        if (!rest.isEmpty()) return rest;

        String cached = contactNameCache.get(number);
        if (cached == null) {
            cached = ContactResolver.getContactName(this, number);
            contactNameCache.put(number, cached);
        }
        return cached;
    }

    private String resolveDateLabel(String fileName, long modifiedSec) {
        Matcher matcher = FILE_DATE_PATTERN.matcher(fileName);
        if (matcher.find()) {
            try {
                Date parsed = new SimpleDateFormat("dd-MM-yyyy_HH-mm-ss", Locale.US).parse(matcher.group());
                if (parsed != null) return DISPLAY_DATE_FORMAT.format(parsed);
            } catch (Exception ignored) {}
        }
        if (modifiedSec > 0) {
            return DISPLAY_DATE_FORMAT.format(new Date(modifiedSec * 1000));
        }
        return "";
    }

    private static final SimpleDateFormat DISPLAY_DATE_FORMAT =
            new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US);

    private String stripKnownTags(String fileName) {
        String base = fileName.endsWith(".wav")
                ? fileName.substring(0, fileName.length() - 4)
                : fileName;
        return FILE_DATE_PATTERN.matcher(base).replaceAll(" ")
                .replaceAll("(?i)(incoming|outgoing)", " ")
                .replace('_', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }

    private interface CacheReadyAction {
        void onReady(File cacheFile);
    }

    private void withCachedCopy(RecordingItem item, String cacheName, String failureMessage,
                                CacheReadyAction onReady) {
        File cacheFile = new File(getCacheDir(), cacheName);
        if (cacheFile.exists()) {
            cacheFile.delete();
        }

        Toast.makeText(this, "Preparing recording…", Toast.LENGTH_SHORT).show();
        ioExecutor.execute(() -> {
            boolean pulled = ShellManager.pullFile(item.getFile().getAbsolutePath(), cacheFile);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (!pulled) {
                    Toast.makeText(this, failureMessage, Toast.LENGTH_SHORT).show();
                    return;
                }
                onReady.onReady(cacheFile);
            });
        });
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
        withCachedCopy(item, "temp_share.wav", "Failed to prepare file for sharing", cacheFile -> {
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
        });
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
