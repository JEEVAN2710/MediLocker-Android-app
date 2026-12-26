package com.example.medilocker.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

/**
 * SharedPrefManager handles all local storage for the app session and tokens.
 * Replaces AuthTokenStore and SessionManager.
 */
public class SharedPrefManager {
    private static final String PREF_NAME = "medilocker_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_PROFILE_PHOTO_URL = "profile_photo_url";
    private static final String KEY_NFC_GUIDANCE_SHOWN = "nfc_guidance_shown";
    
    private static final String KEY_EMERGENCY_NAME = "emergency_name";
    private static final String KEY_EMERGENCY_AGE = "emergency_age";
    private static final String KEY_EMERGENCY_GENDER = "emergency_gender";
    private static final String KEY_EMERGENCY_BLOOD_GROUP = "emergency_blood_group";
    private static final String KEY_EMERGENCY_EMAIL = "emergency_email";
    private static final String KEY_EMERGENCY_PHONE = "emergency_phone";
    private static final String KEY_EMERGENCY_ALLERGIES = "emergency_allergies";
    private static final String KEY_EMERGENCY_RECENT_OPERATION = "emergency_recent_operation";
    private static final String KEY_EMERGENCY_CONTACT_NAME = "emergency_contact_name";
    private static final String KEY_EMERGENCY_CONTACT_PHONE = "emergency_contact_phone";
    private static final String KEY_EMERGENCY_ADDRESS = "emergency_address";
    
    private static final String KEY_NFC_PROFILE_NAME = "nfc_profile_name";
    private static final String KEY_NFC_PROFILE_AGE = "nfc_profile_age";
    private static final String KEY_NFC_PROFILE_GENDER = "nfc_profile_gender";
    private static final String KEY_NFC_PROFILE_BLOOD_GROUP = "nfc_profile_blood_group";
    private static final String KEY_NFC_PROFILE_EMAIL = "nfc_profile_email";
    private static final String KEY_NFC_PROFILE_PHONE = "nfc_profile_phone";

    private static volatile SharedPrefManager instance;
    private final SharedPreferences prefs;

