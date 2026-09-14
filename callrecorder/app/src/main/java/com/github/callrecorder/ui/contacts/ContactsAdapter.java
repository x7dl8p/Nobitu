package com.github.callrecorder.ui.contacts;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.github.callrecorder.databinding.ItemContactBinding;
import com.github.callrecorder.databinding.ItemContactHeaderBinding;

public class ContactsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_CONTACT = 1;

    public interface Listener {
        void onCall(ContactItem contact);
        void onTogglePin(ContactItem contact);
        void onCopyNumber(ContactItem contact);
        void onAddToWhitelist(ContactItem contact);
    }

    private final List<Object> rows = new ArrayList<>();
    private final Listener listener;

    public ContactsAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Object> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position) instanceof String ? VIEW_TYPE_HEADER : VIEW_TYPE_CONTACT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADER) {
            return new HeaderHolder(ItemContactHeaderBinding.inflate(inflater, parent, false));
        }
        return new ContactHolder(ItemContactBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object row = rows.get(position);
        if (holder instanceof HeaderHolder) {
            String section = (String) row;
            ((HeaderHolder) holder).binding.textHeader.setText(
                    section.equals(ContactListBuilder.SECTION_PINNED) ? "Pinned" : section);
            return;
        }

        ContactItem contact = (ContactItem) row;
        ContactHolder contactHolder = (ContactHolder) holder;
        bindContact(contactHolder, contact);
    }

    private void bindContact(ContactHolder holder, ContactItem contact) {
        holder.binding.textName.setText(contact.getName());
        holder.binding.textNumber.setText(contact.getNumber());
        holder.binding.iconPinned.setVisibility(contact.isPinned() ? android.view.View.VISIBLE : android.view.View.GONE);

        String name = contact.getName();
        String initial = (name == null || name.trim().isEmpty())
                ? "?"
                : name.trim().substring(0, 1).toUpperCase(Locale.US);
        holder.binding.textAvatar.setText(initial);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCall(contact);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onTogglePin(contact);
            }
            return true;
        });

        holder.binding.btnMore.setOnClickListener(v -> showOverflowMenu(v, contact));
    }

    private void showOverflowMenu(android.view.View anchor, ContactItem contact) {
        PopupMenu menu = new PopupMenu(anchor.getContext(), anchor, Gravity.END);
        menu.getMenu().add(0, 1, 0, "Call");
        menu.getMenu().add(0, 2, 1, contact.isPinned() ? "Unpin" : "Pin");
        menu.getMenu().add(0, 3, 2, "Copy number");
        menu.getMenu().add(0, 4, 3, "Add to whitelist");
        menu.setOnMenuItemClickListener(item -> {
            if (listener == null) {
                return false;
            }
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
                    listener.onAddToWhitelist(contact);
                    return true;
                default:
                    return false;
            }
        });
        menu.show();
    }

    @Override
    public int getItemCount() {
        return rows.size();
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
