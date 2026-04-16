from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from pydantic import BaseModel
from typing import Any

from app.api.deps import get_db_session
from app.core.auth import get_current_user_id
from app.core.config import settings
from app.db.models import User
from app.domain.auth.services import AuthService

router = APIRouter()


# --- Pydantic Response/Request Models (Bug 16 fix) ---

class ProfileUpdate(BaseModel):
    full_name: str | None = None
    platform_ids: dict | None = None


class UserResponse(BaseModel):
    id: str
    email: str | None = None
    full_name: str | None = None
    platform_ids: dict[str, Any] | None = None

    model_config = {"from_attributes": True}


class VerifyTokenRequest(BaseModel):
    token: str


class VerifyTokenResponse(BaseModel):
    user_id: str
    email: str | None = None


@router.get("/profile", status_code=status.HTTP_200_OK, response_model=UserResponse)
async def get_profile(
    user_id: str = Depends(get_current_user_id),
    db: AsyncSession = Depends(get_db_session),
):
    """Returns the current worker's profile."""
    result = await db.execute(select(User).where(User.id == user_id))
    user = result.scalars().first()
    if not user:
        raise HTTPException(status_code=404, detail="User profile not found")
    return user


@router.put("/profile", status_code=status.HTTP_200_OK, response_model=UserResponse)
async def update_profile(
    data: ProfileUpdate,
    user_id: str = Depends(get_current_user_id),
    db: AsyncSession = Depends(get_db_session),
):
    """Updates profile metadata."""
    result = await db.execute(select(User).where(User.id == user_id))
    user = result.scalars().first()

    if not user:
        # Auto-create profile if missing (On first login)
        user = User(id=user_id)
        db.add(user)

    if data.full_name:
        user.full_name = data.full_name
    if data.platform_ids:
        user.platform_ids = data.platform_ids

    await db.commit()
    await db.refresh(user)
    return user


@router.post("/verify", status_code=status.HTTP_200_OK, response_model=VerifyTokenResponse)
async def verify_token_contract(payload: VerifyTokenRequest):
    """Contract endpoint used by tests to validate JWT decoding behavior."""
    claims = AuthService(settings).verify_token(payload.token)
    return VerifyTokenResponse(user_id=claims.user_id, email=claims.email)
