package com.github.callrecorder.contact;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/** Writes every contact to a single .vcf file using the system's own vCard serializer. */
public final class ContactsExporter {

    /** Keeps the request URI well under the provider's length limit. */
    private static final int KEYS_PER_REQUEST = 50;

    private ContactsExporter() {}

    /** @return how many contacts were written */
    public static int export(Context context, Uri target) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        List<String> lookupKeys = loadLookupKeys(resolver);
        if (lookupKeys.isEmpty()) {
            return 0;
        }
        try (OutputStream out = resolver.openOutputStream(target)) {
            if (out == null) {
                throw new IOException("Cannot open the destination file");
            }
            byte[] buffer = new byte[16 * 1024];
            for (int from = 0; from < lookupKeys.size(); from += KEYS_PER_REQUEST) {
                List<String> batch = lookupKeys.subList(from,
                        Math.min(from + KEYS_PER_REQUEST, lookupKeys.size()));
                copyVcards(resolver, batch, out, buffer);
            }
        }
        return lookupKeys.size();
    }

    private static List<String> loadLookupKeys(ContentResolver resolver) {
        List<String> keys = new ArrayList<>();
        try (Cursor cursor = resolver.query(ContactsContract.Contacts.CONTENT_URI,
                new String[]{ContactsContract.Contacts.LOOKUP_KEY}, null, null, null)) {
            while (cursor != null && cursor.moveToNext()) {
                String key = cursor.getString(0);
                if (key != null) {
                    keys.add(key);
                }
            }
        }
        return keys;
    }

    private static void copyVcards(ContentResolver resolver, List<String> keys, OutputStream out,
            byte[] buffer) throws IOException {
        Uri uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_MULTI_VCARD_URI,
                Uri.encode(String.join(":", keys)));
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) {
                return;
            }
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
        }
    }
}
