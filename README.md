# shopious-order-service

# Intelligent Retail Order & Recommendation Platform  
*A Cloud‑Native, Multi‑Service Spring Boot Project with AI, Messaging, Observability & Kubernetes*

## 🎯 Project Overview

Build a real‑world, production‑grade **retail backend** composed of multiple **Spring Boot microservices** using:

- **Java 27**
- **Spring Boot 4.x**
- **Spring Security**
- **RabbitMQ + Spring Cloud Stream**
- **Spring AI**
- **Model Context Protocol (MCP)** — server + client
- **Docker**
- **Kubernetes**
- **OpenTelemetry**
- **Monitoring (Prometheus + Grafana)**
- **Service Mesh (Istio or Linkerd)**

The system simulates an online store where customers browse products, place orders, and receive AI‑powered recommendations.

---

## 🧩 Microservices Architecture

| Service | Responsibilities | Key Technologies |
|--------|------------------|------------------|
| **API Gateway** | Routing, JWT validation, rate limiting | Spring Cloud Gateway, Spring Security |
| **Identity Service** | User registration, login, JWT issuing | Spring Security, OAuth2/JWT |
| **Product Service** | Product catalog, search | Spring Data, REST |
| **Order Service** | Order creation, saga orchestration | RabbitMQ, Spring Cloud Stream |
| **Inventory Service** | Stock reservation, adjustments | RabbitMQ |
| **Payment Service** | Payment authorization simulation | RabbitMQ |
| **Notification Service** | Email/SMS notifications | RabbitMQ |
| **Recommendation/AI Service** | AI recommendations, summaries, MCP server | Spring AI, MCP |
| **Analytics/Insights Service** | Event analytics, MCP client | Spring Cloud Stream, MCP |

# shopious-order-service

# Intelligent Retail Order & Recommendation Platform
*A Cloud‑Native, Multi‑Service Spring Boot Project with AI, Messaging, Observability & Kubernetes*

## 🎯 Project Overview

Build a real‑world, production‑grade **retail backend** composed of multiple **Spring Boot microservices** using:

- **Java 27**
- **Spring Boot 4.x**
- **Spring Security**
- **RabbitMQ + Spring Cloud Stream**
- **Spring AI**
- **Model Context Protocol (MCP)** — server + client
- **Docker**
- **Kubernetes**
- **OpenTelemetry**
- **Monitoring (Prometheus + Grafana)**
- **Service Mesh (Istio or Linkerd)**

The system simulates an online store where customers browse products, place orders, and receive AI‑powered recommendations.

---

## 🧩 Microservices Architecture

| Service | Responsibilities | Key Technologies |
|--------|------------------|------------------|
| **API Gateway** | Routing, JWT validation, rate limiting | Spring Cloud Gateway, Spring Security |
| **Identity Service** | User registration, login, JWT issuing | Spring Security, OAuth2/JWT |
| **Product Service** | Product catalog, search | Spring Data, REST |
| **Order Service** | Order creation, saga orchestration | RabbitMQ, Spring Cloud Stream |
| **Inventory Service** | Stock reservation, adjustments | RabbitMQ |
| **Payment Service** | Payment authorization simulation | RabbitMQ |
| **Notification Service** | Email/SMS notifications | RabbitMQ |
| **Recommendation/AI Service** | AI recommendations, summaries, MCP server | Spring AI, MCP |
| **Analytics/Insights Service** | Event analytics, MCP client | Spring Cloud Stream, MCP |

---

## 🛒 Business Flow Summary

1. User logs in → receives JWT.
2. User places an order.
3. **Order Service** publishes `order.created`.
4. **Inventory Service** reserves stock → emits `inventory.reserved` or `inventory.rejected`.
5. **Payment Service** authorizes payment → emits `payment.authorized` or `payment.failed`.
6. **Order Service** updates order state and emits final event.
7. **Notification Service** sends confirmation.
8. **Analytics Service** consumes events for dashboards.
9. **AI Service** provides recommendations and summaries.

---

## 📬 Event‑Driven Architecture (RabbitMQ + Spring Cloud Stream)

