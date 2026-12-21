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


def sync_media_file(
    local_path: Path, s3_key: str, current_sha256: str | None
) -> tuple[str, int, bool]:
    """Upload local_path to s3_key only if its SHA-256 differs from current_sha256."""
    if not local_path.is_file():
        raise FileNotFoundError(f"Missing media file: {local_path}")
    digest = file_sha256(local_path)
    size_bytes = local_path.stat().st_size
    if current_sha256 == digest:
        print(f"  [skip S3] {s3_key} unchanged")
        return digest, size_bytes, False
    upload_file(local_path, s3_key)
    print(f"  [upload]  {s3_key} ({size_bytes} bytes)")
    return digest, size_bytes, True


def maybe_upload_image(
    poem_dir: Path, poem_key: str, filename: str | None, current_sha256: str | None
) -> tuple[str | None, str | None, bool]:
    """Sync a local image file to S3 if present and changed."""
    if not filename:
        return None, current_sha256, False
    local_path = poem_dir / filename
    s3_key = f"images/{poem_key}/{local_path.name}"
    digest, _, uploaded = sync_media_file(local_path, s3_key, current_sha256)
    return s3_key, digest, uploaded


def sync_audios(db: Session, header: PoemHeader, poem_dir: Path, items: list[dict]) -> bool:
    """Reconcile recordings by voice and content, preserving existing S3 keys."""
    remaining = {(audio.voice_id, audio.sha256): audio for audio in header.audios}
    recordings = {}
    for item in items:
        path = poem_dir / item["file"]
        voice = item.get("voice_id", "default")
        digest = file_sha256(path)
        key = (voice, digest)
        if key in recordings:
            raise ValueError(f"Duplicate recording for {header.poem_key}/{voice}: {digest}")
        recordings[key] = (path, item.get("verse_end_ms"))

    changed = False
    for (voice, digest), (path, timestamps) in recordings.items():
        audio = remaining.pop((voice, digest), None)
        if audio is not None and audio.verse_end_ms == timestamps:
            continue
        changed = True
        if audio is not None:
            audio.verse_end_ms = timestamps
            continue

        s3_key = f"audio/{header.poem_key}/{voice}/{digest}{path.suffix}"
        upload_file(path, s3_key)
        db.add(PoemAudio(
            header_id=header.id, voice_id=voice, sha256=digest, s3_key=s3_key,
            size_bytes=path.stat().st_size, verse_end_ms=timestamps,
        ))
    for stale in remaining.values():
        db.delete(stale)
    return changed or bool(remaining)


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

    cover_s3_key, cover_sha256, cover_changed = maybe_upload_image(
        poem_dir, poem_key, data.get("cover_file"), header.image_sha256
    )

    next_section_id = section.id if section else None
    next_language = data.get("language", "ro")
    header_changed = (
        header.section_id != next_section_id
        or header.title != data["title"]
        or header.description != data.get("description")
        or header.author != data.get("author")
        or header.source != data.get("source")
        or header.language != next_language
        or header.image != cover_s3_key
        or cover_changed
    )

    header.section_id = next_section_id
    header.title = data["title"]
    header.description = data.get("description")
    header.author = data.get("author")
    header.source = data.get("source")
    header.image = cover_s3_key
    header.image_sha256 = cover_sha256 if cover_s3_key else None
    header.language = next_language
    db.flush()

    content = db.query(PoemContent).filter_by(header_id=header.id).first()
    bg_s3_key, bg_sha256, bg_changed = maybe_upload_image(
        poem_dir,
        poem_key,
        data.get("background_file"),
        content.background_image_sha256 if content else None,
    )
    content_changed = (
        content is None
        or content.poem != data["poem"]
        or content.background_image != bg_s3_key
        or bg_changed
    )
    if not content:
        content = PoemContent(header_id=header.id, poem=data["poem"])
        db.add(content)
    content.poem = data["poem"]
    content.background_image = bg_s3_key
    content.background_image_sha256 = bg_sha256 if bg_s3_key else None

    audios_changed = sync_audios(db, header, poem_dir, data.get("audios", []))
    if not is_new and (header_changed or content_changed or audios_changed):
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
