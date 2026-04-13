from fastapi import APIRouter, Depends, status
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import delete
from app.api.deps import get_db_session
from app.db.models import User, EvidenceRecord, AppealCase, CollectiveSignal, EarningsRecord
from datetime import datetime, timedelta

router = APIRouter()


@router.get("/seed", status_code=status.HTTP_200_OK)
async def seed_demo_data(db: AsyncSession = Depends(get_db_session)):
    """
    HACKATHON EMERGENCY BUTTON:
    Wipes existing data and populates a perfect demo state for presentation.

    Bug 12 fix: Correct FK deletion order — children first, parents last.
    EarningsRecord cleanup added (was completely missing before).
    """
    # 1. Clean Slate — respect FK ordering (children → parents)
    await db.execute(delete(AppealCase))
    await db.execute(delete(EarningsRecord))
    await db.execute(delete(EvidenceRecord))
    await db.execute(delete(CollectiveSignal))
    await db.execute(delete(User))

    # 2. Create Demo User
    demo_user = User(
        id="demo-worker-123",
        email="worker@sach.ai",
        full_name="Rajesh Kumar",
        platform_ids={"zomato": "Z-7788", "swiggy": "S-9922"},
    )
    db.add(demo_user)

    # 3. Create Collective Signals (Platform-wide patterns)
    signals = [
        CollectiveSignal(
            platform="Zomato",
            region="Bangalore South",
            pattern_type="mass_deactivation",
            severity="high",
            affected_count=42,
            is_verified=True,
        ),
        CollectiveSignal(
            platform="Uber",
            region="Indiranagar",
            pattern_type="earning_drop",
            severity="medium",
            affected_count=128,
            is_verified=True,
        ),
    ]
    db.add_all(signals)

    # 4. Create Mock Evidence (A processed case)
    mock_evidence = EvidenceRecord(
        user_id="demo-worker-123",
        platform="Zomato",
        penalty_amount=2500.0,
        reason_code="customer_complaint_unverified",
        raw_ocr_text="Penalty of 2500 Rs applied due to alleged non-delivery...",
        extracted_data={
            "platform": "Zomato",
            "penalty_amount": 2500,
            "reason": "Unverified complaint",
            "severity": "high",
        },
        file_url="vault/demo/screenshot.png",
    )
    db.add(mock_evidence)
    await db.flush()  # Ensure we get ID for the case

    # 5. Create Mock Appeal Case
    mock_appeal = AppealCase(
        user_id="demo-worker-123",
        evidence_id=mock_evidence.id,
        status="generated",
        appeal_letter="Sub: Grievance regarding illegal penalty of Rs. 2500.\nDear Legal Team,\nUnder DPDPA 2023, I demand a full explanation of the algorithmic decision...",
        language="English",
    )
    db.add(mock_appeal)

    # 6. Create Demo Earnings (7 days for analytics)
    today = datetime.utcnow().date()
    for i in range(7):
        db.add(EarningsRecord(
            user_id="demo-worker-123",
            platform="Zomato",
            amount=550.0 + (i * 30),
            hours_worked=8.0 + (i * 0.5),
            orders_completed=12 + i,
            date=today - timedelta(days=6 - i),
        ))

    await db.commit()

    return {
        "status": "success",
        "message": "Demo environment seeded with realistic data.",
        "user_id": demo_user.id,
        "active_signals": len(signals),
    }
