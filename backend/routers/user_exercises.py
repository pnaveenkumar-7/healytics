from datetime import datetime
from fastapi import APIRouter
from pydantic import BaseModel
try:
    from ..db import get_connection
except (ImportError, ValueError):
    from db import get_connection

router = APIRouter()

class CompleteExerciseModel(BaseModel):
    user_id: int = 1
    exercise_id: int = 1
    rating: int | None = 8
    feedback_comment: str | None = "Completed with good form"
    feedback_category: str | None = "Routine Rehab"

@router.get("/")
async def list_completed_user_exercises(user_id: int = 1):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("""
            SELECT ue.user_exercise_id, ue.user_id, ue.exercise_id, ue.completed_on, ue.rating, ue.feedback_comment, e.name
            FROM user_exercises ue
            LEFT JOIN exercises e ON ue.exercise_id = e.exercise_id
            WHERE ue.user_id = %s
            ORDER BY ue.user_exercise_id DESC;
        """, (user_id,))
        rows = cur.fetchall()
        items = []
        for r in rows:
            items.append({
                "id": r[0],
                "user_exercise_id": r[0],
                "user_id": r[1],
                "exercise_id": r[2],
                "completed_on": r[3].strftime("%b %d, %Y") if isinstance(r[3], datetime) else str(r[3]),
                "rating": r[4],
                "feedback": r[5],
                "exercise_name": r[6] or "Rehab Routine"
            })
        return {"user_exercises": items}
    finally:
        cur.close()
        conn.close()

@router.post("/")
async def mark_exercise_complete(item: CompleteExerciseModel):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("""
            INSERT INTO user_exercises (user_id, exercise_id, rating, feedback_comment, feedback_category)
            VALUES (%s, %s, %s, %s, %s);
        """, (item.user_id, item.exercise_id, item.rating, item.feedback_comment, item.feedback_category))
        
        # Increase user's progress percentage
        cur.execute("UPDATE users SET progress_pct = LEAST(100, progress_pct + 10) WHERE user_id = %s;", (item.user_id,))
        
        conn.commit()
        ue_id = cur.lastrowid
        return {"id": ue_id, "user_exercise_id": ue_id, "status": "completed"}
    finally:
        cur.close()
        conn.close()
