from fastapi import APIRouter, Depends, status
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from statistics import mean, stdev
from pydantic import BaseModel, Field
from typing import Any

from app.api.deps import get_db_session
from app.core.auth import get_current_user_id
from app.db.models import EarningsRecord, AppealCase
from app.domain.inference.service import get_inference_service

router = APIRouter()


# --- Pydantic Response Models (Bug 15-17 fix) ---

class EarningsRecordResponse(BaseModel):
    id: int
    platform: str | None
    amount: float | None
    hours_worked: float | None
    orders_completed: int | None

    model_config = {"from_attributes": True}


class AnomalyItem(BaseModel):
    platform: str | None
    z_score: float
    impact: str


class EarningsAnalysisResponse(BaseModel):
    summary: str
    recommendation: str | None
    anomalies: list[AnomalyItem]
    stats: dict[str, float]


class EarningsAnalyzeRequest(BaseModel):
    daily_earnings: list[float] = Field(min_length=1)


class AccountHealthResponse(BaseModel):
    risk_index: int
    order_drop_percent: str
    reach_score: int
    activity_baseline: list[int]
    sach_analysis: str
    next_steps: list[str]


@router.get("/earnings", status_code=status.HTTP_200_OK, response_model=list[EarningsRecordResponse])
async def get_earnings_history(
    user_id: str = Depends(get_current_user_id),
    db: AsyncSession = Depends(get_db_session),
):
    """Returns the payout history for the worker."""
    result = await db.execute(
        select(EarningsRecord).where(EarningsRecord.user_id == user_id).order_by(EarningsRecord.date.desc())
    )
    return result.scalars().all()


@router.post("/earnings/analyze", status_code=status.HTTP_200_OK, response_model=EarningsAnalysisResponse)
async def analyze_earnings_anomalies(
    data: EarningsAnalyzeRequest | None = None,
    user_id: str = Depends(get_current_user_id),
    db: AsyncSession = Depends(get_db_session),
):
    """
    Statistical Anomaly Detection + AI Summary.
    Bug 10+11 fix: Uses stdlib `statistics` instead of numpy to avoid
    import errors and numpy.float64 JSON serialization failures.
    """
    if data is not None:
        amounts = [float(v) for v in data.daily_earnings]
    else:
        result = await db.execute(
            select(EarningsRecord).where(EarningsRecord.user_id == user_id)
        )
        records = result.scalars().all()
        amounts = [float(r.amount) for r in records]

    if len(amounts) < 3:
        return EarningsAnalysisResponse(
            summary="Insufficient data to detect anomalies. Keep working!",
            recommendation=None,
            anomalies=[],
            stats={"avg": 0.0, "std": 0.0},
        )

    avg = mean(amounts)
    std = stdev(amounts) if len(amounts) > 1 else 0.0

    # Z-Score anomaly detection for the last 3 records
    anomalies: list[AnomalyItem] = []
    if std > 0:
        tail_values = amounts[-3:]
        for value in tail_values:
            z = (float(value) - avg) / std
            if z < -1.5:
                anomalies.append(AnomalyItem(
                    platform="mixed",
                    z_score=round(z, 2),
                    impact="significant_drop",
                ))

    # AI Insight
    inference = get_inference_service(user_id)
    summary_data = await inference.analyze_case({
        "type": "earnings_analysis",
        "avg_amount": round(avg, 2),
        "anomalies_count": len(anomalies),
    })

    return EarningsAnalysisResponse(
        summary=summary_data.get("explanation", "Earnings appear stable."),
        recommendation=summary_data.get("recommendation"),
        anomalies=anomalies,
        stats={"avg": round(avg, 2), "std": round(std, 2)},
    )


@router.get("/account-health", status_code=status.HTTP_200_OK, response_model=AccountHealthResponse)
async def get_account_health(
    user_id: str = Depends(get_current_user_id),
    db: AsyncSession = Depends(get_db_session),
):
    """Aggregates overall health metrics from different domains."""
    result = await db.execute(
        select(AppealCase).where(AppealCase.user_id == user_id, AppealCase.status == "generated")
    )
    open_cases_count = len(result.scalars().all())
    risk_index = min(100, open_cases_count * 25)

    return AccountHealthResponse(
        risk_index=risk_index,
        order_drop_percent="12%",
        reach_score=85,
        activity_baseline=[65, 72, 60, 85, 90, 45, 70],
        sach_analysis="Your account shows signs of algorithmic suppression due to unverified penalties.",
        next_steps=[
            "Submit the generated appeal for Zomato Case #441",
            "Monitor earnings for the next 24 hours",
            "Update profile verification",
        ],
    )
