package com.example.medilocker.util;

public class Constants {
    // Toggle between environments
    private static final boolean IS_PRODUCTION = true;
    
    public static final String LOCAL_BASE_URL = "http://172.26.112.1:4000/api/v1/";
    public static final String PRODUCTION_BASE_URL = "https://ehr-backend-uedr.onrender.com/api/v1/";
    
    public static final String BASE_URL = IS_PRODUCTION ? PRODUCTION_BASE_URL : LOCAL_BASE_URL;
    public static final int TIMEOUT = 120; // Increased to 120 seconds for Render spin-up
}
