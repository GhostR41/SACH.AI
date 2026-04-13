import asyncio
import asyncpg
from sqlalchemy.ext.asyncio import create_async_engine

async def test_conn():
    urls = [
        # Original
        "postgresql+asyncpg://postgres.aguizczeekpacvekwwkv:XJlRKfonir3nw8Xf@aws-0-ap-northeast-1.pooler.supabase.com:6543/postgres?ssl=require",
        # No pooler prefix
        "postgresql+asyncpg://postgres:XJlRKfonir3nw8Xf@aws-0-ap-northeast-1.pooler.supabase.com:6543/postgres?ssl=require",
        # URL encode the dot in username? No, not usually needed
        # Supavisor options format
        "postgresql+asyncpg://postgres:XJlRKfonir3nw8Xf@aws-0-ap-northeast-1.pooler.supabase.com:6543/postgres?options=project%3Daguizczeekpacvekwwkv&ssl=require",
        "postgresql+asyncpg://postgres:XJlRKfonir3nw8Xf@aws-0-ap-northeast-1.pooler.supabase.com:6543/postgres?options=reference%3Daguizczeekpacvekwwkv&ssl=require",
    ]
    
    for url in urls:
        print(f"Trying: {url}")
        try:
            engine = create_async_engine(url)
            async with engine.begin() as conn:
                await conn.execute(text("SELECT 1"))
            print("SUCCESS with SQLAlchemy!")
            await engine.dispose()
        except Exception as e:
            print(f"FAILED (SQLAlchemy): {e}")

        try:
            # strip +asyncpg for native asyncpg connect
            raw_url = url.replace("+asyncpg", "").replace("ssl=require", "sslmode=require")
            conn = await asyncpg.connect(raw_url)
            print("SUCCESS with asyncpg native!")
            await conn.close()
        except Exception as e:
            print(f"FAILED (asyncpg native): {e}")

from sqlalchemy import text
if __name__ == "__main__":
    asyncio.run(test_conn())
