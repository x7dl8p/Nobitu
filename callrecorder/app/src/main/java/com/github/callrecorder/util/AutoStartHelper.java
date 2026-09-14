package com.github.callrecorder.util;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Build;
import android.widget.Toast;

public class AutoStartHelper {

    private static final String[][] AUTOSTART_COMPONENTS = {
            {"com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"},
            {"com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"},
            {"com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity"},
            {"com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"},
            {"com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"},
            {"com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"},
            {"com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"},
            {"com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"},
            {"com.letv.android.letvsafe", "com.letv.android.letvsafe.AutobootManageActivity"},
            {"com.asus.mobilemanager", "com.asus.mobilemanager.autostart.AutoStartActivity"},
            {"com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity"},
            {"com.oneplus.security", "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity"},
    };

    public static boolean hasAutoStartSettings(Activity activity) {
        return resolveComponent(activity) != null;
    }

    public static void open(Activity activity) {
        ComponentName component = resolveComponent(activity);
        if (component != null) {
            try {
                Intent intent = new Intent();
                intent.setComponent(component);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(intent);
                Toast.makeText(activity, "Enable autostart for Nobitu", Toast.LENGTH_LONG).show();
                return;
            } catch (Exception ignored) {}
        }

        Toast.makeText(activity,
                Build.MANUFACTURER + " has no autostart screen we can open — check app settings",
                Toast.LENGTH_LONG).show();
    }

    private static ComponentName resolveComponent(Activity activity) {
        for (String[] entry : AUTOSTART_COMPONENTS) {
            ComponentName component = new ComponentName(entry[0], entry[1]);
            Intent probe = new Intent().setComponent(component);
            if (probe.resolveActivity(activity.getPackageManager()) != null) {
                return component;
            }
        }
        return null;
    }
}
