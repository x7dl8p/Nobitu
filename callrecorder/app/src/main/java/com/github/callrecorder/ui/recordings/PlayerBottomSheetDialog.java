package com.github.callrecorder.ui.recordings;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.github.callrecorder.R;
import com.github.callrecorder.databinding.DialogPlayerBottomSheetBinding;
import com.github.callrecorder.shell.ShellManager;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.color.MaterialColors;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PlayerBottomSheetDialog extends BottomSheetDialogFragment {

    private static final String ARG_FILE_PATH = "file_path";
    private static final String ARG_CALLER_NAME = "caller_name";
    private static final String ARG_DATE_STR = "date_str";
    private static final String ARG_PLAYLIST = "playlist";

    private static final int SEEK_STEP_MS = 10_000;
    private static final float[] SPEEDS = {1.0f, 1.25f, 1.5f, 2.0f};
    private static final String[] SPEED_LABELS = {"1x", "1.25x", "1.5x", "2x"};

    private DialogPlayerBottomSheetBinding binding;
    private MediaPlayer mediaPlayer;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private File cacheFile;
    private boolean isSeeking = false;
    private int speedIndex = 0;
    private boolean isRepeating = false;
    private boolean autoPlayWhenReady = false;
    private final List<RecordingItem> playlist = new ArrayList<>();
    private String currentPath = "";

    public static PlayerBottomSheetDialog newInstance(RecordingItem item) {
        return newInstance(item, null);
    }

    public static PlayerBottomSheetDialog newInstance(RecordingItem item,
                                                      @Nullable List<RecordingItem> playlist) {
        PlayerBottomSheetDialog dialog = newInstance(item.getFile().getAbsolutePath(),
                item.getCallerName(), item.getDateString());
        if (playlist != null && !playlist.isEmpty()) {
            dialog.requireArguments().putSerializable(ARG_PLAYLIST, new ArrayList<>(playlist));
        }
        return dialog;
    }

    public static PlayerBottomSheetDialog newInstance(String filePath, String callerName, String dateStr) {
        PlayerBottomSheetDialog dialog = new PlayerBottomSheetDialog();
        Bundle args = new Bundle();
        args.putString(ARG_FILE_PATH, filePath);
        args.putString(ARG_CALLER_NAME, callerName);
        args.putString(ARG_DATE_STR, dateStr);
        dialog.setArguments(args);
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogPlayerBottomSheetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    private static final float SHEET_HEIGHT_FRACTION = 0.8f;

    @Override
    public void onStart() {
        super.onStart();
        if (!(getDialog() instanceof BottomSheetDialog)) return;

        View sheet = getDialog().findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (sheet == null) return;

        int sheetHeight = Math.round(
                getResources().getDisplayMetrics().heightPixels * SHEET_HEIGHT_FRACTION);

        ViewGroup.LayoutParams params = sheet.getLayoutParams();
        params.height = sheetHeight;
        sheet.setLayoutParams(params);

        BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(sheet);
        behavior.setFitToContents(true);
        behavior.setPeekHeight(sheetHeight);
        behavior.setSkipCollapsed(true);
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        if (args == null) {
            dismiss();
            return;
        }

        String filePath = args.getString(ARG_FILE_PATH, "");
        String callerName = args.getString(ARG_CALLER_NAME, "Call Recording");
        String dateStr = args.getString(ARG_DATE_STR, "");

        Object stored = args.getSerializable(ARG_PLAYLIST);
        if (stored instanceof List) {
            //noinspection unchecked
            playlist.addAll((List<RecordingItem>) stored);
        }
        binding.playerBtnShuffle.setVisibility(playlist.size() > 1 ? View.VISIBLE : View.INVISIBLE);

        bindHeader(filePath, callerName, dateStr);
        setupControls();
        loadAudio(filePath);
    }

    private void bindHeader(String filePath, String callerName, String dateStr) {
        currentPath = filePath;
        binding.playerTextTitle.setText(callerName);
        binding.playerTextDate.setText(dateStr);
        binding.playerAvatarText.setText(initialOf(callerName));
    }

    private String initialOf(String callerName) {
        if (callerName == null || callerName.trim().isEmpty()) return "C";
        return callerName.trim().substring(0, 1).toUpperCase(Locale.US);
    }

    private void loadAudio(String filePath) {
        Context context = getContext();
        if (context == null) return;

        setLoading(true, "Loading recording…");

        File destination = new File(context.getCacheDir(), "player_" + hashCode() + ".wav");
        ioExecutor.execute(() -> {
            boolean pulled = ShellManager.pullFile(filePath, destination);
            handler.post(() -> {
                if (binding == null) return;
                if (!pulled) {
                    setLoading(false, null);
                    binding.playerTextError.setText("Could not read this recording. Check that Shizuku is running.");
                    binding.playerTextError.setVisibility(View.VISIBLE);
                    return;
                }
                cacheFile = destination;
                preparePlayer(destination);
            });
        });
    }

    private void preparePlayer(File file) {
        try {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(
                    new AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
            );
            mediaPlayer.setDataSource(file.getAbsolutePath());
            mediaPlayer.setLooping(isRepeating);
            mediaPlayer.setOnPreparedListener(mp -> {
                if (binding == null) return;
                int duration = mp.getDuration();
                binding.playerSeekbar.setMax(duration);
                binding.playerTextDuration.setText(formatTime(duration));
                binding.playerTextPosition.setText(formatTime(0));
                setLoading(false, null);
                if (autoPlayWhenReady) {
                    autoPlayWhenReady = false;
                    togglePlayPause();
                }
            });
            mediaPlayer.setOnCompletionListener(mp -> {
                if (binding == null) return;
                binding.playerBtnPlayPause.setImageResource(R.drawable.ic_play_arrow);
                binding.playerSeekbar.setProgress(0);
                binding.playerTextPosition.setText(formatTime(0));
                stopProgressUpdate();
            });
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                showPlaybackError("Error playing this recording (" + what + ")");
                return true;
            });
            mediaPlayer.prepareAsync();
        } catch (Exception e) {
            showPlaybackError("This recording could not be played");
        }
    }

    private void showPlaybackError(String message) {
        if (binding == null) return;
        stopProgressUpdate();
        setLoading(false, null);
        binding.playerTextError.setText(message);
        binding.playerTextError.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading, @Nullable String message) {
        if (binding == null) return;
        binding.playerProgressLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.playerTextError.setVisibility(View.GONE);
        if (loading && message != null) {
            binding.playerTextError.setText(message);
        }
        boolean enabled = !loading;
        binding.playerBtnPlayPause.setEnabled(enabled);
        binding.playerBtnRewind.setEnabled(enabled);
        binding.playerBtnForward.setEnabled(enabled);
        binding.playerBtnSpeed.setEnabled(enabled);
        binding.playerBtnOpenExternal.setEnabled(enabled);
        binding.playerSeekbar.setEnabled(enabled);
    }

    private void setupControls() {
        binding.playerBtnPlayPause.setOnClickListener(v -> togglePlayPause());
        binding.playerBtnRewind.setOnClickListener(v -> seekBy(-SEEK_STEP_MS));
        binding.playerBtnForward.setOnClickListener(v -> seekBy(SEEK_STEP_MS));
        binding.playerBtnSpeed.setOnClickListener(v -> cycleSpeed());
        binding.playerBtnOpenExternal.setOnClickListener(v -> openExternal());
        binding.playerBtnRepeat.setOnClickListener(v -> toggleRepeat());
        binding.playerBtnShuffle.setOnClickListener(v -> shuffleToAnother());

        binding.playerSeekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    binding.playerTextPosition.setText(formatTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                isSeeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                isSeeking = false;
                if (mediaPlayer != null) {
                    mediaPlayer.seekTo(seekBar.getProgress());
                }
            }
        });
    }

    private void togglePlayPause() {
        if (mediaPlayer == null) return;
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            binding.playerBtnPlayPause.setImageResource(R.drawable.ic_play_arrow);
            stopProgressUpdate();
        } else {
            mediaPlayer.start();
            binding.playerBtnPlayPause.setImageResource(R.drawable.ic_pause);
            startProgressUpdate();
        }
    }

    private void toggleRepeat() {
        isRepeating = !isRepeating;
        if (mediaPlayer != null) {
            mediaPlayer.setLooping(isRepeating);
        }
        Context context = getContext();
        if (context == null) return;
        int tint = MaterialColors.getColor(binding.playerBtnRepeat,
                isRepeating ? androidx.appcompat.R.attr.colorPrimary
                        : com.google.android.material.R.attr.colorOnSurfaceVariant);
        binding.playerBtnRepeat.setIconTint(ColorStateList.valueOf(tint));
    }

    private void shuffleToAnother() {
        if (playlist.size() < 2) return;

        List<RecordingItem> candidates = new ArrayList<>();
        for (RecordingItem item : playlist) {
            if (!item.getFile().getAbsolutePath().equals(currentPath)) {
                candidates.add(item);
            }
        }
        if (candidates.isEmpty()) return;

        RecordingItem next = candidates.get(new Random().nextInt(candidates.size()));

        releasePlayer();
        binding.playerSeekbar.setProgress(0);
        binding.playerTextPosition.setText(formatTime(0));
        binding.playerBtnPlayPause.setImageResource(R.drawable.ic_play_arrow);

        autoPlayWhenReady = true;
        bindHeader(next.getFile().getAbsolutePath(), next.getCallerName(), next.getDateString());
        loadAudio(next.getFile().getAbsolutePath());
    }

    private void seekBy(int deltaMs) {
        if (mediaPlayer == null) return;
        int target = Math.max(0, Math.min(mediaPlayer.getDuration(),
                mediaPlayer.getCurrentPosition() + deltaMs));
        mediaPlayer.seekTo(target);
        binding.playerSeekbar.setProgress(target);
        binding.playerTextPosition.setText(formatTime(target));
    }

    private void cycleSpeed() {
        speedIndex = (speedIndex + 1) % SPEEDS.length;
        float speed = SPEEDS[speedIndex];
        binding.playerBtnSpeed.setText(SPEED_LABELS[speedIndex]);

        if (mediaPlayer != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                boolean wasPlaying = mediaPlayer.isPlaying();
                PlaybackParams params = mediaPlayer.getPlaybackParams();
                params.setSpeed(speed);
                mediaPlayer.setPlaybackParams(params);
                if (!wasPlaying && mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                }
            } catch (Exception ignored) {}
        }
    }

    private final Runnable updateProgressRunnable = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && mediaPlayer.isPlaying() && !isSeeking && binding != null) {
                int pos = mediaPlayer.getCurrentPosition();
                binding.playerSeekbar.setProgress(pos);
                binding.playerTextPosition.setText(formatTime(pos));
                handler.postDelayed(this, 200);
            }
        }
    };

    private void startProgressUpdate() {
        handler.removeCallbacks(updateProgressRunnable);
        handler.post(updateProgressRunnable);
    }

    private void stopProgressUpdate() {
        handler.removeCallbacks(updateProgressRunnable);
    }

    private String formatTime(int ms) {
        int totalSeconds = ms / 1000;
        return String.format(Locale.US, "%02d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    private void openExternal() {
        Context context = getContext();
        if (context == null) return;
        if (cacheFile == null || !cacheFile.exists()) {
            Toast.makeText(context, "Recording is still loading", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Uri uri = FileProvider.getUriForFile(context, "com.github.callrecorder.fileprovider", cacheFile);
            Intent viewIntent = new Intent(Intent.ACTION_VIEW);
            viewIntent.setDataAndType(uri, "audio/wav");
            viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(viewIntent);
        } catch (Exception e) {
            Toast.makeText(context, "No app found to open audio files", Toast.LENGTH_SHORT).show();
        }
    }

    private void releasePlayer() {
        stopProgressUpdate();
        if (mediaPlayer != null) {
            try {
                mediaPlayer.stop();
            } catch (Exception ignored) {}
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        releasePlayer();
        ioExecutor.shutdownNow();
        if (cacheFile != null && cacheFile.exists()) {
            cacheFile.delete();
        }
        binding = null;
    }
}
