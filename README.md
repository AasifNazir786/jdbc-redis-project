# JDBC + Redis Student Management API

A backend REST API built using **Java, Spring Boot, Spring JDBC, MySQL, and Redis**. This project demonstrates how to build database-driven applications using JDBC without relying on Spring Data JPA or Hibernate, and how to integrate Redis for caching frequently accessed data.

## 🚀 Tech Stack

- **Java:** 25
- **Framework:** Spring Boot 4.2.0
- **Database:** MySQL
- **Database Access:** Spring JDBC (JdbcTemplate)
- **Caching:** Redis
- **Redis Integration:** Spring Data Redis (StringRedisTemplate)
- **Build Tool:** Maven
- **API Testing:** Postman

## 📌 Project Overview

The application provides RESTful APIs to manage student records.

It uses MySQL as the primary database and Redis as an in-memory caching layer to reduce unnecessary database queries and improve read performance.

Instead of using ORM frameworks such as Hibernate, all database operations are performed using **JdbcTemplate and SQL queries**.

## ✨ Features

- Create a new student.
- Insert multiple students using batch processing.
- Retrieve a student by ID.
- Retrieve all students.
- Update existing student information.
- Delete a student by ID.
- Basic input validation.
- Email normalization before persistence.
- Redis caching for individual student lookups and student lists.
- Cache expiration using a 10-minute TTL.
- Cache invalidation after database modifications.
- Parameterized SQL queries using JdbcTemplate.

## 🏗️ Architecture

The application follows a layered architecture:

```text
Client (Postman)
       |
       v
StudentController
       |
       v
StudentService
       |
       v
StudentRepository
       |
       +------------------+
       |                  |
       v                  v
     MySQL               Redis
  (Primary DB)          (Cache)
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses |
| Service | Contains business logic and validation |
| Repository | Handles SQL queries and Redis operations |
| Model | Represents the Student entity |

## 📂 Project Structure

```text
jdbc-redis-project/
│
├── src/
│   ├── main/
│   │   ├── java/com/example/jdbc_redis_project/
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   └── StudentController.java
│   │   │   │
│   │   │   ├── model/
│   │   │   │   └── Student.java
│   │   │   │
│   │   │   ├── repository/
│   │   │   │   └── StudentRepository.java
│   │   │   │
│   │   │   ├── service/
│   │   │   │   ├── StudentService.java
│   │   │   │   └── StudentNotFoundException.java
│   │   │   │
│   │   │   └── JdbcRedisProjectApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## 🗄️ Database Configuration

Create the MySQL database:

```sql
CREATE DATABASE jdbc_redis;

USE jdbc_redis;
```

Create the student table:

```sql
CREATE TABLE student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    age INT NOT NULL
);
```

Configure MySQL in `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/jdbc_redis
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

Replace `YOUR_PASSWORD` with your local MySQL password. Do not commit real credentials to GitHub.

## ⚡ Redis Configuration

Make sure Redis is running locally.

Configure Redis in `application.properties`:

```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.timeout=2000ms
```

Check the Redis connection:

```bash
redis-cli ping
```

Expected response:

```text
PONG
```

## 🔄 Redis Caching Strategy

The application uses Redis to cache frequently accessed student data.

### Cache Keys

| Redis Key | Description |
|---|---|
| `student:{id}` | Individual student cache |
| `students:all` | Complete student list cache |

### Cache Expiration

Cached data is configured with a **10-minute TTL**.

### Cache Flow

**1. Get student by ID**

- Check whether the student exists in Redis.
- If cached, return the cached data.
- Otherwise, retrieve the student from MySQL.
- Store the result in Redis.

**2. Get all students**

- Check Redis for the student list.
- If cached, return the cached list.
- Otherwise, retrieve all students from MySQL.
- Store the result in Redis.

**3. Create, update, and delete**

- Perform the database operation.
- Invalidate the affected cache entries.
- Allow subsequent requests to retrieve fresh data from MySQL.

## 🌐 REST API Endpoints

Base URL:

```text
http://localhost:8080/api/students
```

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/students` | Create a student |
| POST | `/api/students/bulk` | Insert multiple students |
| GET | `/api/students/{id}` | Get student by ID |
| GET | `/api/students` | Get all students |
| PUT | `/api/students/{id}` | Update a student |
| DELETE | `/api/students/{id}` | Delete a student |

### 1. Create Student

**POST** `/api/students`

Request body:

```json
{
    "name": "John Doe",
    "email": "john@example.com",
    "age": 23
}
```

### 2. Bulk Insert Students

**POST** `/api/students/bulk`

Request body:

```json
[
    {
        "name": "John Doe",
        "email": "john@example.com",
        "age": 23
    },
    {
        "name": "Alice Smith",
        "email": "alice@example.com",
        "age": 22
    },
    {
        "name": "Robert Brown",
        "email": "robert@example.com",
        "age": 24
    }
]
```

### 3. Get Student By ID

**GET** `/api/students/1`

### 4. Get All Students

**GET** `/api/students`

### 5. Update Student

**PUT** `/api/students/1`

Request body:

```json
{
    "name": "John Updated",
    "email": "john.updated@example.com",
    "age": 25
}
```

### 6. Delete Student

**DELETE** `/api/students/1`

## ▶️ Getting Started

### Prerequisites

Make sure you have installed:

- Java 25 or later
- Maven (optional if using Maven Wrapper)
- MySQL
- Redis

### Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/jdbc-redis-project.git
```

Navigate into the project:

```bash
cd jdbc-redis-project
```

### Start MySQL and Redis

Make sure both services are running and the database has been created.

### Run the Application

Using Maven Wrapper:

```bash
./mvnw spring-boot:run
```

Or using Maven:

```bash
mvn spring-boot:run
```

The application will start at:

```text
http://localhost:8080
```

## 🧪 Testing

Use Postman to test the REST API endpoints.

You can also run the existing Maven tests using:

```bash
./mvnw test
```

## 🎯 Learning Objectives

This project helped me understand:

- JDBC fundamentals and JdbcTemplate.
- SQL queries and parameterized statements.
- Batch database operations.
- Spring Boot layered architecture.
- Redis fundamentals and data caching.
- Cache expiration and invalidation.
- Integrating MySQL and Redis with Spring Boot.
- Building RESTful APIs.

## 🔮 Future Improvements

- Introduce DTOs for request and response handling.
- Implement global exception handling.
- Improve Redis cache consistency.
- Add comprehensive unit and integration tests.
- Add pagination and sorting.
- Improve database and application-level validation.
- Introduce Spring Security and authentication.

---

**Author:** Aasif Nazir

**Project:** JDBC + Redis Student Management API

**Purpose:** Learning and demonstrating Spring Boot JDBC and Redis integration.
