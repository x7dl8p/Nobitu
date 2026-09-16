package com.github.callrecorder.ui.calls;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.github.callrecorder.util.ThemeHelper;

public class PinStore {

    private static final String KEY_PINNED_ORDER = "pinned_numbers_order";
    private static final String SEPARATOR = ",";

    private final SharedPreferences prefs;

    public PinStore(Context context) {
        this.prefs = context.getSharedPreferences(ThemeHelper.PREFS, Context.MODE_PRIVATE);
    }

    public List<String> getOrder() {
        String raw = prefs.getString(KEY_PINNED_ORDER, "");
        if (raw == null || raw.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(raw.split(SEPARATOR)));
    }

    public void setOrder(List<String> order) {
        prefs.edit().putString(KEY_PINNED_ORDER, TextUtils.join(SEPARATOR, order)).apply();
    }

    public boolean isPinned(String number) {
        return getOrder().contains(CallPeopleRepository.normalize(number));
    }

    public void toggle(String number) {
        String key = CallPeopleRepository.normalize(number);
        if (key.isEmpty()) {
            return;
        }
        List<String> order = getOrder();
        if (order.contains(key)) {
            order.remove(key);
        } else {
            order.add(key);
        }
        setOrder(order);
    }

    public void move(String fromNumber, String toNumber) {
        List<String> order = getOrder();
        String from = CallPeopleRepository.normalize(fromNumber);
        String to = CallPeopleRepository.normalize(toNumber);
        int fromIndex = order.indexOf(from);
        int toIndex = order.indexOf(to);
        if (fromIndex < 0 || toIndex < 0) {
            return;
        }
        order.remove(fromIndex);
        order.add(toIndex, from);
        setOrder(order);
    }
}
