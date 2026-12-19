import os
import sys
from pathlib import Path
import uvicorn

if __name__ == "__main__":
    backend_dir = Path(__file__).resolve().parent / "backend"
    sys.path.insert(0, str(backend_dir))
    print("==================================================")
    print("  🚀 Starting HEALYTICS FastAPI Backend (Port 8080)")
    print("  Swagger UI: http://localhost:8080/docs")
    print("  AI Coach:   http://localhost:8080/mood/chat")
    print("==================================================")
    uvicorn.run("main:app", host="0.0.0.0", port=8080, reload=True, app_dir=str(backend_dir))
