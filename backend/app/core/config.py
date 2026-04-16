from functools import lru_cache
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    # App Settings
    PROJECT_NAME: str = "SACH API"
    ENVIRONMENT: str = "development"
    API_V1_STR: str = "/api/v1"

    # CORS (comma separated for parsing if needed)
    CORS_ORIGINS: list[str] = [
        "http://localhost",
        "http://localhost:8080",
        "http://localhost:3000",
    ]

    # Supabase Settings
    SUPABASE_URL: str = ""
    SUPABASE_ANON_KEY: str = ""
    SUPABASE_SERVICE_ROLE_KEY: str = ""
    SUPABASE_JWT_SECRET: str = ""
    DATABASE_URL: str = ""

    # Translation Settings
    GOOGLE_TRANSLATE_API_KEY: str = ""

    # AMD vLLM Settings
    VLLM_BASE_URL: str = ""
    VLLM_API_KEY: str | None = None
    LLM_MODEL_NAME: str = "meta-llama/Meta-Llama-3.1-8B-Instruct"
    LLM_PROVIDER: str = "mock"

    # Max File Size (5MB)
    MAX_FILE_SIZE_BYTES: int = 5 * 1024 * 1024
    LOCAL_STORAGE_DIR: str = "storage"

    # --- Aliases consumed by the domain service layer ---
    # These properties bridge the new endpoint-layer field names with
    # the snake_case names used by domain/evidence/services.py and
    # domain/appeals/services.py (which were written against a different
    # config contract).

    @property
    def database_url(self) -> str:
        """Alias used by session.py and alembic/env.py."""
        return self.DATABASE_URL

    @property
    def environment(self) -> str:
        """Alias used by session.py."""
        return self.ENVIRONMENT

    @property
    def vllm_base_url(self) -> str:
        return self.VLLM_BASE_URL

    @property
    def vllm_api_key(self) -> str | None:
        return self.VLLM_API_KEY

    @property
    def llm_model_name(self) -> str:
        return self.LLM_MODEL_NAME

    @property
    def enable_llm(self) -> bool:
        """Domain services check this to decide vLLM vs heuristic."""
        return self.LLM_PROVIDER == "vllm"

    @property
    def llm_timeout_seconds(self) -> float:
        return 60.0

    @property
    def ocr_languages(self) -> str:
        """Tesseract language pack string."""
        return "eng+hin+tam"

    @property
    def supabase_jwt_secret(self) -> str:
        """Lowercase alias retained for older tests/modules."""
        return self.SUPABASE_JWT_SECRET

    @supabase_jwt_secret.setter
    def supabase_jwt_secret(self, value: str) -> None:
        self.SUPABASE_JWT_SECRET = value

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore",
        case_sensitive=True,
    )


@lru_cache()
def get_settings() -> Settings:
    """Cached settings factory — used by session.py, alembic/env.py, tests, and __init__.py."""
    return Settings()


settings = get_settings()
