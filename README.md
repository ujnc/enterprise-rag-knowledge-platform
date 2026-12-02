# Enterprise RAG Knowledge Platform

Java 17 + Spring Boot + Spring AI portfolio demo for document ingestion, chunking, pgvector semantic retrieval, and grounded LLM responses.

## Architecture
- POST /api/knowledge/documents splits plain text into 900-character chunks.
- Spring AI creates embeddings and stores chunks in PostgreSQL/pgvector.
- POST /api/knowledge/ask retrieves the four closest chunks and sends them to the chat model.
- The system prompt requires answers to stay within retrieved context.

## Run
Requirements: Java 17, Maven, Docker, and an OpenAI API key.

```bash
docker compose up -d
export OPENAI_API_KEY="your-key"
mvn spring-boot:run
```

Ingest:
```bash
curl -X POST http://localhost:8080/api/knowledge/documents -H 'Content-Type: application/json' -d '{"title":"Demo policy","text":"Support is available Monday through Friday, 9 AM to 5 PM."}'
```

Ask:
```bash
curl -X POST http://localhost:8080/api/knowledge/ask -H 'Content-Type: application/json' -d '{"question":"When is support available?"}'
```

Configure `OPENAI_API_KEY`, optional `OPENAI_CHAT_MODEL`, `OPENAI_EMBEDDING_MODEL`, and database environment variables. Never commit secrets.

Next enhancements: PDF extraction, overlapping chunks, document access control, citations, async ingestion, and evaluation datasets.

**Disclaimer:** Educational demo with synthetic text only. Do not submit confidential or personal data.