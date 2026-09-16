package com.github.callrecorder.contact;

import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.provider.ContactsContract;

import com.github.callrecorder.util.PhoneKey;

import java.util.HashMap;
import java.util.Map;

public final class ContactNameIndex {

    private final Map<String, String> namesByKey;

    private ContactNameIndex(Map<String, String> namesByKey) {
        this.namesByKey = namesByKey;
    }

    public static ContactNameIndex load(Context context) {
        Map<String, String> names = new HashMap<>();
        if (context.checkSelfPermission(android.Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            return new ContactNameIndex(names);
        }

        String[] projection = new String[]{
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
        };

        try (Cursor cursor = context.getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI, projection, null, null, null)) {

            if (cursor == null) {
                return new ContactNameIndex(names);
            }

            int nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
            int numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);

            while (cursor.moveToNext()) {
                String key = PhoneKey.of(cursor.getString(numberIdx));
                String name = cursor.getString(nameIdx);
                if (key.isEmpty() || name == null || name.trim().isEmpty()) {
                    continue;
                }
                names.put(key, name.trim());
            }
        } catch (SecurityException ignored) {
            return new ContactNameIndex(names);
        }

        return new ContactNameIndex(names);
    }

    public String nameFor(String number) {
        return namesByKey.get(PhoneKey.of(number));
    }
}
