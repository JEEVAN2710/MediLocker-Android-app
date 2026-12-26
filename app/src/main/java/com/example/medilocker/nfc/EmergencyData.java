package com.example.medilocker.nfc;

import java.io.Serializable;

public class EmergencyData implements Serializable {
    public String name;
    public int age;
    public String gender;
    public String bloodGroup;
    public String allergies;
    public String recentOperation;
    public String emergencyContactName;
    public String emergencyContactPhone;
    public String patientId;
    public String email;
    public String phone;
    public String address;
    public String photoUrl;

    public EmergencyData() {}

    public EmergencyData(String name, int age, String gender, String bloodGroup, String allergies, String recentOperation, String emergencyContactName, String emergencyContactPhone, String patientId, String email, String phone, String address, String photoUrl) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.allergies = allergies;
        this.recentOperation = recentOperation;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactPhone = emergencyContactPhone;
        this.patientId = patientId;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.photoUrl = photoUrl;
    }



    @Override
    public String toString() {
        return "━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "    MEDICAL INFORMATION    \n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "Name: " + name + "\n" +
                "Blood Type: " + bloodGroup + "\n" +
                "Email: " + (email != null ? email : "N/A") + "\n" +
                "Phone: " + (phone != null ? phone : "N/A") + "\n" +
                "Gender: " + (gender != null ? gender : "N/A") + "\n" +
                "Address: " + (address != null ? address : "N/A") + "\n" +
                "📷 Photo: " + (photoUrl != null ? photoUrl : "N/A") + "\n" +
                "Patient ID: " + patientId + "\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "Age: " + age + " years\n" +
                "⚠️ ALLERGIES: " + (allergies != null && !allergies.isEmpty() ? allergies : "None") + "\n" +
                "📋 Recent Operation: " + (recentOperation != null && !recentOperation.isEmpty() ? recentOperation : "None") + "\n" +
                "📞 Emergency Contact:\n" +
                (emergencyContactName != null ? emergencyContactName : "N/A") + "\n" +
                (emergencyContactPhone != null ? emergencyContactPhone : "N/A") + "\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━";
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getBloodGroup() { return bloodGroup; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAllergies() { return allergies; }
    public String getRecentOperation() { return recentOperation; }
    public String getEmergencyContactName() { return emergencyContactName; }
    public String getEmergencyContactPhone() { return emergencyContactPhone; }
    public String getPatientId() { return patientId; }
    public String getAddress() { return address; }
    public String getPhotoUrl() { return photoUrl; }
}