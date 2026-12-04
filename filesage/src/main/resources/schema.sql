-- FileSage schema. Runs on every startup (spring.sql.init.mode=always), so every statement is idempotent.
-- Vector tables (e.g. emb_openai_te3small_1536) are NOT here: PgVectorEmbeddingStore creates one per embedding model.

-- pgvector extension (also needed by Testcontainers)
CREATE EXTENSION IF NOT EXISTS vector;

-- documents: one row per uploaded file, with its ingestion status and the embedding model that indexed it
CREATE TABLE IF NOT EXISTS documents (
    id              UUID         PRIMARY KEY,
    owner_id        UUID         NULL,
    filename        TEXT         NOT NULL,
    file_type       VARCHAR(10)  NOT NULL CHECK (file_type IN ('TXT', 'PDF', 'DOCX', 'XLSX')),
    size_bytes      BIGINT       NOT NULL,
    checksum        CHAR(64)     NOT NULL,
    status          VARCHAR(16)  NOT NULL DEFAULT 'PROCESSING'
                                 CHECK (status IN ('PROCESSING', 'READY', 'FAILED')),
    error_message   TEXT         NULL,
    embedding_model VARCHAR(64)  NOT NULL,
    chunk_count     INT          NOT NULL DEFAULT 0,
    summary         JSONB        NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_documents_owner_checksum UNIQUE NULLS NOT DISTINCT (owner_id, checksum)
);

-- Only one READY document per filename per owner (partial, so a replacement can be PROCESSING alongside the old one)
CREATE UNIQUE INDEX IF NOT EXISTS uq_documents_owner_filename_ready
    ON documents (COALESCE(owner_id, '00000000-0000-0000-0000-000000000000'::uuid), filename)
    WHERE status = 'READY';

-- document_chunks: the text of every embedded chunk (id = embedding id), with a generated tsvector for keyword search
CREATE TABLE IF NOT EXISTS document_chunks (
    id          UUID      PRIMARY KEY,
    document_id UUID      NOT NULL REFERENCES documents (id) ON DELETE CASCADE,
    chunk_index INT       NOT NULL,
    content     TEXT      NOT NULL,
    metadata    JSONB     NOT NULL DEFAULT '{}'::jsonb,
    content_tsv TSVECTOR  GENERATED ALWAYS AS (to_tsvector('english', content)) STORED,
    CONSTRAINT uq_chunks_document_index UNIQUE (document_id, chunk_index)
);

CREATE INDEX IF NOT EXISTS idx_chunks_content_tsv ON document_chunks USING GIN (content_tsv);
CREATE INDEX IF NOT EXISTS idx_chunks_document_id ON document_chunks (document_id);

-- spreadsheet_sheets: one row per XLSX sheet; headers are the allow-list for querySpreadsheet column names
CREATE TABLE IF NOT EXISTS spreadsheet_sheets (
    id          UUID  PRIMARY KEY,
    document_id UUID  NOT NULL REFERENCES documents (id) ON DELETE CASCADE,
    sheet_name  TEXT  NOT NULL,
    headers     JSONB NOT NULL,
    row_count   INT   NOT NULL DEFAULT 0,
    CONSTRAINT uq_sheets_document_name UNIQUE (document_id, sheet_name)
);

-- spreadsheet_rows: raw XLSX rows as JSONB keyed by header (numbers as JSON numbers) for exact SQL queries
CREATE TABLE IF NOT EXISTS spreadsheet_rows (
    id         BIGSERIAL PRIMARY KEY,
    sheet_id   UUID      NOT NULL REFERENCES spreadsheet_sheets (id) ON DELETE CASCADE,
    row_number INT       NOT NULL,
    data       JSONB     NOT NULL,
    CONSTRAINT uq_rows_sheet_row UNIQUE (sheet_id, row_number)
);

-- jsonb_path_ops GIN speeds up containment filters (data @> '{"Vendor":"Acme"}')
CREATE INDEX IF NOT EXISTS idx_rows_data ON spreadsheet_rows USING GIN (data jsonb_path_ops);
