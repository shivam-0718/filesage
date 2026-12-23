package in.shivamvyas.filesage.ingestion.parser;

import java.util.Map;

/**
 * One piece of a parsed file: the whole text of a TXT file, one PDF page,
 * or (later) a group of spreadsheet rows.
 *
 * <p>The metadata travels with the text into every chunk made from this section,
 * so an answer can cite where a fact came from (for example "page 3").
 *
 * @param text     the extracted text of this section
 * @param metadata location details, e.g. {@code {"page": 3}}; empty when there are none
 */
public record ParsedSection(
        String text,
        Map<String, Object> metadata
) {}
