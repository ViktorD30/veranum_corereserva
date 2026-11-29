package com.veranum.corereserva.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

import java.time.Duration;

@Configuration
@ConditionalOnProperty(
    name = "veranum.aws.sqs.enabled",
    havingValue = "true"
)
public class SqsConfig {

    @Bean(destroyMethod = "close")
    public SqsClient sqsClient(
            @Value("${veranum.aws.sqs.region}") String region) {

        return SqsClient.builder()
                .region(Region.of(region))
                .overrideConfiguration(config -> config
                    .apiCallTimeout(Duration.ofSeconds(10))
                    .apiCallAttemptTimeout(Duration.ofSeconds(4))
                )
                .build();
    }
}
