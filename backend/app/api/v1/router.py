from fastapi import APIRouter

from app.api.v1.endpoints.analytics import router as analytics_router
from app.api.v1.endpoints.appeals import router as appeals_router
from app.api.v1.endpoints.auth import router as auth_router
from app.api.v1.endpoints.demo import router as demo_router
from app.api.v1.endpoints.evidence import router as evidence_router
from app.api.v1.endpoints.signals import router as signals_router

api_router = APIRouter(prefix="/api/v1")
api_router.include_router(auth_router)
api_router.include_router(evidence_router)
api_router.include_router(appeals_router)
api_router.include_router(analytics_router)
api_router.include_router(signals_router)
api_router.include_router(demo_router)
