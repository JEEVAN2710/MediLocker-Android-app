package com.example.medilocker.ui;

import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentFilter;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.medilocker.R;
import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.databinding.ActivityUpdateCardBinding;
import com.example.medilocker.nfc.AuditManager;
import com.example.medilocker.nfc.DataValidator;
import com.example.medilocker.nfc.EmergencyData;
import com.example.medilocker.nfc.NFCKeyManager;
import com.example.medilocker.nfc.NFCWriterHelper;

import java.util.ArrayList;
import java.util.List;

public class UpdateCardActivity extends BaseActivity {

    private ActivityUpdateCardBinding binding;
    private NfcAdapter nfcAdapter;
    private PendingIntent pendingIntent;
    private boolean isWriteMode = false;
    private String patientId;
    private String patientName;
    private String patientGender;
    private Repository repository;
    private SharedPrefManager sharedPrefManager;

    // Rate limiting
    private static final int MAX_ATTEMPTS = 5;
    private static final long RATE_LIMIT_PERIOD = 60000; // 1 minute
    private final List<Long> writeAttempts = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUpdateCardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        repository = new Repository(this);
        sharedPrefManager = SharedPrefManager.getInstance(this);

        String currentUserId = sharedPrefManager.getUserId();
        String currentUserRole = sharedPrefManager.getUserRole();
        
