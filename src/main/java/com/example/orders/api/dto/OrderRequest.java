package com.example.orders.api.dto;

import com.example.orders.domain.OrderStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderRequest {

    @NotBlank
    @Size(max = 255)
    private String customerName;

    @NotBlank
    @Email
    private String email;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal totalAmount;

    @NotBlank
    @Size(min = 3, max = 3)
    private String currency;

    @NotNull
    private OrderStatus status;
}
