package com.example.medilocker.ui;

import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.medilocker.R;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.nfc.AuditManager;
import com.example.medilocker.nfc.EmergencyData;
import com.example.medilocker.nfc.NFCReaderHelper;

public class PatientDetailsActivity extends AppCompatActivity {

    private TextView tvPatientName, tvPatientAge, tvPatientBloodGroup, tvPatientEmail, tvPatientPhone;
    private TextView tvPatientAllergies, tvPatientRecentOperation, tvEmergencyContactName, tvEmergencyContactPhone;
    private Button btnClose;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_details);

        sharedPrefManager = SharedPrefManager.getInstance(this);
        
        tvPatientName = findViewById(R.id.tvPatientName);
        tvPatientAge = findViewById(R.id.tvPatientAge);
        tvPatientBloodGroup = findViewById(R.id.tvPatientBloodGroup);
        tvPatientEmail = findViewById(R.id.tvPatientEmail);
        tvPatientPhone = findViewById(R.id.tvPatientPhone);
        tvPatientAllergies = findViewById(R.id.tvPatientAllergies);
        tvPatientRecentOperation = findViewById(R.id.tvPatientRecentOperation);
        tvEmergencyContactName = findViewById(R.id.tvEmergencyContactName);
        tvEmergencyContactPhone = findViewById(R.id.tvEmergencyContactPhone);
        btnClose = findViewById(R.id.btnClose);

        btnClose.setOnClickListener(v -> finish());

        handleIntent(getIntent());
    }

    private void handleIntent(android.content.Intent intent) {
        String action = intent.getAction();
        String currentUserId = sharedPrefManager.getUserId();
        String currentUserRole = sharedPrefManager.getUserRole();
        
        if (NfcAdapter.ACTION_TAG_DISCOVERED.equals(action)
                || NfcAdapter.ACTION_TECH_DISCOVERED.equals(action)
                || NfcAdapter.ACTION_NDEF_DISCOVERED.equals(action)) {
            
            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null) {
                EmergencyData data = NFCReaderHelper.readEmergencyData(tag);
                if (data != null) {
                    // Check authorization only if logged in
                    if (currentUserId != null && currentUserRole != null) {
                        if ("patient".equals(currentUserRole) && !currentUserId.equals(data.patientId)) {
                            Toast.makeText(this, "Unauthorized: You can only read your own NFC card", Toast.LENGTH_LONG).show();
                            AuditManager.getInstance(this).logOperation("NFC_READ_BLOCKED", "UNAUTHORIZED", data.patientId);
                            finish();
                            return;
                        }
                        AuditManager.getInstance(this).logOperation("NFC_EMERGENCY_READ", currentUserId, data.patientId != null ? data.patientId : "UNKNOWN");
                    } else {
                        // Unauthenticated view
                        AuditManager.getInstance(this).logOperation("NFC_EMERGENCY_READ", "UNAUTHENTICATED", data.patientId != null ? data.patientId : "UNKNOWN");
                    }
                    displayData(data);
                } else {
                    Toast.makeText(this, "Failed to read data from card", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (intent.hasExtra("emergency_data")) {
            EmergencyData data = (EmergencyData) intent.getSerializableExtra("emergency_data");
            if (data != null) {
                if (currentUserId != null && currentUserRole != null) {
                    if ("patient".equals(currentUserRole) && !currentUserId.equals(data.patientId)) {
                        Toast.makeText(this, "Unauthorized: You can only view your own patient details", Toast.LENGTH_LONG).show();
                        AuditManager.getInstance(this).logOperation("PATIENT_DETAILS_BLOCKED", "UNAUTHORIZED", data.patientId);
                        finish();
                        return;
                    }
                    AuditManager.getInstance(this).logOperation("PATIENT_DETAILS_VIEW", currentUserId, data.patientId);
                } else {
                    AuditManager.getInstance(this).logOperation("PATIENT_DETAILS_VIEW", "UNAUTHENTICATED", data.patientId != null ? data.patientId : "UNKNOWN");
                }
                displayData(data);
            }
        }
    }

    private void displayData(EmergencyData data) {
        tvPatientName.setText(data.name != null ? data.name : "N/A");
        tvPatientAge.setText(data.age > 0 ? String.valueOf(data.age) : "N/A");
        tvPatientBloodGroup.setText(data.bloodGroup != null ? data.bloodGroup : "N/A");
        tvPatientEmail.setText(data.email != null && !data.email.isEmpty() ? data.email : "N/A");
        tvPatientPhone.setText(data.phone != null && !data.phone.isEmpty() ? data.phone : "N/A");
        tvPatientAllergies.setText(data.allergies != null && !data.allergies.isEmpty() ? data.allergies : "None");
        tvPatientRecentOperation.setText(data.recentOperation != null && !data.recentOperation.isEmpty() ? data.recentOperation : "None");
        tvEmergencyContactName.setText(data.emergencyContactName != null && !data.emergencyContactName.isEmpty() ? data.emergencyContactName : "N/A");
        tvEmergencyContactPhone.setText(data.emergencyContactPhone != null && !data.emergencyContactPhone.isEmpty() ? data.emergencyContactPhone : "N/A");
    }
}
