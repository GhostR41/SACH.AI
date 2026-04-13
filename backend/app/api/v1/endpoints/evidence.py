from fastapi import APIRouter, Depends, UploadFile, File, HTTPException, status
from sqlalchemy.ext.asyncio import AsyncSession
import asyncio
import pytesseract
from PIL import Image
import io
from pydantic import BaseModel
from typing import Any

from app.api.deps import get_db_session
from app.core.auth import get_current_user_id
from app.core.config import settings
from app.domain.inference.service import get_inference_service
from app.db.models import EvidenceRecord

router = APIRouter()


class EvidenceResponse(BaseModel):
    """Pydantic response model — ensures JSON serialization."""
    id: int
    platform: str | None
    penalty_amount: float | None
    reason: str | None
    extracted_data: dict[str, Any] | None
    status: str

    model_config = {"from_attributes": True}


@router.post("/upload", status_code=status.HTTP_201_CREATED, response_model=EvidenceResponse)
async def upload_evidence(
    file: UploadFile = File(...),
    user_id: str = Depends(get_current_user_id),
    db: AsyncSession = Depends(get_db_session),
):
    """
    Handles Gig Worker penalty evidence upload (Image/Text).
    Performs OCR and AI entity extraction.
    """
    # Bug 18 fix: Chunked read to guard against memory exhaustion
    chunks = []
    total_size = 0
    while True:
        chunk = await file.read(1024 * 64)  # 64KB chunks
        if not chunk:
            break
        total_size += len(chunk)
        if total_size > settings.MAX_FILE_SIZE_BYTES:
            raise HTTPException(
                status_code=status.HTTP_413_REQUEST_ENTITY_TOO_LARGE,
                detail=f"File too large. Max size is {settings.MAX_FILE_SIZE_BYTES / (1024*1024):.0f}MB",
            )
        chunks.append(chunk)
    content = b"".join(chunks)

    if not content:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Uploaded file is empty.",
        )

    # 🔄 BOUNDARY: Sync OCR in a background thread
    try:
        image = Image.open(io.BytesIO(content))
        ocr_text = await asyncio.to_thread(pytesseract.image_to_string, image)
    except Exception:
        # Fallback if image opening fails (might be a text file)
        try:
            ocr_text = content.decode("utf-8")
        except Exception:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,  # Bug 9 fix
                detail="Could not process file. Ensure it is a valid image or text file.",
            )

    # 🧠 INFERENCE: Plug-and-Play AI extraction
    inference = get_inference_service(user_id)
    try:
        extracted = await inference.extract_entities(ocr_text)
    except Exception:
        raise HTTPException(
            status_code=status.HTTP_502_BAD_GATEWAY,
            detail="AI Inference engine failed to process the evidence.",
        )

    # 💾 PERSISTENCE
    new_record = EvidenceRecord(
        user_id=user_id,
        platform=extracted.get("platform"),
        penalty_amount=extracted.get("penalty_amount"),
        reason_code=extracted.get("reason"),
        raw_ocr_text=ocr_text,
        extracted_data=extracted,
        file_url=f"vault/{user_id}/{file.filename}",
    )

    db.add(new_record)
    await db.commit()
    await db.refresh(new_record)

    return EvidenceResponse(
        id=new_record.id,
        platform=new_record.platform,
        penalty_amount=new_record.penalty_amount,
        reason=new_record.reason_code,
        extracted_data=new_record.extracted_data,
        status="processed",
    )
