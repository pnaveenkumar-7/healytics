import os
import json
import hashlib
from datetime import datetime
from fastapi import FastAPI, Request, HTTPException, Depends
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

# Import MySQL DB helper safely
try:
    from .db import get_connection
except (ImportError, ValueError):
    from db import get_connection

app = FastAPI(title="HEALYTICS API", version="2.0.0", description="AI-Powered Recovery & Wellness Platform (BCA Document Spec)")

# Enable CORS for Web and Mobile
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# ---------------------------------------------------------------------------
# Routers
# ---------------------------------------------------------------------------
try:
    from .routers import exercises, mood, user_exercises, symptoms, progress, users, community, admin, ai_service
except (ImportError, ValueError):
    from routers import exercises, mood, user_exercises, symptoms, progress, users, community, admin, ai_service

app.include_router(users.router, prefix="/users", tags=["Users"])
app.include_router(exercises.router, prefix="/exercises", tags=["Exercises"])
app.include_router(mood.router, prefix="/mood", tags=["Mood & AI Coach"])
app.include_router(user_exercises.router, prefix="/user_exercises", tags=["User Exercises"])
app.include_router(symptoms.router, prefix="/symptoms", tags=["Symptoms Tracker"])
app.include_router(progress.router, prefix="/progress", tags=["Progress & Analytics"])
app.include_router(community.router, prefix="/community", tags=["Community & Forum"])
app.include_router(admin.router, prefix="/admin", tags=["Admin Portal"])
app.include_router(ai_service.router, prefix="/ai", tags=["AI Service"])

# ---------------------------------------------------------------------------
# Seed Data from Document Pages 64-66, 72-76
# ---------------------------------------------------------------------------
DOCUMENT_EXERCISES = [
    {
        "name": "Knee Strengthening Basics",
        "description": "Basic knee strengthening exercises for early recovery phase",
        "video_url": "https://www.youtube.com/watch?v=pOrc3zADC7k",
        "difficulty_lvl": "Beginner",
        "body_part": "Knee",
        "target_muscle": "Quadriceps, Hamstrings, Calves",
        "recommended_rep": "3 sets of 12 reps",
        "duration_mins": 12,
        "injury_type": ["ACL Tear", "MCL Tear", "Meniscus Tear", "Patellar Tendonitis"],
        "benefits": ["Improves stability", "Reduces pain", "Builds strength"],
        "instructions": "1. Quad Sets: Sit upright, tighten thigh muscle, press knee down into mat for 5s.\n2. Straight Leg Raises: Lift leg 12 inches keeping knee locked.\n3. Heel Slides: Gently slide heel toward buttocks within comfort.",
        "safety_tips": "Do not hyperextend. Stop if swelling increases."
    },
    {
        "name": "Shoulder Mobility & Flexibility",
        "description": "Gentle shoulder mobility to restore range of motion",
        "video_url": "https://www.youtube.com/watch?v=6u8QpNmQy_g",
        "difficulty_lvl": "Beginner",
        "body_part": "Shoulder",
        "target_muscle": "Rotator Cuff, Deltoids, Trapezius",
        "recommended_rep": "10-15 gentle rotations",
        "duration_mins": 15,
        "injury_type": ["Rotator Cuff Tear", "Shoulder Impingement", "Frozen Shoulder"],
        "benefits": ["Increases flexibility", "Reduces stiffness", "Improves circulation"],
        "instructions": "1. Pendulum Swings: Lean forward, dangle arm, gently sway in small circles.\n2. Wall Crawls: Slowly walk fingertips up a wall to pain-free height.\n3. Doorway Pec Stretch: Light stretch across chest.",
        "safety_tips": "Never force the arm above head if sharp pain strikes."
    },
    {
        "name": "Lower Back Pain Relief",
        "description": "Effective exercises for lower back pain relief and spinal stabilization",
        "video_url": "https://www.youtube.com/watch?v=DWmGArQBtFI",
        "difficulty_lvl": "Beginner",
        "body_part": "Back",
        "target_muscle": "Core, Lumbar Extensors, Glutes",
        "recommended_rep": "10 fluid repetitions",
        "duration_mins": 18,
        "injury_type": ["Lower Back Pain", "Herniated Disc", "Muscle Strain"],
        "benefits": ["Relieves tension", "Strengthens core", "Improves posture"],
        "instructions": "1. Pelvic Tilts: Lie on back, flatten spine against floor by engaging abdominal wall.\n2. Cat-Camel: Controlled rhythmic arching on all fours.\n3. Knee-to-Chest: Gently draw one knee at a time to chest.",
        "safety_tips": "Avoid sudden twisting or forward bending under load."
    },
    {
        "name": "Ankle Rehabilitation Program",
        "description": "Comprehensive ankle rehab for improved stability and proprioception",
        "video_url": "https://www.youtube.com/watch?v=g-iXYapbuqk",
        "difficulty_lvl": "Intermediate",
        "body_part": "Ankle",
        "target_muscle": "Gastrocnemius, Soleus, Peroneals, Tibialis",
        "recommended_rep": "Alphabet tracing twice",
        "duration_mins": 14,
        "injury_type": ["Ankle Sprain", "Achilles Tendonitis"],
        "benefits": ["Restores balance", "Prevents re-injury", "Builds strength"],
        "instructions": "1. Ankle Alphabet: Trace uppercase letters with big toe.\n2. Calf Raises: Slow controlled rise onto balls of feet.\n3. Single Leg Balance: Stand on one foot for 30s near a wall.",
        "safety_tips": "Wear supportive athletic footwear when performing standing balance."
    }
]

