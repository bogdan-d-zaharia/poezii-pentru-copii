from pydantic import BaseModel, Field

from app.schemas.poem import PoemHeaderOut
from app.schemas.section import SectionsOut


class SyncIn(BaseModel):
    sections_version: int | None = None
    poem_versions: dict[str, int] = Field(default_factory=dict)


class DeletedOut(BaseModel):
    poems: dict[str, int]


class SyncOut(BaseModel):
    sections: SectionsOut | None = None
    poems: dict[str, PoemHeaderOut] | None = None
    deleted: DeletedOut | None = None
