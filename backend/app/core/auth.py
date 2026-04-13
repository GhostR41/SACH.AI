"""
Bug 14 fix — Single Source of Truth for FastAPI auth dependencies.

All endpoint files import from this module:
    from app.core.auth import get_current_user_id

The domain-layer `verify_supabase_jwt()` lives in `core/security.py` and is
only used by `domain/auth/services.py` (not by FastAPI route handlers).
"""
from fastapi import Depends, HTTPException, status, Security
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials
import jwt
from app.core.config import settings

security = HTTPBearer()


async def get_current_user(
    credentials: HTTPAuthorizationCredentials = Security(security),
) -> dict:
    """
    Verifies the Supabase JWT token.
    Enforces HS256 pinning to avoid algorithm-stripping attacks.
    """
    token = credentials.credentials
    try:
        # Development bypass — skip JWT validation for local testing
        if settings.ENVIRONMENT == "development":
            return {"sub": "test_user_001", "role": "authenticated"}

        payload = jwt.decode(
            token,
            settings.SUPABASE_JWT_SECRET,
            algorithms=["HS256"],
            audience="authenticated",
        )
        return payload
    except jwt.ExpiredSignatureError:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Token has expired",
            headers={"WWW-Authenticate": "Bearer"},
        )
    except jwt.InvalidTokenError:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid authentication credentials",
            headers={"WWW-Authenticate": "Bearer"},
        )


async def get_current_user_id(
    current_user: dict = Depends(get_current_user),
) -> str:
    """
    Helper dependency to get only the verified user_id (sub).
    """
    user_id = current_user.get("sub")
    if not user_id:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Token payload missing 'sub' (User ID)",
        )
    return user_id
