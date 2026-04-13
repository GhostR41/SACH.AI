from typing import AsyncGenerator
from sqlalchemy.ext.asyncio import AsyncSession
from app.db.base import AsyncSessionLocal
import logging

logger = logging.getLogger(__name__)

async def get_db_session() -> AsyncGenerator[AsyncSession, None]:
    """
    Dependency generator for injecting database sessions.
    
    Using try...finally guarantees that even if a route errors out unexpectedly,
    the session is securely closed and returned to the Supavisor pool,
    preventing creeping connection leaks.
    """
    session = AsyncSessionLocal()
    try:
        yield session
    except Exception as e:
        logger.error(f"Database session error: {e}")
        await session.rollback()
        raise
    finally:
        await session.close()
