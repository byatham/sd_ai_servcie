/*
package com.sd.ai.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.bedrock.titan.BedrockTitanEmbeddingModel;
import org.springframework.ai.bedrock.titan.api.TitanEmbeddingBedrockApi;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;

import java.time.Duration;

@Configuration
public class BedrockConfig {
 @Value("${aws.access.key}")
        private String accessKey;

        @Value("${aws.secret.key}")
        private String secretKey;


    @Bean
    public TitanEmbeddingBedrockApi titanEmbeddingBedrockApi() {
        AwsBasicCredentials creds = AwsBasicCredentials.create(
               accessKey,
                secretKey
        );

        return new TitanEmbeddingBedrockApi(
                "amazon.titan-embed-text-v2:0",
                StaticCredentialsProvider.create(creds),
                Region.US_EAST_1,
                new ObjectMapper(),
                Duration.ofSeconds(30)
        );
    }

    @Bean
    public EmbeddingModel titanEmbeddingModel(TitanEmbeddingBedrockApi titanEmbeddingBedrockApi) {
        return new BedrockTitanEmbeddingModel(
                titanEmbeddingBedrockApi,
                ObservationRegistry.NOOP
        );
    }
}*/
