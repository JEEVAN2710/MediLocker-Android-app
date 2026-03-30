package com.example.medilocker.data.local.entity;

import com.google.gson.annotations.SerializedName;

public class UserInfo {
    @SerializedName("_id")
    private String id;
    
    @SerializedName("firstName")
    private String firstName;
    
    @SerializedName("lastName")
    private String lastName;
    
    private String email;
    private String role;
    
    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFullName() {
        if (firstName == null && lastName == null) return "Unknown";
        return (firstName != null ? firstName : "") + (lastName != null ? " " + lastName : "");
    }
}
