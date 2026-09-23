package com.github.callrecorder.ui.ignorelist;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.github.callrecorder.contact.ContactResolver;
import com.github.callrecorder.databinding.ItemIgnoreBinding;

public class IgnoreListAdapter extends RecyclerView.Adapter<IgnoreListAdapter.ViewHolder> {

    public interface OnDeleteListener {
        void onDelete(String number);
    }

    private final List<String> items;
    private final OnDeleteListener deleteListener;

    public IgnoreListAdapter(List<String> items, OnDeleteListener deleteListener) {
        this.items = items;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemIgnoreBinding binding = ItemIgnoreBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String number = items.get(position);
        holder.binding.textNumber.setText(number);

        Context ctx = holder.itemView.getContext();
        String name = ContactResolver.getContactName(ctx, number);
        if (name != null && !name.equals(number) && !name.equalsIgnoreCase("Unknown")) {
            holder.binding.textName.setText(name);
            holder.binding.textAvatar.setText(name.substring(0, 1).toUpperCase());
        } else {
            holder.binding.textName.setText("Manual Ignored Entry");
            holder.binding.textAvatar.setText("#");
        }

        holder.binding.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(number);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemIgnoreBinding binding;

        public ViewHolder(ItemIgnoreBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
