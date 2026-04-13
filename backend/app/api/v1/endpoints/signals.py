from fastapi import APIRouter, Depends, status, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from pydantic import BaseModel
from typing import Optional
from datetime import datetime

from app.api.deps import get_db_session
from app.db.models import CollectiveSignal

router = APIRouter()


# --- Pydantic Response Model (Bug 17 fix) ---

class CollectiveSignalResponse(BaseModel):
    id: int
    platform: str | None
    region: str | None
    pattern_type: str | None
    severity: str | None
    affected_count: int | None
    is_verified: bool | None
    last_detected_at: datetime | None

    model_config = {"from_attributes": True}


@router.get("/", status_code=status.HTTP_200_OK, response_model=list[CollectiveSignalResponse])
async def get_collective_signals(
    platform: Optional[str] = Query(None),
    region: Optional[str] = Query(None),
    db: AsyncSession = Depends(get_db_session),
):
    """
    Returns platform-wide patterns of algorithmic injustice.
    Supports filtering by platform and region.
    """
    query = select(CollectiveSignal)

    if platform:
        query = query.where(CollectiveSignal.platform == platform)
    if region:
        query = query.where(CollectiveSignal.region == region)

    query = query.order_by(CollectiveSignal.last_detected_at.desc())

    result = await db.execute(query)
    signals = result.scalars().all()

    return signals
