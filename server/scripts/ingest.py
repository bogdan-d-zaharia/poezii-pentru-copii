import argparse
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from sqlalchemy.orm import Session
from app.db.session import SessionLocal
from scripts.ingest_poems import ingest_poems
from scripts.ingest_sections import ingest_sections, load_sections


def ingest(db: Session, content: Path) -> None:
    sections = load_sections(content / "sections.json")
    ingest_poems(db, content / "poems")
    ingest_sections(db, sections)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Ingest poems and then their ordered sections.")
    parser.add_argument("content", type=Path)
    with SessionLocal() as db:
        ingest(db, parser.parse_args().content)
