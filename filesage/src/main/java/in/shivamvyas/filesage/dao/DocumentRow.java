package in.shivamvyas.filesage.dao;

import in.shivamvyas.filesage.ingestion.parser.FileType;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * One row of the {@code documents} table, exactly as stored.
 *
 * <p>Used only between the DAO and the service. The API never returns it directly;
 * the service maps it to a response DTO, so database columns can change without
 * breaking the API.
 *
 * @param id             document id
 * @param ownerId        owning user; {@code null} until Spring Security is added (shared document)
 * @param filename       original upload filename
 * @param fileType       file type detected from the extension
 * @param sizeBytes      file size in bytes
 * @param checksum       SHA-256 hex (64 chars) of the content, used to detect duplicate uploads
 * @param status         ingestion lifecycle state
 * @param errorMessage   reason for failure; only set when {@code status} is {@code FAILED}
 * @param embeddingModel vector table holding this document's embeddings, e.g. {@code emb_openai_te3small_1536}
 * @param chunkCount     number of chunks stored for this document
 * @param createdAt      when the document was uploaded
 * @param updatedAt      when the row last changed (for example a status update)
 */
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
        OffsetDateTime updatedAt) {}
