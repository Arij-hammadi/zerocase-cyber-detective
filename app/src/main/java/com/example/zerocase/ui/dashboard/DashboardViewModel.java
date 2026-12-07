package com.example.zerocase.ui.dashboard;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.CaseResult;
import com.example.zerocase.data.repository.AuthRepository;
import com.example.zerocase.data.repository.CaseRepository;
import com.example.zerocase.data.repository.RepoCallback;
import com.example.zerocase.data.repository.ResultRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Combines cases (assets) + results (Firestore) into dashboard cards and stats. */
public class DashboardViewModel extends AndroidViewModel {

    private final CaseRepository caseRepository;
    private final ResultRepository resultRepository = ResultRepository.getInstance();
    private final AuthRepository authRepository = AuthRepository.getInstance();

    private final MutableLiveData<List<CaseCardItem>> items = new MutableLiveData<>();
    private final MutableLiveData<DashboardStats> stats = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        caseRepository = CaseRepository.getInstance(application);
    }

    public LiveData<List<CaseCardItem>> getItems() { return items; }
    public LiveData<DashboardStats> getStats() { return stats; }
    public LiveData<Boolean> isLoading() { return loading; }
    public LiveData<String> getError() { return error; }

    public String getEmail() { return authRepository.getCurrentEmail(); }

    public void logout() { authRepository.signOut(); }

    /** Called on every onResume(): picks up results saved in another screen. */
    public void refresh() {
        loading.setValue(true);
        caseRepository.loadAllCases(new RepoCallback<List<CaseFile>>() {
            @Override
            public void onSuccess(List<CaseFile> cases) {
                loadResultsFor(cases);
            }

            @Override
            public void onError(String message) {
                loading.setValue(false);
                error.setValue(message);
            }
        });
    }

    private void loadResultsFor(List<CaseFile> cases) {
        resultRepository.loadResults(new RepoCallback<Map<String, CaseResult>>() {
            @Override
            public void onSuccess(Map<String, CaseResult> results) {
                error.setValue(null);
                publish(cases, results);
            }

            @Override
            public void onError(String message) {
                // Cases still work offline: show them without progress
                error.setValue(message);
                publish(cases, Collections.emptyMap());
            }
        });
    }

    private void publish(List<CaseFile> cases, Map<String, CaseResult> results) {
        List<CaseCardItem> list = new ArrayList<>();
        for (CaseFile c : cases) {
            list.add(new CaseCardItem(c, results.get(c.getId())));
        }
        items.setValue(list);
        stats.setValue(DashboardStats.from(cases, results));
        loading.setValue(false);
    }
}