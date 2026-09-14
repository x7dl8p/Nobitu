package com.github.callrecorder;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.github.callrecorder.databinding.ActivityWhitelistBinding;
import com.github.callrecorder.ui.ignorelist.IgnoreListAdapter;
import com.github.callrecorder.util.ThemeHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class WhitelistActivity extends AppCompatActivity {

    private static final String KEY_WHITELIST = "ignored_numbers";

    private ActivityWhitelistBinding binding;
    private SharedPreferences prefs;
    private final List<String> entries = new ArrayList<>();
    private IgnoreListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(ThemeHelper.PREFS, MODE_PRIVATE);

        binding = ActivityWhitelistBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.recyclerWhitelist.setLayoutManager(new LinearLayoutManager(this));
        adapter = new IgnoreListAdapter(entries, this::removeNumber);
        binding.recyclerWhitelist.setAdapter(adapter);

        binding.fabAdd.setOnClickListener(v -> showAddDialog());

        refresh();
    }

    private void removeNumber(String number) {
        Set<String> current = new HashSet<>(prefs.getStringSet(KEY_WHITELIST, new HashSet<>()));
        current.remove(number);
        prefs.edit().putStringSet(KEY_WHITELIST, current).apply();
        refresh();
    }

    private void showAddDialog() {
        EditText input = new EditText(this);
        input.setHint("e.g. +123456789");
        input.setSingleLine(true);

        FrameLayout container = new FrameLayout(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = (int) (24 * getResources().getDisplayMetrics().density);
        params.leftMargin = margin;
        params.rightMargin = margin;
        params.topMargin = (int) (8 * getResources().getDisplayMetrics().density);
        input.setLayoutParams(params);
        container.addView(input);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Add to Whitelist")
                .setMessage("Enter phone number to exclude from call recording:")
                .setView(container)
                .setPositiveButton("Add", (dialog, which) -> {
                    String number = input.getText().toString().trim();
                    if (!number.isEmpty()) {
                        addNumber(number);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void addNumber(String number) {
        Set<String> current = new HashSet<>(prefs.getStringSet(KEY_WHITELIST, new HashSet<>()));
        current.add(number);
        prefs.edit().putStringSet(KEY_WHITELIST, current).apply();
        refresh();
    }

    private void refresh() {
        entries.clear();
        entries.addAll(prefs.getStringSet(KEY_WHITELIST, new HashSet<>()));
        adapter.notifyDataSetChanged();

        boolean empty = entries.isEmpty();
        binding.textEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.recyclerWhitelist.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
