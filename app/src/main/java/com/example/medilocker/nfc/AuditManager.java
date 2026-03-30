package com.example.medilocker.nfc;

import android.content.Context;
import android.util.Log;

import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.data.remote.ApiClient;
import com.example.medilocker.data.remote.api.AuditService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuditManager {
    private static final String TAG = "AuditManager";
    private static AuditManager instance;
    private final AuditService auditService;
    private final SharedPrefManager prefManager;

    private AuditManager(Context context) {
        this.auditService = ApiClient.get(context).create(AuditService.class);
        this.prefManager = SharedPrefManager.getInstance(context);
    }

    public static synchronized AuditManager getInstance(Context context) {
        if (instance == null) {
            instance = new AuditManager(context);
        }
        return instance;
    }

    public void logOperation(String operation, String cardId, String patientId) {
        String userId = prefManager.getUserId();
        if (userId == null) return;

        AuditService.AuditRequest request = new AuditService.AuditRequest(
                userId, operation, cardId, patientId, System.currentTimeMillis()
        );

        auditService.logNFCOperation(request).enqueue(new Callback<AuditService.AuditResponse>() {
            @Override
            public void onResponse(Call<AuditService.AuditResponse> call, Response<AuditService.AuditResponse> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Audit log sent successfully: " + operation);
                } else {
                    Log.e(TAG, "Failed to send audit log: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<AuditService.AuditResponse> call, Throwable t) {
                Log.e(TAG, "Error sending audit log", t);
            }
        });
    }
}
