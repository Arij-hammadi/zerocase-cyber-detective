package com.example.zerocase.ui.dashboard;

import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.CaseResult;

/** One dashboard card: a case + the user's result (null if not solved yet). */
public final class CaseCardItem {

    private final CaseFile caseFile;
    private final CaseResult result;

    public CaseCardItem(CaseFile caseFile, CaseResult result) {
        this.caseFile = caseFile;
        this.result = result;
    }

    public CaseFile getCaseFile() { return caseFile; }
    public boolean isSolved() { return result != null; }
    public int getScore() { return result != null ? result.getScore() : -1; }
}