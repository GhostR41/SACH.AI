import jwt
from fastapi import HTTPException, Security, status
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials
from app.core.config import Settings, settings


security_scheme = HTTPBearer()


def verify_supabase_jwt(token: str, app_settings: Settings) -> dict:
    """
    Standalone JWT verification function used by the domain auth service.
    Strictly enforces HS256 algorithm to prevent algorithm-stripping attacks.
    """
    try:
        payload = jwt.decode(
            token,
            app_settings.SUPABASE_JWT_SECRET,
            algorithms=["HS256"],
            options={"verify_aud": False},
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


def verify_token(
    credentials: HTTPAuthorizationCredentials = Security(security_scheme),
) -> dict:
    """
    FastAPI dependency-compatible token verifier.
    """
    return verify_supabase_jwt(credentials.credentials, settings)


def get_current_user_id(payload: dict = Security(verify_token)) -> str:
    """
    Extracts the user ID (sub) from the verified JWT payload.
    """
    user_id = payload.get("sub")
    if not user_id:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Token payload missing required 'sub' constraint",
        )
    return user_id
