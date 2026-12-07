package com.example.zerocase.ui.investigation;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.zerocase.R;
import com.example.zerocase.data.model.Message;
import com.example.zerocase.databinding.ItemMessageBinding;

import java.util.ArrayList;
import java.util.List;

/** Email cards. URLs are displayed as NON-clickable text: evidence, not links. */
public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    public interface Listener { void onMessageClick(Message message); }
    public interface FlagCounter { int countFor(String targetId); }

    private final Listener listener;
    private final FlagCounter flagCounter;
    private List<Message> items = new ArrayList<>();

    public MessageAdapter(Listener listener, FlagCounter flagCounter) {
        this.listener = listener;
        this.flagCounter = flagCounter;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void submit(List<Message> messages) {
        items = new ArrayList<>(messages);
        notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void refreshFlags() {
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MessageViewHolder(ItemMessageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message m = items.get(position);
        ItemMessageBinding b = holder.binding;
        Context ctx = b.getRoot().getContext();

        b.msgDate.setText(m.getDate());
        b.msgFrom.setText(ctx.getString(R.string.msg_from, m.getFrom()));
        b.msgTo.setText(ctx.getString(R.string.msg_to, m.getTo()));
        b.msgSubject.setText(m.getSubject());
        b.msgBody.setText(m.getBody());
        showLinks(b, m.getUrls(), ctx);

        int flags = flagCounter.countFor(m.getId());
        b.flagChip.setVisibility(flags > 0 ? View.VISIBLE : View.GONE);
        b.flagChip.setText(ctx.getString(R.string.flagged_format, flags));

        b.getRoot().setOnClickListener(v -> listener.onMessageClick(m));
    }

    /**
     * Each URL = a plain TextView: no autoLink, no click listener -> it can never be opened.
     * http:// (no TLS) in red, everything else in amber (HTTPS does not mean legitimate).
     */
    private static void showLinks(ItemMessageBinding b, List<String> urls, Context ctx) {
        b.linksContainer.removeAllViews();   // recycled card: drop the previous email's links
        b.linksGroup.setVisibility(urls.isEmpty() ? View.GONE : View.VISIBLE);
        for (String url : urls) {
            TextView tv = new TextView(ctx);
            tv.setText("> " + url);
            tv.setTypeface(Typeface.MONOSPACE);
            tv.setTextSize(11);
            tv.setTextColor(ContextCompat.getColor(ctx,
                    url.startsWith("http://") ? R.color.zc_red : R.color.zc_amber));
            b.linksContainer.addView(tv);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        final ItemMessageBinding binding;

        MessageViewHolder(ItemMessageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}