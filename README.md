# 🎰 Jackpot Service

A Spring Boot–based microservice that simulates a **jackpot system** with **bets**, **contributions**, and **reward evaluation**.  
It demonstrates event-driven architecture with **Kafka**, persistence with **JPA/Hibernate**, and configuration-driven reward logic.

---

## 🧩 Overview

The **Jackpot Service** allows users to:
1. **Place bets** via a REST endpoint.
    - Bets are published asynchronously to a **Kafka topic**.
2. **Consume** those bet events.
    - Each bet contributes to a jackpot pool based on a contribution strategy.
3. **Evaluate jackpots** to determine wins.
    - A configurable reward system (fixed or variable) decides whether a jackpot wins and resets the pool when won.

---

## 🏗️ Architecture

```
            +-------------+
            |  REST API   |  <-- POST /bets
            +-------------+
                    |
                    v
            +-------------------+
            | Kafka Publisher   |
            | (Place bet event) |
            +-------------------+
                    |
                    v
            +--------------------+
            | Kafka Consumer     |
            | (Process bet)      |
            +--------------------+
                    |
                    v
            +----------------------+
            | ContributionService  |
            |  + Bet persistence   |
            |  + Pool update       |
            +----------------------+
                    |
                    v
            +----------------------+
            |  EvaluationService   |
            |  + Win probability   |
            |  + Reward storage    |
            +----------------------+
```

---

## ⚙️ Technologies

| Component | Tech |
|------------|------|
| Language | Java 17+ |
| Framework | Spring Boot 3 |
| Messaging | Apache Kafka |
| Database | H2 (in-memory) |
| ORM | Spring Data JPA / Hibernate |
| Build Tool | Gradle |
| Logging | SLF4J + Logback |

---

## 🚀 Running the Application

### 1️⃣ Prerequisites
- Java 17 or higher
- Gradle
- Kafka & Zookeeper running locally (or via Docker)

Use Docker Compose for Kafka and Spring Boot app, run:
```bash
docker compose build --no-cache app
docker-compose up -d
```

Make sure Kafka is reachable at `localhost:9092`.

---

### 2️⃣ Start the app

```bash
./gradlew bootRun
```

Spring Boot will start on **http://localhost:8080**  
and initialize the in-memory H2 database with sample jackpot data from `data.sql`.

---

## 🧠 API Endpoints

### 🎯 Place a Bet
```bash
POST /bets
Content-Type: application/json

{
  "userId": "1",
  "jackpotId": "1",
  "amount": "150.00"
}
```

**Response:**
```json
{
  "status": "PLACE_BET_SUCCESS"
}
```

This publishes a `PLACE_BET_EVENT` message to Kafka.

---

### 💥 Evaluate Jackpot
```bash
POST /bets/{betId}/evaluate
```

**Response (Win Example):**
```json
{
  "won": true,
  "betId": 3,
  "jackpotId": 1,
  "rewardAmount": "1037.5000",
  "evaluatedAt": "2025-10-20T20:02:09.891163717Z"
}
```

**Response (Lose Example):**
```json
{
  "win": false,
  "betId": 4,
  "jackpotId": 1,
  "rewardAmount": 0,
  "evaluatedAt": "2025-10-20T11:42:34.010Z"
}
```

---

## 🧾 H2 Database Console

The service uses an in-memory H2 DB.  
To explore data during development:

1. Open [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
2. Use the following credentials:

| Property | Value |
|-----------|--------|
| JDBC URL | `jdbc:h2:mem:jackpotdb` |
| Username | `sa` |
| Password | *(empty)* |

---

## 🗃️ Default Data (from `data.sql`)

```sql
INSERT INTO jackpots (
    initial_pool, pool_amount, contribution_type,
    reward_type, fixed_chance, min_chance, cap_pool, version
) VALUES (
             1000.0000, 1000.0000, 'FIXED_PERCENT',
             'FIXED_CHANCE', 0.05000, NULL, NULL, 0
         );

INSERT INTO jackpots (
    initial_pool, pool_amount, contribution_type,
    reward_type, fixed_chance, min_chance, cap_pool, version
) VALUES (
             5000.0000, 5000.0000, 'VARIABLE_PERCENT',
             'VARIABLE_CHANCE', NULL, 0.00500, 10000.0000, 0
         );
```

---

## ⚙️ Configuration Reference

```properties
# H2 Database
spring.datasource.url=jdbc:h2:mem:jackpotdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true
spring.h2.console.settings.web-allow-others=true

# Kafka
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer

# Topics
app.topics.bets=jackpot-events
app.topics.bets.dlq=jackpot-bets.dlq
```

---

## 🧩 Key Packages

| Package                | Responsibility |
|------------------------|----------------|
| `rest`                 | REST endpoints (BetResource) |
| `service`              | Core domain logic (KafkaBetService, RewardEvaluationService) |
| `kafka`                | Producer & Consumer integration |
| `data.model`           | JPA entities (Jackpot, BetEntity, JackpotContribution, JackpotReward) |
| `data.dal`             | Repositories for persistence |
| `service.reward`       | Reward configuration strategies & factory |
| `service.contribution` | Jackpot contribution strategies |

---

## 🧪 Testing

### Run Unit Tests
```bash
./gradlew test
```
## 🧱 Design Principles

- **Event-driven architecture** via Kafka
- **Domain-oriented design** (Entities, Repositories, Services)
- **Idempotent processing** for consumers
- **Optimistic locking** on jackpots (`@Version`)
- **Configurable strategies** for contributions and rewards
- **Clean separation** between API, application, and domain layers

---

## 🧰 Future Improvements

- Add end-to-end integration tests (mock Kafka)
- Add monitoring/metrics for jackpots (e.g. Micrometer)
- Add distributed tracing (OpenTelemetry)
- Replace H2 with PostgreSQL/MySQL
- Expose Swagger/OpenAPI documentation

---

## 🏁 Summary

✅ Implements all required features from the home assignment:
- Bet creation → Kafka event → processing → jackpot contribution → reward evaluation.
- Modular, testable design with clear layering and extensibility for future reward logic.

---

**Author:** Rovshan Akbarov  
**Year:** 2025  
**Tech:** Spring Boot, Kafka, H2, Gradle, Java 17+
