package com.aishield.ids.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aishield.ids.R;
import com.aishield.ids.models.UserProfile;
import com.aishield.ids.repository.UserRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private CheckBox cbRememberMe;
    private MaterialButton btnLogin;
    private ProgressBar progressLogin;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userRepository = UserRepository.getInstance(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        btnLogin = findViewById(R.id.btnLogin);
        progressLogin = findViewById(R.id.progressLogin);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        TextView tvRegisterLink = findViewById(R.id.tvRegisterLink);

        // Pre-fill demo admin credentials
        if (etEmail != null) etEmail.setText("admin@aishield.io");
        if (etPassword != null) etPassword.setText("CyberAdmin@2026");

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> handleLogin());
        }

        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(v ->
                    startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class)));
        }

        if (tvRegisterLink != null) {
            tvRegisterLink.setOnClickListener(v ->
                    startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
        }
    }

    private void handleLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (email.isEmpty()) {
            etEmail.setError("Email cannot be empty");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password cannot be empty");
            return;
        }

        if (progressLogin != null) progressLogin.setVisibility(View.VISIBLE);
        if (btnLogin != null) btnLogin.setEnabled(false);

        userRepository.login(email, password, new UserRepository.UserCallback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile profile) {
                if (progressLogin != null) progressLogin.setVisibility(View.GONE);
                Toast.makeText(getApplicationContext(), "Welcome back, " + profile.getName() + "!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                if (progressLogin != null) progressLogin.setVisibility(View.GONE);
                if (btnLogin != null) btnLogin.setEnabled(true);
                Toast.makeText(getApplicationContext(), "Authentication: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}
