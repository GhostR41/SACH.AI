from pydantic import BaseModel


class SupportItem(BaseModel):
    title: str
    description: str
