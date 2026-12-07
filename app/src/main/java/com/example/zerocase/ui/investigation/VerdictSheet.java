package com.example.zerocase.ui.investigation;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.zerocase.R;
import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.Conclusion;
import com.example.zerocase.databinding.SheetVerdictBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.radiobutton.MaterialRadioButton;

/** "Final verdict" panel: choose one conclusion, confirm, submit (irreversible). */
public class VerdictSheet extends BottomSheetDialogFragment {

    public static final String TAG = "VerdictSheet";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        SheetVerdictBinding b = SheetVerdictBinding.inflate(inflater, container, false);
        InvestigationViewModel vm = new ViewModelProvider(requireActivity()).get(InvestigationViewModel.class);

        CaseFile c = vm.getCase().getValue();
        if (c == null) {
            dismiss();
            return b.getRoot();
        }

        b.summaryText.setText(getString(R.string.verdict_summary,
                vm.getFlaggedIds().size(), vm.getTimelineOrderIds().size()));

        int textColor = ContextCompat.getColor(requireContext(), R.color.zc_text);
        ColorStateList tint = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.zc_cyan));

        for (Conclusion conclusion : c.getConclusions()) {
            MaterialRadioButton radio = new MaterialRadioButton(requireContext());
            radio.setId(View.generateViewId());          // RadioGroup needs unique ids
            radio.setTag(conclusion.getId());            // which conclusion this button is
            radio.setText(conclusion.getLabel());
            radio.setTextColor(textColor);
            radio.setButtonTintList(tint);
            b.conclusionGroup.addView(radio);
        }

        b.conclusionGroup.setOnCheckedChangeListener((group, checkedId) ->
                b.submitButton.setEnabled(checkedId != View.NO_ID));

        b.submitButton.setOnClickListener(v -> {
            RadioButton checked = b.getRoot().findViewById(b.conclusionGroup.getCheckedRadioButtonId());
            if (checked == null) return;
            String conclusionId = (String) checked.getTag();

            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.verdict_confirm_title)
                    .setMessage(R.string.verdict_confirm_message)
                    .setNegativeButton(R.string.action_cancel, null)
                    .setPositiveButton(R.string.action_issue_verdict, (dialog, which) -> {
                        vm.submitVerdict(conclusionId);
                        dismiss();
                    })
                    .show();
        });
        return b.getRoot();
    }
}