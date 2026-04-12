from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

# TODO: Import routers once they are implemented

app = FastAPI(
    title="SACH - Systematic Algorithmic Clarity Hub API",
    description="Backend API for SACH Android Application",
    version="1.0.0",
)

# CORS middleware for potential web dashboard or swagger access
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/health")
async def root():
    return {"status": "ok", "message": "SACH Backend is running securely on Supabase & AMD MI300X"}

# app.include_router(api_router, prefix="/api/v1")
