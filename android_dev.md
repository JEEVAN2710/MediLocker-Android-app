# Android EHR App Development Guide


## ✅ IMPLEMENTATION CHECKLIST

### Phase 1: Authentication (Priority: High)
- [x] Create LoginActivity with email/password fields
- [x] Create RegisterActivity with role selection (Patient/Doctor)
- [x] Implement OTPVerificationActivity with 6-digit OTP input
- [x] Add "Resend OTP" functionality with countdown timer
- [x] Implement SharedPrefManager to store JWT token
- [x] Add session management (auto-logout on token expiry)
- [x] Handle API errors (invalid credentials, network errors)

### Phase 2: Dashboard & Navigation (Priority: High)
- [x] Create PatientDashboardActivity with bottom navigation
- [x] Create DoctorDashboardActivity with tabs (My Records, Shared, Requests)
- [x] Implement role-based navigation after login
- [x] Add logout functionality in profile menu
- [x] Create profile page showing user details

### Phase 3: Records Management (Priority: High)
- [x] Implement RecyclerView to display record list
- [x] Create RecordDetailActivity to show full record details
- [x] Add file download functionality (PDF, images)
- [x] Implement CreateRecordActivity for doctors
- [x] Add file picker for uploading files (images, PDFs)
- [x] Implement multipart/form-data upload with Retrofit
- [x] Add delete record functionality (with confirmation dialog)
- [x] Show presigned URLs for file preview

### Phase 4: Sharing Features (Priority: Medium)
- [x] Add "Share Record" button in RecordDetailActivity
- [x] Create dialog to input recipient email
- [x] Implement share API call
- [x] Show "Shared with Me" section in patient dashboard
- [x] Display shared records in separate tab for doctors

### Phase 5: Access Requests (Priority: Medium)
- [x] Create AccessRequestsActivity for patients
- [x] Show list of pending/approved/denied requests
- [x] Implement approve/deny buttons with confirmation
- [x] Create "Request Access" feature for doctors
- [x] Show sent requests status for doctors
- [x] Add notification badge for pending requests
- [x] Implement cancel request functionality

### Phase 6: QR Code Features (Priority: Medium)
- [x] Integrate ZXing library for QR code generation
- [x] Create QR generation dialog showing QR image
- [x] Add "Download QR" functionality
- [x] Implement QR scanner activity using camera
- [x] Handle QR token verification
- [x] Show record details from scanned QR
- [x] Display QR expiration timer

### Phase 7: Admin Panel (Priority: Low)
- [x] Create AdminDashboardActivity
- [x] Show system statistics (user counts, record counts)
- [x] Implement user management (list, delete)
- [x] Add search functionality for users

### Phase 8: UI/UX Polish (Priority: Low)
- [x] Add material design components
- [x] Implement pull-to-refresh on lists
- [x] Add loading indicators for API calls
- [x] Show toast messages for success/error
- [x] Add empty state views
- [x] Implement error handling UI
- [x] Add animations for transitions
- [x] Improve file upload progress indicator

### Phase 9: Testing & Optimization (Priority: Low)
- [x] Test on different screen sizes
- [x] Test with slow network conditions
- [x] Handle offline scenarios gracefully
- [x] Test file upload/download with large files
- [x] Verify all API integrations
- [x] Test role-based access controls
- [x] Performance optimization (image caching, list pagination)

---

## 🚀 QUICK START PROMPT

**Goal**: Build a native Android app (Java) that connects to your existing EHR backend, replicating all web features with mobile-optimized UI.

**Backend API**: `https://your-backend.onrender.com/api`

**Key Features to Implement**:
- User authentication (Login, Register, OTP verification)
- Role-based dashboards (Patient, Doctor, Admin)
- Medical record management (Create, View, Share)
- Access request system (Request, Approve, Deny)
- QR code generation and scanning
- File upload/download (images, PDFs)
- Profile management

---

## 📋 TABLE OF CONTENTS

