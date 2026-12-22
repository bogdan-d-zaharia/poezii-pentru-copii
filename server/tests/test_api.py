import json
from hashlib import sha256
from pathlib import Path
from fastapi.testclient import TestClient
from sqlalchemy.orm import Session
from app.services.s3 import get_s3_client
from scripts.ingest import ingest_poem
from scripts.ingest_sections import ingest_sections
from app.schemas.section import SectionOut


def _seed_poem(
    db: Session,
    tmp_path: Path,
    *,
    poem_key: str,
    title: str,
    author: str | None = None,
) -> None:
    """Create a temporary poem folder and ingest it into test DB + mocked S3."""
    pdir = tmp_path / poem_key
    pdir.mkdir(parents=True, exist_ok=True)
    (pdir / "antonia.mp3").write_bytes(f"audio-{poem_key}".encode())
    (pdir / "cover.png").write_bytes(b"png-cover")
    (pdir / "bg.png").write_bytes(b"png-bg")
    manifest = {
        "poem_key": poem_key,
        "title": title,
        "author": author,
        "cover_file": "cover.png",
        "background_file": "bg.png",
        "language": "ro",
        "poem": "Vers 1\nVers 2",
        "audios": [{"voice_id": "antonia", "file": "antonia.mp3", "verse_end_ms": [1200, 2500]}],
    }
    (pdir / "poem.json").write_text(json.dumps(manifest), encoding="utf-8")
    ingest_poem(db, pdir)


def test_health(client: TestClient) -> None:
    resp = client.get("/health")
    assert resp.status_code == 200
    assert resp.json()["status"] == "ok"


def test_sections_and_search(client: TestClient, db_session: Session, tmp_path: Path) -> None:
    _seed_poem(db_session, tmp_path, poem_key="primavara", title="Primăvara")
    _seed_poem(db_session, tmp_path, poem_key="iarna", title="Iarna pe uliță", author="George Coșbuc")
    ingest_sections(db_session, [
        SectionOut(section_key="winter", title="Winter", poem_keys=["iarna"]),
        SectionOut(section_key="spring", title="Spring", poem_keys=["primavara"]),
    ])

    snapshot = client.get("/sections").json()
    assert snapshot["version"] == 1
    sections = snapshot["sections"]
    assert [s["section_key"] for s in sections] == ["winter", "spring"]
    assert sections[0]["poem_keys"] == ["iarna"]

    found = client.get("/poems", params={"q": "Coșbuc"}).json()
    assert len(found) == 1
    assert found[0]["poem_key"] == "iarna"
    assert found[0]["image_sha256"] == sha256(b"png-cover").hexdigest()


def test_sync_and_detail_with_presigned_urls(
    client: TestClient, db_session: Session, s3_bucket: str, tmp_path: Path
) -> None:
    _seed_poem(db_session, tmp_path, poem_key="iarna", title="Iarna")

    sync_items = client.get("/poems/sync").json()
    assert sync_items == [{"poem_key": "iarna", "version": 1}]

    detail = client.get("/poems/iarna").json()
    assert detail["poem"] == "Vers 1\nVers 2"
    assert "X-Amz-Signature" in detail["header"]["image_url"]
    assert "X-Amz-Signature" in detail["background_image_url"]
    assert detail["header"]["image_sha256"] == sha256(b"png-cover").hexdigest()
    assert detail["background_image_sha256"] == sha256(b"png-bg").hexdigest()
    assert len(detail["audios"]) == 1
    assert detail["audios"][0]["verse_end_ms"] == [1200, 2500]
    assert "X-Amz-Signature" in detail["audios"][0]["audio_url"]

    s3 = get_s3_client()
    audio_key = f"audio/iarna/antonia/{detail['audios'][0]['sha256']}.mp3"
    assert s3.get_object(Bucket=s3_bucket, Key=audio_key)["Body"].read() == b"audio-iarna"
    assert s3.get_object(Bucket=s3_bucket, Key="images/iarna/cover.png")["Body"].read() == b"png-cover"
    assert s3.get_object(Bucket=s3_bucket, Key="images/iarna/bg.png")["Body"].read() == b"png-bg"


def test_missing_images_have_null_hashes(client: TestClient, db_session: Session, tmp_path: Path) -> None:
    manifest = {"poem_key": "iarna", "title": "Iarna", "poem": "Vers 1"}
    (tmp_path / "poem.json").write_text(json.dumps(manifest), encoding="utf-8")
    ingest_poem(db_session, tmp_path)

    detail = client.get("/poems/iarna").json()
    assert detail["header"]["image_sha256"] is None
    assert detail["background_image_sha256"] is None


def test_get_missing_poem_returns_404(client: TestClient) -> None:
    resp = client.get("/poems/nu-exista")
    assert resp.status_code == 404
