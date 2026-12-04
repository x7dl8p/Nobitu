package com.github.callrecorder.contact;

import android.content.ContentProviderOperation;
import android.content.ContentResolver;
import android.content.Context;
import android.content.OperationApplicationException;
import android.database.Cursor;
import android.os.RemoteException;
import android.provider.ContactsContract;
import android.provider.ContactsContract.CommonDataKinds.Phone;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds and merges duplicate contacts. Merging only asks the system to aggregate the underlying
 * raw contacts, so nothing is deleted and the contacts app can split them again.
 */
public final class DuplicateContacts {

    private static final int MAX_BATCH_OPERATIONS = 400;

    private DuplicateContacts() {}

    public static List<DuplicateGrouper.Group> find(Context context) {
        List<DuplicateGrouper.Entry> entries = new ArrayList<>();
        try (Cursor cursor = context.getContentResolver().query(Phone.CONTENT_URI,
                new String[]{Phone.CONTACT_ID, Phone.DISPLAY_NAME, Phone.NUMBER},
                null, null, null)) {
            while (cursor != null && cursor.moveToNext()) {
                entries.add(new DuplicateGrouper.Entry(
                        cursor.getLong(0), cursor.getString(1), cursor.getString(2)));
            }
        }
        return DuplicateGrouper.group(entries);
    }

    /**
     * Joins the selected contacts of every mergeable group.
     *
     * @return how many groups were merged
     */
    public static int merge(Context context, List<DuplicateGrouper.Group> groups)
            throws RemoteException, OperationApplicationException {
        ContentResolver resolver = context.getContentResolver();
        ArrayList<ContentProviderOperation> operations = new ArrayList<>();
        int merged = 0;
        for (DuplicateGrouper.Group group : groups) {
            if (!group.isMergeable()) {
                continue;
            }
            List<Long> rawIds = loadRawContactIds(resolver, group.selected);
            for (int i = 1; i < rawIds.size(); i++) {
                operations.add(keepTogether(rawIds.get(0), rawIds.get(i)));
            }
            merged++;
            if (operations.size() >= MAX_BATCH_OPERATIONS) {
                resolver.applyBatch(ContactsContract.AUTHORITY, operations);
                operations.clear();
            }
        }
        if (!operations.isEmpty()) {
            resolver.applyBatch(ContactsContract.AUTHORITY, operations);
        }
        return merged;
    }

    private static List<Long> loadRawContactIds(ContentResolver resolver,
            Iterable<Long> contactIds) {
        List<Long> rawIds = new ArrayList<>();
        for (long contactId : contactIds) {
            try (Cursor cursor = resolver.query(ContactsContract.RawContacts.CONTENT_URI,
                    new String[]{ContactsContract.RawContacts._ID},
                    ContactsContract.RawContacts.CONTACT_ID + "=? AND "
                            + ContactsContract.RawContacts.DELETED + "=0",
                    new String[]{String.valueOf(contactId)}, null)) {
                while (cursor != null && cursor.moveToNext()) {
                    rawIds.add(cursor.getLong(0));
                }
            }
        }
        return rawIds;
    }

    private static ContentProviderOperation keepTogether(long first, long second) {
        return ContentProviderOperation
                .newUpdate(ContactsContract.AggregationExceptions.CONTENT_URI)
                .withValue(ContactsContract.AggregationExceptions.TYPE,
                        ContactsContract.AggregationExceptions.TYPE_KEEP_TOGETHER)
                .withValue(ContactsContract.AggregationExceptions.RAW_CONTACT_ID1, first)
                .withValue(ContactsContract.AggregationExceptions.RAW_CONTACT_ID2, second)
                .build();
    }
}
