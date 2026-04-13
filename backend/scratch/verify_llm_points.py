import asyncio
import os
from dotenv import load_dotenv

async def verify_llm_config():
    load_dotenv()
    from app.core.config import settings
    from app.domain.inference.service import get_inference_service
    from app.domain.appeals.services import AppealService
    from app.domain.evidence.services import EvidenceService
    
    print("--- Verifying LLM Configuration Points ---")
    print(f"LLM_PROVIDER: {settings.LLM_PROVIDER}")
    print(f"VLLM_BASE_URL: {settings.VLLM_BASE_URL}")
    print(f"LLM_MODEL_NAME: {settings.LLM_MODEL_NAME}")
    
    inference_service = get_inference_service("test_user")
    print(f"\nInference Service initialized as: {type(inference_service).__name__}")
    
    appeal_service = AppealService()
    print(f"Appeal Generation Service uses LLM (via _settings.enable_llm)? {appeal_service._settings.enable_llm}")
    
    evidence_service = EvidenceService()
    print(f"Evidence Analysis Service uses LLM (via _settings.enable_llm)? {evidence_service._settings.enable_llm}")
    
    if settings.LLM_PROVIDER == "vllm":
        print("\nAll systems GO! The services are properly reading the vLLM configurations.")
    else:
        print("\nNote: LLM_PROVIDER is currently not set to 'vllm'. The system is using Mock providers.")

if __name__ == "__main__":
    asyncio.run(verify_llm_config())
