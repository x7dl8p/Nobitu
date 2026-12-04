package com.github.callrecorder.contact;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Finds contacts that are probably the same person. Two contacts are linked when they share a
 * phone number (compared by its last ten digits) or have the same name once case, accents,
 * punctuation and word order are ignored. Pure logic, no Android dependencies.
 *
 * <p>Each group carries a {@link Confidence}: {@code LIKELY} when the names agree, {@code REVIEW}
 * when only a number is shared and the names look different (a landline used by two relatives,
 * for example). Only likely groups are pre-selected for merging.
 */
public final class DuplicateGrouper {

    public enum Confidence { LIKELY, REVIEW }

    /** One phone entry as stored in the address book. */
    public static final class Entry {
        final long contactId;
        final String name;
        final String number;

        public Entry(long contactId, String name, String number) {
            this.contactId = contactId;
            this.name = name == null ? "" : name.trim();
            this.number = number == null ? "" : number.trim();
        }
    }

    /** A contact inside a duplicate group. */
    public static final class Member {
        public final long contactId;
        public final String name;
        public final Set<String> numbers = new LinkedHashSet<>();

        Member(long contactId, String name) {
            this.contactId = contactId;
            this.name = name;
        }

        public String displayName() {
            return name.isEmpty() ? "Unnamed" : name;
        }
    }

    /** Contacts that may be the same person. {@link #selected} is what a merge will join. */
    public static final class Group {
        public final List<Member> members = new ArrayList<>();
        public final Confidence confidence;
        public final String reason;
        public final Set<Long> selected = new LinkedHashSet<>();

        Group(Confidence confidence, String reason) {
            this.confidence = confidence;
            this.reason = reason;
        }

        /** A group can only be merged while at least two of its contacts stay selected. */
        public boolean isMergeable() {
            return selected.size() >= 2;
        }
    }

    private static final String NUMBER_KEY = "number:";
    private static final String NAME_KEY = "name:";

    private final Map<Long, Member> members = new LinkedHashMap<>();
    private final Map<String, Set<Long>> owners = new LinkedHashMap<>();
    private final Map<Long, Long> parent = new HashMap<>();

    private DuplicateGrouper() {}

    public static List<Group> group(List<Entry> entries) {
        DuplicateGrouper grouper = new DuplicateGrouper();
        for (Entry entry : entries) {
            grouper.add(entry);
        }
        return grouper.build();
    }

    /** Lower-case words without accents or punctuation, sorted, so "Khan, Ali" equals "ali khan". */
    static String nameKey(String name) {
        return String.join(" ", nameTokens(name));
    }

    private static Set<String> nameTokens(String name) {
        String plain = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ")
                .trim();
        if (plain.isEmpty()) {
            return Collections.emptySet();
        }
        return new TreeSet<>(Arrays.asList(plain.split(" ")));
    }

    private void add(Entry entry) {
        Member member = members.get(entry.contactId);
        if (member == null) {
            member = new Member(entry.contactId, entry.name);
            members.put(entry.contactId, member);
            parent.put(entry.contactId, entry.contactId);
        }
        if (!entry.number.isEmpty()) {
            member.numbers.add(entry.number);
        }
        String number = PhoneNumbers.matchKey(entry.number);
        if (number.length() >= PhoneNumbers.MIN_MATCH_DIGITS) {
            own(NUMBER_KEY + number, entry.contactId);
        }
        String name = nameKey(entry.name);
        if (!name.isEmpty()) {
            own(NAME_KEY + name, entry.contactId);
        }
    }

    private void own(String key, long contactId) {
        owners.computeIfAbsent(key, k -> new LinkedHashSet<>()).add(contactId);
    }

    private List<Group> build() {
        Map<Long, Set<String>> reasonsByRoot = new HashMap<>();
        for (Map.Entry<String, Set<Long>> entry : owners.entrySet()) {
            Set<Long> ids = entry.getValue();
            if (ids.size() < 2) {
                continue;
            }
            Long first = null;
            for (long id : ids) {
                if (first == null) {
                    first = id;
                } else {
                    parent.put(root(first), root(id));
                }
            }
        }
        for (Map.Entry<String, Set<Long>> entry : owners.entrySet()) {
            if (entry.getValue().size() > 1) {
                long root = root(entry.getValue().iterator().next());
                reasonsByRoot.computeIfAbsent(root, k -> new LinkedHashSet<>())
                        .add(entry.getKey().startsWith(NUMBER_KEY) ? "number" : "name");
            }
        }

        Map<Long, List<Member>> byRoot = new LinkedHashMap<>();
        for (Member member : members.values()) {
            byRoot.computeIfAbsent(root(member.contactId), k -> new ArrayList<>()).add(member);
        }

        List<Group> groups = new ArrayList<>();
        for (Map.Entry<Long, List<Member>> entry : byRoot.entrySet()) {
            if (entry.getValue().size() < 2) {
                continue;
            }
            groups.add(describe(entry.getValue(), reasonsByRoot.get(entry.getKey())));
        }
        groups.sort(Comparator
                .comparing((Group g) -> g.confidence)
                .thenComparing((Group g) -> -g.members.size()));
        return groups;
    }

    private static Group describe(List<Member> people, Set<String> links) {
        boolean namesAgree = namesAgree(people);
        boolean byNumber = links != null && links.contains("number");
        boolean byName = links != null && links.contains("name");

        String reason;
        if (byNumber && byName) {
            reason = "Same number and name";
        } else if (byName) {
            reason = "Same name";
        } else if (namesAgree) {
            reason = "Same phone number";
        } else {
            reason = "Shared number, different names";
        }

        Group group = new Group(namesAgree ? Confidence.LIKELY : Confidence.REVIEW, reason);
        group.members.addAll(people);
        if (group.confidence == Confidence.LIKELY) {
            for (Member member : people) {
                group.selected.add(member.contactId);
            }
        }
        return group;
    }

    /** Every pair of names is equal, or one is a subset of the other ("Ali" and "Ali Khan"). */
    private static boolean namesAgree(List<Member> people) {
        for (int i = 0; i < people.size(); i++) {
            for (int j = i + 1; j < people.size(); j++) {
                Set<String> a = nameTokens(people.get(i).name);
                Set<String> b = nameTokens(people.get(j).name);
                if (!a.isEmpty() && !b.isEmpty() && !a.containsAll(b) && !b.containsAll(a)) {
                    return false;
                }
            }
        }
        return true;
    }

    private long root(long id) {
        while (parent.get(id) != id) {
            parent.put(id, parent.get(parent.get(id)));
            id = parent.get(id);
        }
        return id;
    }
}
