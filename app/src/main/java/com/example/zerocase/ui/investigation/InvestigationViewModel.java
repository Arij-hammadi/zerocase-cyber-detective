package com.example.zerocase.ui.investigation;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.Indicator;
import com.example.zerocase.data.model.TimelineEvent;
import com.example.zerocase.data.repository.CaseRepository;
import com.example.zerocase.data.repository.RepoCallback;
import com.example.zerocase.domain.ScoreReport;
import com.example.zerocase.domain.ScoringEngine;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Shared by the Activity and all tabs: case, flags, timeline order and the final verdict. */
public class InvestigationViewModel extends AndroidViewModel {

    private final CaseRepository caseRepository;

    private final MutableLiveData<CaseFile> caseFile = new MutableLiveData<>();
    private final MutableLiveData<Set<String>> flagged = new MutableLiveData<>(new HashSet<>());
    private final MutableLiveData<List<TimelineEvent>> timeline = new MutableLiveData<>();
    private final MutableLiveData<ScoreReport> result = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>(null);

    private String loadedCaseId;
    private boolean resultShown;

    public InvestigationViewModel(@NonNull Application application) {
        super(application);
        caseRepository = CaseRepository.getInstance(application);
    }

    public LiveData<CaseFile> getCase() { return caseFile; }
    public LiveData<Set<String>> getFlagged() { return flagged; }
    public LiveData<List<TimelineEvent>> getTimeline() { return timeline; }
    public LiveData<ScoreReport> getResult() { return result; }
    public LiveData<String> getError() { return error; }

    /** Loads the case once; later calls with the same id (e.g. after rotation) are ignored. */
    public void load(String caseId) {
        if (caseId.equals(loadedCaseId)) return;
        loadedCaseId = caseId;
        caseRepository.getCase(caseId, new RepoCallback<CaseFile>() {
            @Override
            public void onSuccess(CaseFile data) {
                // Shuffled ONCE per investigation: survives rotation and tab changes
                timeline.setValue(TimelineOrder.shuffledDifferent(data.getTimeline(), new Random()));
                caseFile.setValue(data);
            }

            @Override
            public void onError(String message) {
                error.setValue(message);
            }
        });
    }

    // ---------- Flags ----------

    public boolean isFlagged(String indicatorId) {
        Set<String> current = flagged.getValue();
        return current != null && current.contains(indicatorId);
    }

    /** Publishes a NEW set. Ignored once the verdict has been issued (answers are final). */
    public void setFlagged(String indicatorId, boolean on) {
        if (isSubmitted()) return;
        Set<String> copy = new HashSet<>();
        if (flagged.getValue() != null) copy.addAll(flagged.getValue());
        boolean changed = on ? copy.add(indicatorId) : copy.remove(indicatorId);
        if (changed) flagged.setValue(copy);
    }

    /** Number of flagged indicators on one evidence / log / message. */
    public int countFlagsFor(String targetId) {
        CaseFile c = caseFile.getValue();
        if (c == null) return 0;
        int count = 0;
        for (Indicator i : c.getIndicatorsFor(targetId)) {
            if (isFlagged(i.getId())) count++;
        }
        return count;
    }

    public List<String> getFlaggedIds() {
        Set<String> current = flagged.getValue();
        return current == null ? new ArrayList<>() : new ArrayList<>(current);
    }

    // ---------- Timeline ----------

    /** Called once per drop. Ignored once the verdict has been issued. */
    public void setTimelineOrder(List<TimelineEvent> order) {
        if (isSubmitted()) return;
        timeline.setValue(new ArrayList<>(order));
    }

    public List<String> getTimelineOrderIds() {
        List<String> ids = new ArrayList<>();
        List<TimelineEvent> current = timeline.getValue();
        if (current != null) {
            for (TimelineEvent e : current) ids.add(e.getId());
        }
        return ids;
    }

    // ---------- Verdict ----------

    public boolean isSubmitted() {
        return result.getValue() != null;
    }

    /** Scores the investigation ONCE. Later calls are ignored. */
    public void submitVerdict(String conclusionId) {
        CaseFile c = caseFile.getValue();
        if (c == null || isSubmitted()) return;
        result.setValue(ScoringEngine.score(c, getFlaggedIds(), getTimelineOrderIds(), conclusionId));
    }

    /**
     * One-shot event: true only the first time it is called for the result.
     * Prevents the result from popping up again after every rotation.
     */
    public boolean markResultShown() {
        if (resultShown) return false;
        resultShown = true;
        return true;
    }
}