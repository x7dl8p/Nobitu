package com.github.callrecorder;

import com.github.callrecorder.util.Toasts;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.view.inputmethod.InputMethodManager;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.github.callrecorder.databinding.ActivityContactSearchBinding;
import com.github.callrecorder.ui.calls.CallPeopleRepository;
import com.github.callrecorder.ui.calls.CallPerson;
import com.github.callrecorder.ui.calls.PinStore;
import com.github.callrecorder.ui.contacts.ContactItem;
import com.github.callrecorder.ui.contacts.ContactListBuilder;
import com.github.callrecorder.ui.contacts.ContactSort;
import com.github.callrecorder.ui.contacts.ContactsAdapter;
import com.github.callrecorder.ui.contacts.ContactsRepository;
import com.github.callrecorder.util.CallPlacer;
import com.github.callrecorder.util.ThemeHelper;

@SuppressLint("NotifyDataSetChanged")
public class ContactSearchActivity extends AppCompatActivity {

    public static final String EXTRA_DIAL_MODE = "dial_mode";
    public static final String EXTRA_NUMBER = "number";

    private static final int REQ_CONTACTS = 1;
    private static final int REQ_CALL = 2;

    private ActivityContactSearchBinding binding;
    private PinStore pinStore;
    private ContactsAdapter adapter;
    private boolean dialpadReady;
    private boolean textKeyboard;
    private boolean syncingNumber;
    private static final List<ContactItem> CACHE = new ArrayList<>();

    private final List<ContactItem> allContacts = new ArrayList<>();
    private final List<ContactItem> lastFiltered = new ArrayList<>();
    private ContactSort sort = ContactSort.NAME_ASC;
    private String query = "";
    private String pendingCallNumber;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        pinStore = new PinStore(this);

        binding = ActivityContactSearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.fabCall.setOnClickListener(v -> callFromQuery());
        binding.btnSort.setOnClickListener(this::showSortMenu);

