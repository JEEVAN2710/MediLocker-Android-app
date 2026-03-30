package com.example.medilocker.ui;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.example.medilocker.R;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.data.remote.NetworkUtils;
import com.example.medilocker.ui.auth.LoginActivity;
import com.google.android.material.snackbar.Snackbar;

public abstract class BaseActivity extends AppCompatActivity {

    public static final String ACTION_LOGOUT = "com.example.medilocker.ACTION_LOGOUT";

    protected boolean isNetworkAvailable() {
        return NetworkUtils.isNetworkAvailable(this);
    }

    protected void handleNoNetwork() {
        showError("No internet connection. Please check your network settings.", null);
    }

    protected void showError(String message, android.view.View.OnClickListener retryListener) {
        android.view.View view = findViewById(android.R.id.content);
        if (view != null && message != null) {
            Snackbar snackbar = Snackbar.make(view, message, Snackbar.LENGTH_LONG);
            if (retryListener != null) {
                snackbar.setAction("Retry", retryListener);
            }
            snackbar.show();
        }
    }

    private final BroadcastReceiver logoutReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (ACTION_LOGOUT.equals(intent.getAction())) {
                logout();
            }
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
    }

    protected void applyEdgeToEdge(View view) {
        if (view == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            if (v.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams) {
                android.view.ViewGroup.MarginLayoutParams lp = (android.view.ViewGroup.MarginLayoutParams) v.getLayoutParams();
                lp.leftMargin = systemBars.left;
                lp.topMargin = systemBars.top;
                lp.rightMargin = systemBars.right;
                lp.bottomMargin = systemBars.bottom;
                v.setLayoutParams(lp);
                return WindowInsetsCompat.CONSUMED;
            } else {
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return windowInsets;
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.action_nfc_status) {
            checkNfcStatus();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    protected void updateNfcStatus(android.view.Menu menu) {
        MenuItem nfcItem = menu.findItem(R.id.action_nfc_status);
        if (nfcItem != null) {
            com.example.medilocker.nfc.NFCManager nfcManager = new com.example.medilocker.nfc.NFCManager(this);
            if (!nfcManager.isNfcSupported()) {
                nfcItem.setIconTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.GRAY));
            } else if (nfcManager.isNfcEnabled()) {
                nfcItem.setIconTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4CAF50"))); // Green
            } else {
                nfcItem.setIconTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.RED));
            }
        }
    }

    protected void showNfcStatusDetails() {
        com.example.medilocker.nfc.NFCManager nfcManager = new com.example.medilocker.nfc.NFCManager(this);
        String status;
        if (!nfcManager.isNfcSupported()) {
            status = "NFC Hardware not found on this device.";
        } else if (!nfcManager.isNfcEnabled()) {
            status = "NFC is disabled. Please enable it in Settings.";
        } else {
            status = "NFC is enabled and ready to use.";
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("NFC Status")
                .setMessage(status)
                .setPositiveButton("OK", null)
                .show();
    }

    protected void checkNfcStatus() {
        com.example.medilocker.nfc.NFCManager nfcManager = new com.example.medilocker.nfc.NFCManager(this);
        if (!nfcManager.isNfcSupported()) {
            showError("NFC is not supported on this device.", null);
        } else if (!nfcManager.isNfcEnabled()) {
            nfcManager.showEnableNfcDialog(this);
        } else {
            Snackbar.make(findViewById(android.R.id.content), "NFC is enabled and ready", Snackbar.LENGTH_SHORT).show();
        }
    }

    protected boolean checkNfcAvailability() {
        com.example.medilocker.nfc.NFCManager nfcManager = new com.example.medilocker.nfc.NFCManager(this);
        if (!nfcManager.isNfcSupported()) {
            android.widget.Toast.makeText(this, "NFC is not available on this device", android.widget.Toast.LENGTH_LONG).show();
            return false;
        }
        if (!nfcManager.isNfcEnabled()) {
            android.widget.Toast.makeText(this, "Please enable NFC in Settings", android.widget.Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }

    @Override
    public void startActivity(Intent intent) {
        super.startActivity(intent);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, R.anim.slide_in_right, R.anim.slide_out_left);
        } else {
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        }
    }

    @Override
    public void finish() {
        super.finish();
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, R.anim.slide_in_left, R.anim.slide_out_right);
        } else {
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocalBroadcastManager.getInstance(this).registerReceiver(logoutReceiver, new IntentFilter(ACTION_LOGOUT));
    }

    @Override
    protected void onStop() {
        super.onStop();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(logoutReceiver);
    }

    protected void logout() {
        // Clear NFC keys from memory
        com.example.medilocker.nfc.NFCKeyManager.getInstance(this).clearKeys();
        
        // Clear local database to prevent records leaking between users
        new Thread(() -> {
            try {
                com.example.medilocker.data.local.AppDatabase.getInstance(this).clearAllTables();
            } catch (Exception e) {
                android.util.Log.e("BaseActivity", "Failed to clear local DB on logout", e);
            }
        }).start();
        
        SharedPrefManager.getInstance(this).clear();
        
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    protected void playFeedback(boolean success) {
        // Haptic feedback
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null) {
            if (success) {
                vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(VibrationEffect.createWaveform(new long[]{0, 100, 50, 100}, -1));
            }
        }

        // Sound feedback
        try {
            ToneGenerator toneGen = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100);
            if (success) {
                toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 200);
            } else {
                toneGen.startTone(ToneGenerator.TONE_PROP_NACK, 500);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
