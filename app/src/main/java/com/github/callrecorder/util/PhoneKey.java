package com.github.callrecorder.util;

public final class PhoneKey {

    private static final int KEY_LENGTH = 10;

    private PhoneKey() {}

    public static String of(String number) {
        if (number == null) {
            return "";
        }
        StringBuilder digits = new StringBuilder();
        for (char c : number.toCharArray()) {
            if (Character.isDigit(c)) {
                digits.append(c);
            }
        }
        String value = digits.toString();
        return value.length() > KEY_LENGTH ? value.substring(value.length() - KEY_LENGTH) : value;
    }
}
