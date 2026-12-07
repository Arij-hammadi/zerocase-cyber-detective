package com.example.zerocase;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.repository.AuthRepository;
import com.example.zerocase.data.repository.CaseRepository;
import com.example.zerocase.data.repository.RepoCallback;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "ZC_SMOKE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        runSmokeTest();   // TEMPORARY (Step 5) - removed in Step 6
    }

    private void runSmokeTest() {
        CaseRepository.getInstance(this).loadAllCases(new RepoCallback<List<CaseFile>>() {
            @Override
            public void onSuccess(List<CaseFile> cases) {
                Log.d(TAG, "Loaded " + cases.size() + " cases");
                for (CaseFile c : cases) {
                    Log.d(TAG, " - " + c.getId() + " | " + c.getTitle()
                            + " | " + c.getIndicators().size() + " indicators"
                            + " | correct verdict: " + c.getCorrectConclusion().getLabel());
                }
            }

            @Override
            public void onError(String message) {
                Log.e(TAG, message);
            }
        });
        Log.d(TAG, "Signed in: " + AuthRepository.getInstance().isLoggedIn());
    }
}