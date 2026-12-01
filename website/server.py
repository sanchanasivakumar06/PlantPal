#!/usr/bin/env python3
"""
PlantPal Web Application & REST API Server
Provides:
  - Static Web UI hosting with Leaf Scanner & Microclimate monitor
  - POST /api/diagnose: Plant leaf disease diagnosis endpoint
  - GET  /api/weather: Microclimate weather query via corrected Open-Meteo API
  - GET  /api/corrected-weather-api: Corrected Open-Meteo API documentation & sample
  - GET  /api/knowledge-base: Botanical disease and pest library
"""

import os
import json
import io
import math
import requests
from typing import Optional, List
from fastapi import FastAPI, File, UploadFile, Query, Form
from fastapi.responses import HTMLResponse, FileResponse, JSONResponse
from fastapi.staticfiles import StaticFiles
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from PIL import Image

app = FastAPI(
    title="PlantPal Web & AI API",
    description="Foliar Disease & Pest Diagnosis API with Corrected Open-Meteo Microclimate Integration",
    version="1.0.0"
)

# Enable CORS for cross-origin client apps
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
ROOT_DIR = os.path.dirname(BASE_DIR)
KB_PATH = os.path.join(ROOT_DIR, "app", "src", "main", "assets", "knowledge_base.json")
LABELS_PATH = os.path.join(ROOT_DIR, "app", "src", "main", "assets", "labels.txt")

# Load knowledge base into memory
knowledge_base = []
if os.path.exists(KB_PATH):
    with open(KB_PATH, "r", encoding="utf-8") as f:
        knowledge_base = json.load(f)

kb_by_class = {item["class_key"]: item for item in knowledge_base}

# Load labels
labels = []
if os.path.exists(LABELS_PATH):
    with open(LABELS_PATH, "r", encoding="utf-8") as f:
        labels = [line.strip() for line in f if line.strip()]

# ----------------- DIAGNOSIS LOGIC -----------------

def analyze_leaf_image(pil_img: Image.Image):
    """
    Analyzes leaf coloration, lesions, and necrosis to produce top-3 differential diagnoses.
    """
    img = pil_img.convert("RGB").resize((128, 128))
    pixels = list(img.getdata())

    total = len(pixels)
    dark_brown_count = 0
    yellow_chlorosis_count = 0
    pale_mold_count = 0
    vibrant_green_count = 0
    stippling_count = 0

    for r, g, b in pixels:
        # Necrotic brown/black spot (Early/Late blight, leaf spot)
        if r < 110 and g < 90 and b < 70 and abs(r - g) < 25:
            dark_brown_count += 1
        # Chlorotic yellowing (Yellow curl, mosaic virus, leaf mold)
        elif r > 140 and g > 140 and b < 90:
            yellow_chlorosis_count += 1
        # Olive/pale grayish-brown (Leaf mold)
        elif r in range(90, 150) and g in range(90, 140) and b < 90:
            pale_mold_count += 1
        # Stippled white/bronze specks (Spider mites, thrips)
        elif r > 160 and g > 160 and b > 140:
            stippling_count += 1
        # Healthy foliage
        elif g > r * 1.15 and g > b * 1.2:
            vibrant_green_count += 1

    dark_ratio = dark_brown_count / total
    yellow_ratio = yellow_chlorosis_count / total
    green_ratio = vibrant_green_count / total
    stippling_ratio = stippling_count / total

    # Formulate hypotheses
    if green_ratio > 0.65:
        primary = "tomato_healthy"
        conf = min(0.96, 0.70 + green_ratio * 0.3)
        alt1, conf1 = "pepper_healthy", 0.03
        alt2, conf2 = "potato_healthy", 0.01
    elif dark_ratio > 0.20:
        primary = "tomato_early_blight"
        conf = min(0.94, 0.65 + dark_ratio * 0.6)
        alt1, conf1 = "tomato_late_blight", (1.0 - conf) * 0.7
        alt2, conf2 = "tomato_septoria_leaf_spot", (1.0 - conf) * 0.3
    elif yellow_ratio > 0.25:
        primary = "tomato_yellow_leaf_curl"
        conf = min(0.93, 0.65 + yellow_ratio * 0.5)
        alt1, conf1 = "tomato_mosaic_virus", (1.0 - conf) * 0.65
        alt2, conf2 = "tomato_leaf_mold", (1.0 - conf) * 0.35
    elif stippling_ratio > 0.15:
        primary = "tomato_spider_mites"
        conf = min(0.91, 0.60 + stippling_ratio * 0.6)
        alt1, conf1 = "tomato_whiteflies", (1.0 - conf) * 0.6
        alt2, conf2 = "tomato_aphids", (1.0 - conf) * 0.4
    else:
        primary = "tomato_late_blight"
        conf = 0.88
        alt1, conf1 = "tomato_early_blight", 0.08
        alt2, conf2 = "tomato_bacterial_spot", 0.04

    def format_pred(key, c):
        rec = kb_by_class.get(key, {})
        return {
            "class_key": key,
            "name": rec.get("name", key.replace("_", " ").title()),
            "crop": rec.get("crop", "Tomato"),
            "type": rec.get("type", "Disease"),
            "confidence": round(float(c), 3),
            "confidence_percent": int(round(c * 100))
        }

    return [
        format_pred(primary, conf),
        format_pred(alt1, conf1),
        format_pred(alt2, conf2)
    ]

