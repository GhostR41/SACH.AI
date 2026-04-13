from __future__ import annotations

from datetime import date, timedelta
from random import randint, random

from sqlalchemy import func, select

from app.db.base import Base
from app.db.models import CollectiveSignal
from app.db.session import async_session_factory, engine


async def initialize_demo_data() -> None:
    async with engine.begin() as connection:
        await connection.run_sync(Base.metadata.create_all)

    async with async_session_factory() as session:
        existing_count = await session.scalar(select(func.count()).select_from(CollectiveSignal))
        if existing_count is None:
            existing_count = 0

        target_count = 50
        if existing_count >= target_count:
            return

        platforms = ["SWIGGY", "ZOMATO"]
        pattern_types = ["PENALTY", "ORDER_DROP", "ACCOUNT_RESTRICTION", "PAYOUT_DELAY"]
        regions = ["Bengaluru", "Mumbai", "Hyderabad", "Chennai", "Delhi"]
        severities = ["LOW", "MEDIUM", "HIGH"]

        rows_to_add = target_count - existing_count
        for index in range(rows_to_add):
            platform = platforms[index % len(platforms)]
            pattern = pattern_types[randint(0, len(pattern_types) - 1)]
            region = regions[randint(0, len(regions) - 1)]
            severity = severities[randint(0, len(severities) - 1)]

            session.add(
                CollectiveSignal(
                    platform=platform,
                    pattern_type=pattern,
                    region=region,
                    severity=severity,
                    affected_count=randint(20, 240),
                    is_verified=random() > 0.35,
                )
            )

        await session.commit()