package in.shivamvyas.filesage.ingestion.parser;

import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Parser for plain-text ({@code .txt}) files.
 *
 * <p>Wraps LangChain4j's {@link TextDocumentParser} (reads UTF-8) and returns the whole text
 * as a single section without metadata. Reusing the library but returning our own type is
 * the adapter pattern.
 *
 * <p>Note: for an empty or whitespace-only file the LangChain4j parser throws
 * {@code BlankDocumentException}; the parser registry turns that into a 400 error.
 */
@Component
public class TextFileParser implements FileParser {
    private final DocumentParser delegate = new TextDocumentParser();

    @Override
    public FileType type() {
        return FileType.TXT;
    }

    @Override
    public ParsedDocument parse(InputStream input) {
        String text = delegate.parse(input).text();
        return new ParsedDocument(List.of(new ParsedSection(text, Map.of())));
    }
}
