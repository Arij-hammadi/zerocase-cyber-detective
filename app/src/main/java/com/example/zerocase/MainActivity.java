package com.example.zerocase;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.zerocase.data.repository.AuthRepository;
import com.example.zerocase.ui.auth.LoginActivity;
import com.example.zerocase.ui.dashboard.DashboardActivity;

/** Entry point (launcher). Routes to the dashboard or the login screen. No UI of its own. */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Class<?> target = AuthRepository.getInstance().isLoggedIn()
                ? DashboardActivity.class
                : LoginActivity.class;
        startActivity(new Intent(this, target));
        finish();
    }
}