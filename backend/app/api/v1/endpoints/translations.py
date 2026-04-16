from __future__ import annotations

import html
from functools import lru_cache

import httpx
from fastapi import APIRouter, HTTPException
from pydantic import BaseModel, Field

from app.core.config import settings

router = APIRouter()


class TranslationRequest(BaseModel):
    text: str = Field(min_length=1)
    target_language: str = Field(min_length=2)
    source_language: str | None = None


class TranslationResponse(BaseModel):
    original_text: str
    translated_text: str
    source_language: str | None = None
    target_language: str
    provider: str


@lru_cache(maxsize=512)
def _identity_translation_cache_key(text: str, target_language: str) -> str:
    return f"{target_language}:{text}"


@router.post("/", response_model=TranslationResponse)
async def translate_text(request: TranslationRequest) -> TranslationResponse:
    text = request.text.strip()
    if not text:
        raise HTTPException(status_code=400, detail="Text is required")

    if request.target_language.lower() in {"en", "en-us", "en-gb"}:
        return TranslationResponse(
            original_text=text,
            translated_text=text,
            source_language=request.source_language,
            target_language=request.target_language,
            provider="identity",
        )

    api_key = settings.GOOGLE_TRANSLATE_API_KEY.strip()
    if not api_key:
        return TranslationResponse(
            original_text=text,
            translated_text=text,
            source_language=request.source_language,
            target_language=request.target_language,
            provider="identity",
        )

    payload: dict[str, str] = {
        "q": text,
        "target": request.target_language,
        "format": "text",
        "key": api_key,
    }
    if request.source_language:
        payload["source"] = request.source_language

    async with httpx.AsyncClient(timeout=20.0) as client:
        response = await client.post(
            "https://translation.googleapis.com/language/translate/v2",
            data=payload,
        )

    if response.status_code >= 400:
        raise HTTPException(status_code=502, detail="Translation service unavailable")

    data = response.json().get("data", {})
    translations = data.get("translations", [])
    translated_text = text
    detected_source = request.source_language

    if translations:
        translated_entry = translations[0]
        translated_text = html.unescape(translated_entry.get("translatedText", text))
        detected_source = translated_entry.get("detectedSourceLanguage", detected_source)

    return TranslationResponse(
        original_text=text,
        translated_text=translated_text,
        source_language=detected_source,
        target_language=request.target_language,
        provider="google",
    )