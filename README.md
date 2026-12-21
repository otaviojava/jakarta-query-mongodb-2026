# jakarta-query-mongodb-2026
Explore Jakarta Query — Jakarta Common Query Language — with MongoDB, Eclipse JNoSQL, and Java SE through practical examples covering filtering, temporal expressions, scalar functions, arithmetic operations, and advanced query capabilities.

## 1. Introduction

This repository is the reference implementation for a series of technical articles on **Jakarta Query** (Jakarta Common Query Language, JCQL). Each example is a small, independent Java SE application that bootstraps CDI (Weld SE), inserts a deterministic `Product` catalog into MongoDB and runs string-based Jakarta Query statements through the Jakarta NoSQL `Template` API (`Template.query()` and `Template.typedQuery()`) with named parameters.

MongoDB is only the demonstration database. Jakarta Query is a database-agnostic query language, and the examples are meant to teach the language rather than MongoDB.

> **Note:** Jakarta Query and Jakarta NoSQL 1.1 are still under development, and Eclipse JNoSQL `2.0.0-M2` is a **milestone** release. APIs, syntax and behavior may change before the final releases.

> **Database-specific limitations:** the set of supported operators and functions depends on the Eclipse JNoSQL driver and on the underlying database. This project only uses syntax verified against Eclipse JNoSQL `2.0.0-M2` with MongoDB. For example, the `2.0.0-M2` query string has no `LIMIT` clause, so `SortingQueryApp` limits results on the result stream instead (`stream().limit(3)`).

## 2. Technology stack

| Technology | Version |
|---|---|
| Java | 21 |
| Eclipse JNoSQL (`jnosql-mongodb`) | 2.0.0-M2 |
| Jakarta NoSQL API | 1.1.0-M4 (transitive, Template API) |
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

## 7. Running the examples

All examples live in the `com.github.otaviojava.query.basics` package. Each one has its own `main` method, populates the sample catalog through `ProductData` and can be run independently. Select the class with `-Dmain.class`:

```bash
mvn exec:java -Dmain.class=com.github.otaviojava.query.basics.BasicQueryApp
```

| Application class | Jakarta Query functionality |
|---|---|
| `BasicQueryApp` | Selecting all products, filtering by an attribute, named parameters |
| `ComparisonQueryApp` | `=`, `<>`, `>`, `>=`, `<`, `<=`, boolean `TRUE` / `FALSE` |
| `LogicalQueryApp` | `AND`, `OR`, `NOT`, parentheses, operator precedence |
| `PredicateQueryApp` | `BETWEEN`, `IN`, `LIKE`, `IS NULL`, `IS NOT NULL` |
| `SortingQueryApp` | `ORDER BY` ascending, descending and by multiple attributes; limiting results with `stream().limit(n)` |
| `CountQueryApp` | `SELECT COUNT(this)` with and without conditions and named parameters |
| `DeleteQueryApp` | `DELETE FROM` with conditions and named parameters, with before/after results |

Replace `BasicQueryApp` with any class from the table, for example:

```bash
mvn exec:java -Dmain.class=com.github.otaviojava.query.basics.ComparisonQueryApp
```

### Sample dataset

`ProductData` loads the catalog from `src/main/resources/data/products.json` (via JSON-B) and upserts its 14 products, which have fixed UUIDs, prices and creation dates (including prices exactly at 100 and 500, products sharing name prefixes, unavailable products and products without a `cost`). To add scenarios for new examples, append entries with new fixed ids to that file. Running any example repeatedly never creates duplicates and never removes documents outside the catalog. `DeleteQueryApp` only deletes documents whose id belongs to the catalog and restores it afterwards.

The original smoke test (`mvn exec:java`) inserts different random-UUID products and **clears the whole `Product` collection** first. If you run it, the counts in the examples will include its leftovers, so prefer the classes above.

## 8. Expected output

Weld and MongoDB driver log lines are omitted. Output of `BasicQueryApp` (last two queries):

```text
JCQL:       FROM Product WHERE category = :category
Parameters: {category=MONITOR}
Results (3):
  4K Monitor                   MONITOR     price=499.99  cost=320.0  stock=8  active=true
  Ultrawide Monitor            MONITOR     price=500.0   cost=340.0  stock=5  active=true
  Curved Gaming Monitor        MONITOR     price=799.0   cost=520.0  stock=0  active=false

JCQL:       FROM Product WHERE category = :category AND price > :price
Parameters: {category=HEADPHONES, price=100}
Results (1):
  Noise-Cancelling Headphones  HEADPHONES  price=349.0   cost=190.0  stock=12 active=true
```

Every application prints the JCQL statement, the bound parameters and the results. Because the catalog is deterministic, the results are the same on every run.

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
