package com.example.medilocker.ui.patient;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.databinding.ActivityBasicNfcProfileBinding;
import com.example.medilocker.ui.BaseActivity;

public class BasicNFCProfileActivity extends BaseActivity {

    private ActivityBasicNfcProfileBinding binding;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBasicNfcProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        sharedPrefManager = SharedPrefManager.getInstance(this);

        String role = sharedPrefManager.getUserRole();
        if (!"patient".equals(role)) {
            Toast.makeText(this, "Only patients can edit NFC profile", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        setupBloodGroupDropdown();
        loadExistingData();
        setupClickListeners();
    }

    private void setupBloodGroupDropdown() {
        String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, bloodGroups);
        binding.spinnerBloodGroup.setAdapter(adapter);
    }

    private void loadExistingData() {
        String name = sharedPrefManager.getNFCProfileName();
        if (name == null || name.isEmpty()) {
            name = sharedPrefManager.getUserName();
        }
        binding.editName.setText(name);

        int age = sharedPrefManager.getNFCProfileAge();
        if (age > 0) {
            binding.editAge.setText(String.valueOf(age));
        }

        String bloodGroup = sharedPrefManager.getNFCProfileBloodGroup();
        if (bloodGroup != null && !bloodGroup.isEmpty()) {
            binding.spinnerBloodGroup.setText(bloodGroup, false);
        }

        String email = sharedPrefManager.getNFCProfileEmail();
        if (email == null || email.isEmpty()) {
            email = sharedPrefManager.getUserEmail();
        }
        binding.editEmail.setText(email);

        binding.editPhone.setText(sharedPrefManager.getNFCProfilePhone());
    }

    private void setupClickListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnSave.setOnClickListener(v -> {
            if (validateInput()) {
                saveNFCProfile();
            }
        });
    }

    private boolean validateInput() {
        String name = binding.editName.getText().toString().trim();
        String ageStr = binding.editAge.getText().toString().trim();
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

    private void saveNFCProfile() {
        String name = binding.editName.getText().toString().trim();
        int age = Integer.parseInt(binding.editAge.getText().toString().trim());
        String bloodGroup = binding.spinnerBloodGroup.getText().toString().trim();
        String email = binding.editEmail.getText().toString().trim();
        String phone = binding.editPhone.getText().toString().trim();

        sharedPrefManager.saveNFCProfile(name, age, "", bloodGroup, email, phone);

        Toast.makeText(this, "NFC Profile saved successfully. Tap your NFC card to update it.", Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
