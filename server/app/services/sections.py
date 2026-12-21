from sqlalchemy import select
from sqlalchemy.orm import Session
from app.models.poem import PoemHeader
from app.models.section import Section, SectionPoem, SectionsVersion
from app.schemas.section import SectionOut, SectionsOut


def sections_version(db: Session) -> int:
    return db.scalar(select(SectionsVersion.version)) or 0


def read_sections(db: Session) -> SectionsOut:
    # One statement keeps the version and ordered memberships in the same snapshot.
    query = (
        select(SectionsVersion.version, Section.section_key, Section.title, PoemHeader.poem_key)
        .select_from(SectionsVersion)
        .outerjoin(Section, SectionsVersion.id == 1)
        .outerjoin(SectionPoem, SectionPoem.section_id == Section.id)
        .outerjoin(PoemHeader, PoemHeader.id == SectionPoem.poem_id)
        .order_by(Section.order_index, Section.section_key, SectionPoem.order_index)
    )
    sections = {}
    version = 0
    for version, key, title, poem_key in db.execute(query):
        if key is None:
            continue
        if key not in sections:
            sections[key] = SectionOut(section_key=key, title=title, poem_keys=[])
        if poem_key is not None:
            sections[key].poem_keys.append(poem_key)
    return SectionsOut(version=version, sections=list(sections.values()))
