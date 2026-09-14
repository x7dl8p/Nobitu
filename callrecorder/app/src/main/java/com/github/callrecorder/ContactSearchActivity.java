package com.github.callrecorder;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.github.callrecorder.databinding.ActivityContactSearchBinding;
import com.github.callrecorder.ui.contacts.ContactItem;
import com.github.callrecorder.ui.contacts.ContactListBuilder;
import com.github.callrecorder.ui.contacts.ContactSort;
import com.github.callrecorder.ui.contacts.ContactsAdapter;
import com.github.callrecorder.ui.contacts.ContactsRepository;
import com.github.callrecorder.ui.contacts.PinnedContactsStore;
import com.github.callrecorder.util.ThemeHelper;

public class ContactSearchActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_CALL_PHONE = 1;

    private ActivityContactSearchBinding binding;
    private SharedPreferences prefs;
    private PinnedContactsStore pinnedContactsStore;
    private final List<ContactItem> allContacts = new ArrayList<>();
    private ContactsAdapter adapter;
    private ContactSort sort = ContactSort.NAME_ASC;
    private String query = "";
    private String pendingDialNumber;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE);
        pinnedContactsStore = new PinnedContactsStore(this);

        binding = ActivityContactSearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSort.setOnClickListener(this::showSortMenu);

        binding.recyclerSearchContacts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactsAdapter(new ContactsAdapter.Listener() {
            @Override
            public void onCall(ContactItem contact) {
                dialNumber(contact.getNumber());
            }

            @Override
            public void onTogglePin(ContactItem contact) {
                boolean pinned = !contact.isPinned();
                pinnedContactsStore.setPinned(contact.getLookupKey(), pinned);
                contact.setPinned(pinned);
                applyFilter();
            }

            @Override
            public void onCopyNumber(ContactItem contact) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("Phone number", contact.getNumber()));
                    Toast.makeText(ContactSearchActivity.this, "Number copied", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onAddToWhitelist(ContactItem contact) {
                Set<String> current = new HashSet<>(prefs.getStringSet("ignored_numbers", new HashSet<>()));
                current.add(contact.getNumber());
                prefs.edit().putStringSet("ignored_numbers", current).apply();
                Toast.makeText(ContactSearchActivity.this, "Added to whitelist", Toast.LENGTH_SHORT).show();
            }
        });
        binding.recyclerSearchContacts.setAdapter(adapter);

        binding.editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString();
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.editSearch.requestFocus();
        InputMethodManager imm = ContextCompat.getSystemService(this, InputMethodManager.class);
        if (imm != null) {
            imm.showSoftInput(binding.editSearch, InputMethodManager.SHOW_IMPLICIT);
        }

        loadContacts();
    }

    private void showSortMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 0, 0, "Name A-Z");
        menu.getMenu().add(0, 1, 1, "Name Z-A");
        menu.getMenu().add(0, 2, 2, "Most contacted");
        menu.getMenu().add(0, 3, 3, "Recently added");
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 0:
                    sort = ContactSort.NAME_ASC;
                    break;
                case 1:
                    sort = ContactSort.NAME_DESC;
                    break;
                case 2:
                    sort = ContactSort.MOST_CONTACTED;
                    break;
                case 3:
                    sort = ContactSort.RECENTLY_ADDED;
                    break;
                default:
                    return false;
            }
            applyFilter();
            return true;
        });
        menu.show();
    }

    private void loadContacts() {
        if (checkSelfPermission(android.Manifest.permission.READ_CONTACTS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.READ_CONTACTS}, 0);
            return;
        }

        binding.progressLoadingSearch.setVisibility(View.VISIBLE);
        ioExecutor.execute(() -> {
            List<ContactItem> scanned = ContactsRepository.loadAll(this);
            Set<String> pinned = pinnedContactsStore.getAll();
            for (ContactItem contact : scanned) {
                contact.setPinned(pinned.contains(contact.getLookupKey()));
            }
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                allContacts.clear();
                allContacts.addAll(scanned);
                binding.progressLoadingSearch.setVisibility(View.GONE);
                applyFilter();
            });
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 0) {
            loadContacts();
        } else if (requestCode == REQUEST_CODE_CALL_PHONE) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED
                    && pendingDialNumber != null) {
                dialNumber(pendingDialNumber);
            }
            pendingDialNumber = null;
        }
    }

    private void applyFilter() {
        List<ContactItem> filtered = new ArrayList<>();
        for (ContactItem contact : allContacts) {
            if (ContactListBuilder.matchesQuery(contact, query)) {
                filtered.add(contact);
            }
        }
        adapter.submit(ContactListBuilder.build(filtered, sort));

        boolean empty = filtered.isEmpty();
        binding.textEmptySearch.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.recyclerSearchContacts.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void dialNumber(String number) {
        if (number == null || number.trim().isEmpty()) return;
        Uri uri = Uri.fromParts("tel", number, null);
        if (checkSelfPermission(android.Manifest.permission.CALL_PHONE) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            startActivity(new Intent(Intent.ACTION_CALL, uri));
        } else {
            pendingDialNumber = number;
            requestPermissions(new String[]{android.Manifest.permission.CALL_PHONE}, REQUEST_CODE_CALL_PHONE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ioExecutor.shutdownNow();
    }
}
