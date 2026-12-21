from sqlalchemy import ForeignKey, Integer, JSON, String, Text, UniqueConstraint
from sqlalchemy.orm import Mapped, mapped_column, relationship
from app.db.base import Base


class Section(Base):
    """Home screen section grouping poems."""

    __tablename__ = "sections"

    id: Mapped[int] = mapped_column(Integer, primary_key=True)
    section_key: Mapped[str] = mapped_column(String(120), unique=True, index=True)
    title: Mapped[str] = mapped_column(String(200))
    order_index: Mapped[int] = mapped_column(Integer, default=0)

    poems: Mapped[list["PoemHeader"]] = relationship(back_populates="section")


class PoemHeader(Base):
    """Cover metadata for a poem (mirrors KMP PoemHeader)."""

    __tablename__ = "poem_headers"

    id: Mapped[int] = mapped_column(Integer, primary_key=True)
    poem_key: Mapped[str] = mapped_column(String(120), unique=True, index=True)
    section_id: Mapped[int | None] = mapped_column(
        ForeignKey("sections.id", ondelete="SET NULL"), nullable=True
    )
    title: Mapped[str] = mapped_column(String(200))
    description: Mapped[str | None] = mapped_column(String(500), nullable=True)
    author: Mapped[str | None] = mapped_column(String(150), nullable=True)
    source: Mapped[str | None] = mapped_column(String(250), nullable=True)
    image: Mapped[str | None] = mapped_column(String(250), nullable=True)
    image_sha256: Mapped[str | None] = mapped_column(String(64), nullable=True)
    language: Mapped[str] = mapped_column(String(10), default="ro")
    version: Mapped[int] = mapped_column(Integer, default=1)

    section: Mapped["Section | None"] = relationship(back_populates="poems")
    content: Mapped["PoemContent | None"] = relationship(
        back_populates="header",
        cascade="all, delete-orphan",
        uselist=False,
    )
    audios: Mapped[list["PoemAudio"]] = relationship(
        back_populates="header",
        cascade="all, delete-orphan",
    )


class PoemContent(Base):
    """Full poem text (mirrors KMP PoemContent)."""

    __tablename__ = "poem_contents"

    id: Mapped[int] = mapped_column(Integer, primary_key=True)
    header_id: Mapped[int] = mapped_column(
        ForeignKey("poem_headers.id", ondelete="CASCADE"), unique=True
    )
    poem: Mapped[str] = mapped_column(Text)
    background_image: Mapped[str | None] = mapped_column(String(512), nullable=True)
    background_image_sha256: Mapped[str | None] = mapped_column(String(64), nullable=True)

    header: Mapped["PoemHeader"] = relationship(back_populates="content")


class PoemAudio(Base):
    """Pre-generated voice recording in S3 and verse end timestamps for a poem."""

    __tablename__ = "poem_audios"
    __table_args__ = (
        UniqueConstraint("header_id", "voice_id", "sha256", name="uq_poem_voice_sha256"),
    )

    id: Mapped[int] = mapped_column(Integer, primary_key=True)
    header_id: Mapped[int] = mapped_column(
        ForeignKey("poem_headers.id", ondelete="CASCADE")
    )
    voice_id: Mapped[str] = mapped_column(String(64), default="default")
    s3_key: Mapped[str] = mapped_column(String(512), unique=True)
    sha256: Mapped[str] = mapped_column(String(64))
    size_bytes: Mapped[int] = mapped_column(Integer)
    verse_end_ms: Mapped[list[int] | None] = mapped_column(JSON, nullable=True)

    header: Mapped["PoemHeader"] = relationship(back_populates="audios")
