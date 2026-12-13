import mimetypes
from functools import lru_cache
from pathlib import Path
import boto3
from botocore.config import Config
from app.config import get_settings


@lru_cache
def get_s3_client():
    """Create a cached S3 client configured for regional virtual-hosted URLs."""
    settings = get_settings()
    return boto3.client(
        "s3",
        region_name=settings.aws_region,
        aws_access_key_id=settings.aws_access_key_id,
        aws_secret_access_key=settings.aws_secret_access_key,
        endpoint_url=f"https://s3.{settings.aws_region}.amazonaws.com",
        config=Config(signature_version="s3v4", s3={"addressing_style": "virtual"}),
    )


def upload_file(local_path: Path, s3_key: str) -> None:
    """Upload a local file to the configured S3 bucket."""
    settings = get_settings()
    content_type, _ = mimetypes.guess_type(local_path.name)
    extra_args = {"ContentType": content_type} if content_type else {}
    get_s3_client().upload_file(
        str(local_path),
        settings.s3_bucket_name,
        s3_key,
        ExtraArgs=extra_args,
    )


def create_presigned_url(s3_key: str, expires_in: int | None = None) -> str:
    """Generate a temporary S3 download URL for a stored object key."""
    settings = get_settings()
    ttl = expires_in or settings.presigned_url_expires_seconds
    return get_s3_client().generate_presigned_url(
        "get_object",
        Params={"Bucket": settings.s3_bucket_name, "Key": s3_key},
        ExpiresIn=ttl,
    )
