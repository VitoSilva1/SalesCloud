package com.example.sales_service.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

class SaleEventTest {
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void serializesTheSaleEventContract() throws Exception {
        SaleEvent event = new SaleEvent(42L, 7L, new BigDecimal("12990.00"), OffsetDateTime.parse("2026-11-28T10:15:30Z"));

        String json = objectMapper.writeValueAsString(event);

        assertThat(json).contains("\"eventType\":\"SALE_CREATED\"");
        assertThat(json).contains("\"saleId\":42");
        assertThat(json).contains("\"customerId\":7");
        assertThat(json).contains("\"total\":12990.00");
    }
}
