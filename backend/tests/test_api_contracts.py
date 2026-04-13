from __future__ import annotations

import jwt
from fastapi.testclient import TestClient

from app.core.config import get_settings
from app.main import app


def test_health_root_contract() -> None:
    client = TestClient(app)
    response = client.get("/health")

    assert response.status_code == 200
    body = response.json()
    assert body["status"] == "ok"
    assert "message" in body


def test_collective_signals_contract() -> None:
    client = TestClient(app)
    response = client.get("/api/v1/collective-signals")

    assert response.status_code == 200
    payload = response.json()
    assert isinstance(payload, list)
    assert len(payload) >= 1
    assert {"id", "platform", "issueType", "title", "severity"}.issubset(payload[0].keys())


def test_earnings_analyze_contract() -> None:
    client = TestClient(app)
    response = client.post(
        "/api/v1/earnings/analyze",
        json={"daily_earnings": [1200, 1180, 1210, 1175, 1165, 1110, 950]},
    )

    assert response.status_code == 200
    body = response.json()
    assert {"summary", "anomalies", "recommendation"}.issubset(body.keys())


def test_account_health_contract() -> None:
    client = TestClient(app)
    response = client.get("/api/v1/account-health?earnings=1200&earnings=1180&earnings=950")

    assert response.status_code == 200
    body = response.json()
    assert {
        "risk_index",
        "order_drop_percent",
        "reach_score",
        "activity_baseline",
        "sach_analysis",
        "next_steps",
    }.issubset(body.keys())


def test_evidence_extract_contract() -> None:
    client = TestClient(app)
    response = client.post(
        "/api/v1/evidence/extract",
        json={
            "text": "Swiggy screenshot shows payment deduction warning and order drop.",
            "source": "ocr",
        },
    )

    assert response.status_code == 200
    body = response.json()
    assert {"platform", "issue_detected", "evidence_strength"}.issubset(body.keys())


def test_appeal_generate_contract() -> None:
    settings = get_settings()
    settings.supabase_jwt_secret = "unit-test-secret"
    token = jwt.encode({"sub": "worker-123", "email": "worker@example.com"}, settings.supabase_jwt_secret, algorithm="HS256")

    client = TestClient(app)
    response = client.post(
        "/api/v1/appeals/generate",
        json={
            "platform": "Swiggy",
            "issue_detected": "Penalty or account restriction",
            "evidence_summary": "Screenshot notice and payout mismatch",
            "target_language": "English",
        },
        headers={"Authorization": f"Bearer {token}"},
    )

    assert response.status_code == 200
    body = response.json()
    assert {"legal_rights_cited", "draft_letter"}.issubset(body.keys())


def test_auth_verify_contract() -> None:
    settings = get_settings()
    settings.supabase_jwt_secret = "unit-test-secret"
    token = jwt.encode({"sub": "worker-123", "email": "worker@example.com"}, settings.supabase_jwt_secret, algorithm="HS256")

    client = TestClient(app)
    response = client.post("/api/v1/auth/verify", json={"token": token})

    assert response.status_code == 200
    body = response.json()
    assert body["user_id"] == "worker-123"
    assert body["email"] == "worker@example.com"


def test_validation_error_envelope() -> None:
    client = TestClient(app)
    response = client.post("/api/v1/earnings/analyze", json={"daily_earnings": []})

    assert response.status_code == 422
    body = response.json()
    assert body["success"] is False
    assert body["error"]["code"] == 422
    assert isinstance(body["error"]["message"], str)