        binding.recyclerSearchContacts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactsAdapter(new ContactsAdapter.Listener() {
            @Override
            public void onOpenRecordings(ContactItem contact) {
                Intent intent = new Intent(ContactSearchActivity.this, ContactRecordingsActivity.class);
                intent.putExtra(ContactRecordingsActivity.EXTRA_NUMBER, contact.getNumber());
                intent.putExtra(ContactRecordingsActivity.EXTRA_NAME, contact.getName());
                startActivity(intent);
            }

            @Override
            public void onCall(ContactItem contact) {
                placeCall(contact.getNumber());
            }

            @Override
            public void onTogglePin(ContactItem contact) {
                pinStore.toggle(contact.getNumber());
                applyFilter();
            }

            @Override
            public void onCopyNumber(ContactItem contact) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("Phone number", contact.getNumber()));
                    Toasts.show(ContactSearchActivity.this, "Number copied");
                }
            }

            @Override
            public void onWhatsApp(ContactItem contact) {
                String digits = contact.getNumber() == null
                        ? "" : contact.getNumber().replaceAll("[^0-9]", "");
                if (digits.isEmpty()) return;
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + digits));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                } catch (Exception e) {
                    Toasts.show(ContactSearchActivity.this, "WhatsApp not available");
                }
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
                if (dialpadReady) {
                    updateBackspaceIcon();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        boolean dialMode = getIntent().getBooleanExtra(EXTRA_DIAL_MODE, false);
        if (dialMode) {
            setUpDialpad();
        }

        buildAlphaIndex();

        String prefill = getIntent().getStringExtra(EXTRA_NUMBER);
        if (prefill != null && !prefill.isEmpty()) {
            binding.editSearch.setText(prefill);
            binding.editSearch.setSelection(binding.editSearch.length());
        }

        binding.editSearch.requestFocus();
        if (!dialMode) {
            InputMethodManager imm = ContextCompat.getSystemService(this, InputMethodManager.class);
            if (imm != null) {
                imm.showSoftInput(binding.editSearch, InputMethodManager.SHOW_IMPLICIT);
            }
        }

        loadContacts();
    }

    private void setUpDialpad() {
        binding.editSearch.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        binding.editSearch.setHint("Dial a number or name");
        binding.editSearch.setShowSoftInputOnFocus(false);
        getWindow().setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        binding.fabCall.setVisibility(View.GONE);
        binding.dialpad.getRoot().setVisibility(View.VISIBLE);
        tintKeys();
        dialpadReady = true;

        // Back collapses an open dialpad before leaving the page.
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.dialpad.keyGrid.getVisibility() == View.VISIBLE) {
                    setGridVisible(false);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
        updateBackspaceIcon();

        bindKey(binding.dialpad.key1, "1");
        bindKey(binding.dialpad.key2, "2");
        bindKey(binding.dialpad.key3, "3");
        bindKey(binding.dialpad.key4, "4");
        bindKey(binding.dialpad.key5, "5");
        bindKey(binding.dialpad.key6, "6");
        bindKey(binding.dialpad.key7, "7");
        bindKey(binding.dialpad.key8, "8");
        bindKey(binding.dialpad.key9, "9");
        bindKey(binding.dialpad.keyStar, "*");
        bindKey(binding.dialpad.keyHash, "#");
        bindKey(binding.dialpad.key0, "0");
        binding.dialpad.key0.setOnLongClickListener(v -> {
            insert("+");
            return true;
        });

        // Empty field: left hides the pad, right opens the keyboard. Typing: left keyboard, right backspace.
        binding.dialpad.keyKeyboard.setOnClickListener(v -> {
            if (textKeyboard) {
                showGrid();
                return;
            }
            if (binding.dialpad.keyGrid.getVisibility() == View.VISIBLE
                    && binding.editSearch.length() == 0) {
                setGridVisible(false);
            } else {
                toggleKeyboard();
            }
        });
        binding.dialpad.keyAddContact.setOnClickListener(v -> addContact());
        setUpInputBar();
        binding.dialpad.keyCall.setOnClickListener(v -> callFromQuery());
        binding.dialpad.keyBackspace.setOnClickListener(v -> {
            if (textKeyboard) {
                if (binding.editSearch.length() > 0) deleteChar();
                return;
            }
            if (binding.dialpad.keyGrid.getVisibility() != View.VISIBLE) {
                showGrid();
            } else if (binding.editSearch.length() == 0) {
                toggleKeyboard();
            } else {
                deleteChar();
            }
        });
        binding.dialpad.keyBackspace.setOnLongClickListener(v -> {
            binding.editSearch.setText("");
            return true;
        });
    }

    /** Bar above the pad mirrors the search field both ways; paste fills it from the clipboard. */
    private void setUpInputBar() {
        EditText number = binding.dialpad.editNumber;
        number.setShowSoftInputOnFocus(false);
        number.setText(binding.editSearch.getText());
        mirror(number, binding.editSearch);
        mirror(binding.editSearch, number);
        binding.dialpad.btnPaste.setOnClickListener(v -> pasteNumber());
    }

    /** Copies every edit in {@code from} into {@code to}, without echoing it back. */
    private void mirror(EditText from, EditText to) {
        from.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (syncingNumber) return;
                syncingNumber = true;
                to.setText(s);
                to.setSelection(to.length());
                syncingNumber = false;
            }
        });
    }

    private void pasteNumber() {
        ClipboardManager clipboard = getSystemService(ClipboardManager.class);
        ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
        CharSequence text = clip == null || clip.getItemCount() == 0
                ? null : clip.getItemAt(0).coerceToText(this);
        String digits = text == null ? "" : text.toString().replaceAll("[^0-9+*#]", "");
        if (digits.isEmpty()) {
            Toasts.show(this, "No number to paste");
            return;
        }
        binding.editSearch.setText(digits);
        binding.editSearch.setSelection(binding.editSearch.length());
    }

    private void tintKeys() {
        int ripple = androidx.core.graphics.ColorUtils.setAlphaComponent(
                com.google.android.material.color.MaterialColors.getColor(
                        binding.dialpad.getRoot(),
                        androidx.appcompat.R.attr.colorPrimary), 128);
        applyRipple(binding.dialpad.getRoot(), ripple);
    }

    private void applyRipple(View view, int color) {
        if (view.getBackground() instanceof android.graphics.drawable.RippleDrawable) {
            ((android.graphics.drawable.RippleDrawable) view.getBackground())
                    .setColor(android.content.res.ColorStateList.valueOf(color));
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyRipple(group.getChildAt(i), color);
            }
        }
    }

    private void addContact() {
        Intent intent = new Intent(Intent.ACTION_INSERT);
        intent.setType(android.provider.ContactsContract.Contacts.CONTENT_TYPE);
        String typed = query.trim();
        if (!typed.isEmpty()) {
            boolean digits = typed.matches("[0-9+*#()\\-\\s]+");
            intent.putExtra(digits
                            ? android.provider.ContactsContract.Intents.Insert.PHONE
                            : android.provider.ContactsContract.Intents.Insert.NAME,
                    typed);
        }
        try {
            startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            Toasts.show(this, "No contacts app available");
        }
    }

    private void setGridVisible(boolean visible) {
        binding.dialpad.keyGrid.setVisibility(visible ? View.VISIBLE : View.GONE);
        updateBackspaceIcon();
    }

    private void updateBackspaceIcon() {
        if (textKeyboard) {
            // Typing on the system keyboard: left returns to the dialpad, right deletes.
            binding.dialpad.iconKeyboard.setImageResource(R.drawable.ic_chevron_up);
            binding.dialpad.keyKeyboard.setContentDescription("Show dialpad");
            binding.dialpad.iconBackspace.setImageResource(R.drawable.ic_backspace);
            binding.dialpad.keyBackspace.setContentDescription("Backspace");
            return;
        }
        boolean gridVisible = binding.dialpad.keyGrid.getVisibility() == View.VISIBLE;
        boolean empty = binding.editSearch.length() == 0;
        boolean hideKey = gridVisible && empty;
        binding.dialpad.iconKeyboard.setImageResource(
                hideKey ? R.drawable.ic_chevron_down : R.drawable.ic_keyboard);
        binding.dialpad.keyKeyboard.setContentDescription(hideKey ? "Hide dialpad" : "Switch keyboard");
        int right = !gridVisible ? R.drawable.ic_chevron_up
                : empty ? R.drawable.ic_keyboard : R.drawable.ic_backspace;
        binding.dialpad.iconBackspace.setImageResource(right);
        binding.dialpad.keyBackspace.setContentDescription(!gridVisible ? "Show dialpad"
                : empty ? "Switch keyboard" : "Backspace");
    }

    private void showGrid() {
        setGridVisible(true);
        setTextKeyboard(false);
        updateBackspaceIcon();
    }

    private void setTextKeyboard(boolean enabled) {
        textKeyboard = enabled;
        int selection = binding.editSearch.getSelectionEnd();
        binding.editSearch.setInputType(enabled
                ? android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_FILTER
                : android.text.InputType.TYPE_CLASS_PHONE);
        binding.editSearch.setShowSoftInputOnFocus(enabled);
        binding.editSearch.setSelection(Math.min(selection, binding.editSearch.length()));

        InputMethodManager imm = ContextCompat.getSystemService(this, InputMethodManager.class);
        if (imm == null) {
            return;
        }
        if (enabled) {
            binding.editSearch.requestFocus();
            imm.showSoftInput(binding.editSearch, InputMethodManager.SHOW_IMPLICIT);
        } else {
            imm.hideSoftInputFromWindow(binding.editSearch.getWindowToken(), 0);
        }
    }

    private void toggleKeyboard() {
        setGridVisible(false);
        setTextKeyboard(true);
        updateBackspaceIcon();
    }

    private void bindKey(View key, String value) {
        key.setOnClickListener(v -> insert(value));
    }

    private void insert(String value) {
        int start = Math.max(0, binding.editSearch.getSelectionStart());
        int end = Math.max(0, binding.editSearch.getSelectionEnd());
        binding.editSearch.getText().replace(Math.min(start, end), Math.max(start, end), value);
    }

    private void deleteChar() {
        int start = binding.editSearch.getSelectionStart();
        int end = binding.editSearch.getSelectionEnd();
        if (start != end) {
            binding.editSearch.getText().delete(Math.min(start, end), Math.max(start, end));
        } else if (start > 0) {
            binding.editSearch.getText().delete(start - 1, start);
        }
    }

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ#";

    private void buildAlphaIndex() {
        binding.alphaIndex.removeAllViews();
        for (int i = 0; i < ALPHABET.length(); i++) {
            android.widget.TextView label = new android.widget.TextView(this);
            label.setText(String.valueOf(ALPHABET.charAt(i)));
            label.setTextSize(9.5f);
            label.setGravity(android.view.Gravity.CENTER);
            label.setTextColor(com.google.android.material.color.MaterialColors.getColor(
                    binding.alphaIndex, com.google.android.material.R.attr.colorOnSurfaceVariant));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            label.setLayoutParams(lp);
            binding.alphaIndex.addView(label);
        }

        binding.alphaIndex.setOnTouchListener((v, event) -> {
            int action = event.getAction();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                int count = binding.alphaIndex.getChildCount();
                if (count == 0 || v.getHeight() == 0) return true;
                int index = (int) (event.getY() / (v.getHeight() / (float) count));
                index = Math.max(0, Math.min(count - 1, index));
                String letter = String.valueOf(ALPHABET.charAt(index));
                showAlphaBubble(letter, event.getY());
                jumpToSection(letter);
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                binding.alphaBubble.setVisibility(View.GONE);
                return true;
            }
            return false;
        });
    }

    /** Floats the current letter beside the index, following the finger. */
    private void showAlphaBubble(String letter, float y) {
        android.widget.TextView bubble = binding.alphaBubble;
        bubble.setText(letter);
        bubble.setVisibility(View.VISIBLE);
        float max = binding.alphaIndex.getHeight() - bubble.getHeight();
        bubble.setTranslationY(Math.max(0, Math.min(max, y - bubble.getHeight() / 2f)));
    }

    private void jumpToSection(String letter) {
        int position = adapter.positionOfSection(letter);
        if (position < 0) {
            return;
        }
        LinearLayoutManager manager =
                (LinearLayoutManager) binding.recyclerSearchContacts.getLayoutManager();
        if (manager != null) {
            manager.scrollToPositionWithOffset(position, 0);
        }
    }

    private void showSortMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 0, 0, "Name A-Z");
        menu.getMenu().add(0, 1, 1, "Name Z-A");
        menu.getMenu().add(0, 2, 2, "Most contacted");
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 0: sort = ContactSort.NAME_ASC; break;
                case 1: sort = ContactSort.NAME_DESC; break;
                case 2: sort = ContactSort.MOST_CONTACTED; break;
                default: return false;
            }
            applyFilter();
            return true;
        });
        menu.show();
    }

    private void callFromQuery() {
        String typed = query.trim();
        if (!typed.isEmpty() && typed.matches("[0-9+*#()\\-\\s]+")) {
            placeCall(typed);
            return;
        }
        if (!lastFiltered.isEmpty()) {
            placeCall(lastFiltered.get(0).getNumber());
            return;
        }
        Toasts.show(this, "Nothing to call");
    }

    private void loadContacts() {
        if (checkSelfPermission(android.Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.READ_CONTACTS}, REQ_CONTACTS);
            return;
        }

        if (!CACHE.isEmpty()) {
            allContacts.clear();
            allContacts.addAll(CACHE);
            applyFilter();
        }

        ioExecutor.execute(() -> {
            List<ContactItem> scanned = ContactsRepository.loadAll(this);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                CACHE.clear();
                CACHE.addAll(scanned);
                allContacts.clear();
                allContacts.addAll(scanned);
                applyFilter();
            });

            Map<String, CallPerson> stats = CallPeopleRepository.statsByNumber(this);
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) adapter.setCallStats(stats);
            });
        });
    }

    private void applyFilter() {
        List<ContactItem> filtered = new ArrayList<>();
        for (ContactItem contact : allContacts) {
            if (ContactListBuilder.matchesQuery(contact, query)) {
                contact.setPinned(pinStore.isPinned(contact.getNumber()));
                filtered.add(contact);
            }
        }
        lastFiltered.clear();
        lastFiltered.addAll(filtered);
        adapter.submit(ContactListBuilder.build(filtered, sort));

        boolean empty = filtered.isEmpty();
        binding.textEmptySearch.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.recyclerSearchContacts.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void placeCall(String number) {
        if (number == null || number.trim().isEmpty()) return;
        if (CallPlacer.place(this, number)) {
            return;
        }
        pendingCallNumber = number;
        requestPermissions(new String[]{android.Manifest.permission.CALL_PHONE}, REQ_CALL);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CONTACTS) {
            loadContacts();
        } else if (requestCode == REQ_CALL) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED
                    && pendingCallNumber != null) {
                placeCall(pendingCallNumber);
            }
            pendingCallNumber = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ioExecutor.shutdownNow();
    }
}
