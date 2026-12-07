package com.example.zerocase.ui.investigation;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.zerocase.R;
import com.example.zerocase.data.model.LogEntry;
import com.example.zerocase.databinding.ItemLogBinding;
import com.example.zerocase.ui.common.CaseUi;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** One row per log entry, colored by severity, with a FLAGGED chip. */
public class LogAdapter extends RecyclerView.Adapter<LogAdapter.LogViewHolder> {

    public interface Listener { void onLogClick(LogEntry entry); }
    public interface FlagCounter { int countFor(String targetId); }

    private final Listener listener;
    private final FlagCounter flagCounter;
    private List<LogEntry> items = new ArrayList<>();

    public LogAdapter(Listener listener, FlagCounter flagCounter) {
        this.listener = listener;
        this.flagCounter = flagCounter;
    }

    /** Small lists (4-8 rows): a full refresh is simpler than DiffUtil and costs nothing. */
    @SuppressLint("NotifyDataSetChanged")
    public void submit(List<LogEntry> logs) {
        items = new ArrayList<>(logs);
        notifyDataSetChanged();
    }

    /** Flags changed: redraw the FLAGGED chips (the log data itself did not change). */
    @SuppressLint("NotifyDataSetChanged")
    public void refreshFlags() {
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new LogViewHolder(ItemLogBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        LogEntry entry = items.get(position);
        ItemLogBinding b = holder.binding;
        Context ctx = b.getRoot().getContext();
        int color = CaseUi.statusColor(ctx, entry.getStatus());

        // %-14s pads the actor so the monospace columns line up
        b.logMeta.setText(String.format(Locale.US, "%s  %-14s %s",
                entry.getTimestamp(), entry.getActor(), entry.getIp()));
        b.logAction.setText(entry.getAction() + "  [" + entry.getStatus() + "]");
        b.logAction.setTextColor(color);
        b.severityBar.setBackgroundColor(color);
        b.logDetail.setText(entry.getDetail());

        int flags = flagCounter.countFor(entry.getId());
        b.flagChip.setVisibility(flags > 0 ? View.VISIBLE : View.GONE);   // reset for recycled rows
        b.flagChip.setText(ctx.getString(R.string.flagged_format, flags));

        b.getRoot().setOnClickListener(v -> listener.onLogClick(entry));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        final ItemLogBinding binding;

        LogViewHolder(ItemLogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}