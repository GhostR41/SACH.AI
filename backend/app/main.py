from fastapi import FastAPI
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from starlette.exceptions import HTTPException as StarletteHTTPException

from app.core.config import settings
from app.core.errors import (
    starlette_http_exception_handler,
    request_validation_exception_handler,
    unhandled_exception_handler,
)

app = FastAPI(
    title=settings.PROJECT_NAME,
    description="Backend API for SACH Android Application",
    version="1.0.0",
)

# STRICT GUARDRAIL: Replace wildcard "*" with explicit CORS boundaries
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.CORS_ORIGINS,
    allow_credentials=True,
    allow_methods=["GET", "POST", "PUT", "DELETE", "OPTIONS"],
    allow_headers=["Authorization", "Content-Type"],
)

# Bug 13 fix: Register the custom error handlers so all errors return
# the consistent {success: false, error: {...}} format the Android client expects.
app.add_exception_handler(StarletteHTTPException, starlette_http_exception_handler)
app.add_exception_handler(RequestValidationError, request_validation_exception_handler)
app.add_exception_handler(Exception, unhandled_exception_handler)


@app.get("/health")
async def root():
    return {
        "status": "ok",
        "message": f"{settings.PROJECT_NAME} is running securely. Environment: {settings.ENVIRONMENT}",
    }


# --- Domain Routers ---
from app.api.v1.endpoints import evidence, appeals, demo, analytics, signals, auth  # noqa: E402

app.include_router(auth.router, prefix=f"{settings.API_V1_STR}/auth", tags=["Auth"])
app.include_router(evidence.router, prefix=f"{settings.API_V1_STR}/evidence", tags=["Evidence"])
app.include_router(appeals.router, prefix=f"{settings.API_V1_STR}/appeals", tags=["Appeals"])
app.include_router(demo.router, prefix=f"{settings.API_V1_STR}/demo", tags=["Demo"])
app.include_router(analytics.router, prefix=f"{settings.API_V1_STR}", tags=["Analytics"])
app.include_router(signals.router, prefix=f"{settings.API_V1_STR}/collective-signals", tags=["Signals"])
