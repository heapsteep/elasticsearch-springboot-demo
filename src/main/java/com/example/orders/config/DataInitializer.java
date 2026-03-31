package com.example.orders.config;

import com.example.orders.api.dto.OrderRequest;
import com.example.orders.domain.OrderStatus;
import com.example.orders.repository.OrderRepository;
import com.example.orders.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    @Override
    public void run(String... args) {
        if (orderRepository.count() > 0) {
            log.info("Database already has orders, skipping seed data.");
            return;
        }

        log.info("Seeding demo orders into PostgreSQL and Elasticsearch...");

        List<OrderRequest> samples = List.of(
                build("Alice Johnson", "alice@example.com", new BigDecimal("149.99"), "USD", OrderStatus.PENDING),
                build("Bob Smith", "bob@example.com", new BigDecimal("299.00"), "USD", OrderStatus.SHIPPED),
                build("Carla Gomez", "carla@example.com", new BigDecimal("89.49"), "EUR", OrderStatus.PROCESSING),
                build("Deepak Rao", "deepak@example.com", new BigDecimal("540.00"), "USD", OrderStatus.DELIVERED),
                build("Elena Petrova", "elena@example.com", new BigDecimal("39.95"), "EUR", OrderStatus.CANCELLED)
        );

        samples.forEach(orderService::createOrder);
        log.info("Sample data created.");
    }

    private OrderRequest build(String customer, String email, BigDecimal total, String currency, OrderStatus status) {
        OrderRequest request = new OrderRequest();
        request.setCustomerName(customer);
        request.setEmail(email);
        request.setTotalAmount(total);
        request.setCurrency(currency);
        request.setStatus(status);
        return request;
    }
}
