package com.github.callrecorder.recorder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

import com.github.callrecorder.MainActivity;
import com.github.callrecorder.R;

public class RecordingNotificationManager {
    private static final String CHANNEL_ID = "call_recordings_channel";
    private static final String CHANNEL_NAME = "Call Recordings";
    private static final int NOTIF_ID_SAVED = 1001;

    public static final String EXTRA_PLAY_FILE_PATH = "play_file_path";

    public static void showSavedNotification(Context context, String filePath, String fileName) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Notifications for completed call recordings");
            nm.createNotificationChannel(channel);
        }

        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra(EXTRA_PLAY_FILE_PATH, filePath);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, filePath.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0)
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_recordings)
                .setContentTitle("Call Recording Saved")
                .setContentText(fileName)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        nm.notify(NOTIF_ID_SAVED, builder.build());
    }
}
