package com.github.callrecorder.contact;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Groups contacts that are probably the same person: they share a phone number or have exactly
 * the same name. Pure logic, no Android dependencies.
 */
public final class DuplicateGrouper {

    /** One phone entry as stored in the address book. */
    public static final class Entry {
        final long contactId;
        final String name;
        final String number;

        public Entry(long contactId, String name, String number) {
            this.contactId = contactId;
            this.name = name == null ? "" : name.trim();
            this.number = number == null ? "" : number;
        }
    }

    /** Contacts that should become one. */
    public static final class Group {
        public final List<Long> contactIds = new ArrayList<>();
        public final List<String> names = new ArrayList<>();
    }

    private final Map<Long, Long> parent = new HashMap<>();
    private final Map<Long, String> names = new LinkedHashMap<>();
    private final Map<String, Long> firstOwner = new HashMap<>();

    public static List<Group> group(List<Entry> entries) {
        DuplicateGrouper grouper = new DuplicateGrouper();
        for (Entry entry : entries) {
            grouper.add(entry);
        }
        return grouper.groups();
    }

    private void add(Entry entry) {
        parent.putIfAbsent(entry.contactId, entry.contactId);
        if (!entry.name.isEmpty()) {
            names.put(entry.contactId, entry.name);
        }
        String number = PhoneNumbers.matchKey(entry.number);
        if (number.length() >= PhoneNumbers.MIN_MATCH_DIGITS) {
            link("number:" + number, entry.contactId);
        }
        if (!entry.name.isEmpty()) {
            link("name:" + entry.name.toLowerCase(Locale.ROOT), entry.contactId);
        }
    }

    private void link(String key, long contactId) {
        Long owner = firstOwner.putIfAbsent(key, contactId);
        if (owner != null && owner != contactId) {
            parent.put(root(owner), root(contactId));
        }
    }

    private long root(long id) {
        while (parent.get(id) != id) {
            parent.put(id, parent.get(parent.get(id)));
            id = parent.get(id);
        }
        return id;
    }

    private List<Group> groups() {
        Map<Long, Group> byRoot = new LinkedHashMap<>();
        for (long id : parent.keySet()) {
            Group group = byRoot.computeIfAbsent(root(id), key -> new Group());
            group.contactIds.add(id);
            String name = names.get(id);
            if (name != null && !group.names.contains(name)) {
                group.names.add(name);
            }
        }
        List<Group> duplicates = new ArrayList<>();
        for (Group group : byRoot.values()) {
            if (group.contactIds.size() > 1) {
                duplicates.add(group);
            }
        }
        return duplicates;
    }
}
