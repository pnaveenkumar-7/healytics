# HEALYTICS — AI-Powered Recovery & Wellness Platform

An end-to-end, cross-platform physical rehabilitation, mood tracking, and athletic recovery platform powered by **React Native (Expo)**, **FastAPI (Python 3.12)**, and **MySQL 8.0**.

---

## 🌟 Architecture & Core Modules

```
Healytrix/
├── backend/
│   ├── routers/
│   │   ├── users.py           # Registration, login, profile management (Athlete/Doctor/Admin)
│   │   ├── exercises.py       # Exercise library CRUD with clinical safety instructions
│   │   ├── user_exercises.py  # User workout completion tracking
│   │   ├── mood.py            # AI Motivation Coach & sentiment analysis
│   │   ├── symptoms.py        # Pain & joint symptom check-in logger
│   │   ├── progress.py        # Mobility score & rehabilitation metrics
│   │   ├── community.py       # Real-time group chat & moderated discussion forum
│   │   └── admin.py           # Admin telemetry & platform analytics
│   ├── db.py                  # MySQL 8.0 connection pool & automatic database initialization
│   ├── main.py                # FastAPI entry point, CORS middleware & seeders
│   ├── verify_endpoints.py    # Automated test suite for backend API
│   ├── Dockerfile             # Container configuration for Cloud deployment
│   ├── requirements.txt       # Python dependencies
│   └── .env                   # Environment variables (MySQL host, port, credentials)
│
├── frontend/
│   ├── src/
│   │   └── api.js             # API client connecting React Native to the FastAPI backend
│   ├── App.js                 # Complete multi-tab mobile recovery app
│   ├── package.json           # React Native / Expo dependencies
│   └── app.json               # Expo application configuration
│
└── README.md
```

---

## 🚀 Live Services & Ports

| Service | Port / URL | Description |
| :--- | :--- | :--- |
| **Frontend App** | `http://localhost:8081` | Interactive React Native recovery application (runs in browser, Android, iOS) |
| **Backend API** | `http://127.0.0.1:8080` | FastAPI server with all recovery & AI endpoints |
| **Swagger Docs**| `http://127.0.0.1:8080/docs` | Interactive OpenAPI documentation |
| **MySQL Database** | `localhost:3306` | MySQL 8.0 database (`healytics`) |

---

## 📱 Frontend Core Modules (App.js)

1. **Dashboard (Home)**:
   - Athlete profile overview with consecutive recovery streak (🔥).
   - Mobility Index score gauge.
   - Quick check-in action cards.
   - Prescribed daily routine highlight.

2. **Exercise & Routine Library**:
   - Filter by joint/body part: *Knee*, *Shoulder*, *Ankle*, *Back*, *Hips*.
   - Filter by clinical difficulty (*Easy*, *Medium*, *Hard*).
   - Interactive exercise detail modal with step-by-step instructions, video demo preview, safety guardrails, and "Mark as Completed" syncing to MySQL.

3. **AI Motivation Coach & Mood Check**:
   - 5-point resilience scale (Severe Pain ➔ Confident).
   - Voice transcript or text note input.
   - Contextual AI Coach analysis with sentiment categorization, custom recovery focus, and safety alerts.

4. **Progress & Symptom Tracker**:
   - Mobility Score progress metric.
   - Total workout completion counter.
   - Symptom check-in timeline with severity badges (1-10 scale).
   - "+ Log Check-in" modal.

5. **Community Circle & Forum**:
   - Switch between **Live Recovery Chat** and **Physio Forum**.
   - Real-time message feed.
   - Post discussion threads with categories, reply to athletes, and like topics.

6. **Admin Portal & Role Switcher**:
   - One-click role toggle in the header: **Athlete ➔ Doctor ➔ Admin**.
   - Live clinical telemetry (Total users, exercises, completed sessions, MySQL health).

---

## 🛠️ How to Run Locally

### 1. Backend Server
```powershell
cd C:\Users\navee\OneDrive\Desktop\projects\Healytrix\backend
.\.venv\Scripts\Activate.ps1
uvicorn main:app --reload --host 127.0.0.1 --port 8080
```

### 2. Run Test Suite
```powershell
cd C:\Users\navee\OneDrive\Desktop\projects\Healytrix\backend
.\.venv\Scripts\python.exe verify_endpoints.py
```

### 3. Frontend App
```powershell
cd C:\Users\navee\OneDrive\Desktop\projects\Healytrix\frontend
npx expo start --web
```
- Press `w` to open in browser (`http://localhost:8081`).
- Scan the terminal QR code with the **Expo Go** app on Android or iOS to run directly on your mobile device.
