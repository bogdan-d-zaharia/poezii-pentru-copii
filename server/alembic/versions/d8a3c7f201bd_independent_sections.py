"""Version sections independently and preserve existing poem assignments."""
from alembic import op
import sqlalchemy as sa

revision = "d8a3c7f201bd"
down_revision = "86c475b0a321"
branch_labels = None
depends_on = None


def upgrade() -> None:
    op.create_table(
        "sections_version",
        sa.Column("id", sa.Integer, primary_key=True, autoincrement=False),
        sa.Column("version", sa.Integer, nullable=False),
        sa.CheckConstraint("id = 1"),
    )
    op.execute("INSERT INTO sections_version VALUES (1, CASE WHEN EXISTS (SELECT 1 FROM sections) THEN 1 ELSE 0 END)")
    op.create_table(
        "section_poems",
        sa.Column("section_id", sa.Integer, sa.ForeignKey("sections.id", ondelete="CASCADE"), primary_key=True),
        sa.Column("poem_id", sa.Integer, sa.ForeignKey("poem_headers.id"), primary_key=True),
        sa.Column("order_index", sa.Integer, nullable=False),
    )
    op.execute("""
        INSERT INTO section_poems (section_id, poem_id, order_index)
        SELECT section_id, id, row_number() OVER (PARTITION BY section_id ORDER BY poem_key) - 1
        FROM poem_headers WHERE section_id IS NOT NULL
    """)
    op.drop_column("poem_headers", "section_id")


def downgrade() -> None:
    if op.get_bind().scalar(sa.text("SELECT EXISTS (SELECT 1 FROM section_poems GROUP BY poem_id HAVING count(*) > 1)")):
        raise ValueError("Resolve multiple section memberships before downgrading.")
    op.add_column("poem_headers", sa.Column("section_id", sa.Integer, sa.ForeignKey("sections.id", ondelete="SET NULL")))
    op.execute("UPDATE poem_headers h SET section_id = sp.section_id FROM section_poems sp WHERE h.id = sp.poem_id")
    op.drop_table("section_poems")
    op.drop_table("sections_version")
