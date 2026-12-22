from fastapi import FastAPI
from app.config import get_settings
from app.routers.poems import router as poems_router
from app.routers.sync import router as sync_router

settings = get_settings()

app = FastAPI(title=settings.app_name)
app.include_router(poems_router)
app.include_router(sync_router)


@app.get("/health")
def health() -> dict[str, str]:
    """Basic liveness endpoint."""
    return {"status": "ok", "environment": settings.environment}
