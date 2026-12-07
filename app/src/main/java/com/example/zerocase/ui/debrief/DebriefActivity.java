package com.example.zerocase.ui.debrief;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.ColorRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.zerocase.R;
import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.Conclusion;
import com.example.zerocase.data.model.Indicator;
import com.example.zerocase.data.model.TimelineEvent;
import com.example.zerocase.data.repository.AuthRepository;
import com.example.zerocase.databinding.ActivityDebriefBinding;
import com.example.zerocase.databinding.ItemDebriefRowBinding;
import com.example.zerocase.domain.ScoreReport;
import com.example.zerocase.domain.ScoringEngine;
import com.example.zerocase.ui.common.CaseUi;
import com.example.zerocase.ui.common.EdgeToEdgeHelper;

import java.util.ArrayList;
import java.util.List;

/** Educational debrief: score breakdown, evidence feedback, real timeline, lesson. Saves the result. */
public class DebriefActivity extends AppCompatActivity {

    private static final String EXTRA_CASE_ID = "com.example.zerocase.extra.CASE_ID";
    private static final String EXTRA_FLAGGED = "com.example.zerocase.extra.FLAGGED";
    private static final String EXTRA_ORDER = "com.example.zerocase.extra.ORDER";
    private static final String EXTRA_CONCLUSION = "com.example.zerocase.extra.CONCLUSION";

    // Unicode escapes keep this source file pure ASCII
    private static final String MARK_OK = "\u2713";     // check mark
    private static final String MARK_WRONG = "\u2717";  // cross
    private static final String MARK_WARN = "!";
    private static final String MARK_ARROW = "\u2192";  // arrow

    private ActivityDebriefBinding binding;
    private DebriefViewModel viewModel;

