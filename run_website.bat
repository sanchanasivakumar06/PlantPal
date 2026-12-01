@echo off
title PlantPal Server
echo ========================================================
echo   PlantPal - Smart Leaf Disease & Pest Diagnosis Server
echo ========================================================
echo.
echo Starting web server on http://localhost:8080 ...
echo Press Ctrl+C to terminate.
echo.
start "" "http://localhost:8080"
python -m uvicorn website.server:app --host 0.0.0.0 --port 8080
pause
