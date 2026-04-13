from enum import Enum

from pydantic import BaseModel, Field


class TargetLanguage(str, Enum):
    ENGLISH = "English"
    HINDI = "Hindi"
    TAMIL = "Tamil"
    TELUGU = "Telugu"


class AppealGenerationRequest(BaseModel):
    platform: str = Field(min_length=1)
    issue_detected: str = Field(min_length=1)
    evidence_summary: str = Field(min_length=1)
    target_language: TargetLanguage = TargetLanguage.ENGLISH


class AppealGenerationResponse(BaseModel):
    legal_rights_cited: list[str]
    draft_letter: str
    case_id: str | None = None


class AppealCaseResponse(BaseModel):
    case_id: str
    platform: str
    issue_detected: str
    target_language: str
    created_at: str
