import os
import sys
import urllib.error
import urllib.request
import boto3
from botocore.config import Config
from dotenv import load_dotenv


def get_required_env(name: str) -> str:
    """Read a required environment variable or exit with a clear message."""
    value = os.getenv(name, "").strip()
    if not value or value.startswith("your-"):
        print(f"Lipseste sau nu e completata variabila {name} in server/.env")
        sys.exit(1)
    return value


def main() -> None:
    """Upload a test object to S3 and print a temporary Presigned URL."""
    load_dotenv()

    bucket = get_required_env("S3_BUCKET_NAME")
    region = os.getenv("AWS_REGION", "eu-north-1").strip()
    get_required_env("AWS_ACCESS_KEY_ID")
    get_required_env("AWS_SECRET_ACCESS_KEY")

    s3 = boto3.client(
        "s3",
        region_name=region,
        endpoint_url=f"https://s3.{region}.amazonaws.com",
        config=Config(signature_version="s3v4", s3={"addressing_style": "virtual"}),
    )

    key = "test/hello-poezii.txt"
    payload = b"Test upload boto3 pentru Poezii Pentru Copii!"

    print(f"1. Urc fisierul test '{key}' in bucket-ul '{bucket}' ({region})...")
    s3.put_object(Bucket=bucket, Key=key, Body=payload, ContentType="text/plain")
    print("   Upload reusit!")

    print("2. Generez Presigned URL (valabil 15 minute)...")
    url = s3.generate_presigned_url(
        "get_object",
        Params={"Bucket": bucket, "Key": key},
        ExpiresIn=900,
    )

    print("3. Verific descarcarea prin Presigned URL...")
    try:
        with urllib.request.urlopen(url, timeout=15) as resp:
            body = resp.read().decode("utf-8")
            print(f"   Status HTTP: {resp.status} | Continut: {body}")
    except urllib.error.HTTPError as exc:
        print(f"   Eroare HTTP {exc.code}: {exc.read().decode('utf-8', errors='replace')}")
        sys.exit(1)

    print(f"\n   Link pentru browser:\n   {url}")


if __name__ == "__main__":
    main()
