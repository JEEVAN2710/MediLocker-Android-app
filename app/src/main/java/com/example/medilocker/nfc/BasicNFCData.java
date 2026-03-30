package com.example.medilocker.nfc;

import java.io.Serializable;

public class BasicNFCData implements Serializable {
    public String name;
    public int age;
    public String bloodGroup;
    public String email;
    public String phone;
    public String patientId;

    public BasicNFCData() {}

    public BasicNFCData(String name, int age, String bloodGroup, String email, String phone, String patientId) {
        this.name = name;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.email = email;
        this.phone = phone;
        this.patientId = patientId;
    }

    @Override
    public String toString() {
        return "📱 BASIC NFC PROFILE 📱\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "Name: " + name + "\n" +
                "Age: " + age + " years\n" +
                "Blood Group: " + bloodGroup + "\n" +
                "Email: " + (email != null ? email : "N/A") + "\n" +
                "Phone: " + (phone != null ? phone : "N/A") + "\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "Patient ID: " + patientId;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getBloodGroup() { return bloodGroup; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPatientId() { return patientId; }
}
