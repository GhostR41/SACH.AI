from __future__ import annotations

import asyncio
import json
from io import BytesIO

from fastapi import HTTPException, UploadFile, status
from openai import AsyncOpenAI
from PIL import Image
from pydantic import ValidationError
import pytesseract

from app.core.config import Settings
from app.domain.evidence.schemas import EvidenceExtractionResponse


class EvidenceService:
    def __init__(self, settings: Settings) -> None:
        self._settings = settings

    async def read_upload_text(self, file: UploadFile) -> str:
        file_bytes = await file.read()
        if not file_bytes:
            raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Uploaded file is empty")
        return await asyncio.to_thread(self._ocr_bytes, file_bytes)

    def _ocr_bytes(self, file_bytes: bytes) -> str:
        with Image.open(BytesIO(file_bytes)) as image:
            return pytesseract.image_to_string(image, lang=self._settings.ocr_languages).strip()

    async def extract_evidence(self, raw_text: str) -> EvidenceExtractionResponse:
        if not raw_text.strip():
            raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Evidence text is empty")

        if not self._settings.enable_llm or not self._settings.vllm_base_url:
            return self._heuristic_extract(raw_text)

        client = AsyncOpenAI(
            base_url=self._settings.vllm_base_url,
            api_key=self._settings.vllm_api_key,
            timeout=self._settings.llm_timeout_seconds,
        )

        try:
            completion = await client.chat.completions.create(
                model=self._settings.llm_model_name,
                messages=[
                    {"role": "system", "content": self._system_prompt()},
                    {"role": "user", "content": self._build_prompt(raw_text)},
                ],
                temperature=0.1,
                response_format={"type": "json_object"},
            )
            content = completion.choices[0].message.content or "{}"
            payload = json.loads(content)
            return EvidenceExtractionResponse.model_validate(payload)
        except json.JSONDecodeError as exc:
            raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR, detail="Invalid JSON from evidence model") from exc
        except ValidationError as exc:
            raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR, detail="Evidence model response validation failed") from exc
        except Exception as exc:
            raise HTTPException(status_code=status.HTTP_503_SERVICE_UNAVAILABLE, detail="AMD Cloud is busy. Please retry.") from exc

    def _system_prompt(self) -> str:
        return (
            "You extract structured evidence from gig worker notifications and screenshots. "
            "Return fields: platform, issue_detected, evidence_strength. "
            "Return ONLY a valid JSON object. Do not include markdown formatting, preambles, or explanations."
        )

    def _build_prompt(self, raw_text: str) -> str:
        return f"Extract the platform, issue detected, and evidence strength from the text below:\n\n{raw_text}"

    def _heuristic_extract(self, raw_text: str) -> EvidenceExtractionResponse:
        lowered = raw_text.lower()
        platform = "Other"
        if "swiggy" in lowered:
            platform = "Swiggy"
        elif "zomato" in lowered:
            platform = "Zomato"
        elif "uber" in lowered:
            platform = "Uber"
        elif "ola" in lowered:
            platform = "Ola"
        elif "blinkit" in lowered:
            platform = "Blinkit"
        elif "zepto" in lowered:
            platform = "Zepto"

        issue_detected = "Penalty or account restriction"
        if any(keyword in lowered for keyword in ["low acceptance", "acceptance rate"]):
            issue_detected = "Acceptance-rate related restriction"
        elif any(keyword in lowered for keyword in ["payment", "payout"]):
            issue_detected = "Payout issue"
        elif any(keyword in lowered for keyword in ["order drop", "trip drop", "shadowban"]):
            issue_detected = "Possible shadowban or order suppression"

        strength = "medium"
        if any(keyword in lowered for keyword in ["screenshot", "notice", "fine", "warning"]):
            strength = "high"

        return EvidenceExtractionResponse(
            platform=platform,
            issue_detected=issue_detected,
            evidence_strength=strength,
        )
