import asyncio
import asyncpg
import os

async def run():
    try:
        conn = await asyncpg.connect(
            user='postgres.aguizczeekpacvekwwkv',
            password='XJlRKfonir3nw8Xf',
            database='postgres',
            host='aws-0-ap-northeast-1.pooler.supabase.com',
            port=6543,
            ssl='require'
        )
        print("Raw asyncpg connect success!")
        await conn.close()
    except Exception as e:
        print(f"Raw asyncpg connect error: {e}")

asyncio.run(run())
