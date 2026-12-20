# jakarta-query-mongodb-2026
Explore Jakarta Query — Jakarta Common Query Language — with MongoDB, Eclipse JNoSQL, and Java SE through practical examples covering filtering, temporal expressions, scalar functions, arithmetic operations, and advanced query capabilities.

## 1. Introduction

This project is the reference implementation for a series of technical articles on **Jakarta Query** (JCQL). At this stage it only validates the infrastructure: it starts CDI in Java SE, connects to a local MongoDB, inserts sample `Product` records through the Jakarta NoSQL `Template` and runs a first string-based query using `Template.typedQuery()` with a named parameter. More Jakarta Query examples will be added on top of this foundation.

> **Note:** Jakarta Query and Jakarta NoSQL 1.1 are still under development, and Eclipse JNoSQL `2.0.0-M2` is a **milestone** release. APIs and behavior may change before the final releases.

## 2. Technology stack

| Technology | Version |
|---|---|
| Java | 21 |
| Eclipse JNoSQL (`jnosql-mongodb`) | 2.0.0-M2 |
| Jakarta NoSQL API | 1.1.0-M4 (transitive) |
| Weld SE | 6.0.2.Final |
| MicroProfile Config (SmallRye) | 3.1 / 3.12.4 |
| MongoDB | 8.0 |
| Maven | 3.9+ |

## 3. Prerequisites

- JDK 21
- Maven 3.9 or newer
- Docker

## 4. Running MongoDB locally using Docker

```bash
docker run -d --name mongodb-jakarta-query -p 127.0.0.1:27017:27017 mongo:8.0
```

The port is bound to `127.0.0.1` only. **This MongoDB instance runs without authentication and is intended only for local development and demonstrations. Never use this setup in production.**

## 5. Database configuration

Configuration lives in `src/main/resources/META-INF/microprofile-config.properties`:

```properties
jnosql.document.database=jakarta-query
jnosql.mongodb.host=localhost:27017
```

## 6. Building the application

```bash
mvn clean compile
```

## 7. Running the application

```bash
mvn exec:java
```

## 8. Expected output

Weld and MongoDB driver log lines are omitted. Ids and timestamps will differ:

```text
Electronics products:
  Product[id=ed77460e-9a5c-4160-aa7f-6b374e83a238, name=Mechanical Keyboard, category=Electronics, price=149.9, cost=89.5, stock=25, minimumStock=5, createdAt=2026-12-20T09:45:53.464680]
  Product[id=0ba3a406-f7a8-4796-a207-65ea2def72f0, name=Wireless Mouse, category=Electronics, price=59.9, cost=30.0, stock=3, minimumStock=10, createdAt=2026-12-20T09:45:53.464697]
```

The application clears the `Product` collection on each run, then inserts three products (two Electronics, one Furniture) and queries with:

```java
template.typedQuery("FROM Product WHERE category = :category ORDER BY name", Product.class)
        .bind("category", "Electronics")
        .result();
```

## 9. Stopping and removing the MongoDB container

```bash
docker stop mongodb-jakarta-query
docker rm mongodb-jakarta-query
```

## 10. References

- [Eclipse JNoSQL](https://www.jnosql.org/)
- [Jakarta Query](https://jakarta.ee/specifications/query/)
- [Jakarta NoSQL](https://jakarta.ee/specifications/nosql/)
- [Reference examples](https://github.com/JNOSQL/demos-se)
