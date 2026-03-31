package com.example.orders.service;

import com.example.orders.api.dto.OrderRequest;
import com.example.orders.api.dto.OrderResponse;
import com.example.orders.domain.Order;
import com.example.orders.search.OrderDocument;
import java.time.ZoneOffset;

public final class OrderMapper {

    private OrderMapper() {
    }

    public static Order toEntity(OrderRequest request) {
        return Order.builder()
                .customerName(request.getCustomerName())
                .email(request.getEmail())
                .totalAmount(request.getTotalAmount())
                .currency(request.getCurrency().toUpperCase())
                .status(request.getStatus())
                .build();
    }

    public static OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .customerName(order.getCustomerName())
                .email(order.getEmail())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    public static OrderDocument toDocument(Order order) {
        return OrderDocument.builder()
                .id(order.getId())
                .customerName(order.getCustomerName())
                .email(order.getEmail())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt().atOffset(ZoneOffset.UTC).toInstant())
                .updatedAt(order.getUpdatedAt().atOffset(ZoneOffset.UTC).toInstant())
                .build();
    }

    public static OrderResponse fromDocument(OrderDocument doc) {
        return OrderResponse.builder()
                .id(doc.getId())
                .customerName(doc.getCustomerName())
                .email(doc.getEmail())
                .totalAmount(doc.getTotalAmount())
                .currency(doc.getCurrency())
                .status(doc.getStatus())
                .createdAt(doc.getCreatedAt().atOffset(ZoneOffset.UTC).toLocalDateTime())
                .updatedAt(doc.getUpdatedAt().atOffset(ZoneOffset.UTC).toLocalDateTime())
                .build();
    }
}
