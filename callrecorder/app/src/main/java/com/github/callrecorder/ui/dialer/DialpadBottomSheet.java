package com.github.callrecorder.ui.dialer;

import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.github.callrecorder.R;
import com.github.callrecorder.databinding.DialogDialpadBinding;
import com.github.callrecorder.databinding.ItemDialKeyBinding;
import com.github.callrecorder.ui.contacts.ContactItem;
import com.github.callrecorder.ui.contacts.ContactsAdapter;
import com.github.callrecorder.ui.contacts.ContactsRepository;
import com.github.callrecorder.ui.contacts.T9Matcher;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class DialpadBottomSheet extends BottomSheetDialogFragment {

    public interface Listener {
        void onDial(String number);
    }

    private static final String[][] KEYS = {
            {"1", ""}, {"2", "ABC"}, {"3", "DEF"},
            {"4", "GHI"}, {"5", "JKL"}, {"6", "MNO"},
            {"7", "PQRS"}, {"8", "TUV"}, {"9", "WXYZ"},
            {"*", ""}, {"0", "+"}, {"#", ""}
    };

    private DialogDialpadBinding binding;
    private Listener listener;
    private final StringBuilder number = new StringBuilder();
    private ToneGenerator toneGenerator;
    private final List<ContactItem> allContacts = new ArrayList<>();
    private ContactsAdapter suggestionsAdapter;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    public static DialpadBottomSheet newInstance() {
        return new DialpadBottomSheet();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogDialpadBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_DTMF, 60);
        } catch (Exception ignored) {}

        buildKeys();

        suggestionsAdapter = new ContactsAdapter(new ContactsAdapter.Listener() {
            @Override
            public void onCall(ContactItem contact) {
                dial(contact.getNumber());
            }

            @Override
            public void onTogglePin(ContactItem contact) {}

            @Override
            public void onCopyNumber(ContactItem contact) {}

            @Override
            public void onAddToWhitelist(ContactItem contact) {}
        });
        binding.recyclerSuggestions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerSuggestions.setAdapter(suggestionsAdapter);

        binding.btnBackspace.setOnClickListener(v -> {
            if (number.length() > 0) {
                number.deleteCharAt(number.length() - 1);
                updateDisplay();
            }
        });
        binding.btnBackspace.setOnLongClickListener(v -> {
            number.setLength(0);
            updateDisplay();
            return true;
        });

        binding.btnCall.setOnClickListener(v -> dial(number.toString()));

        loadContactsForSuggestions();
        updateDisplay();
    }

    private void buildKeys() {
        for (String[] key : KEYS) {
            ItemDialKeyBinding keyBinding = ItemDialKeyBinding.inflate(
                    getLayoutInflater(), binding.dialGrid, false);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
            keyBinding.getRoot().setLayoutParams(params);

            keyBinding.textDigit.setText(key[0]);
            keyBinding.textLetters.setText(key[1]);
            keyBinding.textLetters.setVisibility(key[1].isEmpty() ? View.INVISIBLE : View.VISIBLE);

            keyBinding.getRoot().setOnClickListener(v -> {
                appendDigit(key[0]);
                playTone(key[0]);
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            });

            binding.dialGrid.addView(keyBinding.getRoot());
        }
    }

    private void appendDigit(String digit) {
        number.append(digit);
        updateDisplay();
    }

    private void playTone(String digit) {
        if (toneGenerator == null) return;
        int tone;
        switch (digit) {
            case "1": tone = ToneGenerator.TONE_DTMF_1; break;
            case "2": tone = ToneGenerator.TONE_DTMF_2; break;
            case "3": tone = ToneGenerator.TONE_DTMF_3; break;
            case "4": tone = ToneGenerator.TONE_DTMF_4; break;
            case "5": tone = ToneGenerator.TONE_DTMF_5; break;
            case "6": tone = ToneGenerator.TONE_DTMF_6; break;
            case "7": tone = ToneGenerator.TONE_DTMF_7; break;
            case "8": tone = ToneGenerator.TONE_DTMF_8; break;
            case "9": tone = ToneGenerator.TONE_DTMF_9; break;
            case "0": tone = ToneGenerator.TONE_DTMF_0; break;
            case "*": tone = ToneGenerator.TONE_DTMF_S; break;
            case "#": tone = ToneGenerator.TONE_DTMF_P; break;
            default: return;
        }
        toneGenerator.startTone(tone, 80);
    }

    private void updateDisplay() {
        if (binding == null) return;
        binding.textNumber.setText(number);
        binding.btnBackspace.setVisibility(number.length() > 0 ? View.VISIBLE : View.INVISIBLE);
        updateSuggestions();
    }

    private void loadContactsForSuggestions() {
        if (requireContext().checkSelfPermission(android.Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        ioExecutor.execute(() -> {
            List<ContactItem> scanned = ContactsRepository.loadAll(requireContext());
            if (getActivity() == null) return;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded()) return;
                allContacts.clear();
                allContacts.addAll(scanned);
                updateSuggestions();
            });
        });
    }

    private void updateSuggestions() {
        if (binding == null) return;
        String digits = number.toString();
        if (digits.isEmpty()) {
            binding.recyclerSuggestions.setVisibility(View.GONE);
            return;
        }

        List<ContactItem> matches = T9Matcher.filter(allContacts, digits);
        if (matches.size() > 5) {
            matches = matches.subList(0, 5);
        }
        List<Object> rows = new ArrayList<>(matches);
        suggestionsAdapter.submit(rows);
        binding.recyclerSuggestions.setVisibility(matches.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void dial(String value) {
        if (value == null || value.trim().isEmpty()) return;
        if (listener != null) {
            listener.onDial(value);
        }
        dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
        ioExecutor.shutdownNow();
        binding = null;
    }
}
