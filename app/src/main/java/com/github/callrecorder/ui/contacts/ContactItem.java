package com.github.callrecorder.ui.contacts;

import java.io.Serializable;

public class ContactItem implements Serializable {

    private final String lookupKey;
    private final String name;
    private final String number;
    private final String photoUri;
    private final int timesContacted;
    private boolean pinned;

    public ContactItem(String lookupKey, String name, String number, String photoUri, int timesContacted) {
        this.lookupKey = lookupKey;
        this.name = name;
        this.number = number;
        this.photoUri = photoUri;
        this.timesContacted = timesContacted;
    }

    public String getLookupKey() {
        return lookupKey;
    }

    public String getName() {
        return name;
    }

    public String getNumber() {
        return number;
    }

    public String getPhotoUri() {
        return photoUri;
    }

    public int getTimesContacted() {
        return timesContacted;
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }
}
