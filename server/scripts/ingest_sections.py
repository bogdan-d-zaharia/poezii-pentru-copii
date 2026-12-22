import argparse
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from pydantic import TypeAdapter
from sqlalchemy import delete, select
from sqlalchemy.dialects.postgresql import insert
from sqlalchemy.orm import Session
from app.db.session import SessionLocal
from app.models.poem import PoemHeader
from app.models.section import Section, SectionPoem, SectionsVersion
from app.schemas.section import SectionOut
from app.services.sections import read_sections


def ingest_sections(db: Session, sections: list[SectionOut]) -> None:
    if len({s.section_key for s in sections}) != len(sections):
        raise ValueError("Duplicate section key")
    for section in sections:
        if len(set(section.poem_keys)) != len(section.poem_keys):
            raise ValueError(f"Duplicate poem in {section.section_key}")

    db.execute(insert(SectionsVersion).values(id=1, version=0).on_conflict_do_nothing())
    version = db.scalars(select(SectionsVersion).with_for_update()).one()
    if read_sections(db).sections == sections:
        db.commit()
        return

    keys = {key for section in sections for key in section.poem_keys}
    ids = dict(db.execute(select(PoemHeader.poem_key, PoemHeader.id).where(PoemHeader.poem_key.in_(keys))).all())
    missing = keys - ids.keys()
    if missing:
        raise ValueError(f"Unknown poems: {sorted(missing)}")

    db.execute(delete(Section))
    for position, item in enumerate(sections):
        section = Section(section_key=item.section_key, title=item.title, order_index=position)
        db.add(section)
        db.flush()
        db.add_all(
            SectionPoem(section_id=section.id, poem_id=ids[key], order_index=index)
            for index, key in enumerate(item.poem_keys)
        )
    version.version += 1
    db.commit()


def load_sections(manifest: Path) -> list[SectionOut]:
    return TypeAdapter(list[SectionOut]).validate_json(manifest.read_bytes())


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Replace the complete ordered sections collection.")
    parser.add_argument("manifest", type=Path)
    items = load_sections(parser.parse_args().manifest)
    with SessionLocal() as session:
        ingest_sections(session, items)
