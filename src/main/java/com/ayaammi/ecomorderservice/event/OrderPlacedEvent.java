package com.ayaammi.ecomorderservice.event;

import java.time.LocalDateTime;

public record OrderPlacedEvent(
        String orderNumber,
        String skuCode,
        int quantity,
        LocalDateTime placedAt
) {
}
