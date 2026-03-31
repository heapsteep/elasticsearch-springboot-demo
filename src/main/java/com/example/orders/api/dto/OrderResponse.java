package com.example.orders.api.dto;

import com.example.orders.domain.OrderStatus;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Value
@Builder
public class OrderResponse {
    UUID id;
    String customerName;
    String email;
    BigDecimal totalAmount;
    String currency;
    OrderStatus status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
