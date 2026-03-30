package com.example.medilocker.ui.auth;

import android.content.Intent;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import java.util.Calendar;
import java.util.Locale;

import androidx.annotation.Nullable;
import com.example.medilocker.ui.BaseActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.medilocker.R;
import com.example.medilocker.data.Repository;
import com.example.medilocker.databinding.ActivityRegisterBinding;
import com.example.medilocker.ui.ViewModelFactory;

public class RegisterActivity extends BaseActivity {

    private ActivityRegisterBinding binding;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        Repository repository = new Repository(this);
        ViewModelFactory factory = new ViewModelFactory(repository);
        authViewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        setupRoleDropdown();
        setupDatePicker();
        setupObservers();
        setupListeners();
    }

    private void setupDatePicker() {
        binding.editDob.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
                String dob = String.format(Locale.getDefault(), "%02d-%02d-%d", dayOfMonth, month1 + 1, year1);
                binding.editDob.setText(dob);
            }, year, month, day);
            datePickerDialog.show();
        });
    }

    private void setupRoleDropdown() {
        String[] roles = new String[]{"patient", "doctor", "labassistant", "admin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roles);
        binding.autoCompleteRole.setAdapter(adapter);
    }

    private void setupObservers() {
        authViewModel.getRegisterSuccess().observe(this, success -> {
            if (success != null && success) {
                Toast.makeText(this, "Registration successful! Please verify OTP.", Toast.LENGTH_LONG).show();
                // Navigate to OTP verification if implemented, or back to login
                // For now, let's assume we need to verify OTP
                Intent intent = new Intent(this, OtpVerificationActivity.class);
                intent.putExtra("email", binding.editEmail.getText().toString().trim());
                startActivity(intent);
                finish();
            }
        });

        authViewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        authViewModel.getIsLoading().observe(this, isLoading -> {
            binding.buttonRegister.setEnabled(!isLoading);
        });
    }

    private void setupListeners() {
        binding.imagePasswordToggle.setOnClickListener(v -> {
            boolean isPasswordVisible = binding.editPassword.getTransformationMethod() instanceof HideReturnsTransformationMethod;
            if (isPasswordVisible) {
                binding.editPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                binding.imagePasswordToggle.setImageResource(R.drawable.ic_visibility_off);
            } else {
                binding.editPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                binding.imagePasswordToggle.setImageResource(R.drawable.ic_visibility);
            }
            binding.editPassword.setSelection(binding.editPassword.getText().length());
        });

        binding.imageConfirmPasswordToggle.setOnClickListener(v -> {
            boolean isPasswordVisible = binding.editConfirmPassword.getTransformationMethod() instanceof HideReturnsTransformationMethod;
            if (isPasswordVisible) {
                binding.editConfirmPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                binding.imageConfirmPasswordToggle.setImageResource(R.drawable.ic_visibility_off);
            } else {
                binding.editConfirmPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                binding.imageConfirmPasswordToggle.setImageResource(R.drawable.ic_visibility);
            }
            binding.editConfirmPassword.setSelection(binding.editConfirmPassword.getText().length());
        });

        binding.buttonRegister.setOnClickListener(v -> {
            String firstName = binding.editFirstName.getText() != null ? binding.editFirstName.getText().toString().trim() : "";
            String lastName = binding.editLastName.getText() != null ? binding.editLastName.getText().toString().trim() : "";
            String email = binding.editEmail.getText() != null ? binding.editEmail.getText().toString().trim() : "";
            String password = binding.editPassword.getText() != null ? binding.editPassword.getText().toString() : "";
            String confirmPassword = binding.editConfirmPassword.getText() != null ? binding.editConfirmPassword.getText().toString() : "";
            String role = binding.autoCompleteRole.getText() != null ? binding.autoCompleteRole.getText().toString() : "";
            String phone = binding.editPhone.getText() != null ? binding.editPhone.getText().toString().trim() : "";
            String dob = binding.editDob.getText() != null ? binding.editDob.getText().toString().trim() : "";

            if (validateInputs(firstName, lastName, email, password, confirmPassword, role, phone, dob)) {
                if (isNetworkAvailable()) {
                    authViewModel.register(firstName + " " + lastName, email, password, role, phone, dob);
                } else {
                    handleNoNetwork();
                }
            }
        });
    }

    private boolean validateInputs(String firstName, String lastName, String email, String password, String confirmPassword, String role, String phone, String dob) {
        boolean isValid = true;
        if (TextUtils.isEmpty(firstName)) {
            binding.editFirstName.setError("First name is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(lastName)) {
            binding.editLastName.setError("Last name is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(email)) {
            binding.editEmail.setError("Email is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(phone)) {
            binding.editPhone.setError("Phone number is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(dob)) {
            binding.editDob.setError("Date of birth is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            binding.editPassword.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            binding.editPassword.setError("Password must be at least 6 characters");
            isValid = false;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            binding.editConfirmPassword.setError("Please confirm password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            binding.editConfirmPassword.setError("Passwords do not match");
            isValid = false;
        }

        if (TextUtils.isEmpty(role)) {
            binding.autoCompleteRole.setError("Role is required");
            isValid = false;
        }
        return isValid;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
