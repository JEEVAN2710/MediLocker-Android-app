package com.example.medilocker.data.remote.api;

import com.example.medilocker.data.local.entity.MedicalRecord;
import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface MedicalRecordsApi {
    class ShareRequest {
        public String shareWithEmail;
        public int expiresIn; // Hours
        public String userId;
        public String expiryDate;
    }

    class QRShareResponse {
        @SerializedName("token")
        public String token;

        @SerializedName("shareLink")
        public String shareLink;

        public String expiresAt;
        public boolean success;
    }

    class RecordsResponse {
        public List<MedicalRecord> records;
        public Object pagination;
    }

    class SharedRecordsResponse {
        public List<MedicalRecord> records;
        public String patientName;
        public String expiresAt;
    }

    class EligibilityResponse {
        public boolean success;
        public boolean canUpload;
        public String expiresAt;
        public int daysRemaining;
        public String registrationDate;
        public String message;
    }

    class FileUploadResponse {
        public String key;
        public String filename;
        public String contentType;
        public long size;
    }

    @GET("records/my-records")
    Call<BaseApiResponse<RecordsResponse>> getMyRecordsCreated();

    @POST("records")
    Call<BaseApiResponse<MedicalRecord>> createMedicalRecord(@Body MedicalRecord record);

    @Multipart
    @POST("records")
    Call<BaseApiResponse<MedicalRecord>> createRecord(
        @Part("patientEmail") RequestBody patientEmail,
        @Part("title") RequestBody title,
        @Part("description") RequestBody description,
        @Part("recordType") RequestBody recordType,
        @Part MultipartBody.Part file
    );

    @GET("records/{patientId}")
    Call<BaseApiResponse<RecordsResponse>> getPatientRecords(@Path("patientId") String patientId);

    @GET("records/shared-with-me")
    Call<BaseApiResponse<RecordsResponse>> listSharedWithMe();

    @GET("records/view/{recordId}")
    Call<BaseApiResponse<MedicalRecord>> getMedicalRecord(@Path("recordId") String recordId);

    @POST("records/{recordId}/share")
    Call<BaseApiResponse<Void>> shareRecord(@Path("recordId") String recordId, @Body ShareRequest request);

    @POST("records/share-all")
    Call<BaseApiResponse<QRShareResponse>> generateQRShareLink(@Body Map<String, String> request);

    @GET("records/shared/all/{token}")
    Call<BaseApiResponse<SharedRecordsResponse>> getRecordsByShareToken(@Path("token") String token);

    @DELETE("records/{recordId}")
    Call<BaseApiResponse<Void>> deleteMedicalRecord(@Path("recordId") String recordId);

    @GET("records/upload-eligibility")
    Call<EligibilityResponse> checkUploadEligibility();

    @Multipart
    @POST("upload/upload")
    Call<BaseApiResponse<FileUploadResponse>> uploadFile(@Part MultipartBody.Part file);

    @Multipart
    @POST("records/{recordId}/files")
    Call<BaseApiResponse<MedicalRecord>> addFileToRecord(
        @Path("recordId") String recordId,
        @Part MultipartBody.Part file
    );

    @GET("upload/download/{fileKey}")
    Call<okhttp3.ResponseBody> downloadFile(@Path(value = "fileKey", encoded = true) String fileKey);
}