# ---------------------------------------------------------------------------
# Database Schema Setup
# ---------------------------------------------------------------------------
@app.on_event("startup")
def load_ai_models():
    """Pre-load all 3 Scikit-Learn AI models into memory on server startup."""
    try:
        from routers.ai_service import load_models
        load_models()
    except Exception as e:
        import logging
        logging.getLogger("healytrix.startup").warning(f"AI model pre-load skipped: {e}")


@app.on_event("startup")
def create_tables():
    conn = get_connection()
    cur = conn.cursor()
    try:
        # Check if table exercises has 'exercise_id'
        cur.execute("""
            SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS
            WHERE TABLE_SCHEMA = 'healytics' AND TABLE_NAME = 'exercises' AND COLUMN_NAME = 'exercise_id';
        """)
        has_new_schema = cur.fetchone()

        if not has_new_schema:
            print("Migrating schema to exact 8-table specification from BCA document...")
            cur.execute("DROP TABLE IF EXISTS user_exercises, voice_logs, symptoms, progress, chat_messages, forum_posts, exercises, users;")
            conn.commit()
        else:
            for ex in DOCUMENT_EXERCISES:
                cur.execute("UPDATE exercises SET video_url = %s WHERE name = %s;", (ex["video_url"], ex["name"]))
            conn.commit()

        # 1. Users Table (Document Page 47)
        cur.execute("""
            CREATE TABLE IF NOT EXISTS users (
                user_id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                email VARCHAR(100) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL,
                age INT(3) NULL,
                gender VARCHAR(10) NULL,
                user_type VARCHAR(20) DEFAULT 'Patient',
                phone VARCHAR(30) NULL,
                emergency_contact VARCHAR(100) NULL,
                injury_type VARCHAR(100) NULL,
                goals TEXT NULL,
                medical_history TEXT NULL,
                profile VARCHAR(200) NULL,
                progress_pct INT DEFAULT 0,
                is_admin BOOLEAN DEFAULT FALSE,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB;
        """)

        # 2. Symptoms Table (Document Page 47)
        cur.execute("""
            CREATE TABLE IF NOT EXISTS symptoms (
                symptom_id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                symptom_type VARCHAR(50) NOT NULL,
                intensity INT(3) NOT NULL,
                duration INT(5) NULL,
                location VARCHAR(100) NULL,
                relief_method VARCHAR(200) NULL,
                recorded_on DATETIME DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB;
        """)

        # 3. Chat Messages Table (Document Page 48)
        cur.execute("""
            CREATE TABLE IF NOT EXISTS chat_messages (
                message_id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                author_name VARCHAR(100) NOT NULL,
                author_role VARCHAR(20) DEFAULT 'Patient',
                message_text TEXT NOT NULL,
                sent_on DATETIME DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB;
        """)

        # 4. Exercises Table (Document Page 48)
        cur.execute("""
            CREATE TABLE IF NOT EXISTS exercises (
                exercise_id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                description TEXT NULL,
                video_url VARCHAR(255) NULL,
                difficulty_lvl VARCHAR(20) NULL,
                target_muscle VARCHAR(150) NULL,
                recommended_rep VARCHAR(50) NULL,
                data JSON NULL
            ) ENGINE=InnoDB;
        """)

        # 5. User-Exercises Table (Document Page 49)
        cur.execute("""
            CREATE TABLE IF NOT EXISTS user_exercises (
                user_exercise_id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                exercise_id INT NOT NULL,
                completed_on DATETIME DEFAULT CURRENT_TIMESTAMP,
                rating INT(2) NULL,
                feedback_comment TEXT NULL,
                feedback_category VARCHAR(50) NULL
            ) ENGINE=InnoDB;
        """)

        # 6. Voice Logs Table (Document Page 49)
        cur.execute("""
            CREATE TABLE IF NOT EXISTS voice_logs (
                voice_log_id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                file_url VARCHAR(255) NOT NULL,
                emotion_result VARCHAR(50) NULL,
                recorded_on DATETIME DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB;
        """)

        # 7. Progress Table (Document Page 50)
        cur.execute("""
            CREATE TABLE IF NOT EXISTS progress (
                progress_id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                date_checked DATE NULL,
                symptom_score INT(3) NULL,
                exercise_score INT(3) NULL,
                mood_status VARCHAR(50) NULL,
                ai_summary TEXT NULL
            ) ENGINE=InnoDB;
        """)

        # 8. Forum Posts Table (Document Page 72)
        cur.execute("""
            CREATE TABLE IF NOT EXISTS forum_posts (
                post_id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                author_name VARCHAR(100) NOT NULL,
                title VARCHAR(200) NOT NULL,
                content TEXT NOT NULL,
                category VARCHAR(50) DEFAULT 'General',
                tags VARCHAR(255) DEFAULT 'Recovery',
                is_anonymous BOOLEAN DEFAULT FALSE,
                likes INT DEFAULT 0,
                replies JSON NULL,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB;
        """)

        conn.commit()

        # Seed Exercises from Document Specification
        cur.execute("SELECT COUNT(*) FROM exercises;")
        if cur.fetchone()[0] == 0:
            for ex in DOCUMENT_EXERCISES:
                cur.execute("""
                    INSERT INTO exercises (name, description, video_url, difficulty_lvl, target_muscle, recommended_rep, data)
                    VALUES (%s, %s, %s, %s, %s, %s, %s);
                """, (
                    ex["name"], ex["description"], ex["video_url"],
                    ex["difficulty_lvl"], ex["target_muscle"], ex["recommended_rep"],
                    json.dumps(ex)
                ))
            conn.commit()
        else:
            for ex in DOCUMENT_EXERCISES:
                cur.execute("UPDATE exercises SET video_url = %s WHERE name = %s;", (ex["video_url"], ex["name"]))
            conn.commit()

        # Seed Initial Forum Posts
        cur.execute("SELECT COUNT(*) FROM forum_posts;")
        if cur.fetchone()[0] == 0:
            sample_replies = json.dumps([
                {"author": "Dr. Marcus Chen", "content": "Ice for 15 minutes post-workout will significantly reduce this inflammation.", "timestamp": "Nov 18, 2026"}
            ])
            cur.execute("""
                INSERT INTO forum_posts (user_id, author_name, title, content, category, tags, likes, replies)
                VALUES (1, 'Sarah Jenkins', 'Week 4 ACL Post-Op: Swelling Management', 'Experiencing mild joint stiffness after morning stretches. Any tips on ice vs heat contrast therapy?', 'Knee & ACL', 'Recovery,Exercise', 14, %s);
            """, (sample_replies,))
            conn.commit()

        # Seed Chat Messages
        cur.execute("SELECT COUNT(*) FROM chat_messages;")
        if cur.fetchone()[0] == 0:
            cur.execute("""
                INSERT INTO chat_messages (user_id, author_name, author_role, message_text)
                VALUES (1, 'Dr. Marcus Chen', 'Doctor', 'Welcome to the HEALYTICS Recovery Circle! Focus on pain-free range of motion today.');
            """)
            cur.execute("""
                INSERT INTO chat_messages (user_id, author_name, author_role, message_text)
                VALUES (2, 'Alex Athlete', 'Athlete', 'Completed the Knee Strengthening Basics session today. Feeling much more stable!');
            """)
            conn.commit()

        # Seed Default Users (Patient, Athlete, Doctor, Admin)
        cur.execute("SELECT COUNT(*) FROM users;")
        if cur.fetchone()[0] == 0:
            default_users = [
                ("Alex Athlete", "athlete@healytics.com", hashlib.sha256("password123".encode()).hexdigest(), 22, "Male", "Athlete", "+1-555-0199", "Coach Smith (+1-555-0198)", "ACL Tear", "Return to competitive soccer in 12 weeks", "Right knee ACL reconstruction (hamstring graft)", 85, False),
                ("Emma Patient", "patient@healytics.com", hashlib.sha256("password123".encode()).hexdigest(), 34, "Female", "Patient", "+1-555-0245", "John Doe (+1-555-0246)", "Lower Back Pain", "Pain-free daily walking and desk work", "L4-L5 disc herniation diagnosed 6 months ago", 60, False),
                ("Dr. Marcus Chen", "doctor@healytics.com", hashlib.sha256("password123".encode()).hexdigest(), 45, "Male", "Doctor", "+1-555-0388", "Clinic Admin (+1-555-0389)", "Sports Medicine", "Oversee physical therapy compliance", "Board Certified Orthopedic Physical Therapist", 100, False),
                ("Darun M K (Admin)", "admin@healytics.com", hashlib.sha256("admin123".encode()).hexdigest(), 21, "Male", "Admin", "+91-9876543210", "Department HoD", "System Admin", "Healytics platform stability & safety", "Lead Developer (24BCA105)", 100, True),
            ]
            for u in default_users:
                cur.execute("""
                    INSERT INTO users (name, email, password, age, gender, user_type, phone, emergency_contact, injury_type, goals, medical_history, progress_pct, is_admin)
                    VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s);
                """, u)
            conn.commit()

        # Permanent Clinical Administrator Credentials Guarantee
        admin_pw_hash = hashlib.sha256("admin123".encode()).hexdigest()
        cur.execute("SELECT user_id FROM users WHERE email = 'admin@healytics.com';")
        admin_row = cur.fetchone()
        if not admin_row:
            cur.execute("""
                INSERT INTO users (name, email, password, age, gender, user_type, phone, emergency_contact, injury_type, goals, medical_history, progress_pct, is_admin)
                VALUES ('Darun M K (Admin)', 'admin@healytics.com', %s, 21, 'Male', 'Admin', '+91-9876543210', 'Department HoD', 'System Admin', 'Healytics platform stability & safety', 'Lead Developer (24BCA105)', 100, TRUE);
            """, (admin_pw_hash,))
            conn.commit()
        else:
            cur.execute("UPDATE users SET is_admin = TRUE, user_type = 'Admin', password = %s WHERE email = 'admin@healytics.com';", (admin_pw_hash,))
            conn.commit()


    finally:
        cur.close()
        conn.close()

# ---------------------------------------------------------------------------
# Simple health endpoint
# ---------------------------------------------------------------------------
@app.get("/health", tags=["Health"])
async def health():
    return {
        "status": "ok",
        "platform": "HEALYTICS (Darun M K 24BCA105)",
        "version": "2.0.0",
        "database": "MySQL 8.0 (8-Table Relational Schema)"
    }

if __name__ == "__main__":
    import uvicorn
    import sys
    from pathlib import Path
    # Ensure current directory is in sys.path
    curr_dir = str(Path(__file__).resolve().parent)
    if curr_dir not in sys.path:
        sys.path.insert(0, curr_dir)
    print("Starting HEALYTICS API Server on http://0.0.0.0:8080 ...")
    uvicorn.run("main:app", host="0.0.0.0", port=8080, reload=True)

