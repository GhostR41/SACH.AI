"""
Compatibility re-export — the canonical engine and session factory live in db.base.

This file exists so that init_demo.py and alembic/env.py can do:
    from app.db.session import async_session_factory, engine
without duplicating engine creation.
"""
from app.db.base import engine, AsyncSessionLocal as async_session_factory, AsyncSessionLocal

__all__ = ["engine", "async_session_factory", "AsyncSessionLocal"]
