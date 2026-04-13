from pydantic import BaseModel, Field


class AuthTokenRequest(BaseModel):
    token: str = Field(min_length=1)


class AuthClaimsResponse(BaseModel):
    user_id: str
    email: str | None = None
    phone: str | None = None
    issued_at: int | None = None
    expires_at: int | None = None
