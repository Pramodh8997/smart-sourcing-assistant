# Smart Sourcing Assistant: Supplier Scoring & Price Alert Engine

A Spring Boot application that helps a buyer choose suppliers. It records supplier quotes and deliveries,
**scores suppliers with user-configurable weights**, detects **price trends**, and raises **scheduled alerts**.

## Features
- Weighted multi-criteria scoring (price, on-time delivery, quality) with an explanation for each ranking
- What-if simulation: change the weights and the ranking updates
- Price history and 3-quote moving-average trend with a "buy now / wait" signal
- Daily scheduled job (`@Scheduled`, 08:00) that creates alerts for price drops (10%+) and 3 late deliveries in a row
- REST APIs for suppliers, products, quotes and deliveries with validation
- Chart.js dashboard (price trends, score chart, alerts) served at `/`
- Swagger UI at `/swagger-ui.html`
- Sample data loaded automatically on first start

## Tech stack
Java 17, Spring Boot 3, Spring Data JPA, MySQL 8 (H2 profile for quick start), Spring Scheduler, springdoc-openapi, Chart.js

## Run it

**Option 1: your local MySQL**
1. Make sure MySQL is running. The database `sourcing` is created automatically.
2. Edit `spring.datasource.username` / `password` in `src/main/resources/application.properties` if yours differ from root/root.
3. Run:
```
mvn spring-boot:run
```

**Option 2: MySQL in Docker**
```
docker compose up -d
mvn spring-boot:run
```

**Option 3: quick start with no database (in-memory H2)**
```
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Then open http://localhost:8080 (dashboard) and http://localhost:8080/swagger-ui.html (API docs).

## Scoring formula
```
priceScore    = cheapest latest price / supplier's latest price
deliveryScore = on-time deliveries / completed deliveries
qualityScore  = qualityRating / 5
finalScore    = 100 * (wPrice*priceScore + wDelivery*deliveryScore + wQuality*qualityScore)
```
Weights are normalised to add up to 1. Default weights: price 0.5, delivery 0.3, quality 0.2.

## Main endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| GET/POST | `/api/suppliers`, `/api/products` | List / create (PUT, DELETE on `/{id}`) |
| POST | `/api/quotes` | Record a supplier quote |
| POST/GET | `/api/deliveries` | Record / list deliveries |
| GET | `/api/products/{id}/price-history` | Price history per supplier |
| GET | `/api/products/{id}/recommendations?price=&delivery=&quality=&top=` | Ranked suppliers with explanation |
| GET | `/api/products/{id}/trend` | Moving average and buy/wait advice |
| GET | `/api/alerts` | List alerts |
| POST | `/api/alerts/run` | Run the alert checks now |

## Possible extensions
JWT authentication, distance-based scoring, e-mail notifications, unit tests for the scoring engine.
