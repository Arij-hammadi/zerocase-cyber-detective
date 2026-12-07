package com.example.zerocase.ui.investigation;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.zerocase.R;
import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.repository.AuthRepository;
import com.example.zerocase.databinding.ActivityInvestigationBinding;
import com.example.zerocase.domain.ScoreReport;
import com.example.zerocase.ui.common.CaseUi;
import com.example.zerocase.ui.common.EdgeToEdgeHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayoutMediator;

/** Investigation workspace: header + 4 tabs + verdict bar, sharing one InvestigationViewModel. */
public class InvestigationActivity extends AppCompatActivity {

    private static final String EXTRA_CASE_ID = "com.example.zerocase.extra.CASE_ID";
    private static final int[] TAB_TITLES = {
            R.string.tab_board, R.string.tab_logs, R.string.tab_messages, R.string.tab_timeline
    };

    private ActivityInvestigationBinding binding;
    private InvestigationViewModel viewModel;

    /** The only way to open this screen: guarantees the case id is always provided. */
    public static Intent newIntent(Context context, String caseId) {
        return new Intent(context, InvestigationActivity.class).putExtra(EXTRA_CASE_ID, caseId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String caseId = getIntent().getStringExtra(EXTRA_CASE_ID);
        if (!AuthRepository.getInstance().isLoggedIn() || caseId == null) {
            finish();   // never run without a session or without a case
            return;
        }

        EdgeToEdgeHelper.enable(this);
        binding = ActivityInvestigationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        EdgeToEdgeHelper.applyInsets(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(InvestigationViewModel.class);
        viewModel.load(caseId);

        binding.backButton.setOnClickListener(v -> finish());

        binding.pager.setAdapter(new InvestigationPagerAdapter(this));
        binding.pager.setUserInputEnabled(false);   // swipes belong to the board, not the tabs
        binding.pager.setOffscreenPageLimit(3);     // keep all tabs (and moved cards) alive
        new TabLayoutMediator(binding.tabs, binding.pager,
                (tab, position) -> tab.setText(TAB_TITLES[position])).attach();

        binding.verdictButton.setOnClickListener(v -> {
            ScoreReport existing = viewModel.getResult().getValue();
            if (existing != null) {
                showResult(existing);   // already submitted: just show the result again
            } else if (getSupportFragmentManager().findFragmentByTag(VerdictSheet.TAG) == null) {
                new VerdictSheet().show(getSupportFragmentManager(), VerdictSheet.TAG);
            }
        });

        viewModel.getCase().observe(this, this::showHeader);
        viewModel.getFlagged().observe(this, flagged ->
                binding.flagCount.setText(getString(R.string.flags_count, flagged.size())));
        viewModel.getResult().observe(this, report -> {
            if (report == null) return;
            binding.verdictHint.setText(R.string.verdict_bar_done);
            binding.verdictButton.setText(R.string.action_view_result);
            if (viewModel.markResultShown()) showResult(report);   // once, not on every rotation
        });
        viewModel.getError().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void showHeader(CaseFile c) {
        if (c == null) return;
        binding.caseNumber.setText(CaseUi.caseNumber(c.getId()));
        binding.caseTitle.setText(c.getTitle());
        binding.difficultyChip.setText(c.getDifficulty());
        CaseUi.tintChip(binding.difficultyChip, CaseUi.difficultyColor(this, c.getDifficulty()));
    }

    /** TEMPORARY (Step 11): replaced by the Debrief screen + Firestore save in Step 12. */
    private void showResult(ScoreReport r) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.result_title, r.getTotal()))
                .setMessage(getString(R.string.result_breakdown,
                        r.getConclusionPoints(), r.getIndicatorPoints(), r.getTimelinePoints()))
                .setPositiveButton(R.string.action_ok, null)
                .show();
    }
}