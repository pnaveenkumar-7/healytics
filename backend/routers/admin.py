from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
try:
    from ..db import get_connection
except (ImportError, ValueError):
    from db import get_connection

router = APIRouter()

class UpdateProgressModel(BaseModel):
    progress: int

@router.get("/stats")
async def get_admin_dashboard_stats():
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("SELECT COUNT(*) FROM users;")
        total_users = cur.fetchone()[0]

        cur.execute("SELECT COUNT(*) FROM users WHERE user_type = 'Patient';")
        patient_count = cur.fetchone()[0]

        cur.execute("SELECT COUNT(*) FROM users WHERE user_type = 'Athlete';")
        athlete_count = cur.fetchone()[0]

        cur.execute("SELECT COUNT(*) FROM users WHERE user_type = 'Doctor';")
        doctor_count = cur.fetchone()[0]

        cur.execute("SELECT COUNT(*) FROM exercises;")
        total_exercises = cur.fetchone()[0]

        cur.execute("SELECT COUNT(*) FROM forum_posts;")
        total_forum_posts = cur.fetchone()[0]

        cur.execute("SELECT COUNT(*) FROM chat_messages;")
        total_chat_messages = cur.fetchone()[0]

        return {
            "all_users": total_users,
            "patient_count": patient_count,
            "athlete_count": athlete_count,
            "doctor_count": doctor_count,
            "total_exercises": total_exercises,
            "total_forum_posts": total_forum_posts,
            "total_chat_messages": total_chat_messages,
            "system_status": "Healthy (MySQL 8.0 Connected)"
        }
    finally:
        cur.close()
        conn.close()

@router.get("/users")
async def get_admin_users(search: str = "", filter: str = "All"):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("SELECT user_id, name, email, user_type, progress_pct, is_admin, injury_type FROM users ORDER BY user_id ASC;")
        rows = cur.fetchall()
        users = []
        for r in rows:
            uid, name, email, utype, prog, is_admin, injury = r
            if filter != "All" and utype != filter:
                continue
            if search and search.lower() not in (name + email + (injury or "")).lower():
                continue
            users.append({
                "id": str(uid),
                "name": name,
                "email": email,
                "userType": utype,
                "progress": prog or 0,
                "isAdmin": bool(is_admin),
                "injuryType": injury or "None"
            })
        return {"users": users}
    finally:
        cur.close()
        conn.close()

@router.post("/users/{user_id}/toggle-admin")
async def toggle_admin_privilege(user_id: int):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("SELECT is_admin FROM users WHERE user_id = %s;", (user_id,))
        row = cur.fetchone()
        if not row:
            raise HTTPException(status_code=404, detail="User not found")
        new_status = not bool(row[0])
        cur.execute("UPDATE users SET is_admin = %s WHERE user_id = %s;", (new_status, user_id))
        conn.commit()
        return {"user_id": user_id, "isAdmin": new_status}
    finally:
        cur.close()
        conn.close()

@router.post("/users/{user_id}/progress")
async def update_user_progress(user_id: int, p: UpdateProgressModel):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("UPDATE users SET progress_pct = %s WHERE user_id = %s;", (p.progress, user_id))
        conn.commit()
        return {"user_id": user_id, "progress": p.progress}
    finally:
        cur.close()
        conn.close()

@router.delete("/users/{user_id}")
async def delete_user(user_id: int):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("DELETE FROM users WHERE user_id = %s;", (user_id,))
        conn.commit()
        return {"status": "deleted", "user_id": user_id}
    finally:
        cur.close()
        conn.close()

