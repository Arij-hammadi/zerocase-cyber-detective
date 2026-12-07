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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Shared by the Activity and all tabs: the case, the flags and the user's timeline order. */
public class InvestigationViewModel extends AndroidViewModel {

    private final CaseRepository caseRepository;

    private final MutableLiveData<CaseFile> caseFile = new MutableLiveData<>();
    private final MutableLiveData<Set<String>> flagged = new MutableLiveData<>(new HashSet<>());
    private final MutableLiveData<List<TimelineEvent>> timeline = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>(null);

    private String loadedCaseId;

    public InvestigationViewModel(@NonNull Application application) {
        super(application);
        caseRepository = CaseRepository.getInstance(application);
    }

    public LiveData<CaseFile> getCase() { return caseFile; }
    public LiveData<Set<String>> getFlagged() { return flagged; }
    public LiveData<List<TimelineEvent>> getTimeline() { return timeline; }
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

    /** Publishes a NEW set (never mutates the one observers already hold). */
    public void setFlagged(String indicatorId, boolean on) {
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

    /** Copy of the flagged ids, used by the scoring engine (Step 11). */
    public List<String> getFlaggedIds() {
        Set<String> current = flagged.getValue();
        return current == null ? new ArrayList<>() : new ArrayList<>(current);
    }

    // ---------- Timeline ----------

    /** Called once per drop (not on every intermediate move). Stores a copy. */
    public void setTimelineOrder(List<TimelineEvent> order) {
        timeline.setValue(new ArrayList<>(order));
    }

    /** The user's order as ids, used by the scoring engine (Step 11). */
    public List<String> getTimelineOrderIds() {
        List<String> ids = new ArrayList<>();
        List<TimelineEvent> current = timeline.getValue();
        if (current != null) {
            for (TimelineEvent e : current) ids.add(e.getId());
        }
        return ids;
    }
}