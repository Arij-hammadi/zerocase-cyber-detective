package com.example.zerocase.ui.investigation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.zerocase.data.model.Message;
import com.example.zerocase.databinding.FragmentMessagesBinding;

/** Messages tab: intercepted emails, links shown as non-clickable evidence. */
public class MessagesFragment extends Fragment {

    private FragmentMessagesBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMessagesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InvestigationViewModel viewModel =
                new ViewModelProvider(requireActivity()).get(InvestigationViewModel.class);

        MessageAdapter adapter = new MessageAdapter(this::openIndicators, viewModel::countFlagsFor);
        binding.messageList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.messageList.setAdapter(adapter);

        viewModel.getCase().observe(getViewLifecycleOwner(), c -> {
            if (c == null || binding == null) return;
            adapter.submit(c.getMessages());
            binding.emptyText.setVisibility(c.getMessages().isEmpty() ? View.VISIBLE : View.GONE);
        });
        viewModel.getFlagged().observe(getViewLifecycleOwner(), flagged -> adapter.refreshFlags());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void openIndicators(Message m) {
        StringBuilder content = new StringBuilder()
                .append("From:    ").append(m.getFrom())
                .append("\nTo:      ").append(m.getTo())
                .append("\nDate:    ").append(m.getDate())
                .append("\nSubject: ").append(m.getSubject())
                .append("\n\n").append(m.getBody());
        if (!m.getUrls().isEmpty()) {
            content.append("\n\nLinks:");
            for (String url : m.getUrls()) content.append("\n> ").append(url);
        }
        IndicatorSheet.newInstance(m.getId(), m.getSubject(), content.toString())
                .show(getChildFragmentManager(), IndicatorSheet.TAG);
    }
}