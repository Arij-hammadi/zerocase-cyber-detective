package com.example.zerocase.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.zerocase.R;
import com.example.zerocase.data.repository.AuthRepository;
import com.example.zerocase.databinding.ActivityDashboardBinding;
import com.example.zerocase.ui.auth.LoginActivity;
import com.example.zerocase.ui.common.EdgeToEdgeHelper;

/** PLACEHOLDER (Step 6): replaced by the real case-files dashboard in Step 7. */
public class DashboardActivity extends AppCompatActivity {

    private final AuthRepository auth = AuthRepository.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Defense in depth: never show the dashboard without a session
        if (!auth.isLoggedIn()) {
            goToLogin();
            return;
        }

        EdgeToEdgeHelper.enable(this);
        ActivityDashboardBinding binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        EdgeToEdgeHelper.applyInsets(binding.getRoot());

        binding.signedInText.setText(getString(R.string.dashboard_signed_in_as, auth.getCurrentEmail()));
        binding.logoutButton.setOnClickListener(v -> {
            auth.signOut();
            goToLogin();
        });
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        // Clear the whole back stack: no screen of the old session stays reachable
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}