package in.shivamvyas.filesage.exception;

public class UnsupportedFileTypeException extends RuntimeException {
    public UnsupportedFileTypeException(String filename) {
        super("Unsupported file type: " + filename + ". Allowed file types: .pdf, .txt, .xlsx, .docx");
    }
}
