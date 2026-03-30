# Complete Android App Development Guide - EHR System

## 📋 Table of Contents & Progress Checklist

- [x] 1. [Authentication & Authorization](#authentication--authorization)
- [x] 2. [Role-Based Access Control](#role-based-access-control)
- [x] 3. [Patient Features](#patient-features)
- [x] 4. [Doctor Features](#doctor-features)
- [x] 5. [Lab Assistant Features](#lab-assistant-features)
- [x] 6. [Admin Features](#admin-features)
- [x] 7. [Common Features](#common-features)
- [ ] 8. [API Reference](#api-reference)
- [ ] 9. [File Management](#file-management)
- [ ] 10. [Testing Guide](#testing-guide)

---

# 1. Authentication & Authorization

## 1.1 Login Screen

**File:** `LoginActivity.java`

### UI Components:
```
┌─────────────────────────────────────┐
│                                      │
│          🏥 EHR System               │
│                                      │
│  ┌────────────────────────────────┐ │
│  │ Email/Phone                    │ │
│  └────────────────────────────────┘ │
│                                      │
│  ┌────────────────────────────────┐ │
│  │ Password              👁️      │ │
│  └────────────────────────────────┘ │
│                                      │
│  ☑️ Remember Me                      │
│                                      │
│  [        LOGIN        ]             │
│                                      │
│  Forgot Password?                    │
│                                      │
│  Don't have an account? Sign Up      │
│                                      │
└─────────────────────────────────────┘
```

### Fields & Validation:

```java
public class LoginActivity extends AppCompatActivity {
    
    private EditText etIdentifier;  // Email or Phone
    private EditText etPassword;
    private CheckBox cbRememberMe;
    private Button btnLogin;
    private TextView tvForgotPassword, tvSignUp;
    private ProgressBar progressBar;
    
    // Validation Rules
    private boolean validateInputs() {
        String identifier = etIdentifier.getText().toString().trim();
        String password = etPassword.getText().toString();
        
        // Identifier validation (email or phone)
        if (identifier.isEmpty()) {
            etIdentifier.setError("Email or phone is required");
            return false;
        }
        
        // Check if email or phone
        boolean isEmail = android.util.Patterns.EMAIL_ADDRESS.matcher(identifier).matches();
        boolean isPhone = identifier.matches("^\\+?[1-9]\\d{9,14}$");
        
        if (!isEmail && !isPhone) {
            etIdentifier.setError("Enter valid email or phone number");
            return false;
        }
        
        // Password validation
        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            return false;
        }
        
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return false;
        }
        
        return true;
    }
}
```

### API Endpoint: Login

**Endpoint:** `POST /api/auth/login`

**Request Body:**
```json
{
  "email": "patient@test.com",     // OR
  "phoneNumber": "+919876543210",  // Use ONE of these
  "password": "password123"
}
```

**Success Response (200):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "user": {
      "_id": "user123",
      "firstName": "John",
      "lastName": "Doe",
      "email": "patient@test.com",
      "phoneNumber": "+919876543210",
      "role": "patient",  // patient | doctor | labassistant | admin
      "isVerified": true,
      "isActive": true
    },
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

**Error Response (401):**
```json
{
  "success": false,
  "message": "Invalid credentials"
}
```

### Login Implementation:

```java
private void performLogin() {
    if (!validateInputs()) return;
    
    String identifier = etIdentifier.getText().toString().trim();
    String password = etPassword.getText().toString();
    
    // Show loading
    progressBar.setVisibility(View.VISIBLE);
    btnLogin.setEnabled(false);
    
    // Prepare request body
    LoginRequest request = new LoginRequest();
    
    // Check if email or phone
    if (android.util.Patterns.EMAIL_ADDRESS.matcher(identifier).matches()) {
        request.setEmail(identifier);
    } else {
        request.setPhoneNumber(identifier);
    }
    request.setPassword(password);
    
    // Make API call
    Call<LoginResponse> call = apiService.login(request);
    call.enqueue(new Callback<LoginResponse>() {
        @Override
        public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
            progressBar.setVisibility(View.GONE);
            btnLogin.setEnabled(true);
            
            if (response.isSuccessful() && response.body() != null) {
                LoginResponse data = response.body();
                
                // Save tokens
                tokenManager.saveTokens(
                    data.getData().getAccessToken(),
                    data.getData().getRefreshToken()
                );
                
                // Save user data
                User user = data.getData().getUser();
                preferenceManager.saveUser(user);
                
                // Remember me
                if (cbRememberMe.isChecked()) {
                    preferenceManager.setRememberMe(true);
                }
                
                // Navigate based on role
                navigateByRole(user.getRole());
                
            } else {
                try {
                    ErrorResponse error = gson.fromJson(
                        response.errorBody().string(),
                        ErrorResponse.class
                    );
                    Toast.makeText(LoginActivity.this, 
                        error.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                } catch (IOException e) {
                    Toast.makeText(LoginActivity.this, 
                        "Login failed", 
                        Toast.LENGTH_SHORT).show();
                }
            }
        }
        
        @Override
        public void onFailure(Call<LoginResponse> call, Throwable t) {
            progressBar.setVisibility(View.GONE);
            btnLogin.setEnabled(true);
            Toast.makeText(LoginActivity.this, 
                "Network error: " + t.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    });
}

// Navigate to appropriate dashboard based on role
private void navigateByRole(String role) {
    Intent intent;
    
    switch (role) {
        case "patient":
            intent = new Intent(this, PatientDashboardActivity.class);
            break;
        case "doctor":
            intent = new Intent(this, DoctorDashboardActivity.class);
            break;
        case "labassistant":
            intent = new Intent(this, LabAssistantDashboardActivity.class);
            break;
        case "admin":
            intent = new Intent(this, AdminDashboardActivity.class);
            break;
        default:
            Toast.makeText(this, "Unknown role", Toast.LENGTH_SHORT).show();
            return;
    }
    
    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    startActivity(intent);
    finish();
}
```

---

## 1.2 Registration Screen

**File:** `RegisterActivity.java`

### UI Components:

```
┌─────────────────────────────────────┐
│       📝 Create Account              │
│                                      │
│  First Name:                         │
│  ┌────────────────────────────────┐ │
│  │ John                           │ │
│  └────────────────────────────────┘ │
│                                      │
│  Last Name:                          │
│  ┌────────────────────────────────┐ │
│  │ Doe                            │ │
│  └────────────────────────────────┘ │
│                                      │
│  Email:                              │
│  ┌────────────────────────────────┐ │
│  │ john.doe@email.com             │ │
│  └────────────────────────────────┘ │
│                                      │
│  Phone Number:                       │
│  ┌────────────────────────────────┐ │
│  │ +91 98765 43210                │ │
│  └────────────────────────────────┘ │
│                                      │
│  Password:                           │
│  ┌────────────────────────────────┐ │
│  │ ••••••••              👁️       │ │
│  └────────────────────────────────┘ │
│                                      │
│  Date of Birth:                      │
│  ┌────────────────────────────────┐ │
│  │ 15/01/1990            📅       │ │
│  └────────────────────────────────┘ │
│                                      │
│  Role:                               │
│  ┌────────────────────────────────┐ │
│  │ Patient                    ▼   │ │
│  └────────────────────────────────┘ │
│                                      │
│  [For Doctor/Lab Assistant Only]     │
│  License Number:                     │
│  ┌────────────────────────────────┐ │
│  │ MED-12345                      │ │
│  └────────────────────────────────┘ │
│                                      │
│  Specialization:                     │
│  ┌────────────────────────────────┐ │
│  │ Cardiology                     │ │
│  └────────────────────────────────┘ │
│                                      │
│  [      REGISTER      ]              │
│                                      │
│  Already have account? Login         │
│                                      │
└─────────────────────────────────────┘
```

### API Endpoint: Register (Step 1)

**Endpoint:** `POST /api/auth/register`

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@email.com",
  "phoneNumber": "+919876543210",
  "password": "password123",
  "dateOfBirth": "1990-01-15",
  "role": "patient",           // patient | doctor | labassistant
  "licenseNumber": "MED-12345", // Required for doctor/labassistant
  "specialization": "Cardiology" // Required for doctor
}
```

**Success Response (200):**
```json
{
  "success": true,
  "message": "Registration successful! OTP sent to your email.",
  "data": {
    "userId": "user123",
    "email": "john.doe@email.com"
  }
}
```

### Registration Implementation:

```java
public class RegisterActivity extends AppCompatActivity {
    
    private EditText etFirstName, etLastName, etEmail, etPhone;
    private EditText etPassword, etLicense, etSpecialization;
    private EditText etDateOfBirth;
    private Spinner spinnerRole;
    private LinearLayout llDoctorFields; // License & Specialization container
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        
        initViews();
        setupRoleSpinner();
        setupDatePicker();
    }
    
    private void setupRoleSpinner() {
        String[] roles = {"Patient", "Doctor", "Lab Assistant"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            roles
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);
        
        // Show/hide doctor fields based on role
        spinnerRole.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 1 || position == 2) { // Doctor or Lab Assistant
                    llDoctorFields.setVisibility(View.VISIBLE);
                } else {
                    llDoctorFields.setVisibility(View.GONE);
                }
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    private void performRegistration() {
        if (!validateInputs()) return;
        
        // Prepare request
        RegisterRequest request = new RegisterRequest();
        request.setFirstName(etFirstName.getText().toString().trim());
        request.setLastName(etLastName.getText().toString().trim());
        request.setEmail(etEmail.getText().toString().trim());
        request.setPhoneNumber(etPhone.getText().toString().trim());
        request.setPassword(etPassword.getText().toString());
        request.setDateOfBirth(etDateOfBirth.getText().toString());
        
        // Set role
        String roleText = spinnerRole.getSelectedItem().toString();
        String role = roleText.equals("Doctor") ? "doctor" : 
                     roleText.equals("Lab Assistant") ? "labassistant" : "patient";
        request.setRole(role);
        
        // Add doctor/lab assistant fields if needed
        if (!role.equals("patient")) {
            request.setLicenseNumber(etLicense.getText().toString().trim());
            if (role.equals("doctor")) {
                request.setSpecialization(etSpecialization.getText().toString().trim());
            }
        }
        
        // Show loading
        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);
        
        // API call
        Call<RegisterResponse> call = apiService.register(request);
        call.enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                
                if (response.isSuccessful() && response.body() != null) {
                    RegisterResponse data = response.body();
                    
                    Toast.makeText(RegisterActivity.this, 
                        "OTP sent to your email!", 
                        Toast.LENGTH_SHORT).show();
                    
                    // Navigate to OTP screen
                    Intent intent = new Intent(RegisterActivity.this, OtpVerificationActivity.class);
                    intent.putExtra("email", request.getEmail());
                    intent.putExtra("userId", data.getData().getUserId());
                    startActivity(intent);
                    finish();
                    
                } else {
                    handleError(response);
                }
            }
            
            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                Toast.makeText(RegisterActivity.this, 
                    "Network error: " + t.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }
}
```

---

## 1.3 OTP Verification Screen

**File:** `OtpVerificationActivity.java`

### UI Components:

```
┌─────────────────────────────────────┐
│       ✉️ Verify Your Email           │
│                                      │
│  We sent a code to:                  │
│  john.doe@email.com                  │
│                                      │
│  Enter 6-digit code:                 │
│                                      │
│  ┌───┐ ┌───┐ ┌───┐ ┌───┐ ┌───┐ ┌───┐│
│  │ 1 │ │ 2 │ │ 3 │ │ 4 │ │ 5 │ │ 6 ││
│  └───┘ └───┘ └───┘ └───┘ └───┘ └───┘│
│                                      │
│  Code expires in: 09:45              │
│                                      │
│  [      VERIFY      ]                │
│                                      │
│  Didn't receive code? Resend         │
│                                      │
└─────────────────────────────────────┘
```

### API Endpoint: Verify OTP (Step 2)

**Endpoint:** `POST /api/auth/verify-otp`

**Request Body:**
```json
{
  "email": "john.doe@email.com",
  "otp": "123456"
}
```

**Success Response (200):**
```json
{
  "success": true,
  "message": "Email verified successfully! You can now login.",
  "data": {
    "user": {
      "_id": "user123",
      "firstName": "John",
      "lastName": "Doe",
      "email": "john.doe@email.com",
      "role": "patient",
      "isVerified": true
    },
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

### OTP Implementation:

```java
public class OtpVerificationActivity extends AppCompatActivity {
    
    private EditText[] otpEditTexts = new EditText[6];
    private TextView tvEmail, tvTimer;
    private Button btnVerify, btnResend;
    private CountDownTimer countDownTimer;
    
    private String email;
    private String userId;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verification);
        
        email = getIntent().getStringExtra("email");
        userId = getIntent().getStringExtra("userId");
        
        initViews();
        setupOtpInputs();
        startTimer();
    }
    
    private void setupOtpInputs() {
        // Auto-focus next field when digit entered
        for (int i = 0; i < 6; i++) {
            final int index = i;
            otpEditTexts[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void afterTextChanged(Editable s) {
                    if (s.length() == 1 && index < 5) {
                        otpEditTexts[index + 1].requestFocus();
                    } else if (s.length() == 1 && index == 5) {
                        // All digits entered, auto-verify
                        verifyOtp();
                    }
                }
                
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {}
            });
            
            // Move to previous field on backspace
            otpEditTexts[i].setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                    if (otpEditTexts[index].getText().toString().isEmpty() && index > 0) {
                        otpEditTexts[index - 1].requestFocus();
                    }
                }
                return false;
            });
        }
    }
    
    private void startTimer() {
        btnResend.setEnabled(false);
        
        countDownTimer = new CountDownTimer(600000, 1000) { // 10 minutes
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = (millisUntilFinished / 1000) / 60;
                long seconds = (millisUntilFinished / 1000) % 60;
                tvTimer.setText(String.format("Code expires in: %02d:%02d", minutes, seconds));
            }
            
            @Override
            public void onFinish() {
                tvTimer.setText("Code expired");
                btnResend.setEnabled(true);
            }
        }.start();
    }
    
    private String getOtpCode() {
        StringBuilder otp = new StringBuilder();
        for (EditText et : otpEditTexts) {
            otp.append(et.getText().toString());
        }
        return otp.toString();
    }
    
    private void verifyOtp() {
        String otp = getOtpCode();
        
        if (otp.length() != 6) {
            Toast.makeText(this, "Enter complete OTP", Toast.LENGTH_SHORT).show();
            return;
        }
        
        progressBar.setVisibility(View.VISIBLE);
        btnVerify.setEnabled(false);
        
        // API call
        OtpRequest request = new OtpRequest(email, otp);
        Call<OtpResponse> call = apiService.verifyOtp(request);
        
        call.enqueue(new Callback<OtpResponse>() {
            @Override
            public void onResponse(Call<OtpResponse> call, Response<OtpResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnVerify.setEnabled(true);
                
                if (response.isSuccessful() && response.body() != null) {
                    OtpResponse data = response.body();
                    
                    // Save tokens
                    tokenManager.saveTokens(
                        data.getData().getAccessToken(),
                        data.getData().getRefreshToken()
                    );
                    
                    // Save user
                    preferenceManager.saveUser(data.getData().getUser());
                    
                    Toast.makeText(OtpVerificationActivity.this, 
                        "Verification successful!", 
                        Toast.LENGTH_SHORT).show();
                    
                    // Navigate to dashboard
                    navigateByRole(data.getData().getUser().getRole());
                    
                } else {
                    Toast.makeText(OtpVerificationActivity.this, 
                        "Invalid OTP", 
                        Toast.LENGTH_SHORT).show();
                    clearOtpFields();
                }
            }
            
            @Override
            public void onFailure(Call<OtpResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnVerify.setEnabled(true);
                Toast.makeText(OtpVerificationActivity.this, 
                    "Network error", 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void resendOtp() {
        btnResend.setEnabled(false);
        
        Call<ResendOtpResponse> call = apiService.resendOtp(new ResendOtpRequest(email));
        call.enqueue(new Callback<ResendOtpResponse>() {
            @Override
            public void onResponse(Call<ResendOtpResponse> call, Response<ResendOtpResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(OtpVerificationActivity.this, 
                        "OTP sent again!", 
                        Toast.LENGTH_SHORT).show();
                    clearOtpFields();
                    startTimer();
                } else {
                    btnResend.setEnabled(true);
                    Toast.makeText(OtpVerificationActivity.this, 
                        "Failed to resend OTP", 
                        Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<ResendOtpResponse> call, Throwable t) {
                btnResend.setEnabled(true);
                Toast.makeText(OtpVerificationActivity.this, 
                    "Network error", 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
```

---

This is just the beginning! I'm creating a comprehensive guide. Should I continue with:
- Role-Based Access Control
- Patient Dashboard (all features)
- Doctor Dashboard (all features)  
- File upload/download
- QR code scanning
- All API endpoints

This will be a very large document (100+ pages). Would you like me to:
1. Continue in this single file
2. Break it into multiple focused documents (Auth, Patient, Doctor, etc.)
3. Add everything to android_dev.md directly

Which approach would you prefer?

---

# 2. Role-Based Access Control

## 2.1 Role Management System

### Roles in the System:

| Role | Code | Access Level | Permissions |
|------|------|--------------|-------------|
| **Patient** | patient | Basic | View own records, share records, manage access requests, self-upload (10-day window) |
| **Doctor** | doctor | Standard | View shared records, create records for patients, request access, scan QR codes |
| **Lab Assistant** | labassistant | Standard | Same as doctor, specialized for lab reports |
| **Admin** | dmin | Full | Manage all users, review AI uploads, system settings |

### Role-Based Navigation

**File:** RoleManager.java

```java
package com.ehr.utils;

public class RoleManager {
    
    // Role constants
    public static final String ROLE_PATIENT = "patient";
    public static final String ROLE_DOCTOR = "doctor";
    public static final String ROLE_LAB_ASSISTANT = "labassistant";
    public static final String ROLE_ADMIN = "admin";
    
    /**
     * Get dashboard activity class based on user role
     */
    public static Class<?> getDashboardForRole(String role) {
        switch (role) {
            case ROLE_PATIENT:
                return PatientDashboardActivity.class;
            case ROLE_DOCTOR:
                return DoctorDashboardActivity.class;
            case ROLE_LAB_ASSISTANT:
                return LabAssistantDashboardActivity.class;
            case ROLE_ADMIN:
                return AdminDashboardActivity.class;
            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
    }
    
    /**
     * Check if user has permission for specific action
     */
    public static boolean hasPermission(String role, String permission) {
        switch (permission) {
            case "CREATE_RECORD":
                return role.equals(ROLE_DOCTOR) || 
                       role.equals(ROLE_LAB_ASSISTANT) || 
                       role.equals(ROLE_ADMIN);
                       
            case "SELF_UPLOAD":
                return role.equals(ROLE_PATIENT);
                
            case "REQUEST_ACCESS":
                return role.equals(ROLE_DOCTOR) || 
                       role.equals(ROLE_LAB_ASSISTANT);
                       
            case "MANAGE_USERS":
                return role.equals(ROLE_ADMIN);
                
            case "REVIEW_AI_UPLOADS":
                return role.equals(ROLE_ADMIN);
                
            default:
                return false;
        }
    }
    
    /**
     * Get role display name
     */
    public static String getRoleDisplayName(String role) {
        switch (role) {
            case ROLE_PATIENT:
                return "Patient";
            case ROLE_DOCTOR:
                return "Doctor";
            case ROLE_LAB_ASSISTANT:
                return "Lab Assistant";
            case ROLE_ADMIN:
                return "Administrator";
            default:
                return "Unknown";
        }
    }
    
    /**
     * Get role color
     */
    public static int getRoleColor(Context context, String role) {
        switch (role) {
            case ROLE_PATIENT:
                return ContextCompat.getColor(context, R.color.role_patient);
            case ROLE_DOCTOR:
                return ContextCompat.getColor(context, R.color.role_doctor);
            case ROLE_LAB_ASSISTANT:
                return ContextCompat.getColor(context, R.color.role_lab);
            case ROLE_ADMIN:
                return ContextCompat.getColor(context, R.color.role_admin);
            default:
                return ContextCompat.getColor(context, R.color.text_secondary);
        }
    }
}
```

### Protected Activity Base Class

**File:** BaseAuthActivity.java

```java
package com.ehr.activities.base;

public abstract class BaseAuthActivity extends AppCompatActivity {
    
    protected PreferenceManager prefManager;
    protected TokenManager tokenManager;
    protected User currentUser;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        prefManager = new PreferenceManager(this);
        tokenManager = new TokenManager(this);
        
        // Check if user is logged in
        if (!isUserLoggedIn()) {
            redirectToLogin();
            return;
        }
        
        // Get current user
        currentUser = prefManager.getUser();
        
        // Check role-based access
        if (!hasRequiredRole()) {
            showUnauthorizedMessage();
            redirectToDashboard();
            return;
        }
    }
    
    protected boolean isUserLoggedIn() {
        return tokenManager.hasValidToken() && prefManager.getUser() != null;
    }
    
    protected void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    protected void redirectToDashboard() {
        Intent intent = new Intent(this, RoleManager.getDashboardForRole(currentUser.getRole()));
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    protected void showUnauthorizedMessage() {
        Toast.makeText(this, "You don't have permission to access this page", 
            Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Override this to specify required roles for the activity
     * Return null to allow all authenticated users
     */
    protected abstract String[] getRequiredRoles();
    
    private boolean hasRequiredRole() {
        String[] requiredRoles = getRequiredRoles();
        if (requiredRoles == null) return true;
        
        String userRole = currentUser.getRole();
        for (String role : requiredRoles) {
            if (role.equals(userRole)) {
                return true;
            }
        }
        return false;
    }
}
```

### Usage Example:

```java
public class CreateRecordActivity extends BaseAuthActivity {
    
    @Override
    protected String[] getRequiredRoles() {
        // Only doctors and lab assistants can create records
        return new String[]{
            RoleManager.ROLE_DOCTOR,
            RoleManager.ROLE_LAB_ASSISTANT
        };
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_record);
        
        // If we reach here, user is authorized
        // Current user is available in: this.currentUser
    }
}
```

---

# 3. Patient Features - Complete Implementation

## 3.1 Patient Dashboard

**File:** PatientDashboardActivity.java

### Complete UI Structure:

```

   EHR - Patient    [3] []      

                                      
  Welcome back, John!               
  You have 3 new notifications        
                                      
   
     Quick Stats                 
           
     Total Records: 12           
     Shared: 5                   
     Pending Requests: 2         
   
                                      
  [ New]  [ Share All]  [ 3]   
                                      
  My Medical Records   [Filter]      
   
    Blood Test Results           
   Jan 20, 2024  Dr. Smith        
   Shared with 2 doctors           
   [View] [Share] []              
   
   
    X-Ray Report                 
   Jan 15, 2024  Dr. Johnson      
   Not shared                      
   [View] [Share] []              
   
                                      
  Access Requests (2)                 
   
    Dr. Sarah Lee               
   Requesting access to all        
   records  2 hours ago           
   [ Approve] [ Deny]           
   
                                      
 [ FAB]                             

```

### All Features & Buttons:

| Button/Feature | Action | API Endpoint |
|----------------|--------|--------------|
| **New Record** | Opens SelfUploadActivity | - |
| **Share All** | Generate share-all QR code | POST /api/records/share-all |
| **Notifications** | View all access requests | GET /api/access-requests/pending |
| **View Record** | Open record details | GET /api/records/view/:id |
| **Share Record** | Generate QR code for single record | Internal (shows QR dialog) |
| **Menu ()** | Delete, Edit, Revoke sharing | Various |
| **Approve Request** | Grant access | PUT /api/access-requests/:id/respond |
| **Deny Request** | Reject request | PUT /api/access-requests/:id/respond |
| **FAB (+)** | Quick upload | Opens SelfUploadActivity |


---

# 4. Doctor Features - Complete Implementation

## 4.1 Doctor Dashboard

**File:** DoctorDashboardActivity.java

### UI Structure:

```

   EHR - Doctor     [] []       

                                      
  Welcome, Dr. Smith!              
                                      
   
     Your Stats                  
           
     Records Created: 45         
     Patients: 28                
     Requests Sent: 12           
   
                                      
  [ Create]  [ Scan QR]  [ List]
                                      
  Recent Records Created              
   
    Prescription                 
   Patient: John Doe               
   Today, 10:30 AM                 
   [View]                          
   
                                      
  Access Requests Status              
   
    Jane Wilson - Approved       
    Mike Johnson - Pending       
   [View All]                      
   
                                      
  Shared with Me (QR Scans)           
   
    Alice Brown                  
   8 records  Expires in 22h      
   [View Records]                  
   
                                      
 [ FAB]                             

```

### All Features & API Endpoints:

| Button/Feature | Action | API Endpoint |
|----------------|--------|--------------|
| **Create Record** | Open record creation flow | - |
| **Scan QR** | Scan patient's share-all QR | Camera + GET /api/records/shared/:token |
| **Request List** | View sent requests | GET /api/access-requests/my-requests |
| **View All Requests** | See all access request statuses | GET /api/access-requests/my-requests |
| **View Records** | See records from QR scan | GET /api/records/shared/:token |
| **FAB (+)** | Quick create record | Opens CreateRecordActivity |

### Complete Implementation:

```java
public class DoctorDashboardActivity extends BaseAuthActivity {
    
    private TextView tvRecordsCreated, tvPatients, tvRequestsSent;
    private MaterialButton btnCreateRecord, btnScanQR, btnRequests;
    private RecyclerView rvRecentRecords, rvAccessRequests, rvSharedViaQR;
    
    @Override
    protected String[] getRequiredRoles() {
        return new String[]{RoleManager.ROLE_DOCTOR, RoleManager.ROLE_LAB_ASSISTANT};
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);
        
        initViews();
        setupClickListeners();
        loadDashboardData();
    }
    
    private void setupClickListeners() {
        btnCreateRecord.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateRecordActivity.class);
            startActivity(intent);
        });
        
        btnScanQR.setOnClickListener(v -> {
            // Check camera permission first
            if (checkCameraPermission()) {
                openQRScanner();
            } else {
                requestCameraPermission();
            }
        });
        
        btnRequests.setOnClickListener(v -> {
            Intent intent = new Intent(this, MyAccessRequestsActivity.class);
            startActivity(intent);
        });
    }
    
    /**
     * Load doctor's created records
     * API: GET /api/records/my-records
     */
    private void loadMyRecords() {
        Call<RecordsResponse> call = apiService.getRecordsByCreator(currentUser.getId());
        call.enqueue(new Callback<RecordsResponse>() {
            @Override
            public void onResponse(Call<RecordsResponse> call, Response<RecordsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Record> records = response.body().getData().getRecords();
                    tvRecordsCreated.setText(String.valueOf(records.size()));
                    // Update RecyclerView with recent records
                }
            }
            
            @Override
            public void onFailure(Call<RecordsResponse> call, Throwable t) {
                showError("Failed to load records");
            }
        });
    }
    
    /**
     * Load access requests sent by doctor
     * API: GET /api/access-requests/my-requests
     */
    private void loadMyAccessRequests() {
        Call<AccessRequestsResponse> call = apiService.getMyRequests();
        call.enqueue(new Callback<AccessRequestsResponse>() {
            @Override
            public void onResponse(Call<AccessRequestsResponse> call, 
                                   Response<AccessRequestsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<AccessRequest> requests = response.body().getData().getRequests();
                    tvRequestsSent.setText(String.valueOf(requests.size()));
                    // Update RecyclerView
                }
            }
            
            @Override
            public void onFailure(Call<AccessRequestsResponse> call, Throwable t) {
                // Handle error
            }
        });
    }
    
    /**
     * Load records shared via QR codes
     * API: GET /api/records/shared-via-links
     */
    private void loadSharedViaQR() {
        Call<SharedLinksResponse> call = apiService.getSharedViaLinks();
        call.enqueue(new Callback<SharedLinksResponse>() {
            @Override
            public void onResponse(Call<SharedLinksResponse> call, 
                                   Response<SharedLinksResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<SharedLink> links = response.body().getData().getLinks();
                    // Update RecyclerView
                }
            }
            
            @Override
            public void onFailure(Call<SharedLinksResponse> call, Throwable t) {
                // Handle error
            }
        });
    }
}
```

---

## 4.2 Create Record for Patient

**File:** CreateRecordActivity.java

### Two-Step Process:

#### Step 1: Verify Patient (Search or QR Scan)

```

   Create Medical Record             

                                      
  Step 1: Verify Patient              
                                      
  Search by Email or Phone:           
   
   patient@email.com               
   
                                      
  [ Search Patient]                 
                                      
   OR           
                                      
  [ Scan Patient's QR Code]         
                                      

```

#### Step 2: Create Record

```

   Create Medical Record             

                                      
   Patient Verified                 
   John Doe                         
   john.doe@email.com               
   +91 98765 43210                  
                                      
  Record Details:                     
   
   Title                           
   Blood Test Results              
   
                                      
   
   Description                     
   Complete blood count...         
   
                                      
  Record Type:                        
   
   Lab Test                       
   
                                      
  Attach Files (Optional):            
  [ Attach File]                    
   blood-test.pdf (2.4 MB)          
                                      
  [      CREATE RECORD      ]         
                                      

```

### Complete Implementation:

```java
public class CreateRecordActivity extends BaseAuthActivity {
    
    private View stepVerify, stepCreateRecord;
    
    // Step 1: Verify Patient
    private EditText etSearchEmailPhone;
    private Button btnSearchPatient, btnScanQR;
    
    // Step 2: Create Record
    private TextView tvPatientName, tvPatientEmail, tvPatientPhone;
    private EditText etTitle, etDescription;
    private Spinner spinnerRecordType;
    private Button btnAttachFile, btnCreateRecord;
    private RecyclerView rvAttachedFiles;
    
    private String verifiedPatientId;
    private List<Uri> attachedFiles = new ArrayList<>();
    
    @Override
    protected String[] getRequiredRoles() {
        return new String[]{RoleManager.ROLE_DOCTOR, RoleManager.ROLE_LAB_ASSISTANT};
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_record);
        
        initViews();
        setupRecordTypeSpinner();
        setupClickListeners();
        
        // Initially show step 1
        stepVerify.setVisibility(View.VISIBLE);
        stepCreateRecord.setVisibility(View.GONE);
    }
    
    /**
     * Search for patient by email or phone
     * API: GET /api/auth/verify-patient?email=xxx OR ?phoneNumber=xxx
     */
    private void searchPatient() {
        String identifier = etSearchEmailPhone.getText().toString().trim();
        
        if (identifier.isEmpty()) {
            etSearchEmailPhone.setError("Enter email or phone");
            return;
        }
        
        showLoading(true);
        
        // Determine if email or phone
        boolean isEmail = Patterns.EMAIL_ADDRESS.matcher(identifier).matches();
        
        Call<VerifyPatientResponse> call = isEmail ? 
            apiService.verifyPatientByEmail(identifier) :
            apiService.verifyPatientByPhone(identifier);
        
        call.enqueue(new Callback<VerifyPatientResponse>() {
            @Override
            public void onResponse(Call<VerifyPatientResponse> call, 
                                   Response<VerifyPatientResponse> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isExists()) {
                        User patient = response.body().getUser();
                        showPatientVerified(patient);
                    } else {
                        showError("Patient not found");
                    }
                } else {
                    showError("Patient not found");
                }
            }
            
            @Override
            public void onFailure(Call<VerifyPatientResponse> call, Throwable t) {
                showLoading(false);
                showError("Network error");
            }
        });
    }
    
    private void showPatientVerified(User patient) {
        verifiedPatientId = patient.getId();
        
        // Hide step 1, show step 2
        stepVerify.setVisibility(View.GONE);
        stepCreateRecord.setVisibility(View.VISIBLE);
        
        // Display patient info
        tvPatientName.setText(" " + patient.getFirstName() + " " + patient.getLastName());
        tvPatientEmail.setText(" " + patient.getEmail());
        tvPatientPhone.setText(" " + patient.getPhoneNumber());
        
        Toast.makeText(this, " Patient verified!", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Attach file to record
     */
    private void attachFile() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
            "application/pdf",
            "image/*"
        });
        startActivityForResult(intent, REQUEST_CODE_PICK_FILE);
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == REQUEST_CODE_PICK_FILE && resultCode == RESULT_OK) {
            if (data != null && data.getData() != null) {
                Uri fileUri = data.getData();
                attachedFiles.add(fileUri);
                updateAttachedFilesList();
            }
        }
    }
    
    /**
     * Create medical record
     * Step 1: Upload files to R2 (if any)
     * Step 2: Create record with file metadata
     * API: POST /api/records
     */
    private void createRecord() {
        if (!validateInputs()) return;
        
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String recordType = spinnerRecordType.getSelectedItem().toString().toLowerCase();
        
        showLoading(true);
        
        if (attachedFiles.isEmpty()) {
            // No files, create record directly
            createRecordAPI(title, description, recordType, new ArrayList<>());
        } else {
            // Upload files first, then create record
            uploadFilesAndCreateRecord(title, description, recordType);
        }
    }
    
    /**
     * Upload files to R2 storage
     */
    private void uploadFilesAndCreateRecord(String title, String description, String recordType) {
        List<FileMetadata> uploadedFiles = new ArrayList<>();
        AtomicInteger uploadCount = new AtomicInteger(0);
        
        for (Uri fileUri : attachedFiles) {
            uploadFileToR2(fileUri, new FileUploadCallback() {
                @Override
                public void onSuccess(FileMetadata metadata) {
                    uploadedFiles.add(metadata);
                    
                    if (uploadCount.incrementAndGet() == attachedFiles.size()) {
                        // All files uploaded
                        createRecordAPI(title, description, recordType, uploadedFiles);
                    }
                }
                
                @Override
                public void onFailure(String error) {
                    showLoading(false);
                    showError("File upload failed: " + error);
                }
            });
        }
    }
    
    /**
     * Upload single file to R2
     * Step 1: Get presigned upload URL
     * Step 2: Upload file to R2 using presigned URL
     */
    private void uploadFileToR2(Uri fileUri, FileUploadCallback callback) {
        try {
            // Get file info
            String fileName = getFileName(fileUri);
            String contentType = getContentType(fileUri);
            
            // Step 1: Get presigned URL
            PresignedUploadRequest request = new PresignedUploadRequest(
                fileName,
                contentType,
                verifiedPatientId
            );
            
            Call<PresignedUploadResponse> call = apiService.getPresignedUploadUrl(request);
            call.enqueue(new Callback<PresignedUploadResponse>() {
                @Override
                public void onResponse(Call<PresignedUploadResponse> call, 
                                       Response<PresignedUploadResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String uploadUrl = response.body().getData().getUploadUrl();
                        String fileKey = response.body().getData().getKey();
                        
                        // Step 2: Upload to R2
                        uploadToR2(fileUri, uploadUrl, fileKey, fileName, contentType, callback);
                    } else {
                        callback.onFailure("Failed to get upload URL");
                    }
                }
                
                @Override
                public void onFailure(Call<PresignedUploadResponse> call, Throwable t) {
                    callback.onFailure(t.getMessage());
                }
            });
            
        } catch (Exception e) {
            callback.onFailure(e.getMessage());
        }
    }
    
    private void uploadToR2(Uri fileUri, String uploadUrl, String fileKey, 
                           String fileName, String contentType, FileUploadCallback callback) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(fileUri);
            byte[] fileBytes = IOUtils.toByteArray(inputStream);
            
            RequestBody requestBody = RequestBody.create(
                MediaType.parse(contentType),
                fileBytes
            );
            
            Call<ResponseBody> call = apiService.uploadToR2(uploadUrl, requestBody);
            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        FileMetadata metadata = new FileMetadata(
                            fileKey,
                            fileName,
                            contentType,
                            fileBytes.length
                        );
                        callback.onSuccess(metadata);
                    } else {
                        callback.onFailure("Upload failed");
                    }
                }
                
                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    callback.onFailure(t.getMessage());
                }
            });
            
        } catch (Exception e) {
            callback.onFailure(e.getMessage());
        }
    }
    
    /**
     * Create record in database
     * API: POST /api/records
     */
    private void createRecordAPI(String title, String description, 
                                 String recordType, List<FileMetadata> files) {
        CreateRecordRequest request = new CreateRecordRequest();
        request.setPatientId(verifiedPatientId);
        request.setTitle(title);
        request.setDescription(description);
        request.setRecordType(recordType);
        request.setFiles(files);
        
        Call<CreateRecordResponse> call = apiService.createRecord(request);
        call.enqueue(new Callback<CreateRecordResponse>() {
            @Override
            public void onResponse(Call<CreateRecordResponse> call, 
                                   Response<CreateRecordResponse> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(CreateRecordActivity.this, 
                        " Record created successfully!", 
                        Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    showError("Failed to create record");
                }
            }
            
            @Override
            public void onFailure(Call<CreateRecordResponse> call, Throwable t) {
                showLoading(false);
                showError("Network error");
            }
        });
    }
}

interface FileUploadCallback {
    void onSuccess(FileMetadata metadata);
    void onFailure(String error);
}
```

---

## 4.3 QR Code Scanner

**File:** QRScannerActivity.java

### Implementation using ZXing:

**Add dependency to uild.gradle:**

```gradle
dependencies {
    // QR Code Scanner
    implementation 'com.journeyapps:zxing-android-embedded:4.3.0'
}
```

### Complete Scanner Implementation:

```java
public class QRScannerActivity extends AppCompatActivity {
    
    private CaptureManager captureManager;
    private DecoratedBarcodeView barcodeView;
    private TextView tvInstruction;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);
        
        barcodeView = findViewById(R.id.barcodeView);
        tvInstruction = findViewById(R.id.tvInstruction);
        
        tvInstruction.setText("Point camera at patient's QR code");
        
        // Initialize scanner
        captureManager = new CaptureManager(this, barcodeView);
        captureManager.initializeFromIntent(getIntent(), savedInstanceState);
        captureManager.decode();
        
        // Set callback for scan result
        barcodeView.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (result != null) {
                    String scannedData = result.getText();
                    handleScannedQR(scannedData);
                }
            }
        });
    }
    
    /**
     * Handle scanned QR code
     * QR contains share-all token
     * API: GET /api/records/shared/:token
     */
    private void handleScannedQR(String token) {
        // Stop scanning
        barcodeView.pause();
        
        // Show loading
        tvInstruction.setText("Loading patient records...");
        
        // Fetch records using token
        Call<SharedRecordsResponse> call = apiService.getRecordsByShareToken(token);
        call.enqueue(new Callback<SharedRecordsResponse>() {
            @Override
            public void onResponse(Call<SharedRecordsResponse> call, 
                                   Response<SharedRecordsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SharedRecordsData data = response.body().getData();
                    
                    // Navigate to records list
                    Intent intent = new Intent(QRScannerActivity.this, SharedRecordsActivity.class);
                    intent.putExtra("patientName", data.getPatient().getFirstName() + " " + 
                                                   data.getPatient().getLastName());
                    intent.putExtra("token", token);
                    intent.putExtra("expiresAt", data.getExpiresAt());
                    startActivity(intent);
                    finish();
                    
                } else {
                    showError("Invalid or expired QR code");
                    finish();
                }
            }
            
            @Override
            public void onFailure(Call<SharedRecordsResponse> call, Throwable t) {
                showError("Network error");
                finish();
            }
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        captureManager.onResume();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        captureManager.onPause();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        captureManager.onDestroy();
    }
}
```

---

# 5. Lab Assistant Features

## 5.1 Lab Assistant Dashboard

**File:** `MainActivity.java` (using `labassistant` role)

### Role-Specific Configuration:
- **Title:** "Lab Assistant Dashboard"
- **Primary Action:** Create Lab Reports
- **Access:** Can scan patient QR codes to view shared history

### Implementation Details:
Lab Assistants share the same base architecture as Doctors but are restricted to "Lab Report" record types by default in the UI.

```java
// MainActivity.java role-based setup
} else if ("labassistant".equals(userRole)) {
    menu.findItem(R.id.nav_patients).setVisible(true);
    menu.findItem(R.id.nav_access_requests).setVisible(true);
    menu.findItem(R.id.nav_prescriptions).setTitle("Lab Reports");
}
```

---

# 6. Admin Features - Complete Implementation

## 6.1 Admin Dashboard

**File:** `AdminDashboardActivity.java`

### UI Structure:

```

   Admin Dashboard    [Logout]      

                                      
  System Overview               
  All systems operational             
                                      
   
     Platform Stats                  
           
     Total Users: 156         Records: 1,240      
     Patients: 102            Doctors: 45                
   
                                      
  [ Users]  [ Reviews]  [ Settings]
                                      
  User Management                     
   
    John Doe (Patient)                
   john.doe@email.com                 
   [Delete]                           
   
                                      
  AI Upload Reviews   [ 5]            
   
    Blood Test Report                 
   Patient: Jane Smith                
   AI Score: 0.85                     
   [Approve] [Reject] [Details]       
   
                                      
 [ FAB (+)]                             

```

### Features & API Endpoints:

| Button/Feature | Action | API Endpoint |
|----------------|--------|--------------|
| **Stats Overview** | View system-wide metrics | GET /api/admin/stats |
| **Manage Users** | View and delete users | GET /api/admin/users, DELETE /api/admin/users/:id |
| **AI Reviews** | Moderate AI-assisted uploads | GET /api/admin/reviews |
| **Approve Review**| Confirm AI upload | GET /api/admin/reviews/:id/approve |
| **Reject Review** | Decline AI upload | GET /api/admin/reviews/:id/reject |
| **Logout** | Securely exit admin session | - |

### Complete Implementation:

```java
public class AdminDashboardActivity extends BaseActivity {

    private ActivityAdminDashboardBinding binding;
    private AdminViewModel viewModel;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // 1. Security: Role Check
        sharedPrefManager = SharedPrefManager.getInstance(this);
        if (!"admin".equals(sharedPrefManager.getUserRole())) {
            Toast.makeText(this, "Access Denied", Toast.LENGTH_LONG).show();
            logout();
            return;
        }

        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 2. Setup UI
        setSupportActionBar(binding.toolbar);
        setupRecyclerViews();
        setupObservers();
        setupListeners();

        // 3. Load Data
        refreshData();
    }

    private void refreshData() {
        viewModel.fetchStats();
        viewModel.fetchUsers();
        viewModel.fetchReviews();
    }

    private void setupObservers() {
        // Observe Platform Stats
        viewModel.getStats().observe(this, stats -> {
            binding.textTotalUsers.setText(String.valueOf(stats.totalUsers));
            binding.textTotalRecords.setText(String.valueOf(stats.totalRecords));
            binding.textTotalPatients.setText(String.valueOf(stats.totalPatients));
            binding.textTotalDoctors.setText(String.valueOf(stats.totalDoctors));
        });

        // Observe User List
        viewModel.getUsers().observe(this, users -> userAdapter.submitList(users));

        // Observe AI Reviews
        viewModel.getReviews().observe(this, reviews -> {
            reviewAdapter.submitList(reviews);
            binding.reviewCountBadge.setText(String.valueOf(reviews.size()));
            binding.reviewCountBadge.setVisibility(reviews.isEmpty() ? View.GONE : View.VISIBLE);
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout(); // Inherited from BaseActivity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
```

---

# 7. Common Features

## 7.1 Profile Management
**File:** `SettingsFragment.java`, `SettingsViewModel.java`
- View and update user profile (First Name, Last Name, Email).
- Role is read-only for users.
- Persistent storage using `SharedPrefManager`.

## 7.2 Notifications System
**File:** `MainActivity.java`
- Role-based notification badges on the navigation bar.
- Patient: Shows count of pending access requests.
- (Future): Push notifications via Firebase Cloud Messaging.

## 7.3 Secure File Storage (Cloudflare R2)
**File:** `AddRecordActivity.java`
- Records are uploaded as `MultipartBody` parts.
- Backend manages the storage in Cloudflare R2 and returns a permanent URL.
- Progress tracking implemented using `ProgressRequestBody`.

## 7.4 Offline Sync (Room Database)
**File:** `SyncWorker.java`, `Repository.java`
- Local data persistence using Room.
- Background synchronization using WorkManager.
- Bidirectional sync: Pulls latest records and pushes pending local changes when online.

---

# 8. API Reference

The application uses Retrofit for networking. API interfaces are located in `com.example.medilocker.data.remote.api`.

## 8.1 AuthApi
- `POST /auth/register`: Register a new user (Patient, Doctor, Lab Assistant).
- `POST /auth/login`: Authenticate and receive JWT + Refresh Token.
- `POST /auth/verify-otp`: Verify email using 6-digit OTP.
- `GET /auth/profile`: Fetch current user details.
- `PUT /auth/profile`: Update profile info.

## 8.2 MedicalRecordsApi
- `GET /records/me`: Fetch all records for the logged-in patient.
- `GET /records/shared`: Fetch records shared with the doctor.
- `POST /records`: Upload a new record (Supports Multipart for images).
- `POST /records/{id}/share`: Share a record with another user.
- `POST /records/upload-url`: Get a pre-signed URL for direct cloud uploads.

## 8.3 AccessRequestsApi
- `GET /access-requests/pending`: Doctors see requests they sent; Patients see requests they received.
- `POST /access-requests`: Request access to a patient's EHR.
- `PUT /access-requests/{id}/approve`: Approve a pending request.
- `PUT /access-requests/{id}/deny`: Deny a pending request.

## 8.4 AdminApi
- `GET /stats`: Platform-wide statistics.
- `GET /users`: List all registered users for moderation.
- `DELETE /users/{id}`: Ban/Remove a user.
- `GET /reviews`: List records flagged for manual AI review.

---

# 9. File Management

## 9.1 Upload Strategy
- **Multipart Uploads**: Files are sent as `MultipartBody.Part` along with metadata (`diagnosis`, `recordType`).
- **Progress Tracking**: `ProgressRequestBody` wraps the standard `RequestBody` to provide real-time percentage updates to the UI.
- **Uri to Bytes**: `AddRecordActivity` converts content Uris to byte arrays for secure transmission without requiring broad file permissions.

## 9.2 Storage Backend
- **Cloudflare R2**: All medical images and PDFs are stored in Cloudflare R2 buckets.
- **Permanent URLs**: The backend generates permanent URLs (or expiring ones) which are saved in the `fileUrl` field of the `MedicalRecord` entity.

## 9.3 Local Caching
- **Room Database**: Records are cached locally in the `medical_records` table.
- **Image Caching**: Glide is used to cache and display remote images efficiently.

---

# 10. Testing Guide

## 10.1 Unit Tests (`src/test`)
- Use JUnit 4 for business logic and ViewModel testing.
- Mock repositories and API services using Mockito.
- **Run command**: `./gradlew test`

## 10.2 Instrumented Tests (`src/androidTest`)
- Use Espresso for UI testing and navigation flows.
- Automated Login tests ensure the Auth flow remains stable across builds.
- **Run command**: `./gradlew connectedAndroidTest`

## 10.3 Manual Testing Checklist
- [ ] Login/Register with different roles.
- [ ] Upload record with and without internet (Verify Sync).
- [ ] Patient approves an access request from a Doctor.
- [ ] Admin bans a user and verifies they cannot log back in.

