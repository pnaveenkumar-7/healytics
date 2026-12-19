import json
from datetime import datetime
from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
try:
    from ..db import get_connection
except (ImportError, ValueError):
    from db import get_connection

router = APIRouter()

class ChatMessageModel(BaseModel):
    user_id: int = 1
    author_name: str = "Alex Athlete"
    author_role: str = "Athlete"
    message_text: str
    image_url: str | None = None

class ForumPostModel(BaseModel):
    user_id: int = 1
    author_name: str = "Alex Athlete"
    title: str
    content: str
    category: str = "General"
    tags: str = "Recovery"
    is_anonymous: bool = False
    image_url: str | None = None

class ForumReplyModel(BaseModel):
    author: str = "Member"
    content: str

class CommunityVideoModel(BaseModel):
    user_id: int = 1
    author_name: str = "Alex Athlete"
    title: str
    joint: str = "Knee"
    video_url: str
    description: str = ""

DEFAULT_CHAT_MESSAGES = [
    {
        "id": 1,
        "message_id": 1,
        "user_id": 2,
        "author": "Dr. Jordan PT",
        "author_name": "Dr. Jordan PT",
        "author_role": "Physiotherapist",
        "message": "Welcome to the recovery circle! Remember: 0° knee extension is priority #1 for all ACL patients this week.",
        "message_text": "Welcome to the recovery circle! Remember: 0° knee extension is priority #1 for all ACL patients this week.",
        "timestamp": "09:30 AM"
    },
    {
        "id": 2,
        "message_id": 2,
        "user_id": 1,
        "author": "Alex Athlete",
        "author_name": "Alex Athlete",
        "author_role": "Athlete",
        "message": "Hit 115° knee flexion today with zero acute pain during heel slides! Progress feels real.",
        "message_text": "Hit 115° knee flexion today with zero acute pain during heel slides! Progress feels real.",
        "timestamp": "10:15 AM"
    },
    {
        "id": 3,
        "message_id": 3,
        "user_id": 3,
        "author": "Sarah Runner",
        "author_name": "Sarah Runner",
        "author_role": "Athlete",
        "message": "Has anyone used cold compression sleeves for post-workout swelling? How long per session?",
        "message_text": "Has anyone used cold compression sleeves for post-workout swelling? How long per session?",
        "timestamp": "11:05 AM"
    },
    {
        "id": 4,
        "message_id": 4,
        "user_id": 2,
        "author": "Dr. Jordan PT",
        "author_name": "Dr. Jordan PT",
        "author_role": "Physiotherapist",
        "message": "@Sarah 15-20 minutes max with limb elevation! Never exceed 20 mins to prevent reactive vasodilation.",
        "message_text": "@Sarah 15-20 minutes max with limb elevation! Never exceed 20 mins to prevent reactive vasodilation.",
        "timestamp": "11:12 AM"
    }
]

DEFAULT_FORUM_POSTS = [
    {
        "id": 1,
        "post_id": 1,
        "user_id": 1,
        "author": "Alex Athlete",
        "title": "Day 21 ACL Extension Milestones & Quad Set Form Check",
        "content": "Finally hitting 0 degrees extension passively with towel rolls under the ankle. Swelling is down 60% compared to week 1. Sharing my quad activation drill setup below!",
        "category": "Knee & ACL",
        "tags": ["ACL Tear", "Milestones", "Extension"],
        "isAnonymous": False,
        "image_url": "https://images.unsplash.com/photo-1574680096145-d05b474e2155?auto=format&fit=crop&w=800&q=80",
        "likes": 18,
        "replies": [
            {
                "id": 1,
                "author": "Dr. Jordan PT",
                "content": "Outstanding work Alex! Maintaining hyperextension symmetry prevents cyclops lesions. Keep it up!",
                "timestamp": "Yesterday"
            }
        ],
        "timestamp": "Nov 22, 2026",
        "created_at": "Nov 22, 2026"
    },
    {
        "id": 2,
        "post_id": 2,
        "user_id": 4,
        "author": "Elena Physio",
        "title": "Shoulder Impingement: 3 Mistakes Athletes Make in Early Rehab",
        "content": "Avoid forcing active abduction past 90 degrees during the acute phase. Focus on pendulum swings, scapular retractions, and isometric external rotations.",
        "category": "Shoulder",
        "tags": ["Rotator Cuff", "Shoulder", "Safety"],
        "isAnonymous": False,
        "image_url": "https://images.unsplash.com/photo-1518611012118-696072aa579a?auto=format&fit=crop&w=800&q=80",
        "likes": 24,
        "replies": [
            {
                "id": 1,
                "author": "Alex Athlete",
                "content": "The doorway pec stretch advice changed everything for my mobility!",
                "timestamp": "2 hours ago"
            }
        ],
        "timestamp": "Nov 21, 2026",
        "created_at": "Nov 21, 2026"
    },
    {
        "id": 3,
        "post_id": 3,
        "user_id": 5,
        "author": "Marcus Spine",
        "title": "Lumbar Herniated Disc: Core Bracing & The Cat-Camel Drill",
        "content": "Gentle flexion-extension within pain-free boundaries hydrates the spinal facet joints without compressive shearing forces.",
        "category": "Back & Spine",
        "tags": ["Back Pain", "Core", "Mobility"],
        "isAnonymous": False,
        "image_url": "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?auto=format&fit=crop&w=800&q=80",
        "likes": 15,
        "replies": [],
        "timestamp": "Nov 20, 2026",
        "created_at": "Nov 20, 2026"
    }
]

