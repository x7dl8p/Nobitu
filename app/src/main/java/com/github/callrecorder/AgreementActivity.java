package com.github.callrecorder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.github.callrecorder.databinding.ActivityAgreementBinding;
import com.github.callrecorder.util.ThemeHelper;

public class AgreementActivity extends AppCompatActivity {

    private ActivityAgreementBinding binding;
    private SharedPreferences prefs;
    private int secondsRemaining = 5;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean timerFinished = false;

    private final Runnable countdownRunnable = new Runnable() {
        @Override
        public void run() {
            secondsRemaining--;
            if (secondsRemaining > 0) {
                binding.btnAccept.setText("Wait " + secondsRemaining + "s");
                handler.postDelayed(this, 1000);
            } else {
                timerFinished = true;
                binding.btnAccept.setText("Accept & Continue");
                updateButtonState();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE);
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityAgreementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.checkboxAgree.setOnCheckedChangeListener((buttonView, isChecked) -> updateButtonState());

        binding.btnAccept.setOnClickListener(v -> {
            prefs.edit().putBoolean("agreement_accepted", true).apply();
            startActivity(new Intent(this, PermissionsActivity.class));
            finish();
        });

        binding.btnAccept.setText("Wait 5s");
        handler.postDelayed(countdownRunnable, 1000);
    }

    private void updateButtonState() {
        binding.btnAccept.setEnabled(timerFinished && binding.checkboxAgree.isChecked());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(countdownRunnable);
    }
}
