package com.sd.ai.vector;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class VectorIngestionService {

    private final PdfRowParserService pdfRowParserService;
    private final VectorService vectorService;
    private final GrievanceOfficerVectorRepository repository;

    public VectorIngestionService(PdfRowParserService pdfRowParserService,
                                  VectorService vectorService,
                                  GrievanceOfficerVectorRepository repository) {
        this.pdfRowParserService = pdfRowParserService;
        this.vectorService = vectorService;
        this.repository = repository;
    }

    @Transactional
    public int ingest(MultipartFile file) {
        List<GrievanceOfficerRow> rows = pdfRowParserService.parseRows(file);

        if (rows == null || rows.isEmpty()) {
            return 0;
        }

        ExecutorService executor = Executors.newFixedThreadPool(5);

        try {
            List<CompletableFuture<EmbeddedRow>> futures = rows.stream()
                    .map(row -> CompletableFuture.supplyAsync(() -> {
                        String chunk = ChunkBuilder.buildChunk(row);
                        float[] embedding = vectorService.embed(chunk);
                        return new EmbeddedRow(row, chunk, embedding);
                    }, executor))
                    .toList();

            List<EmbeddedRow> embeddedRows = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();

            for (EmbeddedRow embeddedRow : embeddedRows) {
                GrievanceOfficerRow row = embeddedRow.row();

                repository.insertVector(
                        file.getOriginalFilename(),
                        row.getRowNo(),
                        row.getSlNo(),
                        row.getZone(),
                        row.getDivision(),
                        row.getBranchName(),
                        row.getBranchCode(),
                        row.getOfficerName(),
                        row.getDesignation(),
                        row.getPhone(),
                        row.getEmail(),
                        embeddedRow.chunk(),
                        vectorToString(embeddedRow.embedding())
                );
            }

            return embeddedRows.size();

        } finally {
            executor.shutdown();
        }
    }
    private String vectorToString(float[] vector) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < vector.length; i++) {
            sb.append(vector[i]);
            if (i < vector.length - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private record EmbeddedRow(
            GrievanceOfficerRow row,
            String chunk,
            float[] embedding
    ) {
    }
}