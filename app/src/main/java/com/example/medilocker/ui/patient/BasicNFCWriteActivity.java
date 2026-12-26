package com.example.medilocker.ui.patient;

import android.app.PendingIntent;
import android.content.Intent;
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
import com.example.medilocker.databinding.ActivityBasicNfcWriteBinding;
import com.example.medilocker.nfc.AuditManager;
import com.example.medilocker.nfc.BasicNFCData;
import com.example.medilocker.nfc.NFCKeyManager;
import com.example.medilocker.nfc.NFCWriterHelper;

import java.util.ArrayList;
import java.util.List;

public class BasicNFCWriteActivity extends com.example.medilocker.ui.BaseActivity {

    private ActivityBasicNfcWriteBinding binding;
    private NfcAdapter nfcAdapter;
    private PendingIntent pendingIntent;
    private boolean isWriteMode = false;
    private String patientId;
    private String patientName;
    private Repository repository;
    private SharedPrefManager sharedPrefManager;

    private static final int MAX_ATTEMPTS = 5;
    private static final long RATE_LIMIT_PERIOD = 60000;
    private final List<Long> writeAttempts = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBasicNfcWriteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        repository = new Repository(this);
        sharedPrefManager = SharedPrefManager.getInstance(this);

        patientId = getIntent().getStringExtra("patient_id");
        patientName = getIntent().getStringExtra("patient_name");

        if (patientId == null) {
            patientId = sharedPrefManager.getUserId();
            if (patientId == null) {
                patientId = "TEST_PATIENT_ID";
            }
        }

        if (patientName != null) {
            binding.etName.setText(patientName);
        }

        loadDataFromSharedPreferences();

        if (patientId != null && !"TEST_PATIENT_ID".equals(patientId)) {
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

            String email = sharedPrefManager.getNFCProfileEmail();
            if (email != null && !email.isEmpty()) {
                binding.etEmail.setText(email);
            }

            String phone = sharedPrefManager.getNFCProfilePhone();
            if (phone != null && !phone.isEmpty()) {
                binding.etPhone.setText(phone);
            }
        }
    }

    private void fetchPatientDetails(String id) {
        repository.getPatientById(id).observe(this, patient -> {
            if (patient != null) {
                if (patient.name != null) binding.etName.setText(patient.name);
                if (patient.bloodGroup != null) binding.spinnerBloodGroup.setText(patient.bloodGroup, false);
                if (patient.email != null) binding.etEmail.setText(patient.email);
                if (patient.phone != null) binding.etPhone.setText(patient.phone);
                
                if (patient.dob != null) {
                    try {
                        String yearStr = patient.dob.split("-")[0];
                        if (yearStr.length() == 4) {
                            int birthYear = Integer.parseInt(yearStr);
                            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
                            binding.etAge.setText(String.valueOf(currentYear - birthYear));
                        }
                    } catch (Exception e) {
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
        binding.etEmail.addTextChangedListener(watcher);
        binding.etPhone.addTextChangedListener(watcher);

        binding.btnWriteToCard.setOnClickListener(v -> {
            if (checkWritePermission()) {
                if (isRateLimited()) {
                    Toast.makeText(this, "Too many attempts. Please wait a minute.", Toast.LENGTH_SHORT).show();
                    return;
                }
                showWriteConfirmation();
            }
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
                .setMessage("Are you sure you want to write this basic NFC profile to the card?")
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
        if (!NFCKeyManager.getInstance(this).hasWritePermission()) {
            Toast.makeText(this, "Insufficient permissions to write to card.", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void validateForm() {
        String name = binding.etName.getText().toString().trim();
        String ageStr = binding.etAge.getText().toString().trim();
        String bloodGroup = binding.spinnerBloodGroup.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();

        if (name.isEmpty() || ageStr.isEmpty() || bloodGroup.isEmpty() || email.isEmpty()) {
            binding.btnWriteToCard.setEnabled(false);
            return;
        }

        try {
            Integer.parseInt(ageStr);
            binding.btnWriteToCard.setEnabled(true);
        } catch (NumberFormatException e) {
            binding.btnWriteToCard.setEnabled(false);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfcAdapter != null) {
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
        if (writeKey == null) {
            Toast.makeText(this, "Write key not available. Please try re-fetching.", Toast.LENGTH_SHORT).show();
            return;
        }

        BasicNFCData data = new BasicNFCData(
                binding.etName.getText().toString().trim(),
                Integer.parseInt(binding.etAge.getText().toString().trim()),
                binding.spinnerBloodGroup.getText().toString().trim(),
                binding.etEmail.getText().toString().trim(),
                binding.etPhone.getText().toString().trim(),
                patientId,
                null
        );

        // Authenticate card first
        if (!NFCWriterHelper.authenticateCard(tag, writeKey)) {
            playFeedback(false);
            hideProgress();
            Toast.makeText(this, "Authentication failed. Incorrect key or card removed.", Toast.LENGTH_LONG).show();
            AuditManager.getInstance(this).logOperation("AUTH_FAILED_BASIC", bytesToHex(tag.getId()), patientId);
            return;
        }

        boolean success = NFCWriterHelper.writeBasicData(tag, data);
        playFeedback(success);
        hideProgress();
        
        if (success) {
            String cardId = bytesToHex(tag.getId());
            Toast.makeText(this, "Basic NFC Card updated successfully!", Toast.LENGTH_SHORT).show();
            AuditManager.getInstance(this).logOperation("WRITE_BASIC", cardId, patientId);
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
