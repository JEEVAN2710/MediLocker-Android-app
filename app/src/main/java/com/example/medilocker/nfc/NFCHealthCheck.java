package com.example.medilocker.nfc;

import android.content.Context;
import android.nfc.NfcAdapter;
import android.nfc.NfcManager;
import android.util.Log;

public class NFCHealthCheck {
    private static final String TAG = "NFCHealthCheck";

    public static void checkHealth(Context context) {
        NfcManager manager = (NfcManager) context.getSystemService(Context.NFC_SERVICE);
        NfcAdapter adapter = manager.getDefaultAdapter();

        if (adapter == null) {
            Log.w(TAG, "NFC Hardware not available on this device");
            return;
        }

        Log.i(TAG, "NFC Hardware: Available");
        Log.i(TAG, "NFC Enabled: " + adapter.isEnabled());
        
        // Log basic tech support (Android handles this mostly)
        // IsoDep is required for DESFire
        Log.i(TAG, "Checking for IsoDep support...");
    }

    public static boolean isNFCAvailable(Context context) {
        NfcAdapter adapter = NfcAdapter.getDefaultAdapter(context);
        return adapter != null;
    }

    public static boolean isNFCEnabled(Context context) {
        NfcAdapter adapter = NfcAdapter.getDefaultAdapter(context);
        return adapter != null && adapter.isEnabled();
    }
}
