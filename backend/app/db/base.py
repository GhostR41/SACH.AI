from sqlalchemy.ext.asyncio import create_async_engine, async_sessionmaker, AsyncSession
from sqlalchemy.pool import NullPool
from sqlalchemy.orm import declarative_base
from app.core.config import settings

# Modify the DATABASE_URL to use the asyncpg driver if needed
_raw_url = settings.DATABASE_URL
if _raw_url and not _raw_url.startswith("postgresql+asyncpg"):
    _raw_url = _raw_url.replace("postgresql://", "postgresql+asyncpg://")

# 🚨 STRICT GUARDRAIL: Supavisor Transaction Mode compatibility
# 1. poolclass=NullPool prevents SQLAlchemy from pooling, routing everything directly to Supavisor.
# 2. prepared_statement_cache_size=0 ensures asyncpg doesn't try to use prepared statements
#    across transaction pools, which throws "Prepared statement does not exist".
engine = create_async_engine(
    _raw_url,
    poolclass=NullPool,
    echo=settings.ENVIRONMENT == "development",
    connect_args={
        "statement_cache_size": 0,
        "prepared_statement_cache_size": 0,
    },
)

AsyncSessionLocal = async_sessionmaker(
    bind=engine,
    class_=AsyncSession,
    expire_on_commit=False,
    autoflush=False,
)

# Also export as async_session_factory for init_demo.py compatibility
async_session_factory = AsyncSessionLocal

Base = declarative_base()
