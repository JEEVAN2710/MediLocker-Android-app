package com.example.medilocker.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

@Entity(tableName = "medical_records")
public class MedicalRecord {
    @PrimaryKey
    @NonNull
    @SerializedName("_id")
    private String id;
    
    @ColumnInfo(name = "patientId")
    private String localPatientId;

    @SerializedName("patientId")
    private PatientInfo patient;  // NOT String patientId for Gson!
    
    @SerializedName("createdBy")
    private UserInfo createdBy;  // Also an object!
    
    private String role;
    private String title;
    private String description;
    private String recordType;
    
    @SerializedName("files")
    private List<RecordFile> files = new ArrayList<>();
    
    @SerializedName("isShared")
    private boolean shared;
    
    @SerializedName("sharedWith")
    private List<String> sharedWith = new ArrayList<>();
    
    private String createdAt;
    private String updatedAt;

    // Fields from original that might be needed
    public String patientEmail;
    public String fileUrl;
    public String diagnosis;
    public String treatment;
    public boolean isSynced;
    public boolean isSharedWithMe;

    public String getLocalPatientId() {
        return localPatientId;
    }

    public void setLocalPatientId(String localPatientId) {
        this.localPatientId = localPatientId;
    }

    public String getPatientId() {
        if (localPatientId != null) return localPatientId;
        return patient != null ? patient.getId() : null;
    }

    public void setPatientId(String patientId) {
        this.localPatientId = patientId;
    }
    
    public String getPatientName() {
        if (patient != null) {
            String first = patient.getFirstName() != null ? patient.getFirstName() : "";
            String last = patient.getLastName() != null ? patient.getLastName() : "";
            return (first + " " + last).trim();
        }
        return "Unknown";
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public PatientInfo getPatient() { return patient; }
    public void setPatient(PatientInfo patient) { this.patient = patient; }

    public UserInfo getCreatedBy() { return createdBy; }
    public void setCreatedBy(UserInfo createdBy) { this.createdBy = createdBy; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getRecordType() { return recordType; }
    public void setRecordType(String recordType) { this.recordType = recordType; }

    public List<RecordFile> getFiles() { return files; }
    public void setFiles(List<RecordFile> files) { this.files = files; }

    public boolean isShared() { return shared; }
    public void setShared(boolean shared) { this.shared = shared; }

    public List<String> getSharedWith() { return sharedWith; }
    public void setSharedWith(List<String> sharedWith) { this.sharedWith = sharedWith; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
