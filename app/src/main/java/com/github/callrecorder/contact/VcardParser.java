package com.github.callrecorder.contact;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Minimal vCard (2.1, 3.0 and 4.0) reader. It keeps what a dialer needs: name, phone numbers,
 * email addresses and organisation. Photos, addresses and custom fields are ignored.
 */
public final class VcardParser {

    private static final String QUOTED_PRINTABLE = "QUOTED-PRINTABLE";

    private VcardParser() {}

    public static List<VcardContact> parse(Reader source) throws IOException {
        List<VcardContact> contacts = new ArrayList<>();
        VcardContact current = null;
        for (String line : unfold(new BufferedReader(source))) {
            if (line.regionMatches(true, 0, "BEGIN:VCARD", 0, 11)) {
                current = new VcardContact();
            } else if (line.regionMatches(true, 0, "END:VCARD", 0, 9)) {
                if (current != null) {
                    contacts.add(current);
                }
                current = null;
            } else if (current != null) {
                readProperty(line, current);
            }
        }
        return contacts;
    }

    /** Joins folded lines (leading space or tab) and quoted-printable soft breaks. */
    private static List<String> unfold(BufferedReader reader) throws IOException {
        List<String> lines = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            int last = lines.size() - 1;
            if (last >= 0 && hasSoftBreak(lines.get(last))) {
                String previous = lines.get(last);
                lines.set(last, previous.substring(0, previous.length() - 1) + line);
            } else if (last >= 0 && isContinuation(line)) {
                lines.set(last, lines.get(last) + line.substring(1));
            } else {
                lines.add(line);
            }
        }
        return lines;
    }

    private static boolean isContinuation(String line) {
        return !line.isEmpty() && (line.charAt(0) == ' ' || line.charAt(0) == '\t');
    }

    private static boolean hasSoftBreak(String line) {
        return line.endsWith("=") && line.toUpperCase(Locale.ROOT).contains(QUOTED_PRINTABLE);
    }

    private static void readProperty(String line, VcardContact contact) {
        int colon = line.indexOf(':');
        if (colon <= 0) {
            return;
        }
        String header = line.substring(0, colon).toUpperCase(Locale.ROOT);
        String property = header.split(";", 2)[0];
        int group = property.indexOf('.');
        if (group >= 0) {
            property = property.substring(group + 1);
        }
        String value = line.substring(colon + 1);
        if (header.contains(QUOTED_PRINTABLE)) {
            value = decodeQuotedPrintable(value);
        }

        switch (property) {
            case "FN":
                value = unescape(value);
                if (!value.isEmpty()) {
                    contact.name = value;
                }
                break;
            case "N":
                if (contact.name.isEmpty()) {
                    contact.name = nameFromStructured(value);
                }
                break;
            case "TEL":
                addIfPresent(contact.phones, unescape(value));
                break;
            case "EMAIL":
                addIfPresent(contact.emails, unescape(value));
                break;
            case "ORG":
                contact.organization = unescape(value.replace(';', ' '));
                break;
            default:
                break;
        }
    }

    /** "Family;Given;Middle" becomes "Given Middle Family". */
    private static String nameFromStructured(String value) {
        String[] parts = value.split(";", -1);
        StringBuilder name = new StringBuilder();
        for (int i = 1; i < Math.min(parts.length, 3); i++) {
            name.append(parts[i]).append(' ');
        }
        name.append(parts[0]);
        return unescape(name.toString());
    }

    private static void addIfPresent(List<String> target, String value) {
        if (!value.isEmpty()) {
            target.add(value);
        }
    }

    private static String unescape(String value) {
        return value.replace("\\n", " ").replace("\\N", " ")
                .replace("\\,", ",").replace("\\;", ";").replace("\\\\", "\\")
                .trim();
    }

    static String decodeQuotedPrintable(String text) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '=' && i + 2 < text.length()
                    && isHex(text.charAt(i + 1)) && isHex(text.charAt(i + 2))) {
                bytes.write(Character.digit(text.charAt(i + 1), 16) * 16
                        + Character.digit(text.charAt(i + 2), 16));
                i += 2;
            } else {
                byte[] encoded = String.valueOf(c).getBytes(StandardCharsets.UTF_8);
                bytes.write(encoded, 0, encoded.length);
            }
        }
        return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    }

    private static boolean isHex(char c) {
        return Character.digit(c, 16) >= 0;
    }
}
