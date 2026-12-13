import argparse
import hashlib
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from sqlalchemy.orm import Session
from app.db.session import SessionLocal
from app.models.poem import PoemAudio, PoemContent, PoemHeader, Section
from app.services.s3 import upload_file


def file_sha256(path: Path) -> str:
    """Compute SHA-256 hex digest for a local file."""
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(65536), b""):
            digest.update(chunk)
    return digest.hexdigest()


def upsert_section(db: Session, data: dict) -> Section | None:
    """Create or update a section if section_key is provided."""
    section_key = data.get("section_key")
    if not section_key:
        return None
    section = db.query(Section).filter_by(section_key=section_key).first()
    if not section:
        section = Section(section_key=section_key, title=data.get("section_title", section_key))
        db.add(section)
    if "section_title" in data:
        section.title = data["section_title"]
    if "section_order" in data:
        section.order_index = data["section_order"]
    db.flush()
    return section


def maybe_upload_image(poem_dir: Path, poem_key: str, filename: str | None) -> str | None:
    """Upload a local image file to S3 if present, otherwise return None."""
    if not filename:
        return None
    local_path = poem_dir / filename
    if not local_path.is_file():
        raise FileNotFoundError(f"Missing image file: {local_path}")
    s3_key = f"images/{poem_key}/{local_path.name}"
    upload_file(local_path, s3_key)
    return s3_key


def upsert_audio(db: Session, header: PoemHeader, poem_dir: Path, item: dict) -> bool:
    """Upload audio if SHA-256 changed and upsert PoemAudio; return True if updated."""
    local_path = poem_dir / item["file"]
    if not local_path.is_file():
        raise FileNotFoundError(f"Missing audio file: {local_path}")

    digest = file_sha256(local_path)
    size_bytes = local_path.stat().st_size
    voice_id = item.get("voice_id", "default")
    s3_key = f"audio/{header.poem_key}/{voice_id}{local_path.suffix}"

    audio = db.query(PoemAudio).filter_by(header_id=header.id, voice_id=voice_id).first()
    if audio and audio.sha256 == digest:
        audio.verse_end_ms = item.get("verse_end_ms")
        print(f"  [skip S3] {header.poem_key}/{voice_id} unchanged")
        return False

    upload_file(local_path, s3_key)
    print(f"  [upload]  {s3_key} ({size_bytes} bytes)")

    if not audio:
        audio = PoemAudio(header_id=header.id, voice_id=voice_id)
        db.add(audio)

    audio.s3_key = s3_key
    audio.sha256 = digest
    audio.size_bytes = size_bytes
    audio.verse_end_ms = item.get("verse_end_ms")
    return True


def ingest_poem(db: Session, poem_dir: Path) -> None:
    """Ingest a single poem folder containing poem.json and optional media files."""
    manifest = poem_dir / "poem.json"
    data = json.loads(manifest.read_text(encoding="utf-8"))
    poem_key = data["poem_key"]
    print(f"Ingesting '{poem_key}'...")

    section = upsert_section(db, data)
    header = db.query(PoemHeader).filter_by(poem_key=poem_key).first()
    is_new = header is None
    if not header:
        header = PoemHeader(poem_key=poem_key, title=data["title"])
        db.add(header)

    cover_s3_key = maybe_upload_image(poem_dir, poem_key, data.get("cover_file"))
    bg_s3_key = maybe_upload_image(poem_dir, poem_key, data.get("background_file"))

    header.section_id = section.id if section else None
    header.title = data["title"]
    header.description = data.get("description")
    header.author = data.get("author")
    header.source = data.get("source")
    if cover_s3_key:
        header.image = cover_s3_key
    header.language = data.get("language", "ro")
    db.flush()

    content = db.query(PoemContent).filter_by(header_id=header.id).first()
    if not content:
        content = PoemContent(header_id=header.id, poem=data["poem"])
        db.add(content)
    content.poem = data["poem"]
    if bg_s3_key:
        content.background_image = bg_s3_key

    audio_changed = any(
        upsert_audio(db, header, poem_dir, item) for item in data.get("audios", [])
    )
    if not is_new and (audio_changed or cover_s3_key or bg_s3_key):
        header.version += 1

    db.commit()


def main() -> None:
    """CLI entrypoint for ingesting one poem folder or a directory of poem folders."""
    parser = argparse.ArgumentParser(description="Ingest poems and media into S3 + PostgreSQL.")
    parser.add_argument("target", type=Path, help="Path to a poem folder or parent directory")
    args = parser.parse_args()

    manifests = (
        [args.target]
        if (args.target / "poem.json").is_file()
        else sorted(p.parent for p in args.target.glob("*/poem.json"))
    )
    if not manifests:
        print(f"No poem.json found in {args.target}")
        sys.exit(1)

    with SessionLocal() as db:
        for poem_dir in manifests:
            ingest_poem(db, poem_dir)


if __name__ == "__main__":
    main()
