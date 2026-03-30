package com.example.medilocker.data.local.entity;

import com.google.gson.annotations.SerializedName;

public class RecordFile {
    private String key;  // This is the file path/key for backend proxy
    private String filename;
    
    @SerializedName("contentType")
    private String contentType;
    
    private long size;
    
    @SerializedName("uploadedAt")
    private String uploadedAt;
    
    @SerializedName("_id")
    private String id;
    
    // Getters and setters
    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    
    public long getSize() { return size; }
    public void setSize(long size) { this.size = size; }
    
    public String getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(String uploadedAt) { this.uploadedAt = uploadedAt; }
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}
