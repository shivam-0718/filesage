-- Runs once, when the Postgres data volume is first created.
-- Enables pgvector so the vector column type and similarity search are available.
CREATE EXTENSION IF NOT EXISTS vector;