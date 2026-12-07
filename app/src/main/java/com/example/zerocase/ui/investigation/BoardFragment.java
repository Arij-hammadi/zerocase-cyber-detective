package com.example.zerocase.ui.investigation;

import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.zerocase.R;
import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.Evidence;
import com.example.zerocase.databinding.FragmentBoardBinding;
import com.example.zerocase.databinding.ItemEvidenceCardBinding;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Interactive evidence board: tap to inspect, long-press to move, swipe to scroll. */
public class BoardFragment extends Fragment {

    private FragmentBoardBinding binding;
    private InvestigationViewModel viewModel;
    private final Map<String, ItemEvidenceCardBinding> cards = new LinkedHashMap<>();
    private BoardLinesView linesView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBoardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // requireActivity(): the SAME ViewModel as the Activity and the other tabs
        viewModel = new ViewModelProvider(requireActivity()).get(InvestigationViewModel.class);

        binding.briefingHeader.setOnClickListener(v -> toggleBriefing());

        // getViewLifecycleOwner(): observers stop when this fragment's VIEW is destroyed
        viewModel.getCase().observe(getViewLifecycleOwner(), this::buildBoard);
        viewModel.getFlagged().observe(getViewLifecycleOwner(), flagged -> refreshFlags());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // The fragment can outlive its view: drop view references to avoid memory leaks
        binding = null;
        cards.clear();
        linesView = null;
    }

    private void toggleBriefing() {
        boolean show = binding.briefingBody.getVisibility() != View.VISIBLE;
        binding.briefingBody.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.briefingToggle.setText(show ? "-" : "+");
    }

    private void buildBoard(CaseFile c) {
        if (c == null || binding == null) return;
        binding.briefingText.setText(c.getBriefing());
        binding.objectiveText.setText(c.getObjective());

        FrameLayout board = binding.boardCanvas;
        board.removeAllViews();
        cards.clear();
        Map<String, View> cardViews = new HashMap<>();

        int index = 0;
        for (Evidence e : c.getEvidence()) {
            ItemEvidenceCardBinding card = ItemEvidenceCardBinding.inflate(getLayoutInflater(), board, false);
            card.evidenceType.setText(e.getType().replace('_', ' '));
            card.evidenceContent.setText(e.getContent());
            card.evidenceTitle.setText(e.getTitle());

            View root = card.getRoot();
            board.addView(root);
            root.setX(dp(e.getX()));
            root.setY(dp(e.getY()));
            root.setRotation(index % 2 == 0 ? -2f : 2f);   // pinned-photo look
            root.setOnClickListener(v -> openIndicators(e));
            root.setOnTouchListener(new DragListener());

            cards.put(e.getId(), card);
            cardViews.put(e.getId(), root);
            index++;
        }

        // Strings + pins: EXPLICIT size = the board's minWidth/minHeight (720 x 520 dp in px).
        // MATCH_PARENT would give 0 x 0 here: a FrameLayout measured with UNSPECIFIED only
        // re-measures its MATCH_PARENT children when it has more than one of them.
        linesView = new BoardLinesView(requireContext());
        board.addView(linesView, new FrameLayout.LayoutParams(
                board.getMinimumWidth(), board.getMinimumHeight()));
        linesView.setBoard(cardViews, c.getLinks());

        refreshFlags();
    }

    /** Updates the FLAGGED chips and the red pins. */
    private void refreshFlags() {
        if (binding == null || linesView == null) return;
        Set<String> flaggedCards = new HashSet<>();
        for (Map.Entry<String, ItemEvidenceCardBinding> entry : cards.entrySet()) {
            int count = viewModel.countFlagsFor(entry.getKey());
            entry.getValue().flagChip.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
            entry.getValue().flagChip.setText(getString(R.string.flagged_format, count));
            if (count > 0) flaggedCards.add(entry.getKey());
        }
        linesView.setFlaggedCards(flaggedCards);
    }

    private void openIndicators(Evidence e) {
        IndicatorSheet.newInstance(e.getId(), e.getTitle(), e.getContent())
                .show(getChildFragmentManager(), IndicatorSheet.TAG);
    }

    private float dp(int value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(value, max));
    }

    /**
     * Tap        = open the card.
     * Swipe      = the scroll views take the gesture (screen / board scrolls).
     * Long-press = pick the card up (haptic + lift), then it follows the finger.
     */
    private class DragListener implements View.OnTouchListener {
        private float downX, downY, startX, startY;
        private boolean dragging;   // card picked up after a long-press
        private boolean moved;      // finger moved before the long-press: it is a scroll
        private Runnable pendingDrag;

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getRawX();
                    downY = event.getRawY();
                    startX = v.getX();
                    startY = v.getY();
                    dragging = false;
                    moved = false;
                    // Start dragging only if the finger stays still for a long-press
                    pendingDrag = () -> startDrag(v);
                    v.postDelayed(pendingDrag, ViewConfiguration.getLongPressTimeout());
                    return true;

                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - downX;
                    float dy = event.getRawY() - downY;
                    if (dragging) {
                        View board = (View) v.getParent();
                        v.setX(clamp(startX + dx, 0, board.getWidth() - v.getWidth()));
                        v.setY(clamp(startY + dy, 0, board.getHeight() - v.getHeight()));
                        if (linesView != null) linesView.invalidate();   // strings follow
                    } else if (!moved && Math.hypot(dx, dy)
                            > ViewConfiguration.get(v.getContext()).getScaledTouchSlop()) {
                        // Moved before the long-press: it is a scroll, not a drag.
                        // We never blocked the parents, so the scroll views take over.
                        moved = true;
                        v.removeCallbacks(pendingDrag);
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                    v.removeCallbacks(pendingDrag);
                    if (dragging) {
                        endDrag(v);
                    } else if (!moved) {
                        v.performClick();   // a tap: triggers openIndicators()
                    }
                    return true;

                case MotionEvent.ACTION_CANCEL:   // a scroll view took the gesture
                    v.removeCallbacks(pendingDrag);
                    if (dragging) endDrag(v);
                    return true;

                default:
                    return false;
            }
        }

        private void startDrag(View v) {
            dragging = true;
            // From now on, the scroll views must not steal the gesture
            v.getParent().requestDisallowInterceptTouchEvent(true);
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            v.setTranslationZ(dp(8));   // above the other cards and the strings
            v.animate().scaleX(1.06f).scaleY(1.06f).setDuration(120).start();
        }

        private void endDrag(View v) {
            dragging = false;
            v.setTranslationZ(0);
            v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
        }
    }
}