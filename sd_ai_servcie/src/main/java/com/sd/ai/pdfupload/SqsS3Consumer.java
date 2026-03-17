

package com.sd.ai.pdfupload;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SqsS3Consumer {

    private final SqsClient sqsClient;
    private final S3Client s3Client;
    private final ObjectMapper objectMapper;

    @Value("${aws.sqs.queue-url}")
    private String queueUrl;

    public SqsS3Consumer(SqsClient sqsClient, S3Client s3Client, ObjectMapper objectMapper) {
        this.sqsClient = sqsClient;
        this.s3Client = s3Client;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelay = 5000)
    public void pollMessages() {

        ReceiveMessageRequest request = ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)
                .maxNumberOfMessages(5)
                .waitTimeSeconds(10)
                .build();

        List<Message> messages = sqsClient.receiveMessage(request).messages();

        for (Message message : messages) {
            try {
                processMessage(message);
                deleteMessage(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void processMessage(Message message) throws Exception {
        String body = message.body();
        System.out.println("Raw SQS message: " + body);

        JsonNode root = objectMapper.readTree(body);

        if ("s3:TestEvent".equals(root.path("Event").asText())) {
            System.out.println("Ignoring S3 test event for bucket: " + root.path("Bucket").asText());
            return;
        }

        String bucket = null;
        String key = null;

        //Direct S3 -> SQS real event
        JsonNode records = root.get("Records");
        if (records != null && records.isArray() && records.size() > 0) {
            JsonNode record = records.get(0);
            bucket = record.path("s3").path("bucket").path("name").asText(null);
            key = record.path("s3").path("object").path("key").asText(null);
        }

        if (bucket == null || key == null) {
            throw new IllegalArgumentException("Could not extract bucket/key from message: " + body);
        }

        System.out.println("Bucket: " + bucket);
        System.out.println("Key: " + key);

        downloadFile(bucket, key);
    }

    private void downloadFile(String bucket, String key) throws IOException {
        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        try (ResponseInputStream<GetObjectResponse> s3Object = s3Client.getObject(request)) {

            byte[] pdfBytes = s3Object.readAllBytes();
            Map<String,String> extractedMap=new HashMap<>();

            try (PDDocument document = Loader.loadPDF(pdfBytes)) {
                PDFTextStripper stripper = new PDFTextStripper();
                String extractedText = stripper.getText(document);

                System.out.println("Extracted PDF text:");
                System.out.println(extractedText);
                extractedMap.put("extractedMap",extractedText);
            }
        }
    }

    private void deleteMessage(Message message) {

        DeleteMessageRequest deleteRequest = DeleteMessageRequest.builder()
                .queueUrl(queueUrl)
                .receiptHandle(message.receiptHandle())
                .build();

        sqsClient.deleteMessage(deleteRequest);
    }
}

