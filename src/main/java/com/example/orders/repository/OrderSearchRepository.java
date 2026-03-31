package com.example.orders.repository;

import com.example.orders.search.OrderDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface OrderSearchRepository extends ElasticsearchRepository<OrderDocument, UUID> {
}
