from typing import Any

from app.core.config import Settings
from app.core.security import verify_supabase_jwt
from app.domain.auth.schemas import AuthClaimsResponse


class AuthService:
    def __init__(self, settings: Settings) -> None:
        self._settings = settings

    def verify_token(self, token: str) -> AuthClaimsResponse:
        claims: dict[str, Any] = verify_supabase_jwt(token, self._settings)
        return AuthClaimsResponse(
            user_id=str(claims.get("sub", "")),
            email=claims.get("email"),
            phone=claims.get("phone"),
            issued_at=claims.get("iat"),
            expires_at=claims.get("exp"),
        )
