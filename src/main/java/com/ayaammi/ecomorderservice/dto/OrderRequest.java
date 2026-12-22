package com.ayaammi.ecomorderservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record OrderRequest(
        @NotBlank(message = "skuCode is required") String skuCode,
        @Positive(message = "quantity must be positive") int quantity
) {
}
