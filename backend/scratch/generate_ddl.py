import sys
import os
# Add the current directory to sys.path so we can import 'app'
sys.path.append(os.getcwd())

from app.db.base import Base
from app.db.models import User, EvidenceRecord, AppealCase, CollectiveSignal, EarningsRecord
from sqlalchemy.schema import CreateTable
from sqlalchemy import create_mock_engine

def dump(sql, *multiparams, **params):
    print(sql.compile(dialect=engine.dialect))

# Use a postgres-compatible mock engine
engine = create_mock_engine("postgresql://", dump)

# Print DDL for all tables
for table in Base.metadata.sorted_tables:
    print(f"-- Table: {table.name}")
    print(CreateTable(table).compile(dialect=engine.dialect))
    print(";")
