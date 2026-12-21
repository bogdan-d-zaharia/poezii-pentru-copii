from pydantic import BaseModel


class SectionOut(BaseModel):
    section_key: str
    title: str
    poem_keys: list[str]


class SectionsOut(BaseModel):
    version: int
    sections: list[SectionOut]


class SectionsVersionOut(BaseModel):
    version: int
