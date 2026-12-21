"""Allow distinct recordings for the same poem and voice."""
from alembic import op

revision = "86c475b0a321"
down_revision = "6ef37f09e266"
branch_labels = None
depends_on = None


def upgrade() -> None:
    op.drop_constraint("uq_poem_voice", "poem_audios", type_="unique")
    op.create_unique_constraint(
        "uq_poem_voice_sha256", "poem_audios", ["header_id", "voice_id", "sha256"]
    )


def downgrade() -> None:
    op.drop_constraint("uq_poem_voice_sha256", "poem_audios", type_="unique")
    op.create_unique_constraint("uq_poem_voice", "poem_audios", ["header_id", "voice_id"])
