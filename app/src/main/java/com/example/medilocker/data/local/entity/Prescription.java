package com.example.medilocker.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "prescriptions")
public class Prescription {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int patientId;
    public String medication;
    public String dosage;
    public String frequency;
    public String duration;
    public String prescribedDate;
    public boolean isSynced;
}