from pydantic import BaseModel, Field


class EarningsAnalyzeRequest(BaseModel):
    daily_earnings: list[float] = Field(min_length=1, max_length=7)


class EarningsInsightResponse(BaseModel):
    summary: str
    anomalies: list[str]
    recommendation: str


class AccountHealthResponse(BaseModel):
    risk_index: float
    order_drop_percent: float
    reach_score: float
    activity_baseline: list[float]
    sach_analysis: str
    next_steps: list[str]
