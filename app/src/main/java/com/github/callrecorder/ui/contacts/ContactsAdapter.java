package com.github.callrecorder.ui.contacts;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.github.callrecorder.databinding.ItemContactBinding;
import com.github.callrecorder.databinding.ItemContactHeaderBinding;
import com.github.callrecorder.databinding.ItemLoadMoreBinding;
import com.github.callrecorder.ui.calls.CallPeopleRepository;
import com.github.callrecorder.ui.calls.CallPerson;
import com.github.callrecorder.ui.calls.CallSummary;

public class ContactsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_CONTACT = 1;
    private static final int VIEW_TYPE_LOAD_MORE = 2;
    public static final int PAGE_SIZE = 50;

    public interface Listener {
        void onOpenRecordings(ContactItem contact);
        void onCall(ContactItem contact);
        void onTogglePin(ContactItem contact);
        void onCopyNumber(ContactItem contact);
        void onWhatsApp(ContactItem contact);
    }

    private final List<Object> rows = new ArrayList<>();
    private final Listener listener;
    private Map<String, CallPerson> callStats = new HashMap<>();
    private int visibleLimit = PAGE_SIZE;

    public ContactsAdapter(Listener listener) {
        this.listener = listener;
    }

    /** Last call and call count per number, keyed by {@link CallPeopleRepository#normalize}. */
    public void setCallStats(Map<String, CallPerson> stats) {
        callStats = stats;
        notifyDataSetChanged();
    }

    public void submit(List<Object> newRows) {
        rows.clear();
        rows.addAll(newRows);
        visibleLimit = PAGE_SIZE;
        notifyDataSetChanged();
    }

    private boolean hasMore() {
        return rows.size() > visibleLimit;
    }

    public int positionOfSection(String section) {
        for (int i = 0; i < rows.size(); i++) {
            Object row = rows.get(i);
            if (row instanceof String && row.equals(section)) {
                if (i >= visibleLimit) {
                    visibleLimit = i + PAGE_SIZE;
                    notifyDataSetChanged();
                }
                return i;
            }
        }
        return -1;
    }

    private void loadMore() {
        visibleLimit += PAGE_SIZE;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        if (hasMore() && position == visibleLimit) {
            return VIEW_TYPE_LOAD_MORE;
        }
        return rows.get(position) instanceof String ? VIEW_TYPE_HEADER : VIEW_TYPE_CONTACT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_LOAD_MORE) {
            return new LoadMoreHolder(ItemLoadMoreBinding.inflate(inflater, parent, false));
        }
        if (viewType == VIEW_TYPE_HEADER) {
            return new HeaderHolder(ItemContactHeaderBinding.inflate(inflater, parent, false));
        }
        return new ContactHolder(ItemContactBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof LoadMoreHolder) {
            ((LoadMoreHolder) holder).binding.btnLoadMore.setOnClickListener(v -> loadMore());
            return;
        }

        Object row = rows.get(position);
        if (holder instanceof HeaderHolder) {
            String section = (String) row;
            ((HeaderHolder) holder).binding.textHeader.setText(
                    section.equals(ContactListBuilder.SECTION_PINNED) ? "Pinned" : section);
            return;
        }

        ContactItem contact = (ContactItem) row;
        ItemContactBinding b = ((ContactHolder) holder).binding;

        b.textName.setText(contact.getName());
        b.textNumber.setText(contact.getNumber());
        bindLastCall(b, contact);

        String name = contact.getName();
        String initial = name == null || name.trim().isEmpty()
                ? "?"
                : name.trim().substring(0, 1).toUpperCase(Locale.US);
        b.textAvatar.setText(initial);

        b.getRoot().setOnClickListener(v -> listener.onOpenRecordings(contact));
        b.btnCall.setOnClickListener(v -> listener.onCall(contact));
        b.getRoot().setOnLongClickListener(v -> {
            showMenu(v, contact);
            return true;
        });
    }

    private void showMenu(View anchor, ContactItem contact) {
        PopupMenu menu = new PopupMenu(anchor.getContext(), anchor, Gravity.END);
        menu.getMenu().add(0, 1, 0, "Call");
        menu.getMenu().add(0, 2, 1, contact.isPinned() ? "Unpin" : "Pin");
        menu.getMenu().add(0, 3, 2, "Copy number");
        menu.getMenu().add(0, 4, 3, "WhatsApp");
        menu.getMenu().add(0, 5, 4, "Edit contact");
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1:
                    listener.onCall(contact);
                    return true;
                case 2:
                    listener.onTogglePin(contact);
                    return true;
                case 3:
                    listener.onCopyNumber(contact);
                    return true;
                case 4:
                    listener.onWhatsApp(contact);
                    return true;
                case 5:
                    com.github.callrecorder.util.ContactEditor.open(anchor.getContext(), contact.getNumber());
                    return true;
                default:
                    return false;
            }
        });
        menu.show();
    }

    private void bindLastCall(ItemContactBinding b, ContactItem contact) {
        CallPerson stats = callStats.get(CallPeopleRepository.normalize(contact.getNumber()));
        if (stats == null || stats.getLastCallMs() <= 0) {
            b.textLastCall.setVisibility(View.GONE);
            return;
        }
        b.textLastCall.setText(CallSummary.describe(b.getRoot().getContext(), stats));
        b.textLastCall.setVisibility(View.VISIBLE);
    }

    @Override
    public int getItemCount() {
        return hasMore() ? visibleLimit + 1 : rows.size();
    }

    private static class LoadMoreHolder extends RecyclerView.ViewHolder {
        final ItemLoadMoreBinding binding;

        LoadMoreHolder(ItemLoadMoreBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private static class HeaderHolder extends RecyclerView.ViewHolder {
        final ItemContactHeaderBinding binding;

        HeaderHolder(ItemContactHeaderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private static class ContactHolder extends RecyclerView.ViewHolder {
        final ItemContactBinding binding;

        ContactHolder(ItemContactBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
