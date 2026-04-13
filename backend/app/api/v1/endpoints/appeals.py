from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from pydantic import BaseModel
from typing import Any
from datetime import datetime

from app.api.deps import get_db_session
from app.core.auth import get_current_user_id
from app.domain.inference.service import get_inference_service
from app.db.models import EvidenceRecord, AppealCase

router = APIRouter()


# --- Pydantic Response Models (Bug 15 fix) ---

class AppealCaseResponse(BaseModel):
    id: int
    status: str | None
    appeal_letter: str | None
    evidence_platform: str | None = None
    language: str | None
    message: str = ""

    model_config = {"from_attributes": True}


class AppealListItem(BaseModel):
    id: int
    evidence_id: int | None
    status: str | None
    language: str | None
    created_at: datetime | None

    model_config = {"from_attributes": True}


@router.post("/generate", status_code=status.HTTP_201_CREATED, response_model=AppealCaseResponse)
async def generate_appeal_letter(
    evidence_id: int,
    language: str = "English",
    user_id: str = Depends(get_current_user_id),
    db: AsyncSession = Depends(get_db_session),
):
    """
    Triggers the AI Legal Reasoning loop:
    1. Fetches extracted evidence.
    2. Performs case analysis (Legal citations).
    3. Generates the formal grievance letter.
    """
    # 1. Fetch the Evidence Record
    result = await db.execute(
        select(EvidenceRecord).where(
            EvidenceRecord.id == evidence_id,
            EvidenceRecord.user_id == user_id,
        )
    )
    evidence = result.scalars().first()

    if not evidence:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Evidence record not found or access denied.",
        )

    # 🧠 INFERENCE: The Reasoning Join-point
    inference = get_inference_service(user_id)

    try:
        # Step 1: Legal Analysis (Violations check)
        analysis = await inference.analyze_case(evidence.extracted_data)

        # Step 2: Letter Generation
        appeal_text = await inference.generate_appeal(analysis, language=language)
    except Exception:
        raise HTTPException(
            status_code=status.HTTP_502_BAD_GATEWAY,
            detail="AI reasoning engine failed to generate the appeal.",
        )

    # 💾 PERSISTENCE: Create the Appeal Case
    new_case = AppealCase(
        user_id=user_id,
        evidence_id=evidence_id,
        status="generated",
        appeal_letter=appeal_text,
        language=language,
    )

    db.add(new_case)
    await db.commit()
    await db.refresh(new_case)

    return AppealCaseResponse(
        id=new_case.id,
        status=new_case.status,
        appeal_letter=new_case.appeal_letter,
        evidence_platform=evidence.platform,
        language=new_case.language,
        message="Appeal letter generated successfully.",
    )


@router.get("/", status_code=status.HTTP_200_OK, response_model=list[AppealListItem])
async def list_cases(
    user_id: str = Depends(get_current_user_id),
    db: AsyncSession = Depends(get_db_session),
):
    """Returns the history of generated appeals for the current worker."""
    result = await db.execute(
        select(AppealCase)
        .where(AppealCase.user_id == user_id)
        .order_by(AppealCase.created_at.desc())
    )
    return result.scalars().all()
