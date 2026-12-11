package in.shivamvyas.filesage.api.advice;

import dev.langchain4j.exception.AuthenticationException;
import dev.langchain4j.exception.TimeoutException;
import in.shivamvyas.filesage.exception.DocumentNotFoundException;
import in.shivamvyas.filesage.exception.ModelUnavailableException;
import in.shivamvyas.filesage.exception.UnsupportedFileTypeException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Proves that GlobalExceptionHandler maps each exception to the right status, errorCode and safe message.
 * A test-only controller throws the exceptions, so no real endpoints, database or OpenAI calls are needed.
 */
@WebMvcTest(controllers = GlobalExceptionHandlerTest.ThrowingController.class)
@Import(GlobalExceptionHandlerTest.ThrowingController.class)
class GlobalExceptionHandlerTest {

    private static final UUID DOCUMENT_ID = UUID.fromString("3f2a1b7c-0000-4000-8000-000000000001");

    @Autowired
    private MockMvc mockMvc;

    @RestController
    static class ThrowingController {

        @GetMapping("/test/not-found")
        void notFound() {
            throw new DocumentNotFoundException(DOCUMENT_ID);
        }

        @GetMapping("/test/unsupported-type")
        void unsupportedType() {
            throw new UnsupportedFileTypeException("photo.png");
        }

        @GetMapping("/test/model-unavailable")
        void modelUnavailable() {
            throw new ModelUnavailableException("Agent timed out", new RuntimeException("timeout"));
        }

        @GetMapping("/test/langchain4j-timeout")
        void langchain4jTimeout() {
            throw new TimeoutException("OpenAI request timed out");
        }

        @GetMapping("/test/bad-api-key")
        void badApiKey() {
            throw new AuthenticationException("Incorrect API key provided: sk-secret");
        }

        @GetMapping("/test/unexpected")
        void unexpected() {
            throw new IllegalStateException("SQL error at /internal/path");
        }
    }

    @Test
    void documentNotFound_returns404WithMessage() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Document not found"))
                .andExpect(jsonPath("$.detail").value("Document not found: " + DOCUMENT_ID))
                .andExpect(jsonPath("$.errorCode").value("DOCUMENT_NOT_FOUND"))
                .andExpect(jsonPath("$.timestamp").value(notNullValue()));
    }

    @Test
    void unsupportedFileType_returns400() throws Exception {
        mockMvc.perform(get("/test/unsupported-type"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_DOCUMENT"))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("photo.png")));
    }

    @Test
    void modelUnavailable_returns503WithGenericMessage() throws Exception {
        mockMvc.perform(get("/test/model-unavailable"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.errorCode").value("MODEL_UNAVAILABLE"));
    }

    @Test
    void langchain4jRetriableException_returns503() throws Exception {
        mockMvc.perform(get("/test/langchain4j-timeout"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.errorCode").value("MODEL_UNAVAILABLE"));
    }

    @Test
    void badApiKey_returns503AndDoesNotLeakProviderMessage() throws Exception {
        mockMvc.perform(get("/test/bad-api-key"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.errorCode").value("MODEL_MISCONFIGURED"))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("sk-secret"))));
    }

    @Test
    void unexpectedException_returns500WithoutInternals() throws Exception {
        mockMvc.perform(get("/test/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.detail").value("Something went wrong. Please try again."));
    }

    @Test
    void springBuiltInError_getsErrorCodeAndTimestampFromOverride() throws Exception {
        // POST to a GET-only endpoint: Spring's base handler builds the 405, our createResponseEntity override enriches it
        mockMvc.perform(post("/test/not-found"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.errorCode").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.timestamp").value(notNullValue()));
    }
}
