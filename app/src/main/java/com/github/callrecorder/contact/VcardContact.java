package com.github.callrecorder.contact;

import java.util.ArrayList;
import java.util.List;

/** One contact read from a vCard file. */
public final class VcardContact {

    public String name = "";
    public String organization = "";
    public final List<String> phones = new ArrayList<>();
    public final List<String> emails = new ArrayList<>();

    public boolean isEmpty() {
        return name.isEmpty() && phones.isEmpty() && emails.isEmpty();
    }
}