1. [Backend API Reference](#backend-api-reference)
2. [Project Setup](#project-setup)
3. [Architecture Overview](#architecture-overview)
4. [Essential Dependencies](#essential-dependencies)
5. [Core Components](#core-components)
6. [Implementation Checklist](#implementation-checklist)
7. [Code Snippets](#code-snippets)

---

## 🔌 BACKEND API REFERENCE

### Base Configuration
```java
public class ApiConfig {
    public static final String BASE_URL = "https://your-backend.onrender.com/api/";
    public static final int TIMEOUT = 30; // seconds
}
```

### Authentication Endpoints

#### 1. Register
```
POST /auth/register
Content-Type: application/json

Request:
{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123",
    "role": "patient" | "doctor",
    "phoneNumber": "+1234567890"
}

Response (200):
{
    "message": "Registration successful. Please verify OTP sent to your email",
    "userId": "user_id_here"
}
```

#### 2. Verify OTP
```
POST /auth/verify-otp
Content-Type: application/json

Request:
{
    "email": "john@example.com",
    "otp": "123456"
}

Response (200):
{
    "message": "Email verified successfully",
    "token": "jwt_token_here",
    "user": {
        "id": "user_id",
        "name": "John Doe",
        "email": "john@example.com",
        "role": "patient",
        "isVerified": true
    }
}
```

#### 3. Login
```
POST /auth/login
Content-Type: application/json

Request:
{
    "email": "john@example.com",
    "password": "password123"
}

Response (200):
{
    "token": "jwt_token_here",
    "user": {
        "id": "user_id",
        "name": "John Doe",
        "email": "john@example.com",
        "role": "patient",
        "isVerified": true
    }
}
```

#### 4. Resend OTP
```
POST /auth/resend-otp
Content-Type: application/json

Request:
{
    "email": "john@example.com"
}

Response (200):
{
    "message": "OTP resent successfully"
}
```

#### 5. Change Password
```
PUT /auth/change-password
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
    "currentPassword": "oldpass123",
    "newPassword": "newpass123"
}

Response (200):
{
    "message": "Password changed successfully"
}
```

### Record Endpoints

#### 6. Get All Records
```
GET /records
Authorization: Bearer {token}

Response (200):
[
    {
        "_id": "record_id",
        "title": "Blood Test Results",
        "description": "Annual checkup blood work",
        "date": "2024-01-15T10:30:00Z",
        "patientId": "patient_id",
        "createdBy": "doctor_id",
        "fileKey": "files/record.pdf",
        "fileName": "blood_test.pdf",
        "fileType": "application/pdf",
        "fileSize": 125000,
        "fileUrl": "presigned_url_here",
        "sharedWith": [
            {
                "userId": "doctor_id",
                "sharedAt": "2024-01-16T09:00:00Z"
            }
        ],
        "createdAt": "2024-01-15T10:30:00Z"
    }
]
```

#### 7. Get Single Record
```
GET /records/:id
Authorization: Bearer {token}

Response (200):
{
    "_id": "record_id",
    "title": "Blood Test Results",
    "description": "Detailed description",
    "date": "2024-01-15T10:30:00Z",
    "fileUrl": "presigned_url_here",
    // ... other fields
}
```

#### 8. Create Record
```
POST /records
Authorization: Bearer {token}
Content-Type: multipart/form-data

Form Data:
- title: "X-Ray Report"
- description: "Chest X-ray"
- date: "2024-01-20"
- patientEmail: "patient@example.com" (for doctors)
- file: [binary file data]

Response (200):
{
    "message": "Record created successfully",
    "record": { /* record object */ }
}
```

#### 9. Delete Record
```
DELETE /records/:id
Authorization: Bearer {token}

Response (200):
{
    "message": "Record deleted successfully"
}
```

#### 10. Share Record
```
POST /records/:id/share
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
    "recipientEmail": "doctor@example.com"
}

Response (200):
{
    "message": "Record shared successfully"
}
```

#### 11. Get Shared Records
```
GET /records/shared
Authorization: Bearer {token}

Response (200):
[
    /* Array of records shared with current user */
]
```

### Access Request Endpoints

#### 12. Create Access Request
```
POST /access-requests
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
    "patientEmail": "patient@example.com",
    "message": "Need access for treatment"
}

Response (200):
{
    "message": "Access request sent successfully",
    "accessRequest": {
        "_id": "request_id",
        "doctorId": "doctor_id",
        "patientId": "patient_id",
        "status": "pending",
        "message": "Need access for treatment",
        "requestDate": "2024-01-20T10:00:00Z"
    }
}
```

#### 13. Get Received Requests (Patient)
```
GET /access-requests/received
Authorization: Bearer {token}

Response (200):
[
    {
        "_id": "request_id",
        "doctorId": {
            "_id": "doctor_id",
            "name": "Dr. Smith",
            "email": "drsmith@example.com"
        },
        "patientId": "patient_id",
        "status": "pending",
        "message": "Need access",
        "requestDate": "2024-01-20T10:00:00Z"
    }
]
```

#### 14. Get Sent Requests (Doctor)
```
GET /access-requests/sent
Authorization: Bearer {token}

Response (200):
[
    {
        "_id": "request_id",
        "doctorId": "doctor_id",
        "patientId": {
            "_id": "patient_id",
            "name": "John Doe",
            "email": "john@example.com"
        },
        "status": "approved",
        "responseDate": "2024-01-20T11:00:00Z"
    }
]
```

#### 15. Approve Access Request
```
PUT /access-requests/:id/approve
Authorization: Bearer {token}

Response (200):
{
    "message": "Access request approved successfully"
}
```

#### 16. Deny Access Request
```
PUT /access-requests/:id/deny
Authorization: Bearer {token}

Response (200):
{
    "message": "Access request denied successfully"
}
```

#### 17. Cancel Access Request
```
DELETE /access-requests/:id
Authorization: Bearer {token}

Response (200):
{
    "message": "Access request cancelled successfully"
}
```

### QR Code Endpoints

#### 18. Generate QR Code
```
POST /qr/generate/:recordId
Authorization: Bearer {token}

Response (200):
{
    "token": "unique_qr_token",
    "expiresAt": "2024-01-21T10:00:00Z",
    "qrUrl": "https://yourapp.com/qr/unique_qr_token"
}
```

#### 19. Verify QR Code
```
GET /qr/verify/:token

Response (200):
{
    "record": {
        "_id": "record_id",
        "title": "Medical Record",
        "description": "Details",
        "date": "2024-01-20",
        "fileUrl": "presigned_url",
        "patient": {
            "name": "John Doe"
        }
    }
}
```

### Admin Endpoints

#### 20. Get All Users
```
GET /admin/users
Authorization: Bearer {token} (Admin only)

Response (200):
[
    {
        "_id": "user_id",
        "name": "User Name",
        "email": "user@example.com",
        "role": "patient",
        "isVerified": true,
        "createdAt": "2024-01-01T00:00:00Z"
    }
]
```

#### 21. Delete User
```
DELETE /admin/users/:id
Authorization: Bearer {token} (Admin only)

Response (200):
{
    "message": "User deleted successfully"
}
```

#### 22. Get System Stats
```
GET /admin/stats
Authorization: Bearer {token} (Admin only)

Response (200):
{
    "totalUsers": 150,
    "totalPatients": 100,
    "totalDoctors": 45,
    "totalAdmins": 5,
    "totalRecords": 500,
    "totalAccessRequests": 75
}
```

---

## ⚙️ PROJECT SETUP

### Android Studio Configuration
```
Min SDK: 24 (Android 7.0)
Target SDK: 34 (Android 14)
Compile SDK: 34
Java Version: 11
Build System: Gradle
```

### Create New Project
1. File → New → New Project
2. Select "Empty Activity"
3. Name: `EHRMobile`
4. Package: `com.ehr.mobile`
5. Language: Java
6. Minimum SDK: API 24

---

## 🏗️ ARCHITECTURE OVERVIEW

```
app/
├── src/main/java/com/ehr/mobile/
│   ├── activities/          # All Activity classes
│   │   ├── LoginActivity.java
│   │   ├── RegisterActivity.java
│   │   ├── OTPVerificationActivity.java
│   │   ├── PatientDashboardActivity.java
│   │   ├── DoctorDashboardActivity.java
│   │   ├── RecordDetailActivity.java
│   │   ├── CreateRecordActivity.java
│   │   ├── AccessRequestsActivity.java
│   │   └── QRScanActivity.java
│   ├── models/              # Data models
│   │   ├── User.java
│   │   ├── Record.java
│   │   ├── AccessRequest.java
│   │   └── ApiResponse.java
│   ├── api/                 # Retrofit API interfaces
│   │   ├── ApiService.java
│   │   ├── ApiClient.java
│   │   └── AuthInterceptor.java
│   ├── adapters/            # RecyclerView adapters
│   │   ├── RecordAdapter.java
│   │   └── AccessRequestAdapter.java
│   ├── utils/               # Utility classes
│   │   ├── SharedPrefManager.java
│   │   ├── Constants.java
│   │   └── FileUtils.java
│   └── MainActivity.java
└── res/
    ├── layout/              # XML layouts
    ├── drawable/            # Images, icons
    ├── values/              # Strings, colors, styles
    └── menu/                # Menu resources
```

---

## 📦 ESSENTIAL DEPENDENCIES

### build.gradle (Module: app)
```gradle
android {
    compileSdk 34
    
    defaultConfig {
        applicationId "com.ehr.mobile"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }
    
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_11
        targetCompatibility JavaVersion.VERSION_11
    }
}

dependencies {
    // Core Android
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    
    // Retrofit (API calls)
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    implementation 'com.squareup.okhttp3:logging-interceptor:4.11.0'
    
    // Image Loading
    implementation 'com.github.bumptech.glide:glide:4.16.0'
    annotationProcessor 'com.github.bumptech.glide:compiler:4.16.0'
    
    // QR Code
    implementation 'com.journeyapps:zxing-android-embedded:4.3.0'
    implementation 'com.google.zxing:core:3.5.2'
    
    // File Picker
    implementation 'com.github.dhaval2404:imagepicker:2.1'
    
    // PDF Viewer
    implementation 'com.github.barteksc:android-pdf-viewer:3.2.0-beta.1'
    
    // RecyclerView
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'androidx.cardview:cardview:1.0.0'
    
    // SwipeRefreshLayout
    implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
}
```

### settings.gradle
```gradle
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

### AndroidManifest.xml Permissions
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE"
    android:maxSdkVersion="32" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />

<application
    android:usesCleartextTraffic="true"
    android:networkSecurityConfig="@xml/network_security_config"
    ... >
```

### res/xml/network_security_config.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="true">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

---

## 🔧 CORE COMPONENTS

### 1. API Client (ApiClient.java)
```java
public class ApiClient {
    private static Retrofit retrofit = null;
    
    public static Retrofit getClient() {
        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor())
                .addInterceptor(new HttpLoggingInterceptor()
                    .setLevel(HttpLoggingInterceptor.Level.BODY))
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
            
            retrofit = new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        }
        return retrofit;
    }
}
```

### 2. Auth Interceptor (AuthInterceptor.java)
```java
public class AuthInterceptor implements Interceptor {
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String token = SharedPrefManager.getInstance(context).getToken();
        
        if (token != null) {
            request = request.newBuilder()
                .header("Authorization", "Bearer " + token)
                .build();
        }
        return chain.proceed(request);
    }
}
```

### 3. API Service (ApiService.java)
```java
public interface ApiService {
    // Auth
    @POST("auth/register")
    Call<ApiResponse> register(@Body RegisterRequest request);
    
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);
    
    @POST("auth/verify-otp")
    Call<LoginResponse> verifyOtp(@Body OTPRequest request);
    
    @POST("auth/resend-otp")
    Call<ApiResponse> resendOtp(@Body EmailRequest request);
    
    @PUT("auth/change-password")
    Call<ApiResponse> changePassword(@Body ChangePasswordRequest request);
    
    // Records
    @GET("records")
    Call<List<Record>> getAllRecords();
    
    @GET("records/{id}")
    Call<Record> getRecord(@Path("id") String id);
    
    @Multipart
    @POST("records")
    Call<RecordResponse> createRecord(
        @Part("title") RequestBody title,
        @Part("description") RequestBody description,
        @Part("date") RequestBody date,
        @Part("patientEmail") RequestBody patientEmail,
        @Part MultipartBody.Part file
    );
    
    @DELETE("records/{id}")
    Call<ApiResponse> deleteRecord(@Path("id") String id);
    
    @POST("records/{id}/share")
    Call<ApiResponse> shareRecord(
        @Path("id") String id,
        @Body ShareRequest request
    );
    
    @GET("records/shared")
    Call<List<Record>> getSharedRecords();
    
    // Access Requests
    @POST("access-requests")
    Call<AccessRequestResponse> createAccessRequest(@Body AccessRequestRequest request);
    
    @GET("access-requests/received")
    Call<List<AccessRequest>> getReceivedRequests();
    
    @GET("access-requests/sent")
    Call<List<AccessRequest>> getSentRequests();
    
    @PUT("access-requests/{id}/approve")
    Call<ApiResponse> approveRequest(@Path("id") String id);
    
    @PUT("access-requests/{id}/deny")
    Call<ApiResponse> denyRequest(@Path("id") String id);
    
    @DELETE("access-requests/{id}")
    Call<ApiResponse> cancelRequest(@Path("id") String id);
    
    // QR Code
    @POST("qr/generate/{recordId}")
    Call<QRResponse> generateQR(@Path("recordId") String recordId);
    
    @GET("qr/verify/{token}")
    Call<QRVerifyResponse> verifyQR(@Path("token") String token);
    
    // Admin
    @GET("admin/users")
    Call<List<User>> getAllUsers();
    
    @DELETE("admin/users/{id}")
    Call<ApiResponse> deleteUser(@Path("id") String id);
    
    @GET("admin/stats")
    Call<StatsResponse> getStats();
}
```

### 4. SharedPrefManager (SharedPrefManager.java)
```java
public class SharedPrefManager {
    private static SharedPrefManager instance;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "EHRPrefs";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_ROLE = "userRole";
    
    private SharedPrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    
    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context.getApplicationContext());
        }
        return instance;
    }
    
    public void saveUser(String token, User user) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_USER_ID, user.getId());
        editor.putString(KEY_USER_NAME, user.getName());
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        editor.putString(KEY_USER_ROLE, user.getRole());
        editor.apply();
    }
    
    public String getToken() {
        return sharedPreferences.getString(KEY_TOKEN, null);
    }
    
    public String getUserRole() {
        return sharedPreferences.getString(KEY_USER_ROLE, null);
    }
    
    public boolean isLoggedIn() {
        return getToken() != null;
    }
    
    public void logout() {
        sharedPreferences.edit().clear().apply();
    }
}
```

### 5. Model Classes

**User.java**
```java
public class User {
    private String id;
    private String name;
    private String email;
    private String role;
    private String phoneNumber;
    private boolean isVerified;
    
    // Constructor, getters, setters
}
```

**Record.java**
```java
public class Record {
    private String _id;
    private String title;
    private String description;
    private String date;
    private String patientId;
    private String createdBy;
    private String fileKey;
    private String fileName;
    private String fileType;
    private long fileSize;
    private String fileUrl;
    private List<SharedWith> sharedWith;
    private QRCode qrCode;
    private String createdAt;
    
    // Nested class
    public static class SharedWith {
        private String userId;
        private String sharedAt;
    }
    
    public static class QRCode {
        private String token;
        private String expiresAt;
    }
    
    // Getters, setters
}
```

**AccessRequest.java**
```java
public class AccessRequest {
    private String _id;
    private Doctor doctorId;
    private Patient patientId;
    private String status; // pending, approved, denied
    private String message;
    private String requestDate;
    private String responseDate;
    
    public static class Doctor {
        private String _id;
        private String name;
        private String email;
    }
    
    public static class Patient {
        private String _id;
        private String name;
        private String email;
    }
    
    // Getters, setters
}
```

---


## 💻 KEY CODE SNIPPETS

### Login Implementation
```java
// LoginActivity.java
private void loginUser(String email, String password) {
    progressBar.setVisibility(View.VISIBLE);
    
    LoginRequest request = new LoginRequest(email, password);
    ApiService api = ApiClient.getClient().create(ApiService.class);
    
    api.login(request).enqueue(new Callback<LoginResponse>() {
        @Override
        public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
            progressBar.setVisibility(View.GONE);
            
            if (response.isSuccessful() && response.body() != null) {
                LoginResponse loginResponse = response.body();
                
                // Save to SharedPreferences
                SharedPrefManager.getInstance(LoginActivity.this)
                    .saveUser(loginResponse.getToken(), loginResponse.getUser());
                
                // Navigate based on role
                String role = loginResponse.getUser().getRole();
                Intent intent;
                if (role.equals("patient")) {
                    intent = new Intent(LoginActivity.this, PatientDashboardActivity.class);
                } else if (role.equals("doctor")) {
                    intent = new Intent(LoginActivity.this, DoctorDashboardActivity.class);
                } else {
                    intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                }
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
            }
        }
        
        @Override
        public void onFailure(Call<LoginResponse> call, Throwable t) {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    });
}
```

### File Upload Implementation
```java
// CreateRecordActivity.java
private void uploadRecord(String title, String desc, String date, File file) {
    RequestBody titleBody = RequestBody.create(MediaType.parse("text/plain"), title);
    RequestBody descBody = RequestBody.create(MediaType.parse("text/plain"), desc);
    RequestBody dateBody = RequestBody.create(MediaType.parse("text/plain"), date);
    
    RequestBody fileBody = RequestBody.create(MediaType.parse("multipart/form-data"), file);
    MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", file.getName(), fileBody);
    
    ApiService api = ApiClient.getClient().create(ApiService.class);
    api.createRecord(titleBody, descBody, dateBody, filePart).enqueue(new Callback<RecordResponse>() {
        @Override
        public void onResponse(Call<RecordResponse> call, Response<RecordResponse> response) {
            if (response.isSuccessful()) {
                Toast.makeText(CreateRecordActivity.this, "Record created", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
        
        @Override
        public void onFailure(Call<RecordResponse> call, Throwable t) {
            Toast.makeText(CreateRecordActivity.this, "Upload failed", Toast.LENGTH_SHORT).show();
        }
    });
}
```

### RecyclerView Adapter
```java
// RecordAdapter.java
public class RecordAdapter extends RecyclerView.Adapter<RecordAdapter.ViewHolder> {
    private List<Record> records;
    private OnRecordClickListener listener;
    
    public interface OnRecordClickListener {
        void onRecordClick(Record record);
    }
    
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_record, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Record record = records.get(position);
        holder.tvTitle.setText(record.getTitle());
        holder.tvDate.setText(record.getDate());
        holder.tvDescription.setText(record.getDescription());
        
        holder.itemView.setOnClickListener(v -> listener.onRecordClick(record));
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvDescription;
        
        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }
    }
}
```

### QR Code Generation
```java
// QRDialogFragment.java
private void generateQR(String recordId) {
    ApiService api = ApiClient.getClient().create(ApiService.class);
    api.generateQR(recordId).enqueue(new Callback<QRResponse>() {
        @Override
        public void onResponse(Call<QRResponse> call, Response<QRResponse> response) {
            if (response.isSuccessful() && response.body() != null) {
                String qrUrl = "https://yourapp.com/qr/" + response.body().getToken();
                
                // Generate QR bitmap
                try {
                    BarcodeEncoder encoder = new BarcodeEncoder();
                    Bitmap bitmap = encoder.encodeBitmap(qrUrl, BarcodeFormat.QR_CODE, 512, 512);
                    imageViewQR.setImageBitmap(bitmap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        
        @Override
        public void onFailure(Call<QRResponse> call, Throwable t) {
            Toast.makeText(getContext(), "QR generation failed", Toast.LENGTH_SHORT).show();
        }
    });
}
```

### QR Code Scanning
```java
// QRScanActivity.java
private void initQRScanner() {
    IntentIntegrator integrator = new IntentIntegrator(this);
    integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
    integrator.setPrompt("Scan QR Code");
    integrator.setCameraId(0);
    integrator.setBeepEnabled(true);
    integrator.setBarcodeImageEnabled(false);
    integrator.initiateScan();
}

@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
    if (result != null && result.getContents() != null) {
        String scannedUrl = result.getContents();
        String token = extractTokenFromUrl(scannedUrl);
        verifyQRToken(token);
    }
}

private void verifyQRToken(String token) {
    ApiService api = ApiClient.getClient().create(ApiService.class);
    api.verifyQR(token).enqueue(new Callback<QRVerifyResponse>() {
        @Override
        public void onResponse(Call<QRVerifyResponse> call, Response<QRVerifyResponse> response) {
            if (response.isSuccessful()) {
                // Show record details
                Record record = response.body().getRecord();
                showRecordDetails(record);
            }
        }
        
        @Override
        public void onFailure(Call<QRVerifyResponse> call, Throwable t) {
            Toast.makeText(QRScanActivity.this, "Invalid QR code", Toast.LENGTH_SHORT).show();
        }
    });
}
```

---

## 🎨 UI LAYOUT EXAMPLES

### activity_login.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="24dp">
    
    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="EHR Login"
        android:textSize="28sp"
        android:textStyle="bold" />
    
    <EditText
        android:id="@+id/etEmail"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Email"
        android:inputType="textEmailAddress"
        android:layout_marginTop="32dp" />
    
    <EditText
        android:id="@+id/etPassword"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Password"
        android:inputType="textPassword"
        android:layout_marginTop="16dp" />
    
    <Button
        android:id="@+id/btnLogin"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Login"
        android:layout_marginTop="24dp" />
    
    <ProgressBar
        android:id="@+id/progressBar"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center"
        android:visibility="gone" />
</LinearLayout>
```

### item_record.xml (RecyclerView item)
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.cardview.widget.CardView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="8dp"
    app:cardElevation="4dp"
    app:cardCornerRadius="8dp">
    
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">
        
        <TextView
            android:id="@+id/tvTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Record Title"
            android:textSize="18sp"
            android:textStyle="bold" />
        
        <TextView
            android:id="@+id/tvDate"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="2024-01-20"
            android:textSize="14sp"
            android:layout_marginTop="4dp" />
        
        <TextView
            android:id="@+id/tvDescription"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Description"
            android:textSize="14sp"
            android:layout_marginTop="8dp"
            android:maxLines="2" />
    </LinearLayout>
</androidx.cardview.widget.CardView>
```

---

## 🚀 GETTING STARTED

### Step 1: Clone/Setup
1. Open Android Studio
2. Create new project or use existing
3. Add all dependencies to `build.gradle`
4. Sync Gradle files

### Step 2: Configure Backend URL
Update `Constants.java`:
```java
public class Constants {
    public static final String BASE_URL = "https://your-backend.onrender.com/api/";
}
```

### Step 3: Build Core Components
1. Create `ApiClient.java`, `ApiService.java`
2. Implement `SharedPrefManager.java`
3. Create all model classes (User, Record, AccessRequest)

### Step 4: Implement Authentication
1. Build Login/Register/OTP screens
2. Test login flow with backend
3. Verify token storage

### Step 5: Build Dashboards
1. Patient dashboard with record list
2. Doctor dashboard with tabs
3. Test role-based navigation

### Step 6: Implement Features Incrementally
Follow the implementation checklist above, testing each feature as you build.

---

## 📝 NOTES

- **Testing**: Use Android emulator or physical device
- **Debugging**: Enable OkHttp logging to see API requests/responses
- **File Permissions**: Request runtime permissions for Android 6.0+
- **Network Security**: Ensure backend uses HTTPS in production
- **Token Expiry**: Implement refresh token logic (future enhancement)
- **Push Notifications**: Consider Firebase Cloud Messaging for access request notifications

---

**Ready to build!** Start with authentication, then move to dashboards, and gradually add features. Test each API endpoint as you integrate it.


🌐 CONNECTING TO PRODUCTION RENDER BACKEND

### Overview

Your Render backend is already deployed at: `https://ehr-backend-uedr.onrender.com`

To connect your Android app to this production backend, you need to:
1. Update Android app configuration
2. Configure backend CORS settings
3. Handle network security
4. Test the connection

---

### Step 1: Update Android App Base URL

**Location**: `app/src/main/java/com/ehr/mobile/utils/Constants.java`

```java
public class Constants {
    // PRODUCTION - Render Backend
    public static final String BASE_URL = "https://ehr-backend-uedr.onrender.com/api/";
    
    // DEVELOPMENT - Local Backend (for testing)
    // public static final String BASE_URL = "http://10.0.2.2:5000/api/";  // Android emulator
    // public static final String BASE_URL = "http://192.168.1.x:5000/api/"; // Physical device
    
    public static final int TIMEOUT = 30; // seconds
}
```

**Important Notes:**
- ✅ Use **HTTPS** (https://) for production
- ✅ Include **/api/** at the end
- ✅ Set 30-second timeout (Render can take time to wake up from sleep)

---

### Step 2: Configure Backend CORS for Android

Your backend needs to accept requests from Android app.

**Edit `e:\EHR\src\app.js`** - Update CORS configuration:

```javascript
// Current CORS config
const allowedOrigins = process.env.CORS_ORIGIN
  ? process.env.CORS_ORIGIN.split(',').map(origin => origin.trim())
  : ['*'];

app.use(cors({
  origin: function (origin, callback) {
    // Allow requests with no origin (mobile apps, Postman, etc.)
    if (!origin) return callback(null, true);
    
    if (allowedOrigins.indexOf('*') !== -1 || allowedOrigins.indexOf(origin) !== -1) {
      callback(null, true);
    } else {
      callback(new Error('Not allowed by CORS'));
    }
  },
  methods: ['GET', 'POST', 'PUT', 'DELETE', 'OPTIONS'],
  credentials: true,
  allowedHeaders: ['Content-Type', 'Authorization']
}));
```

**Why this works for Android:**
- Mobile apps don't send an `origin` header
- The `if (!origin)` check allows mobile app requests
- This is secure because authentication still required via JWT

---

### Step 3: Update Render Environment Variables

**On Render Dashboard:**

1. Go to your backend service: https://dashboard.render.com
2. Select your `ehr-backend` service
3. Go to **Environment** tab
4. Update `CORS_ORIGIN`:

```bash
# Option 1: Allow all origins (easiest for development)
CORS_ORIGIN=*

# Option 2: Specific origins only (more secure)
CORS_ORIGIN=https://ehr-frontend-zeta.vercel.app,https://yourdomain.com
```

**Note:** Since mobile apps don't send origin, either option works. The `*` is safe because authentication (JWT) is still required.

5. Click **Save Changes**
6. Service will automatically redeploy

---

### Step 4: Network Security Configuration (Android)

**Android 9+ requires cleartext traffic to be explicitly allowed for HTTP, but since you're using HTTPS, you're already secure!**

**Verify `res/xml/network_security_config.xml`:**

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <!-- Production: Trust system certificates for HTTPS -->
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
    
    <!-- Development: Allow localhost for testing -->
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="true">10.0.2.2</domain>
        <domain includeSubdomains="true">localhost</domain>
    </domain-config>
</network-security-config>
```

**And in `AndroidManifest.xml`:**

```xml
<application
    android:networkSecurityConfig="@xml/network_security_config"
    android:usesCleartextTraffic="false"
    ... >
```

**What this does:**
- ✅ Allows HTTPS to Render backend (secure)
- ✅ Blocks cleartext HTTP (protects users)
- ✅ Allows localhost for development testing

---

### Step 5: Handle Render Cold Starts

Render free tier **sleeps after 15 minutes of inactivity** and takes **30-50 seconds to wake up**.

**Implement Loading State in Android:**

```java
// In your login activity
private void loginUser(String email, String password) {
    progressBar.setVisibility(View.VISIBLE);
    loginButton.setEnabled(false);
    
    // Show helpful message
    Toast.makeText(this, "Connecting to server... (may take 30s if sleeping)", 
                   Toast.LENGTH_LONG).show();
    
    Call<LoginResponse> call = apiService.login(new LoginRequest(email, password));
    call.enqueue(new Callback<LoginResponse>() {
        @Override
        public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
            progressBar.setVisibility(View.GONE);
            loginButton.setEnabled(true);
            
            if (response.isSuccessful()) {
                // Handle success
            }
        }
        
        @Override
        public void onFailure(Call<LoginResponse> call, Throwable t) {
            progressBar.setVisibility(View.GONE);
            loginButton.setEnabled(true);
            
            // User-friendly error
            if (t instanceof java.net.SocketTimeoutException) {
                Toast.makeText(LoginActivity.this, 
                    "Server is waking up, please try again in 30 seconds", 
                    Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(LoginActivity.this, 
                    "Connection error: " + t.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        }
    });
}
```

**Increase Retrofit Timeout:**

```java
// In ApiClient.java
OkHttpClient client = new OkHttpClient.Builder()
    .addInterceptor(new AuthInterceptor())
    .addInterceptor(new HttpLoggingInterceptor()
        .setLevel(HttpLoggingInterceptor.Level.BODY))
    .connectTimeout(60, TimeUnit.SECONDS)  // Increased for cold start
    .readTimeout(60, TimeUnit.SECONDS)
    .writeTimeout(60, TimeUnit.SECONDS)
    .build();
```

---

### Step 6: Test the Connection

**Create a Test Activity to verify backend connectivity:**

`app/src/main/java/com/ehr/mobile/TestConnectionActivity.java`:

```java
public class TestConnectionActivity extends AppCompatActivity {
    private TextView statusText;
    private Button testButton;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_connection);
        
        statusText = findViewById(R.id.statusText);
        testButton = findViewById(R.id.testButton);
        
        testButton.setOnClickListener(v -> testConnection());
    }
    
    private void testConnection() {
        statusText.setText("Testing connection...");
        testButton.setEnabled(false);
        
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        
        // Test health endpoint (doesn't require authentication)
        Call<ApiResponse> call = apiService.healthCheck();
        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                testButton.setEnabled(true);
                
                if (response.isSuccessful()) {
                    statusText.setText("✅ Connected to backend!\n\n" +
                        "URL: " + Constants.BASE_URL + "\n" +
                        "Status: " + response.code() + "\n" +
                        "Response: " + response.body().getMessage());
                    statusText.setTextColor(Color.GREEN);
                } else {
                    statusText.setText("⚠️ Backend responded with error: " + response.code());
                    statusText.setTextColor(Color.ORANGE);
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                testButton.setEnabled(true);
                statusText.setText("❌ Connection failed!\n\n" +
                    "Error: " + t.getMessage() + "\n\n" +
                    "Possible causes:\n" +
                    "- No internet connection\n" +
                    "- Server is sleeping (wait 30s)\n" +
                    "- Wrong URL in Constants.java");
                statusText.setTextColor(Color.RED);
            }
        });
    }
}
```

**Add health check to ApiService.java:**

```java
public interface ApiService {
    @GET("health")
    Call<ApiResponse> healthCheck();
    
    // ... rest of your endpoints
}
```

---

### Step 7: Backend Health Check Endpoint

**Your backend already has this!** In `e:\EHR\src\app.js`:

```javascript
app.get('/api/health', (req, res) => {
  res.status(200).json({
    success: true,
    message: 'Server is healthy',
    timestamp: new Date().toISOString(),
  });
});
```

✅ No changes needed!

---

### Step 8: Testing Checklist

**Before deploying your Android app:**

- [ ] **Update Constants.java** with Render URL
- [ ] **Test Health Check** - Does it connect?
- [ ] **Test Register** - Can you create an account?
- [ ] **Test Login** - Can you authenticate?
- [ ] **Test Protected Route** - Does JWT work?
- [ ] **Test File Upload** - Can you create records with files?
- [ ] **Test on WiFi** - Works on WiFi?
- [ ] **Test on Mobile Data** - Works on cellular?
- [ ] **Test Cold Start** - Try after 20 minutes (Render sleep)

---

### Troubleshooting Common Issues

#### ❌ "Unable to connect" / Timeout

**Possible causes:**
1. **Render is sleeping** (wait 30-60 seconds)
2. **No internet** on Android device
3. **Wrong URL** in Constants.java
4. **Firewall blocking** HTTPS

**Solution:**
```java
// Check internet connection first
private boolean isNetworkAvailable() {
    ConnectivityManager cm = (ConnectivityManager) 
        getSystemService(Context.CONNECTIVITY_SERVICE);
    NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
    return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
}

// Use before API calls
if (!isNetworkAvailable()) {
    Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show();
    return;
}
```

---

#### ❌ "CORS Error" (shouldn't happen with mobile)

Mobile apps don't send CORS headers, so this shouldn't occur. If it does:

**Check:**
1. Are you using WebView? (WebView sends CORS headers)
2. Is backend CORS configured correctly?

**Solution:** Use native HTTP client (Retrofit/OkHttp), not WebView.

---

#### ❌ "401 Unauthorized"

**Cause:** Missing or invalid JWT token

**Solution:**
```java
// Verify AuthInterceptor is adding token
public class AuthInterceptor implements Interceptor {
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String token = SharedPrefManager.getInstance(context).getToken();
        
        Log.d("AuthInterceptor", "Token: " + (token != null ? "Present" : "Missing"));
        
        if (token != null) {
            request = request.newBuilder()
                .header("Authorization", "Bearer " + token)
                .build();
        }
        return chain.proceed(request);
    }
}
```

---

#### ❌ SSL/Certificate Errors

**Cause:** Android doesn't trust certificate

**Solution:** Update trust anchors:
```xml
<network-security-config>
    <base-config>
        <trust-anchors>
            <certificates src="system" />
            <certificates src="user" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

---

### Performance Optimization

**1. Enable Response Caching (Optional)**

```java
// In ApiClient.java
File httpCacheDirectory = new File(context.getCacheDir(), "http-cache");
int cacheSize = 10 * 1024 * 1024; // 10 MB
Cache cache = new Cache(httpCacheDirectory, cacheSize);

OkHttpClient client = new OkHttpClient.Builder()
    .cache(cache)
    .addNetworkInterceptor(new CacheInterceptor())
    // ... other config
    .build();
```

**2. Enable HTTP/2 (Already enabled in OkHttp 4.x)**

**3. Compress Requests**

```java
// Add GZIP compression interceptor
client.addInterceptor(new GzipRequestInterceptor());
```

---

### Security Best Practices

**1. Don't Log Sensitive Data in Production**

```java
HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
if (BuildConfig.DEBUG) {
    logging.setLevel(HttpLoggingInterceptor.Level.BODY);
} else {
    logging.setLevel(HttpLoggingInterceptor.Level.NONE);
}
```

**2. Use ProGuard for Release**

In `app/build.gradle`:
```gradle
buildTypes {
    release {
        minifyEnabled true
        proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
    }
}
```

**3. Certificate Pinning (Optional, Advanced)**

```java
CertificatePinner certificatePinner = new CertificatePinner.Builder()
    .add("ehr-backend-uedr.onrender.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
    .build();

OkHttpClient client = new OkHttpClient.Builder()
    .certificatePinner(certificatePinner)
    .build();
```

---

### Android Emulator vs Physical Device

**Android Emulator:**
- Use `10.0.2.2` to access host machine's `localhost`
- Use actual Render URL for production testing

**Physical Device:**
- Must use Render URL (https://ehr-backend-uedr.onrender.com)
- Ensure device has internet connection
- Can't access `localhost` on your PC

---

### Quick Reference

**Backend URL:** `https://ehr-backend-uedr.onrender.com/api/`

**Key Files to Update:**
1. `Constants.java` - Set BASE_URL
2. Backend already configured ✅

**Environment Variables (Render):**
- `CORS_ORIGIN=*` (allows mobile apps)

**Testing:**
- Health endpoint: `/api/health`
- No auth required for testing connectivity

---

**Ready to build!** Start with authentication, then move to dashboards, and gradually add features. Test each API endpoint as you integrate it.
