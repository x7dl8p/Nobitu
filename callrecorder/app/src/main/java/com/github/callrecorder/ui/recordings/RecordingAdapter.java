package com.github.callrecorder.ui.recordings;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import com.github.callrecorder.databinding.ItemRecordingBinding;

public class RecordingAdapter extends RecyclerView.Adapter<RecordingAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(RecordingItem item, int position);
        void onDeleteClick(RecordingItem item, int position);
        void onShareClick(RecordingItem item);
    }

    private final List<RecordingItem> items;
    private final OnItemClickListener listener;

    public RecordingAdapter(List<RecordingItem> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecordingBinding binding = ItemRecordingBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecordingItem item = items.get(position);
        holder.binding.textCallerName.setText(item.getCallerName());
        holder.binding.textDate.setText(item.getDateString());
        holder.binding.textDuration.setText(item.getDuration());

        String callerName = item.getCallerName();
        String initial = (callerName == null || callerName.trim().isEmpty())
                ? "?"
                : callerName.trim().substring(0, 1).toUpperCase(Locale.US);
        holder.binding.textAvatar.setText(initial);

        holder.itemView.setOnClickListener(v -> {
            int adapterPosition = holder.getBindingAdapterPosition();
            if (listener != null && adapterPosition != RecyclerView.NO_POSITION) {
                listener.onItemClick(item, adapterPosition);
            }
        });

        holder.binding.btnMore.setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(v.getContext(), v, Gravity.END);
            menu.getMenu().add(0, 1, 0, "Share");
            menu.getMenu().add(0, 2, 1, "Delete");
            menu.setOnMenuItemClickListener(menuItem -> {
                if (listener == null) return false;
                if (menuItem.getItemId() == 1) {
                    listener.onShareClick(item);
                    return true;
                }
                if (menuItem.getItemId() == 2) {
                    listener.onDeleteClick(item, holder.getBindingAdapterPosition());
                    return true;
                }
                return false;
            });
            menu.show();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public final ItemRecordingBinding binding;

        public ViewHolder(ItemRecordingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
