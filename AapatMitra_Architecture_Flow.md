# AapatMitra Project Architecture & Flow

## 1. Executive Summary
AapatMitra is a comprehensive emergency response ecosystem consisting of an Android Mobile Application (for Citizens, Drivers, and Angels) and a Next.js Web Dashboard (for Hospital Trauma Desks). The system facilitates real-time ambulance dispatching, zero-wait-time ER pre-admission, and live tracking.

## 2. Current Prototype Architecture
Currently, the prototype uses **ntfy.sh** as a real-time publish-subscribe message broker to simulate a backend. 
- **Android App**: Kotlin (Jetpack Compose, MVVM)
- **Web Dashboard**: Next.js (React, Tailwind CSS)
- **Event Bus**: ntfy.sh Server-Sent Events (SSE)

## 3. Production Architecture (Firebase & Database Connection)
For the final production deployment, the temporary `ntfy.sh` broker and mock JSON files will be replaced by a robust **Firebase & Cloud Firestore** backend.

### A. Firebase Services
1. **Firebase Authentication**: 
   - Role-based login for Drivers (Phone Auth), Hospital Admins (Email/Password), and Citizens (Google Auth/Phone).
2. **Firebase Realtime Database (RTDB)**:
   - Used for **high-frequency live location tracking** of ambulances. 
   - RTDB is preferred over Firestore for live lat/lng updates to reduce document read/write costs.
3. **Firebase Cloud Messaging (FCM)**:
   - Replaces `ntfy.sh` for push notifications. Triggers SOS alerts to drivers and notifies hospitals of incoming patients.
4. **Firebase Cloud Storage**:
   - Used to store Medical Reports (PDFs), user profile pictures, and hospital documents.

### B. Firestore Database Schema
The primary data will be stored in NoSQL collections:

- **`users`** (Collection)
  - `uid`, `role` (CITIZEN, DRIVER, ANGEL), `name`, `bloodGroup`, `phone`, `vault` (Subcollection for medical reports)
  
- **`hospitals`** (Collection)
  - `hospitalId`, `name`, `coordinates`, `tpaInsurances` (List), `activeEmergencies` (Array)

- **`emergencies`** (Collection) - *The core transaction record*
  - `emergencyId`, `patientId`, `driverId`, `hospitalId`, `status` (PENDING, EN_ROUTE, ADMITTED)
  - `triageData` (Map: patientName, vitals, painScale, primaryComplaint, insuranceId)
  - `timestamps` (created, dispatched, reached_er)

## 4. End-to-End Project Flow

### Flow 1: Emergency SOS & Dispatch
1. **Trigger**: Citizen presses the SOS button on the Android App.
2. **Database Write**: App creates a new document in the `emergencies` Firestore collection with `status = PENDING` and current GPS coordinates.
3. **Cloud Function**: A Firebase Cloud Function detects the new document, queries nearby drivers via GeoFirestore, and sends an FCM push notification to them.
4. **Acceptance**: A driver accepts the request. The document updates with `driverId` and `status = EN_ROUTE`.

### Flow 2: Zero-Wait ER Pre-Admission
1. **Triage Submission**: While the ambulance is en route, the citizen fills out the Pre-Admission Triage Form (Vitals, Pain Scale, Insurance, Medical Reports).
2. **Database Write**: The app updates the `triageData` field in the active `emergencies` document.
3. **Hospital Real-time Sync**: The Next.js Hospital Dashboard, which is actively listening to the `emergencies` collection via Firestore `onSnapshot()`, instantly reflects the incoming patient data.
4. **Insurance Verification**: The hospital desk verifies the cashless insurance policy before the patient arrives.

### Flow 3: Live Ambulance Tracking
1. **Location Publishing**: The Driver's app writes its GPS coordinates every 3 seconds to the **Firebase Realtime Database** (`tracking/{emergencyId}`).
2. **Location Consumption**: The Citizen's app and the Hospital Dashboard listen to this RTDB path to animate the ambulance icon on Google Maps.

## 5. Security & Scaling
- **Security Rules**: Firestore rules will ensure that Citizens can only read their own data, while Hospitals can only read emergencies assigned to their `hospitalId`.
- **Offline Persistence**: Firebase SDK's offline capabilities will ensure drivers don't lose emergency contexts when passing through poor network zones.
