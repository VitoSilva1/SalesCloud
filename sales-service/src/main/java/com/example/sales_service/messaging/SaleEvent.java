package com.example.sales_service.messaging;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SaleEvent(
        String eventType,
        Long saleId,
        Long customerId,
        BigDecimal total,
        OffsetDateTime occurredAt) {

    public SaleEvent(Long saleId, Long customerId, BigDecimal total, OffsetDateTime occurredAt) {
        this("SALE_CREATED", saleId, customerId, total, occurredAt);
    }
}
