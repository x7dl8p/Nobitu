package com.github.callrecorder.contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class DuplicateGrouperTest {

    private static DuplicateGrouper.Entry entry(long id, String name, String number) {
        return new DuplicateGrouper.Entry(id, name, number);
    }

    @Test
    public void groupsContactsSharingANumberAcrossFormats() {
        List<DuplicateGrouper.Group> groups = DuplicateGrouper.group(Arrays.asList(
                entry(1, "Sam", "+91 98765 43210"),
                entry(2, "Samuel", "09876543210"),
                entry(3, "Other", "5550199999")));

        assertEquals(1, groups.size());
        assertEquals(Arrays.asList(1L, 2L), groups.get(0).contactIds);
    }

    @Test
    public void groupsContactsWithTheSameNameIgnoringCase() {
        List<DuplicateGrouper.Group> groups = DuplicateGrouper.group(Arrays.asList(
                entry(1, "Priya", "1111111111"),
                entry(2, "priya", "2222222222")));
        assertEquals(1, groups.size());
    }

    @Test
    public void chainsTransitiveMatchesIntoOneGroup() {
        List<DuplicateGrouper.Group> groups = DuplicateGrouper.group(Arrays.asList(
                entry(1, "A", "1111111111"),
                entry(2, "B", "1111111111"),
                entry(2, "B", "2222222222"),
                entry(3, "C", "2222222222")));
        assertEquals(1, groups.size());
        assertEquals(3, groups.get(0).contactIds.size());
    }

    @Test
    public void ignoresVeryShortNumbersAndSingleContacts() {
        List<DuplicateGrouper.Group> groups = DuplicateGrouper.group(Arrays.asList(
                entry(1, "Bank", "1234"),
                entry(2, "Carrier", "1234"),
                entry(3, "Solo", "9999999999")));
        assertTrue(groups.isEmpty());
    }

    @Test
    public void sameContactWithTwoNumbersIsNotADuplicate() {
        assertTrue(DuplicateGrouper.group(Arrays.asList(
                entry(1, "A", "1111111111"), entry(1, "A", "2222222222"))).isEmpty());
    }
}
