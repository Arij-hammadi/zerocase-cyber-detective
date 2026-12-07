package com.example.zerocase.data.repository;

import android.util.Log;

import com.example.zerocase.data.model.CaseResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Reads/writes the signed-in user's results: users/{uid}/results/{caseId}. */
public class ResultRepository {

    private static final String TAG = "ResultRepository";
    private static volatile ResultRepository instance;

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private ResultRepository() { }

    public static ResultRepository getInstance() {
        if (instance == null) {
            synchronized (ResultRepository.class) {
                if (instance == null) instance = new ResultRepository();
            }
        }
        return instance;
    }

    /** users/{uid}/results for the CURRENT user only, or null if signed out. */
    private CollectionReference myResults() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return null;
        return db.collection("users").document(user.getUid()).collection("results");
    }

    /** Writes exactly the 5 fields allowed by firestore.rules. */
    public void saveResult(CaseResult result, RepoCallback<Void> callback) {
        CollectionReference col = myResults();
        if (col == null) {
            callback.onError("You are not signed in.");
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put("score", result.getScore());
        data.put("conclusionCorrect", result.isConclusionCorrect());
        data.put("flaggedIds", result.getFlaggedIds());
        data.put("timelineOrder", result.getTimelineOrder());
        data.put("submittedAt", FieldValue.serverTimestamp());

        col.document(result.getCaseId()).set(data)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(e -> {
                    Log.e(TAG, "saveResult failed", e);   // details in Logcat only
                    callback.onError("Could not save your result. Please try again.");
                });
    }

    /** All results of the current user, keyed by caseId. */
    public void loadResults(RepoCallback<Map<String, CaseResult>> callback) {
        CollectionReference col = myResults();
        if (col == null) {
            callback.onError("You are not signed in.");
            return;
        }
        col.get()
                .addOnSuccessListener(snapshot -> {
                    Map<String, CaseResult> results = new HashMap<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        results.put(doc.getId(), fromDocument(doc));
                    }
                    callback.onSuccess(results);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "loadResults failed", e);
                    callback.onError("Could not load your progress.");
                });
    }

    private static CaseResult fromDocument(DocumentSnapshot doc) {
        Long score = doc.getLong("score");
        Boolean correct = doc.getBoolean("conclusionCorrect");
        return new CaseResult(
                doc.getId(),
                score != null ? score.intValue() : 0,
                correct != null && correct,
                stringList(doc, "flaggedIds"),
                stringList(doc, "timelineOrder"));
    }

    @SuppressWarnings("unchecked")
    private static List<String> stringList(DocumentSnapshot doc, String field) {
        Object value = doc.get(field);
        return value instanceof List ? new ArrayList<>((List<String>) value) : new ArrayList<>();
    }
}