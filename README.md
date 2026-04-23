# ShopPulse Backend

Real-Time E-Commerce Analytics API built with **Spring Boot 3**, **Java 21**, **MongoDB**, **Redis**, **Kafka**, and **Claude AI**.

## Features

- **JWT Authentication** — Secure user registration, login, and token refresh
- **Dashboard Analytics** — Real-time KPIs, revenue charts, order breakdowns
- **Order Management** — Paginated orders with filters, revenue breakdown by marketplace
- **Inventory Tracking** — Stock levels, low-stock alerts, status monitoring
- **Product Analytics** — Top sellers, category breakdown, performance trends
- **Customer Insights** — New vs returning, top spenders, geographic distribution
- **Marketplace Connectors** — Shopify Admin API + Amazon SP-API integration
- **AI Insights** — Claude-powered daily digest, anomaly detection, sales forecasting
- **Real-time Events** — WebSocket (STOMP) + Kafka for live order streaming
- **Push Notifications** — Firebase FCM for stock alerts, large orders, daily summaries
- **Scheduled Jobs** — Auto-sync every 5 min, daily AI insights, stock monitoring
- **Swagger API Docs** — Full OpenAPI 3.0 documentation

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Framework | Spring Boot 3.4, Java 21 |
| Database | MongoDB Atlas |
| Caching | Redis |
| Messaging | Apache Kafka |
| Auth | JWT (jjwt) + Spring Security |
| AI | Anthropic Claude API |
| Real-time | Spring WebSocket + STOMP |
| Notifications | Firebase Cloud Messaging |
| API Docs | SpringDoc OpenAPI (Swagger) |
| Testing | JUnit 5, Mockito |
| CI/CD | GitHub Actions |
| Container | Docker + Docker Compose |

## Quick Start

```bash
# Start infrastructure
docker-compose up -d

# Run the application
export JAVA_HOME=/path/to/jdk-21
mvn spring-boot:run

# Access Swagger UI
open http://localhost:8080/swagger-ui.html
```

## API Endpoints

| Group | Endpoint | Description |
|-------|----------|-------------|
| Auth | `POST /api/v1/auth/register` | Register user |
| Auth | `POST /api/v1/auth/login` | Login |
| Dashboard | `GET /api/v1/dashboard/summary` | Today's KPIs |
| Dashboard | `GET /api/v1/dashboard/revenue` | Revenue time series |
| Orders | `GET /api/v1/orders` | Paginated orders |
| Inventory | `GET /api/v1/inventory/alerts` | Low stock alerts |
| Products | `GET /api/v1/products/top-sellers` | Top sellers |
| Customers | `GET /api/v1/customers/overview` | Customer analytics |
| Insights | `GET /api/v1/insights/daily-digest` | AI daily summary |
| Insights | `GET /api/v1/insights/forecast` | Sales forecast |
| Marketplaces | `POST /api/v1/marketplaces/shopify/connect` | Connect Shopify |
| WebSocket | `/ws` (STOMP) | Real-time events |

## Testing

```bash
mvn test
```

## Author

**Yash Saxena** — [LinkedIn](https://www.linkedin.com/in/yash-saxena-049826160/) | [GitHub](https://github.com/yashsaxena9597)
