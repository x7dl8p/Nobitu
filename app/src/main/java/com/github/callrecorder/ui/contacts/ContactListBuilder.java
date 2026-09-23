package com.github.callrecorder.ui.contacts;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ContactListBuilder {

    public static final String SECTION_PINNED = "PINNED";

    public static List<Object> build(List<ContactItem> contacts, ContactSort sort) {
        List<ContactItem> pinned = new ArrayList<>();
        List<ContactItem> unpinned = new ArrayList<>();

        for (ContactItem contact : contacts) {
            if (contact.isPinned()) {
                pinned.add(contact);
            } else {
                unpinned.add(contact);
            }
        }

        sort.apply(pinned);
        sort.apply(unpinned);

        List<Object> rows = new ArrayList<>();

        if (!pinned.isEmpty()) {
            rows.add(SECTION_PINNED);
            rows.addAll(pinned);
        }

        String lastSection = null;
        for (ContactItem contact : unpinned) {
            String section = sectionFor(contact, sort);
            if (!section.equals(lastSection)) {
                rows.add(section);
                lastSection = section;
            }
            rows.add(contact);
        }

        return rows;
    }

    private static String sectionFor(ContactItem contact, ContactSort sort) {
        if (sort != ContactSort.NAME_ASC && sort != ContactSort.NAME_DESC) {
            return "";
        }
        String name = contact.getName();
        if (name == null || name.trim().isEmpty()) {
            return "#";
        }
        char first = Character.toUpperCase(name.trim().charAt(0));
        return Character.isLetter(first) ? String.valueOf(first) : "#";
    }

    public static boolean matchesQuery(ContactItem contact, String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String lowerQuery = query.trim().toLowerCase(Locale.getDefault());
        String name = contact.getName();
        if (name != null && name.toLowerCase(Locale.getDefault()).contains(lowerQuery)) {
            return true;
        }
        String digitsQuery = ContactsRepository.digitsOnly(query);
        if (!digitsQuery.isEmpty()) {
            String digitsNumber = ContactsRepository.digitsOnly(contact.getNumber());
            if (digitsNumber.contains(digitsQuery)) {
                return true;
            }
            return T9Matcher.matches(contact, digitsQuery);
        }
        return false;
    }
}
