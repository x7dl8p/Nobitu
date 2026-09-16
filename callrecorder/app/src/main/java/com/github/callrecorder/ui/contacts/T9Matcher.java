package com.github.callrecorder.ui.contacts;

import java.util.List;
import java.util.Locale;

public class T9Matcher {

    private static final String[] KEY_LETTERS = {
            "0", "1", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"
    };

    public static boolean matches(ContactItem contact, String digits) {
        if (digits == null || digits.isEmpty()) {
            return true;
        }

        String number = ContactsRepository.digitsOnly(contact.getNumber());
        if (number.contains(digits)) {
            return true;
        }

        String name = contact.getName();
        if (name == null) {
            return false;
        }
        String lowerName = name.toLowerCase(Locale.getDefault());

        for (int start = 0; start <= lowerName.length() - digits.length(); start++) {
            if (matchesAt(lowerName, start, digits)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesAt(String name, int start, String digits) {
        for (int i = 0; i < digits.length(); i++) {
            char digit = digits.charAt(i);
            int digitValue = digit - '0';
            if (digitValue < 0 || digitValue > 9) {
                return false;
            }
            char nameChar = name.charAt(start + i);
            if (KEY_LETTERS[digitValue].indexOf(nameChar) < 0) {
                return false;
            }
        }
        return true;
    }

    public static List<ContactItem> filter(List<ContactItem> contacts, String digits) {
        List<ContactItem> result = new java.util.ArrayList<>();
        for (ContactItem contact : contacts) {
            if (matches(contact, digits)) {
                result.add(contact);
            }
        }
        return result;
    }
}
