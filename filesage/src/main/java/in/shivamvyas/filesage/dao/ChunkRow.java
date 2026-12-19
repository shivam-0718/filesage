package in.shivamvyas.filesage.dao;

import java.util.UUID;

public record ChunkRow(
        UUID id,
        UUID documentId,
        int chunkIndex,
        String content,
        String metadataJson) {}
