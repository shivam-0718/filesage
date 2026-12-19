package in.shivamvyas.filesage.dao;

import in.shivamvyas.filesage.ingestion.parser.FileType;
import java.time.OffsetDateTime;
import java.util.UUID;

public record DocumentRow(
        UUID id,
        UUID ownerId,
        String filename,
        FileType fileType,
        long sizeBytes,
        String checksum,
        DocumentStatus status,
        String errorMessage,
        String embeddingModel,
        int chunkCount,
        OffsetDateTime createdAt,
        OffsetDateTime uploadedAt) {}