### Event Types
- `order.created`
- `inventory.reserve`
- `inventory.reserved`
- `inventory.rejected`
- `payment.authorize`
- `payment.authorized`
- `payment.failed`
- `order.paid`
- `order.cancelled`
- `notification.send`
- `event.audit`
- `event.business`

### Saga Orchestration (Order Lifecycle)
- On `order.created` → request inventory reservation.
- On `inventory.reserved` → request payment authorization.
- On `payment.authorized` → mark order as PAID.
- On any failure → mark order as CANCELLED.

---

## 🤖 AI & MCP Requirements

### Recommendation/AI Service
- Uses **Spring AI** to:
  - Generate product recommendations.
  - Summarize user purchase behavior.
- Exposes an **MCP Server** with tools:
  - `getTopProducts(userId)`
  - `getUserOrderHistory(userId)`
  - `getPersonalizedSummary(userId)`

### Analytics/Insights Service
- Acts as an **MCP Client**.
- Periodically calls MCP tools to:
  - Generate daily sales summaries.
  - Produce narrative insights.
- Exposes `/insights/daily` endpoint.

---

## 🔐 Security Requirements

- Central **Identity Service** issues JWT tokens.
- API Gateway validates JWT and forwards user context.
- Role‑based access:
  - `ROLE_USER` → browse, order
  - `ROLE_ADMIN` → manage products, inventory
- Service‑to‑service communication secured via **mTLS** (service mesh).

---

## 🐳 Containerization & Deployment

### Docker
- Each microservice has its own `Dockerfile`.
- Multi‑stage builds for optimized images.

### Kubernetes
- Deployments + Services for each microservice.
- ConfigMaps + Secrets for configuration.
- Ingress or Gateway API for external access.
- Optional: Helm chart for entire system.

---

## 🔭 Observability (OpenTelemetry)

### Tracing
- Auto‑instrument HTTP, messaging, DB.
- Trace context propagated across RabbitMQ.
- Export to **Jaeger**, **Tempo**, or **Zipkin**.

### Metrics
- Micrometer + OTel metrics.
- Dashboards for:
  - Request latency
  - Error rates
  - Order throughput
  - Payment success rate

### Logging
- JSON structured logs.
- Include trace IDs for correlation.

---

## 🕸️ Service Mesh (Istio or Linkerd)

### Features to Implement
- mTLS between services.
- Traffic policies:
  - Retries
  - Timeouts
  - Circuit breaking
- Canary deployment:
  - Route 10% traffic to `recommendation-service:v2`.

---

## 📈 Non‑Functional Requirements

- **Scalability**: HPA for Order & AI services.
- **Resilience**: Idempotent consumers, retry policies.
- **Performance**: p95 latency dashboards.
- **Security**: JWT + mTLS + RBAC.
- **Extensibility**: Add new services without breaking existing ones.

---

## 🗺️ Suggested Implementation Roadmap

### Phase 1 — Core REST Services
- Identity, Product, Order (REST only)

### Phase 2 — Messaging & Saga
- Add RabbitMQ, Inventory, Payment, Notification

### Phase 3 — AI Integration
- Add Recommendation/AI Service with Spring AI

### Phase 4 — MCP Integration
- MCP server (AI service)
- MCP client (Analytics service)

### Phase 5 — Cloud Native Deployment
- Dockerize everything
- Deploy to Kubernetes

### Phase 6 — Observability & Mesh
- Add OpenTelemetry
- Add Prometheus + Grafana
- Add Istio/Linkerd

---

## ✅ Final Deliverable

A fully cloud‑native, event‑driven, AI‑enhanced microservices system demonstrating:

- Modern Java (Java 24)
- Spring Boot microservices
- Secure API Gateway
- RabbitMQ messaging
- Saga orchestration
- Spring AI + MCP
- Kubernetes deployment
- Observability with OpenTelemetry
- Service mesh traffic control

Perfect for a **portfolio project**, **resume highlight**, or **capstone submission**.



---

## 🛒 Business Flow Summary

1. User logs in → receives JWT.
2. User places an order.
3. **Order Service** publishes `order.created`.
4. **Inventory Service** reserves stock → emits `inventory.reserved` or `inventory.rejected`.
5. **Payment Service** authorizes payment → emits `payment.authorized` or `payment.failed`.
6. **Order Service** updates order state and emits final event.
7. **Notification Service** sends confirmation.
8. **Analytics Service** consumes events for dashboards.
9. **AI Service** provides recommendations and summaries.

