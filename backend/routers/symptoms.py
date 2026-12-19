from datetime import datetime
from fastapi import APIRouter
from pydantic import BaseModel
try:
    from ..db import get_connection
except (ImportError, ValueError):
    from db import get_connection

router = APIRouter()

class SymptomModel(BaseModel):
    user_id: int = 1
    symptom_type: str = "Joint Stiffness"
    intensity: int = 3  # 1 to 10
    duration: int | None = 30  # minutes
    location: str | None = "Right Knee"
    relief_method: str | None = "Ice & Elevation"

@router.get("/")
async def list_symptoms(user_id: int = 1):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("SELECT symptom_id, user_id, symptom_type, intensity, duration, location, relief_method, recorded_on FROM symptoms WHERE user_id = %s ORDER BY symptom_id DESC LIMIT 30;", (user_id,))
        rows = cur.fetchall()
        symptoms = []
        for r in rows:
            time_str = r[7].strftime("%b %d, %I:%M %p") if isinstance(r[7], datetime) else str(r[7])
            symptoms.append({
                "id": r[0],
                "symptom_id": r[0],
                "user_id": r[1],
                "symptom": r[2],
                "symptom_type": r[2],
                "severity": r[3],
                "intensity": r[3],
                "duration": r[4],
                "location": r[5],
                "relief_method": r[6],
                "logged_at": time_str,
                "recorded_on": time_str
            })
        return {"symptoms": symptoms}
    finally:
        cur.close()
        conn.close()

@router.post("/")
async def record_symptom(s: SymptomModel):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("""
            INSERT INTO symptoms (user_id, symptom_type, intensity, duration, location, relief_method)
            VALUES (%s, %s, %s, %s, %s, %s);
        """, (s.user_id, s.symptom_type, s.intensity, s.duration, s.location, s.relief_method))
        conn.commit()
        sid = cur.lastrowid
        return {
            "id": sid,
            "symptom_id": sid,
            "symptom": s.symptom_type,
            "intensity": s.intensity,
            "severity": s.intensity,
            "location": s.location,
            "relief_method": s.relief_method,
            "logged_at": datetime.now().strftime("%b %d, %I:%M %p")
        }
    finally:
        cur.close()
        conn.close()
