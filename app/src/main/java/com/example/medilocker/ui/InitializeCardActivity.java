package com.example.medilocker.ui;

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
import androidx.lifecycle.ViewModelProvider;
import com.example.medilocker.R;
import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.data.local.entity.Patient;
import com.example.medilocker.databinding.ActivityInitializeCardBinding;
import com.example.medilocker.nfc.AuditManager;
import com.example.medilocker.nfc.DataValidator;
import com.example.medilocker.nfc.EmergencyData;
import com.example.medilocker.nfc.NFCKeyManager;
import com.example.medilocker.nfc.NFCWriterHelper;

import java.util.ArrayList;
import java.util.List;

public class InitializeCardActivity extends BaseActivity {

    private ActivityInitializeCardBinding binding;
    private NfcAdapter nfcAdapter;
    private PendingIntent pendingIntent;
    private boolean isInitMode = false;
    private String selectedPatientId = null;
    private PatientsViewModel patientsViewModel;
    private List<Patient> patientList = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInitializeCardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());
        
        SharedPrefManager sharedPrefManager = SharedPrefManager.getInstance(this);
        String currentUserRole = sharedPrefManager.getUserRole();
        String currentUserId = sharedPrefManager.getUserId();
        
        if (currentUserRole == null || currentUserId == null) {
            Toast.makeText(this, "Authentication required. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        if (!"doctor".equals(currentUserRole) && !"admin".equals(currentUserRole)) {
            Toast.makeText(this, "Unauthorized: Only doctors and admins can initialize cards", Toast.LENGTH_LONG).show();
            AuditManager.getInstance(this).logOperation("INIT_ATTEMPT_BLOCKED", "UNAUTHORIZED", currentUserId);
            finish();
            return;
        }

        nfcAdapter = NfcAdapter.getDefaultAdapter(this);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        Repository repository = new Repository(this);
        ViewModelFactory factory = new ViewModelFactory(repository);
        patientsViewModel = new ViewModelProvider(this, factory).get(PatientsViewModel.class);

        setupUI();
        setupListeners();
        observeViewModel();
        patientsViewModel.fetchPatients();
    }

    private void observeViewModel() {
        patientsViewModel.getPatients().observe(this, patients -> {
            if (patients != null) {
                this.patientList = patients;
                List<String> patientNames = new ArrayList<>();
                for (Patient p : patients) {
                    patientNames.add(p.name + " (ID: " + p.id + ")");
                }
                ArrayAdapter<String> patientAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, patientNames);
                binding.spinnerPatient.setAdapter(patientAdapter);
            }
        });

        patientsViewModel.getError().observe(this, error -> {
            if (error != null) {
                showError(error, v -> patientsViewModel.fetchPatients());
            }
        });
    }

    private void setupUI() {
        // Blood Group Spinner
        String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> bloodAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, bloodGroups);
        binding.spinnerBloodGroup.setAdapter(bloodAdapter);
    }

    private void setupListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        binding.btnCancelInit.setOnClickListener(v -> {
            isInitMode = false;
            hideProgress();
        });

        binding.spinnerPatient.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            selectedPatientId = selected.substring(selected.indexOf("ID: ") + 4, selected.length() - 1);
            fetchPatientData(selectedPatientId);
        });

        binding.spinnerPatient.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s != null && s.length() >= 3) {
                    patientsViewModel.searchPatients(s.toString());
                }
            }
            @Override
            public void afterTextChanged(Editable s) {}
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

        binding.btnInitialize.setOnClickListener(v -> {
            isInitMode = true;
            showProgress("READY:\nTap a blank NFC card to initialize");
        });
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

    private void fetchPatientData(String patientId) {
        for (Patient p : patientList) {
            if (String.valueOf(p.id).equals(patientId)) {
                binding.etName.setText(p.name);
                
                // Calculate age from DOB if available
                if (p.dob != null && !p.dob.isEmpty()) {
                    try {
                        binding.etAge.setText(String.valueOf(calculateAge(p.dob)));
                    } catch (Exception e) {
                        binding.etAge.setText("30");
                    }
                } else {
                    binding.etAge.setText("30");
                }
                
                if (p.bloodGroup != null && !p.bloodGroup.isEmpty()) {
                    binding.spinnerBloodGroup.setText(p.bloodGroup, false);
                } else {
                    binding.spinnerBloodGroup.setText("O+", false);
                }
                break;
            }
        }
        validateForm();
    }

    private int calculateAge(String dob) {
        // Simplified age calculation from YYYY-MM-DD or similar
        try {
            String yearStr = dob.contains("-") ? dob.split("-")[0] : dob.split("/")[0];
            int birthYear = Integer.parseInt(yearStr);
            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
            return currentYear - birthYear;
        } catch (Exception e) {
            return 30;
        }
    }

    private void validateForm() {
        boolean isValid = selectedPatientId != null 
                && !binding.etName.getText().toString().trim().isEmpty()
                && !binding.etAge.getText().toString().trim().isEmpty();
        
        binding.btnInitialize.setEnabled(isValid);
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
        if (isInitMode && (NfcAdapter.ACTION_TAG_DISCOVERED.equals(action) || 
                          NfcAdapter.ACTION_NDEF_DISCOVERED.equals(action) || 
                          NfcAdapter.ACTION_TECH_DISCOVERED.equals(action))) {
            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null) {
                performInitialization(tag);
            }
        }
    }

    private void performInitialization(Tag tag) {
        // 1. Authenticate with Master Key (Phase 7 Requirement)
        String masterKey = NFCKeyManager.getInstance(this).getMasterKey();
        if (masterKey == null) {
            Toast.makeText(this, "Master Key not available. Admin auth required.", Toast.LENGTH_SHORT).show();
            return;
        }

        Patient selectedPatient = null;
        for (Patient p : patientList) {
            if (String.valueOf(p.id).equals(selectedPatientId)) {
                selectedPatient = p;
                break;
            }
        }

        EmergencyData data;
        if (selectedPatient != null) {
            data = new EmergencyData(
                    DataValidator.sanitizeInput(binding.etName.getText().toString()),
                    Integer.parseInt(binding.etAge.getText().toString()),
                    selectedPatient.gender,
                    binding.spinnerBloodGroup.getText().toString(),
                    "",
                    "",
                    "Emergency Contact",
                    "0000000000",
                    selectedPatientId,
                    selectedPatient.email,
                    selectedPatient.phone,
                    "",
                    null
            );
        } else {
            data = new EmergencyData(
                    DataValidator.sanitizeInput(binding.etName.getText().toString()),
                    Integer.parseInt(binding.etAge.getText().toString()),
                    null,
                    binding.spinnerBloodGroup.getText().toString(),
                    "", // Allergies (can be empty on init)
                    "", // Recent operation
                    "Emergency Contact", // Placeholder
                    "0000000000", // Placeholder
                    selectedPatientId,
                    null,
                    null,
                    null,
                    null
            );
        }

        // Final validation
        DataValidator.ValidationResult validation = DataValidator.validateEmergencyData(data);
        if (!validation.isValid) {
            Toast.makeText(this, validation.message, Toast.LENGTH_LONG).show();
            return;
        }

        // 2. Setup DESFire application and write (Simplified for now)
        boolean success = NFCWriterHelper.writeEmergencyData(tag, data);
        playFeedback(success);
        hideProgress();
        
        if (success) {
            String cardId = bytesToHex(tag.getId());
            Toast.makeText(this, "Card initialized successfully!", Toast.LENGTH_LONG).show();
            AuditManager.getInstance(this).logOperation("INITIALIZE", cardId, selectedPatientId);
            isInitMode = false;
            finish();
        } else {
            Toast.makeText(this, "Initialization failed. Try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}