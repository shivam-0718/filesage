package in.shivamvyas.filesage.ingestion;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Content fingerprints used to detect duplicate uploads.
 *
 * <p>A stateless utility: {@code final} with a private constructor, so it is neither
 * instantiated nor extended.
 */
public final class Checksums {
    private Checksums() {}

    /**
     * Computes the SHA-256 hash of the given bytes.
     *
     * <p>The same content always gives the same value, so a re-upload is detected even
     * when the file is renamed.
     *
     * @param content the raw file bytes
     * @return 64 lowercase hex characters, matching the {@code documents.checksum CHAR(64)} column
     */
    public static String sha256(byte[] content) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(content);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
