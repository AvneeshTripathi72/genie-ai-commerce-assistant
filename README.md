# GenieAi — Hybrid E-Commerce & Gemini AI Assistant

GenieAi is a Spring Boot backend service that combines **natural-language product catalog search (MySQL + Spring Data JPA)** with **Google Gemini AI** over both **WebSocket (`/chat`)** and **REST (`/api/chat`, `/api/products`)**.

When a user asks a price-filtered appliance query (e.g., *"TV under 30000"* or *"fridge below 25000"*), GenieAi queries the MySQL product catalog with in-memory caching. All other conversational queries are forwarded to the Google Gemini API.

---

## Features

- **Intent-Based Query Routing**: Automatically detects e-commerce product queries (`AC`, `Refrigerator`/`Fridge`, `Washing machine`, `TV`/`Television` with `under` / `below` price constraints) using word-boundary matching and routes them to MySQL instead of calling the LLM.
- **Google Gemini Integration**: Forwards general questions to Gemini (`gemini-2.0-flash` by default) with safe JSON payload serialization and configurable timeouts.
- **Real-Time WebSocket & REST APIs**:
  - WebSocket endpoint at `/chat` for streaming client apps
  - REST chat endpoint at `POST /api/chat` returning structured JSON (`reply`, `source`, `timestamp`)
  - Product catalog CRUD & search endpoints under `/api/products`
- **Spring Caching**: Caches repeated category + price lookups in memory (`ConcurrentMapCacheManager`) and evicts caches automatically when products are created or deleted.
- **Externalized Configuration & Docker Support**: Secrets (`GEMINI_API_KEY`, `DB_PASSWORD`) are read from environment variables with Docker Compose support for local MySQL + app startup.

---

## Modular Architecture

```text
src/main/java/com/genie/ai/
├── GenieAiApp.java                      # Spring Boot entry point
├── cache/
│   └── CacheConfig.java                 # Spring CacheManager configuration ("products")
├── config/
│   ├── GeminiProperties.java            # @ConfigurationProperties for Gemini URL, key & timeouts
│   ├── RestTemplateConfig.java          # RestTemplate bean with connect/read timeouts
│   └── WebSocketConfig.java             # Registers /chat WebSocket handler
├── controller/
│   ├── ChatController.java              # POST /api/chat REST endpoint
│   ├── GeminiWebSocketHandler.java      # WebSocket transport handler (/chat)
│   └── ProductController.java           # GET/POST/DELETE /api/products endpoints
├── dto/
│   ├── ChatRequest.java                 # HTTP chat request payload
│   ├── ChatResponse.java                # HTTP chat response payload (reply, source, timestamp)
│   └── ProductQuery.java                # Parsed category + maxPrice query model
├── entity/
│   └── Product.java                     # JPA entity mapped to product table
├── repo/
│   └── ProductRepository.java           # Spring Data JPA repository
└── service/
    ├── ChatRouterService.java           # Routes messages between ProductSearchService & GeminiService
    ├── GeminiService.java               # Calls Gemini GenerateContent API & extracts text
    └── ProductSearchService.java        # Parses product queries, caches lookups & manages catalog
```

---

## Tech Stack

- **Java 8** (`1.8`)
- **Spring Boot 2.7.17** (Web, WebSocket, Data JPA, Cache, Actuator)
- **MySQL 8** (`mysql-connector-java`)
- **Google Gemini REST API** (`gemini-2.0-flash`)
- **org.json** (`20240205`)
- **JUnit 5 & Mockito** (unit testing)
- **Docker & Docker Compose**

---

## Getting Started

### 1. Prerequisites

- Java 8+ (JDK 8, 17, or 21)
- Maven 3.6+ (or use `./mvnw` / `mvnw.cmd`)
- MySQL 8+ (or Docker)
- A Google Gemini API key from [Google AI Studio](https://aistudio.google.com/)

### 2. Configure Environment Variables

Copy `.env.example` and set your credentials (never commit `.env`):

```bash
cp .env.example .env
```

Available environment variables:

| Variable | Description | Default |
|---|---|---|
| `GEMINI_API_KEY` | Google Gemini API key | *(empty)* |
| `GEMINI_API_URL` | Gemini `generateContent` endpoint URL | `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent` |
| `PORT` | HTTP/WebSocket server port | `8080` |
| `DB_URL` | MySQL JDBC connection string | `jdbc:mysql://localhost:3306/ecomm?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | `root` |
| `WEBSOCKET_ALLOWED_ORIGINS` | Comma-separated allowed WebSocket origins | `*` |
| `JPA_SHOW_SQL` | Print SQL queries in logs | `false` |

### 3. Run Locally with Maven

Set your environment variables (PowerShell example):

```powershell
$env:GEMINI_API_KEY="your_api_key_here"
$env:DB_PASSWORD="your_mysql_password"
.\mvnw.cmd spring-boot:run
```

Optionally seed sample appliances into your `ecomm` database using [`src/main/resources/sample-products.sql`](src/main/resources/sample-products.sql).

### 4. Run with Docker Compose

```bash
GEMINI_API_KEY=your_api_key_here DB_PASSWORD=root docker compose up --build
```

This starts both MySQL 8.0 (`ecomm` database) and the `GenieAi` application on port `8080`.

---

## API & WebSocket Reference

### WebSocket (`/chat`)

Connect to `ws://localhost:8080/chat` and send plain text messages:

- **Product query**: `"Show me a tv under 35000"`
  - Response: `"Here are some Televisions under ₹35000.0: || Samsung Crystal 43 inch 4K Smart TV (₹29990.0)"`
- **General AI query**: `"Explain microservices in 2 sentences"`
  - Response: Raw JSON response from the Gemini API.

### REST Chat (`POST /api/chat`)

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "fridge below 25000"}'
```

Response:

```json
{
  "reply": "Here are some Refrigerators under ₹25000.0: || Samsung 253L 3 Star Frost-Free Refrigerator (₹24990.0)",
  "source": "DATABASE",
  "timestamp": "2026-11-27T05:30:00Z"
}
```

### Product Catalog (`/api/products`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/products` | List all products (optional `?category=Television`) |
| `GET` | `/api/products/{id}` | Get a product by ID |
| `GET` | `/api/products/search?category=Ac&maxPrice=40000` | Find cached products under a max price |
| `POST` | `/api/products` | Create a product and evict search cache |
| `DELETE` | `/api/products/{id}` | Delete a product and evict search cache |

### Health Check (Actuator)

```bash
curl http://localhost:8080/actuator/health
```

---

## Running Tests

```bash
mvn test
```

Unit tests cover query parsing, category word-boundary detection, Gemini payload construction/response extraction, and chat routing logic without requiring a live MySQL instance or Gemini API key.

---

## Security Note

Never commit real API keys or database passwords into `application.properties` or version control. Always supply `GEMINI_API_KEY` and `DB_PASSWORD` via environment variables or a secret manager.
