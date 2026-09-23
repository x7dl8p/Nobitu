package com.github.callrecorder.util;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.telecom.TelecomManager;

public final class CallPlacer {

    private CallPlacer() {}

    public static boolean place(Activity activity, String number) {
        if (number == null || number.trim().isEmpty()) {
            return false;
        }
        if (activity.checkSelfPermission(android.Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        Uri uri = Uri.fromParts("tel", number.trim(), null);
        TelecomManager telecom = activity.getSystemService(TelecomManager.class);
        if (telecom != null) {
            try {
                telecom.placeCall(uri, new Bundle());
                return true;
            } catch (SecurityException | IllegalStateException ignored) {
            }
        }
        activity.startActivity(new Intent(Intent.ACTION_CALL, uri));
        return true;
    }
}
