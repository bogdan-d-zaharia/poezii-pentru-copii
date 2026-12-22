"""Add verse counts for population by poem ingestion."""
from alembic import op
import sqlalchemy as sa

revision = "f7b248cb9c31"
down_revision = "d8a3c7f201bd"
branch_labels = None
depends_on = None


def upgrade() -> None:
    op.add_column("poem_headers", sa.Column("verse_count", sa.Integer(), nullable=False, server_default="0"))
    op.alter_column("poem_headers", "verse_count", server_default=None)


def downgrade() -> None:
    op.drop_column("poem_headers", "verse_count")
