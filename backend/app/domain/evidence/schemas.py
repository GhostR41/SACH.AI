from enum import Enum

from pydantic import BaseModel, Field


class EvidenceSource(str, Enum):
    OCR = "ocr"
    SMS = "sms"


class EvidenceExtractionRequest(BaseModel):
    text: str = Field(min_length=1)
    source: EvidenceSource = EvidenceSource.OCR


class EvidenceExtractionResponse(BaseModel):
    platform: str
    issue_detected: str
    evidence_strength: str


class OcrTextResponse(BaseModel):
    text: str
    extraction: EvidenceExtractionResponse


class EvidenceAnalyzeResponse(OcrTextResponse):
    storage_path: str
