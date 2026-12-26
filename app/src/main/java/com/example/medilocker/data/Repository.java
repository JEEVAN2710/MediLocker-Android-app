package com.example.medilocker.data;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.medilocker.data.local.AppDatabase;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.data.local.dao.MedicalRecordDao;
import com.example.medilocker.data.local.dao.PatientDao;
import com.example.medilocker.data.local.entity.MedicalRecord;
import com.example.medilocker.data.local.entity.Patient;
import com.example.medilocker.data.remote.ApiClient;
import com.example.medilocker.data.remote.api.AccessRequestsApi;
import com.example.medilocker.data.remote.api.AdminApi;
import com.example.medilocker.data.remote.api.AuthApi;
import com.example.medilocker.data.remote.api.BaseApiResponse;
import com.example.medilocker.data.remote.api.MedicalRecordsApi;
import com.example.medilocker.data.remote.api.PatientsApi;
import com.example.medilocker.data.remote.api.QRApi;
import com.example.medilocker.data.remote.api.UserManagementApi;
import com.example.medilocker.data.remote.api.UtilityApi;

import java.io.IOException;
import java.util.List;

import retrofit2.Response;

/**
 * Repository mediates between Retrofit (remote) and Room (local) and exposes LiveData.
 */
public class Repository {
    private final Context context;
    private final AppDatabase db;
    private final PatientsApi patientsApi;
    private final MedicalRecordsApi recordsApi;
    private final AuthApi authApi;
    private final AccessRequestsApi accessRequestsApi;
    private final UserManagementApi userManagementApi;
    private final AdminApi adminApi;
    private final UtilityApi utilityApi;
    private final QRApi qrApi;

    public Repository(Context context) {
        this.context = context.getApplicationContext();
        this.db = AppDatabase.getInstance(this.context);
        this.patientsApi = ApiClient.get(this.context).create(PatientsApi.class);
        this.recordsApi = ApiClient.get(this.context).create(MedicalRecordsApi.class);
        this.authApi = ApiClient.get(this.context).create(AuthApi.class);
        this.accessRequestsApi = ApiClient.get(this.context).create(AccessRequestsApi.class);
        this.userManagementApi = ApiClient.get(this.context).create(UserManagementApi.class);
        this.adminApi = ApiClient.get(this.context).create(AdminApi.class);
        this.utilityApi = ApiClient.get(this.context).create(UtilityApi.class);
        this.qrApi = ApiClient.get(this.context).create(QRApi.class);
    }

    // API Accessors
    public AuthApi auth() { return authApi; }
    public PatientsApi patientsApi() { return patientsApi; }
    public MedicalRecordsApi records() { return recordsApi; }
    public AccessRequestsApi accessRequests() { return accessRequestsApi; }
    public UserManagementApi userManagement() { return userManagementApi; }
    public AdminApi admin() { return adminApi; }
    public UtilityApi utility() { return utilityApi; }
    public QRApi qr() { return qrApi; }

    public void saveAuthDetails(String token, String refreshToken, AuthApi.UserProfile user) {
        SharedPrefManager spm = SharedPrefManager.getInstance(this.context);
        spm.saveAuthToken(token);
        spm.saveRefreshToken(refreshToken);
        spm.saveUser(user.id, user.getName(), user.email, user.role);
        if (user.profilePhotoUrl != null) {
            spm.saveProfilePhotoUrl(user.profilePhotoUrl);
        }
    }

    public void updateLocalUserProfile(AuthApi.UserProfile profile) {
        SharedPrefManager spm = SharedPrefManager.getInstance(this.context);
        spm.saveUser(profile.id, profile.getName(), profile.email, profile.role);
        if (profile.profilePhotoUrl != null) {
            spm.saveProfilePhotoUrl(profile.profilePhotoUrl);
        }
    }

    public AuthApi.UserProfile getUserProfileFromLocal(Context context) {
        SharedPrefManager spm = SharedPrefManager.getInstance(context);
        AuthApi.UserProfile user = new AuthApi.UserProfile();
        user.id = spm.getUserId();
        user.name = spm.getUserName();
        user.email = spm.getUserEmail();
        user.role = spm.getUserRole();
        user.profilePhotoUrl = spm.getProfilePhotoUrl();
        return user;
    }

    // Local LiveData for UI
    public LiveData<List<Patient>> observePatients() { return db.patientDao().getAll(); }
    public LiveData<Patient> getPatientById(String id) { return db.patientDao().getById(id); }
    public LiveData<List<MedicalRecord>> observeMedicalRecords() { return db.medicalRecordDao().getAll(); }
    public LiveData<List<MedicalRecord>> observeSharedRecords() { return db.medicalRecordDao().getSharedWithMe(); }

    public LiveData<MedicalRecord> observeRecordById(String recordId) {
        return db.medicalRecordDao().getById(recordId);
    }

