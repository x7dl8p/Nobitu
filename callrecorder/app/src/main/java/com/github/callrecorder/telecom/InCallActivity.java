package com.github.callrecorder.telecom;

import android.app.KeyguardManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.telecom.Call;
import android.telecom.CallAudioState;
import android.view.View;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import com.github.callrecorder.R;
import com.github.callrecorder.contact.ContactResolver;
import com.github.callrecorder.databinding.ActivityInCallBinding;
import com.github.callrecorder.util.ThemeHelper;

public class InCallActivity extends AppCompatActivity implements CallManager.Listener {

    public static final String ACTION_SHOW = "com.github.callrecorder.action.SHOW_CALL";
    public static final String ACTION_ANSWER = "com.github.callrecorder.action.ANSWER_CALL";

    private ActivityInCallBinding binding;
    private boolean muted;
    private boolean speakerOn;
    private boolean timerRunning;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);

        showOverLockScreen();

        binding = ActivityInCallBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnAnswer.setOnClickListener(v -> CallManager.answer());
        binding.btnDecline.setOnClickListener(v -> CallManager.reject());
        binding.btnHangup.setOnClickListener(v -> CallManager.hangup());
        binding.btnMute.setOnClickListener(v -> toggleMute());
        binding.btnSpeaker.setOnClickListener(v -> toggleSpeaker());

        CallManager.addListener(this);

        bindCallerInfo();
        renderState(CallManager.getState());
        handleAction(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        bindCallerInfo();
        renderState(CallManager.getState());
        handleAction(intent);
    }

    private void handleAction(Intent intent) {
        if (intent != null && ACTION_ANSWER.equals(intent.getAction())) {
            intent.setAction(ACTION_SHOW);
            CallManager.answer();
        }
    }

    private void showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            KeyguardManager keyguard = getSystemService(KeyguardManager.class);
            if (keyguard != null) {
                keyguard.requestDismissKeyguard(this, null);
            }
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                    | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void bindCallerInfo() {
        String number = CallManager.getNumber();
        String name = number == null ? "Unknown" : ContactResolver.getContactName(this, number);

        binding.textName.setText(name);
        binding.textNumber.setText(number == null ? "" : number);
        binding.textNumber.setVisibility(
                number == null || number.equals(name) ? View.GONE : View.VISIBLE);

        String initial = (name == null || name.trim().isEmpty())
                ? "?"
                : name.trim().substring(0, 1).toUpperCase(Locale.US);
        binding.textAvatar.setText(initial);
    }

    private void renderState(int state) {
        switch (state) {
            case Call.STATE_RINGING:
                showRinging();
                break;
            case Call.STATE_DIALING:
            case Call.STATE_CONNECTING:
                showDialing();
                break;
            case Call.STATE_ACTIVE:
                showActive();
                break;
            case Call.STATE_DISCONNECTED:
            case Call.STATE_DISCONNECTING:
                finishAndRemoveTask();
                break;
            default:
                break;
        }
    }

    private void showRinging() {
        binding.textStatus.setText("Incoming call");
        binding.textStatus.setVisibility(View.VISIBLE);
        binding.chronometerDuration.setVisibility(View.GONE);
        binding.btnAnswer.setVisibility(View.VISIBLE);
        binding.btnDecline.setVisibility(View.VISIBLE);
        binding.btnHangup.setVisibility(View.GONE);
        binding.activeControlsRow.setVisibility(View.GONE);
    }

    private void showDialing() {
        binding.textStatus.setText("Calling");
        binding.textStatus.setVisibility(View.VISIBLE);
        binding.chronometerDuration.setVisibility(View.GONE);
        binding.btnAnswer.setVisibility(View.GONE);
        binding.btnDecline.setVisibility(View.GONE);
        binding.btnHangup.setVisibility(View.VISIBLE);
        binding.activeControlsRow.setVisibility(View.VISIBLE);
    }

    private void showActive() {
        binding.textStatus.setVisibility(View.GONE);
        binding.chronometerDuration.setVisibility(View.VISIBLE);
        if (!timerRunning) {
            binding.chronometerDuration.setBase(SystemClock.elapsedRealtime());
            binding.chronometerDuration.start();
            timerRunning = true;
        }
        binding.btnAnswer.setVisibility(View.GONE);
        binding.btnDecline.setVisibility(View.GONE);
        binding.btnHangup.setVisibility(View.VISIBLE);
        binding.activeControlsRow.setVisibility(View.VISIBLE);
    }

    private void toggleMute() {
        muted = !muted;
        NobituInCallService service = NobituInCallService.getInstance();
        if (service != null) {
            service.setMuted(muted);
        }
        binding.btnMute.setIconResource(muted ? R.drawable.ic_mic_off : R.drawable.ic_mic_on);
    }

    private void toggleSpeaker() {
        speakerOn = !speakerOn;
        NobituInCallService service = NobituInCallService.getInstance();
        if (service != null) {
            service.setAudioRoute(speakerOn ? CallAudioState.ROUTE_SPEAKER : CallAudioState.ROUTE_EARPIECE);
        }
    }

    @Override
    public void onCallStateChanged(int state) {
        runOnUiThread(() -> renderState(state));
    }

    @Override
    public void onCallRemoved() {
        runOnUiThread(this::finishAndRemoveTask);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        CallManager.removeListener(this);
    }
}
