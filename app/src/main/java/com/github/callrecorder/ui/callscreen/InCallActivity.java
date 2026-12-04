package com.github.callrecorder.ui.callscreen;

import com.github.callrecorder.util.Toasts;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.telecom.Call;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.github.callrecorder.R;
import com.github.callrecorder.databinding.ActivityInCallBinding;
import com.github.callrecorder.recorder.CallStateReceiver;
import com.github.callrecorder.ui.calls.CallHistoryItem;
import com.github.callrecorder.ui.calls.CallHistoryRepository;
import com.github.callrecorder.telecom.CallManager;
import com.github.callrecorder.telecom.CallRinger;
import com.github.callrecorder.util.DialerRoleHelper;
import com.github.callrecorder.util.ThemeHelper;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

@SuppressLint("SetTextI18n")
public class InCallActivity extends AppCompatActivity implements CallManager.Listener {

    public static final String ACTION_ANSWER = "com.github.callrecorder.ANSWER";
    public static final String ACTION_DECLINE = "com.github.callrecorder.DECLINE";

    static final String EXTRA_NAME = "name";
    static final String EXTRA_NUMBER = "number";
    private static final String PREF_PROXIMITY = "proximity_enabled";

    private static InCallActivity current;

    private ActivityInCallBinding binding;
    private boolean muted;
    private boolean speakerOn;
    private boolean onHold;
    private boolean timerRunning;
    private boolean proximityEnabled;
    private PowerManager.WakeLock proximityLock;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable recordSync = new Runnable() {
        @Override
        public void run() {
            syncRecording();
            handler.postDelayed(this, 1000);
        }
    };

    public static Intent intent(Context context, String name, String number) {
        return new Intent(context, InCallActivity.class)
                .putExtra(EXTRA_NAME, name)
                .putExtra(EXTRA_NUMBER, number)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        showOverLockScreen();

        binding = ActivityInCallBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String name = getIntent().getStringExtra(EXTRA_NAME);
        String number = getIntent().getStringExtra(EXTRA_NUMBER);
        binding.textName.setText(name == null || name.isEmpty() ? "Unknown" : name);
        binding.textNumber.setText(number == null ? "" : number);
        binding.textAvatar.setText(initial(name));

        binding.btnAnswer.setOnClickListener(v -> CallManager.answer());
        binding.btnDecline.setOnClickListener(v -> CallManager.reject());
        setUpControls();
        binding.textName.setOnClickListener(v -> showHistory());
        binding.textNumber.setOnClickListener(v -> showHistory());
        binding.avatar.setOnClickListener(v -> showHistory());

        if (ACTION_ANSWER.equals(getIntent().getAction())) {
            CallManager.answer();
        } else if (ACTION_DECLINE.equals(getIntent().getAction())) {
            CallManager.reject();
        }
    }

