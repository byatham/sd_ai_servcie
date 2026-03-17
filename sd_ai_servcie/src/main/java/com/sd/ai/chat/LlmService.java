package com.sd.ai.chat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.ContentBlock;
import software.amazon.awssdk.services.bedrockruntime.model.ConverseRequest;
import software.amazon.awssdk.services.bedrockruntime.model.ConverseResponse;
import software.amazon.awssdk.services.bedrockruntime.model.InferenceConfiguration;
import software.amazon.awssdk.services.bedrockruntime.model.Message;

import java.util.List;

@Service
public class LlmService {

    private static final String MODEL_ID = "amazon.nova-lite-v1:0";

    private final BedrockRuntimeClient bedrockRuntimeClient;

    public LlmService(
            @Value("${aws.access.key}") String accessKey,
            @Value("${aws.secret.key}") String secretKey) {

        AwsBasicCredentials credentials =
                AwsBasicCredentials.create(accessKey, secretKey);

        this.bedrockRuntimeClient = BedrockRuntimeClient.builder()
                .region(Region.US_EAST_1)
                .credentialsProvider(
                        StaticCredentialsProvider.create(credentials))
                .build();
    }

    public String ask(String prompt) {
        Message userMessage = Message.builder()
                .role("user")
                .content(ContentBlock.builder().text(prompt).build())
                .build();

        ConverseRequest request = ConverseRequest.builder()
                .modelId(MODEL_ID)
                .messages(List.of(userMessage))
                .inferenceConfig(InferenceConfiguration.builder()
                        .maxTokens(400)
                        .temperature(0.0f)
                        .topP(0.1f)
                        .build())
                .build();

        ConverseResponse response = bedrockRuntimeClient.converse(request);

        return response.output()
                .message()
                .content()
                .get(0)
                .text();
    }
}