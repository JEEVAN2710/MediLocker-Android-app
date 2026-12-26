# EHR Backend & MediLocker Android App

**Base URL**: `https://ehr-backend-uedr.onrender.com`

## 📱 Download Android App
You can download and install the latest version of the MediLocker Android App directly without using the Google Play Store:
- **[📥 Download Latest APK from GitHub Releases](https://github.com/JEEVAN2710/MediLocker-Android-app/releases)**

**Installation Instructions:**
1. Click the link above and go to the **Releases** page of your repository.
2. Download the `.apk` file attached to the latest release.
3. Open the downloaded file on your Android phone and tap **Install** (if prompted, allow installation from "Unknown Sources").

## Authentication Endpoints
- **POST** `/api/auth/register`: Register a new user
- **POST** `/api/auth/verify-otp`: Verify OTP for account activation
- **POST** `/api/auth/resend-otp`: Resend OTP
- **POST** `/api/auth/login`: User login
- **POST** `/api/auth/refresh`: Refresh access token
- **POST** `/api/auth/logout`: User logout
- **POST** `/api/auth/forgot-password`: Request password reset
- **POST** `/api/auth/reset-password`: Reset password
- **GET** `/api/auth/profile`: Get user profile
- **PUT** `/api/auth/profile`: Update user profile
- **PUT** `/api/auth/change-password`: Change password

## User Management (Admin Only)
- **GET** `/api/auth/users`: List all users
- **PUT** `/api/auth/users/:userId`: Update user
- **PUT** `/api/auth/users/:userId/activate`: Activate user
- **PUT** `/api/auth/users/:userId/deactivate`: Deactivate user

## Medical Records
- **POST** `/api/records`: Create a medical record
- **GET** `/api/records/my-records`: Get records for current user
- **GET** `/api/records/:recordId`: Get specific record
- **GET** `/api/records/patient/:patientId`: Get records for a specific patient
- **PUT** `/api/records/:recordId`: Update record
- **DELETE** `/api/records/:recordId`: Delete record
- **POST** `/api/records/:recordId/share`: Share a record
- **POST** `/api/records/:recordId/unshare`: Unshare a record
- **POST** `/api/records/share-all`: Share all records
- **POST** `/api/records/upload-url`: Get signed URL for file upload

## Access Requests
- **POST** `/api/access-requests`: Create access request
- **GET** `/api/access-requests/pending`: Get pending requests
- **GET** `/api/access-requests/my-requests`: Get requests made by user
- **PUT** `/api/access-requests/:requestId/approve`: Approve request
- **PUT** `/api/access-requests/:requestId/deny`: Deny request

## Utility
- **GET** `/api/health`: Health check

## Frontend Development Status

### Work Done
- **Architecture Setup**: MVVM pattern with Repository layer and Retrofit API integration.
- **API Clients**: Implemented Retrofit interfaces for Auth, Records, Access Requests, and User Management.
- **Local Persistence**: Implemented Room database with entities and DAOs for medical records, patients, and appointments.
- **Authentication**: Login, Registration, and OTP Verification screens fully implemented and connected to API.
- **Media Integration**: Integrated CameraX for capturing medical records directly within the app.
- **Dashboard**: Role-based dashboards for Patients and Doctors using a common `MainActivity` with dynamic menu visibility.
- **Background Work**: Integrated `WorkManager` for background synchronization tasks (`SyncWorker`).
- **Data Synchronization**: Implemented both pull-based and push-based sync for local changes.
- **UI Components**: 
    - Fully functional Records listing and creation.
    - User Profile management (view/edit profile) in Settings.
    - Access Requests management (Approve/Deny) for patients.
- **Session Management**: Secure token storage and automatic session handling.
- **Offline Capabilities**: Full local caching of patient records and appointments for offline access.

### Remaining Tasks
- [x] **Architecture Setup**: MVVM pattern and API clients.
- [x] **API Integration**: Connect Authentication UI to `AuthApi` (Login, Register, OTP).
- [x] **Data Synchronization**: Implement push-based sync for local changes.
- [x] **Medical Records**: Implement listing and upload functionality for records.
- [x] **Profile Management**: Complete user profile viewing and editing functionality.
- [x] **Access Requests**: Implement UI to view, approve, and deny record access requests.
- [x] **Role-Based UI**: Develop specific dashboards and views for Doctors and Admin roles.
- [ ] **NFC Features**: Implement actual NFC tag reading/writing for medical profile sharing.
- [ ] **Search & Filters**: Add search capabilities for patients and medical record filtering.

## Quick Reference
- **Auth Header**: `Authorization: Bearer <token>`
- **User Roles**: `patient`, `doctor`, `labassistant`, `admin`
- **Record Types**: `X-Ray`, `MRI Scan`, `CT Scan`, `Lab Report`, `Prescription`, `Consultation Notes`, `Discharge Summary`, `Other`
