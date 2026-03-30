package com.example.medilocker.ui.auth;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.medilocker.ui.BaseActivity;
import com.example.medilocker.data.Repository;
import com.example.medilocker.databinding.ActivityOtpVerificationBinding;
import com.example.medilocker.ui.ViewModelFactory;

public class OtpVerificationActivity extends BaseActivity {

    private ActivityOtpVerificationBinding binding;
    private AuthViewModel authViewModel;
    private String email;
    private CountDownTimer countDownTimer;
    private static final long RESEND_TIMEOUT = 60000; // 60 seconds

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOtpVerificationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        email = getIntent().getStringExtra("email");

        Repository repository = new Repository(this);
        ViewModelFactory factory = new ViewModelFactory(repository);
        authViewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        setupObservers();
        setupListeners();
        startResendTimer();
    }

    private void setupObservers() {
        authViewModel.getLoginResponse().observe(this, response -> {
            if (response != null && response.data != null && response.data.user != null) {
                com.example.medilocker.data.remote.api.AuthApi.LoginData data = response.data;
                com.example.medilocker.data.remote.api.AuthApi.UserProfile user = data.user;
                com.example.medilocker.data.local.SharedPrefManager spm = com.example.medilocker.data.local.SharedPrefManager.getInstance(this);
                spm.saveAuthToken(data.token);
                spm.saveRefreshToken(data.refreshToken);
                spm.saveUser(user.id, user.getName(), user.email, user.role);
                
                Toast.makeText(this, "Verification successful! Welcome " + user.getName(), Toast.LENGTH_LONG).show();
                // Navigate to dashboard based on role
                navigateToDashboard(user.role);
                finish();
            }
        });

        authViewModel.getVerifyOtpSuccess().observe(this, success -> {
            // This is now handled by loginResponse observer if tokens are returned
        });

        authViewModel.getSuccessMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        authViewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        authViewModel.getIsLoading().observe(this, isLoading -> {
            binding.buttonVerify.setEnabled(!isLoading);
            binding.buttonResendOtp.setEnabled(!isLoading && !isTimerRunning());
        });
    }

    private void setupListeners() {
        binding.buttonVerify.setOnClickListener(v -> {
            String otp = binding.editOtp.getText().toString().trim();
            if (!TextUtils.isEmpty(otp) && otp.length() == 6) {
                authViewModel.verifyOtp(email, otp);
            } else {
                Toast.makeText(this, "Please enter a valid 6-digit OTP", Toast.LENGTH_SHORT).show();
            }
        });

        binding.buttonResendOtp.setOnClickListener(v -> {
            authViewModel.resendOtp(email);
            startResendTimer();
        });
    }

    private void startResendTimer() {
        binding.buttonResendOtp.setEnabled(false);
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(RESEND_TIMEOUT, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                binding.buttonResendOtp.setText("Resend OTP in " + (millisUntilFinished / 1000) + "s");
            }

            @Override
            public void onFinish() {
                binding.buttonResendOtp.setEnabled(true);
                binding.buttonResendOtp.setText("Resend OTP");
            }
        }.start();
    }

    private void navigateToDashboard(String role) {
        if (role == null) return;
        android.content.Intent intent;
        switch (role.toLowerCase()) {
            case "patient":
                intent = new android.content.Intent(this, com.example.medilocker.ui.patient.PatientDashboardActivity.class);
                intent.putExtra("is_new_login", true);
                break;
            case "doctor":
            case "labassistant":
                intent = new android.content.Intent(this, com.example.medilocker.ui.doctor.DoctorDashboardActivity.class);
                break;
            case "admin":
                intent = new android.content.Intent(this, com.example.medilocker.ui.AdminDashboardActivity.class);
                break;
            default:
                intent = new android.content.Intent(this, LoginActivity.class);
                break;
        }
        startActivity(intent);
    }

    private boolean isTimerRunning() {
        // Simple check, can be improved
        return !binding.buttonResendOtp.getText().toString().equals("Resend OTP");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        binding = null;
    }
}