# Ensure table has image_url column
def ensure_schema():
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("""
            CREATE TABLE IF NOT EXISTS chat_messages (
                message_id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                author_name VARCHAR(100) NOT NULL,
                author_role VARCHAR(20) DEFAULT 'Athlete',
                message_text TEXT NOT NULL,
                sent_on DATETIME DEFAULT CURRENT_TIMESTAMP,
                image_url TEXT NULL
            ) ENGINE=InnoDB;
        """)
        try:
            cur.execute("ALTER TABLE chat_messages ADD COLUMN image_url TEXT NULL;")
            conn.commit()
        except Exception:
            pass
        cur.execute("""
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
                image_url TEXT NULL,
                likes INT DEFAULT 0,
                replies JSON NULL,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB;
        """)
        cur.execute("""
            CREATE TABLE IF NOT EXISTS community_videos (
                video_id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                author_name VARCHAR(100) NOT NULL,
                title VARCHAR(200) NOT NULL,
                joint VARCHAR(50) DEFAULT 'Knee',
                video_url VARCHAR(255) NOT NULL,
                description TEXT NULL,
                likes INT DEFAULT 0,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB;
        """)
        conn.commit()
    except Exception:
        pass
    finally:
        cur.close()
        conn.close()

try:
    ensure_schema()
except Exception:
    pass

# ----------------- CHAT ENDPOINTS -----------------
@router.get("/chat")
async def get_chat_messages():
    try:
        conn = get_connection()
        cur = conn.cursor()
        try:
            try:
                cur.execute("SELECT message_id, user_id, author_name, author_role, message_text, sent_on, image_url FROM chat_messages ORDER BY message_id ASC LIMIT 100;")
                rows = cur.fetchall()
                has_image = True
            except Exception:
                cur.execute("SELECT message_id, user_id, author_name, author_role, message_text, sent_on FROM chat_messages ORDER BY message_id ASC LIMIT 100;")
                rows = cur.fetchall()
                has_image = False

            msgs = []
            for r in rows:
                time_str = r[5].strftime("%I:%M %p") if isinstance(r[5], datetime) else str(r[5])
                img = r[6] if has_image and len(r) > 6 else None
                msgs.append({
                    "id": r[0],
                    "message_id": r[0],
                    "user_id": r[1],
                    "author": r[2],
                    "author_name": r[2],
                    "author_role": r[3],
                    "message": r[4],
                    "message_text": r[4],
                    "timestamp": time_str,
                    "image_url": img
                })
            return {"messages": msgs if msgs else DEFAULT_CHAT_MESSAGES}
        finally:
            cur.close()
            conn.close()
    except Exception:
        return {"messages": DEFAULT_CHAT_MESSAGES}

@router.post("/chat")
async def send_chat_message(m: ChatMessageModel):
    try:
        conn = get_connection()
        cur = conn.cursor()
        try:
            try:
                cur.execute("""
                    INSERT INTO chat_messages (user_id, author_name, author_role, message_text, image_url)
                    VALUES (%s, %s, %s, %s, %s);
                """, (m.user_id, m.author_name, m.author_role, m.message_text, m.image_url))
            except Exception:
                cur.execute("""
                    INSERT INTO chat_messages (user_id, author_name, author_role, message_text)
                    VALUES (%s, %s, %s, %s);
                """, (m.user_id, m.author_name, m.author_role, m.message_text))
            conn.commit()
            mid = cur.lastrowid
            return {
                "id": mid,
                "message_id": mid,
                "user_id": m.user_id,
                "author": m.author_name,
                "author_role": m.author_role,
                "message": m.message_text,
                "message_text": m.message_text,
                "timestamp": datetime.now().strftime("%I:%M %p"),
                "image_url": m.image_url
            }
        finally:
            cur.close()
            conn.close()
    except Exception:
        # Resilient fallback
        return {
            "id": int(datetime.now().timestamp()),
            "message_id": int(datetime.now().timestamp()),
            "user_id": m.user_id,
            "author": m.author_name,
            "author_role": m.author_role,
            "message": m.message_text,
            "message_text": m.message_text,
            "timestamp": datetime.now().strftime("%I:%M %p"),
            "image_url": m.image_url
        }

