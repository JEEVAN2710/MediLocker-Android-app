package com.example.medilocker.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "patients")
public class Patient {
    @PrimaryKey
    @NonNull
    @SerializedName("_id")
    public String id;
    public String name;
    public String email;
    public String phone;
    public String gender;
    public String dob;
    public String bloodGroup;
    public String allergies;
    public String emergencyContact;
    public String insurance;
    public boolean isSynced;
}