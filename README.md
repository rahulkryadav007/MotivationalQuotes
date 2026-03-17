# 💬 Motivational Quotes REST API

A clean, layered **Spring Boot REST API** for storing and retrieving motivational quotes.
Built with H2 (in-memory, zero setup) by default — switchable to MySQL with one config change.

---

## 📦 Tech Stack

| Layer      | Technology                        |
|------------|-----------------------------------|
| Framework  | Spring Boot 3.2                   |
| Language   | Java 17                           |
| Database   | H2 (default) / MySQL (bonus)      |
| ORM        | Spring Data JPA + Hibernate       |
| Validation | Jakarta Bean Validation           |
| Testing    | JUnit 5 + Mockito                 |

---

## 🏗️ Project Structure

```
src/main/java/com/quotes/
├── MotivationalQuotesApplication.java   ← Entry point + data seeder
├── controller/
│   └── QuoteController.java             ← REST endpoints
├── service/
│   └── QuoteService.java                ← Business logic
├── model/
│   └── Quote.java                       ← Entity + Category enum
└── repository/
    └── QuoteRepository.java             ← JPA repository
```

---

## 🚀 Running the Application

### Prerequisites
- Java 17+
- Maven 3.6+

### Start
```bash
mvn spring-boot:run
```

The server starts at **http://localhost:8080**

8 sample quotes are automatically seeded on first startup.

---

## 📡 API Endpoints

### 1. GET /quote/random
Returns a single random motivational quote.

```bash
curl http://localhost:8080/quote/random
```
```json
{
  "id": 3,
  "quote": "It does not matter how slowly you go as long as you do not stop.",
  "author": "Confucius",
  "category": "MOTIVATION"
}
```

---

### 2. GET /quotes
Returns all stored quotes.

```bash
curl http://localhost:8080/quotes
```
```json
[
  { "id": 1, "quote": "Success is not final...", "author": "Winston Churchill", "category": "SUCCESS" },
  { "id": 2, "quote": "Believe you can...",      "author": "Theodore Roosevelt", "category": "MOTIVATION" }
]
```

---

### 3. POST /quotes
Adds a new quote. `category` is optional (defaults to `MOTIVATION`).

```bash
curl -X POST http://localhost:8080/quotes \
  -H "Content-Type: application/json" \
  -d '{"quote": "Your time is limited.", "author": "Steve Jobs", "category": "LIFE"}'
```
```
Quote added successfully
```

---

### ✅ BONUS: GET /quotes/category/{category}
Filter quotes by category: `MOTIVATION` | `SUCCESS` | `LIFE`

```bash
curl http://localhost:8080/quotes/category/SUCCESS
```

---

### ✅ BONUS: DELETE /quotes/{id}
Delete a quote by its ID.

```bash
curl -X DELETE http://localhost:8080/quotes/2
```
```
Quote deleted successfully
```

---

## 🗃️ H2 Console (Dev)

Browse the in-memory database at:
```
http://localhost:8080/h2-console
JDBC URL:  jdbc:h2:mem:quotesdb
Username:  sa
Password:  (blank)
```

---

## 🛢️ Switching to MySQL (Bonus)

1. Uncomment `mysql-connector-j` in `pom.xml`
2. Create the database:
   ```sql
   CREATE DATABASE quotesdb;
   ```
3. In `application.properties`, comment out H2 config and uncomment the MySQL block:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/quotesdb
   spring.datasource.username=root
   spring.datasource.password=your_password
   spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
   spring.jpa.hibernate.ddl-auto=update
   ```

---

## 🧪 Running Tests

```bash
mvn test
```

Unit tests cover:
- Random quote retrieval (happy path + empty DB)
- Add quote with and without category
- Delete quote (found + not found)
- Get all quotes

---

## 📋 Quote Categories (Bonus)

| Category   | Description                     |
|------------|---------------------------------|
| MOTIVATION | Drive and determination quotes  |
| SUCCESS    | Achievement and growth quotes   |
| LIFE       | Wisdom and life philosophy      |
