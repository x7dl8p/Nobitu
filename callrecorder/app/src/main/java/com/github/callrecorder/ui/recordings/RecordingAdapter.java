package com.github.callrecorder.ui.recordings;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import com.github.callrecorder.databinding.ItemLoadMoreBinding;
import com.github.callrecorder.databinding.ItemRecordingBinding;

public class RecordingAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_ITEM = 0;
    private static final int TYPE_LOAD_MORE = 1;
    public static final int PAGE_SIZE = 50;

    public interface OnItemClickListener {
        void onItemClick(RecordingItem item, int position);
        void onDeleteClick(RecordingItem item, int position);
        void onShareClick(RecordingItem item);
    }

    private final List<RecordingItem> items;
    private final OnItemClickListener listener;
    private int visibleLimit = PAGE_SIZE;

    public RecordingAdapter(List<RecordingItem> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void resetPaging() {
        visibleLimit = PAGE_SIZE;
    }

    private boolean hasMore() {
        return items.size() > visibleLimit;
    }

    @Override
    public int getItemViewType(int position) {
        return hasMore() && position == visibleLimit ? TYPE_LOAD_MORE : TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_LOAD_MORE) {
            return new LoadMoreHolder(ItemLoadMoreBinding.inflate(inflater, parent, false));
        }
        return new ViewHolder(ItemRecordingBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder rawHolder, int position) {
        if (rawHolder instanceof LoadMoreHolder) {
            ((LoadMoreHolder) rawHolder).binding.btnLoadMore.setOnClickListener(v -> {
                visibleLimit += PAGE_SIZE;
                notifyDataSetChanged();
            });
            return;
        }

        ViewHolder holder = (ViewHolder) rawHolder;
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
        return hasMore() ? visibleLimit + 1 : items.size();
    }

    static class LoadMoreHolder extends RecyclerView.ViewHolder {
        final ItemLoadMoreBinding binding;

        LoadMoreHolder(ItemLoadMoreBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public final ItemRecordingBinding binding;

        public ViewHolder(ItemRecordingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