@router.get("/activities")
async def get_all_user_activities(user_id: int = None, limit: int = 50):
    conn = get_connection()
    cur = conn.cursor()
    try:
        activities = []

        # 1. Symptoms & Pain check-ins across users
        if user_id:
            cur.execute("""
                SELECT s.symptom_id, s.user_id, u.name, u.email, u.injury_type,
                       s.symptom_type, s.intensity, s.location, s.recorded_on
                FROM symptoms s
                JOIN users u ON s.user_id = u.user_id
                WHERE s.user_id = %s
                ORDER BY s.recorded_on DESC LIMIT 25;
            """, (user_id,))
        else:
            cur.execute("""
                SELECT s.symptom_id, s.user_id, u.name, u.email, u.injury_type,
                       s.symptom_type, s.intensity, s.location, s.recorded_on
                FROM symptoms s
                JOIN users u ON s.user_id = u.user_id
                ORDER BY s.recorded_on DESC LIMIT 30;
            """)
        for r in cur.fetchall():
            sid = r["symptom_id"] if isinstance(r, dict) else r[0]
            uid = r["user_id"] if isinstance(r, dict) else r[1]
            uname = r["name"] if isinstance(r, dict) else r[2]
            uemail = r["email"] if isinstance(r, dict) else r[3]
            uinjury = r["injury_type"] if isinstance(r, dict) else r[4]
            stype = r["symptom_type"] if isinstance(r, dict) else r[5]
            intensity = r["intensity"] if isinstance(r, dict) else r[6]
            loc = r["location"] if isinstance(r, dict) else r[7]
            ts = str(r["recorded_on"] if isinstance(r, dict) else r[8])

            activities.append({
                "id": f"symp_{sid}",
                "userId": str(uid),
                "userName": uname,
                "userEmail": uemail,
                "injuryType": uinjury or "General",
                "category": "SYMPTOM",
                "title": f"Logged {stype or 'Joint'} Pain ({intensity}/10)",
                "description": f"Target: {loc or 'Joint'}. Pain intensity level recorded as {intensity}/10.",
                "timestamp": ts,
                "severity": "HIGH" if (intensity or 0) >= 7 else ("MODERATE" if (intensity or 0) >= 4 else "LOW")
            })

        # 2. Exercise Completions
        if user_id:
            cur.execute("""
                SELECT ue.user_exercise_id, ue.user_id, u.name, u.email, u.injury_type,
                       e.name as exercise_name, ue.rating, ue.feedback_comment, ue.completed_on
                FROM user_exercises ue
                JOIN users u ON ue.user_id = u.user_id
                LEFT JOIN exercises e ON ue.exercise_id = e.exercise_id
                WHERE ue.user_id = %s
                ORDER BY ue.completed_on DESC LIMIT 25;
            """, (user_id,))
        else:
            cur.execute("""
                SELECT ue.user_exercise_id, ue.user_id, u.name, u.email, u.injury_type,
                       e.name as exercise_name, ue.rating, ue.feedback_comment, ue.completed_on
                FROM user_exercises ue
                JOIN users u ON ue.user_id = u.user_id
                LEFT JOIN exercises e ON ue.exercise_id = e.exercise_id
                ORDER BY ue.completed_on DESC LIMIT 30;
            """)
        for r in cur.fetchall():
            ueid = r["user_exercise_id"] if isinstance(r, dict) else r[0]
            uid = r["user_id"] if isinstance(r, dict) else r[1]
            uname = r["name"] if isinstance(r, dict) else r[2]
            uemail = r["email"] if isinstance(r, dict) else r[3]
            uinjury = r["injury_type"] if isinstance(r, dict) else r[4]
            exname = r["exercise_name"] if isinstance(r, dict) else r[5]
            rating = r["rating"] if isinstance(r, dict) else r[6]
            comment = r["feedback_comment"] if isinstance(r, dict) else r[7]
            ts = str(r["completed_on"] if isinstance(r, dict) else r[8])

            activities.append({
                "id": f"ex_{ueid}",
                "userId": str(uid),
                "userName": uname,
                "userEmail": uemail,
                "injuryType": uinjury or "General",
                "category": "EXERCISE",
                "title": f"Completed: {exname or 'Rehab Protocol'}",
                "description": f"Form Rating: {rating or 5}/5. Feedback: {comment or 'Reps finished smoothly'}",
                "timestamp": ts,
                "severity": "NORMAL"
            })

        # 3. AI Triage Inquiries
        if user_id:
            cur.execute("""
                SELECT c.message_id, c.user_id, u.name, u.email, u.injury_type,
                       c.author_role, c.message_text, c.sent_on
                FROM chat_messages c
                JOIN users u ON c.user_id = u.user_id
                WHERE c.user_id = %s
                ORDER BY c.sent_on DESC LIMIT 25;
            """, (user_id,))
        else:
            cur.execute("""
                SELECT c.message_id, c.user_id, u.name, u.email, u.injury_type,
                       c.author_role, c.message_text, c.sent_on
                FROM chat_messages c
                JOIN users u ON c.user_id = u.user_id
                ORDER BY c.sent_on DESC LIMIT 30;
            """)
        for r in cur.fetchall():
            mid = r["message_id"] if isinstance(r, dict) else r[0]
            uid = r["user_id"] if isinstance(r, dict) else r[1]
            uname = r["name"] if isinstance(r, dict) else r[2]
            uemail = r["email"] if isinstance(r, dict) else r[3]
            uinjury = r["injury_type"] if isinstance(r, dict) else r[4]
            role = r["author_role"] if isinstance(r, dict) else r[5]
            text = r["message_text"] if isinstance(r, dict) else r[6]
            ts = str(r["sent_on"] if isinstance(r, dict) else r[7])

            activities.append({
                "id": f"chat_{mid}",
                "userId": str(uid),
                "userName": uname,
                "userEmail": uemail,
                "injuryType": uinjury or "General",
                "category": "AI_CHAT",
                "title": f"AI Coach Consultation ({role})",
                "description": f"Note: \"{text[:120]}...\"" if len(text) > 120 else f"Note: \"{text}\"",
                "timestamp": ts,
                "severity": "NORMAL"
            })

        # 4. Community Peer Discussions
        if user_id:
            cur.execute("""
                SELECT f.post_id, f.user_id, u.name, u.email, u.injury_type,
                       f.title, f.content, f.category, f.created_at
                FROM forum_posts f
                JOIN users u ON f.user_id = u.user_id
                WHERE f.user_id = %s
                ORDER BY f.created_at DESC LIMIT 25;
            """, (user_id,))
        else:
            cur.execute("""
                SELECT f.post_id, f.user_id, u.name, u.email, u.injury_type,
                       f.title, f.content, f.category, f.created_at
                FROM forum_posts f
                JOIN users u ON f.user_id = u.user_id
                ORDER BY f.created_at DESC LIMIT 30;
            """)
        for r in cur.fetchall():
            pid = r["post_id"] if isinstance(r, dict) else r[0]
            uid = r["user_id"] if isinstance(r, dict) else r[1]
            uname = r["name"] if isinstance(r, dict) else r[2]
            uemail = r["email"] if isinstance(r, dict) else r[3]
            uinjury = r["injury_type"] if isinstance(r, dict) else r[4]
            title = r["title"] if isinstance(r, dict) else r[5]
            content = r["content"] if isinstance(r, dict) else r[6]
            cat = r["category"] if isinstance(r, dict) else r[7]
            ts = str(r["created_at"] if isinstance(r, dict) else r[8])

            activities.append({
                "id": f"post_{pid}",
                "userId": str(uid),
                "userName": uname,
                "userEmail": uemail,
                "injuryType": uinjury or "General",
                "category": "COMMUNITY",
                "title": f"Posted in {cat}: {title}",
                "description": f"{content[:100]}..." if len(content) > 100 else content,
                "timestamp": ts,
                "severity": "NORMAL"
            })

        activities.sort(key=lambda a: a.get("timestamp", ""), reverse=True)
        return {"activities": activities[:limit]}
    finally:
        cur.close()
        conn.close()

