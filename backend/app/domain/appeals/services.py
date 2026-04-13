from __future__ import annotations

import json

from fastapi import HTTPException, status
from openai import AsyncOpenAI
from pydantic import ValidationError

from app.core.config import Settings
from app.domain.appeals.prompts import build_appeal_system_prompt, build_appeal_user_prompt
from app.domain.appeals.schemas import AppealGenerationResponse


class AppealService:
    def __init__(self, settings: Settings) -> None:
        self._settings = settings

    async def generate_appeal(
        self,
        platform: str,
        issue_detected: str,
        evidence_summary: str,
        target_language: str,
    ) -> AppealGenerationResponse:
        if not self._settings.enable_llm or not self._settings.vllm_base_url:
            return self._fallback_appeal(platform, issue_detected, evidence_summary, target_language)

        client = AsyncOpenAI(
            base_url=self._settings.vllm_base_url,
            api_key=self._settings.vllm_api_key,
            timeout=self._settings.llm_timeout_seconds,
        )

        try:
            completion = await client.chat.completions.create(
                model=self._settings.llm_model_name,
                messages=[
                    {"role": "system", "content": build_appeal_system_prompt(target_language)},
                    {
                        "role": "user",
                        "content": build_appeal_user_prompt(platform, issue_detected, evidence_summary),
                    },
                ],
                temperature=0.1,
                response_format={"type": "json_object"},
            )
            content = completion.choices[0].message.content or "{}"
            payload = json.loads(content)
            return AppealGenerationResponse.model_validate(payload)
        except json.JSONDecodeError as exc:
            raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR, detail="Invalid JSON from appeal model") from exc
        except ValidationError as exc:
            raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR, detail="Appeal model response validation failed") from exc
        except Exception as exc:
            raise HTTPException(status_code=status.HTTP_503_SERVICE_UNAVAILABLE, detail="AMD Cloud is busy. Please retry.") from exc

    def _fallback_appeal(
        self,
        platform: str,
        issue_detected: str,
        evidence_summary: str,
        target_language: str,
    ) -> AppealGenerationResponse:
        rights = [
            "Right to a meaningful explanation of automated adverse action",
            "Right to review evidence and request correction of inaccurate processing",
            "Right to fair and transparent handling of personal data and decisions",
        ]
        letter = (
            f"Dear {platform} Support,\n\n"
            f"I am requesting a formal review of the action related to: {issue_detected}.\n"
            f"Evidence summary: {evidence_summary}.\n\n"
            f"Please provide the basis for the decision and restore access if the action was taken in error.\n\n"
            f"Sincerely,\nSACH AI ({target_language})"
        )
        return AppealGenerationResponse(legal_rights_cited=rights, draft_letter=letter)
