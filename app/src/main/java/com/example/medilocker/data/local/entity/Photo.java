package com.example.medilocker.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "photos")
public class Photo {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String path;       // absolute path in internal storage
    public String createdAt;  // ISO-8601 string
    public boolean isSynced;  // pending sync flag
}