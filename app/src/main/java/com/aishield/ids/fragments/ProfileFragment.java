package com.aishield.ids.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.aishield.ids.R;
import com.aishield.ids.activities.LoginActivity;
import com.aishield.ids.models.UserProfile;
import com.aishield.ids.repository.UserRepository;
import com.aishield.ids.service.IDSForegroundService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileFragment extends Fragment {

    private TextView tvAdminName, tvAdminRole, tvAdminEmail, tvAdminMobile;
    private MaterialSwitch switchNotifications, switchDarkMode;
    private UserProfile currentProfile;
    private UserRepository userRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        userRepository = UserRepository.getInstance(requireContext());
        currentProfile = userRepository.getCachedProfile();

        tvAdminName = view.findViewById(R.id.tvAdminName);
        tvAdminRole = view.findViewById(R.id.tvAdminRole);
        tvAdminEmail = view.findViewById(R.id.tvAdminEmail);
        tvAdminMobile = view.findViewById(R.id.tvAdminMobile);

        switchNotifications = view.findViewById(R.id.switchNotifications);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);

        RelativeLayout rowEditProfile = view.findViewById(R.id.rowEditProfile);
        RelativeLayout rowChangePassword = view.findViewById(R.id.rowChangePassword);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);

        updateProfileUi();

        if (rowEditProfile != null) rowEditProfile.setOnClickListener(v -> showEditProfileDialog());
        if (rowChangePassword != null) rowChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        if (switchNotifications != null) {
            switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
                Toast.makeText(getContext(), isChecked ? "Threat Alerts Enabled" : "Alerts Muted", Toast.LENGTH_SHORT).show();
            });
        }

        if (switchDarkMode != null) {
            switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                Toast.makeText(getContext(), "Dark Cybersecurity Theme Active", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> showLogoutConfirmationDialog());
        }

        return view;
    }

    private void updateProfileUi() {
        if (tvAdminName != null && currentProfile != null) {
            tvAdminName.setText(currentProfile.getName());
            tvAdminRole.setText(currentProfile.getRole());
            tvAdminEmail.setText(currentProfile.getEmail());
            tvAdminMobile.setText(currentProfile.getMobileNumber());
        }
    }

    private void showEditProfileDialog() {
        if (getContext() == null) return;
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_edit_profile, null);

        TextInputEditText etEditName = dialogView.findViewById(R.id.etEditName);
        TextInputEditText etEditMobile = dialogView.findViewById(R.id.etEditMobile);
        MaterialButton btnCancelEdit = dialogView.findViewById(R.id.btnCancelEdit);
        MaterialButton btnSaveProfile = dialogView.findViewById(R.id.btnSaveProfile);

        if (currentProfile != null) {
            etEditName.setText(currentProfile.getName());
            etEditMobile.setText(currentProfile.getMobileNumber());
        }

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(getContext())
                .setView(dialogView)
                .create();

        btnCancelEdit.setOnClickListener(v -> dialog.dismiss());
        btnSaveProfile.setOnClickListener(v -> {
            String newName = etEditName.getText() != null ? etEditName.getText().toString().trim() : "";
            String newMobile = etEditMobile.getText() != null ? etEditMobile.getText().toString().trim() : "";

            userRepository.updateProfile(newName, newMobile, new UserRepository.UserCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean data) {
                    currentProfile = userRepository.getCachedProfile();
                    updateProfileUi();
                    dialog.dismiss();
                    Toast.makeText(getContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void showChangePasswordDialog() {
        if (getContext() == null || currentProfile == null) return;
        new MaterialAlertDialogBuilder(getContext())
                .setTitle("Change Password")
                .setMessage("A password reset email link will be sent to " + currentProfile.getEmail())
                .setPositiveButton("SEND RESET EMAIL", (dialog, which) -> {
                    Toast.makeText(getContext(), "Password reset instructions sent to " + currentProfile.getEmail(), Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void showLogoutConfirmationDialog() {
        if (getContext() == null) return;
        new MaterialAlertDialogBuilder(getContext())
                .setTitle("Logout?")
                .setMessage("Are you sure you want to log out of AI Shield IDS?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    // Stop foreground monitoring service
                    Intent stopIntent = new Intent(getContext(), IDSForegroundService.class);
                    stopIntent.setAction(IDSForegroundService.ACTION_STOP_PROTECTION);
                    getContext().startService(stopIntent);

                    userRepository.logout();
                    Toast.makeText(getContext(), "Logged out securely.", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
