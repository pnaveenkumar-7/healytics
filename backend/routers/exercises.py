import json
from fastapi import APIRouter, Request, HTTPException
try:
    from ..db import get_connection
except (ImportError, ValueError):
    from db import get_connection

router = APIRouter()

@router.get("/")
async def list_exercises(difficulty: str | None = None, injury: str | None = None):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("SELECT exercise_id, name, description, video_url, difficulty_lvl, target_muscle, recommended_rep, data FROM exercises;")
        rows = cur.fetchall()
        exercises = []
        for row in rows:
            ex_id, name, desc, video_url, diff, target_muscle, reps, raw_data = row
            data_dict = json.loads(raw_data) if raw_data else {}
            item = {
                "id": ex_id,
                "exercise_id": ex_id,
                "name": name,
                "title": name,
                "description": desc or data_dict.get("description", ""),
                "video_url": video_url or data_dict.get("video_url", ""),
                "videoUrl": video_url or data_dict.get("video_url", ""),
                "difficulty_lvl": diff or data_dict.get("difficulty_lvl", "Beginner"),
                "difficulty": diff or data_dict.get("difficulty_lvl", "Beginner"),
                "target_muscle": target_muscle or data_dict.get("target_muscle", ""),
                "recommended_rep": reps or data_dict.get("recommended_rep", ""),
                "body_part": data_dict.get("body_part", "Joint"),
                "duration_mins": data_dict.get("duration_mins", 12),
                "duration": f"{data_dict.get('duration_mins', 12)} min",
                "injury_type": data_dict.get("injury_type", ["General Recovery"]),
                "injuryType": data_dict.get("injury_type", ["General Recovery"]),
                "benefits": data_dict.get("benefits", ["Strength", "Mobility"]),
                "instructions": data_dict.get("instructions", "Follow guided video closely."),
                "safety_tips": data_dict.get("safety_tips", "Stay within pain-free motion.")
            }
            # Optional filters
            if difficulty and difficulty != "All" and item["difficulty_lvl"].lower() != difficulty.lower():
                continue
            if injury and injury != "All" and not any(injury.lower() in inj.lower() for inj in item["injury_type"]):
                continue
            exercises.append(item)
        return {"exercises": exercises}
    finally:
        cur.close()
        conn.close()

@router.post("/")
async def create_exercise(request: Request):
    data = await request.json()
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("""
            INSERT INTO exercises (name, description, video_url, difficulty_lvl, target_muscle, recommended_rep, data)
            VALUES (%s, %s, %s, %s, %s, %s, %s);
        """, (
            data.get("name", "New Routine"),
            data.get("description", ""),
            data.get("video_url", ""),
            data.get("difficulty_lvl", "Beginner"),
            data.get("target_muscle", ""),
            data.get("recommended_rep", "3 sets of 10"),
            json.dumps(data)
        ))
        conn.commit()
        new_id = cur.lastrowid
        return {"id": new_id, "exercise_id": new_id, **data}
    finally:
        cur.close()
        conn.close()
