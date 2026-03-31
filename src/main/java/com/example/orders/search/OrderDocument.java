package com.example.orders.search;

import com.example.orders.domain.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Document(indexName = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDocument {

    @Id
    private UUID id;

    @Field(type = FieldType.Text)
    private String customerName;

    @Field(type = FieldType.Keyword)
    private String email;

    @Field(type = FieldType.Double)
    private BigDecimal totalAmount;

    @Field(type = FieldType.Keyword)
    private String currency;

    @Field(type = FieldType.Keyword)
    private OrderStatus status;

    @Field(type = FieldType.Date, format = {
            org.springframework.data.elasticsearch.annotations.DateFormat.date_time,
            org.springframework.data.elasticsearch.annotations.DateFormat.date_optional_time,
            org.springframework.data.elasticsearch.annotations.DateFormat.basic_date_time
    })
    private Instant createdAt;

    @Field(type = FieldType.Date, format = {
            org.springframework.data.elasticsearch.annotations.DateFormat.date_time,
            org.springframework.data.elasticsearch.annotations.DateFormat.date_optional_time,
            org.springframework.data.elasticsearch.annotations.DateFormat.basic_date_time
    })
    private Instant updatedAt;
}
