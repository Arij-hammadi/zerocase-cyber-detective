package com.example.zerocase.ui.common;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.zerocase.R;

/** Display helpers shared by every screen that shows a case. */
public final class CaseUi {

    private CaseUi() { }

    /** "case_001" -> "Case #001" (the Label style shows it in capitals). */
    public static String caseNumber(String caseId) {
        int i = caseId.lastIndexOf('_');
        return "Case #" + (i >= 0 ? caseId.substring(i + 1) : caseId);
    }

    /** Beginner = green, Intermediate = amber, Advanced = red. */
    public static int difficultyColor(Context context, String difficulty) {
        String d = difficulty == null ? "" : difficulty.toUpperCase();
        int color;
        switch (d) {
            case "BEGINNER":     color = R.color.zc_green; break;
            case "INTERMEDIATE": color = R.color.zc_amber; break;
            case "ADVANCED":     color = R.color.zc_red;   break;
            default:             color = R.color.zc_cyan;  break;
        }
        return ContextCompat.getColor(context, color);
    }

    /** Log severity: OK = green, INFO = cyan, WARN = amber, FAIL = red. */
    public static int statusColor(Context context, String status) {
        String s = status == null ? "" : status.toUpperCase();
        int color;
        switch (s) {
            case "OK":   color = R.color.zc_green; break;
            case "WARN": color = R.color.zc_amber; break;
            case "FAIL": color = R.color.zc_red;   break;
            default:     color = R.color.zc_cyan;  break;
        }
        return ContextCompat.getColor(context, color);
    }

    /** Colors a chip (ZeroCase.Chip style): text + outline in the same color. */
    public static void tintChip(TextView chip, int color) {
        chip.setTextColor(color);
        chip.setBackgroundTintList(ColorStateList.valueOf(color));
    }
}