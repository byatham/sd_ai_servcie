package com.sd.ai.vector;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PdfRowParserService {

    private static final Pattern ROW_PATTERN = Pattern.compile(
            "^(\\d+)\\s+" +                            // sl no
                    "([A-Z]+\\s+ZONE)\\s+" +                  // zone
                    "([A-Z]+)\\s+" +                          // division
                    "(.+?)\\s+" +                            // branch name
                    "([A-Z0-9]+)\\s+" +                      // branch code
                    "(.+?)\\s+" +                            // officer/designation text
                    "(?:(\\d{3,5}-\\d{5,10})\\s+)?" +        // optional phone
                    "([\\w.%-]+@[\\w.-]+)$"                  // email
    );

    public List<GrievanceOfficerRow> parseRows(MultipartFile file) {
        List<GrievanceOfficerRow> rows = new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            String[] lines = text.split("\\r?\\n");
            int rowCounter = 1;

            for (String rawLine : lines) {
                String line = rawLine.trim();

                if (line.isEmpty()) {
                    continue;
                }

                // Skip only real headers / footer text
                if (line.equalsIgnoreCase("SL NO ZONE DIVISION BRANCH NAME")
                        || line.equalsIgnoreCase("BRANCH")
                        || line.equalsIgnoreCase("CODE")
                        || line.equalsIgnoreCase("NAME OF BRANCH INCHARGE AND")
                        || line.equalsIgnoreCase("DESIGNATION")
                        || line.equalsIgnoreCase("TEL NO WITH STD CODE EMAIL ID")
                        || line.startsWith("BRANCH GRIEVANCE REDRESSAL OFFICERS")) {
                    continue;
                }

                Matcher matcher = ROW_PATTERN.matcher(line);

                if (!matcher.matches()) {
                    System.out.println("Skipping unmatched line: " + line);
                    continue;
                }

                GrievanceOfficerRow row = new GrievanceOfficerRow();
                row.setRowNo(rowCounter++);
                row.setSlNo(matcher.group(1));
                row.setZone(matcher.group(2));
                row.setDivision(matcher.group(3));
                row.setBranchName(matcher.group(4));
                row.setBranchCode(matcher.group(5));

                String officerText = matcher.group(6);
                row.setPhone(matcher.group(7));
                row.setEmail(matcher.group(8));

                // Optional: split officer/designation
                parseOfficerAndDesignation(officerText, row);

                rows.add(row);
            }

            System.out.println("Parsed rows count: " + rows.size());
            return rows;

        } catch (Exception e) {
            throw new RuntimeException("PDF parsing failed", e);
        }
    }

    private void parseOfficerAndDesignation(String officerText, GrievanceOfficerRow row) {
        if (officerText == null || officerText.isBlank()) {
            row.setOfficerName("");
            row.setDesignation("");
            return;
        }

        String cleaned = officerText.trim();

        // Try splitting by comma first
        if (cleaned.contains(",")) {
            String[] parts = cleaned.split(",", 2);
            row.setOfficerName(parts[0].trim());
            row.setDesignation(parts[1].trim());
            return;
        }

        // Try common designation keywords
        String[] keywords = {" SBM", " BM", " CHIEF MANAGER", " B.M", " S. B.M."};

        for (String keyword : keywords) {
            int idx = cleaned.toUpperCase().indexOf(keyword.trim().toUpperCase());
            if (idx > 0) {
                row.setOfficerName(cleaned.substring(0, idx).trim());
                row.setDesignation(cleaned.substring(idx).trim());
                return;
            }
        }

        row.setOfficerName(cleaned);
        row.setDesignation("");
    }
}