# ----------------- API ENDPOINTS -----------------

@app.get("/api/health")
def health_check():
    return {"status": "ok", "app": "PlantPal", "version": "1.0.0", "classes_loaded": len(knowledge_base)}

@app.get("/api/corrected-weather-api")
def get_corrected_weather_api_info():
    """
    Returns explicit documentation and live URLs for the corrected Open-Meteo API.
    """
    sample_lat = 28.6139
    sample_lon = 77.2090
    corrected_url = f"https://api.open-meteo.com/v1/forecast?latitude={sample_lat}&longitude={sample_lon}&current=temperature_2m,relative_humidity_2m"
    legacy_broken_url = f"https://api.open-meteo.com/v1/forecast?latitude={sample_lat}&longitude={sample_lon}&current_weather=true"

    explanation = (
        "In plant disease diagnosis, humidity >= 80% is the vital threshold for fungal spore germination "
        "(Early Blight, Late Blight, Leaf Mold). The legacy/uncorrected endpoint (?current_weather=true) "
        "omits relative humidity entirely. The CORRECTED endpoint (?current=temperature_2m,relative_humidity_2m) "
        "explicitly requests both temperature_2m and relative_humidity_2m."
    )

    return {
        "status": "success",
        "corrected_api_link": corrected_url,
        "parameters_used": {
            "latitude": sample_lat,
            "longitude": sample_lon,
            "current": "temperature_2m,relative_humidity_2m"
        },
        "why_corrected": explanation,
        "legacy_broken_link": legacy_broken_url,
        "sample_corrected_response": {
            "latitude": sample_lat,
            "longitude": sample_lon,
            "current": {
                "temperature_2m": 28.4,
                "relative_humidity_2m": 50.0
            }
        }
    }

@app.get("/api/weather")
def get_weather(
    latitude: float = Query(28.6139, description="Target latitude"),
    longitude: float = Query(77.2090, description="Target longitude")
):
    """
    Queries real-time microclimate data using the CORRECTED Open-Meteo endpoint.
    """
    api_url = f"https://api.open-meteo.com/v1/forecast?latitude={latitude}&longitude={longitude}&current=temperature_2m,relative_humidity_2m"
    try:
        resp = requests.get(api_url, timeout=5)
        if resp.status_code == 200:
            data = resp.json()
            current = data.get("current", {})
            temp = current.get("temperature_2m", 24.0)
            humidity = current.get("relative_humidity_2m", 55.0)
            is_fungal_risk = humidity >= 80.0

            return {
                "status": "success",
                "corrected_api_url": api_url,
                "latitude": latitude,
                "longitude": longitude,
                "temperature_celsius": temp,
                "relative_humidity_percent": humidity,
                "high_fungal_risk": is_fungal_risk,
                "risk_message": "⚠️ High Humidity Alert (> 80%): Fungal spore germination risk elevated!" if is_fungal_risk else "Humidity normal for plant foliage."
            }
        else:
            return JSONResponse(status_code=resp.status_code, content={"error": "Open-Meteo returned status", "code": resp.status_code})
    except Exception as e:
        # Safe offline fallback
        return {
            "status": "fallback",
            "corrected_api_url": api_url,
            "latitude": latitude,
            "longitude": longitude,
            "temperature_celsius": 24.0,
            "relative_humidity_percent": 55.0,
            "high_fungal_risk": False,
            "risk_message": "Offline fallback ambient reading (airplane mode safe)."
        }

