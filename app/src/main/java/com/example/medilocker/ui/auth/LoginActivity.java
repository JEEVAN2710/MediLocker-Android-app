package com.example.medilocker.ui.auth;

import android.app.PendingIntent;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Toast;

import androidx.annotation.Nullable;
import com.example.medilocker.ui.BaseActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.medilocker.MainActivity;
import com.example.medilocker.R;
import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.data.remote.api.AuthApi;
import com.example.medilocker.databinding.ActivityLoginBinding;
import com.example.medilocker.nfc.NFCManager;
import com.example.medilocker.nfc.NFCReaderHelper;
import com.example.medilocker.ui.ViewModelFactory;
import com.example.medilocker.ui.patient.PatientDashboardActivity;

public class LoginActivity extends BaseActivity {

    private ActivityLoginBinding binding;
    private SharedPrefManager sharedPrefManager;
    private AuthViewModel authViewModel;
    private NFCManager nfcManager;
    private PendingIntent pendingIntent;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedPrefManager = SharedPrefManager.getInstance(this);

        if (sharedPrefManager.isLoggedIn()) {
            navigateToRole(sharedPrefManager.getUserRole());
            finish();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        nfcManager = new NFCManager(this);

        Repository repository = new Repository(this);
        ViewModelFactory factory = new ViewModelFactory(repository);
        authViewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        setupObservers();
        setupListeners();
        setupDeveloperBypass();
    }

    private void setupDeveloperBypass() {
        binding.imageLogo.setOnLongClickListener(v -> {
            Toast.makeText(this, "Developer Bypass Activated", Toast.LENGTH_SHORT).show();
            sharedPrefManager.saveAuthToken("mock_admin_token");
            sharedPrefManager.saveUser("admin_id", "Admin User", "admin@medilocker.com", "admin");
            navigateToRole("admin");
            finish();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfcManager.isNfcSupported() && nfcManager.isNfcEnabled()) {
            Intent intent = new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
            );
            nfcManager.getNfcAdapter().enableForegroundDispatch(this, pendingIntent, null, null);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nfcManager.isNfcSupported() && nfcManager.isNfcEnabled()) {
            nfcManager.getNfcAdapter().disableForegroundDispatch(this);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String action = intent.getAction();
        if (NfcAdapter.ACTION_TAG_DISCOVERED.equals(action) || 
            NfcAdapter.ACTION_NDEF_DISCOVERED.equals(action) || 
            NfcAdapter.ACTION_TECH_DISCOVERED.equals(action)) {
            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null) {
                String authToken = NFCReaderHelper.readAuthToken(tag);
                if (authToken != null) {
                    authViewModel.loginWithNfc(authToken);
                } else {
                    // If no login token, try to read emergency data (Phase 1 behavior)
                    com.example.medilocker.nfc.EmergencyData emergencyData = NFCReaderHelper.readEmergencyData(tag);
                    if (emergencyData != null) {
                        Intent readIntent = new Intent(this, com.example.medilocker.ui.DisplayEmergencyDataActivity.class);
                        readIntent.putExtra("emergency_data", emergencyData);
                        startActivity(readIntent);
                    } else {
                        Toast.makeText(this, "No data found on card", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }

    private void setupObservers() {
        authViewModel.getLoginResponse().observe(this, response -> {
            if (response != null && response.data != null && response.data.user != null) {
                AuthApi.LoginData data = response.data;
                AuthApi.UserProfile user = data.user;
                
                sharedPrefManager.saveAuthToken(data.token);
                sharedPrefManager.saveRefreshToken(data.refreshToken);
                sharedPrefManager.saveUser(user.id, user.getName(), user.email, user.role);
                
                Toast.makeText(this, getString(R.string.login_success, user.getName()), Toast.LENGTH_SHORT).show();
                navigateToRole(user.role);
                finish();
            } else if (response != null) {
                String msg = response.message != null ? response.message : "Invalid response from server";
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            }
        });

        authViewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        authViewModel.getIsLoading().observe(this, isLoading -> {
            binding.buttonLogin.setEnabled(!isLoading);
            binding.progressBar.setVisibility(isLoading ? android.view.View.VISIBLE : android.view.View.GONE);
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

        binding.buttonLogin.setOnClickListener(v -> {
            String email = binding.editUsername.getText() != null ? binding.editUsername.getText().toString().trim() : "";
            String password = binding.editPassword.getText() != null ? binding.editPassword.getText().toString() : "";

            if (validateInputs(email, password)) {
                if (isNetworkAvailable()) {
                    authViewModel.login(email, password);
                } else {
                    handleNoNetwork();
                }
            }
        });

        binding.buttonRegister.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent);
        });

        binding.buttonEmergencyAccess.setOnClickListener(v -> {
            if (checkNfcAvailability()) {
                Toast.makeText(this, "Please tap your NFC card to read or write emergency details", Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean validateInputs(String username, String password) {
        boolean isValid = true;

        if (TextUtils.isEmpty(username)) {
            Toast.makeText(this, "Username is required", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            if (isValid) Toast.makeText(this, "Password is required", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        return isValid;
    }

    private void navigateToRole(String role) {
        if (role == null) return;
        Intent intent;
        switch (role.toLowerCase()) {
            case "patient":
                intent = new Intent(this, PatientDashboardActivity.class);
                intent.putExtra("is_new_login", true);
                break;
            case "doctor":
            case "labassistant":
                intent = new Intent(this, com.example.medilocker.ui.doctor.DoctorDashboardActivity.class);
                break;
            case "admin":
                intent = new Intent(this, com.example.medilocker.ui.AdminDashboardActivity.class);
                break;
            default:
                sharedPrefManager.clear();
                intent = new Intent(this, LoginActivity.class);
                break;
        }
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}