package in.shivamvyas.filesage.ingestion.parser;

import java.io.InputStream;

/**
 * Contract for reading one kind of file into a {@link ParsedDocument}.
 *
 * <p>Each implementation is a Spring bean. The parser registry collects all of them and
 * picks one by {@link #type()}, so supporting a new file type means adding one class,
 * with no change to the ingestion service (open/closed principle).
 */
public interface FileParser {

    /**
     * @return the file type this parser handles, e.g. {@link FileType#TXT}
     */
    FileType type();

    /**
     * Reads the file and extracts its text.
     *
     * @param input the file content; the caller opens and closes the stream
     * @return the parsed text, split into sections
     */
    ParsedDocument parse(InputStream input);
}