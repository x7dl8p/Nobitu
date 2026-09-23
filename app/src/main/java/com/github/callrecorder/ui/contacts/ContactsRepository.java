package com.github.callrecorder.ui.contacts;

import android.content.Context;
import android.database.Cursor;
import android.provider.ContactsContract;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ContactsRepository {

    public static List<ContactItem> loadAll(Context context) {
        Map<String, ContactItem> byNumber = new LinkedHashMap<>();

        String[] projection = new String[]{
                ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.PHOTO_URI,
                ContactsContract.CommonDataKinds.Phone.TIMES_CONTACTED
        };

        try (Cursor cursor = context.getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC")) {

            if (cursor == null) {
                return new ArrayList<>();
            }

            int lookupIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY);
            int nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
            int numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
            int photoIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI);
            int timesIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.TIMES_CONTACTED);

            while (cursor.moveToNext()) {
                String lookupKey = cursor.getString(lookupIdx);
                String name = cursor.getString(nameIdx);
                String number = cursor.getString(numberIdx);
                String photoUri = cursor.getString(photoIdx);
                int timesContacted = cursor.getInt(timesIdx);

                if (number == null || number.trim().isEmpty()) {
                    continue;
                }

                String key = digitsOnly(number);
                if (byNumber.containsKey(key)) {
                    continue;
                }

                byNumber.put(key, new ContactItem(lookupKey, name, number, photoUri, timesContacted));
            }
        } catch (SecurityException ignored) {
            return new ArrayList<>();
        }

        return new ArrayList<>(byNumber.values());
    }

    public static String digitsOnly(String number) {
        if (number == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (char c : number.toCharArray()) {
            if (Character.isDigit(c)) {
                builder.append(c);
            }
        }
        return builder.toString();
    }
}