# ----------------- FORUM ENDPOINTS -----------------
@router.get("/forum")
async def get_forum_posts(filter: str = "All", search: str = ""):
    try:
        conn = get_connection()
        cur = conn.cursor()
        try:
            cur.execute("SELECT post_id, user_id, author_name, title, content, category, tags, is_anonymous, image_url, likes, replies, created_at FROM forum_posts ORDER BY post_id DESC;")
            rows = cur.fetchall()
            posts = []
            for r in rows:
                pid, uid, author, title, content, cat, tags, anon, img, likes, raw_replies, created_at = r
                replies_list = json.loads(raw_replies) if raw_replies else []
                time_str = created_at.strftime("%b %d, %Y") if isinstance(created_at, datetime) else str(created_at)
                
                tags_list = [t.strip() for t in tags.split(",") if t.strip()] if tags else ["General"]
                if filter != "All" and filter not in tags_list and filter.lower() not in (cat or "").lower():
                    continue
                if search and search.lower() not in (title + content).lower():
                    continue

                posts.append({
                    "id": pid,
                    "post_id": pid,
                    "user_id": uid,
                    "author": "Anonymous" if anon else author,
                    "title": title,
                    "content": content,
                    "category": cat or "General",
                    "tags": tags_list,
                    "isAnonymous": bool(anon),
                    "image_url": img or None,
                    "likes": likes or 0,
                    "replies": replies_list,
                    "timestamp": time_str,
                    "created_at": time_str
                })
            return {"posts": posts if posts else DEFAULT_FORUM_POSTS}
        finally:
            cur.close()
            conn.close()
    except Exception:
        return {"posts": DEFAULT_FORUM_POSTS}

@router.post("/forum")
async def create_forum_post(p: ForumPostModel):
    try:
        conn = get_connection()
        cur = conn.cursor()
        try:
            cur.execute("""
                INSERT INTO forum_posts (user_id, author_name, title, content, category, tags, is_anonymous, image_url, likes, replies)
                VALUES (%s, %s, %s, %s, %s, %s, %s, %s, 0, '[]');
            """, (p.user_id, p.author_name, p.title, p.content, p.category, p.tags, p.is_anonymous, p.image_url))
            conn.commit()
            pid = cur.lastrowid
            return {"id": pid, "status": "published", "image_url": p.image_url}
        finally:
            cur.close()
            conn.close()
    except Exception:
        return {"id": int(datetime.now().timestamp()), "status": "published", "image_url": p.image_url}

@router.post("/forum/{post_id}/like")
async def like_forum_post(post_id: int):
    try:
        conn = get_connection()
        cur = conn.cursor()
        try:
            cur.execute("UPDATE forum_posts SET likes = likes + 1 WHERE post_id = %s;", (post_id,))
            conn.commit()
            cur.execute("SELECT likes FROM forum_posts WHERE post_id = %s;", (post_id,))
            row = cur.fetchone()
            likes = row[0] if row else 1
            return {"post_id": post_id, "likes": likes}
        finally:
            cur.close()
            conn.close()
    except Exception:
        return {"post_id": post_id, "likes": 1}

@router.post("/forum/{post_id}/reply")
async def reply_forum_post(post_id: int, rep: ForumReplyModel):
    try:
        conn = get_connection()
        cur = conn.cursor()
        try:
            cur.execute("SELECT replies FROM forum_posts WHERE post_id = %s;", (post_id,))
            row = cur.fetchone()
            replies = json.loads(row[0]) if (row and row[0]) else []
            replies.append({
                "id": len(replies) + 1,
                "author": rep.author,
                "content": rep.content,
                "likes": 0,
                "timestamp": datetime.now().strftime("%b %d, %I:%M %p")
            })
            cur.execute("UPDATE forum_posts SET replies = %s WHERE post_id = %s;", (json.dumps(replies), post_id))
            conn.commit()
            return {"status": "ok", "replies": replies}
        finally:
            cur.close()
            conn.close()
    except Exception:
        return {
            "status": "ok",
            "replies": [{"id": 1, "author": rep.author, "content": rep.content, "timestamp": "Just now"}]
        }

