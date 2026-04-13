from abc import ABC, abstractmethod
from typing import Dict, Any
import json
import logging
from openai import AsyncOpenAI
from app.core.config import settings
from app.domain.inference.prompts import (
    EXTRACTION_SYSTEM_PROMPT,
    ANALYSIS_SYSTEM_PROMPT,
    APPEAL_SYSTEM_PROMPT,
)

logger = logging.getLogger(__name__)


class InferenceService(ABC):
    """
    Abstract base class for legal reasoning inference.
    Supports a 3-step pipeline: Extract -> Analyze -> Generate.
    """
    def __init__(self, user_id: str):
        self.user_id = user_id

    @abstractmethod
    async def extract_entities(self, text: str) -> Dict[str, Any]:
        pass

    @abstractmethod
    async def analyze_case(self, evidence_data: Dict[str, Any]) -> Dict[str, Any]:
        pass

    @abstractmethod
    async def generate_appeal(self, analysis_data: Dict[str, Any], language: str = "English") -> str:
        pass


# Bug 19 fix: Singleton AsyncOpenAI client — shared across all requests
# to prevent connection pool exhaustion.
_shared_openai_client: AsyncOpenAI | None = None


def _get_openai_client() -> AsyncOpenAI:
    global _shared_openai_client
    if _shared_openai_client is None:
        _shared_openai_client = AsyncOpenAI(
            base_url=settings.VLLM_BASE_URL,
            api_key=settings.VLLM_API_KEY if settings.VLLM_API_KEY else "not-needed",
        )
    return _shared_openai_client


class VLLMInferenceService(InferenceService):
    """
    Inference implementation using vLLM on AMD Instinct™ hardware.
    Utilizes the OpenAI-compatible SDK.
    """
    def __init__(self, user_id: str):
        super().__init__(user_id)
        self.client = _get_openai_client()  # Bug 19: reuse singleton

    async def _call_llm(self, system_prompt: str, user_content: str) -> str:
        try:
            response = await self.client.chat.completions.create(
                model=settings.LLM_MODEL_NAME,
                messages=[
                    {"role": "system", "content": system_prompt},
                    {"role": "user", "content": user_content},
                ],
                timeout=60.0,
            )
            return response.choices[0].message.content
        except Exception as e:
            logger.error(f"vLLM Inference Error: {e}")
            raise

    async def extract_entities(self, text: str) -> Dict[str, Any]:
        raw_json = await self._call_llm(EXTRACTION_SYSTEM_PROMPT, text)
        # Bug 20 fix: handle malformed LLM output
        return _safe_json_parse(raw_json, fallback={
            "platform": "Unknown",
            "penalty_amount": None,
            "reason": "Could not parse LLM output",
            "severity": "medium",
        })

    async def analyze_case(self, evidence_data: Dict[str, Any]) -> Dict[str, Any]:
        raw_json = await self._call_llm(ANALYSIS_SYSTEM_PROMPT, json.dumps(evidence_data))
        return _safe_json_parse(raw_json, fallback={
            "explanation": "Analysis failed — LLM returned unparseable output.",
            "legal_citations": [],
            "recommendation": "Please retry or contact support.",
        })

    async def generate_appeal(self, analysis_data: Dict[str, Any], language: str = "English") -> str:
        system_prompt = APPEAL_SYSTEM_PROMPT.format(language=language)
        return await self._call_llm(system_prompt, json.dumps(analysis_data))


class MockInferenceService(InferenceService):
    """
    Stable, deterministic provider for Demo Day or development without AMD hardware.
    """
    async def extract_entities(self, text: str) -> Dict[str, Any]:
        return {
            "platform": "Zomato",
            "penalty_amount": 1500,
            "occurrence_date": "2024-04-10",
            "reason": "Sudden account deactivation without notice",
            "severity": "high",
        }

    async def analyze_case(self, evidence_data: Dict[str, Any]) -> Dict[str, Any]:
        return {
            "explanation": "Platform violated Section 12 of DPDPA 2023 by failing to provide transparency in automated deactivation logic.",
            "legal_citations": ["DPDPA 2023 s.12", "Karnataka Gig Workers Bill 2024"],
            "recommendation": "File formal grievance and demand log access.",
        }

    async def generate_appeal(self, analysis_data: Dict[str, Any], language: str = "English") -> str:
        if language.lower() == "hindi":
            return "नमस्ते, मैं झोमॅटो कडून पारदर्शकतेची मागणी करत आहे..."
        return "Dear Legal Department, I am writing to demand algorithmic clarity..."


def _safe_json_parse(raw: str, fallback: Dict[str, Any]) -> Dict[str, Any]:
    """Bug 20 fix: Gracefully handle malformed JSON from LLM output."""
    if not raw:
        logger.warning("LLM returned empty content — using fallback.")
        return fallback
    try:
        return json.loads(raw)
    except json.JSONDecodeError:
        logger.warning(f"LLM returned non-JSON content: {raw[:200]}... — using fallback.")
        return fallback


def get_inference_service(user_id: str) -> InferenceService:
    """
    Factory function to inject the correct provider based on env.
    Acts as the 'Plug-and-Play' switch.
    """
    if settings.LLM_PROVIDER == "vllm":
        return VLLMInferenceService(user_id)
    return MockInferenceService(user_id)
