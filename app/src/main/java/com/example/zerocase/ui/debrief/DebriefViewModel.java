package com.example.zerocase.ui.debrief;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.CaseResult;
import com.example.zerocase.data.repository.CaseRepository;
import com.example.zerocase.data.repository.RepoCallback;
import com.example.zerocase.data.repository.ResultRepository;
import com.example.zerocase.domain.ScoreReport;
import com.example.zerocase.domain.ScoringEngine;

import java.util.List;

/** Recomputes the score from the raw answers, then saves the result to Firestore ONCE. */
public class DebriefViewModel extends AndroidViewModel {

    public enum SaveState { SAVING, SAVED, FAILED }

    private final CaseRepository caseRepository;
    private final ResultRepository resultRepository = ResultRepository.getInstance();

    private final MutableLiveData<CaseFile> caseFile = new MutableLiveData<>();
    private final MutableLiveData<ScoreReport> report = new MutableLiveData<>();
    private final MutableLiveData<SaveState> saveState = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>(null);

    private boolean started;          // rotation must not trigger a second save
    private CaseResult pendingResult; // kept for "Retry"

    public DebriefViewModel(@NonNull Application application) {
        super(application);
        caseRepository = CaseRepository.getInstance(application);
    }

    public LiveData<CaseFile> getCase() { return caseFile; }
    public LiveData<ScoreReport> getReport() { return report; }
    public LiveData<SaveState> getSaveState() { return saveState; }
    public LiveData<String> getError() { return error; }

    public void start(String caseId, List<String> flaggedIds, List<String> timelineOrder,
                      String conclusionId) {
        if (started) return;
        started = true;
        caseRepository.getCase(caseId, new RepoCallback<CaseFile>() {
            @Override
            public void onSuccess(CaseFile c) {
                // Pure function: same answers -> exactly the same report as the verdict screen
                ScoreReport r = ScoringEngine.score(c, flaggedIds, timelineOrder, conclusionId);
                caseFile.setValue(c);
                report.setValue(r);
                pendingResult = new CaseResult(caseId, r.getTotal(), r.isConclusionCorrect(),
                        flaggedIds, timelineOrder);
                save();
            }

            @Override
            public void onError(String message) {
                error.setValue(message);
            }
        });
    }

    public void retrySave() {
        if (pendingResult != null && saveState.getValue() == SaveState.FAILED) save();
    }

    private void save() {
        saveState.setValue(SaveState.SAVING);
        resultRepository.saveResult(pendingResult, new RepoCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                saveState.setValue(SaveState.SAVED);
            }

            @Override
            public void onError(String message) {
                saveState.setValue(SaveState.FAILED);
            }
        });
    }
}