package com.github.callrecorder;

import com.github.callrecorder.util.Toasts;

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
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import rikka.shizuku.Shizuku;
import com.github.callrecorder.contact.ContactResolver;
import com.github.callrecorder.databinding.DialogAboutBinding;
import com.github.callrecorder.databinding.ItemTopContactBinding;
import com.github.callrecorder.databinding.MainActivityBinding;
import com.github.callrecorder.recorder.CallStateReceiver;
import com.github.callrecorder.recorder.RecordingNotificationManager;
import com.github.callrecorder.ui.recordings.RecordingAdapter;
import com.github.callrecorder.ui.recordings.RecordingCache;
import com.github.callrecorder.ui.recordings.RecordingItem;
import com.github.callrecorder.ui.recordings.DateRangePickerBottomSheet;
import com.github.callrecorder.ui.recordings.PlayerBottomSheetDialog;
import com.github.callrecorder.shell.ShellManager;
import com.github.callrecorder.ui.calls.CallPeopleCache;
import com.github.callrecorder.ui.calls.CallPeopleRepository;
import com.github.callrecorder.ui.calls.TopContact;
import com.github.callrecorder.ui.calls.TopContactsRepository;
import com.github.callrecorder.ui.calls.CallPerson;
import com.github.callrecorder.ui.calls.CallsAdapter;
import com.github.callrecorder.ui.calls.PinStore;
import com.github.callrecorder.ui.dashboard.HeatmapView;
import com.github.callrecorder.util.ApplicationUtils;
import com.github.callrecorder.ui.calls.ScanActivity;
import com.github.callrecorder.ui.calls.ScanModel;
import com.github.callrecorder.ui.calls.ScanResultsSheet;
import com.github.callrecorder.util.LogStore;
import com.google.android.material.color.MaterialColors;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.github.callrecorder.util.MiuiPopupHelper;
import com.github.callrecorder.util.CallPlacer;
import com.github.callrecorder.util.DialerRoleHelper;
import com.github.callrecorder.util.ThemeHelper;

@SuppressLint({"SetTextI18n", "MissingPermission"})
public class MainActivity extends AppCompatActivity implements CallStateReceiver.CallStateListener {

    private static final String TAG = "CallRecorderMainActivity";
    private static final int REQUEST_CODE_SHIZUKU = 100;
    private static final int REQUEST_CODE_PERMISSIONS = 200;
    private static final int REQUEST_CODE_FOLDER = 300;
    private static final int REQUEST_CODE_CALL_PHONE = 400;

    private MainActivityBinding binding;
    private String saveFolder = "/sdcard/CallRecordings";
    private SharedPreferences prefs;

    private final List<RecordingItem> allRecordings = new ArrayList<>();
    private List<RecordingItem> recordingItems = new ArrayList<>();
    private Long rangeFrom;
    private Long rangeTo;
    /** Calls shown before the full call-log scan finishes, so a call that just ended appears at once. */
    private static final int RECENT_CALLS_FIRST = 20;

    private int currentTab = R.id.nav_calls;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final Runnable reloadCalls = this::loadCallPeople;

