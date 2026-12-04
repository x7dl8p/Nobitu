package com.github.callrecorder.contact;

import android.content.ContentProviderOperation;
import android.content.ContentResolver;
import android.content.Context;
import android.content.OperationApplicationException;
import android.database.Cursor;
import android.net.Uri;
import android.os.RemoteException;
import android.provider.ContactsContract;
import android.provider.ContactsContract.CommonDataKinds.Email;
import android.provider.ContactsContract.CommonDataKinds.Organization;
import android.provider.ContactsContract.CommonDataKinds.Phone;
import android.provider.ContactsContract.CommonDataKinds.StructuredName;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Adds the contacts of a .vcf file to the phone, skipping numbers that are already saved. */
public final class ContactsImporter {

    /** Stay below the provider's per-batch operation limit. */
    private static final int MAX_BATCH_OPERATIONS = 400;

    /** Outcome of an import. */
    public static final class Result {
        public final int added;
        public final int skipped;

        Result(int added, int skipped) {
            this.added = added;
            this.skipped = skipped;
        }
    }

    private ContactsImporter() {}

    public static Result importFrom(Context context, Uri source)
            throws IOException, RemoteException, OperationApplicationException {
        ContentResolver resolver = context.getContentResolver();
        List<VcardContact> contacts;
        try (InputStream in = resolver.openInputStream(source)) {
            if (in == null) {
                throw new IOException("Cannot open the selected file");
            }
            contacts = VcardParser.parse(new InputStreamReader(in, StandardCharsets.UTF_8));
        }

        Set<String> savedNumbers = loadSavedNumbers(resolver);
        ArrayList<ContentProviderOperation> operations = new ArrayList<>();
        int added = 0;
        int skipped = 0;
        for (VcardContact contact : contacts) {
            if (contact.isEmpty() || isAlreadySaved(contact, savedNumbers)) {
                skipped++;
                continue;
            }
            appendInsert(operations, contact);
            for (String phone : contact.phones) {
                savedNumbers.add(PhoneNumbers.matchKey(phone));
            }
            added++;
            if (operations.size() >= MAX_BATCH_OPERATIONS) {
                resolver.applyBatch(ContactsContract.AUTHORITY, operations);
                operations.clear();
            }
        }
        if (!operations.isEmpty()) {
            resolver.applyBatch(ContactsContract.AUTHORITY, operations);
        }
        return new Result(added, skipped);
    }

    private static Set<String> loadSavedNumbers(ContentResolver resolver) {
        Set<String> numbers = new HashSet<>();
        try (Cursor cursor = resolver.query(Phone.CONTENT_URI, new String[]{Phone.NUMBER},
                null, null, null)) {
            while (cursor != null && cursor.moveToNext()) {
                numbers.add(PhoneNumbers.matchKey(cursor.getString(0)));
            }
        }
        return numbers;
    }

    private static boolean isAlreadySaved(VcardContact contact, Set<String> savedNumbers) {
        for (String phone : contact.phones) {
            if (savedNumbers.contains(PhoneNumbers.matchKey(phone))) {
                return true;
            }
        }
        return false;
    }

    private static void appendInsert(List<ContentProviderOperation> operations,
            VcardContact contact) {
        int rawIndex = operations.size();
        operations.add(ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
                .build());
        if (!contact.name.isEmpty()) {
            operations.add(data(rawIndex, StructuredName.CONTENT_ITEM_TYPE)
                    .withValue(StructuredName.DISPLAY_NAME, contact.name).build());
        }
        for (String phone : contact.phones) {
            operations.add(data(rawIndex, Phone.CONTENT_ITEM_TYPE)
                    .withValue(Phone.NUMBER, phone)
                    .withValue(Phone.TYPE, Phone.TYPE_MOBILE).build());
        }
        for (String email : contact.emails) {
            operations.add(data(rawIndex, Email.CONTENT_ITEM_TYPE)
                    .withValue(Email.ADDRESS, email)
                    .withValue(Email.TYPE, Email.TYPE_HOME).build());
        }
        if (!contact.organization.isEmpty()) {
            operations.add(data(rawIndex, Organization.CONTENT_ITEM_TYPE)
                    .withValue(Organization.COMPANY, contact.organization).build());
        }
    }

    private static ContentProviderOperation.Builder data(int rawIndex, String mimeType) {
        return ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, rawIndex)
                .withValue(ContactsContract.Data.MIMETYPE, mimeType);
    }
}
