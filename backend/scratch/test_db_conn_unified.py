import asyncio
import os
from sqlalchemy.ext.asyncio import create_async_engine
from dotenv import load_dotenv

async def test_conn():
    load_dotenv()
    # Testing unified hostname on pooler port 6543
    # Username: postgres.[ref]
    url = "postgresql+asyncpg://postgres.aguizczeekpacvekwwkv:XJlRKfonir3nw8Xf@db.aguizczeekpacvekwwkv.supabase.co:6543/postgres?ssl=require"
    print(f"Testing UNIFIED Hostname on Pooler Port: {url}")
    engine = create_async_engine(url)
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
