package com.github.callrecorder.ui.calls;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import com.github.callrecorder.ContactSearchActivity;
import com.github.callrecorder.contact.ContactResolver;
import com.github.callrecorder.databinding.ItemScanNumberBinding;
import com.github.callrecorder.databinding.SheetScanResultsBinding;
import com.github.callrecorder.util.CallPlacer;
import com.github.callrecorder.util.ContactEditor;
import com.github.callrecorder.util.Toasts;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Compact sheet listing scanned numbers, each with call, copy, contact, WhatsApp and dialpad actions. */
public final class ScanResultsSheet {

    private ScanResultsSheet() {}

    public static void show(Activity activity, List<String> numbers) {
        BottomSheetDialog sheet = new BottomSheetDialog(activity);
        SheetScanResultsBinding content = SheetScanResultsBinding.inflate(activity.getLayoutInflater());
        content.textTitle.setText(numbers.size() == 1 ? "Number found" : numbers.size() + " numbers found");
        List<ItemScanNumberBinding> rows = new ArrayList<>();

        for (String number : numbers) {
            ItemScanNumberBinding row = ItemScanNumberBinding.inflate(
                    activity.getLayoutInflater(), content.containerNumbers, false);
            row.textNumber.setText(number);

            String name = ContactResolver.getContactName(activity, number);
            boolean saved = name != null && !name.equals(number) && !name.equals("Unknown");
            if (saved) {
                row.textContact.setText("Saved as " + name);
                row.textContact.setVisibility(View.VISIBLE);
                row.btnAddContact.setContentDescription("Edit contact");
            }

            row.btnCall.setOnClickListener(v -> {
                sheet.dismiss();
                if (!CallPlacer.place(activity, number)) {
                    Toasts.show(activity, "Allow calls in Permissions");
                }
            });
            row.btnCopy.setOnClickListener(v -> copy(activity, number));
            row.btnAddContact.setOnClickListener(v -> ContactEditor.open(activity, number));
            row.btnWhatsapp.setOnClickListener(v -> openWhatsApp(activity, number));
            row.btnDialpad.setOnClickListener(v -> {
                sheet.dismiss();
                activity.startActivity(new Intent(activity, ContactSearchActivity.class)
                        .putExtra(ContactSearchActivity.EXTRA_DIAL_MODE, true)
                        .putExtra(ContactSearchActivity.EXTRA_NUMBER, number));
            });
            rows.add(row);
            content.containerNumbers.addView(row.getRoot());
        }

        showCallHistory(activity, numbers, rows);

        sheet.setContentView(content.getRoot());
        sheet.show();
    }

    /** Last call and call count under each number, read off the main thread. */
    private static void showCallHistory(Activity activity, List<String> numbers,
                                        List<ItemScanNumberBinding> rows) {
        new Thread(() -> {
            Map<String, CallPerson> stats = CallPeopleRepository.statsByNumber(activity);
            activity.runOnUiThread(() -> {
                for (int i = 0; i < rows.size(); i++) {
                    String summary = CallSummary.describe(activity,
                            stats.get(CallPeopleRepository.normalize(numbers.get(i))));
                    rows.get(i).textLastCall.setText(summary == null ? "No calls yet" : summary);
                    rows.get(i).textLastCall.setVisibility(View.VISIBLE);
                }
            });
        }).start();
    }

    private static void copy(Activity activity, String number) {
        ClipboardManager clipboard = activity.getSystemService(ClipboardManager.class);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Phone number", number));
            Toasts.show(activity, "Copied");
        }
    }

    private static void openWhatsApp(Activity activity, String number) {
        String digits = number.replaceAll("[^0-9]", "");
        if (digits.length() == 10) digits = "91" + digits;
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + digits)));
        } catch (Exception e) {
            Toasts.show(activity, "WhatsApp not available");
        }
    }
}