        if (currentUserRole == null || currentUserId == null) {
            Toast.makeText(this, "Authentication required. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        patientId = getIntent().getStringExtra("patient_id");
        patientName = getIntent().getStringExtra("patient_name");
        patientGender = getIntent().getStringExtra("patient_gender");

        if (patientId == null) {
            patientId = currentUserId;
        }
        
        if (patientId == null || patientId.isEmpty()) {
            Toast.makeText(this, "Invalid patient ID", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        if ("patient".equals(currentUserRole) && !patientId.equals(currentUserId)) {
            Toast.makeText(this, "Unauthorized: You can only update your own NFC card", Toast.LENGTH_LONG).show();
            AuditManager.getInstance(this).logOperation("WRITE_ATTEMPT_BLOCKED", "UNAUTHORIZED", patientId);
            finish();
            return;
        }
        
        if ("doctor".equals(currentUserRole) || "admin".equals(currentUserRole)) {
            if (!patientId.equals(currentUserId)) {
                repository.getPatientById(patientId).observe(this, patient -> {
                    if (patient == null) {
                        Toast.makeText(this, "Unauthorized: Patient ID not found", Toast.LENGTH_LONG).show();
                        finish();
                    }
                });
            }
        }

        if (patientName != null) {
            binding.etName.setText(patientName);
        }

        loadDataFromSharedPreferences();

        if (patientId != null && !patientId.isEmpty()) {
            fetchPatientDetails(patientId);
        }

        nfcAdapter = NfcAdapter.getDefaultAdapter(this);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        setupUI();
        setupListeners();
    }

    private void setupUI() {
        String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, bloodGroups);
        binding.spinnerBloodGroup.setAdapter(adapter);
    }

    private void loadDataFromSharedPreferences() {
        String userRole = sharedPrefManager.getUserRole();
        if ("patient".equals(userRole)) {
            String nfcName = sharedPrefManager.getNFCProfileName();
            if (nfcName != null && !nfcName.isEmpty() && binding.etName.getText().toString().isEmpty()) {
                binding.etName.setText(nfcName);
            }

            int nfcAge = sharedPrefManager.getNFCProfileAge();
            if (nfcAge > 0 && binding.etAge.getText().toString().isEmpty()) {
                binding.etAge.setText(String.valueOf(nfcAge));
            }

            String nfcBloodGroup = sharedPrefManager.getNFCProfileBloodGroup();
            if (nfcBloodGroup != null && !nfcBloodGroup.isEmpty()) {
                binding.spinnerBloodGroup.setText(nfcBloodGroup, false);
            }

            if (patientGender == null) {
                patientGender = sharedPrefManager.getNFCProfileGender();
            }

            String allergies = sharedPrefManager.getEmergencyAllergies();
            if (allergies != null && !allergies.isEmpty()) {
                binding.etAllergies.setText(allergies);
            }

            String recentOp = sharedPrefManager.getEmergencyRecentOperation();
            if (recentOp != null && !recentOp.isEmpty()) {
                binding.etRecentOperation.setText(recentOp);
            }

            String emergencyContactName = sharedPrefManager.getEmergencyContactName();
            if (emergencyContactName != null && !emergencyContactName.isEmpty()) {
                binding.etEmergencyContactName.setText(emergencyContactName);
            }

            String emergencyContactPhone = sharedPrefManager.getEmergencyContactPhone();
            if (emergencyContactPhone != null && !emergencyContactPhone.isEmpty()) {
                binding.etEmergencyContactPhone.setText(emergencyContactPhone);
            }
        }
    }

    private void fetchPatientDetails(String id) {
        repository.getPatientById(id).observe(this, patient -> {
            if (patient != null) {
                if (patient.name != null) binding.etName.setText(patient.name);
                if (patient.bloodGroup != null) binding.spinnerBloodGroup.setText(patient.bloodGroup, false);
                if (patient.gender != null) patientGender = patient.gender;
                if (patient.allergies != null) binding.etAllergies.setText(patient.allergies);
                if (patient.emergencyContact != null) {
                    // Assuming emergencyContact is "Name:Phone" or similar, 
                    // but for now just put it in contact phone if it looks like a number
                    binding.etEmergencyContactPhone.setText(patient.emergencyContact);
                }
                
                // Calculate age from DOB if possible
                if (patient.dob != null) {
                    try {
                        // Very simple age calculation
                        String yearStr = patient.dob.split("-")[0];
                        if (yearStr.length() == 4) {
                            int birthYear = Integer.parseInt(yearStr);
                            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
                            binding.etAge.setText(String.valueOf(currentYear - birthYear));
                        }
                    } catch (Exception e) {
                        // ignore
                    }
                }
            }
        });
    }

    private void setupListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        binding.btnCancelWrite.setOnClickListener(v -> {
            isWriteMode = false;
            hideProgress();
        });

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateForm();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        };

        binding.etName.addTextChangedListener(watcher);
        binding.etAge.addTextChangedListener(watcher);
        binding.etEmergencyContactName.addTextChangedListener(watcher);
        binding.etEmergencyContactPhone.addTextChangedListener(watcher);

        binding.btnWriteToCard.setOnClickListener(v -> {
            if (checkNfcAvailability() && checkWritePermission()) {
                if (isRateLimited()) {
                    Toast.makeText(this, "Too many attempts. Please wait a minute.", Toast.LENGTH_SHORT).show();
                    return;
                }
                showWriteConfirmation();
            }
        });

        binding.btnFillFromRecord.setOnClickListener(v -> {
            Toast.makeText(this, "Feature coming soon", Toast.LENGTH_SHORT).show();
        });
    }