---

## 📬 Event‑Driven Architecture (RabbitMQ + Spring Cloud Stream)

### Event Types
- `order.created`
- `inventory.reserve`
- `inventory.reserved`
- `inventory.rejected`
- `payment.authorize`
- `payment.authorized`
- `payment.failed`
- `order.paid`
- `order.cancelled`
- `notification.send`
- `event.audit`
- `event.business`

### Saga Orchestration (Order Lifecycle)
- On `order.created` → request inventory reservation.
- On `inventory.reserved` → request payment authorization.
- On `payment.authorized` → mark order as PAID.
- On any failure → mark order as CANCELLED.

---

## 🤖 AI & MCP Requirements

### Recommendation/AI Service
- Uses **Spring AI** to:
  - Generate product recommendations.
  - Summarize user purchase behavior.
- Exposes an **MCP Server** with tools:
  - `getTopProducts(userId)`
  - `getUserOrderHistory(userId)`
  - `getPersonalizedSummary(userId)`

### Analytics/Insights Service
- Acts as an **MCP Client**.
- Periodically calls MCP tools to:
  - Generate daily sales summaries.
  - Produce narrative insights.
- Exposes `/insights/daily` endpoint.

---

## 🔐 Security Requirements

- Central **Identity Service** issues JWT tokens.
- API Gateway validates JWT and forwards user context.
- Role‑based access:
  - `ROLE_USER` → browse, order
  - `ROLE_ADMIN` → manage products, inventory
- Service‑to‑service communication secured via **mTLS** (service mesh).

---

## 🐳 Containerization & Deployment

### Docker
- Each microservice has its own `Dockerfile`.
- Multi‑stage builds for optimized images.

### Kubernetes
- Deployments + Services for each microservice.
- ConfigMaps + Secrets for configuration.
- Ingress or Gateway API for external access.
- Optional: Helm chart for entire system.

---

## 🔭 Observability (OpenTelemetry)

### Tracing
- Auto‑instrument HTTP, messaging, DB.
- Trace context propagated across RabbitMQ.
- Export to **Jaeger**, **Tempo**, or **Zipkin**.

### Metrics
- Micrometer + OTel metrics.
- Dashboards for:
  - Request latency
  - Error rates
  - Order throughput
  - Payment success rate

### Logging
- JSON structured logs.
- Include trace IDs for correlation.

---

## 🕸️ Service Mesh (Istio or Linkerd)

### Features to Implement
- mTLS between services.
- Traffic policies:
  - Retries
  - Timeouts
  - Circuit breaking
- Canary deployment:
  - Route 10% traffic to `recommendation-service:v2`.

---

## 📈 Non‑Functional Requirements

- **Scalability**: HPA for Order & AI services.
- **Resilience**: Idempotent consumers, retry policies.
- **Performance**: p95 latency dashboards.
- **Security**: JWT + mTLS + RBAC.
- **Extensibility**: Add new services without breaking existing ones.

---

## 🗺️ Suggested Implementation Roadmap

### Phase 1 — Core REST Services
- Identity, Product, Order (REST only)

### Phase 2 — Messaging & Saga
- Add RabbitMQ, Inventory, Payment, Notification

### Phase 3 — AI Integration
- Add Recommendation/AI Service with Spring AI

### Phase 4 — MCP Integration
- MCP server (AI service)
- MCP client (Analytics service)

### Phase 5 — Cloud Native Deployment
- Dockerize everything
- Deploy to Kubernetes

### Phase 6 — Observability & Mesh
- Add OpenTelemetry
- Add Prometheus + Grafana
- Add Istio/Linkerd

---

## ✅ Final Deliverable

A fully cloud‑native, event‑driven, AI‑enhanced microservices system demonstrating:

- Modern Java (Java 24)
- Spring Boot microservices
- Secure API Gateway
- RabbitMQ messaging
- Saga orchestration
- Spring AI + MCP
- Kubernetes deployment
- Observability with OpenTelemetry
- Service mesh traffic control

Perfect for a **portfolio project**, **resume highlight**, or **capstone submission**.

