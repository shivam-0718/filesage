package in.shivamvyas.filesage.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.DefaultMetadataStorageConfig;
import dev.langchain4j.store.embedding.pgvector.MetadataStorageConfig;
import dev.langchain4j.store.embedding.pgvector.MetadataStorageMode;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.List;

@Configuration
public class EmbeddingConfig {
    private final FileSageProperties properties;

    public EmbeddingConfig(FileSageProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnProperty(name = "filesage.embedding.provider", havingValue = "openai")
    public EmbeddingModel openAiEmbeddingModel() {
        String apiKey = properties.getOpenai().getApiKey();

        if(apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OPENAI_API_KEY is not set (required when filesage.embedding.provider=openai)");
        }

        FileSageProperties.Embedding embedding = properties.getEmbedding();

        return OpenAiEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName(embedding.getModel())
                .dimensions(embedding.getDimension())
                .timeout(embedding.getTimeout())
                .maxRetries(embedding.getMaxRetries())
                .build();
    }

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore(DataSource dataSource) {
        FileSageProperties.Embedding embedding = properties.getEmbedding();

        return PgVectorEmbeddingStore.datasourceBuilder()
                .datasource(dataSource)
                .table(embedding.getTable())
                .createTable(true)
                .dimension(embedding.getDimension())
                .metadataStorageConfig(metadataStorageConfig())
                .build();
    }

    private MetadataStorageConfig metadataStorageConfig() {
        return DefaultMetadataStorageConfig.builder()
                .storageMode(MetadataStorageMode.COMBINED_JSONB)
                .columnDefinitions(List.of("metadata JSONB NULL"))
                .build();
    }
}
