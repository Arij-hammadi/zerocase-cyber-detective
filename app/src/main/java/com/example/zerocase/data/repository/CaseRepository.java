package com.example.zerocase.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.zerocase.data.model.CaseFile;
import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Single source of truth for investigation cases (read from assets/cases/*.json). */
public class CaseRepository {

    private static final String CASES_DIR = "cases";
    private static volatile CaseRepository instance;

    private final Context appContext;
    private final Gson gson = new Gson();
    // One background thread: file I/O off the UI thread, and safe access to the cache
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Map<String, CaseFile> cache = new LinkedHashMap<>();

    private CaseRepository(Context context) {
        // Application context: never keep an Activity (memory leak)
        this.appContext = context.getApplicationContext();
    }

    public static CaseRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (CaseRepository.class) {
                if (instance == null) instance = new CaseRepository(context);
            }
        }
        return instance;
    }

    /** All cases, in file order (case_001, case_002, ...). */
    public void loadAllCases(RepoCallback<List<CaseFile>> callback) {
        executor.execute(() -> {
            try {
                ensureLoaded();
                List<CaseFile> result = new ArrayList<>(cache.values());
                mainHandler.post(() -> callback.onSuccess(result));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Could not load cases."));
            }
        });
    }

    /** One case by id, e.g. "case_002". */
    public void getCase(String caseId, RepoCallback<CaseFile> callback) {
        executor.execute(() -> {
            try {
                ensureLoaded();
                CaseFile found = cache.get(caseId);
                if (found != null) {
                    mainHandler.post(() -> callback.onSuccess(found));
                } else {
                    mainHandler.post(() -> callback.onError("Unknown case: " + caseId));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Could not load case."));
            }
        });
    }

    /** Parses every JSON file once; later calls use the cache. Runs on the executor thread. */
    private void ensureLoaded() throws IOException {
        if (!cache.isEmpty()) return;
        String[] files = appContext.getAssets().list(CASES_DIR);
        if (files == null) return;
        Arrays.sort(files);
        for (String name : files) {
            if (!name.endsWith(".json")) continue;
            try (Reader reader = new InputStreamReader(
                    appContext.getAssets().open(CASES_DIR + "/" + name), StandardCharsets.UTF_8)) {
                CaseFile c = gson.fromJson(reader, CaseFile.class);
                if (c != null && c.getId() != null) cache.put(c.getId(), c);
            }
        }
    }
}