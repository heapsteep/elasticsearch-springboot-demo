# Orders Search System (Spring Boot + PostgreSQL + Elasticsearch)

Sample production-style reference that keeps orders in PostgreSQL (source of truth) and indexes them into Elasticsearch for fast search. Uses Java 21, Gradle (Groovy DSL), and Lombok.

## Prerequisites
- Java 21
- Docker running PostgreSQL on `localhost:5432` and Elasticsearch on `localhost:9200` (per your setup)
- Optional: `./gradlew` available (wrapper included)

## Run locally
```bash
./gradlew bootRun
```

Environment defaults (see `src/main/resources/application.yml`):
- PostgreSQL: `jdbc:postgresql://localhost:5432/orders`, user/password `postgres/postgres`
- Elasticsearch: `http://localhost:9200`

Adjust via environment variables if needed:
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/orders \
SPRING_DATASOURCE_USERNAME=postgres \
SPRING_DATASOURCE_PASSWORD=postgres \
SPRING_ELASTICSEARCH_URIS=http://localhost:9200 \
./gradlew bootRun
```

On first start, `DataInitializer` seeds 5 demo orders into Postgres and automatically indexes them into Elasticsearch.

## API quickstart

Create an order (persist to Postgres, then index to ES):
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
        "customerName": "Test User",
        "email": "test@example.com",
        "totalAmount": 120.50,
        "currency": "USD",
        "status": "PENDING"
      }'
```

Fetch by id:
```bash
curl http://localhost:8080/api/orders/{id}
```

Search via Elasticsearch (full-text + filters):
```bash
curl "http://localhost:8080/api/orders/search?q=test&minTotal=50&maxTotal=200&status=PENDING"
```

## Notes on behavior
- PostgreSQL is always the source of truth; Elasticsearch is used only for search.
- Indexing happens right after a successful database save. If Elasticsearch is down, the order is still persisted in Postgres and an error is logged so you can reindex later.
- Search combines text (`customerName`, `email`, `status`), fuzzy matching, and numeric/status filters with sensible defaults (match all when no filters are provided).
