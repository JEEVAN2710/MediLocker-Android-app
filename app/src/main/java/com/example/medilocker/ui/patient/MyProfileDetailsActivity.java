package com.example.medilocker.ui.patient;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.databinding.ActivityMyProfileDetailsBinding;
import com.example.medilocker.ui.BaseActivity;

public class MyProfileDetailsActivity extends BaseActivity {

    private ActivityMyProfileDetailsBinding binding;
    private SharedPrefManager sharedPrefManager;
    private String currentUserId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyProfileDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        sharedPrefManager = SharedPrefManager.getInstance(this);
        currentUserId = sharedPrefManager.getUserId();

        String role = sharedPrefManager.getUserRole();
        android.util.Log.d("MyProfileDetails", "User role: " + role);

        String patientIdFromIntent = getIntent().getStringExtra("patient_id");
        if (patientIdFromIntent != null && !patientIdFromIntent.equals(currentUserId)) {
            Toast.makeText(this, "You can only edit your own profile details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        setupBloodGroupDropdown();
        setupGenderDropdown();
        loadExistingData();
        setupClickListeners();
    }

    private void setupBloodGroupDropdown() {
        String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, bloodGroups);
        binding.spinnerBloodGroup.setAdapter(adapter);
    }

    private void setupGenderDropdown() {
        String[] genders = {"Male", "Female", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, genders);
        binding.spinnerGender.setAdapter(adapter);
    }

    private void loadExistingData() {
        String name = sharedPrefManager.getEmergencyName();
        if (name == null || name.isEmpty()) {
            name = sharedPrefManager.getUserName();
        }
        binding.editName.setText(name);

        int age = sharedPrefManager.getEmergencyAge();
        if (age > 0) {
            binding.editAge.setText(String.valueOf(age));
        }

        String gender = sharedPrefManager.getEmergencyGender();
        if (gender != null && !gender.isEmpty()) {
            binding.spinnerGender.setText(gender, false);
        }

        String bloodGroup = sharedPrefManager.getEmergencyBloodGroup();
        if (bloodGroup != null && !bloodGroup.isEmpty()) {
            binding.spinnerBloodGroup.setText(bloodGroup, false);
        }

        String email = sharedPrefManager.getEmergencyEmail();
        if (email == null || email.isEmpty()) {
            email = sharedPrefManager.getUserEmail();
        }
        binding.editEmail.setText(email);

        binding.editPhone.setText(sharedPrefManager.getEmergencyPhone());
        binding.editAddress.setText(sharedPrefManager.getEmergencyAddress());
        
        binding.editAllergies.setText(sharedPrefManager.getEmergencyAllergies());
        binding.editRecentOperation.setText(sharedPrefManager.getEmergencyRecentOperation());
        binding.editEmergencyContactName.setText(sharedPrefManager.getEmergencyContactName());
        binding.editEmergencyContactPhone.setText(sharedPrefManager.getEmergencyContactPhone());
    }

    private void setupClickListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnSaveProfile.setOnClickListener(v -> {
            if (validateBasicInfo()) {
                saveProfileDetails();
            }
        });

        binding.btnSaveNfc.setOnClickListener(v -> {
            if (validateBasicInfo()) {
                saveNFCProfile();
            }
        });
    }

    private boolean validateBasicInfo() {
        String name = binding.editName.getText().toString().trim();
        String ageStr = binding.editAge.getText().toString().trim();
        String gender = binding.spinnerGender.getText().toString().trim();
        String bloodGroup = binding.spinnerBloodGroup.getText().toString().trim();
        String email = binding.editEmail.getText().toString().trim();

        if (name.isEmpty()) {
            binding.textInputName.setError("Name is required");
            return false;
        }
        binding.textInputName.setError(null);

        if (ageStr.isEmpty()) {
            binding.textInputAge.setError("Age is required");
            return false;
        }
        binding.textInputAge.setError(null);

        if (gender.isEmpty()) {
            binding.textInputGender.setError("Gender is required");
            return false;
        }
        binding.textInputGender.setError(null);

        if (bloodGroup.isEmpty()) {
            binding.textInputBloodGroup.setError("Blood group is required");
            return false;
        }
        binding.textInputBloodGroup.setError(null);

        if (email.isEmpty()) {
            binding.textInputEmail.setError("Email is required");
            return false;
        }
        binding.textInputEmail.setError(null);

        return true;
    }

    private void saveProfileDetails() {
        String name = binding.editName.getText().toString().trim();
        int age = Integer.parseInt(binding.editAge.getText().toString().trim());
        String gender = binding.spinnerGender.getText().toString().trim();
        String bloodGroup = binding.spinnerBloodGroup.getText().toString().trim();
        String email = binding.editEmail.getText().toString().trim();
        String phone = binding.editPhone.getText().toString().trim();
        String address = binding.editAddress.getText().toString().trim();
        String allergies = binding.editAllergies.getText().toString().trim();
        String recentOperation = binding.editRecentOperation.getText().toString().trim();
        String emergencyContactName = binding.editEmergencyContactName.getText().toString().trim();
        String emergencyContactPhone = binding.editEmergencyContactPhone.getText().toString().trim();

        sharedPrefManager.saveEmergencyDetails(
            name, age, gender, bloodGroup, email, phone, 
            allergies, recentOperation, 
            emergencyContactName, emergencyContactPhone, address
        );

        Toast.makeText(this, "Profile details saved successfully", Toast.LENGTH_SHORT).show();
    }

    private void saveNFCProfile() {
        String name = binding.editName.getText().toString().trim();
        int age = Integer.parseInt(binding.editAge.getText().toString().trim());
        String gender = binding.spinnerGender.getText().toString().trim();
        String bloodGroup = binding.spinnerBloodGroup.getText().toString().trim();
        String email = binding.editEmail.getText().toString().trim();
        String phone = binding.editPhone.getText().toString().trim();
        String address = binding.editAddress.getText().toString().trim();
        String allergies = binding.editAllergies.getText().toString().trim();
        String recentOperation = binding.editRecentOperation.getText().toString().trim();
        String emergencyContactName = binding.editEmergencyContactName.getText().toString().trim();
        String emergencyContactPhone = binding.editEmergencyContactPhone.getText().toString().trim();

        sharedPrefManager.saveNFCProfile(name, age, gender, bloodGroup, email, phone);

        Intent intent = new Intent(this, com.example.medilocker.ui.CardInfoActivity.class);
        intent.putExtra("patientName", name);
        intent.putExtra("age", age);
        intent.putExtra("gender", gender);
        intent.putExtra("bloodGroup", bloodGroup);
        intent.putExtra("allergies", allergies);
        intent.putExtra("recentOperation", recentOperation);
        intent.putExtra("emergencyContactName", emergencyContactName);
        intent.putExtra("emergencyContactPhone", emergencyContactPhone);
        intent.putExtra("email", email);
        intent.putExtra("phone", phone);
        intent.putExtra("address", address);
        intent.putExtra("patient_id", currentUserId);
        startActivity(intent);

        Toast.makeText(this, "NFC Profile saved. Tap your NFC card to update it.", Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