    public LiveData<List<MedicalRecord>> searchRecords(String query) {
        return db.medicalRecordDao().search(query);
    }

    public LiveData<List<MedicalRecord>> searchSharedRecords(String query) {
        return db.medicalRecordDao().searchShared(query);
    }

    public static class SyncResult {
        public boolean success;
        public String error;
        public SyncResult(boolean success, String error) {
            this.success = success;
            this.error = error;
        }
    }

    // Sync from backend → Room
    public boolean syncAllFromRemote() throws IOException {
        SyncResult result = syncAllFromRemoteDetailed();
        return result.success;
    }

    public SyncResult syncAllFromRemoteDetailed() throws IOException {
        android.util.Log.d("Repository", "Starting syncAllFromRemote...");
        PatientDao pDao = db.patientDao();
        MedicalRecordDao mDao = db.medicalRecordDao();
        SharedPrefManager spm = SharedPrefManager.getInstance(this.context);
        String role = spm.getUserRole();
        android.util.Log.d("Repository", "User role: " + role);
        
        Response<BaseApiResponse<MedicalRecordsApi.RecordsResponse>> mRes = recordsApi.getMyRecordsCreated().execute();
        
        if (mRes.isSuccessful() && mRes.body() != null && mRes.body().success) {
            BaseApiResponse<MedicalRecordsApi.RecordsResponse> body = mRes.body();
            android.util.Log.d("Repository", "Records sync success: " + body.success);
            MedicalRecordsApi.RecordsResponse data = body.data;
            if (data != null && data.records != null) {
                List<MedicalRecord> records = data.records;
                android.util.Log.d("Repository", "Fetched " + records.size() + " medical records");
                for (MedicalRecord r : records) {
                    r.isSharedWithMe = false;
                    r.isSynced = true;
                    if (r.getPatient() != null && r.getPatient().getId() != null) {
                        r.setPatientId(r.getPatient().getId());
                    }
                }
                mDao.insertAll(records);
            } else {
                android.util.Log.w("Repository", "No records found in response. Data null? " + (data == null));
            }
        } else {
            android.util.Log.e("Repository", "Failed to fetch records: " + mRes.code());
            if (mRes.errorBody() != null) {
                try {
                    android.util.Log.e("Repository", "Error body: " + mRes.errorBody().string());
                } catch (IOException ignored) {}
            }
            if (mRes.code() == 401) { return new SyncResult(false, "Authentication failed"); }
            return new SyncResult(false, "Failed to fetch records");
        }

        // Fetch shared records for everyone
        android.util.Log.d("Repository", "Fetching shared records using /records/shared-with-me");
        String sharedRecordsError = null;
        Response<BaseApiResponse<MedicalRecordsApi.RecordsResponse>> sRes = recordsApi.listSharedWithMe().execute();
        if (sRes.isSuccessful() && sRes.body() != null && sRes.body().success) {
            MedicalRecordsApi.RecordsResponse data = sRes.body().data;
            if (data != null && data.records != null) {
                List<MedicalRecord> shared = data.records;
                android.util.Log.d("Repository", "Fetched " + shared.size() + " shared records");
                for (MedicalRecord r : shared) {
                    r.isSharedWithMe = true;
                    r.isSynced = true;
                    if (r.getPatient() != null && r.getPatient().getId() != null) {
                        r.setPatientId(r.getPatient().getId());
                    }
                }
                mDao.insertAll(shared);
            }
        } else {
            android.util.Log.e("Repository", "Failed to fetch shared records: " + sRes.code());
            if (sRes.code() == 401) { 
                return new SyncResult(false, "Authentication failed");
            }
            sharedRecordsError = "Could not load shared records (Server error: " + sRes.code() + ")";
        }

        return new SyncResult(true, sharedRecordsError);
    }

    public void deleteRecord(String recordId) throws IOException {
        Response<BaseApiResponse<Void>> res = recordsApi.deleteMedicalRecord(recordId).execute();
        if (res.isSuccessful() && (res.body() == null || res.body().success)) {
            db.medicalRecordDao().deleteById(recordId);
        }
    }

    public void insertPatients(List<Patient> patients) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            db.patientDao().insertAll(patients);
        });
    }

    // Push pending local → backend
    public void pushPendingToRemote() throws IOException {
        MedicalRecordDao mDao = db.medicalRecordDao();
        List<MedicalRecord> pending = mDao.getPendingSync();
        for (MedicalRecord record : pending) {
            retrofit2.Response<com.example.medilocker.data.remote.api.BaseApiResponse<MedicalRecord>> res = recordsApi.createMedicalRecord(record).execute();
            if (res.isSuccessful() && res.body() != null && res.body().success) {
                MedicalRecord synced = res.body().data;
                if (synced != null) {
                    synced.isSynced = true;
                    mDao.update(synced);
                }
            }
        }
    }
}