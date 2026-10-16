package com.github.callrecorder.ui.calls;

import android.content.Context;
import android.content.SharedPreferences;

import com.github.callrecorder.util.ThemeHelper;
import com.google.android.gms.common.moduleinstall.InstallStatusListener;
import com.google.android.gms.common.moduleinstall.ModuleInstall;
import com.google.android.gms.common.moduleinstall.ModuleInstallClient;
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest;
import com.google.android.gms.common.moduleinstall.ModuleInstallStatusUpdate;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

/**
 * The OCR model is downloaded through Google Play Services only when the user asks for it in
 * Settings. The camera button shows once it's downloaded and the scanner switch is on.
 */
public final class ScanModel {

    public interface Listener {
        void onProgress(int percent);
        void onDone(boolean ready);
    }

    public static final String PREF_ENABLED = "scan_enabled";
    private static final String PREF_READY = "scan_model_ready";

    private ScanModel() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(ThemeHelper.PREFS, Context.MODE_PRIVATE);
    }

    /** True once the user has downloaded the model from Settings and it is still installed. */
    public static boolean isDownloaded(Context context) {
        return prefs(context).getBoolean(PREF_READY, false);
    }

    public static boolean isEnabled(Context context) {
        return isDownloaded(context) && prefs(context).getBoolean(PREF_ENABLED, true);
    }

    /**
     * Clears the downloaded flag if Play Services has dropped the model. Never sets it: the
     * camera button stays hidden until the user downloads from Settings.
     */
    public static void refresh(Context context, Runnable onChecked) {
        Context app = context.getApplicationContext();
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        ModuleInstall.getClient(app).areModulesAvailable(recognizer)
                .addOnSuccessListener(response -> {
                    if (!response.areModulesAvailable()) save(app, false);
                })
                .addOnCompleteListener(task -> {
                    recognizer.close();
                    if (onChecked != null) onChecked.run();
                });
    }

    public static void download(Context context, Listener listener) {
        Context app = context.getApplicationContext();
        ModuleInstallClient client = ModuleInstall.getClient(app);
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        InstallStatusListener status = new InstallStatusListener() {
            @Override
            public void onInstallStatusUpdated(ModuleInstallStatusUpdate update) {
                ModuleInstallStatusUpdate.ProgressInfo progress = update.getProgressInfo();
                if (progress != null && progress.getTotalBytesToDownload() > 0) {
                    listener.onProgress((int) (100 * progress.getBytesDownloaded()
                            / progress.getTotalBytesToDownload()));
                }
                int state = update.getInstallState();
                if (state == ModuleInstallStatusUpdate.InstallState.STATE_COMPLETED
                        || state == ModuleInstallStatusUpdate.InstallState.STATE_FAILED
                        || state == ModuleInstallStatusUpdate.InstallState.STATE_CANCELED) {
                    client.unregisterListener(this);
                    recognizer.close();
                    boolean ok = state == ModuleInstallStatusUpdate.InstallState.STATE_COMPLETED;
                    save(app, ok);
                    listener.onDone(ok);
                }
            }
        };

        ModuleInstallRequest request = ModuleInstallRequest.newBuilder()
                .addApi(recognizer)
                .setListener(status)
                .build();
        client.installModules(request)
                .addOnSuccessListener(response -> {
                    if (response.areModulesAlreadyInstalled()) {
                        client.unregisterListener(status);
                        recognizer.close();
                        save(app, true);
                        listener.onDone(true);
                    }
                })
                .addOnFailureListener(e -> {
                    client.unregisterListener(status);
                    recognizer.close();
                    listener.onDone(false);
                });
    }

    /** Releases the model so Play Services can delete it, and hides the camera button. */
    public static void remove(Context context, Runnable onRemoved) {
        Context app = context.getApplicationContext();
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        save(app, false);
        ModuleInstall.getClient(app).releaseModules(recognizer)
                .addOnCompleteListener(task -> {
                    recognizer.close();
                    if (onRemoved != null) onRemoved.run();
                });
    }

    private static void save(Context context, boolean ready) {
        prefs(context).edit().putBoolean(PREF_READY, ready).apply();
    }
}
