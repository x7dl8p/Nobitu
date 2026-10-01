package com.github.callrecorder.ui.calls;

import android.text.format.DateUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import com.github.callrecorder.R;
import com.github.callrecorder.databinding.ItemCallPersonBinding;
import com.github.callrecorder.databinding.ItemLoadMoreBinding;

public class CallsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_PERSON = 0;
    private static final int TYPE_LOAD_MORE = 1;
    public static final int PAGE_SIZE = 50;

    public interface Listener {
        void onOpenRecordings(CallPerson person);
        void onCall(CallPerson person);
        void onTogglePin(CallPerson person);
        void onCopyNumber(CallPerson person);
        void onWhatsApp(CallPerson person);
        void onStartDrag(RecyclerView.ViewHolder holder);
    }

    private final List<CallPerson> people;
    private final Listener listener;
    private int visibleLimit = PAGE_SIZE;

    public CallsAdapter(List<CallPerson> people, Listener listener) {
        this.people = people;
        this.listener = listener;
    }

    public void resetPaging() {
        visibleLimit = PAGE_SIZE;
    }

    private boolean hasMore() {
        return people.size() > visibleLimit;
    }

    @Override
    public int getItemViewType(int position) {
        return hasMore() && position == visibleLimit ? TYPE_LOAD_MORE : TYPE_PERSON;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_LOAD_MORE) {
            return new LoadMoreHolder(ItemLoadMoreBinding.inflate(inflater, parent, false));
        }
        return new ViewHolder(ItemCallPersonBinding.inflate(inflater, parent, false));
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
        CallPerson person = people.get(position);
        ItemCallPersonBinding b = holder.binding;

        String display = person.getDisplayName();
        b.textName.setText(display);
        b.iconPinned.setVisibility(person.isPinned() ? View.VISIBLE : View.GONE);

        String initial = display == null || display.trim().isEmpty()
                ? "?"
                : display.trim().substring(0, 1).toUpperCase(Locale.US);
        b.textAvatar.setText(initial);

        if (person.getLastCallMs() <= 0) {
            b.textMeta.setText("No recent calls");
        } else {
            CharSequence when = DateUtils.getRelativeTimeSpanString(
                    person.getLastCallMs(), System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
            b.textMeta.setText(person.getCallCount() > 1
                    ? when + " · " + person.getCallCount() + " calls"
                    : when);
        }

        int iconRes;
        switch (person.getLastCallType()) {
            case CallHistoryItem.TYPE_OUTGOING:
                iconRes = R.drawable.ic_call_outgoing;
                break;
            case CallHistoryItem.TYPE_MISSED:
                iconRes = R.drawable.ic_call_missed;
                break;
            default:
                iconRes = R.drawable.ic_call_incoming;
                break;
        }
        b.iconCallType.setImageResource(iconRes);
        b.iconCallType.setVisibility(person.getLastCallMs() <= 0 ? View.GONE : View.VISIBLE);

        boolean firstOfPinned = person.isPinned()
                && (position == 0 || !people.get(position - 1).isPinned());
        boolean firstOfRest = !person.isPinned()
                && (position == 0 || people.get(position - 1).isPinned());

        if (firstOfPinned) {
            b.textSection.setText("Pinned");
            b.textSection.setVisibility(View.VISIBLE);
        } else if (firstOfRest) {
            b.textSection.setText("Call logs");
            b.textSection.setVisibility(View.VISIBLE);
        } else {
            b.textSection.setVisibility(View.GONE);
        }

        b.rowBody.setOnClickListener(v -> listener.onOpenRecordings(person));
        b.btnCall.setOnClickListener(v -> listener.onCall(person));

        b.rowBody.setOnLongClickListener(v -> {
            showMenu(v, person);
            if (person.isPinned()) {
                listener.onStartDrag(holder);
            }
            return true;
        });
    }

    private void showMenu(View anchor, CallPerson person) {
        PopupMenu menu = new PopupMenu(anchor.getContext(), anchor, Gravity.END);
        menu.getMenu().add(0, 1, 0, person.isPinned() ? "Unpin" : "Pin");
        menu.getMenu().add(0, 2, 1, "Copy number");
        menu.getMenu().add(0, 3, 2, "WhatsApp");
        menu.getMenu().add(0, 4, 3, "Call");
        menu.getMenu().add(0, 5, 4, "Edit contact");
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1:
                    listener.onTogglePin(person);
                    return true;
                case 2:
                    listener.onCopyNumber(person);
                    return true;
                case 3:
                    listener.onWhatsApp(person);
                    return true;
                case 4:
                    listener.onCall(person);
                    return true;
                case 5:
                    com.github.callrecorder.util.ContactEditor.open(anchor.getContext(), person.getNumber());
                    return true;
                default:
                    return false;
            }
        });
        menu.show();
    }

    @Override
    public int getItemCount() {
        return hasMore() ? visibleLimit + 1 : people.size();
    }

    static class LoadMoreHolder extends RecyclerView.ViewHolder {
        final ItemLoadMoreBinding binding;

        LoadMoreHolder(ItemLoadMoreBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCallPersonBinding binding;

        ViewHolder(ItemCallPersonBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
