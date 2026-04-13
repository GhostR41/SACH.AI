import asyncio
import asyncpg

async def run():
    try:
        # Test direct IPv4 if db.ref works for this project version
        conn = await asyncpg.connect(
            "postgresql://postgres:XJlRKfonir3nw8Xf@db.aguizczeekpacvekwwkv.supabase.co:5432/postgres?sslmode=require"
        )
        print("Direct IPv4 connect success!")
        await conn.close()
    except Exception as e:
        print(f"Direct IPv4 connect error: {e}")

asyncio.run(run())
