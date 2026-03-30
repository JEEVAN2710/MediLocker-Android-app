package com.example.medilocker.nfc;

import android.content.Context;
import android.util.Log;

import java.io.IOException;

import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.data.remote.ApiClient;
import com.example.medilocker.data.remote.api.NFCKeyService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NFCKeyManager {
    private static final String TAG = "NFCKeyManager";
    private static volatile NFCKeyManager instance;
    private final Context context;

    private String masterKey = "00000000000000000000000000000000";
    private String writeKey = "00000000000000000000000000000000";

    private NFCKeyManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public static NFCKeyManager getInstance(Context context) {
        if (instance == null) {
            synchronized (NFCKeyManager.class) {
                if (instance == null) {
                    instance = new NFCKeyManager(context);
                }
            }
        }
        return instance;
    }

    public void fetchKeys(final KeyCallback callback) {
        // NFC writes must work fully offline — removed network call to /api/nfc/get-write-key
        Log.d(TAG, "Offline mode: using default security keys");
        if (callback != null) {
            callback.onSuccess();
        }
    }

    public String getMasterKey() {
        return masterKey;
    }

    public String getWriteKey() {
        return writeKey;
    }

    public boolean hasWritePermission() {
        return writeKey != null;
    }

    public boolean hasMasterPermission() {
        return masterKey != null;
    }

    public void clearKeys() {
        masterKey = null;
        writeKey = null;
    }

    public interface KeyCallback {
        void onSuccess();
        void onError(String error);
    }
}