    private SharedPrefManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            synchronized (SharedPrefManager.class) {
                if (instance == null) {
                    instance = new SharedPrefManager(context);
                }
            }
        }
        return instance;
    }

    public void saveAuthToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    public String getAuthToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public void saveRefreshToken(String token) {
        prefs.edit().putString(KEY_REFRESH_TOKEN, token).apply();
    }

    public String getRefreshToken() {
        return prefs.getString(KEY_REFRESH_TOKEN, null);
    }

    public void saveUser(String id, String name, String email, String role) {
        prefs.edit()
                .putString(KEY_USER_ID, id)
                .putString(KEY_USER_NAME, name)
                .putString(KEY_USER_EMAIL, email)
                .putString(KEY_USER_ROLE, role)
                .apply();
    }

    @Nullable
    public String getUserRole() {
        return prefs.getString(KEY_USER_ROLE, null);
    }

    @Nullable
    public String getUserId() {
        return prefs.getString(KEY_USER_ID, null);
    }

    @Nullable
    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, null);
    }

    @Nullable
    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, null);
    }

    public void saveProfilePhotoUrl(String url) {
        prefs.edit().putString(KEY_PROFILE_PHOTO_URL, url).apply();
    }

    @Nullable
    public String getProfilePhotoUrl() {
        return prefs.getString(KEY_PROFILE_PHOTO_URL, null);
    }

    public boolean isLoggedIn() {
        return getAuthToken() != null;
    }

    public void setNfcGuidanceShown(boolean shown) {
        prefs.edit().putBoolean(KEY_NFC_GUIDANCE_SHOWN, shown).apply();
    }

    public boolean isNfcGuidanceShown() {
        return prefs.getBoolean(KEY_NFC_GUIDANCE_SHOWN, false);
    }

    public void saveEmergencyDetails(String name, int age, String gender, String bloodGroup, String email, 
                                     String phone, String allergies, String recentOperation, 
                                     String emergencyContactName, String emergencyContactPhone, String address) {
        prefs.edit()
                .putString(KEY_EMERGENCY_NAME, name)
                .putInt(KEY_EMERGENCY_AGE, age)
                .putString(KEY_EMERGENCY_GENDER, gender)
                .putString(KEY_EMERGENCY_BLOOD_GROUP, bloodGroup)
                .putString(KEY_EMERGENCY_EMAIL, email)
                .putString(KEY_EMERGENCY_PHONE, phone)
                .putString(KEY_EMERGENCY_ALLERGIES, allergies)
                .putString(KEY_EMERGENCY_RECENT_OPERATION, recentOperation)
                .putString(KEY_EMERGENCY_CONTACT_NAME, emergencyContactName)
                .putString(KEY_EMERGENCY_CONTACT_PHONE, emergencyContactPhone)
                .putString(KEY_EMERGENCY_ADDRESS, address)
                .apply();
    }

    @Nullable
    public String getEmergencyName() {
        return prefs.getString(KEY_EMERGENCY_NAME, null);
    }

    public int getEmergencyAge() {
        return prefs.getInt(KEY_EMERGENCY_AGE, 0);
    }

    @Nullable
    public String getEmergencyGender() {
        return prefs.getString(KEY_EMERGENCY_GENDER, null);
    }

    @Nullable
    public String getEmergencyBloodGroup() {
        return prefs.getString(KEY_EMERGENCY_BLOOD_GROUP, null);
    }

    @Nullable
    public String getEmergencyEmail() {
        return prefs.getString(KEY_EMERGENCY_EMAIL, null);
    }

    @Nullable
    public String getEmergencyPhone() {
        return prefs.getString(KEY_EMERGENCY_PHONE, null);
    }

    @Nullable
    public String getEmergencyAllergies() {
        return prefs.getString(KEY_EMERGENCY_ALLERGIES, null);
    }

    @Nullable
    public String getEmergencyRecentOperation() {
        return prefs.getString(KEY_EMERGENCY_RECENT_OPERATION, null);
    }

    @Nullable
    public String getEmergencyContactName() {
        return prefs.getString(KEY_EMERGENCY_CONTACT_NAME, null);
    }

    @Nullable
    public String getEmergencyContactPhone() {
        return prefs.getString(KEY_EMERGENCY_CONTACT_PHONE, null);
    }

    @Nullable
    public String getEmergencyAddress() {
        return prefs.getString(KEY_EMERGENCY_ADDRESS, null);
    }

    public void saveNFCProfile(String name, int age, String gender, String bloodGroup, String email, String phone) {
        prefs.edit()
                .putString(KEY_NFC_PROFILE_NAME, name)
                .putInt(KEY_NFC_PROFILE_AGE, age)
                .putString(KEY_NFC_PROFILE_GENDER, gender)
                .putString(KEY_NFC_PROFILE_BLOOD_GROUP, bloodGroup)
                .putString(KEY_NFC_PROFILE_EMAIL, email)
                .putString(KEY_NFC_PROFILE_PHONE, phone)
                .apply();
    }

    @Nullable
    public String getNFCProfileName() {
        return prefs.getString(KEY_NFC_PROFILE_NAME, null);
    }

    public int getNFCProfileAge() {
        return prefs.getInt(KEY_NFC_PROFILE_AGE, 0);
    }

    @Nullable
    public String getNFCProfileGender() {
        return prefs.getString(KEY_NFC_PROFILE_GENDER, null);
    }

    @Nullable
    public String getNFCProfileBloodGroup() {
        return prefs.getString(KEY_NFC_PROFILE_BLOOD_GROUP, null);
    }

    @Nullable
    public String getNFCProfileEmail() {
        return prefs.getString(KEY_NFC_PROFILE_EMAIL, null);
    }

    @Nullable
    public String getNFCProfilePhone() {
        return prefs.getString(KEY_NFC_PROFILE_PHONE, null);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
