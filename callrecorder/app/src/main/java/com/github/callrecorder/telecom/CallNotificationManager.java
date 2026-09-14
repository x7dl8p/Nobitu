package com.github.callrecorder.telecom;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.github.callrecorder.R;

public class CallNotificationManager {

    private static final String CHANNEL_INCOMING = "nobitu_incoming_calls";
    private static final String CHANNEL_ONGOING = "nobitu_ongoing_calls";
    private static final int NOTIFICATION_ID = 1001;

    private final Context context;
    private final NotificationManager manager;

    public CallNotificationManager(Context context) {
        this.context = context.getApplicationContext();
        this.manager = this.context.getSystemService(NotificationManager.class);
        createChannels();
    }

    private void createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || manager == null) {
            return;
        }

        NotificationChannel incoming = new NotificationChannel(
                CHANNEL_INCOMING, "Incoming calls", NotificationManager.IMPORTANCE_HIGH);
        incoming.setDescription("Shows the incoming call screen");
        incoming.setSound(null, null);
        incoming.enableVibration(false);
        incoming.setShowBadge(false);
        incoming.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        manager.createNotificationChannel(incoming);

        NotificationChannel ongoing = new NotificationChannel(
                CHANNEL_ONGOING, "Ongoing calls", NotificationManager.IMPORTANCE_LOW);
        ongoing.setDescription("Shows the call in progress");
        ongoing.setSound(null, null);
        ongoing.setShowBadge(false);
        manager.createNotificationChannel(ongoing);
    }

    public void showIncoming(String displayName, String number) {
        if (manager == null) {
            return;
        }

        PendingIntent fullScreen = activityIntent(InCallActivity.ACTION_SHOW, 0);
        PendingIntent answer = activityIntent(InCallActivity.ACTION_ANSWER, 1);
        PendingIntent decline = broadcastIntent(CallActionReceiver.ACTION_DECLINE, 2);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_INCOMING)
                .setSmallIcon(R.drawable.ic_phone)
                .setContentTitle(displayName)
                .setContentText(subtitle(displayName, number, "Incoming call"))
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setAutoCancel(false)
                .setSilent(true)
                .setFullScreenIntent(fullScreen, true)
                .setContentIntent(fullScreen)
                .addAction(R.drawable.ic_call_end, "Decline", decline)
                .addAction(R.drawable.ic_phone, "Answer", answer);

        manager.notify(NOTIFICATION_ID, builder.build());
    }

    public void showOngoing(String displayName, String number) {
        if (manager == null) {
            return;
        }

        PendingIntent show = activityIntent(InCallActivity.ACTION_SHOW, 0);
        PendingIntent hangup = broadcastIntent(CallActionReceiver.ACTION_HANGUP, 3);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ONGOING)
                .setSmallIcon(R.drawable.ic_phone)
                .setContentTitle(displayName)
                .setContentText(subtitle(displayName, number, "Ongoing call"))
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setSilent(true)
                .setContentIntent(show)
                .addAction(R.drawable.ic_call_end, "Hang up", hangup);

        manager.notify(NOTIFICATION_ID, builder.build());
    }

    public void cancel() {
        if (manager != null) {
            manager.cancel(NOTIFICATION_ID);
        }
    }

    public boolean canUseFullScreenIntent() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE || manager == null) {
            return true;
        }
        return manager.canUseFullScreenIntent();
    }

    private String subtitle(String displayName, String number, String fallback) {
        if (number == null || number.equals(displayName)) {
            return fallback;
        }
        return fallback + " · " + number;
    }

    private PendingIntent activityIntent(String action, int requestCode) {
        Intent intent = new Intent(context, InCallActivity.class);
        intent.setAction(action);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private PendingIntent broadcastIntent(String action, int requestCode) {
        Intent intent = new Intent(context, CallActionReceiver.class);
        intent.setAction(action);
        return PendingIntent.getBroadcast(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
