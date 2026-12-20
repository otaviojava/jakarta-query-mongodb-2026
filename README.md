# jakarta-query-mongodb-2026
Explore Jakarta Query — Jakarta Common Query Language — with MongoDB, Eclipse JNoSQL, and Java SE through practical examples covering filtering, temporal expressions, scalar functions, arithmetic operations, and advanced query capabilities.

## 1. Introduction

This project is the reference implementation for a series of technical articles on **Jakarta Query**. At this stage it only validates the infrastructure: it starts CDI in Java SE, connects to a local MongoDB, persists a `Product` and reads it back through a Jakarta Data repository. The Jakarta Query examples will be added on top of this foundation.

> **Note:** Jakarta Query is still under development, and Eclipse JNoSQL `2.0.0-M2` is a **milestone** release. APIs and behavior may change before the final releases.

## 2. Technology stack

| Technology | Version |
|---|---|
| Java | 21 |
| Eclipse JNoSQL (`jnosql-mongodb`) | 2.0.0-M2 |
| Jakarta NoSQL API | 1.1.0-M4 (transitive) |
| Jakarta Data API | 1.1.0-M4 (transitive) |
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

The port is bound to `127.0.0.1` only. **This example runs without MongoDB authentication for tutorial purposes only. Never use this setup in production.**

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

Weld and MongoDB driver log lines are omitted. The id and timestamp will differ:

```text
Saved:     Product{id='6b27a240694134539ab505b1', name='Mechanical Keyboard', category='Electronics', price=149.90, cost=89.50, stock=25, minimumStock=5, createdAt=2026-12-20T09:39:12.199531}
Retrieved: Product{id='6b27a240694134539ab505b1', name='Mechanical Keyboard', category='Electronics', price=149.9, cost=89.5, stock=25, minimumStock=5, createdAt=2026-12-20T09:39:12.199531}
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
- [Jakarta Data](https://jakarta.ee/specifications/data/)
- [Reference examples](https://github.com/JNOSQL/demos-se)
