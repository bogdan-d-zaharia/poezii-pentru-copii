from fastapi import APIRouter, Depends
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.db.session import get_db
from app.models.poem import PoemHeader
from app.routers.poems import to_header_out
from app.schemas.sync import DeletedOut, SyncIn, SyncOut
from app.services.sections import read_sections, sections_version

router = APIRouter(tags=["sync"])


@router.post("/sync", response_model_exclude_none=True)
def sync(request: SyncIn, db: Session = Depends(get_db)) -> SyncOut:
    # Read both sets of versions from the same PostgreSQL snapshot.
    if not db.in_transaction():
        db.connection(execution_options={"isolation_level": "REPEATABLE READ"})
    sections = None
    if sections_version(db) != request.sections_version:
        sections = read_sections(db)

    remaining = request.poem_versions.copy()
    changed = {}
    for header in db.scalars(select(PoemHeader)):
        version = remaining.pop(header.poem_key, None)
        if version is None or version < header.version:
            changed[header.poem_key] = to_header_out(header)

    return SyncOut(
        sections=sections,
        poems=changed or None,
        deleted=DeletedOut(poems=remaining) if remaining else None,
    )
