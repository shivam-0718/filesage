package in.shivamvyas.filesage.health;

import in.shivamvyas.filesage.config.FileSageProperties;
import org.springframework.boot.health.contributor.AbstractHealthIndicator;
import org.springframework.boot.health.contributor.Health;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class EmbeddingStoreHealthIndicator extends AbstractHealthIndicator {
    // pgvector stores the dimension of vector(n) as the column's type modifier
    private static final String DIMENSION_SQL = """
              SELECT a.atttypmod
              FROM pg_attribute a
              WHERE a.attrelid = to_regclass(?)
                AND a.attname = 'embedding'
                AND NOT a.attisdropped
              """;

    private final JdbcTemplate jdbcTemplate;
    private final FileSageProperties properties;

    public EmbeddingStoreHealthIndicator(JdbcTemplate jdbcTemplate, FileSageProperties properties) {
        super("Embedding Store Health Check failed!");
        this.jdbcTemplate = jdbcTemplate;
        this.properties = properties;
    }

    @Override
    protected void doHealthCheck(Health.Builder builder) throws Exception {
        FileSageProperties.Embedding embedding = properties.getEmbedding();
        String table = embedding.getTable();
        int expectedDimension = embedding.getDimension();

        builder.withDetail("table", table).withDetail("expectedDimension", expectedDimension);

        List<Integer> result = jdbcTemplate.queryForList(DIMENSION_SQL, Integer.class, table);
        if(result.isEmpty()) {
            builder.down().withDetail("reason", "Vector table not found");
            return;
        }

        int actualDimension = result.getFirst();
        builder.withDetail("dimension", actualDimension);

        if(actualDimension != expectedDimension) {
            builder.down().withDetail("reason", "Dimension mismatch: table and configured model differ");
        } else {
            builder.up();
        }
    }
}
