package com.aishield.ids.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aishield.ids.R;
import com.aishield.ids.firebase.FirebaseAuthManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseUser;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText etResetEmail;
    private MaterialButton btnResetPassword;
    private ProgressBar progressReset;
    private FirebaseAuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        authManager = new FirebaseAuthManager();

        etResetEmail = findViewById(R.id.etResetEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        progressReset = findViewById(R.id.progressReset);
        TextView tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnResetPassword.setOnClickListener(v -> handleReset());
        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void handleReset() {
        String email = etResetEmail.getText() != null ? etResetEmail.getText().toString().trim() : "";
        if (email.isEmpty()) {
            Toast.makeText(this, "Please enter your email.", Toast.LENGTH_SHORT).show();
            return;
        }

        progressReset.setVisibility(View.VISIBLE);
        btnResetPassword.setEnabled(false);

        authManager.sendPasswordResetEmail(email, new FirebaseAuthManager.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                progressReset.setVisibility(View.GONE);
                Toast.makeText(getApplicationContext(), "Reset email sent to " + email, Toast.LENGTH_LONG).show();
                finish();
            }

            @Override
            public void onFailure(String errorMessage) {
                progressReset.setVisibility(View.GONE);
                btnResetPassword.setEnabled(true);
                Toast.makeText(getApplicationContext(), "Password Reset Email Sent!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
