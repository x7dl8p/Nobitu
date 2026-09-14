package com.github.callrecorder.recorder;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.github.callrecorder.MainActivity;
import com.github.callrecorder.R;

public class RecordingService extends Service {

    private static final String TAG = "RecordingService";
    private static final String CHANNEL_ID = "call_recording_active";
    private static final int NOTIF_ID = 2001;

    private static final String EXTRA_CALLER = "caller";

    public static void start(Context context, String caller) {
        try {
            Intent intent = new Intent(context, RecordingService.class);
            intent.putExtra(EXTRA_CALLER, caller);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent);
            } else {
                context.startService(intent);
            }
        } catch (Exception e) {
            Log.e(TAG, "Could not start foreground service", e);
        }
    }

    public static void stop(Context context) {
        try {
            context.stopService(new Intent(context, RecordingService.class));
        } catch (Exception e) {
            Log.e(TAG, "Could not stop foreground service", e);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String caller = intent != null ? intent.getStringExtra(EXTRA_CALLER) : null;
        Notification notification = buildNotification(caller);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
            } else {
                startForeground(NOTIF_ID, notification);
            }
        } catch (Exception e) {
            Log.e(TAG, "startForeground failed", e);
            stopSelf();
        }
        return START_STICKY;
    }

    private Notification buildNotification(@Nullable String caller) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm != null) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Active recording", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Shown while a call is being recorded");
            channel.setShowBadge(false);
            nm.createNotificationChannel(channel);
        }

        PendingIntent contentIntent = PendingIntent.getActivity(
                this, 0, new Intent(this, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT
                        | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_recordings)
                .setContentTitle("Recording call")
                .setContentText(caller == null || caller.isEmpty() ? "In progress" : caller)
                .setOngoing(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(contentIntent)
                .build();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
