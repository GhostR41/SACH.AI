import asyncio
import asyncpg

async def test_conn():
    urls = [
        # Original
        "postgresql://postgres.aguizczeekpacvekwwkv:XJlRKfonir3nw8Xf@aws-0-ap-northeast-1.pooler.supabase.com:6543/postgres?sslmode=require",
        # New supabase transaction pooler format
        "postgresql://postgres.aguizczeekpacvekwwkv:XJlRKfonir3nw8Xf@db.aguizczeekpacvekwwkv.supabase.co:6543/postgres?sslmode=require",
        # Direct
        "postgresql://postgres:XJlRKfonir3nw8Xf@db.aguizczeekpacvekwwkv.supabase.co:5432/postgres?sslmode=require"
    ]
    
    for url in urls:
        print(f"Trying: {url}")
        try:
            conn = await asyncpg.connect(url)
            print("SUCCESS!")
            await conn.close()
        except Exception as e:
            print(f"FAILED: {e}")

if __name__ == "__main__":
    asyncio.run(test_conn())
