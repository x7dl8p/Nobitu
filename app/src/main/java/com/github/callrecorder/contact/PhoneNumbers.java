package com.github.callrecorder.contact;

/** Number comparison helpers shared by the contact tools. */
public final class PhoneNumbers {

    /** Numbers shorter than this are too ambiguous to treat as the same person. */
    public static final int MIN_MATCH_DIGITS = 5;
    private static final int MATCH_DIGITS = 10;

    private PhoneNumbers() {}

    /**
     * Reduces a number to its last ten digits so "+91 98765 43210" and "09876543210" compare
     * equal regardless of formatting or country prefix.
     */
    public static String matchKey(String number) {
        if (number == null) {
            return "";
        }
        StringBuilder digits = new StringBuilder(number.length());
        for (int i = 0; i < number.length(); i++) {
            char c = number.charAt(i);
            if (c >= '0' && c <= '9') {
                digits.append(c);
            }
        }
        int length = digits.length();
        return length > MATCH_DIGITS ? digits.substring(length - MATCH_DIGITS) : digits.toString();
    }
}
