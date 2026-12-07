package com.example.zerocase.ui.dashboard;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.zerocase.R;
import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.databinding.ItemCaseBinding;
import com.example.zerocase.ui.common.CaseUi;

/** Displays the case cards. DiffUtil only redraws cards whose content changed. */
public class CaseAdapter extends ListAdapter<CaseCardItem, CaseAdapter.CaseViewHolder> {

    public interface OnCaseClick {
        void onCaseClick(CaseFile caseFile);
    }

    private static final DiffUtil.ItemCallback<CaseCardItem> DIFF =
            new DiffUtil.ItemCallback<CaseCardItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull CaseCardItem a, @NonNull CaseCardItem b) {
                    return a.getCaseFile().getId().equals(b.getCaseFile().getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull CaseCardItem a, @NonNull CaseCardItem b) {
                    return a.isSolved() == b.isSolved() && a.getScore() == b.getScore();
                }
            };

    private final OnCaseClick listener;

    public CaseAdapter(OnCaseClick listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public CaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCaseBinding binding = ItemCaseBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CaseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CaseViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class CaseViewHolder extends RecyclerView.ViewHolder {
        private final ItemCaseBinding b;

        CaseViewHolder(ItemCaseBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(CaseCardItem item, OnCaseClick listener) {
            Context ctx = b.getRoot().getContext();
            CaseFile c = item.getCaseFile();

            b.caseNumber.setText(CaseUi.caseNumber(c.getId()));
            b.caseTitle.setText(c.getTitle());
            b.caseBriefing.setText(c.getBriefing());

            b.difficultyChip.setText(c.getDifficulty());
            CaseUi.tintChip(b.difficultyChip, CaseUi.difficultyColor(ctx, c.getDifficulty()));
            b.categoryChip.setText(c.getCategory());
            CaseUi.tintChip(b.categoryChip, ContextCompat.getColor(ctx, R.color.zc_magenta));

            if (item.isSolved()) {
                b.statusChip.setText(R.string.status_solved);
                CaseUi.tintChip(b.statusChip, ContextCompat.getColor(ctx, R.color.zc_green));
                b.scoreGroup.setVisibility(View.VISIBLE);
                b.scoreText.setText(ctx.getString(R.string.score_format, item.getScore()));
                b.scoreBar.setProgressCompat(item.getScore(), false);
            } else {
                b.statusChip.setText(R.string.status_new);
                CaseUi.tintChip(b.statusChip, ContextCompat.getColor(ctx, R.color.zc_cyan));
                b.scoreGroup.setVisibility(View.GONE);
            }

            b.getRoot().setOnClickListener(v -> listener.onCaseClick(c));
        }
    }
}