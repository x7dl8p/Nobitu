package com.github.callrecorder.ui.calls;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import com.github.callrecorder.R;
import com.github.callrecorder.databinding.ItemCallHistoryBinding;

public class CallHistoryAdapter extends RecyclerView.Adapter<CallHistoryAdapter.ViewHolder> {

    public interface Listener {
        void onCallBack(CallHistoryItem item);
    }

    private final List<CallHistoryItem> items;
    private final Listener listener;

    public CallHistoryAdapter(List<CallHistoryItem> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCallHistoryBinding binding = ItemCallHistoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CallHistoryItem item = items.get(position);

        String displayName = (item.getName() == null || item.getName().trim().isEmpty())
                ? item.getNumber()
                : item.getName();
        holder.binding.textName.setText(displayName);

        String initial = (displayName == null || displayName.trim().isEmpty())
                ? "?"
                : displayName.trim().substring(0, 1).toUpperCase(Locale.US);
        holder.binding.textAvatar.setText(initial);

        holder.binding.textTime.setText(DateUtils.getRelativeTimeSpanString(
                item.getTimestampMs(), System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS));

        int iconRes;
        switch (item.getCallType()) {
            case CallHistoryItem.TYPE_OUTGOING:
                iconRes = R.drawable.ic_call_outgoing;
                break;
            case CallHistoryItem.TYPE_MISSED:
                iconRes = R.drawable.ic_call_missed;
                break;
            case CallHistoryItem.TYPE_INCOMING:
            default:
                iconRes = R.drawable.ic_call_incoming;
                break;
        }
        holder.binding.iconCallType.setImageResource(iconRes);

        holder.binding.btnCallBack.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCallBack(item);
            }
        });
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCallBack(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCallHistoryBinding binding;

        public ViewHolder(ItemCallHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
