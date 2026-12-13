from pydantic import BaseModel


class PoemHeaderOut(BaseModel):
    """Cover metadata returned for home sections and search results."""

    poem_key: str
    section_key: str | None = None
    title: str
    description: str | None = None
    author: str | None = None
    source: str | None = None
    image_url: str | None = None
    language: str
    version: int


class SectionOut(BaseModel):
    """Home screen section with ordered poem headers."""

    section_key: str
    title: str
    order_index: int
    poems: list[PoemHeaderOut]


class PoemAudioOut(BaseModel):
    """Single voice recording with temporary S3 download URL and verse timestamps."""

    voice_id: str
    audio_url: str
    sha256: str
    size_bytes: int
    verse_end_ms: list[int] | None = None


class PoemDetailOut(BaseModel):
    """Full poem payload returned when opening a poem."""

    header: PoemHeaderOut
    poem: str
    background_image_url: str | None = None
    audios: list[PoemAudioOut]


class PoemSyncItem(BaseModel):
    """Lightweight version entry for mobile offline cache synchronization."""

    poem_key: str
    version: int
