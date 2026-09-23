package com.github.callrecorder.contact;

import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.util.Log;

public class ContactResolver {
    private static final String TAG = "ContactResolver";

    public static String getContactName(Context context, String phoneNumber) {
        if (context.checkSelfPermission(android.Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "Missing READ_CONTACTS permission");
            return phoneNumber;
        }
        if (phoneNumber == null || phoneNumber.trim().isEmpty() || phoneNumber.equalsIgnoreCase("Unknown")) {
            return "Unknown";
        }

        Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber));
        String[] projection = new String[]{ContactsContract.PhoneLookup.DISPLAY_NAME};
        try (Cursor cursor = context.getContentResolver().query(uri, projection, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String contactName = cursor.getString(0);
                if (contactName != null && !contactName.trim().isEmpty()) {
                    return contactName.trim();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error looking up contact name for number: " + phoneNumber, e);
        }
        return phoneNumber;
    }
}
