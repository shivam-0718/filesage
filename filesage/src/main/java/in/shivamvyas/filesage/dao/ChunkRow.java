package in.shivamvyas.filesage.dao;

import java.util.UUID;

/**
 * One row of the {@code document_chunks} table: a piece of a document's text.
 *
 * <p>The same {@code id} is used as the embedding id in the vector table, so a chunk
 * and its vector can be matched directly, without a mapping table.
 *
 * @param id           chunk id, equal to its embedding id in the vector store
 * @param documentId   document this chunk belongs to
 * @param chunkIndex   position of the chunk inside the document, starting at 0
 * @param content      chunk text; also indexed for keyword (full-text) search
 * @param metadataJson extra details as a JSON string, e.g. {@code {"page":3}}; stored as JSONB
 */
public record ChunkRow(
        UUID id,
        UUID documentId,
        int chunkIndex,
        String content,
        String metadataJson) {}
