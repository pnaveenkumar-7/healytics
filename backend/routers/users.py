import hashlib
import json
from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
try:
    from ..db import get_connection
except (ImportError, ValueError):
    from db import get_connection

router = APIRouter()

def hash_pw(password: str) -> str:
    return hashlib.sha256(password.encode()).hexdigest()

class RegisterForm(BaseModel):
    name: str
    email: str
    password: str
    user_type: str = "Patient"  # Patient | Athlete | Doctor | Admin
    age: int | None = 25
    gender: str | None = "Not specified"
    phone: str | None = ""
    emergency_contact: str | None = ""
    injury_type: str | None = "Knee ACL Tear"
    goals: str | None = "Return to pain-free activity"
    medical_history: str | None = "No prior surgeries"

class LoginForm(BaseModel):
    email: str
    password: str

@router.post("/register")
async def register_user(form: RegisterForm):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("SELECT user_id FROM users WHERE email = %s;", (form.email,))
        if cur.fetchone():
            raise HTTPException(status_code=400, detail="An account with this email already exists")

        pw_hash = hash_pw(form.password)
        is_admin = (form.user_type == "Admin")
        cur.execute("""
            INSERT INTO users (name, email, password, age, gender, user_type, phone, emergency_contact, injury_type, goals, medical_history, progress_pct, is_admin)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s);
        """, (
            form.name, form.email, pw_hash, form.age, form.gender, form.user_type,
            form.phone, form.emergency_contact, form.injury_type, form.goals, form.medical_history,
            25, is_admin
        ))
        conn.commit()
        uid = cur.lastrowid
        return {
            "success": True,
            "token": f"healytics-session-{uid}",
            "user": {
                "id": uid,
                "user_id": uid,
                "name": form.name,
                "email": form.email,
                "user_type": form.user_type,
                "userType": form.user_type,
                "injury_type": form.injury_type,
                "goals": form.goals,
                "age": form.age,
                "gender": form.gender,
                "phone": form.phone,
                "emergency_contact": form.emergency_contact,
                "medical_history": form.medical_history,
                "progress_pct": 25,
                "isAdmin": is_admin
            }
        }
    finally:
        cur.close()
        conn.close()

@router.post("/login")
async def login_user(form: LoginForm):
    conn = get_connection()
    cur = conn.cursor()
    try:
        pw_hash = hash_pw(form.password)
        cur.execute("""
            SELECT user_id, name, email, age, gender, user_type, phone, emergency_contact, injury_type, goals, medical_history, progress_pct, is_admin
            FROM users WHERE email = %s AND password = %s;
        """, (form.email, pw_hash))
        row = cur.fetchone()
        if not row:
            raise HTTPException(status_code=401, detail="Invalid email or password")

        uid, name, email, age, gender, user_type, phone, em_contact, injury, goals, med_hist, progress_pct, is_admin = row
        return {
            "success": True,
            "token": f"healytics-session-{uid}",
            "user": {
                "id": uid,
                "user_id": uid,
                "name": name,
                "username": name,
                "email": email,
                "user_type": user_type,
                "userType": user_type,
                "role": user_type.lower(),
                "age": age,
                "gender": gender,
                "phone": phone,
                "emergency_contact": em_contact,
                "emergencyContact": em_contact,
                "injury_type": injury or "General Recovery",
                "injuryType": injury or "General Recovery",
                "goals": goals,
                "medical_history": med_hist,
                "medicalHistory": med_hist,
                "progress_pct": progress_pct or 0,
                "isAdmin": bool(is_admin) or (email.lower() == "admin@healytics.com") or (str(user_type).lower() == "admin")
            }
        }
    finally:
        cur.close()
        conn.close()

@router.get("/all")
async def get_all_users():
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("SELECT user_id, name, email, user_type, progress_pct, is_admin, injury_type FROM users;")
        rows = cur.fetchall()
        users = []
        for r in rows:
            users.append({
                "id": r[0],
                "user_id": r[0],
                "name": r[1],
                "email": r[2],
                "userType": r[3],
                "progress": r[4],
                "isAdmin": bool(r[5]),
                "injuryType": r[6]
            })
        return {"users": users}
    finally:
        cur.close()
        conn.close()
