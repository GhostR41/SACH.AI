import asyncio
from app.api.deps import AsyncSessionLocal
from sqlalchemy import text

async def test():
    async with AsyncSessionLocal() as session:
        result = await session.execute(text("SELECT * FROM collective_signals LIMIT 1;"))
        print(result.all())

asyncio.run(test())
