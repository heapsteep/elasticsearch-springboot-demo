package com.example.orders.service;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import co.elastic.clients.json.JsonData;
import com.example.orders.api.dto.OrderRequest;
import com.example.orders.api.dto.OrderResponse;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderStatus;
import com.example.orders.repository.OrderRepository;
import com.example.orders.repository.OrderSearchRepository;
import com.example.orders.search.OrderDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderSearchRepository orderSearchRepository;
    private final ElasticsearchOperations elasticsearchOperations;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = OrderMapper.toEntity(request);
        order = orderRepository.save(order);
        indexOrder(order);
        return OrderMapper.toResponse(order);
    }

    public OrderResponse getOrder(UUID id) {
        return orderRepository.findById(id)
                .map(OrderMapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Order not found"));
    }

    public List<OrderResponse> searchOrders(String query, BigDecimal minTotal, BigDecimal maxTotal, OrderStatus status) {
        BoolQuery.Builder boolQuery = QueryBuilders.bool();
        boolean hasCriteria = false;

        if (StringUtils.hasText(query)) {
            boolQuery.should(QueryBuilders.multiMatch(m -> m
                    .query(query)
                    .fields("customerName^2", "email", "status")
                    .fuzziness("AUTO")
            ));
            boolQuery.minimumShouldMatch("1");
            hasCriteria = true;
        }

        if (status != null) {
            boolQuery.filter(QueryBuilders.term(t -> t.field("status").value(status.name())));
            hasCriteria = true;
        }

        if (minTotal != null || maxTotal != null) {
            boolQuery.filter(QueryBuilders.range(r -> {
                r.field("totalAmount");
                if (minTotal != null) {
                    r.gte(JsonData.of(minTotal));
                }
                if (maxTotal != null) {
                    r.lte(JsonData.of(maxTotal));
                }
                return r;
            }));
            hasCriteria = true;
        }

        Query searchQuery = hasCriteria
                ? boolQuery.build()._toQuery()
                : QueryBuilders.matchAll().build()._toQuery();

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(searchQuery)
                .withPageable(PageRequest.of(0, 50))
                .build();

        SearchHits<OrderDocument> hits = elasticsearchOperations.search(nativeQuery, OrderDocument.class);

        return hits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .map(OrderMapper::fromDocument)
                .toList();
    }

    private void indexOrder(Order order) {
        try {
            orderSearchRepository.save(OrderMapper.toDocument(order));
        } catch (Exception ex) {
            log.error("Order {} saved to PostgreSQL but failed to index to Elasticsearch", order.getId(), ex);
        }
    }
}
