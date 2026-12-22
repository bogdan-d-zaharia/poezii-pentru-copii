# Poezii Pentru Copii — Backend API

Backend service built with **FastAPI**, **PostgreSQL**, **SQLAlchemy 2.0 + Alembic**, **AWS S3 (`boto3`)**, and **Docker Compose**.

## Architecture

- **PostgreSQL** stores sections (`sections`), poem cover metadata (`poem_headers`), poem text (`poem_contents`), and per-voice audio metadata + verse timestamps (`poem_audios`).
- **AWS S3** (private bucket) stores audio recordings (`audio/<poem_key>/<voice_id>.mp3`) and images (`images/<poem_key>/...`).
- **FastAPI** serves metadata and generates short-lived **Presigned URLs** so the mobile app downloads media directly from S3 and caches it locally by `version`.

## Local Setup

1. Copy the environment template and fill in your AWS S3 credentials and bucket name:
   ```powershell
   cp .env.example .env
   ```
2. Start PostgreSQL and the API:
   ```powershell
   docker compose up -d --build
   ```
3. Run database migrations:
   ```powershell
   docker compose exec -T api alembic upgrade head
   ```
4. Open Swagger UI at `http://localhost:8000/docs` or check `GET http://localhost:8000/health`.

## Adding or Updating Poems

Each poem lives in `content/poems/<poem_key>/` with a `poem.json` manifest (tracked in Git) and local media files (ignored in `.gitignore`, stored in S3):

```text
content/poems/iarna/
├── poem.json
├── antonia.mp3
└── adam.mp3
```

Minimal `poem.json` example:

```json
{
  "poem_key": "iarna",
  "title": "Iarna",
  "author": null,
  "cover_file": "cover.webp",
  "background_file": "bg.webp",
  "language": "ro",
  "poem": "Vers 1\nVers 2",
  "audios": [
    {
      "voice_id": "antonia",
      "file": "antonia.mp3",
      "verse_end_ms": [2050, 4070]
    }
  ]
}
```

Ingest poems and then sections from the content directory:

```powershell
docker compose cp content api:/tmp/content
docker compose exec -T api python scripts/ingest.py /tmp/content
```

To run either step separately, pass a poem folder or its parent to the first command, or the section manifest to the second.

```powershell
docker compose exec -T api python scripts/ingest_poems.py /tmp/content/poems
docker compose exec -T api python scripts/ingest_sections.py /tmp/content/sections.json
```

- Unchanged audio files (same SHA-256) are skipped on S3 upload.
- Any change to metadata, text, audio, `verse_end_ms`, or voice list automatically increments `poem_headers.version`.

`content/sections.json` defines the complete ordered collection. Array positions determine section and poem order. Ingest poems first, then run the sections command when the collection changes. It replaces all memberships atomically, rejects unknown keys and increments the collection version once per change. An empty array clears all sections and preserves poems.

## API Endpoints

- `GET /health` checks liveness.
- `POST /sync` accepts `{}` for initial loading or a version map such as `{"sections_version": 2, "poem_versions": {"iarna": 1}}`. It returns all sections when their version changes, new or updated headers in `poems`, and removed keys with their client versions in `deleted.poems`. Unchanged groups are omitted. Android searches the saved headers locally.
- `GET /poems/{poem_key}` — full poem text, signed background URL, and voice list with signed audio URLs + `verse_end_ms`

## Production Deployment (VPS + Host Nginx + SSL)

1. Install Docker (`curl -fsSL https://get.docker.com | sh`) and clone the repository onto your VPS.
2. Create `server/.env` from `.env.example` with a strong `POSTGRES_PASSWORD` (matching `DATABASE_URL`) and AWS credentials.
3. Build and start the production stack (`postgres` private, `api` bound to `127.0.0.1:8000`) and run migrations:
   ```bash
   cd server
   docker compose -f docker-compose.prod.yml up -d --build
   docker compose -f docker-compose.prod.yml exec -T api alembic upgrade head
   ```
4. Configure the host Nginx reverse proxy and issue a Let's Encrypt SSL certificate:
   ```bash
   sudo cp nginx/poezii.conf /etc/nginx/sites-available/poezii
   sudo ln -s /etc/nginx/sites-available/poezii /etc/nginx/sites-enabled/poezii
   sudo nginx -t && sudo systemctl reload nginx
   sudo certbot --nginx -d poezii-pentru-copii.duckdns.org
   ```
