package com.example.medilocker.nfc;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.provider.Settings;

public class NFCManager {

    private final NfcAdapter nfcAdapter;
    private final Context context;

    public NFCManager(Context context) {
        this.context = context;
        this.nfcAdapter = NfcAdapter.getDefaultAdapter(context);
    }

    /**
     * Checks if the device supports NFC.
     * @return true if NFC is supported, false otherwise.
     */
    public boolean isNfcSupported() {
        return nfcAdapter != null;
    }

    /**
     * Checks if NFC is enabled on the device.
     * @return true if NFC is enabled, false otherwise.
     */
    public boolean isNfcEnabled() {
        return nfcAdapter != null && nfcAdapter.isEnabled();
    }

    /**
     * Shows a dialog to the user to enable NFC in the system settings.
     * @param activity The current activity.
     */
    public void showEnableNfcDialog(final Activity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("NFC is Disabled");
        builder.setMessage("This app requires NFC to be enabled. Do you want to enable it now?");
        builder.setPositiveButton("Settings", (dialog, which) -> {
            activity.startActivity(new Intent(Settings.ACTION_NFC_SETTINGS));
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    /**
     * Gets the NFC adapter.
     * @return The NfcAdapter instance.
     */
    public NfcAdapter getNfcAdapter() {
        return nfcAdapter;
    }
}