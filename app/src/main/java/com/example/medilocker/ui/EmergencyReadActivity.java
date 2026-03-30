package com.example.medilocker.ui;

import android.os.Bundle;
import androidx.annotation.Nullable;

/**
 * Alias for DisplayEmergencyDataActivity specifically for emergency scenarios.
 */
public class EmergencyReadActivity extends DisplayEmergencyDataActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("EMERGENCY READ");
        }
    }
}
