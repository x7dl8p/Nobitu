package com.github.callrecorder.util;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Toast;

public class BatteryOptimizationHelper {

    public static boolean isIgnoringBatteryOptimizations(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                return pm.isIgnoringBatteryOptimizations(context.getPackageName());
            }
        }
        return true;
    }

    @SuppressLint("BatteryLife")
    public static void requestBypass(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return;
        }

        String pkgName = activity.getPackageName();
        String manufacturer = Build.MANUFACTURER != null ? Build.MANUFACTURER.toLowerCase() : "";
        String brand = Build.BRAND != null ? Build.BRAND.toLowerCase() : "";

        try {
            Intent directIntent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            directIntent.setData(Uri.parse("package:" + pkgName));
            activity.startActivity(directIntent);
            return;
        } catch (Exception ignored) {}

        if (manufacturer.contains("nothing") || brand.contains("nothing") || manufacturer.contains("cmf")) {
            if (tryIntent(activity, new Intent().setComponent(new ComponentName(
                    "com.nothing.settings", "com.nothing.settings.battery.BatteryOptimizationActivity")))) return;
        } else if (manufacturer.contains("xiaomi") || manufacturer.contains("redmi") || manufacturer.contains("poco")) {
            if (tryIntent(activity, new Intent().setComponent(new ComponentName(
                    "com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")))) return;
        } else if (manufacturer.contains("oppo") || manufacturer.contains("realme") || manufacturer.contains("oneplus")) {
            if (tryIntent(activity, new Intent().setComponent(new ComponentName(
                    "com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity")))) return;
        } else if (manufacturer.contains("vivo")) {
            if (tryIntent(activity, new Intent().setComponent(new ComponentName(
                    "com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager")))) return;
        }

        try {
            Intent listIntent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
            activity.startActivity(listIntent);
            Toast.makeText(activity, "Find Nobitu in list and set to 'Unrestricted' / 'Not optimized'", Toast.LENGTH_LONG).show();
            return;
        } catch (Exception ignored) {}

        try {
            Intent appDetailsIntent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            appDetailsIntent.setData(Uri.parse("package:" + pkgName));
            activity.startActivity(appDetailsIntent);
            Toast.makeText(activity, "Go to Battery -> Select 'Unrestricted'", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(activity, "Could not open battery settings", Toast.LENGTH_SHORT).show();
        }
    }

    private static boolean tryIntent(Activity activity, Intent intent) {
        try {
            if (intent.resolveActivity(activity.getPackageManager()) != null) {
                activity.startActivity(intent);
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }
}