    /** Camera screen closes after a scan; the results sheet opens over the Calls tab. */
    private final ActivityResultLauncher<Intent> scanNumbers =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        Intent data = result.getData();
                        ArrayList<String> numbers = data == null ? null
                                : data.getStringArrayListExtra(ScanActivity.EXTRA_NUMBERS);
                        if (numbers == null || numbers.isEmpty()) return;
                        binding.bottomNav.setSelectedItemId(R.id.nav_calls);
                        ScanResultsSheet.show(this, numbers);
                    });

    private final java.util.concurrent.ExecutorService ioExecutor =
            java.util.concurrent.Executors.newSingleThreadExecutor();
    private final java.util.concurrent.ExecutorService statsExecutor =
            java.util.concurrent.Executors.newSingleThreadExecutor();
    private RecordingAdapter adapter;
    private String appliedThemeKey;

    private static final List<CallPerson> CALL_PEOPLE_CACHE = new ArrayList<>();

    private final List<CallPerson> callPeople = new ArrayList<>();
    private CallsAdapter callsAdapter;
    private PinStore pinStore;
    private ItemTouchHelper callsTouchHelper;
    private String pendingCallNumber;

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

        pinStore = new PinStore(this);

        setupBottomNavigation();
        setupCallsPanel();
        setupRecordingsPanel();
        setupDateFilter();
        setupDashboard();
        setupSettingsPanel();

        Shizuku.addBinderReceivedListenerSticky(BINDER_RECEIVED_LISTENER);
        Shizuku.addBinderDeadListener(BINDER_DEAD_LISTENER);
        Shizuku.addRequestPermissionResultListener(PERM_RESULT_LISTENER);

        CallStateReceiver.setListener(this);

        ensureStoragePermission();

        uiLog("App started. Nobitu initialized.");
        updateServiceStatus();
        showTab(R.id.nav_calls);
        handlePlayIntent(getIntent());
        handleDialIntent(getIntent());
        getContentResolver().registerContentObserver(
                android.provider.CallLog.Calls.CONTENT_URI, true, callLogObserver);
        registerReceiver(flightModeReceiver,
                new android.content.IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED));
        updateFlightModeHeader();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handlePlayIntent(intent);
        handleDialIntent(intent);
    }

    /** Numbers tapped in other apps (tel: links) open the dialpad with the number filled in. */
    private void handleDialIntent(Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (!Intent.ACTION_DIAL.equals(action) && !Intent.ACTION_VIEW.equals(action)) return;
        Uri data = intent.getData();
        String number = data != null && "tel".equals(data.getScheme())
                ? data.getSchemeSpecificPart() : "";
        intent.setAction(Intent.ACTION_MAIN);
        intent.setData(null);

        Intent dial = new Intent(this, ContactSearchActivity.class)
                .putExtra(ContactSearchActivity.EXTRA_DIAL_MODE, true)
                .putExtra(ContactSearchActivity.EXTRA_NUMBER, number);
        startActivity(dial);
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
            loadCallPeople();
        } else if (requestCode == REQUEST_CODE_CALL_PHONE) {
            if (grantResults.length > 0 && grantResults[0] == PERMISSION_GRANTED
                    && pendingCallNumber != null) {
                placeCall(pendingCallNumber);
            }
            pendingCallNumber = null;
        }
    }

    private void setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            showTab(id);
            springIcon(id);
            binding.bottomNav.postDelayed(() -> refreshTabData(id), 260);
            return true;
        });
        binding.bottomNav.setSelectedItemId(R.id.nav_calls);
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
        currentTab = itemId;
        binding.panelCalls.getRoot().setVisibility(itemId == R.id.nav_calls ? View.VISIBLE : View.GONE);
        binding.panelRecordings.getRoot().setVisibility(itemId == R.id.nav_recordings ? View.VISIBLE : View.GONE);
        binding.panelDashboard.getRoot().setVisibility(itemId == R.id.nav_dashboard ? View.VISIBLE : View.GONE);
        binding.panelSettings.getRoot().setVisibility(itemId == R.id.nav_settings ? View.VISIBLE : View.GONE);

        binding.dateFilterButton.setVisibility(
                itemId == R.id.nav_recordings ? View.VISIBLE : View.GONE);
        binding.btnToolbarSearch.setVisibility(
                itemId == R.id.nav_calls ? View.VISIBLE : View.GONE);
        updateScanButton();

    }

    private void refreshTabData(int itemId) {
        if (isFinishing() || isDestroyed() || binding == null) return;
        if (itemId == R.id.nav_calls) {
            loadCallPeople();
        } else if (itemId == R.id.nav_recordings) {
            loadRecordings();
        } else if (itemId == R.id.nav_dashboard) {
            refreshDashboard();
        }
    }

    private void setupCallsPanel() {
        seedCallPeopleFromDisk();
        binding.panelCalls.recyclerCalls.setLayoutManager(new LinearLayoutManager(this));
        callsAdapter = new CallsAdapter(callPeople, new CallsAdapter.Listener() {
            @Override
            public void onOpenRecordings(CallPerson person) {
                Intent intent = new Intent(MainActivity.this, ContactRecordingsActivity.class);
                intent.putExtra(ContactRecordingsActivity.EXTRA_NUMBER, person.getNumber());
                intent.putExtra(ContactRecordingsActivity.EXTRA_NAME, person.getDisplayName());
                startActivity(intent);
            }

            @Override
            public void onCall(CallPerson person) {
                placeCall(person.getNumber());
            }

            @Override
            public void onTogglePin(CallPerson person) {
                pinStore.toggle(person.getNumber());
                applyPinning();
            }

            @Override
            public void onCopyNumber(CallPerson person) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("Phone number", person.getNumber()));
                    Toasts.show(MainActivity.this, "Number copied");
                }
            }

            @Override
            public void onWhatsApp(CallPerson person) {
                openWhatsApp(person.getNumber());
            }

            @Override
            public void onStartDrag(RecyclerView.ViewHolder holder) {
                callsTouchHelper.startDrag(holder);
            }
        });
        binding.panelCalls.recyclerCalls.setAdapter(callsAdapter);

        callsTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
            @Override
            public boolean isLongPressDragEnabled() {
                return false;
            }

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder source,
                                  @NonNull RecyclerView.ViewHolder target) {
                int from = source.getBindingAdapterPosition();
                int to = target.getBindingAdapterPosition();
                if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) return false;
                if (!callPeople.get(from).isPinned() || !callPeople.get(to).isPinned()) return false;

                pinStore.move(callPeople.get(from).getNumber(), callPeople.get(to).getNumber());
                Collections.swap(callPeople, from, to);
                callsAdapter.notifyItemMoved(from, to);
                return true;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder holder, int direction) {
            }
        });
        callsTouchHelper.attachToRecyclerView(binding.panelCalls.recyclerCalls);

        SwipeRefreshLayout refresh = binding.panelCalls.refreshCalls;
        refresh.setColorSchemeColors(MaterialColors.getColor(refresh, androidx.appcompat.R.attr.colorPrimary));
        refresh.setProgressBackgroundColorSchemeColor(MaterialColors.getColor(refresh,
                com.google.android.material.R.attr.colorSurfaceContainerHigh));
        refresh.setOnRefreshListener(() -> loadCallPeople());

        SwipeRefreshLayout refreshRec = binding.panelRecordings.refreshRecordings;
        refreshRec.setColorSchemeColors(MaterialColors.getColor(refreshRec, androidx.appcompat.R.attr.colorPrimary));
        refreshRec.setProgressBackgroundColorSchemeColor(MaterialColors.getColor(refreshRec,
                com.google.android.material.R.attr.colorSurfaceContainerHigh));
        refreshRec.setOnRefreshListener(this::loadRecordings);

        binding.btnToolbarSearch.setOnClickListener(v ->
                startActivity(new Intent(this, ContactSearchActivity.class)));

        binding.btnToolbarScan.setOnClickListener(v ->
                scanNumbers.launch(new Intent(this, ScanActivity.class)));

        binding.panelCalls.fabDialpad.setOnClickListener(v -> {
            Intent intent = new Intent(this, ContactSearchActivity.class);
            intent.putExtra(ContactSearchActivity.EXTRA_DIAL_MODE, true);
            startActivity(intent);
        });
    }

    private void seedCallPeopleFromDisk() {
        if (!CALL_PEOPLE_CACHE.isEmpty()) {
            return;
        }
        List<CallPerson> cached = CallPeopleCache.read(this);
        if (!cached.isEmpty()) {
            CALL_PEOPLE_CACHE.addAll(
                    CallPeopleRepository.applyPinning(cached, pinStore.getOrder()));
        }
    }

    /** Reloads from the system call log. The refresh spinner only shows when the user pulls. */
    private void loadCallPeople() {
        if (binding == null) return;
        if (checkSelfPermission(android.Manifest.permission.READ_CALL_LOG) != PERMISSION_GRANTED) {
            binding.panelCalls.refreshCalls.setRefreshing(false);
            requestPermissions(new String[]{android.Manifest.permission.READ_CALL_LOG},
                    REQUEST_CODE_PERMISSIONS);
            return;
        }

        if (!CALL_PEOPLE_CACHE.isEmpty() && callPeople.isEmpty()) {
            callPeople.addAll(CALL_PEOPLE_CACHE);
            callsAdapter.notifyDataSetChanged();
            binding.panelCalls.emptyCalls.setVisibility(View.GONE);
            binding.panelCalls.recyclerCalls.setVisibility(View.VISIBLE);
        }

        ioExecutor.execute(() -> {
            // The most recent calls first, so a call that just ended shows up right away.
            List<CallPerson> recent = CallPeopleRepository.loadPeople(this, RECENT_CALLS_FIRST);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed() || binding == null) return;
                List<CallPerson> merged = mergeRecent(recent, new ArrayList<>(callPeople));
                callPeople.clear();
                callPeople.addAll(CallPeopleRepository.applyPinning(merged, pinStore.getOrder()));
                callsAdapter.notifyDataSetChanged();
                if (!callPeople.isEmpty()) {
                    binding.panelCalls.emptyCalls.setVisibility(View.GONE);
                    binding.panelCalls.recyclerCalls.setVisibility(View.VISIBLE);
                }
            });

            List<CallPerson> scanned = CallPeopleRepository.loadPeople(this, CallPeopleRepository.FULL_SCAN);
            final List<CallPerson> people =
                    CallPeopleRepository.withMissingPins(this, scanned, pinStore.getOrder());
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed() || binding == null) return;
                callPeople.clear();
                callPeople.addAll(CallPeopleRepository.applyPinning(people, pinStore.getOrder()));
                CALL_PEOPLE_CACHE.clear();
                CALL_PEOPLE_CACHE.addAll(callPeople);
                callsAdapter.resetPaging();
                callsAdapter.notifyDataSetChanged();
                binding.panelCalls.refreshCalls.setRefreshing(false);

                boolean empty = callPeople.isEmpty();
                binding.panelCalls.emptyCalls.setVisibility(empty ? View.VISIBLE : View.GONE);
                binding.panelCalls.recyclerCalls.setVisibility(empty ? View.GONE : View.VISIBLE);
            });
            CallPeopleCache.write(this, CallPeopleRepository.applyPinning(people, pinStore.getOrder()));
        });
    }

    private final android.content.BroadcastReceiver flightModeReceiver =
            new android.content.BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    updateFlightModeHeader();
                }
            };

    /** Camera icon only on the Calls tab, once the scanner model is downloaded and switched on. */
    private void updateScanButton() {
        if (binding == null || isFinishing() || isDestroyed()) return;
        boolean calls = currentTab == R.id.nav_calls;
        binding.btnToolbarScan.setVisibility(calls
                && ScanModel.isEnabled(this) ? View.VISIBLE : View.GONE);
    }

    /** Flight mode means no calls: the header turns pastel red and says so. */
    private void updateFlightModeHeader() {
        if (binding == null) return;
        boolean on = android.provider.Settings.Global.getInt(getContentResolver(),
                android.provider.Settings.Global.AIRPLANE_MODE_ON, 0) == 1;
        int background = on ? getColor(R.color.flight_mode_bg)
                : MaterialColors.getColor(binding.appBar, com.google.android.material.R.attr.colorSurface);
        int text = on ? getColor(R.color.flight_mode_text)
                : MaterialColors.getColor(binding.appBar, com.google.android.material.R.attr.colorOnSurface);
        binding.appBar.setBackgroundColor(background);
        binding.toolbar.setTitle(on ? "Offline · Flight mode on" : "Nobitu");
        binding.toolbar.setTitleTextColor(text);
        getWindow().setStatusBarColor(background);
        boolean nightMode = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        new androidx.core.view.WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(on || !nightMode);
    }

    /** The system writes the call log a moment after a call ends; reload as soon as it does. */
    private final android.database.ContentObserver callLogObserver =
            new android.database.ContentObserver(uiHandler) {
                @Override
                public void onChange(boolean selfChange) {
                    uiHandler.removeCallbacks(reloadCalls);
                    uiHandler.postDelayed(reloadCalls, 300);
                }
            };

    /**
     * Puts the freshly read recent calls on top of the list already shown. Counts from the short
     * scan are partial, so the larger known count is kept until the full scan replaces everything.
     */
    private static List<CallPerson> mergeRecent(List<CallPerson> recent, List<CallPerson> shown) {
        Map<String, CallPerson> byKey = new LinkedHashMap<>();
        for (CallPerson person : shown) {
            byKey.put(CallPeopleRepository.normalize(person.getNumber()), person);
        }
        for (CallPerson fresh : recent) {
            String key = CallPeopleRepository.normalize(fresh.getNumber());
            CallPerson old = byKey.get(key);
            int count = old == null ? fresh.getCallCount()
                    : Math.max(old.getCallCount(), fresh.getCallCount());
            byKey.put(key, new CallPerson(fresh.getName(), fresh.getNumber(),
                    fresh.getLastCallMs(), fresh.getLastCallType(), count));
        }
        List<CallPerson> merged = new ArrayList<>(byKey.values());
        merged.sort((a, b) -> Long.compare(b.getLastCallMs(), a.getLastCallMs()));
        return merged;
    }

    private void applyPinning() {
        List<CallPerson> reordered = CallPeopleRepository.applyPinning(
                new ArrayList<>(callPeople), pinStore.getOrder());
        callPeople.clear();
        callPeople.addAll(reordered);
        callsAdapter.notifyDataSetChanged();
    }



    private void placeCall(String number) {
        if (number == null || number.trim().isEmpty()) return;
        if (CallPlacer.place(this, number)) {
            return;
        }
        pendingCallNumber = number;
        requestPermissions(new String[]{android.Manifest.permission.CALL_PHONE},
                REQUEST_CODE_CALL_PHONE);
    }

    private void openWhatsApp(String number) {
        String digits = number == null ? "" : number.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + digits));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            Toasts.show(this, "WhatsApp not available");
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
        seedRecordingsFromCache();
    }

    private void showInAppPlayer(RecordingItem item) {
        PlayerBottomSheetDialog dialog = PlayerBottomSheetDialog.newInstance(item, recordingItems);
        dialog.show(getSupportFragmentManager(), "PlayerBottomSheet");
    }

    private void setupDashboard() {
        binding.panelDashboard.heatmap.setOnDayClickListener((dayStart, count) ->
                binding.panelDashboard.textHeatmapSelection.setText(
                        HEATMAP_DATE.format(new Date(dayStart)) + " · "
                                + count + (count == 1 ? " recording" : " recordings")));
        refreshDashboard();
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
            Toasts.show(this, "Save folder: " + saveFolder);
        }
    }

    private static final int TOP_CONTACTS_PAGE = 10;

    private final List<TopContact> topContacts = new ArrayList<>();
    private int topContactsShown = TOP_CONTACTS_PAGE;
    private TopContactsRepository.Sort topSort = TopContactsRepository.Sort.CALLS;
    private TopContactsRepository.Sort loadedTopSort;

    private void refreshTopContacts() {
        if (checkSelfPermission(android.Manifest.permission.READ_CALL_LOG) != PERMISSION_GRANTED) {
            return;
        }
        binding.panelDashboard.btnTopSort.setOnClickListener(this::showTopSortMenu);
        binding.panelDashboard.btnTopMore.setOnClickListener(v -> {
            topContactsShown += TOP_CONTACTS_PAGE;
            renderTopContacts();
        });

        if (loadedTopSort == topSort && !topContacts.isEmpty()) {
            renderTopContacts();
            return;
        }

        // Own thread: this scan must never queue in front of the Calls or Recordings load.
        statsExecutor.execute(() -> {
            List<TopContact> loaded = TopContactsRepository.load(this, topSort);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed() || binding == null) return;
                topContacts.clear();
                topContacts.addAll(loaded);
                loadedTopSort = topSort;
                renderTopContacts();
            });
        });
    }

    private void showTopSortMenu(View anchor) {
        android.widget.PopupMenu menu = new android.widget.PopupMenu(this, anchor);
        menu.getMenu().add(0, 0, 0, "Most calls");
        menu.getMenu().add(0, 1, 1, "Longest duration");
        menu.setOnMenuItemClickListener(item -> {
            TopContactsRepository.Sort chosen = item.getItemId() == 1
                    ? TopContactsRepository.Sort.DURATION
                    : TopContactsRepository.Sort.CALLS;
            if (chosen != topSort) {
                topSort = chosen;
                topContactsShown = TOP_CONTACTS_PAGE;
                refreshTopContacts();
            }
            return true;
        });
        menu.show();
    }

    private void renderTopContacts() {
        LinearLayout container = binding.panelDashboard.containerTopContacts;
        container.removeAllViews();

        int count = Math.min(topContactsShown, topContacts.size());
        for (int i = 0; i < count; i++) {
            TopContact person = topContacts.get(i);
            ItemTopContactBinding row = ItemTopContactBinding.inflate(
                    getLayoutInflater(), container, false);

            String display = person.getDisplayName();
            row.textName.setText(display);
            row.textAvatar.setText(display.isEmpty()
                    ? "?" : display.substring(0, 1).toUpperCase(Locale.US));
            row.textValue.setText(topSort == TopContactsRepository.Sort.CALLS
                    ? person.getCallCount() + " calls"
                    : formatDuration(person.getTotalSeconds()));

            row.getRoot().setOnClickListener(v -> {
                Intent intent = new Intent(this, ContactRecordingsActivity.class);
                intent.putExtra(ContactRecordingsActivity.EXTRA_NUMBER, person.getNumber());
                intent.putExtra(ContactRecordingsActivity.EXTRA_NAME, display);
                startActivity(intent);
            });
            container.addView(row.getRoot());
        }

        binding.panelDashboard.btnTopMore.setVisibility(
                topContacts.size() > count ? View.VISIBLE : View.GONE);
    }

    private static String formatDuration(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        return minutes > 0 ? minutes + "m" : seconds + "s";
    }

    private void refreshDashboard() {
        if (binding == null) return;

        String deviceName = Build.MANUFACTURER.toUpperCase(Locale.US) + " " + Build.MODEL + " • Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";

        boolean enabled = prefs.getBoolean("recording_enabled", true);
        int recordingColor = enabled ? 0xFF4CAF50 : 0xFFF44336;

        refreshHeatmap();
        refreshTopContacts();
        refreshLogsSummary();
        updateServiceStatus();
    }

    private static final SimpleDateFormat HEATMAP_DATE =
            new SimpleDateFormat("d MMM yyyy", Locale.US);

    private void refreshHeatmap() {
        Map<Long, Integer> perDay = new HashMap<>();
        long totalBytes = 0;
        long weekStart = HeatmapView.startOfDay(System.currentTimeMillis()) - 6L * 24 * 60 * 60 * 1000;
        int thisWeek = 0;

        for (RecordingItem item : allRecordings) {
            long day = HeatmapView.startOfDay(item.getTimestampMs());
            Integer current = perDay.get(day);
            perDay.put(day, current == null ? 1 : current + 1);
            totalBytes += item.getFile().length();
            if (day >= weekStart) {
                thisWeek++;
            }
        }

        binding.panelDashboard.heatmap.setData(perDay);
        binding.panelDashboard.textHeatmapHint.setText("Last 17 weeks");
        binding.panelDashboard.statTotal.setText(String.valueOf(allRecordings.size()));
        binding.panelDashboard.statWeek.setText(String.valueOf(thisWeek));
        binding.panelDashboard.statStorage.setText(formatSize(totalBytes));

        long busiestDay = 0;
        int busiestCount = 0;
        for (Map.Entry<Long, Integer> entry : perDay.entrySet()) {
            if (entry.getValue() > busiestCount) {
                busiestCount = entry.getValue();
                busiestDay = entry.getKey();
            }
        }
        binding.panelDashboard.statStreak.setText(
                busiestCount == 0 ? "-" : String.valueOf(busiestCount));
        binding.panelDashboard.textHeatmapSelection.setText(busiestCount == 0
                ? "No recordings yet"
                : "Busiest: " + HEATMAP_DATE.format(new Date(busiestDay))
                        + " · " + busiestCount + (busiestCount == 1 ? " recording" : " recordings"));
    }

    private void refreshLogsSummary() {
    }

    private String formatSize(long bytes) {
        if (bytes <= 0) return "0 MB";
        if (bytes >= 1024L * 1024 * 1024) {
            return String.format(Locale.US, "%.1f GB", bytes / (1024f * 1024 * 1024));
        }
        return String.format(Locale.US, "%.0f MB", bytes / (1024f * 1024));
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
        binding.panelSettings.navRecording.setOnClickListener(v ->
                openSettingsSection(SettingsDetailActivity.SECTION_RECORDING));
        binding.panelSettings.navCalls.setOnClickListener(v ->
                openSettingsSection(SettingsDetailActivity.SECTION_CALLS));
        binding.panelSettings.navAppearance.setOnClickListener(v ->
                openSettingsSection(SettingsDetailActivity.SECTION_APPEARANCE));

        binding.panelSettings.navContacts.setOnClickListener(v ->
                startActivity(new Intent(this, ContactsToolsActivity.class)));

        binding.panelSettings.navPermissions.setOnClickListener(v -> {
            Intent intent = new Intent(this, PermissionsActivity.class);
            intent.putExtra(PermissionsActivity.EXTRA_FROM_SETTINGS, true);
            startActivity(intent);
        });

        binding.panelSettings.navAbout.setOnClickListener(v -> showAboutDialog());
        binding.panelSettings.navDeveloper.setOnClickListener(v ->
                startActivity(new Intent(this, DeveloperActivity.class)));

        boolean developer = prefs.getBoolean("developer_mode", false);
        binding.panelSettings.switchDeveloper.setChecked(developer);
        binding.panelSettings.groupDeveloper.setVisibility(developer ? View.VISIBLE : View.GONE);
        binding.panelSettings.switchDeveloper.setOnCheckedChangeListener((v, checked) -> {
            prefs.edit().putBoolean("developer_mode", checked).apply();
            binding.panelSettings.groupDeveloper.setVisibility(checked ? View.VISIBLE : View.GONE);
        });

        applyNavLabelVisibility(prefs.getBoolean("show_nav_labels", true));
    }

    private void openSettingsSection(String section) {
        Intent intent = new Intent(this, SettingsDetailActivity.class);
        intent.putExtra(SettingsDetailActivity.EXTRA_SECTION, section);
        startActivity(intent);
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
            Toasts.show(this, "No browser found");
        }
    }

    private void updateServiceStatus() {
        boolean shizukuConnected = false;
        try {
            shizukuConnected = Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PERMISSION_GRANTED;
        } catch (Exception ignored) {}

        if (binding != null) {
            int color = shizukuConnected ? 0xFF4CAF50 : 0xFFF44336;
            }
    }

    private boolean popupPromptShown;

    /** On MIUI the call screen can't open until background pop-ups are allowed. */
    private void promptBackgroundPopups() {
        if (popupPromptShown || !DialerRoleHelper.isDefaultDialer(this)
                || MiuiPopupHelper.canStartFromBackground(this)) {
            return;
        }
        popupPromptShown = true;
        new MaterialAlertDialogBuilder(this)
                .setTitle("Allow call screen")
                .setMessage("Turn on \"Display pop-up windows while running in the background\" so Nobitu's call screen can open during calls.")
                .setPositiveButton("Open settings", (d, w) -> MiuiPopupHelper.open(this))
                .setNegativeButton("Later", null)
                .show();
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
        refreshDashboard();
        promptBackgroundPopups();
        // The model can be downloaded or removed outside the app; recheck and refresh the icon.
        ScanModel.refresh(this, this::updateScanButton);
        updateScanButton();
        if (binding.panelCalls.getRoot().getVisibility() == View.VISIBLE) {
            loadCallPeople();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        getContentResolver().unregisterContentObserver(callLogObserver);
        try {
            unregisterReceiver(flightModeReceiver);
        } catch (IllegalArgumentException ignored) {
            // Never registered: onCreate left early for onboarding.
        }
        uiHandler.removeCallbacks(reloadCalls);
        ioExecutor.shutdownNow();
        statsExecutor.shutdownNow();
        Shizuku.removeBinderReceivedListener(BINDER_RECEIVED_LISTENER);
        Shizuku.removeBinderDeadListener(BINDER_DEAD_LISTENER);
        Shizuku.removeRequestPermissionResultListener(PERM_RESULT_LISTENER);
        CallStateReceiver.setListener(null);
    }

    private static final int FIRST_PAGE = 10;
    private final java.util.concurrent.atomic.AtomicInteger recordingsLoadId =
            new java.util.concurrent.atomic.AtomicInteger();

    private File recordingsCacheFile() {
        return new File(getCacheDir(), "recordings.tsv");
    }

    /** Shows the previous scan immediately, before the first fresh one finishes. */
    private void seedRecordingsFromCache() {
        List<RecordingItem> cached = RecordingCache.read(recordingsCacheFile());
        if (!cached.isEmpty()) {
            allRecordings.addAll(cached);
            applyDateFilter();
        }
    }

    /**
     * Scans in the background and never blanks the list: the old items stay on screen, the ten
     * newest are swapped in as soon as they are ready, then the rest follow.
     */
    private void loadRecordings() {
        if (binding == null) return;

        saveFolder = prefs.getString("save_folder", "/sdcard/CallRecordings");
        String folder = saveFolder;
        int loadId = recordingsLoadId.incrementAndGet();

        ioExecutor.execute(() -> {
            List<String[]> rows = listRecordingRows(folder);
            List<RecordingItem> newest = toItems(rows.subList(0, Math.min(FIRST_PAGE, rows.size())));
            boolean everythingFits = rows.size() <= FIRST_PAGE;
            runOnUiThread(() -> {
                if (loadId != recordingsLoadId.get() || isFinishing() || isDestroyed()
                        || binding == null) return;
                binding.panelRecordings.refreshRecordings.setRefreshing(false);
                if (everythingFits || allRecordings.isEmpty()) {
                    showRecordings(newest, everythingFits);
                }
            });
            if (everythingFits) {
                RecordingCache.write(recordingsCacheFile(), newest);
                return;
            }

            List<RecordingItem> all = new ArrayList<>(newest);
            all.addAll(toItems(rows.subList(FIRST_PAGE, rows.size())));
            RecordingCache.write(recordingsCacheFile(), all);
            runOnUiThread(() -> {
                if (loadId != recordingsLoadId.get() || isFinishing() || isDestroyed()
                        || binding == null) return;
                showRecordings(all, true);
            });
        });
    }

    private void showRecordings(List<RecordingItem> items, boolean complete) {
        allRecordings.clear();
        allRecordings.addAll(items);
        applyDateFilter();
        if (complete) refreshHeatmap();
    }

    /** Raw rows {path, size, modifiedSeconds}, newest first. Cheap: no name lookups. */
    private List<String[]> listRecordingRows(String folder) {
        List<String[]> rows = new ArrayList<>();
        for (String raw : ShellManager.listFiles(folder)) {
            String[] parts = raw.split("\\|");
            if (parts.length >= 3) rows.add(parts);
        }
        Collections.sort(rows, (a, b) -> Long.compare(parseLong(b[2]), parseLong(a[2])));
        return rows;
    }

    private static long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private List<RecordingItem> toItems(List<String[]> rows) {
        List<RecordingItem> items = new ArrayList<>(rows.size());
        for (String[] parts : rows) {
            File file = new File(parts[0]);
            long modifiedSec = parseLong(parts[2]);
            long durationSec = parseLong(parts[1]) / 32000;
            items.add(new RecordingItem(file, resolveCallerLabel(file.getName()),
                    resolveDateLabel(file.getName(), modifiedSec),
                    String.format(Locale.US, "%02d:%02d", durationSec / 60, durationSec % 60),
                    modifiedSec * 1000));
        }
        return items;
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
        adapter.resetPaging();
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

        Toasts.show(this, "Preparing recording…");
        ioExecutor.execute(() -> {
            boolean pulled = ShellManager.pullFile(item.getFile().getAbsolutePath(), cacheFile);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (!pulled) {
                    Toasts.show(this, failureMessage);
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
                        Toasts.show(this, "Recording deleted");
                        loadRecordings();
                    } else {
                        Toasts.show(this, "Failed to delete file");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void shareRecording(RecordingItem item) {
        com.github.callrecorder.util.RecordingSharer.share(this, item.getFile());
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

        if (requestCode == DialerRoleHelper.REQUEST_CODE) {
            return;
        }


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
                refreshDashboard();

            }
        }
    }

    public void uiLog(String message) {
        LogStore.append(message);
        Log.d(TAG, message);
    }

    public static void uiLogStatic(String message) {
        LogStore.append(message);
        Log.d(TAG, message);
    }

    public String getActivityLog() {
        return LogStore.read();
    }
}
