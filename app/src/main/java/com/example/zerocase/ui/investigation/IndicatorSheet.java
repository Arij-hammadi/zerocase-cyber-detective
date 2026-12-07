package com.example.zerocase.ui.investigation;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.zerocase.R;
import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.Indicator;
import com.example.zerocase.databinding.SheetIndicatorsBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.Collections;
import java.util.List;

/**
 * Bottom sheet showing one item (evidence, log line or message) and the indicators
 * that can be flagged on it. Reused by the Board, Logs and Messages tabs.
 */
public class IndicatorSheet extends BottomSheetDialogFragment {

    public static final String TAG = "IndicatorSheet";
    private static final String ARG_TARGET = "target";
    private static final String ARG_TITLE = "title";
    private static final String ARG_CONTENT = "content";

    public static IndicatorSheet newInstance(String targetId, String title, String content) {
        Bundle args = new Bundle();
        args.putString(ARG_TARGET, targetId);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_CONTENT, content);
        IndicatorSheet sheet = new IndicatorSheet();
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        SheetIndicatorsBinding b = SheetIndicatorsBinding.inflate(inflater, container, false);
        Bundle args = requireArguments();
        b.sheetTitle.setText(args.getString(ARG_TITLE));
        b.sheetContent.setText(args.getString(ARG_CONTENT));

        InvestigationViewModel vm = new ViewModelProvider(requireActivity()).get(InvestigationViewModel.class);
        CaseFile c = vm.getCase().getValue();
        List<Indicator> indicators = (c == null)
                ? Collections.<Indicator>emptyList()
                : c.getIndicatorsFor(args.getString(ARG_TARGET));

        b.sheetEmpty.setVisibility(indicators.isEmpty() ? View.VISIBLE : View.GONE);

        int textColor = ContextCompat.getColor(requireContext(), R.color.zc_text);
        ColorStateList boxTint = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.zc_red));

        for (Indicator indicator : indicators) {
            MaterialCheckBox box = new MaterialCheckBox(requireContext());
            box.setText(indicator.getLabel());
            box.setTextColor(textColor);
            box.setButtonTintList(boxTint);
            box.setChecked(vm.isFlagged(indicator.getId()));
            // setFlagged(id, checked) is idempotent: safe even if called twice
            box.setOnCheckedChangeListener((button, checked) -> vm.setFlagged(indicator.getId(), checked));
            b.indicatorList.addView(box);
        }
        return b.getRoot();
    }
}