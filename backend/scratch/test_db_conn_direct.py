import asyncio
import os
from sqlalchemy.ext.asyncio import create_async_engine
from dotenv import load_dotenv

async def test_conn():
    load_dotenv()
    # Direct connection URL (usually port 5432)
    # the pooler (6543) might be the problem if "Tenant not found" persists
    direct_url = "postgresql+asyncpg://postgres:XJlRKfonir3nw8Xf@db.aguizczeekpacvekwwkv.supabase.co:5432/postgres"
    print(f"Testing DIRECT connection to: {direct_url}")
    engine = create_async_engine(direct_url)
    try:
        async with engine.connect() as conn:
            result = await conn.execute("SELECT 1")
            print(f"Success! Result: {result.fetchone()}")
    except Exception as e:
        print(f"Failure: {e}")
    finally:
        await engine.dispose()

if __name__ == "__main__":
    asyncio.run(test_conn())
