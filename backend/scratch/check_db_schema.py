import asyncio
from sqlalchemy import text
from app.db.session import AsyncSessionLocal

async def check_schema():
    session = AsyncSessionLocal()
    try:
        # Check collective_signals
        print("Checking 'collective_signals' table schema...")
        res = await session.execute(text("SELECT column_name, data_type FROM information_schema.columns WHERE table_name = 'collective_signals'"))
        columns = res.fetchall()
        if not columns:
            print("Table 'collective_signals' not found!")
        for col in columns:
            print(f" - {col[0]} ({col[1]})")
            
        # Check users
        print("\nChecking 'users' table schema...")
        res = await session.execute(text("SELECT column_name, data_type FROM information_schema.columns WHERE table_name = 'users'"))
        columns = res.fetchall()
        for col in columns:
            print(f" - {col[0]} ({col[1]})")
            
    except Exception as e:
        print(f"Error: {e}")
    finally:
        await session.close()

if __name__ == "__main__":
    asyncio.run(check_schema())
