from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from app.db.session import get_db
from app.schemas.section import SectionsOut, SectionsVersionOut
from app.services.sections import read_sections, sections_version

router = APIRouter(tags=["sections"])


@router.get("/sections/version")
def get_sections_version(db: Session = Depends(get_db)) -> SectionsVersionOut:
    return SectionsVersionOut(version=sections_version(db))


@router.get("/sections")
def get_sections(db: Session = Depends(get_db)) -> SectionsOut:
    return read_sections(db)
