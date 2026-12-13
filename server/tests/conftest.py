import os
from collections.abc import Generator
import pytest
from fastapi.testclient import TestClient
from moto import mock_aws
from sqlalchemy import create_engine
from sqlalchemy.orm import Session, sessionmaker

TEST_DATABASE_URL = os.getenv(
    "TEST_DATABASE_URL",
    "postgresql+psycopg://poezii:poezii@localhost:5432/poezii_test",
)

os.environ["DATABASE_URL"] = TEST_DATABASE_URL
os.environ["AWS_ACCESS_KEY_ID"] = "testing"
os.environ["AWS_SECRET_ACCESS_KEY"] = "testing"
os.environ["AWS_REGION"] = "eu-north-1"
os.environ["S3_BUCKET_NAME"] = "test-poezii-bucket"

from app.config import get_settings  # noqa: E402
from app.db.base import Base  # noqa: E402
from app.db.session import get_db  # noqa: E402
from app.main import app  # noqa: E402
from app.services.s3 import get_s3_client  # noqa: E402

test_engine = create_engine(TEST_DATABASE_URL, pool_pre_ping=True)
TestSessionLocal = sessionmaker(bind=test_engine, autoflush=False, autocommit=False)


@pytest.fixture
def db_session() -> Generator[Session, None, None]:
    """Provide a clean PostgreSQL schema per test."""
    Base.metadata.drop_all(bind=test_engine)
    Base.metadata.create_all(bind=test_engine)
    session = TestSessionLocal()
    try:
        yield session
    finally:
        session.close()
        Base.metadata.drop_all(bind=test_engine)


@pytest.fixture
def s3_bucket() -> Generator[str, None, None]:
    """Mock AWS S3 with moto and create the test bucket."""
    get_settings.cache_clear()
    get_s3_client.cache_clear()
    with mock_aws():
        bucket = "test-poezii-bucket"
        get_s3_client().create_bucket(
            Bucket=bucket,
            CreateBucketConfiguration={"LocationConstraint": "eu-north-1"},
        )
        yield bucket
    get_s3_client.cache_clear()


@pytest.fixture
def client(db_session: Session, s3_bucket: str) -> Generator[TestClient, None, None]:
    """Return a FastAPI TestClient wired to test PostgreSQL and mocked S3."""

    def override_get_db() -> Generator[Session, None, None]:
        yield db_session

    app.dependency_overrides[get_db] = override_get_db
    with TestClient(app) as test_client:
        yield test_client
    app.dependency_overrides.clear()
