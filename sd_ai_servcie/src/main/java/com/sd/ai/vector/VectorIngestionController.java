package com.sd.ai.vector;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/vector")
public class VectorIngestionController {

    private final VectorIngestionService vectorIngestionService;

    public VectorIngestionController(VectorIngestionService vectorIngestionService) {
        this.vectorIngestionService = vectorIngestionService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadPdf(@RequestParam("file") MultipartFile file) {

        int saved = vectorIngestionService.ingest(file);

        return ResponseEntity.ok("Saved vectors: " + saved);
    }
}