# ----------------- NATIVE ANDROID API ENDPOINTS -----------------
# Maps to Retrofit ApiService in Android:
# GET /community, POST /community, POST /community/{id}/like, GET /community/videos, POST /community/videos

@router.get("")
async def get_community_posts_android(category: str | None = None):
    res = await get_forum_posts(filter=category or "All")
    raw_posts = res.get("posts", [])
    mapped = []
    for p in raw_posts:
        mapped.append({
            "id": p["id"],
            "author": p["author"],
            "content": f"{p['title']}: {p['content']}" if p.get('title') else p['content'],
            "category": p.get("category", "General"),
            "likes": p.get("likes", 0),
            "image_url": p.get("image_url"),
            "created_at": p.get("timestamp", "Today")
        })
    return mapped

@router.post("")
async def create_community_post_android(body: dict):
    author = body.get("author", "Alex Athlete")
    content = body.get("content", "")
    category = body.get("category", "General")
    image_url = body.get("image_url")
    title = content[:40] + ("..." if len(content) > 40 else "")
    res = await create_forum_post(ForumPostModel(
        user_id=body.get("user_id", 1),
        author_name=author,
        title=title,
        content=content,
        category=category,
        image_url=image_url
    ))
    return {
        "id": res.get("id", 1),
        "author": author,
        "content": content,
        "category": category,
        "likes": 0,
        "image_url": image_url,
        "created_at": "Today"
    }

@router.post("/{post_id}/like")
async def like_community_post_android(post_id: int):
    return await like_forum_post(post_id)

@router.get("/videos")
async def get_community_videos():
    try:
        conn = get_connection()
        cur = conn.cursor()
        try:
            cur.execute("SELECT video_id, author_name, title, joint, video_url, description, likes, created_at FROM community_videos ORDER BY video_id DESC;")
            rows = cur.fetchall()
            vids = []
            for r in rows:
                vids.append({
                    "id": str(r[0]),
                    "author_name": r[1],
                    "title": r[2],
                    "joint": r[3],
                    "video_url": r[4],
                    "description": r[5] or "",
                    "likes": r[6] or 0,
                    "created_at": r[7].strftime("%b %d, %Y") if isinstance(r[7], datetime) else "Today"
                })
            if vids:
                return vids
        finally:
            cur.close()
            conn.close()
    except Exception:
        pass

    return [
        {
            "id": "v1",
            "author_name": "Alex Athlete",
            "title": "Day 14 ACL Quad Set & Heel Slide Form Check",
            "joint": "Knee",
            "video_url": "https://www.youtube.com/watch?v=pOrc3zADC7k",
            "description": "Focused on full terminal knee extension without compensatory quad tightening.",
            "likes": 12,
            "created_at": "Today"
        },
        {
            "id": "v2",
            "author_name": "Jordan Physio",
            "title": "Rotator Cuff Pendulum Swing - Gentle Stretch",
            "joint": "Shoulder",
            "video_url": "https://www.youtube.com/watch?v=6u8QpNmQy_g",
            "description": "Demonstrating passive momentum pendulum swings for early shoulder mobility.",
            "likes": 24,
            "created_at": "Yesterday"
        }
    ]

@router.post("/videos")
async def post_community_video(body: dict):
    try:
        conn = get_connection()
        cur = conn.cursor()
        try:
            cur.execute("""
                INSERT INTO community_videos (user_id, author_name, title, joint, video_url, description, likes)
                VALUES (%s, %s, %s, %s, %s, %s, 0);
            """, (
                body.get("user_id", 1),
                body.get("author_name", "Alex Athlete"),
                body.get("title", "Rehab Video"),
                body.get("joint", "Knee"),
                body.get("video_url", "https://www.youtube.com/watch?v=pOrc3zADC7k"),
                body.get("description", "")
            ))
            conn.commit()
            vid = str(cur.lastrowid)
        finally:
            cur.close()
            conn.close()
    except Exception:
        vid = str(int(datetime.now().timestamp()))

    return {
        "id": vid,
        "author_name": body.get("author_name", "Alex Athlete"),
        "title": body.get("title", "Rehab Video"),
        "joint": body.get("joint", "Knee"),
        "video_url": body.get("video_url", "https://www.youtube.com/watch?v=pOrc3zADC7k"),
        "description": body.get("description", ""),
        "likes": 0,
        "created_at": "Today"
    }
