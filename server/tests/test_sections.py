import pytest
from fastapi.testclient import TestClient
from sqlalchemy.orm import Session
from app.models.poem import PoemHeader
from app.schemas.section import SectionOut
from scripts.ingest_sections import ingest_sections


def test_ordered_membership_and_independent_versions(client: TestClient, db_session: Session):
    a = PoemHeader(poem_key="a", title="A")
    b = PoemHeader(poem_key="b", title="B")
    db_session.add_all([a, b])
    db_session.commit()
    winter = SectionOut(section_key="winter", title="Winter", poem_keys=["b", "a"])
    popular = SectionOut(section_key="popular", title="Popular", poem_keys=["a"])
    assert client.post("/sync", json={}).json()["sections"]["version"] == 0
    ingest_sections(db_session, [winter, popular])
    ingest_sections(db_session, [winter, popular])
    assert client.post("/sync", json={}).json()["sections"] == {
        "version": 1, "sections": [winter.model_dump(), popular.model_dump()]
    }
    winter.poem_keys.reverse()
    ingest_sections(db_session, [winter, popular])
    assert client.post("/sync", json={}).json()["sections"]["version"] == 2
    ingest_sections(db_session, [popular, winter])
    assert client.post("/sync", json={}).json()["sections"]["version"] == 3
    popular.title = "Top"
    ingest_sections(db_session, [popular, winter])
    assert client.post("/sync", json={}).json()["sections"]["version"] == 4
    assert a.version == b.version == 1
    a.version += 1
    db_session.commit()
    assert client.post("/sync", json={}).json()["sections"]["version"] == 4
    ingest_sections(db_session, [])
    assert client.post("/sync", json={}).json()["sections"] == {"version": 5, "sections": []}
    assert len(client.post("/sync", json={}).json()["poems"]) == 2


def test_invalid_manifest_preserves_sections(client: TestClient, db_session: Session):
    section = SectionOut(section_key="empty", title="Empty", poem_keys=[])
    ingest_sections(db_session, [section])
    for keys in [["missing"], ["a", "a"]]:
        invalid = SectionOut(section_key="invalid", title="Invalid", poem_keys=keys)
        with pytest.raises(ValueError):
            ingest_sections(db_session, [invalid])
        db_session.rollback()
    assert client.post("/sync", json={}).json()["sections"] == {"version": 1, "sections": [section.model_dump()]}


def test_removed_sections_sync_route(client: TestClient):
    assert client.get("/sections/sync").status_code == 404
