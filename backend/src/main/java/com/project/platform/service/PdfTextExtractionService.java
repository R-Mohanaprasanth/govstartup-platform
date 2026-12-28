package com.project.platform.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PdfTextExtractionService {

    private static final int MAX_EXTRACTED_CHARACTERS = 100_000;

    private final DocumentStorageService documentStorageService;

    public PdfTextExtractionService(
            DocumentStorageService documentStorageService) {
        this.documentStorageService = documentStorageService;
    }

    public ExtractionResult extract(String storageKey) {

        if (storageKey == null || storageKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Document storage key is required.");
        }

        Path filePath =
                documentStorageService.resolveStoragePath(storageKey);

        if (!Files.isRegularFile(filePath)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Stored PDF document was not found.");
        }

        String fileName = filePath.getFileName()
                .toString()
                .toLowerCase(Locale.ROOT);

        if (!fileName.endsWith(".pdf")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only PDF documents can be processed by this service.");
        }

        try (PDDocument document = Loader.loadPDF(filePath.toFile())) {

            int pageCount = document.getNumberOfPages();

            String extractedText =
                    new PDFTextStripper().getText(document);

            if (extractedText == null) {
                extractedText = "";
            }

            extractedText = extractedText
                    .replace("\u0000", "")
                    .trim();

            boolean textDetected = !extractedText.isBlank();

            if (extractedText.length() > MAX_EXTRACTED_CHARACTERS) {
                extractedText = extractedText.substring(
                        0, MAX_EXTRACTED_CHARACTERS);
            }

            boolean ocrRequired = !textDetected;

            String message = ocrRequired
                    ? "No selectable text was found. OCR processing is required."
                    : "PDF text extracted successfully.";

            return new ExtractionResult(
                    extractedText,
                    pageCount,
                    textDetected,
                    ocrRequired,
                    message);

        } catch (InvalidPasswordException exception) {

            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "The PDF is password-protected and cannot be processed.",
                    exception);

        } catch (IOException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read the PDF document.",
                    exception);
        }
    }

    public record ExtractionResult(
            String extractedText,
            int pageCount,
            boolean textDetected,
            boolean ocrRequired,
            String message) {
    }
}