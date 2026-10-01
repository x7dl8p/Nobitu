package com.github.callrecorder.util;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;

/** Opens the system contact editor for a number, or the "add contact" form if it isn't saved yet. */
public final class ContactEditor {

    private ContactEditor() {}

    public static void open(Context context, String number) {
        Intent intent;
        Uri contact = lookup(context, number);
        if (contact != null) {
            intent = new Intent(Intent.ACTION_EDIT).setDataAndType(
                    contact, ContactsContract.Contacts.CONTENT_ITEM_TYPE)
                    .putExtra("finishActivityOnSaveCompleted", true);
        } else {
            intent = new Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI)
                    .putExtra(ContactsContract.Intents.Insert.PHONE, number);
        }
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            Toasts.show(context, "No contacts app found");
        }
    }

    private static Uri lookup(Context context, String number) {
        if (number == null || number.isEmpty()) return null;
        Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number));
        try (Cursor cursor = context.getContentResolver().query(uri,
                new String[]{ContactsContract.PhoneLookup._ID, ContactsContract.PhoneLookup.LOOKUP_KEY},
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return ContactsContract.Contacts.getLookupUri(cursor.getLong(0), cursor.getString(1));
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