    public static void closeIfOpen() {
        InCallActivity activity = current;
        if (activity != null) {
            activity.runOnUiThread(activity::finishAndRemoveTask);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        current = this;
        CallManager.setListener(this);
        onCallsChanged();
        handler.post(recordSync);
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(recordSync);
        CallManager.clearListener(this);
    }

    @Override
    public void onCallsChanged() {
        runOnUiThread(this::render);
    }

    private void render() {
        Call call = CallManager.primary();
        if (call == null) {
            if (!CallManager.hasCalls() && !DialerRoleHelper.isDefaultDialer(this)) {
                Toasts.show(this, "Not default phone app");
            }
            finishAndRemoveTask();
            return;
        }

        renderIdentity(call);
        syncToggles(call);

        switch (call.getState()) {
            case Call.STATE_RINGING:
                binding.textState.setText("Incoming call");
                break;
            case Call.STATE_DIALING:
            case Call.STATE_CONNECTING:
                binding.textState.setText("Calling");
                showActiveUi();
                break;
            case Call.STATE_HOLDING:
                binding.textState.setText("On hold");
                showActiveUi();
                break;
            case Call.STATE_ACTIVE:
                binding.textState.setText(CallManager.isConference(call) ? "Conference" : "On call");
                showActiveUi();
                startTimer();
                break;
            case Call.STATE_DISCONNECTED:
                finishAndRemoveTask();
                return;
            default:
                break;
        }

        renderSecondCall();
    }

    private void syncToggles(Call call) {
        speakerOn = CallManager.isSpeakerOn();
        int route = CallManager.currentRoute();
        boolean offEarpiece = CallManager.hasExtraRoutes()
                && route != android.telecom.CallAudioState.ROUTE_EARPIECE;
        setActive(binding.controlSpeaker, binding.iconControlSpeaker, speakerOn || offEarpiece);
        binding.labelControlSpeaker.setText(CallManager.hasExtraRoutes()
                ? routeLabel(route) : "Speaker");
        binding.iconControlSpeaker.setImageResource(routeIcon(route));
        syncRecording();
        updateProximity();
        muted = CallManager.isMuted();
        setActive(binding.controlMute, binding.iconControlMute, muted);
        binding.labelControlMute.setText(muted ? "Unmute" : "Mute");
        onHold = call.getState() == Call.STATE_HOLDING;
        setActive(binding.controlHold, binding.iconControlHold, onHold);
        binding.labelControlHold.setText(onHold ? "Resume" : "Hold");
    }

    private void syncRecording() {
        boolean recording = CallStateReceiver.isRecording();
        setActive(binding.controlRecord, binding.iconControlRecord, recording);
        binding.labelControlRecord.setText(recording ? "Recording" : "Record");
        binding.textRecording.setVisibility(
                recording && binding.callControls.getVisibility() == View.VISIBLE
                        ? View.VISIBLE : View.GONE);
    }

    /** Record button toggles recording mid-call; a spinner replaces the icon while the shell works. */
    private void toggleRecording() {
        boolean stop = CallStateReceiver.isRecording();
        setRecordBusy(true);
        Context app = getApplicationContext();
        new Thread(() -> {
            if (stop) {
                CallStateReceiver.stopNow(app);
            } else {
                CallStateReceiver.startNow(app);
            }
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                setRecordBusy(false);
                syncRecording();
            });
        }).start();
    }

    private void setRecordBusy(boolean busy) {
        binding.controlRecord.setEnabled(!busy);
        binding.iconControlRecord.setVisibility(busy ? View.INVISIBLE : View.VISIBLE);
        binding.progressControlRecord.setVisibility(busy ? View.VISIBLE : View.GONE);
    }

    private void setUpProximity() {
        proximityEnabled = getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE)
                .getBoolean(PREF_PROXIMITY, true);
        renderProximityButton();
        binding.btnProximity.setOnClickListener(v -> {
            proximityEnabled = !proximityEnabled;
            getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE).edit()
                    .putBoolean(PREF_PROXIMITY, proximityEnabled).apply();
            renderProximityButton();
            updateProximity();
            Toasts.show(this, proximityEnabled ? "Proximity on" : "Proximity off");
        });
    }

    private void renderProximityButton() {
        binding.btnProximity.setAlpha(proximityEnabled ? 0.8f : 0.3f);
    }

    /** Screen turns off near the ear, unless disabled, on speaker, or still ringing. */
    private void updateProximity() {
        Call call = CallManager.primary();
        boolean want = proximityEnabled && !speakerOn && call != null
                && call.getState() != Call.STATE_RINGING;
        if (want && proximityLock == null) {
            PowerManager power = getSystemService(PowerManager.class);
            if (power == null
                    || !power.isWakeLockLevelSupported(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK)) {
                return;
            }
            try {
                proximityLock = power.newWakeLock(
                        PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, "nobitu:proximity");
                proximityLock.acquire();
            } catch (RuntimeException e) {
                proximityLock = null;
            }
        } else if (!want && proximityLock != null) {
            releaseProximity();
        }
    }

    private void releaseProximity() {
        if (proximityLock != null) {
            if (proximityLock.isHeld()) {
                proximityLock.release(PowerManager.RELEASE_FLAG_WAIT_FOR_NO_PROXIMITY);
            }
            proximityLock = null;
        }
    }

    private void renderIdentity(Call call) {
        if (!CallManager.isConference(call)) {
            return;
        }
        int people = CallManager.conferenceSize();
        binding.textName.setText("Conference call");
        binding.textNumber.setText(people > 0 ? people + " people" : "Merged calls");
        binding.textAvatar.setText("C");
    }

    private void renderSecondCall() {
        boolean second = CallManager.secondary() != null;
        binding.rowSecondCall.setVisibility(second ? View.VISIBLE : View.GONE);

        boolean canSwap = CallManager.canSwap();
        binding.btnSwap.setVisibility(canSwap ? View.VISIBLE : View.GONE);
        binding.btnMerge.setEnabled(CallManager.canMerge());

        // AOSP shows either swap or hold, never both.
        boolean showHold = !canSwap && CallManager.canHold();
        binding.controlHold.setEnabled(showHold);
        binding.controlHold.setAlpha(showHold ? 1f : 0.4f);

        if (second) {
            binding.textSecondCall.setText(
                    CallManager.canMerge() ? "Second call" : "Second call on hold");
        }
    }

    private void showActiveUi() {
        binding.groupDecline.setVisibility(View.GONE);
        binding.labelAnswer.setText("End");
        binding.btnAnswer.setBackgroundTintList(
                ColorStateList.valueOf(getColor(R.color.status_disconnected)));
        binding.btnAnswer.setOnClickListener(v -> CallManager.hangUp());
        binding.callControls.setVisibility(View.VISIBLE);
    }

    private void startTimer() {
        if (timerRunning) {
            return;
        }
        timerRunning = true;
        binding.timer.setBase(SystemClock.elapsedRealtime());
        binding.timer.start();
        binding.timer.setVisibility(View.VISIBLE);
    }

    private void setUpControls() {
        binding.controlMute.setOnClickListener(v -> {
            muted = !muted;
            CallManager.setMuted(muted);
            setActive(binding.controlMute, binding.iconControlMute, muted);
            binding.labelControlMute.setText(muted ? "Unmute" : "Mute");
        });

        binding.controlSpeaker.setOnClickListener(v -> {
            if (CallManager.hasExtraRoutes()) {
                showAudioRoutePicker();
                return;
            }
            speakerOn = !speakerOn;
            CallManager.setSpeaker(speakerOn);
            setActive(binding.controlSpeaker, binding.iconControlSpeaker, speakerOn);
            updateProximity();
        });

        binding.controlHold.setOnClickListener(v -> {
            onHold = !onHold;
            CallManager.setHold(onHold);
            setActive(binding.controlHold, binding.iconControlHold, onHold);
            binding.labelControlHold.setText(onHold ? "Resume" : "Hold");
        });

        binding.controlKeypad.setOnClickListener(v -> toggleKeypad());
        binding.controlAdd.setOnClickListener(v -> startActivity(
                new Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
        binding.controlRecord.setOnClickListener(v -> toggleRecording());
        setUpProximity();

        binding.btnMerge.setOnClickListener(v -> CallManager.merge());
        binding.btnSwap.setOnClickListener(v -> CallManager.swap());

        setUpKeypad();
    }

    private static int routeIcon(int route) {
        switch (route) {
            case android.telecom.CallAudioState.ROUTE_BLUETOOTH: return R.drawable.ic_bluetooth_audio;
            case android.telecom.CallAudioState.ROUTE_WIRED_HEADSET: return R.drawable.ic_headset;
            case android.telecom.CallAudioState.ROUTE_EARPIECE: return R.drawable.ic_phone;
            default: return R.drawable.ic_speaker;
        }
    }

    private static String routeLabel(int route) {
        switch (route) {
            case android.telecom.CallAudioState.ROUTE_SPEAKER: return "Speaker";
            case android.telecom.CallAudioState.ROUTE_BLUETOOTH: return "Bluetooth";
            case android.telecom.CallAudioState.ROUTE_WIRED_HEADSET: return "Headset";
            default: return "Phone";
        }
    }

    /** Lists earpiece, speaker, wired headset and each paired Bluetooth device. */
    @SuppressLint("MissingPermission")
    private void showAudioRoutePicker() {
        if (Build.VERSION.SDK_INT >= 31 && checkSelfPermission(
                android.Manifest.permission.BLUETOOTH_CONNECT)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            // Without it Bluetooth devices can only be listed by a generic name.
            requestPermissions(new String[]{android.Manifest.permission.BLUETOOTH_CONNECT}, 0);
        }

        final List<String> names = new java.util.ArrayList<>();
        final List<Runnable> actions = new java.util.ArrayList<>();
        int checked = -1;
        int mask = CallManager.supportedRoutes();
        int current = CallManager.currentRoute();

        if ((mask & android.telecom.CallAudioState.ROUTE_EARPIECE) != 0) {
            if (current == android.telecom.CallAudioState.ROUTE_EARPIECE) checked = names.size();
            names.add("Phone earpiece");
            actions.add(() -> CallManager.setRoute(android.telecom.CallAudioState.ROUTE_EARPIECE));
        }
        if ((mask & android.telecom.CallAudioState.ROUTE_SPEAKER) != 0) {
            if (current == android.telecom.CallAudioState.ROUTE_SPEAKER) checked = names.size();
            names.add("Speaker");
            actions.add(() -> CallManager.setRoute(android.telecom.CallAudioState.ROUTE_SPEAKER));
        }
        if ((mask & android.telecom.CallAudioState.ROUTE_WIRED_HEADSET) != 0) {
            if (current == android.telecom.CallAudioState.ROUTE_WIRED_HEADSET) checked = names.size();
            names.add("Wired headset");
            actions.add(() -> CallManager.setRoute(android.telecom.CallAudioState.ROUTE_WIRED_HEADSET));
        }
        if ((mask & android.telecom.CallAudioState.ROUTE_BLUETOOTH) != 0) {
            boolean onBluetooth = current == android.telecom.CallAudioState.ROUTE_BLUETOOTH;
            java.util.Collection<android.bluetooth.BluetoothDevice> devices =
                    CallManager.bluetoothDevices();
            android.bluetooth.BluetoothDevice active = CallManager.activeBluetoothDevice();
            if (devices.isEmpty()) {
                if (onBluetooth) checked = names.size();
                names.add("Bluetooth");
                actions.add(() -> CallManager.setRoute(android.telecom.CallAudioState.ROUTE_BLUETOOTH));
            }
            for (android.bluetooth.BluetoothDevice device : devices) {
                if (onBluetooth && (active == null || active.equals(device))) checked = names.size();
                names.add(bluetoothName(device));
                actions.add(() -> CallManager.requestBluetoothDevice(device));
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("Audio output")
                .setSingleChoiceItems(names.toArray(new String[0]), checked, (dialog, which) -> {
                    actions.get(which).run();
                    dialog.dismiss();
                    handler.postDelayed(this::onCallsChanged, 300);
                })
                .show();
    }

    @SuppressLint("MissingPermission")
    private static String bluetoothName(android.bluetooth.BluetoothDevice device) {
        try {
            String name = device.getName();
            return name == null || name.isEmpty() ? "Bluetooth device" : name;
        } catch (SecurityException e) {
            return "Bluetooth device";
        }
    }

    private void setActive(View button, ImageView icon, boolean active) {
        int background = active
                ? MaterialColors.getColor(button, androidx.appcompat.R.attr.colorPrimary)
                : MaterialColors.getColor(button,
                        com.google.android.material.R.attr.colorSurfaceContainerHigh);
        int foreground = active
                ? MaterialColors.getColor(button, com.google.android.material.R.attr.colorOnPrimary)
                : MaterialColors.getColor(button, com.google.android.material.R.attr.colorOnSurface);
        button.setBackgroundTintList(ColorStateList.valueOf(background));
        icon.setImageTintList(ColorStateList.valueOf(foreground));
    }

    private void toggleKeypad() {
        setKeypadVisible(binding.keypad.getRoot().getVisibility() != View.VISIBLE);
    }

    private void setKeypadVisible(boolean visible) {
        binding.keypad.getRoot().setVisibility(visible ? View.VISIBLE : View.GONE);
        binding.rowDtmf.setVisibility(visible ? View.VISIBLE : View.GONE);
        binding.avatar.setVisibility(visible ? View.GONE : View.VISIBLE);
        setActive(binding.controlKeypad, binding.iconControlKeypad, visible);
    }

    private void setUpKeypad() {
        binding.keypad.actionRow.setVisibility(View.GONE);
        binding.keypad.inputBar.setVisibility(View.GONE);
        binding.textDtmf.setText("");
        binding.btnCloseKeypad.setOnClickListener(v -> setKeypadVisible(false));

        bindDigit(binding.keypad.key1, '1');
        bindDigit(binding.keypad.key2, '2');
        bindDigit(binding.keypad.key3, '3');
        bindDigit(binding.keypad.key4, '4');
        bindDigit(binding.keypad.key5, '5');
        bindDigit(binding.keypad.key6, '6');
        bindDigit(binding.keypad.key7, '7');
        bindDigit(binding.keypad.key8, '8');
        bindDigit(binding.keypad.key9, '9');
        bindDigit(binding.keypad.key0, '0');
        bindDigit(binding.keypad.keyStar, '*');
        bindDigit(binding.keypad.keyHash, '#');
    }

    @SuppressLint("ClickableViewAccessibility")
    private void bindDigit(View key, char digit) {
        key.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.setPressed(true);
                    CallManager.startDtmf(digit);
                    binding.textDtmf.setText(binding.textDtmf.getText().toString() + digit);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.setPressed(false);
                    CallManager.stopDtmf();
                    return true;
                default:
                    return false;
            }
        });
    }


    /** Lists earlier calls with this caller so context is one tap away mid-call. */
    private void showHistory() {
        Call call = CallManager.primary();
        if (call == null || CallManager.isConference(call) || call.getDetails().getHandle() == null) {
            return;
        }
        String number = call.getDetails().getHandle().getSchemeSpecificPart();
        List<CallHistoryItem> items = CallHistoryRepository.loadForNumber(this, number, 30);
        if (items.isEmpty()) {
            Toasts.show(this, "No previous calls");
            return;
        }

        String[] rows = new String[items.size()];
        DateFormat format = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
        for (int i = 0; i < items.size(); i++) {
            CallHistoryItem item = items.get(i);
            rows[i] = typeLabel(item.getCallType()) + "  •  "
                    + format.format(new Date(item.getTimestampMs()))
                    + (item.getDurationSec() > 0 ? "  •  " + duration(item.getDurationSec()) : "");
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("Previous calls")
                .setItems(rows, null)
                .setPositiveButton("Close", null)
                .show();
    }

    private static String typeLabel(int type) {
        switch (type) {
            case CallHistoryItem.TYPE_OUTGOING:
                return "Outgoing";
            case CallHistoryItem.TYPE_MISSED:
                return "Missed";
            default:
                return "Incoming";
        }
    }

    private static String duration(long seconds) {
        return seconds >= 60 ? (seconds / 60) + "m " + (seconds % 60) + "s" : seconds + "s";
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP
                || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            Call call = CallManager.primary();
            if (call != null && call.getState() == Call.STATE_RINGING
                    && CallRinger.silenceByVolumeKey(this)) {
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    private void showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private static String initial(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        return name.trim().substring(0, 1).toUpperCase(Locale.US);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releaseProximity();
        handler.removeCallbacks(recordSync);
        if (current == this) {
            current = null;
        }
        CallManager.clearListener(this);
        if (!CallManager.hasCalls()) {
            CallScreenNotifier.cancel(this);
        }
    }
}
