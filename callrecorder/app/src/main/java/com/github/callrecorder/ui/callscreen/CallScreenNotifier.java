package com.github.callrecorder.ui.callscreen;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Person;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.github.callrecorder.R;

public final class CallScreenNotifier {

    private static final String CHANNEL_ID = "incoming_call_channel";
    private static final String CHANNEL_NAME = "Incoming calls";
    public static final int NOTIFICATION_ID = 2001;

    private CallScreenNotifier() {}

    public static void show(Context context, String name, String number, boolean fullScreen) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) {
            return;
        }
        createChannel(manager);

        Intent screen = InCallActivity.intent(context, name, number);
        PendingIntent open = PendingIntent.getActivity(context, 0, screen,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent answer = action(context, InCallActivity.ACTION_ANSWER, name, number, 1);
        PendingIntent decline = action(context, InCallActivity.ACTION_DECLINE, name, number, 2);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                manager.notify(NOTIFICATION_ID,
                        callStyle(context, name, open, answer, decline, fullScreen));
                return;
            } catch (RuntimeException ignored) {
            }
        }
        manager.notify(NOTIFICATION_ID, twoActions(context, name, open, answer, decline, fullScreen));
    }

    private static Notification callStyle(Context context, String name, PendingIntent open,
                                          PendingIntent answer, PendingIntent decline,
                                          boolean fullScreen) {
        Person caller = new Person.Builder()
                .setName(name)
                .setIcon(Icon.createWithResource(context, R.drawable.ic_phone))
                .setImportant(true)
                .build();

        Notification.Builder builder = new Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_phone)
                .setCategory(Notification.CATEGORY_CALL)
                .setColor(context.getColor(R.color.status_connected))
                .setColorized(true)
                .setOngoing(true)
                .setContentIntent(open)
                .setStyle(Notification.CallStyle.forIncomingCall(caller, decline, answer));

        if (fullScreen) {
            builder.setFullScreenIntent(open, true);
        }
        return builder.build();
    }

    private static Notification twoActions(Context context, String name, PendingIntent open,
                                           PendingIntent answer, PendingIntent decline,
                                           boolean fullScreen) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_phone)
                .setContentTitle(name)
                .setContentText("Incoming call")
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setColor(context.getColor(R.color.status_connected))
                .setColorized(true)
                .setOngoing(true)
                .setContentIntent(open)
                .addAction(R.drawable.ic_call_end, "Decline", decline)
                .addAction(R.drawable.ic_phone, "Answer", answer);

        if (fullScreen) {
            builder.setFullScreenIntent(open, true);
        }
        return builder.build();
    }

    public static void cancel(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.cancel(NOTIFICATION_ID);
        }
    }

    private static PendingIntent action(Context context, String action, String name,
                                        String number, int requestCode) {
        Intent intent = InCallActivity.intent(context, name, number).setAction(action);
        return PendingIntent.getActivity(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void createChannel(NotificationManager manager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("Full screen alerts for incoming calls");
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        channel.enableVibration(true);
        manager.createNotificationChannel(channel);
    }
}
