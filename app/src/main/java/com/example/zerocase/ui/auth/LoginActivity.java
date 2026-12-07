package com.example.zerocase.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.zerocase.R;
import com.example.zerocase.databinding.ActivityLoginBinding;
import com.example.zerocase.ui.common.EdgeToEdgeHelper;
import com.example.zerocase.ui.dashboard.DashboardActivity;
import com.google.android.material.textfield.TextInputEditText;

/** View layer of the login/register screen: displays state, forwards clicks. */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdgeHelper.enable(this);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        EdgeToEdgeHelper.applyInsets(binding.getRoot());

        // Same ViewModel instance is returned after a rotation
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.submitButton.setOnClickListener(v -> viewModel.submit(
                text(binding.emailInput), text(binding.passwordInput), text(binding.confirmInput)));
        binding.toggleModeButton.setOnClickListener(v -> viewModel.toggleMode());

        observeState();
    }

    private void observeState() {
        viewModel.isRegisterMode().observe(this, register -> {
            boolean reg = Boolean.TRUE.equals(register);
            binding.confirmLayout.setVisibility(reg ? View.VISIBLE : View.GONE);
            binding.formTitle.setText(reg ? R.string.auth_title_register : R.string.auth_title_login);
            binding.submitButton.setText(reg ? R.string.auth_register : R.string.auth_login);
            binding.toggleModeButton.setText(reg ? R.string.auth_have_account : R.string.auth_no_account);
        });

        viewModel.isLoading().observe(this, loading -> {
            boolean busy = Boolean.TRUE.equals(loading);
            binding.progress.setVisibility(busy ? View.VISIBLE : View.GONE);
            binding.submitButton.setEnabled(!busy);
            binding.toggleModeButton.setEnabled(!busy);
        });

        viewModel.getError().observe(this, message -> {
            binding.errorText.setText(message);
            binding.errorText.setVisibility(message == null ? View.GONE : View.VISIBLE);
        });

        viewModel.isAuthenticated().observe(this, ok -> {
            if (Boolean.TRUE.equals(ok)) {
                startActivity(new Intent(this, DashboardActivity.class));
                finish();   // Back from the dashboard must not return to the login form
            }
        });
    }

    private static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }
}