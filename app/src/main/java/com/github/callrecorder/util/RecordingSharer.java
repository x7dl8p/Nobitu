package com.github.callrecorder.util;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.util.concurrent.Executors;

import com.github.callrecorder.shell.ShellManager;

/** Shares a recording from any screen: copies it to cache (Shizuku or direct) and opens the share sheet. */
public final class RecordingSharer {

    private RecordingSharer() {}

    public static void share(Activity activity, File recording) {
        File cacheFile = new File(activity.getCacheDir(), recording.getName());
        cacheFile.delete();

        Executors.newSingleThreadExecutor().execute(() -> {
            boolean pulled = ShellManager.pullFile(recording.getAbsolutePath(), cacheFile);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (!pulled) {
                    Toasts.show(activity, "Can't read recording");
                    return;
                }
                try {
                    Uri uri = FileProvider.getUriForFile(
                            activity, "com.github.callrecorder.fileprovider", cacheFile);
                    Intent send = new Intent(Intent.ACTION_SEND)
                            .setType("audio/wav")
                            .putExtra(Intent.EXTRA_STREAM, uri)
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    activity.startActivity(Intent.createChooser(send, "Share recording"));
                } catch (Exception e) {
                    Toasts.show(activity, "Share failed");
                }
            });
        });
    }
}