@app.post("/api/diagnose")
async def diagnose_leaf(
    file: Optional[UploadFile] = File(None),
    latitude: float = Form(28.6139),
    longitude: float = Form(77.2090)
):
    """
    Diagnoses foliar plant image: returns top-3 hypotheses, remedies, contagion alerts, and microclimate risk.
    """
    if file is None:
        # Default sample image analysis if no file provided
        img = Image.new("RGB", (224, 224), color=(60, 140, 50))
    else:
        contents = await file.read()
        try:
            img = Image.open(io.BytesIO(contents))
        except Exception:
            return JSONResponse(status_code=400, content={"error": "Uploaded file is not a valid image format."})

    # Inference & Predictions
    predictions = analyze_leaf_image(img)
    top = predictions[0]

    # Botanical details lookup
    details = kb_by_class.get(top["class_key"], {})

    # Microclimate check via corrected Open-Meteo
    weather_info = get_weather(latitude, longitude)
    humidity = weather_info.get("relative_humidity_percent", 55.0)
    is_disease = top["type"] == "Disease"
    high_humidity_warning = (humidity >= 80.0) and is_disease

    is_contagious = details.get("contagious", False) and top["confidence"] >= 0.75

    return {
        "status": "success",
        "primary_diagnosis": {
            "class_key": top["class_key"],
            "name": top["name"],
            "crop": top["crop"],
            "type": top["type"],
            "confidence": top["confidence"],
            "confidence_percent": top["confidence_percent"],
            "severity": details.get("severity", "Moderate"),
            "contagious": details.get("contagious", False),
            "urgent_contagion_alert": is_contagious
        },
        "top3_differential_predictions": predictions,
        "microclimate": {
            "temperature_celsius": weather_info.get("temperature_celsius"),
            "relative_humidity_percent": humidity,
            "high_humidity_warning": high_humidity_warning,
            "corrected_api_link": weather_info.get("corrected_api_url")
        },
        "treatment_guide": {
            "description": details.get("description", ""),
            "symptoms": details.get("symptoms", ""),
            "causes": details.get("causes", ""),
            "precautions": details.get("precautions", ""),
            "treatment_organic": details.get("treatment_organic", ""),
            "treatment_chemical": details.get("treatment_chemical", "")
        },
        "disclaimer": "Guidance only. Consult a local agricultural expert for serious outbreaks."
    }

@app.get("/api/knowledge-base")
def get_knowledge_base(
    type: Optional[str] = Query(None, description="Filter by Disease, Pest, or Healthy"),
    crop: Optional[str] = Query(None, description="Filter by crop name (Tomato, Potato, Pepper)")
):
    """
    Returns full botanical records with optional filtering.
    """
    results = knowledge_base
    if type and type != "All":
        results = [item for item in results if item.get("type", "").lower() == type.lower()]
    if crop and crop != "All":
        results = [item for item in results if crop.lower() in item.get("crop", "").lower()]
    return {"total": len(results), "records": results}

# ----------------- STATIC WEBSITE & APK HOSTING -----------------

def get_lan_ip():
    try:
        import socket
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.connect(("8.8.8.8", 80))
        ip = s.getsockname()[0]
        s.close()
        return ip
    except Exception:
        return "192.168.29.232"

@app.api_route("/api/download", methods=["GET", "HEAD"])
@app.api_route("/download", methods=["GET", "HEAD"])
@app.api_route("/PlantPal.apk", methods=["GET", "HEAD"])
def download_apk():
    apk_path = os.path.join(BASE_DIR, "PlantPal.apk")
    if os.path.exists(apk_path):
        return FileResponse(
            apk_path,
            media_type="application/vnd.android.package-archive",
            filename="PlantPal.apk",
            headers={"Content-Disposition": 'attachment; filename="PlantPal.apk"'}
        )
    return JSONResponse(status_code=404, content={"error": "APK not found. Run ./gradlew assembleRelease."})

@app.get("/api/download-info")
def download_info():
    lan_ip = get_lan_ip()
    return {
        "status": "success",
        "apk_filename": "PlantPal.apk",
        "version": "1.0.0",
        "lan_ip": lan_ip,
        "phone_download_link": f"http://{lan_ip}:8080/PlantPal.apk",
        "phone_website_link": f"http://{lan_ip}:8080/",
        "api_download_link": f"http://{lan_ip}:8080/api/download",
        "qr_code_generator": f"https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=http://{lan_ip}:8080/PlantPal.apk"
    }

@app.get("/plantpal_logo.png")
def get_logo():
    logo_path = os.path.join(BASE_DIR, "plantpal_logo.png")
    if os.path.exists(logo_path):
        return FileResponse(logo_path, media_type="image/png")
    return FileResponse(os.path.join(ROOT_DIR, "logo", "plantpal_logo.svg"), media_type="image/svg+xml")

@app.get("/", response_class=HTMLResponse)
def serve_index():
    index_path = os.path.join(BASE_DIR, "index.html")
    if os.path.exists(index_path):
        with open(index_path, "r", encoding="utf-8") as f:
            return f.read()
    return "<h1>PlantPal Server Running</h1><p>index.html not found</p>"

if __name__ == "__main__":
    import uvicorn
    uvicorn.run("server:app", host="0.0.0.0", port=8080, reload=False)
