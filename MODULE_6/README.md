# CareerConnect — Full-Stack Job Portal

React + Vite frontend, FastAPI backend, Firebase Authentication and Cloud Firestore.

## Features
- Email/password registration, login and logout using Firebase Authentication
- Job browsing, search and category/type filters
- Job details
- User profile
- Bookmarks
- Job applications and application status tracking
- Admin job creation, editing and deletion (requires `admin: true` custom claim on Firebase user)
- FastAPI verifies Firebase ID tokens and accesses Firestore using Firebase Admin SDK

## Project structure
- `frontend/` — React + Vite app
- `backend/` — FastAPI API

## Requirements
- Node.js 20+ and npm
- Python 3.11+
- A Firebase project with Authentication (Email/Password) and Cloud Firestore enabled

## 1. Firebase setup
1. Create a Firebase project at https://console.firebase.google.com/
2. Enable **Authentication → Sign-in method → Email/Password**.
3. Create a **Cloud Firestore** database.
4. In Project settings → General → Your apps, register a Web app and copy its Firebase config.
5. In Project settings → Service accounts, generate a private key JSON for the backend.
6. Do not commit the service-account JSON or `.env` files.

### Frontend environment
Copy `frontend/.env.example` to `frontend/.env` and fill in the Firebase Web App config.

### Backend environment
Place the downloaded service account JSON at `backend/serviceAccountKey.json` (or set `GOOGLE_APPLICATION_CREDENTIALS` to its path). Copy `backend/.env.example` to `backend/.env`.

Set `FIREBASE_PROJECT_ID` to your Firebase project ID.

## 2. Start backend (PowerShell)
PowerShell window: 1  
Working directory: `CareerConnect_FullStack\backend`  
Virtual environment: create and activate `.venv`.

```powershell
py -3.11 -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
pip install -r requirements.txt
Copy-Item .env.example .env
python -m uvicorn app.main:app --reload --port 8000
```

API docs: http://127.0.0.1:8000/docs

## 3. Start frontend (PowerShell)
PowerShell window: 2  
Working directory: `CareerConnect_FullStack\frontend`  
Virtual environment: not applicable (Node.js project).

```powershell
npm install
Copy-Item .env.example .env
npm run dev
```

Open the URL printed by Vite (normally http://localhost:5173).

## 4. Create an admin user
By default, newly registered users are ordinary users. To grant admin access, use the Firebase Admin SDK from a trusted, private environment to set the custom claim `admin: true` for the user's Firebase UID. Never expose service-account credentials in the browser.

Example one-time Python script (run privately after configuring backend credentials):
```python
import firebase_admin
from firebase_admin import auth, credentials
cred = credentials.Certificate("serviceAccountKey.json")
try:
    firebase_admin.get_app()
except ValueError:
    firebase_admin.initialize_app(cred)
auth.set_custom_user_claims("FIREBASE_USER_UID", {"admin": True})
print("Admin claim assigned. Sign out and sign in again.")
```

## 5. Important production notes
- Configure Firestore security rules to deny direct client access unless explicitly needed. This app performs Firestore reads/writes through the backend.
- Use HTTPS in production and set CORS origins to your deployed frontend domain.
- Store service-account credentials as hosting-provider secrets, never in GitHub.
- Add rate limiting, email verification, password reset, moderation and audit logging before production use.
- Job listings in this project are sample seed data, not verified live vacancies.
- This is a functional development foundation; live deployment and Firebase configuration are still required.

## API overview
- `GET /api/health`
- `GET /api/jobs`
- `GET /api/jobs/{job_id}`
- `POST /api/jobs` (admin)
- `PUT /api/jobs/{job_id}` (admin)
- `DELETE /api/jobs/{job_id}` (admin)
- `GET /api/me`
- `PUT /api/me`
- `GET /api/bookmarks`
- `POST /api/bookmarks/{job_id}`
- `DELETE /api/bookmarks/{job_id}`
- `GET /api/applications`
- `POST /api/applications`
