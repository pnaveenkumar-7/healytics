@echo off
title HEALYTICS API Server
echo ===================================================
echo   Starting HEALYTICS FastAPI Backend (Port 8080)
echo   Swagger UI: http://localhost:8080/docs
echo   AI Coach:   http://localhost:8080/mood/chat
echo ===================================================
python start_backend.py
pause
