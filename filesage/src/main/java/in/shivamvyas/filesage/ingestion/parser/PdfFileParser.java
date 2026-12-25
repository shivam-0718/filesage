package in.shivamvyas.filesage.ingestion.parser;

import in.shivamvyas.filesage.exception.InvalidDocumentException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Parser for PDF files that keeps page numbers.
 *
 * <p>Uses Apache PDFBox directly and extracts the text page by page, so every section
 * carries {@code {"page": n}} metadata and answers can cite the page. LangChain4j's
 * {@code ApachePdfBoxDocumentParser} is not used because it returns the whole PDF as one
 * block of text and loses the page numbers.
 *
 * <p>Blank pages (covers, or scanned pages without a text layer) are skipped. If no page has
 * text, the parser registry rejects the file.
 */
@Component
public class PdfFileParser implements FileParser{
    @Override
    public FileType type() {
        return FileType.PDF;
    }

    /**
     * Extracts the text of each page as its own section.
     *
     * @param input the PDF content; the caller opens and closes the stream
     * @return one section per non-blank page, with {@code page} metadata (1-based)
     * @throws InvalidDocumentException if the PDF is password-protected or cannot be read
     */
    @Override
    public ParsedDocument parse(InputStream input) {
        // using try with resources, as PDF document can hold memory and temp files, which should be closed.
        try (PDDocument pdf = Loader.loadPDF(input.readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            List<ParsedSection> sections = new ArrayList<>();

            for(int page = 1; page <= pdf.getNumberOfPages(); page++) {
                stripper.setStartPage(page);
                stripper.setEndPage(page);
                String text = stripper.getText(pdf);
                if(!text.isBlank()) {
                    sections.add(new ParsedSection(text, Map.of("page", page)));
                }
            }

            return new ParsedDocument(sections);
        } catch (InvalidPasswordException e) {
            throw new InvalidDocumentException("PDF is password protected", e);
        } catch (IOException e) {
            throw new InvalidDocumentException("File is not a readable PDF", e);
        }
    }
}
