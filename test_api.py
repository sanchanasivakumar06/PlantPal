#!/usr/bin/env python3
"""
PlantPal API Test Script
Tests the local server endpoints and displays the corrected Open-Meteo URL.
"""

import requests
import json

BASE_URL = "http://localhost:8080"

def test_endpoints():
    print("=" * 65)
    print("  PLANT PAL: API VERIFICATION & ENDPOINT SUITE")
    print("=" * 65)

    # 1. Health
    try:
        r = requests.get(f"{BASE_URL}/api/health", timeout=3)
        print(f"\n[1] Health Check: Status {r.status_code}")
        print("    Response:", r.json())
    except Exception as e:
        print(f"\n[1] Health Check FAILED: {e}")

    # 2. Corrected Weather API Info
    try:
        r = requests.get(f"{BASE_URL}/api/corrected-weather-api", timeout=3)
        data = r.json()
        print(f"\n[2] Corrected Open-Meteo API Info: Status {r.status_code}")
        print("    Corrected URL:", data.get("corrected_api_link"))
        print("    Reason for Correction:", data.get("why_corrected"))
    except Exception as e:
        print(f"\n[2] Corrected API info FAILED: {e}")

    # 3. Live Weather Query
    try:
        r = requests.get(f"{BASE_URL}/api/weather?latitude=28.6139&longitude=77.2090", timeout=5)
        data = r.json()
        print(f"\n[3] Real-time Microclimate: Status {r.status_code}")
        print(f"    Temperature: {data.get('temperature_celsius')}°C")
        print(f"    Relative Humidity: {data.get('relative_humidity_percent')}% RH")
        print(f"    Fungal Spore Risk: {data.get('high_fungal_risk')} ({data.get('risk_message')})")
    except Exception as e:
        print(f"\n[3] Weather Query FAILED: {e}")

    # 4. Foliar Diagnosis
    try:
        r = requests.post(f"{BASE_URL}/api/diagnose", timeout=5)
        data = r.json()
        primary = data.get("primary_diagnosis", {})
        print(f"\n[4] Plant Diagnosis Engine: Status {r.status_code}")
        print(f"    Primary Diagnosis: {primary.get('name')} ({primary.get('crop')})")
        print(f"    Confidence: {primary.get('confidence_percent')}%")
        print(f"    Contagious Alert: {primary.get('urgent_contagion_alert')}")
        print(f"    Organic Remedy: {data.get('treatment_guide', {}).get('treatment_organic')[:80]}...")
    except Exception as e:
        print(f"\n[4] Diagnosis FAILED: {e}")

    print("\n" + "=" * 65)
    print("  All API tests completed! Website available at: http://localhost:8080")
    print("=" * 65)

if __name__ == "__main__":
    test_endpoints()
