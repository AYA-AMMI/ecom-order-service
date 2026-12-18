package com.ayaammi.ecomorderservice.dto;

import com.ayaammi.ecomorderservice.model.OrderStatus;

import java.time.LocalDateTime;

public record OrderResponse(String orderNumber,
                            Long productId,
                            int quantity,
                            OrderStatus status,
                            LocalDateTime createdAt,
                            String message) {
}
