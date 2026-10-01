package com.github.callrecorder.util;

import android.app.Activity;
import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Process;
import android.provider.Settings;

/**
 * MIUI blocks activities started from the background (op 10021) unless the user allows
 * "Display pop-up windows while running in the background". Without it the call screen never opens.
 */
public final class MiuiPopupHelper {

    private static final int OP_BACKGROUND_START_ACTIVITY = 10021;

    private MiuiPopupHelper() {}

    public static boolean isMiui() {
        return "xiaomi".equalsIgnoreCase(Build.MANUFACTURER)
                || "redmi".equalsIgnoreCase(Build.BRAND)
                || "poco".equalsIgnoreCase(Build.BRAND);
    }

    /** True when the call screen can open from the background (always true off MIUI). */
    public static boolean canStartFromBackground(Context context) {
        if (!isMiui()) return true;
        try {
            AppOpsManager ops = context.getSystemService(AppOpsManager.class);
            int mode = (int) AppOpsManager.class
                    .getMethod("checkOpNoThrow", int.class, int.class, String.class)
                    .invoke(ops, OP_BACKGROUND_START_ACTIVITY, Process.myUid(), context.getPackageName());
            return mode == AppOpsManager.MODE_ALLOWED;
        } catch (Exception e) {
            return true;
        }
    }

    public static void open(Activity activity) {
        Intent editor = new Intent("miui.intent.action.APP_PERM_EDITOR")
                .setClassName("com.miui.securitycenter",
                        "com.miui.permcenter.permissions.PermissionsEditorActivity")
                .putExtra("extra_pkgname", activity.getPackageName());
        try {
            activity.startActivity(editor);
        } catch (Exception e) {
            activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", activity.getPackageName(), null)));
        }
        Toasts.show(activity, "Allow background pop-ups");
    }
}
