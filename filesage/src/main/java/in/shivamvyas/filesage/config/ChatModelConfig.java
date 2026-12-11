package in.shivamvyas.filesage.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatModelConfig {
    private final FileSageProperties properties;

    public ChatModelConfig(FileSageProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnProperty(name = "filesage.chat.provider", havingValue = "openai")
    public ChatModel openAiChatModel() {
        String apiKey = properties.getOpenai().getApiKey();
        if(apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OPENAI_API_KEY is not set (required when filesage.chat.provider=openai)");
        }

        FileSageProperties.Chat chat = properties.getChat();

        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName(chat.getModel())
                .timeout(chat.getTimeout())
                .maxRetries(chat.getMaxRetries())
                .logRequests(false)
                .logResponses(false)
                .build();
    }
}
