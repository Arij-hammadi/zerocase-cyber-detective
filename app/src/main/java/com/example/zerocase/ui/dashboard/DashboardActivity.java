package com.example.zerocase.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.zerocase.R;
import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.repository.AuthRepository;
import com.example.zerocase.databinding.ActivityDashboardBinding;
import com.example.zerocase.ui.auth.LoginActivity;
import com.example.zerocase.ui.common.EdgeToEdgeHelper;

/** Case files: stats header + list of investigations. */
public class DashboardActivity extends AppCompatActivity {

    private ActivityDashboardBinding binding;
    private DashboardViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Defense in depth: never show the dashboard without a session
        if (!AuthRepository.getInstance().isLoggedIn()) {
            goToLogin();
            return;
        }

        EdgeToEdgeHelper.enable(this);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        EdgeToEdgeHelper.applyInsets(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        CaseAdapter adapter = new CaseAdapter(this::openCase);
        binding.caseList.setLayoutManager(new LinearLayoutManager(this));
        binding.caseList.setAdapter(adapter);

        binding.signedInText.setText(getString(R.string.dashboard_signed_in_as, viewModel.getEmail()));
        binding.logoutButton.setOnClickListener(v -> {
            viewModel.logout();
            goToLogin();
        });

        viewModel.getItems().observe(this, adapter::submitList);
        viewModel.getStats().observe(this, this::showStats);
        viewModel.isLoading().observe(this, loading ->
                binding.progress.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        viewModel.getError().observe(this, message -> {
            binding.errorText.setText(message);
            binding.errorText.setVisibility(message == null ? View.GONE : View.VISIBLE);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) viewModel.refresh();   // picks up newly saved results
    }

    private void showStats(DashboardStats s) {
        binding.statSolved.setText(getString(R.string.solved_format, s.getSolved(), s.getTotal()));
        binding.statScore.setText(String.valueOf(s.getTotalScore()));
        int rank;
        switch (s.getRank()) {
            case DETECTIVE: rank = R.string.rank_detective; break;
            case ANALYST:   rank = R.string.rank_analyst;   break;
            default:        rank = R.string.rank_rookie;    break;
        }
        binding.statRank.setText(rank);
    }

    /** Step 8 replaces this Toast with the investigation screen. */
    private void openCase(CaseFile caseFile) {
        Toast.makeText(this, getString(R.string.case_open_soon, caseFile.getTitle()),
                Toast.LENGTH_SHORT).show();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}