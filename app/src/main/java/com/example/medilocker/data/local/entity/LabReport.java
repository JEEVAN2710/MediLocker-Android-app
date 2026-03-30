package com.example.medilocker.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "lab_reports")
public class LabReport {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int patientId;
    public String testName;
    public String result;
    public String date;
    public String filePath; // for uploaded files
    public boolean isSynced;
}