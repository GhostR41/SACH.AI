import asyncio
import os
from sqlalchemy.ext.asyncio import create_async_engine
from dotenv import load_dotenv

async def test_conn():
    load_dotenv()
    # Variation 1: Session mode port 5432 on pooler
    url1 = "postgresql+asyncpg://postgres.aguizczeekpacvekwwkv:XJlRKfonir3nw8Xf@aws-0-ap-northeast-1.pooler.supabase.com:5432/postgres"
    print(f"Testing URL 1 (Pooler 5432): {url1}")
    
    # Variation 2: Try without the aws-0- prefix (some regions used to be just region.pooler)
    url2 = "postgresql+asyncpg://postgres.aguizczeekpacvekwwkv:XJlRKfonir3nw8Xf@ap-northeast-1.pooler.supabase.com:6543/postgres"
    print(f"Testing URL 2 (No aws-0- prefix): {url2}")

    for url in [url1, url2]:
        engine = create_async_engine(url)
        try:
            async with engine.connect() as conn:
                result = await conn.execute("SELECT 1")
                print(f"Success for {url}! Result: {result.fetchone()}")
                return
        except Exception as e:
            print(f"Failure for {url}: {e}")
        finally:
            await engine.dispose()

if __name__ == "__main__":
    asyncio.run(test_conn())
