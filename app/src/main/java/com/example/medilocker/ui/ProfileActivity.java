package com.example.medilocker.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.example.medilocker.R;
import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.data.remote.api.AuthApi;
import com.example.medilocker.databinding.ActivityProfileBinding;
import com.example.medilocker.databinding.DialogChangePasswordBinding;
import com.example.medilocker.databinding.DialogEditProfileBinding;
import com.example.medilocker.ui.auth.AuthViewModel;

import java.io.InputStream;
import java.util.Calendar;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okio.BufferedSink;
import okio.Okio;
import okio.Source;

public class ProfileActivity extends BaseActivity {

    private ActivityProfileBinding binding;
    private AuthViewModel viewModel;
    private AuthApi.UserProfile currentUserProfile;

    private final ActivityResultLauncher<String> photoPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    uploadPhoto(uri);
                }
            }
    );

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        Repository repository = new Repository(this);
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        setupObservers();
        setupListeners();

        viewModel.fetchProfile();
    }

    private void setupObservers() {
        viewModel.getUserProfile().observe(this, profile -> {
            if (profile != null) {
                currentUserProfile = profile;
                displayProfile(profile);
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getSuccessMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getChangePasswordSuccess().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                // Password changed successfully
            }
        });

        viewModel.getProfilePhotoUrl().observe(this, url -> {
            if (url != null) {
                viewModel.fetchProfile();
            }
        });
    }

    private void setupListeners() {
        binding.btnEditProfile.setOnClickListener(v -> {
            if (currentUserProfile != null) {
                showEditProfileDialog();
            }
        });

        binding.btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        binding.btnChangePhoto.setOnClickListener(v -> {
            photoPickerLauncher.launch("image/*");
        });
    }

    private void displayProfile(AuthApi.UserProfile profile) {
        String fullName = profile.getName();
        binding.textName.setText(fullName);
        binding.textRole.setText(profile.role);
        binding.textEmail.setText(profile.email);
        binding.textPhone.setText(profile.phone != null ? profile.phone : "Not provided");
        binding.textDOB.setText(profile.dateOfBirth != null ? profile.dateOfBirth : "Not provided");
        binding.textGender.setText(profile.gender != null ? profile.gender : "Not provided");

        if ("patient".equals(profile.role)) {
            binding.labelBloodGroup.setVisibility(View.VISIBLE);
            binding.textBloodGroup.setVisibility(View.VISIBLE);
            binding.labelAllergies.setVisibility(View.VISIBLE);
            binding.textAllergies.setVisibility(View.VISIBLE);
            binding.labelEmergencyContact.setVisibility(View.VISIBLE);
            binding.textEmergencyContact.setVisibility(View.VISIBLE);

            binding.textBloodGroup.setText(profile.bloodGroup != null ? profile.bloodGroup : "Not provided");
            binding.textAllergies.setText(profile.allergies != null ? profile.allergies : "None");
            binding.textEmergencyContact.setText(profile.emergencyContact != null ? profile.emergencyContact : "Not provided");
        } else {
            binding.labelBloodGroup.setVisibility(View.GONE);
            binding.textBloodGroup.setVisibility(View.GONE);
            binding.labelAllergies.setVisibility(View.GONE);
            binding.textAllergies.setVisibility(View.GONE);
            binding.labelEmergencyContact.setVisibility(View.GONE);
            binding.textEmergencyContact.setVisibility(View.GONE);
        }

        if (fullName != null && !fullName.isEmpty()) {
            String initials = "";
            String[] parts = fullName.split(" ");
            if (parts.length > 0) {
                initials += parts[0].substring(0, 1).toUpperCase();
                if (parts.length > 1) {
                    initials += parts[parts.length - 1].substring(0, 1).toUpperCase();
                }
            }
            binding.textInitials.setText(initials);
        }

        if (profile.profilePhotoUrl != null && !profile.profilePhotoUrl.isEmpty()) {
            binding.imageProfile.setVisibility(View.VISIBLE);
            binding.textInitials.setVisibility(View.GONE);
            
            String token = SharedPrefManager.getInstance(this).getAuthToken();
            GlideUrl glideUrl = new GlideUrl(profile.profilePhotoUrl, new LazyHeaders.Builder()
                    .addHeader("Authorization", "Bearer " + token)
                    .build());
            
            Glide.with(this)
                    .load(glideUrl)
                    .placeholder(R.drawable.ic_nav_profile)
                    .circleCrop()
                    .into(binding.imageProfile);
        } else {
            binding.imageProfile.setVisibility(View.GONE);
            binding.textInitials.setVisibility(View.VISIBLE);
        }
    }

    private void uploadPhoto(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return;

            RequestBody requestBody = new RequestBody() {
                @Override
                public MediaType contentType() {
                    String type = getContentResolver().getType(uri);
                    return MediaType.parse(type != null ? type : "image/*");
                }

                @Override
                public void writeTo(BufferedSink sink) throws java.io.IOException {
                    try (Source source = Okio.source(getContentResolver().openInputStream(uri))) {
                        sink.writeAll(source);
                    }
                }
            };

            MultipartBody.Part body = MultipartBody.Part.createFormData("photo", "profile.jpg", requestBody);
            viewModel.uploadProfilePhoto(body);
        } catch (Exception e) {
            Toast.makeText(this, "Failed to upload photo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showEditProfileDialog() {
        DialogEditProfileBinding dialogBinding = DialogEditProfileBinding.inflate(LayoutInflater.from(this));
        
        // Populate current data
        dialogBinding.editName.setText(currentUserProfile.name);
        dialogBinding.editPhone.setText(currentUserProfile.phone);
        dialogBinding.editDOB.setText(currentUserProfile.dateOfBirth);

        if ("patient".equals(currentUserProfile.role)) {
            dialogBinding.layoutEmergencyInfo.setVisibility(View.VISIBLE);
            dialogBinding.editAllergies.setText(currentUserProfile.allergies);
            dialogBinding.editEmergencyContact.setText(currentUserProfile.emergencyContact);
            
            String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, bloodGroups);
            dialogBinding.spinnerBloodGroup.setAdapter(adapter);
            if (currentUserProfile.bloodGroup != null) {
                dialogBinding.spinnerBloodGroup.setText(currentUserProfile.bloodGroup, false);
            }
        }

        dialogBinding.editDOB.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            // Try to parse existing DOB if available
            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                String date = String.format("%d-%02d-%02d", year, month + 1, dayOfMonth);
                dialogBinding.editDOB.setText(date);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.Theme_MediLocker_Dialog)
                .setTitle("Edit Profile")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = dialogBinding.editName.getText().toString().trim();
                String phone = dialogBinding.editPhone.getText().toString().trim();
                String dob = dialogBinding.editDOB.getText().toString().trim();

                if (name.isEmpty()) {
                    dialogBinding.editName.setError("Name is required");
                    return;
                }

                AuthApi.UserProfile updatedProfile = new AuthApi.UserProfile();
                updatedProfile.id = currentUserProfile.id;
                updatedProfile.name = name;
                updatedProfile.phone = phone;
                updatedProfile.dateOfBirth = dob;
                updatedProfile.email = currentUserProfile.email;
                updatedProfile.role = currentUserProfile.role;

                if ("patient".equals(currentUserProfile.role)) {
                    updatedProfile.bloodGroup = dialogBinding.spinnerBloodGroup.getText().toString();
                    updatedProfile.allergies = dialogBinding.editAllergies.getText().toString();
                    updatedProfile.emergencyContact = dialogBinding.editEmergencyContact.getText().toString();
                }

                viewModel.updateProfile(updatedProfile);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void showChangePasswordDialog() {
        DialogChangePasswordBinding dialogBinding = DialogChangePasswordBinding.inflate(LayoutInflater.from(this));
        AlertDialog dialog = new AlertDialog.Builder(this, R.style.Theme_MediLocker_Dialog)
                .setTitle("Change Password")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Change", null)
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String current = dialogBinding.editCurrentPassword.getText().toString();
                String newPass = dialogBinding.editNewPassword.getText().toString();
                String confirm = dialogBinding.editConfirmPassword.getText().toString();

                if (current.isEmpty() || newPass.isEmpty()) {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!newPass.equals(confirm)) {
                    dialogBinding.editConfirmPassword.setError("Passwords do not match");
                    return;
                }

                viewModel.changePassword(current, newPass);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}