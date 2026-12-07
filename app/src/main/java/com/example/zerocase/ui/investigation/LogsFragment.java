package com.example.zerocase.ui.investigation;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.zerocase.R;
import com.example.zerocase.data.model.LogEntry;
import com.example.zerocase.databinding.FragmentLogsBinding;

import java.util.ArrayList;
import java.util.List;

/** Log viewer tab: live search + severity colors + tap a line to flag it. */
public class LogsFragment extends Fragment {

    private FragmentLogsBinding binding;
    private LogAdapter adapter;
    private List<LogEntry> allLogs = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLogsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InvestigationViewModel viewModel =
                new ViewModelProvider(requireActivity()).get(InvestigationViewModel.class);

        // Method references: the adapter only knows two functions, not the ViewModel
        adapter = new LogAdapter(this::openIndicators, viewModel::countFlagsFor);
        binding.logList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.logList.setAdapter(adapter);

        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { applyFilter(); }
        });

        viewModel.getCase().observe(getViewLifecycleOwner(), c -> {
            if (c == null) return;
            allLogs = c.getLogs();
            applyFilter();
        });
        viewModel.getFlagged().observe(getViewLifecycleOwner(), flagged -> adapter.refreshFlags());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void applyFilter() {
        if (binding == null) return;
        CharSequence text = binding.searchInput.getText();
        List<LogEntry> visible = LogFilter.filter(allLogs, text == null ? "" : text.toString());
        adapter.submit(visible);
        binding.countText.setText(getString(R.string.logs_count, visible.size(), allLogs.size()));
    }

    private void openIndicators(LogEntry l) {
        String title = l.getTimestamp() + "  " + l.getAction();
        String content = "Time:    " + l.getTimestamp()
                + "\nActor:   " + l.getActor()
                + "\nIP:      " + l.getIp()
                + "\nAction:  " + l.getAction()
                + "\nStatus:  " + l.getStatus()
                + "\nDetail:  " + l.getDetail();
        IndicatorSheet.newInstance(l.getId(), title, content)
                .show(getChildFragmentManager(), IndicatorSheet.TAG);
    }
}