from __future__ import annotations

import jwt
from fastapi.testclient import TestClient
from unittest.mock import AsyncMock, patch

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


def test_translate_identity_when_key_missing() -> None:
    client = TestClient(app)
    settings = get_settings()
    original_key = settings.GOOGLE_TRANSLATE_API_KEY
    settings.GOOGLE_TRANSLATE_API_KEY = ""
    try:
        response = client.post(
            "/api/v1/translate/",
            json={
                "text": "Hello from SACH",
                "target_language": "hi",
            },
        )
    finally:
        settings.GOOGLE_TRANSLATE_API_KEY = original_key

    assert response.status_code == 200
    body = response.json()
    assert body["provider"] == "identity"
    assert body["translated_text"] == "Hello from SACH"


def test_translate_google_provider_with_mocked_upstream() -> None:
    class MockGoogleResponse:
        status_code = 200

        @staticmethod
        def json() -> dict:
            return {
                "data": {
                    "translations": [
                        {
                            "translatedText": "SACH ki taraf se namaskar",
                            "detectedSourceLanguage": "en",
                        }
                    ]
                }
            }

    client = TestClient(app)
    settings = get_settings()
    original_key = settings.GOOGLE_TRANSLATE_API_KEY
    settings.GOOGLE_TRANSLATE_API_KEY = "unit-test-key"

    try:
        with patch("app.api.v1.endpoints.translations.httpx.AsyncClient.post", new=AsyncMock(return_value=MockGoogleResponse())):
            response = client.post(
                "/api/v1/translate/",
                json={
                    "text": "Hello from SACH",
                    "target_language": "hi",
                },
            )
    finally:
        settings.GOOGLE_TRANSLATE_API_KEY = original_key

    assert response.status_code == 200
    body = response.json()
    assert body["provider"] == "google"
    assert body["translated_text"] == "SACH ki taraf se namaskar"
    assert body["source_language"] == "en"


def test_evidence_upload_text_contract() -> None:
    client = TestClient(app)
    response = client.post(
        "/api/v1/evidence/upload",
        files={"file": ("note.txt", b"Swiggy payout penalty 250 rupees", "text/plain")},
    )

    assert response.status_code == 201
    body = response.json()
    assert {"id", "status"}.issubset(body.keys())
    assert body["status"] == "processed"