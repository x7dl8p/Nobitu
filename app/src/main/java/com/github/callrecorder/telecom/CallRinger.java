package com.github.callrecorder.telecom;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

/**
 * Plays the ringtone and vibration for incoming calls. As the ringing InCallService,
 * Nobitu is responsible for this; the system stays silent.
 */
final class CallRinger {

    private static final long[] PATTERN = {0, 1000, 1000};

    private final Context context;
    private Ringtone ringtone;
    private Vibrator vibrator;

    CallRinger(Context context) {
        this.context = context.getApplicationContext();
    }

    void start() {
        if (ringtone != null || vibrator != null) return;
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

    void stop() {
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
