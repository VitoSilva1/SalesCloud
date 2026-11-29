package com.example.sales_service.messaging;

import com.example.sales_service.model.Sale;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@Component
public class SaleEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(SaleEventPublisher.class);

    private final ObjectMapper objectMapper;
    private final String queueUrl;
    private final SqsAsyncClient client;

    public SaleEventPublisher(
            ObjectMapper objectMapper,
            @Value("${app.sqs.queue-url:}") String queueUrl,
            @Value("${app.sqs.region:us-east-1}") String region) {
        this.objectMapper = objectMapper;
        this.queueUrl = queueUrl.trim();
        this.client = this.queueUrl.isBlank()
                ? null
                : SqsAsyncClient.builder().region(Region.of(region)).build();
    }

    public CompletableFuture<Void> publish(Sale sale) {
        if (queueUrl.isBlank()) {
            log.debug("AWS_SQS_QUEUE_URL is not configured; skipping sale event in local mode");
            return CompletableFuture.completedFuture(null);
        }

        try {
            SaleEvent event = new SaleEvent(
                    sale.getId(),
                    sale.getCustomerId(),
                    sale.getTotal(),
                    OffsetDateTime.of(sale.getCreatedAt(), ZoneOffset.UTC));
            String body = objectMapper.writeValueAsString(event);
            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(body)
                    .build();
            return client.sendMessage(request).thenAccept(response ->
                    log.info("Published sale event saleId={} messageId={}", sale.getId(), response.messageId()));
        } catch (JsonProcessingException ex) {
            return CompletableFuture.failedFuture(ex);
        }
    }
}
