from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy import or_
from sqlalchemy.orm import Session, joinedload
from app.db.session import get_db
from app.models.poem import PoemAudio, PoemHeader, Section
from app.schemas.poem import (
    PoemAudioOut,
    PoemDetailOut,
    PoemHeaderOut,
    PoemSyncItem,
    SectionOut,
)
from app.services.s3 import create_presigned_url

router = APIRouter(tags=["poems"])


def _sign_optional(s3_key: str | None) -> str | None:
    """Return a presigned S3 URL if an object key is present."""
    if not s3_key:
        return None
    return create_presigned_url(s3_key)


def _to_header_out(header: PoemHeader) -> PoemHeaderOut:
    """Map a PoemHeader ORM model to its API schema with signed cover URL."""
    return PoemHeaderOut(
        poem_key=header.poem_key,
        section_key=header.section.section_key if header.section else None,
        title=header.title,
        description=header.description,
        author=header.author,
        source=header.source,
        image_url=_sign_optional(header.image),
        language=header.language,
        version=header.version,
    )


def _to_audio_out(audio: PoemAudio) -> PoemAudioOut:
    """Map a PoemAudio ORM model to its API schema with signed audio URL."""
    return PoemAudioOut(
        voice_id=audio.voice_id,
        audio_url=create_presigned_url(audio.s3_key),
        sha256=audio.sha256,
        size_bytes=audio.size_bytes,
        verse_end_ms=audio.verse_end_ms,
    )


@router.get("/sections", response_model=list[SectionOut])
def list_sections(
    lang: str | None = Query(default=None),
    db: Session = Depends(get_db),
) -> list[SectionOut]:
    """Return all sections ordered by order_index with their poem headers."""
    sections = (
        db.query(Section)
        .options(joinedload(Section.poems))
        .order_by(Section.order_index)
        .all()
    )
    result: list[SectionOut] = []
    for section in sections:
        poems = [
            _to_header_out(poem)
            for poem in section.poems
            if lang is None or poem.language == lang
        ]
        result.append(
            SectionOut(
                section_key=section.section_key,
                title=section.title,
                order_index=section.order_index,
                poems=poems,
            )
        )
    return result


@router.get("/poems", response_model=list[PoemHeaderOut])
def list_poems(
    q: str | None = Query(default=None),
    lang: str | None = Query(default=None),
    db: Session = Depends(get_db),
) -> list[PoemHeaderOut]:
    """List or search poem headers by title, author, or description."""
    query = db.query(PoemHeader).options(joinedload(PoemHeader.section))
    if lang:
        query = query.filter(PoemHeader.language == lang)
    if q and q.strip():
        pattern = f"%{q.strip()}%"
        query = query.filter(
            or_(
                PoemHeader.title.ilike(pattern),
                PoemHeader.author.ilike(pattern),
                PoemHeader.description.ilike(pattern),
            )
        )
    return [_to_header_out(poem) for poem in query.order_by(PoemHeader.title).all()]


@router.get("/poems/sync", response_model=list[PoemSyncItem])
def sync_poems(
    lang: str | None = Query(default=None),
    db: Session = Depends(get_db),
) -> list[PoemSyncItem]:
    """Return poem_key and version pairs for offline cache invalidation."""
    query = db.query(PoemHeader.poem_key, PoemHeader.version)
    if lang:
        query = query.filter(PoemHeader.language == lang)
    return [PoemSyncItem(poem_key=row.poem_key, version=row.version) for row in query.all()]


@router.get("/poems/{poem_key}", response_model=PoemDetailOut)
def get_poem(poem_key: str, db: Session = Depends(get_db)) -> PoemDetailOut:
    """Return full poem text, signed background image URL, and voice recordings."""
    header = (
        db.query(PoemHeader)
        .options(
            joinedload(PoemHeader.section),
            joinedload(PoemHeader.content),
            joinedload(PoemHeader.audios),
        )
        .filter(PoemHeader.poem_key == poem_key)
        .first()
    )
    if not header or not header.content:
        raise HTTPException(status_code=404, detail="Poem not found")

    return PoemDetailOut(
        header=_to_header_out(header),
        poem=header.content.poem,
        background_image_url=_sign_optional(header.content.background_image),
        audios=[_to_audio_out(audio) for audio in header.audios],
    )