    private boolean isRateLimited() {
        long now = System.currentTimeMillis();
        writeAttempts.removeIf(timestamp -> now - timestamp > RATE_LIMIT_PERIOD);
        return writeAttempts.size() >= MAX_ATTEMPTS;
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_nfc_status, menu);
        updateNfcStatus(menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == R.id.action_nfc_status) {
            showNfcStatusDetails();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showWriteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Write")
                .setMessage("Are you sure you want to write this emergency data to the NFC card?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    isWriteMode = true;
                    writeAttempts.add(System.currentTimeMillis());
                    showProgress("Ready to write.\nPlease tap the card.");
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void showProgress(String message) {
        binding.layoutNfcProgress.setVisibility(android.view.View.VISIBLE);
        binding.textNfcProgressStatus.setText(message);
        android.view.animation.Animation pulse = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.anim_pulse);
        binding.imgNfcPulse.startAnimation(pulse);
    }

    private void hideProgress() {
        binding.layoutNfcProgress.setVisibility(android.view.View.GONE);
        binding.imgNfcPulse.clearAnimation();
    }

    private boolean checkWritePermission() {
        // NFC write must work fully offline - remove network-dependent checks
        return true;
    }

    private void validateForm() {
        String name = binding.etName.getText().toString().trim();
        String ageStr = binding.etAge.getText().toString().trim();
        String contactName = binding.etEmergencyContactName.getText().toString().trim();
        String contactPhone = binding.etEmergencyContactPhone.getText().toString().trim();

        if (name.isEmpty() || ageStr.isEmpty() || contactName.isEmpty() || contactPhone.isEmpty()) {
            binding.btnWriteToCard.setEnabled(false);
            return;
        }

        try {
            int age = Integer.parseInt(ageStr);
            EmergencyData data = new EmergencyData(
                    name, age, patientGender,
                    binding.spinnerBloodGroup.getText().toString(),
                    binding.etAllergies.getText().toString(),
                    binding.etRecentOperation.getText().toString(),
                    contactName, contactPhone, patientId,
                    sharedPrefManager.getEmergencyEmail(),
                    sharedPrefManager.getEmergencyPhone(),
                    "",
                    null
            );
            DataValidator.ValidationResult result = DataValidator.validateEmergencyData(data);
            binding.btnWriteToCard.setEnabled(result.isValid);
        } catch (NumberFormatException e) {
            binding.btnWriteToCard.setEnabled(false);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfcAdapter != null && nfcAdapter.isEnabled()) {
            Intent intent = new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
            );
            nfcAdapter.enableForegroundDispatch(this, pendingIntent, null, null);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nfcAdapter != null) {
            nfcAdapter.disableForegroundDispatch(this);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String action = intent.getAction();
        if (isWriteMode && (NfcAdapter.ACTION_TAG_DISCOVERED.equals(action) || 
                           NfcAdapter.ACTION_NDEF_DISCOVERED.equals(action) || 
                           NfcAdapter.ACTION_TECH_DISCOVERED.equals(action))) {
            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null) {
                performWrite(tag);
            }
        }
    }

    private void performWrite(Tag tag) {
        String writeKey = NFCKeyManager.getInstance(this).getWriteKey();
        if (writeKey == null || writeKey.isEmpty()) {
            // Use hardcoded default key for DESFire NFC cards (16 bytes of 0x00)
            writeKey = "00000000000000000000000000000000";
        }

        EmergencyData data = new EmergencyData(
                DataValidator.sanitizeInput(binding.etName.getText().toString()),
                Integer.parseInt(binding.etAge.getText().toString()),
                "",
                binding.spinnerBloodGroup.getText().toString(),
                DataValidator.sanitizeInput(binding.etAllergies.getText().toString()),
                DataValidator.sanitizeInput(binding.etRecentOperation.getText().toString()),
                DataValidator.sanitizeInput(binding.etEmergencyContactName.getText().toString()),
                DataValidator.sanitizeInput(binding.etEmergencyContactPhone.getText().toString()),
                patientId,
                sharedPrefManager.getEmergencyEmail(),
                sharedPrefManager.getEmergencyPhone(),
                "",
                null
        );

        // Final validation
        DataValidator.ValidationResult validation = DataValidator.validateEmergencyData(data);
        if (!validation.isValid) {
            Toast.makeText(this, validation.message, Toast.LENGTH_LONG).show();
            return;
        }

        // Authenticate card first (Phase 5 requirement)
        if (!NFCWriterHelper.authenticateCard(tag, writeKey)) {
            playFeedback(false);
            hideProgress();
            Toast.makeText(this, "Authentication failed. Incorrect key or card removed.", Toast.LENGTH_LONG).show();
            AuditManager.getInstance(this).logOperation("AUTH_FAILED", bytesToHex(tag.getId()), patientId);
            return;
        }

        boolean success = NFCWriterHelper.writeEmergencyData(tag, data);
        playFeedback(success);
        hideProgress();
        
        if (success) {
            String cardId = bytesToHex(tag.getId());
            Toast.makeText(this, "Card updated successfully!", Toast.LENGTH_SHORT).show();
            AuditManager.getInstance(this).logOperation("WRITE", cardId, patientId);
            isWriteMode = false;
            finish();
        } else {
            Toast.makeText(this, "Failed to write to card. Keep it close.", Toast.LENGTH_SHORT).show();
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}