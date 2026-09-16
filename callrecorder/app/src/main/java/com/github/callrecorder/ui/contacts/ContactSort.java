package com.github.callrecorder.ui.contacts;

import java.util.Comparator;
import java.util.List;

public enum ContactSort {
    NAME_ASC,
    NAME_DESC,
    MOST_CONTACTED,
    RECENTLY_ADDED;

    public static ContactSort fromKey(String key) {
        for (ContactSort sort : values()) {
            if (sort.name().equals(key)) {
                return sort;
            }
        }
        return NAME_ASC;
    }

    public void apply(List<ContactItem> items) {
        Comparator<ContactItem> comparator;
        switch (this) {
            case NAME_DESC:
                comparator = Comparator.comparing(ContactItem::getName, String.CASE_INSENSITIVE_ORDER).reversed();
                break;
            case MOST_CONTACTED:
                comparator = Comparator.comparingInt(ContactItem::getTimesContacted).reversed();
                break;
            case RECENTLY_ADDED:
                comparator = Comparator.comparing(ContactItem::getLookupKey).reversed();
                break;
            case NAME_ASC:
            default:
                comparator = Comparator.comparing(ContactItem::getName, String.CASE_INSENSITIVE_ORDER);
                break;
        }
        items.sort(comparator);
    }
}
