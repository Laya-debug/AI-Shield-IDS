package com.aishield.ids.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aishield.ids.R;
import com.aishield.ids.models.UserProfile;
import com.aishield.ids.repository.UserRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etMobile, etRegEmail, etRegPassword;
    private MaterialButton btnRegister;
    private ProgressBar progressRegister;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        userRepository = UserRepository.getInstance(this);

        etFullName = findViewById(R.id.etFullName);
        etMobile = findViewById(R.id.etMobile);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        btnRegister = findViewById(R.id.btnRegister);
        progressRegister = findViewById(R.id.progressRegister);
        TextView tvLoginLink = findViewById(R.id.tvLoginLink);

        if (btnRegister != null) {
            btnRegister.setOnClickListener(v -> handleRegistration());
        }
        if (tvLoginLink != null) {
            tvLoginLink.setOnClickListener(v -> finish());
        }
    }

    private void handleRegistration() {
        String name = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
        String mobile = etMobile.getText() != null ? etMobile.getText().toString().trim() : "";
        String email = etRegEmail.getText() != null ? etRegEmail.getText().toString().trim() : "";
        String password = etRegPassword.getText() != null ? etRegPassword.getText().toString().trim() : "";

        if (name.isEmpty()) {
            etFullName.setError("Full Name is required");
            return;
        }
        if (email.isEmpty()) {
            etRegEmail.setError("Email is required");
            return;
        }
        if (password.isEmpty() || password.length() < 6) {
            etRegPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (progressRegister != null) progressRegister.setVisibility(View.VISIBLE);
        if (btnRegister != null) btnRegister.setEnabled(false);

        userRepository.register(name, email, mobile, password, new UserRepository.UserCallback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile profile) {
                if (progressRegister != null) progressRegister.setVisibility(View.GONE);
                Toast.makeText(getApplicationContext(), "Account Created Successfully!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                finishAffinity();
            }

            @Override
            public void onError(String errorMessage) {
                if (progressRegister != null) progressRegister.setVisibility(View.GONE);
                if (btnRegister != null) btnRegister.setEnabled(true);
                Toast.makeText(getApplicationContext(), "Registration Error: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}
