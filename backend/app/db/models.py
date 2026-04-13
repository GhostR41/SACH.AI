from sqlalchemy import Column, String, Integer, DateTime, JSON, ForeignKey, Float, Boolean
from sqlalchemy.orm import relationship
from sqlalchemy.sql import func
from app.db.base import Base

class User(Base):
    __tablename__ = "users"
    
    id = Column(String, primary_key=True, index=True) # Matches Supabase UUID
    email = Column(String, unique=True, index=True)
    full_name = Column(String)
    platform_ids = Column(JSON) # Store verified IDs for different platforms
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    
    cases = relationship("AppealCase", back_populates="user")
    evidence = relationship("EvidenceRecord", back_populates="user")

class EvidenceRecord(Base):
    __tablename__ = "evidence_records"
    
    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(String, ForeignKey("users.id"))
    platform = Column(String) # e.g., Zomato, Uber
    penalty_amount = Column(Float, nullable=True)
    reason_code = Column(String)
    raw_ocr_text = Column(String)
    extracted_data = Column(JSON) # Result of LLM NER
    file_url = Column(String)
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    
    user = relationship("User", back_populates="evidence")
    case = relationship("AppealCase", back_populates="evidence", uselist=False)

class AppealCase(Base):
    __tablename__ = "appeal_cases"
    
    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(String, ForeignKey("users.id"))
    evidence_id = Column(Integer, ForeignKey("evidence_records.id"))
    status = Column(String, default="draft") # draft, generated, sent, resolved
    appeal_letter = Column(String) # The actual AI-generated text
    language = Column(String, default="English")
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    updated_at = Column(DateTime(timezone=True), onupdate=func.now())
    
    user = relationship("User", back_populates="cases")
    evidence = relationship("EvidenceRecord", back_populates="case")

class CollectiveSignal(Base):
    __tablename__ = "collective_signals"
    
    id = Column(Integer, primary_key=True, index=True)
    platform = Column(String, index=True)
    region = Column(String)
    pattern_type = Column(String) # e.g., "mass_deactivation", "earning_drop"
    severity = Column(String) # low, medium, high
    affected_count = Column(Integer, default=1)
    is_verified = Column(Boolean, default=False)
    last_detected_at = Column(DateTime(timezone=True), server_default=func.now())

class EarningsRecord(Base):
    __tablename__ = "earnings_records"
    
    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(String, ForeignKey("users.id"))
    platform = Column(String)
    amount = Column(Float)
    hours_worked = Column(Float)
    orders_completed = Column(Integer)
    date = Column(DateTime(timezone=True), server_default=func.now())
    
    user = relationship("User")