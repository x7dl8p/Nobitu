package com.github.callrecorder;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ContextThemeWrapper;

import com.github.callrecorder.databinding.ActivityThemeBinding;
import com.github.callrecorder.databinding.DialogHuePickerBinding;
import com.github.callrecorder.util.ThemeHelper;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

@SuppressLint("SetTextI18n")
public class ThemeActivity extends AppCompatActivity {

    private ActivityThemeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityThemeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.switchDarkTheme.setChecked(ThemeHelper.isDarkMode(this));
        binding.switchDarkTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked == ThemeHelper.isDarkMode(this)) return;
            ThemeHelper.setDarkMode(this, isChecked);
            applyAndRecreate();
        });

        buildTemplateSwatches();
        bindCustomRow();
    }

    private void applyAndRecreate() {
        binding.themeLoadingOverlay.setVisibility(View.VISIBLE);
        recreate();
    }

    private void buildTemplateSwatches() {
        binding.templatesContainer.removeAllViews();
        String currentAccent = ThemeHelper.getAccent(this);

        for (int i = 0; i < ThemeHelper.ACCENT_KEYS.length; i++) {
            String key = ThemeHelper.ACCENT_KEYS[i];
            boolean selected = key.equals(currentAccent);
            int color = accentColorOf(ThemeHelper.styleForAccent(key));

            View swatch = createSwatch(color, selected, i > 0);
            swatch.setContentDescription(ThemeHelper.ACCENT_LABELS[i]);
            swatch.setOnClickListener(v -> {
                if (key.equals(ThemeHelper.getAccent(this))) return;
                ThemeHelper.saveAccent(this, key);
                applyAndRecreate();
            });
            binding.templatesContainer.addView(swatch);
        }
    }

    private int accentColorOf(int themeStyle) {
        ContextThemeWrapper themed = new ContextThemeWrapper(this, themeStyle);
        return MaterialColors.getColor(themed, androidx.appcompat.R.attr.colorPrimary, 0);
    }

    private View createSwatch(int color, boolean selected, boolean withStartMargin) {
        int size = dp(48);

        FrameLayout swatch = new FrameLayout(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
        if (withStartMargin) params.setMarginStart(dp(12));
        swatch.setLayoutParams(params);
        swatch.setBackgroundResource(R.drawable.circle_avatar_bg);
        swatch.setBackgroundTintList(ColorStateList.valueOf(color));
        swatch.setClickable(true);
        swatch.setFocusable(true);

        if (selected) {
            ImageView check = new ImageView(this);
            FrameLayout.LayoutParams checkParams =
                    new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER);
            check.setLayoutParams(checkParams);
            check.setImageResource(R.drawable.ic_check);
            check.setImageTintList(ColorStateList.valueOf(onAccentFor(color)));
            swatch.addView(check);
        }
        return swatch;
    }

    private int onAccentFor(int color) {
        return androidx.core.graphics.ColorUtils.calculateLuminance(color) > 0.5
                ? 0xFF1C1C1C : 0xFFFFFFFF;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void bindCustomRow() {
        boolean isCustom = ThemeHelper.ACCENT_CUSTOM.equals(ThemeHelper.getAccent(this));
        int hue = ThemeHelper.getCustomHue(this);
        int color = accentColorOf(ThemeHelper.styleForHue(hue));

        binding.customSwatch.setBackgroundTintList(ColorStateList.valueOf(color));
        binding.customSwatchCheck.setVisibility(isCustom ? View.VISIBLE : View.GONE);
        binding.customSwatchCheck.setImageTintList(ColorStateList.valueOf(onAccentFor(color)));
        binding.textCustomSummary.setText(isCustom
                ? "Using a custom colour (" + hue + "°)"
                : "Pick your own from the colour slider");

        binding.rowCustomColour.setOnClickListener(v -> showHuePicker());
    }

    private void showHuePicker() {
        DialogHuePickerBinding picker = DialogHuePickerBinding.inflate(getLayoutInflater());

        int[] trackColors = new int[ThemeHelper.HUE_COUNT];
        for (int i = 0; i < ThemeHelper.HUE_COUNT; i++) {
            trackColors[i] = accentColorOf(ThemeHelper.styleForHue(i * ThemeHelper.HUE_STEP));
        }
        GradientDrawable track = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, trackColors);
        track.setCornerRadius(dp(12));
        picker.hueTrack.setBackground(track);

        int startIndex = ThemeHelper.getCustomHue(this) / ThemeHelper.HUE_STEP;
        picker.hueSeekbar.setProgress(startIndex);
        updatePickerPreview(picker, startIndex);

        picker.hueSeekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updatePickerPreview(picker, progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        new MaterialAlertDialogBuilder(this)
                .setTitle("Custom colour")
                .setView(picker.getRoot())
                .setPositiveButton("Apply", (dialog, which) -> {
                    ThemeHelper.saveCustomHue(this,
                            picker.hueSeekbar.getProgress() * ThemeHelper.HUE_STEP);
                    applyAndRecreate();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updatePickerPreview(DialogHuePickerBinding picker, int index) {
        int hue = index * ThemeHelper.HUE_STEP;
        int color = accentColorOf(ThemeHelper.styleForHue(hue));
        picker.huePreview.setBackgroundTintList(ColorStateList.valueOf(color));
        picker.huePreviewLabel.setText(hue + "°");
        picker.huePreviewLabel.setTextColor(onAccentFor(color));
    }
}
