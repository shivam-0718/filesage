package in.shivamvyas.filesage.dao;

/**
 * Lifecycle of an uploaded document. Stored by name, matching the CHECK constraint in {@code schema.sql}.
 *
 * <ul>
 *   <li>{@code PROCESSING}: saved, while parsing, chunking and embedding run</li>
 *   <li>{@code READY}: fully stored; the only state that search returns</li>
 *   <li>{@code FAILED}: ingestion stopped; {@code error_message} says why</li>
 * </ul>
 */
public enum DocumentStatus {
    PROCESSING, READY, FAILED
}
