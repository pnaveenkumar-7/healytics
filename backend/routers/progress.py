from datetime import datetime, date
from fastapi import APIRouter
from pydantic import BaseModel
try:
    from ..db import get_connection
except (ImportError, ValueError):
    from db import get_connection

router = APIRouter()

class ProgressEntryModel(BaseModel):
    user_id: int = 1
    symptom_score: int = 85
    exercise_score: int = 90
    mood_status: str = "Confident"
    ai_summary: str = "Mobility increased by 6% with consistent adherence to prescribed eccentric knee loading."

@router.get("/")
async def get_user_progress(user_id: int = 1):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("SELECT progress_id, user_id, date_checked, symptom_score, exercise_score, mood_status, ai_summary FROM progress WHERE user_id = %s ORDER BY progress_id DESC LIMIT 14;", (user_id,))
        rows = cur.fetchall()
        entries = []
        for r in rows:
            date_str = r[2].strftime("%b %d, %Y") if isinstance(r[2], (datetime, date)) else str(r[2])
            entries.append({
                "id": r[0],
                "progress_id": r[0],
                "user_id": r[1],
                "date": date_str,
                "symptom_score": r[3] or 80,
                "exercise_score": r[4] or 85,
                "mood_status": r[5] or "Steady",
                "ai_summary": r[6] or "Solid consistent recovery pacing."
            })
        return {"progress": entries}
    finally:
        cur.close()
        conn.close()

@router.post("/")
async def add_progress_entry(entry: ProgressEntryModel):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("""
            INSERT INTO progress (user_id, date_checked, symptom_score, exercise_score, mood_status, ai_summary)
            VALUES (%s, CURDATE(), %s, %s, %s, %s);
        """, (entry.user_id, entry.symptom_score, entry.exercise_score, entry.mood_status, entry.ai_summary))
        conn.commit()
        pid = cur.lastrowid
        return {"id": pid, "status": "saved"}
    finally:
        cur.close()
        conn.close()
