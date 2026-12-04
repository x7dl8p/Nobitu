package com.github.callrecorder.contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
                entry(2, "Sam Dsouza", "09876543210"),
                entry(3, "Other", "5550199999")));

        assertEquals(1, groups.size());
        assertEquals(2, groups.get(0).members.size());
        assertEquals("Same phone number", groups.get(0).reason);
    }

    @Test
    public void sameNameIgnoresCaseAccentsPunctuationAndWordOrder() {
        List<DuplicateGrouper.Group> groups = DuplicateGrouper.group(Arrays.asList(
                entry(1, "René Dupont", "1111111111"),
                entry(2, "dupont, rene", "2222222222")));

        assertEquals(1, groups.size());
        assertEquals("Same name", groups.get(0).reason);
        assertEquals(DuplicateGrouper.Confidence.LIKELY, groups.get(0).confidence);
    }

    @Test
    public void likelyGroupsStartSelectedAndReviewGroupsDoNot() {
        List<DuplicateGrouper.Group> groups = DuplicateGrouper.group(Arrays.asList(
                entry(1, "Priya", "1111111111"),
                entry(2, "priya", "2222222222"),
                entry(3, "Mom", "3333333333"),
                entry(4, "Dad", "3333333333")));

        assertEquals(2, groups.size());
        DuplicateGrouper.Group likely = groups.get(0);
        DuplicateGrouper.Group review = groups.get(1);
        assertEquals(DuplicateGrouper.Confidence.LIKELY, likely.confidence);
        assertTrue(likely.isMergeable());
        assertEquals(DuplicateGrouper.Confidence.REVIEW, review.confidence);
        assertEquals("Shared number, different names", review.reason);
        assertFalse(review.isMergeable());
    }

    @Test
    public void aShorterNameAgreesWithALongerOne() {
        List<DuplicateGrouper.Group> groups = DuplicateGrouper.group(Arrays.asList(
                entry(1, "Ali", "9999999999"),
                entry(2, "Ali Khan", "9999999999")));
        assertEquals(DuplicateGrouper.Confidence.LIKELY, groups.get(0).confidence);
    }

    @Test
    public void chainsTransitiveMatchesIntoOneGroup() {
        List<DuplicateGrouper.Group> groups = DuplicateGrouper.group(Arrays.asList(
                entry(1, "A", "1111111111"),
                entry(2, "A", "2222222222"),
                entry(2, "A", "3333333333"),
                entry(3, "A", "3333333333")));
        assertEquals(1, groups.size());
        assertEquals(3, groups.get(0).members.size());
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

    @Test
    public void membersListEveryNumberOfTheContact() {
        List<DuplicateGrouper.Group> groups = DuplicateGrouper.group(Arrays.asList(
                entry(1, "Zed", "1111111111"),
                entry(1, "Zed", "2222222222"),
                entry(2, "Zed", "3333333333")));
        assertEquals(2, groups.get(0).members.get(0).numbers.size());
    }
}
