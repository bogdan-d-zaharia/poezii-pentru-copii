import json
from hashlib import sha256
from pathlib import Path
import pytest
from fastapi.testclient import TestClient
from sqlalchemy.orm import Session
from app.models.poem import PoemAudio, PoemHeader
from app.services.s3 import get_s3_client
from scripts.ingest_poems import ingest_poem


def _write_poem(
    poem_dir: Path,
    *,
    title: str = "Iarna",
    poem_text: str = "Vers 1\nVers 2",
    audios: list[dict] | None = None,
) -> None:
    poem_dir.mkdir(parents=True, exist_ok=True)
    if not (poem_dir / "antonia.mp3").exists():
        (poem_dir / "antonia.mp3").write_bytes(b"audio-v1")
    if not (poem_dir / "cover.png").exists():
        (poem_dir / "cover.png").write_bytes(b"cover-v1")
    if not (poem_dir / "bg.png").exists():
        (poem_dir / "bg.png").write_bytes(b"bg-v1")

    manifest = {
        "poem_key": "iarna",
        "title": title,
        "cover_file": "cover.png",
        "background_file": "bg.png",
        "language": "ro",
        "poem": poem_text,
        "audios": audios
        if audios is not None
        else [{"voice_id": "antonia", "file": "antonia.mp3", "verse_end_ms": [1000, 2000]}],
    }
    (poem_dir / "poem.json").write_text(json.dumps(manifest), encoding="utf-8")


def test_verse_count_ignores_blank_lines(db_session: Session, s3_bucket: str, tmp_path: Path):
    _write_poem(tmp_path, poem_text=" A\r\n   \r\nB\n\nC\n")
    ingest_poem(db_session, tmp_path)
    assert db_session.query(PoemHeader).one().verse_count == 3
    _write_poem(tmp_path, poem_text="A")
    ingest_poem(db_session, tmp_path)
    assert db_session.query(PoemHeader).one().verse_count == 1


def test_ingest_idempotent_and_version_bumps(
    db_session: Session, s3_bucket: str, tmp_path: Path
) -> None:
    pdir = tmp_path / "iarna"
    _write_poem(pdir)

    ingest_poem(db_session, pdir)
    header = db_session.query(PoemHeader).filter_by(poem_key="iarna").one()
    assert header.version == 1

    # Re-running with zero changes must NOT bump version
    ingest_poem(db_session, pdir)
    db_session.refresh(header)
    assert header.version == 1

    # Changing verse_end_ms bumps version even if audio file is unchanged
    _write_poem(
        pdir,
        audios=[{"voice_id": "antonia", "file": "antonia.mp3", "verse_end_ms": [1100, 2200]}],
    )
    ingest_poem(db_session, pdir)
    db_session.refresh(header)
    assert header.version == 2

    # Changing audio bytes bumps version and updates sha256
    (pdir / "antonia.mp3").write_bytes(b"audio-v2-updated")
    ingest_poem(db_session, pdir)
    db_session.refresh(header)
    assert header.version == 3

    # Changing cover or background image bytes bumps version
    old_cover_sha = header.image_sha256
    (pdir / "cover.png").write_bytes(b"cover-v2-updated")
    (pdir / "bg.png").write_bytes(b"bg-v2-updated")
    ingest_poem(db_session, pdir)
    db_session.refresh(header)
    assert header.version == 4
    assert header.image_sha256 != old_cover_sha

    # Removing a voice deletes the stale row and bumps version
    _write_poem(pdir, audios=[])
    ingest_poem(db_session, pdir)
    db_session.refresh(header)
    assert header.version == 5
    assert db_session.query(PoemAudio).filter_by(header_id=header.id).count() == 0


def test_removing_background_keeps_cover(db_session: Session, s3_bucket: str, tmp_path: Path) -> None:
    _write_poem(tmp_path)
    ingest_poem(db_session, tmp_path)
    header = db_session.query(PoemHeader).one()
    cover = header.image
    assert header.content.background_image

    manifest = tmp_path / "poem.json"
    data = json.loads(manifest.read_text(encoding="utf-8"))
    del data["background_file"]
    manifest.write_text(json.dumps(data), encoding="utf-8")

    for _ in range(2):
        ingest_poem(db_session, tmp_path)
        db_session.refresh(header)
        assert header.version == 2
        assert header.image == cover
        assert header.content.background_image is None
        assert header.content.background_image_sha256 is None


def test_removing_cover_keeps_background(db_session: Session, s3_bucket: str, tmp_path: Path) -> None:
    _write_poem(tmp_path)
    ingest_poem(db_session, tmp_path)
    header = db_session.query(PoemHeader).one()
    background = header.content.background_image
    assert header.image and header.image_sha256

    manifest = tmp_path / "poem.json"
    data = json.loads(manifest.read_text(encoding="utf-8"))
    del data["cover_file"]
    manifest.write_text(json.dumps(data), encoding="utf-8")

    for _ in range(2):
        ingest_poem(db_session, tmp_path)
        db_session.refresh(header)
        assert header.version == 2
        assert header.image is None
        assert header.image_sha256 is None
        assert header.content.background_image == background


def test_multiple_recordings_per_voice(
    client: TestClient, db_session: Session, s3_bucket: str, tmp_path: Path
) -> None:
    first = {"voice_id": "antonia", "file": "antonia.mp3", "verse_end_ms": [1000, 2000]}
    second = {"voice_id": "antonia", "file": "second.mp3", "verse_end_ms": [1200, 2500]}
    (tmp_path / "second.mp3").write_bytes(b"second")
    _write_poem(tmp_path, audios=[first, second])
    ingest_poem(db_session, tmp_path)

    detail = client.get("/poems/iarna").json()
    audios = detail["audios"]
    assert len({a["audio_url"].split("?")[0] for a in audios}) == 2
    assert {a["voice_id"] for a in audios} == {"antonia"}
    assert {a["sha256"]: a["verse_end_ms"] for a in audios} == {
        sha256(b"audio-v1").hexdigest(): [1000, 2000],
        sha256(b"second").hexdigest(): [1200, 2500],
    }
    for audio in db_session.query(PoemAudio).all():
        obj = get_s3_client().get_object(Bucket=s3_bucket, Key=audio.s3_key)
        assert sha256(obj["Body"].read()).hexdigest() == audio.sha256

    _write_poem(tmp_path, audios=[second, first])
    ingest_poem(db_session, tmp_path)
    assert db_session.query(PoemHeader).one().version == 1

    _write_poem(tmp_path, audios=[second])
    ingest_poem(db_session, tmp_path)
    assert db_session.query(PoemHeader).one().version == 2
    assert db_session.query(PoemAudio).one().sha256 == sha256(b"second").hexdigest()


def test_duplicate_recording_is_rejected(db_session: Session, s3_bucket: str, tmp_path: Path) -> None:
    item = {"voice_id": "antonia", "file": "antonia.mp3"}
    _write_poem(tmp_path, audios=[item, item])
    with pytest.raises(ValueError, match="Duplicate recording"):
        ingest_poem(db_session, tmp_path)
