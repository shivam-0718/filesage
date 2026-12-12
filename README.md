# FileSage

An agentic document assistant built with **Spring Boot 4** and **LangChain4j**. Upload PDFs, Word files, spreadsheets and text files, then ask questions. An LLM agent decides which tools to call (search everything, search inside one file, list documents, or run an exact SQL query over spreadsheet rows), and every answer cites its sources and shows which tools were used.

> **Status:** work in progress. The backend foundation (configuration, model beans, database, error handling, health check) is in place; ingestion, search and the agent are being built next. A **frontend** will be added to this repository later, once the backend is complete.

## Repository structure

| Folder | What it contains | Status |
|---|---|---|
| [`filesage/`](filesage/) | Backend: Spring Boot 4 + LangChain4j REST API, PostgreSQL + pgvector | In progress ([backend README](filesage/README.md)) |
| `frontend/` | Web UI for uploading documents and chatting with the agent | Planned, after the backend |

## The problem

Team knowledge is scattered across PDFs, Word files and spreadsheets. Finding one answer means opening many files, and spreadsheet questions ("total Q3 spend for vendor X") need **exact numbers**, not a guess from text that merely looks similar.

## How FileSage solves it

- **Multi-format ingestion:** TXT, PDF, DOCX and XLSX through a parser registry. Spreadsheets are stored twice: as text chunks for search, and as raw rows (JSONB) for exact SQL.
- **Hybrid search:** pgvector similarity + PostgreSQL full-text search, merged with Reciprocal Rank Fusion (k = 60).
- **An agent, not a fixed pipeline:** the LLM chooses between tools, for example vector search for "summarise the policy" and SQL for "total Q3 spend for vendor X".
- **Trustworthy answers:** citations come from what the tools actually returned; the response shows tool calls and token usage with an estimated cost.
- **Pluggable models:** chat and embedding providers are chosen in `application.properties`, never hardcoded.

## Architecture

```mermaid
flowchart LR
    UI[Frontend - planned] -.->|REST| API
    Client[Postman / MCP client] -->|REST| API[api: controllers + DTOs]
    API --> Ingestion[ingestion: parser registry, chunking]
    API --> Agent[agent: AI service + limits + trace]
    Agent --> Tools[tools: 5 @Tool methods]
    Tools --> Search[search: hybrid search + RRF]
    Tools --> Sheets[spreadsheet SQL: validated + parameterised]
    Ingestion --> Embed[EmbeddingModel: OpenAI text-embedding-3-small]
    Search --> Embed
    Agent --> Chat[ChatModel: OpenAI / local Gemma via Ollama]
    Ingestion --> DB[(PostgreSQL 17 + pgvector)]
    Search --> DB
    Sheets --> DB
    Embed --> Store[EmbeddingStore: one vector table per model]
    Store --> DB
```

**Backend layers:** `controller (DTOs) → service (domain logic) → repository (SQL)`. LangChain4j types and database rows never leave the service layer.

| Package | Responsibility |
|---|---|
| `config` | Typed `filesage.*` properties, chat/embedding model and vector store beans |
| `api`, `api.dto`, `api.advice` | REST controllers, request/response records, global error handling (RFC 7807 `ProblemDetail`) |
| `ingestion` | Parsing, chunking, duplicate check, document status |
| `search` | Vector + keyword search, RRF merge |
| `tools`, `agent` | Agent tools, AI service, limits, tool trace, token usage |
| `persistence` | JdbcTemplate repositories |
| `exception`, `health` | Domain exceptions, vector-store health indicator |

## Tech stack

**Backend:** Java 21 · Spring Boot 4.2 · LangChain4j 1.24.1 · PostgreSQL 17 + pgvector · Docker Compose · Testcontainers · OpenAI `gpt-5.4-mini` (chat) and `text-embedding-3-small` (embeddings, 1536 dimensions)

**Frontend:** to be decided when it is built.

## Running the backend locally

**Prerequisites:** JDK 21+, Docker Desktop (running), an OpenAI API key.

1. Go to the backend folder and provide the API key, either as an environment variable `OPENAI_API_KEY`, or in a local `.env` file (git-ignored):
   ```bash
   cd filesage
   cp .env.example .env      # then set OPENAI_API_KEY=...
   ```
2. Start the app. Spring Boot's Docker Compose support starts PostgreSQL + pgvector automatically (host port 5434):
   ```bash
   ./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
   ```
3. Check it's healthy:
   ```bash
   curl http://localhost:8484/filesage/actuator/health
   ```
   Expect `"status": "UP"`, including `db` and `embeddingStore` (vector table and dimension).

**Run the tests** (Docker must be running; Testcontainers starts its own pgvector container):
```bash
./mvnw test
```

## Configuration

All backend settings live under `filesage.*` and are validated at startup, so a bad value stops the app with a clear message.

| Property | Default | Meaning |
|---|---|---|
| `filesage.openai.api-key` | `${OPENAI_API_KEY}` | OpenAI key, from the environment only |
| `filesage.chat.provider` | `openai` | Chat provider (`openai`; `ollama` planned) |
| `filesage.chat.model` | `gpt-5.4-mini` | Chat model name |
| `filesage.chat.timeout` / `max-retries` | `60s` / `2` | Resilience settings for chat calls |
| `filesage.embedding.provider` | `openai` | Embedding provider |
| `filesage.embedding.model` | `text-embedding-3-small` | Embedding model name |
| `filesage.embedding.dimension` | `1536` | Vector size; must match the model and the table |
| `filesage.embedding.table` | `emb_openai_te3small_1536` | One vector table per embedding model |

## API

| Method | Path | Status |
|---|---|---|
| GET | `/actuator/health` | Available |
| POST / GET / PUT / DELETE | `/api/documents` | Planned |
| GET | `/api/search` | Planned |
| POST | `/api/ask`, `/api/ask/stream` (SSE) | Planned |
| — | `/mcp` (Streamable HTTP) | Planned |

Errors use RFC 7807 `application/problem+json` with an extra `errorCode` and `timestamp`.

## Results

_To be filled in with measured results (golden question set: tool choice accuracy, answer quality, latency, cost) once the agent is built._
