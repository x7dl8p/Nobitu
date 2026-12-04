package com.github.callrecorder.contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;

public class VcardParserTest {

    private static List<VcardContact> parse(String text) throws IOException {
        return VcardParser.parse(new StringReader(text));
    }

    @Test
    public void readsNamePhonesEmailAndOrganisation() throws IOException {
        List<VcardContact> contacts = parse("BEGIN:VCARD\r\nVERSION:3.0\r\nFN:Ada Lovelace\r\n"
                + "TEL;TYPE=CELL:+44 20 7946 0000\r\nTEL:555-0100\r\n"
                + "EMAIL:ada@example.org\r\nORG:Analytical Engines;Research\r\nEND:VCARD\r\n");

        assertEquals(1, contacts.size());
        VcardContact ada = contacts.get(0);
        assertEquals("Ada Lovelace", ada.name);
        assertEquals(2, ada.phones.size());
        assertEquals("ada@example.org", ada.emails.get(0));
        assertEquals("Analytical Engines Research", ada.organization);
    }

    @Test
    public void buildsNameFromStructuredFieldWhenFnMissing() throws IOException {
        VcardContact contact = parse("BEGIN:VCARD\nN:Lovelace;Ada;Augusta;;\nEND:VCARD").get(0);
        assertEquals("Ada Augusta Lovelace", contact.name);
    }

    @Test
    public void joinsFoldedLinesAndHandlesGroupPrefixes() throws IOException {
        VcardContact contact = parse("BEGIN:VCARD\nitem1.TEL:12345\n 67890\nEND:VCARD").get(0);
        assertEquals("1234567890", contact.phones.get(0));
    }

    @Test
    public void decodesQuotedPrintableUtf8() throws IOException {
        VcardContact contact = parse(
                "BEGIN:VCARD\nFN;ENCODING=QUOTED-PRINTABLE;CHARSET=UTF-8:Ren=C3=A9=\ne\nEND:VCARD")
                .get(0);
        assertEquals("Renée", contact.name);
    }

    @Test
    public void readsSeveralCardsAndIgnoresStrayLines() throws IOException {
        List<VcardContact> contacts = parse("junk\nBEGIN:VCARD\nFN:A\nEND:VCARD\n"
                + "FN:orphan\nBEGIN:VCARD\nFN:B\nEND:VCARD\n");
        assertEquals(2, contacts.size());
        assertEquals("B", contacts.get(1).name);
    }

    @Test
    public void emptyCardIsReportedEmpty() throws IOException {
        assertTrue(parse("BEGIN:VCARD\nVERSION:3.0\nEND:VCARD").get(0).isEmpty());
    }
}
