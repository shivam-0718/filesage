package in.shivamvyas.filesage.ingestion.parser;

import java.util.List;

/**
 * The result of parsing one uploaded file: its text, split into sections.
 *
 * <p>This is FileSage's own type, so library types such as LangChain4j's {@code Document}
 * never leak beyond the parsers.
 *
 * @param sections the file's sections in reading order (one for TXT, one per page for PDF)
 */
public record ParsedDocument(List<ParsedSection> sections) {}
