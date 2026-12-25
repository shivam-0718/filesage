package in.shivamvyas.filesage.ingestion.parser;

import dev.langchain4j.data.document.BlankDocumentException;
import in.shivamvyas.filesage.exception.InvalidDocumentException;
import in.shivamvyas.filesage.exception.UnsupportedFileTypeException;
import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Picks the right {@link FileParser} for a file type and checks the parse result.
 *
 * <p>Spring injects every {@code FileParser} bean, and the registry indexes them by
 * {@link FileParser#type()}. A new file type therefore needs only a new parser class:
 * no if/else chain and no change here or in the ingestion service.
 *
 * <p>Empty content is checked here once for all file types, so every parser gets the
 * same behaviour: a file without text is rejected with a 400, not stored as an empty document.
 */
@Component
public class DocumentParserRegistry {
    private final Map<FileType, FileParser> parsers = new EnumMap<>(FileType.class); // EnumMap: array indexed by enum ordinal, so no hashing and always iterates in FileType order

    /**
     * Builds the lookup map from all parser beans.
     *
     * @param parserBeans every {@link FileParser} in the Spring context
     * @throws IllegalStateException if two parsers claim the same file type (fails at startup)
     */
    public DocumentParserRegistry(List<FileParser> parserBeans) {
        for(FileParser parser : parserBeans) {
            FileParser previous = parsers.put(parser.type(), parser);
            if (previous != null) {
                throw new IllegalStateException("Two parsers registered for " + parser.type()
                        + ": " + previous.getClass().getSimpleName()
                        + " and " + parser.getClass().getSimpleName());
            }
        }
    }

    /**
     * Parses a file with the parser registered for its type.
     *
     * @param type     the detected file type
     * @param filename original filename, used in error messages
     * @param input    the file content; the caller opens and closes the stream
     * @return the parsed document, with at least one non-blank section
     * @throws UnsupportedFileTypeException if no parser exists for the type (DOCX and XLSX until M2)
     * @throws InvalidDocumentException     if the file contains no extractable text
     */
    public ParsedDocument parse(FileType type, String filename, InputStream input) {
        FileParser parser = parsers.get(type);
        if (parser == null) {
            throw new UnsupportedFileTypeException(filename);
        }

        ParsedDocument document;
        try {
            document = parser.parse(input);
        } catch (BlankDocumentException e) {
            // LangChain4j parsers throw this for empty or whitespace-only files
            throw new InvalidDocumentException(filename + " contains no text", e);
        }

        // allMatch is true for an empty list too, so "no sections" is caught here as well
        boolean noText = document.sections().stream().allMatch(section -> section.text().isBlank());
        if (noText) {
            throw new InvalidDocumentException(filename + " contains no extractable text (scanned PDF?)");
        }
        return document;
    }
}
