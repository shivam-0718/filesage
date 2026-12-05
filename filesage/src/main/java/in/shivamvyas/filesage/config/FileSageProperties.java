package in.shivamvyas.filesage.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import java.time.Duration;

@Validated
@Getter
@Setter
@ConfigurationProperties("filesage")
public class FileSageProperties {
    @Valid
    @NotNull
    private OpenAi openai = new OpenAi();

    @Valid
    @NotNull
    private Chat chat = new Chat();

    @Valid
    @NotNull
    private Embedding embedding = new Embedding();

    @Getter
    @Setter
    public static class Chat {
        @NotNull
        private ChatProvider provider;

        @NotBlank
        private String model;

        @NotNull
        private Duration timeout;

        @PositiveOrZero
        private int maxRetries;
    }

    @Getter
    @Setter
    public static class OpenAi{
        private String apiKey;

        @Override
        public String toString() {
            return "OpenAi{apiKey=" + (apiKey == null || apiKey.isBlank() ? "<missing>" : "************") + "}";
        }
    }

    @Getter
    @Setter
    public static class Embedding{
        @NotBlank
        private String model;

        @NotNull
        private Duration timeout;

        @PositiveOrZero
        private int maxRetries;

        @NotNull
        private EmbeddingProvider provider;

        @Positive
        private int dimension;

        @NotBlank @Pattern(regexp = "^[a-z_][a-z0-9_]{0,62}$")
        private String table;
    }
}
