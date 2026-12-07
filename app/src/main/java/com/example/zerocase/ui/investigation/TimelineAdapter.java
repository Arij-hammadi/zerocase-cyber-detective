package com.example.zerocase.ui.investigation;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.zerocase.R;
import com.example.zerocase.data.model.TimelineEvent;
import com.example.zerocase.databinding.ItemTimelineBinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Vertical timeline. Keeps its OWN copy of the order while the user drags. */
public class TimelineAdapter extends RecyclerView.Adapter<TimelineAdapter.TimelineViewHolder> {

    public interface DragStarter { void startDrag(RecyclerView.ViewHolder holder); }

    private final List<TimelineEvent> items = new ArrayList<>();
    private final DragStarter dragStarter;

    public TimelineAdapter(DragStarter dragStarter) {
        this.dragStarter = dragStarter;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void submit(List<TimelineEvent> events) {
        items.clear();
        items.addAll(events);
        notifyDataSetChanged();
    }

    /** Called by ItemTouchHelper for every step of a drag: swap two neighbours. */
    public void moveItem(int from, int to) {
        if (from < 0 || to < 0 || from >= items.size() || to >= items.size()) return;
        Collections.swap(items, from, to);
        notifyItemMoved(from, to);
    }

    /** The current order (a copy), handed to the ViewModel on drop. */
    public List<TimelineEvent> getItems() {
        return new ArrayList<>(items);
    }

    @NonNull
    @Override
    public TimelineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new TimelineViewHolder(ItemTimelineBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onBindViewHolder(@NonNull TimelineViewHolder holder, int position) {
        TimelineEvent event = items.get(position);
        ItemTimelineBinding b = holder.binding;
        Context ctx = b.getRoot().getContext();

        b.stepNumber.setText(ctx.getString(R.string.timeline_step, position + 1));
        b.eventTime.setText(R.string.timeline_hidden_time);   // times are revealed in the debrief
        b.eventLabel.setText(event.getLabel());

        // Clean rail ends: no line above the first item, none below the last
        b.railTop.setVisibility(position == 0 ? View.INVISIBLE : View.VISIBLE);
        b.railBottom.setVisibility(position == items.size() - 1 ? View.INVISIBLE : View.VISIBLE);

        holder.setActive(false);

        // Touching the handle starts the drag immediately (no long-press needed)
        b.dragHandle.setOnTouchListener((v, e) -> {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) dragStarter.startDrag(holder);
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class TimelineViewHolder extends RecyclerView.ViewHolder {
        final ItemTimelineBinding binding;

        TimelineViewHolder(ItemTimelineBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /** Cyan border while the card is being dragged. */
        void setActive(boolean active) {
            binding.card.setBackgroundResource(active ? R.drawable.bg_panel_active : R.drawable.bg_panel);
        }
    }
}