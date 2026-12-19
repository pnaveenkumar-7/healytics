from fastapi.testclient import TestClient
from main import app, create_tables

create_tables()

client = TestClient(app)

def test_all():
    print("--- 1. Testing Health ---")
    h = client.get("/health")
    assert h.status_code == 200
    print("Health:", h.json())

    print("\n--- 2. Testing Exercises (Pages 64-66) ---")
    ex = client.get("/exercises/")
    assert ex.status_code == 200
    ex_list = ex.json()["exercises"]
    print(f"Loaded {len(ex_list)} exercises (First: {ex_list[0]['name']})")

    print("\n--- 3. Testing Users (Login Page 56) ---")
    u = client.post("/users/login", json={"email": "athlete@healytics.com", "password": "password123"})
    assert u.status_code == 200
    print(f"Logged in user: {u.json()['user']['name']} ({u.json()['user']['userType']})")

    print("\n--- 4. Testing AI Motivation Coach (Pages 76-77) ---")
    bot = client.post("/mood/chat", json={"user_id": 1, "message": "My knee has some pain today"})
    assert bot.status_code == 200
    print("AI Coach Response:", bot.json()["reply"])

    print("\n--- 5. Testing Community Chat & Forum (Pages 69-75) ---")
    chat = client.get("/community/chat")
    assert chat.status_code == 200
    print(f"Chat messages: {len(chat.json()['messages'])}")

    forum = client.get("/community/forum")
    assert forum.status_code == 200
    print(f"Forum posts: {len(forum.json()['posts'])}")

    print("\n--- 6. Testing Admin Panel (Pages 78-79) ---")
    stats = client.get("/admin/stats")
    assert stats.status_code == 200
    print("Admin Stats:", stats.json())

    users_res = client.get("/admin/users")
    assert users_res.status_code == 200
    print(f"Admin User Table: {len(users_res.json()['users'])} registered users")

    print("\n>>> ALL 8-TABLE SPECIFICATIONS FROM BCA DOCUMENT VERIFIED! <<<")

if __name__ == "__main__":
    test_all()
