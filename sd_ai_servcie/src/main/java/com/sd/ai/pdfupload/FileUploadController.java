package com.sd.ai.pdfupload;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
public class FileUploadController {



    private final S3Presigner presigner;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    public FileUploadController(S3Presigner presigner) {
        this.presigner = presigner;
    }

    @PostMapping("/upload-url")
    public String generateUploadUrl(
            @RequestParam String fileName) {

        if (!fileName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files allowed");
        }

        String key = "pdf-uploads/" + UUID.randomUUID() + "-" + fileName;

        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType("application/pdf")
                .build();

        PresignedPutObjectRequest presignedRequest =
                presigner.presignPutObject(r -> r
                        .signatureDuration(Duration.ofMinutes(5))
                        .putObjectRequest(objectRequest));

        return "Your file has been uploaded successfully."+fileName;
    }
}