    /** Raw answers only: the debrief recomputes the same report with ScoringEngine. */
    public static Intent newIntent(Context context, String caseId, ArrayList<String> flaggedIds,
                                   ArrayList<String> timelineOrder, String conclusionId) {
        return new Intent(context, DebriefActivity.class)
                .putExtra(EXTRA_CASE_ID, caseId)
                .putStringArrayListExtra(EXTRA_FLAGGED, flaggedIds)
                .putStringArrayListExtra(EXTRA_ORDER, timelineOrder)
                .putExtra(EXTRA_CONCLUSION, conclusionId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        String caseId = intent.getStringExtra(EXTRA_CASE_ID);
        if (!AuthRepository.getInstance().isLoggedIn() || caseId == null) {
            finish();
            return;
        }
        List<String> flagged = orEmpty(intent.getStringArrayListExtra(EXTRA_FLAGGED));
        List<String> order = orEmpty(intent.getStringArrayListExtra(EXTRA_ORDER));
        String conclusionId = intent.getStringExtra(EXTRA_CONCLUSION);

        EdgeToEdgeHelper.enable(this);
        binding = ActivityDebriefBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        EdgeToEdgeHelper.applyInsets(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(DebriefViewModel.class);
        viewModel.start(caseId, flagged, order, conclusionId);   // ignored after rotation

        binding.backToCases.setOnClickListener(v -> finish());   // the Dashboard is underneath
        binding.retryButton.setOnClickListener(v -> viewModel.retrySave());

        viewModel.getReport().observe(this, report -> showReport(report, order));
        viewModel.getSaveState().observe(this, this::showSaveState);
        viewModel.getError().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void showReport(ScoreReport r, List<String> userOrder) {
        CaseFile c = viewModel.getCase().getValue();
        if (r == null || c == null) return;

        // ---- Header + score panel ----
        binding.caseNumber.setText(CaseUi.caseNumber(c.getId()));
        binding.caseTitle.setText(c.getTitle());
        binding.scoreText.setText(String.valueOf(r.getTotal()));
        binding.verdictText.setText(r.isConclusionCorrect()
                ? R.string.debrief_verdict_correct : R.string.debrief_verdict_wrong);
        binding.verdictText.setTextColor(color(r.isConclusionCorrect() ? R.color.zc_green : R.color.zc_red));

        setBar(binding.conclusionBar, binding.conclusionValue, r.getConclusionPoints(), ScoringEngine.CONCLUSION_POINTS);
        setBar(binding.indicatorsBar, binding.indicatorsValue, r.getIndicatorPoints(), ScoringEngine.INDICATOR_POINTS);
        setBar(binding.timelineBar, binding.timelineValue, r.getTimelinePoints(), ScoringEngine.TIMELINE_POINTS);

        // ---- Conclusion ----
        binding.conclusionList.removeAllViews();
        Conclusion chosen = r.getChosenConclusion();
        if (chosen != null) {
            addRow(binding.conclusionList, r.isConclusionCorrect() ? MARK_OK : MARK_WRONG,
                    r.isConclusionCorrect() ? R.color.zc_green : R.color.zc_red,
                    chosen.getLabel(), chosen.getExplanation());
        }
        Conclusion correct = r.getCorrectConclusion();
        if (!r.isConclusionCorrect() && correct != null) {
            addRow(binding.conclusionList, MARK_ARROW, R.color.zc_cyan,
                    getString(R.string.correct_answer_prefix, correct.getLabel()), correct.getExplanation());
        }

        // ---- Evidence you found: supports OR contradicts the chosen conclusion ----
        binding.evidenceTitle.setText(r.isConclusionCorrect()
                ? R.string.section_supporting : R.string.section_contradicting);
        binding.evidenceTitle.setTextColor(color(r.isConclusionCorrect() ? R.color.zc_green : R.color.zc_red));
        fillIndicators(binding.evidenceList, r.getHits(), MARK_OK,
                r.isConclusionCorrect() ? R.color.zc_green : R.color.zc_red);

        // ---- Missed indicators + decoys ----
        fillIndicators(binding.missedList, r.getMissed(), MARK_WARN, R.color.zc_amber);
        fillIndicators(binding.decoysList, r.getFalsePositives(), MARK_WRONG, R.color.zc_red);

        // ---- Real timeline, times revealed, user's placement ----
        binding.timelineList.removeAllViews();
        List<TimelineEvent> real = c.getTimeline();
        for (int i = 0; i < real.size(); i++) {
            TimelineEvent e = real.get(i);
            int userIndex = userOrder.indexOf(e.getId());
            boolean ok = userIndex == i;
            addRow(binding.timelineList, ok ? MARK_OK : MARK_WRONG,
                    ok ? R.color.zc_green : R.color.zc_red,
                    e.getTime() + "   " + e.getLabel(),
                    ok ? getString(R.string.timeline_ok) : getString(R.string.timeline_wrong, userIndex + 1));
        }

        // ---- Lesson ----
        binding.lessonText.setText(c.getDebrief());
    }

    private void fillIndicators(LinearLayout container, List<Indicator> indicators,
                                String marker, @ColorRes int markerColor) {
        container.removeAllViews();
        if (indicators.isEmpty()) {
            addRow(container, "-", R.color.zc_text_dim, getString(R.string.none_item), null);
            return;
        }
        for (Indicator i : indicators) {
            addRow(container, marker, markerColor, i.getLabel(), i.getExplanation());
        }
    }

    private void addRow(LinearLayout container, String marker, @ColorRes int markerColor,
                        String title, String detail) {
        ItemDebriefRowBinding row = ItemDebriefRowBinding.inflate(getLayoutInflater(), container, false);
        row.rowMarker.setText(marker);
        row.rowMarker.setTextColor(color(markerColor));
        row.rowTitle.setText(title);
        row.rowDetail.setText(detail);
        row.rowDetail.setVisibility(detail == null || detail.isEmpty() ? View.GONE : View.VISIBLE);
        container.addView(row.getRoot());
    }

    private void setBar(com.google.android.material.progressindicator.LinearProgressIndicator bar,
                        android.widget.TextView value, int points, int max) {
        bar.setMax(max);
        bar.setProgressCompat(points, true);
        value.setText(getString(R.string.score_part_value, points, max));
    }

    private void showSaveState(DebriefViewModel.SaveState state) {
        if (state == null) return;
        switch (state) {
            case SAVING:
                binding.saveText.setText(R.string.save_saving);
                binding.saveText.setTextColor(color(R.color.zc_text_muted));
                binding.retryButton.setVisibility(View.GONE);
                break;
            case SAVED:
                binding.saveText.setText(R.string.save_done);
                binding.saveText.setTextColor(color(R.color.zc_green));
                binding.retryButton.setVisibility(View.GONE);
                break;
            case FAILED:
                binding.saveText.setText(R.string.save_failed);
                binding.saveText.setTextColor(color(R.color.zc_red));
                binding.retryButton.setVisibility(View.VISIBLE);
                break;
        }
    }

    private int color(@ColorRes int res) {
        return ContextCompat.getColor(this, res);
    }

    private static List<String> orEmpty(ArrayList<String> list) {
        return list != null ? list : new ArrayList<>();
    }
}