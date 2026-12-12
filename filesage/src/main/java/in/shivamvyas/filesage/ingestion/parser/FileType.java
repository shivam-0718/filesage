package in.shivamvyas.filesage.ingestion.parser;

import in.shivamvyas.filesage.exception.UnsupportedFileTypeException;

public enum FileType {
    TXT, PDF, DOCX, XLSX;

    public static FileType fromFilename(String filename) {
        if(filename == null || filename.isBlank()) {
            throw new UnsupportedFileTypeException(String.valueOf(filename));
        }

        int dot = filename.lastIndexOf('.');
        if(dot < 0 || dot == filename.length() - 1) {
            throw new UnsupportedFileTypeException(filename);
        }

        String extension = filename.substring(dot + 1);
        for(FileType type : values()) {
            if(type.name().equalsIgnoreCase(extension)) {
                return type;
            }
        }
        throw new UnsupportedFileTypeException(filename);
    }
}
