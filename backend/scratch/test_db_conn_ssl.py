import asyncio
import os
from sqlalchemy.ext.asyncio import create_async_engine
from dotenv import load_dotenv

async def test_conn():
    load_dotenv()
    # Corrected URL with SSL requirement
    db_url = os.getenv("DATABASE_URL") + "?ssl=require"
    print(f"Testing connection with SSL: {db_url}")
    engine = create_async_engine(db_url)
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
