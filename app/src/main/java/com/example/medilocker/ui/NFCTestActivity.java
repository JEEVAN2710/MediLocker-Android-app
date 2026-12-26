package com.example.medilocker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.Nullable;
import com.example.medilocker.databinding.ActivityNfcTestBinding;
import com.example.medilocker.nfc.EmergencyData;

public class NFCTestActivity extends BaseActivity {

    private ActivityNfcTestBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNfcTestBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        binding.btnSimulateReadSuccess.setOnClickListener(v -> {
            EmergencyData data = new EmergencyData(
                    "Test Patient", 25, "Male", "B+", "Peanuts", "None", 
                    "Jane Doe", "1234567890", "TEST_P001", "test@example.com", "9876543210", "", null
            );
            Intent intent = new Intent(this, DisplayEmergencyDataActivity.class);
            intent.putExtra("emergency_data", data);
            startActivity(intent);
        });

        binding.btnSimulateTagLost.setOnClickListener(v -> {
            Toast.makeText(this, "Card removed too quickly. Please tap again.", Toast.LENGTH_LONG).show();
        });

        binding.btnSimulateAuthFail.setOnClickListener(v -> {
            Toast.makeText(this, "Authentication failed. Incorrect key or insufficient permissions.", Toast.LENGTH_LONG).show();
        });

        binding.btnSimulateWriteSuccess.setOnClickListener(v -> {
            Toast.makeText(this, "Card updated successfully! (SIMULATED)", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
