# Course Search Application

A Spring Boot application that provides course search functionality using Elasticsearch.

## 🚀 Features

- **Full-text search** across course titles and descriptions with fuzzy matching
- **Multiple filters**: category, type, age range, price range, start date
- **Sorting options**: by upcoming sessions, price (ascending/descending)
- **Pagination support**
- **Autocomplete suggestions**
- **Auto-indexing** of sample data on startup
- **RESTful API** with JSON responses

## 🛠️ Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Data Elasticsearch
- Elasticsearch 8.8.0 (in Docker)
- Docker & Docker Compose
- Maven
- Lombok

## 📁 Project Structure

```
course-search-App/
├── src/
│   └── main/
│       ├── java/com/example/coursesearch/
│       │   ├── CourseSearchApplication.java
│       │   ├── config/
│       │   ├── controller/
│       │   ├── document/
│       │   ├── dto/
│       │   ├── repository/
│       │   └── service/
│       └── resources/
│           ├── application.yml
│           └── sample-courses.json
├── docker-compose.yml
├── pom.xml
└── README.md
```

## ⚡ Quick Start

### 1. Prerequisites

- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- Git

### 2. Clone the Repository

```bash
git clone https://github.com/1SNawazJ/course-search-App.git
cd course-search-App
```

### 3. Start Elasticsearch

```bash
docker-compose up -d
```

Wait until it answers before you start the app, because the app loads the sample courses when it starts:

```bash
curl http://localhost:9200
```

### 4. Build & Run the Application

```bash
mvn clean package
mvn spring-boot:run
```

### 5. Verify Health

```bash
curl http://localhost:8080/api/health
```

---

## 🔎 API Endpoints

### Search Courses

**GET** `/api/search`

**Parameters**:

- `q`: search keyword
- `category`: category filter
- `type`: ONE_TIME, COURSE, CLUB
- `minAge`, `maxAge`: age filter
- `minPrice`, `maxPrice`: price filter
- `startDate`: ISO date (e.g. 2025-08-15T00:00:00Z)
- `sort`: `upcoming`, `priceAsc`, `priceDesc`
- `page`, `size`: pagination

#### Example Calls

```bash
curl "http://localhost:8080/api/search?q=math"
curl "http://localhost:8080/api/search?minPrice=100&maxPrice=200&sort=priceAsc"
curl "http://localhost:8080/api/search?type=CLUB&page=1&size=5"
curl "http://localhost:8080/api/search?startDate=2025-08-20T00:00:00Z"
```

### Autocomplete Suggestions

**GET** `/api/search/suggest?q=phy`

```bash
curl "http://localhost:8080/api/search/suggest?q=phy"
```

---

## 🗃️ Sample Data

50 courses in `src/main/resources/sample-courses.json` with:

- Various categories (Math, Science, Art, etc.)
- Types: COURSE, CLUB, ONE_TIME
- Different ages, prices, dates

---

## 🧪 Tests

There are no automated tests yet.

## 🧼 Reload Data

The sample courses load only when the index is empty. To load them again, delete the stored data and start over:

```bash
docker-compose down -v
docker-compose up -d
```

## 🧠 Design Notes

- Uses **Spring Data Elasticsearch** repositories
- Filters use `filter` context (not `must`) for performance
- Title is boosted (`^2.0`) in full-text match
- Fuzzy matching (`AUTO`) forgives small typos: `chemstry` still finds “Chemistry Lab Adventures”
- Autocomplete via wildcard prefix

## 📊 Elasticsearch Admin

```bash
curl http://localhost:9200/courses/_mapping
curl http://localhost:9200/courses/_count
```

(Optional) Access Kibana at: [http://localhost:5601](http://localhost:5601)

## 📎 License

This project is built for educational/assignment use.
