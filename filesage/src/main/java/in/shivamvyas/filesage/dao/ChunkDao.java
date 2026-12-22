package in.shivamvyas.filesage.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ChunkDao {
    private static final String INSERT_SQL = """
            INSERT INTO document_chunks (id, document_id, chunk_index, content, metadata)
            VALUES (?, ?, ?, ?, ?::jsonb)""";

    private final JdbcTemplate jdbcTemplate;

    public void saveAll(List<ChunkRow> chunks) {
        List<Object[]> args = chunks.stream()
                .map(chunk -> new Object[]{chunk.id(), chunk.documentId(), chunk.chunkIndex(), chunk.content(), chunk.metadataJson()})
                .toList();

        jdbcTemplate.batchUpdate(INSERT_SQL, args);
    }

    public int countByDocumentId(UUID documentId) {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM document_chunks WHERE document_id = ?", Integer.class, documentId);
        return count == null ? 0 : count;
    }
}
