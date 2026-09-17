package com.github.callrecorder.util;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.telecom.TelecomManager;

public final class DialerRoleHelper {

    public static final int REQUEST_CODE = 900;

    private DialerRoleHelper() {}

    public static boolean isDefaultDialer(Context context) {
        TelecomManager telecom = context.getSystemService(TelecomManager.class);
        return telecom != null
                && context.getPackageName().equals(telecom.getDefaultDialerPackage());
    }

    public static void request(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            RoleManager roles = activity.getSystemService(RoleManager.class);
            if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_DIALER)) {
                activity.startActivityForResult(
                        roles.createRequestRoleIntent(RoleManager.ROLE_DIALER), REQUEST_CODE);
                return;
            }
        }
        Intent intent = new Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER)
                .putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME,
                        activity.getPackageName());
        activity.startActivity(intent);
    }
}
