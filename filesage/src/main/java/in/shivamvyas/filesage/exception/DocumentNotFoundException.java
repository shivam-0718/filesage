package in.shivamvyas.filesage.exception;

import java.util.UUID;

public class DocumentNotFoundException extends RuntimeException {
    public DocumentNotFoundException(UUID id) {
        super("Document not found: " + id);
    }

    public DocumentNotFoundException(String filename) {
        super("Document not found: " + filename);
    }
}
