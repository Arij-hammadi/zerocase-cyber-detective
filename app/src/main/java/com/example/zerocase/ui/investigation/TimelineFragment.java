package com.example.zerocase.ui.investigation;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.zerocase.databinding.FragmentTimelineBinding;

/** Timeline tab: drag events into chronological order (times hidden until the debrief). */
public class TimelineFragment extends Fragment {

    private FragmentTimelineBinding binding;
    private InvestigationViewModel viewModel;
    private TimelineAdapter adapter;
    private ItemTouchHelper touchHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTimelineBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(InvestigationViewModel.class);

        adapter = new TimelineAdapter(holder -> touchHelper.startDrag(holder));
        binding.timelineList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.timelineList.setAdapter(adapter);

        touchHelper = new ItemTouchHelper(new DragCallback());
        touchHelper.attachToRecyclerView(binding.timelineList);

        // Take the ViewModel's order only when the list is empty (first display / rotation).
        // Later updates come from our own drops: re-submitting them would break the gesture.
        viewModel.getTimeline().observe(getViewLifecycleOwner(), events -> {
            if (events != null && adapter.getItemCount() == 0) adapter.submit(events);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    /** Up/down drag only, no swipe. */
    private class DragCallback extends ItemTouchHelper.SimpleCallback {

        DragCallback() {
            super(ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0);
        }

        @Override
        public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder dragged,
                              @NonNull RecyclerView.ViewHolder target) {
            adapter.moveItem(dragged.getBindingAdapterPosition(), target.getBindingAdapterPosition());
            return true;
        }

        @Override
        public void onSwiped(@NonNull RecyclerView.ViewHolder holder, int direction) {
            // Swipe disabled (0 in the constructor)
        }

        @Override
        public void onSelectedChanged(@Nullable RecyclerView.ViewHolder holder, int actionState) {
            super.onSelectedChanged(holder, actionState);
            if (actionState == ItemTouchHelper.ACTION_STATE_DRAG
                    && holder instanceof TimelineAdapter.TimelineViewHolder) {
                ((TimelineAdapter.TimelineViewHolder) holder).setActive(true);
            }
        }

        @SuppressLint("NotifyDataSetChanged")
        @Override
        public void clearView(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder holder) {
            super.clearView(rv, holder);   // resets the elevation ItemTouchHelper applied
            if (holder instanceof TimelineAdapter.TimelineViewHolder) {
                ((TimelineAdapter.TimelineViewHolder) holder).setActive(false);
            }
            // Renumber "Step n" and fix the rail ends once the drop animation has finished
            rv.post(adapter::notifyDataSetChanged);
            // Save the final order ONCE per drop
            viewModel.setTimelineOrder(adapter.getItems());
        }
    }
}