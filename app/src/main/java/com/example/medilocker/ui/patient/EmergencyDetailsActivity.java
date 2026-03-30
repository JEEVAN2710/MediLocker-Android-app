package com.example.medilocker.ui.patient;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.databinding.ActivityEmergencyDetailsBinding;
import com.example.medilocker.ui.BaseActivity;

public class EmergencyDetailsActivity extends BaseActivity {

    private ActivityEmergencyDetailsBinding binding;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEmergencyDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        sharedPrefManager = SharedPrefManager.getInstance(this);

        String role = sharedPrefManager.getUserRole();
        if (!"patient".equals(role)) {
            Toast.makeText(this, "Only patients can edit emergency details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        loadExistingData();
        setupClickListeners();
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

        String bloodGroup = sharedPrefManager.getEmergencyBloodGroup();
        binding.editBloodGroup.setText(bloodGroup);

        String email = sharedPrefManager.getEmergencyEmail();
        if (email == null || email.isEmpty()) {
            email = sharedPrefManager.getUserEmail();
        }
        binding.editEmail.setText(email);

        binding.editPhone.setText(sharedPrefManager.getEmergencyPhone());
        binding.editAllergies.setText(sharedPrefManager.getEmergencyAllergies());
        binding.editRecentOperation.setText(sharedPrefManager.getEmergencyRecentOperation());
        binding.editEmergencyContactName.setText(sharedPrefManager.getEmergencyContactName());
        binding.editEmergencyContactPhone.setText(sharedPrefManager.getEmergencyContactPhone());
    }

    private void setupClickListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnSave.setOnClickListener(v -> {
            if (validateInput()) {
                saveEmergencyDetails();
            }
        });
    }

    private boolean validateInput() {
        String name = binding.editName.getText().toString().trim();
        String ageStr = binding.editAge.getText().toString().trim();
        String bloodGroup = binding.editBloodGroup.getText().toString().trim();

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

        if (bloodGroup.isEmpty()) {
            binding.textInputBloodGroup.setError("Blood group is required");
            return false;
        }
        binding.textInputBloodGroup.setError(null);

        return true;
    }

    private void saveEmergencyDetails() {
        String name = binding.editName.getText().toString().trim();
        int age = Integer.parseInt(binding.editAge.getText().toString().trim());
        String bloodGroup = binding.editBloodGroup.getText().toString().trim();
        String email = binding.editEmail.getText().toString().trim();
        String phone = binding.editPhone.getText().toString().trim();
        String allergies = binding.editAllergies.getText().toString().trim();
        String recentOperation = binding.editRecentOperation.getText().toString().trim();
        String emergencyContactName = binding.editEmergencyContactName.getText().toString().trim();
        String emergencyContactPhone = binding.editEmergencyContactPhone.getText().toString().trim();

        sharedPrefManager.saveEmergencyDetails(
            name, age, "", bloodGroup, email, phone, 
            allergies, recentOperation, 
            emergencyContactName, emergencyContactPhone, ""
        );

        Toast.makeText(this, "Emergency details saved successfully", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
