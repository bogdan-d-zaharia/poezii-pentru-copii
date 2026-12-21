from fastapi import FastAPI
from app.config import get_settings
from app.routers.poems import router as poems_router
from app.routers.sections import router as sections_router

settings = get_settings()

app = FastAPI(title=settings.app_name)
app.include_router(poems_router)
app.include_router(sections_router)


@app.get("/health")
def health() -> dict[str, str]:
    """Basic liveness endpoint."""
    return {"status": "ok", "environment": settings.environment}
