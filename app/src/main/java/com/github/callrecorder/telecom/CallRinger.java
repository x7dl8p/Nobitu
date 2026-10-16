package com.github.callrecorder.telecom;

import android.content.Context;
import android.database.ContentObserver;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;

import com.github.callrecorder.util.ThemeHelper;

/**
 * Plays the ringtone and vibration for incoming calls. As the ringing InCallService,
 * Nobitu is responsible for this; the system stays silent.
 */
public final class CallRinger {

    public static final String PREF_VOLUME_SILENCE = "volume_key_silence";
    private static final long SILENCE_MS = 60_000;
    private static final long[] PATTERN = {0, 1000, 1000};

    private static CallRinger current;
    private static long silencedUntil;

    private final Context context;
    private Ringtone ringtone;
    private Vibrator vibrator;
    private ContentObserver volumeObserver;

    CallRinger(Context context) {
        this.context = context.getApplicationContext();
    }

    void start() {
        if (ringtone != null || vibrator != null) return;
        if (System.currentTimeMillis() < silencedUntil) return;
        current = this;
        watchVolumeKeys();
        AudioManager audio = context.getSystemService(AudioManager.class);
        int mode = audio == null ? AudioManager.RINGER_MODE_NORMAL : audio.getRingerMode();

        if (mode == AudioManager.RINGER_MODE_NORMAL) {
            Uri uri = RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_RINGTONE);
            if (uri == null) {
                uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            }
            ringtone = RingtoneManager.getRingtone(context, uri);
            if (ringtone != null) {
                ringtone.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build());
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ringtone.setLooping(true);
                }
                try {
                    ringtone.play();
                } catch (RuntimeException e) {
                    ringtone = null;
                }
            }
        }

        if (mode != AudioManager.RINGER_MODE_SILENT) {
            vibrator = context.getSystemService(Vibrator.class);
            if (vibrator != null && vibrator.hasVibrator()) {
                AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE).build();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(PATTERN, 1), attrs);
                } else {
                    vibrator.vibrate(PATTERN, 1, attrs);
                }
            } else {
                vibrator = null;
            }
        }
    }

    /**
     * Volume key while ringing: stop the ringtone and keep every call silent for a minute.
     * Returns false when the setting is off, so the key keeps its normal behaviour.
     */
    public static boolean silenceByVolumeKey(Context context) {
        boolean enabled = context.getSharedPreferences(ThemeHelper.PREFS, Context.MODE_PRIVATE)
                .getBoolean(PREF_VOLUME_SILENCE, true);
        if (!enabled) return false;
        silencedUntil = System.currentTimeMillis() + SILENCE_MS;
        if (current != null) current.stop();
        return true;
    }

    /** Ring volume changes while ringing come from the volume keys, even with the screen off. */
    private void watchVolumeKeys() {
        volumeObserver = new ContentObserver(new Handler(Looper.getMainLooper())) {
            @Override
            public void onChange(boolean selfChange, Uri uri) {
                if (uri != null && uri.toString().contains("volume")) {
                    silenceByVolumeKey(context);
                }
            }
        };
        context.getContentResolver().registerContentObserver(
                Settings.System.CONTENT_URI, true, volumeObserver);
    }

    void stop() {
        if (volumeObserver != null) {
            context.getContentResolver().unregisterContentObserver(volumeObserver);
            volumeObserver = null;
        }
        if (ringtone != null) {
            ringtone.stop();
            ringtone = null;
        }
        if (vibrator != null) {
            vibrator.cancel();
            vibrator = null;
        }
    }
}
