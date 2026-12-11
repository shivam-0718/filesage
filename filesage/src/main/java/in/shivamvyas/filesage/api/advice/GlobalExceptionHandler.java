package in.shivamvyas.filesage.api.advice;

import dev.langchain4j.exception.AuthenticationException;
import dev.langchain4j.exception.ModelNotFoundException;
import dev.langchain4j.exception.RetriableException;
import in.shivamvyas.filesage.exception.DocumentNotFoundException;
import in.shivamvyas.filesage.exception.InvalidDocumentException;
import in.shivamvyas.filesage.exception.ModelUnavailableException;
import in.shivamvyas.filesage.exception.UnsupportedFileTypeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import java.time.Instant;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final String MODEL_UNAVAILABLE_MESSAGE = "The AI model is temporarily unavailable. Please try again later.";
    private static final String MODEL_MISCONFIGURED_MESSAGE = "The AI model is not available right now.";
    private static final String INTERNAL_ERROR_MESSAGE = "Something went wrong. Please try again.";

    @ExceptionHandler(DocumentNotFoundException.class)
    public ProblemDetail handleDocumentNotFound(DocumentNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Document not found", ex.getMessage(), "DOCUMENT_NOT_FOUND");
    }

    @ExceptionHandler({UnsupportedFileTypeException.class, InvalidDocumentException.class})
    public ProblemDetail handleBadDocument(RuntimeException ex) {
        log.warn("Rejected document: {}", ex.getMessage());
        return problem(HttpStatus.BAD_REQUEST, "Invalid document", ex.getMessage(), "INVALID_DOCUMENT");
    }

    @ExceptionHandler({ModelUnavailableException.class, RetriableException.class})
    public ProblemDetail handleModelUnavailable(RuntimeException ex) {
        log.warn("AI model unavailable: {}", ex.getMessage());
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "AI model unavailable", MODEL_UNAVAILABLE_MESSAGE, "MODEL_UNAVAILABLE");
    }

    @ExceptionHandler({ModelNotFoundException.class, AuthenticationException.class})
    public ProblemDetail handleModelMisconfiguration(RuntimeException ex) {
        log.error("AI model misconfigured (check API key / model name)", ex);
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "AI model unavailable", MODEL_MISCONFIGURED_MESSAGE, "MODEL_MISCONFIGURED");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error", INTERNAL_ERROR_MESSAGE, "INTERNAL_ERROR");
    }

    @Override
    protected ResponseEntity<Object> createResponseEntity(Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        if (body instanceof ProblemDetail problemDetail) {
            problemDetail.setProperty("errorCode", switch (statusCode.value()) {
                case 400 -> "BAD_REQUEST";
                case 404 -> "NOT_FOUND";
                case 405 -> "METHOD_NOT_ALLOWED";
                case 413 -> "FILE_TOO_LARGE";
                default -> "REQUEST_ERROR";
            });
            problemDetail.setProperty("timestamp", Instant.now());
        }
        return super.createResponseEntity(body, headers, statusCode, request);
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail, String errorCode) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(title);
        problemDetail.setProperty("errorCode", errorCode);
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }
}
