import asyncio
import os
from sqlalchemy.ext.asyncio import create_async_engine
from dotenv import load_dotenv

async def test_conn():
    load_dotenv()
    url = os.environ.get("DATABASE_URL")
    if url and not url.startswith("postgresql+asyncpg"):
        url = url.replace("postgresql://", "postgresql+asyncpg://")
    print(f"Testing URL: {url}")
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
