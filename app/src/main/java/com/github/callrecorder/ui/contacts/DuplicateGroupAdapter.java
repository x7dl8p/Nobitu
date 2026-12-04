package com.github.callrecorder.ui.contacts;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.callrecorder.R;
import com.github.callrecorder.contact.DuplicateGrouper;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.List;

/** Lists duplicate groups with a checkbox per contact so the user decides what gets merged. */
public class DuplicateGroupAdapter extends RecyclerView.Adapter<DuplicateGroupAdapter.Holder> {

    /** Called whenever a checkbox changes, so the screen can refresh its merge button. */
    public interface OnSelectionChanged {
        void onSelectionChanged();
    }

    private final List<DuplicateGrouper.Group> groups;
    private final OnSelectionChanged listener;

    public DuplicateGroupAdapter(List<DuplicateGrouper.Group> groups, OnSelectionChanged listener) {
        this.groups = groups;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_duplicate_group, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        DuplicateGrouper.Group group = groups.get(position);
        holder.reason.setText(group.reason);
        holder.confidence.setText(group.confidence == DuplicateGrouper.Confidence.LIKELY
                ? "Likely same person" : "Check first");

        holder.members.removeAllViews();
        for (DuplicateGrouper.Member member : group.members) {
            MaterialCheckBox box = new MaterialCheckBox(holder.itemView.getContext());
            box.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            box.setText(label(member));
            box.setChecked(group.selected.contains(member.contactId));
            box.setOnCheckedChangeListener((button, checked) -> {
                if (checked) {
                    group.selected.add(member.contactId);
                } else {
                    group.selected.remove(member.contactId);
                }
                listener.onSelectionChanged();
            });
            holder.members.addView(box);
        }
    }

    private static String label(DuplicateGrouper.Member member) {
        if (member.numbers.isEmpty()) {
            return member.displayName();
        }
        return member.displayName() + "\n" + String.join(", ", member.numbers);
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final TextView reason;
        final TextView confidence;
        final LinearLayout members;

        Holder(@NonNull View view) {
            super(view);
            reason = view.findViewById(R.id.text_reason);
            confidence = view.findViewById(R.id.text_confidence);
            members = view.findViewById(R.id.members);
        }
    }
}
