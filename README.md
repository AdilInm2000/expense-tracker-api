# Expense Tracker API

A RESTful Expense Tracker API built with **Java 21 and Spring Boot**. The application allows users to manage expenses, organize transactions by category, apply filters, and generate spending summaries.

The project uses PostgreSQL for persistent data storage and Docker Compose for containerized deployment. It also implements JWT-based authentication using Spring Security to protect API endpoints.

## Features

### Expense Management
- Create, retrieve, update and delete expenses.
- Organize expenses using predefined categories.
- Filter expenses by category, date range and amount range.
- Filter expenses by category and month.
- Generate monthly and category-based spending summaries.
- Pagination and sorting when retrieving expenses.

### Authentication & Security
- User registration and login.
- Password hashing using BCrypt.
- JWT generation using JJWT.
- JWT signature verification and expiration.
- Custom JWT authentication filter.
- Stateless authentication with Spring Security.
- Protected REST API endpoints.

### Additional Features
- Request validation using Jakarta Bean Validation.
- Centralized exception handling with meaningful HTTP responses.
- API documentation using Swagger UI and OpenAPI.
- Unit testing with JUnit 5 and Mockito.
- PostgreSQL database integration.
- Docker and Docker Compose support.

## Technologies

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Backend framework |
| Spring Web | REST API development |
| Spring Security | Authentication and endpoint protection |
| JJWT | JWT generation and validation |
| BCrypt | Password hashing |
| Spring Data JPA | Database access |
| Hibernate | ORM |
| PostgreSQL 17 | Relational database |
| Maven | Dependency management |
| Docker | Application containerization |
| Docker Compose | Multi-container orchestration |
| Springdoc OpenAPI | API documentation |
| Swagger UI | Interactive API documentation |
| JUnit 5 | Unit testing |
| Mockito | Mocking dependencies |
| Git & GitHub | Version control |

## Authentication Flow

The API uses stateless JWT authentication.

1. A user registers through the registration endpoint.
2. The password is hashed using BCrypt before being stored.
3. The user logs in with their email and password.
4. The application verifies the credentials.
5. A signed JWT is generated and returned to the user.
6. The client includes the token in the `Authorization` header when accessing protected endpoints.
7. Spring Security validates the token through a custom authentication filter.

Example authorization header:

```http
Authorization: Bearer <your-jwt-token>
```

The JWT contains the user's email as its subject and includes issuance and expiration timestamps.

## Project Structure

```text
expense-tracker-api/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/expensetracker/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── exception/
│   │   │       ├── mapper/
│   │   │       ├── model/
│   │   │       ├── repository/
│   │   │       ├── security/
│   │   │       └── service/
│   │   │
│   │   └── resources/
│   │       └── application.properties/
│   │
│   └── test/
│       └── java/
│
├── .dockerignore
├── .gitignore
├── Dockerfile
├── compose.yaml
├── pom.xml
├── mvnw
└── README.md
```

## Expense Categories

The application supports the following predefined categories:

- FOOD
- TRANSPORT
- BILLS
- ENTERTAINMENT
- HEALTH
- SHOPPING
- EDUCATION
- TRAVEL
- OTHER

## Getting Started

### Prerequisites

Make sure you have the following installed:

- Java 21
- Docker
- Docker Compose
- Git

### 1. Clone the repository

```bash
git clone https://github.com/AdilInm2000/expense-tracker-api.git

cd expense-tracker-api
```

### 2. Configure environment variables

Create a `.env` file in the project root:

```env
DB_PASSWORD=your_secure_database_password
JWT_SECRET=your_base64_encoded_jwt_secret
```

Generate a secure JWT secret using:

```bash
openssl rand -base64 32
```

Copy the generated value into `JWT_SECRET`.

**Important:** Never commit your `.env` file or expose database credentials and JWT secrets in your repository.

### 3. Start the application

Build the Docker image and start the application and PostgreSQL database:

```bash
docker compose up -d --build
```

Docker Compose will:

- Build the Spring Boot application.
- Start a PostgreSQL 17 container.
- Create the application database.
- Pass database credentials and the JWT secret to the application container.
- Wait for PostgreSQL to become healthy before starting Spring Boot.
- Connect the application to PostgreSQL through the Docker network.

### 4. Access the API

Application:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

Note: Spring Security currently protects all endpoints except `/api/auth/**`. Swagger endpoints may also require authentication unless explicitly permitted in the security configuration.

## API Endpoints

### Authentication

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/api/auth/register` | Register a new user | Public |
| POST | `/api/auth/login` | Authenticate and receive a JWT | Public |

### Expense Management

All expense endpoints require a valid JWT.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/expenses` | Create an expense |
| GET | `/api/expenses` | Retrieve expenses with pagination and sorting |
| GET | `/api/expenses/{id}` | Retrieve an expense by ID |
| PUT | `/api/expenses/{id}` | Update an expense |
| DELETE | `/api/expenses/{id}` | Delete an expense |
| GET | `/api/expenses/category/{category}` | Filter expenses by category |
| GET | `/api/expenses/date-range` | Filter expenses by date range |
| GET | `/api/expenses/monthly-summary` | Retrieve monthly spending summary |
| GET | `/api/expenses/amount-range` | Filter expenses by amount |
| GET | `/api/expenses/category-summary` | Retrieve spending grouped by category |
| GET | `/api/expenses/filter` | Filter expenses by category and month |

### Pagination and Sorting

The expense listing endpoint supports pagination and sorting.

Example:

```http
GET /api/expenses?page=0&size=10&sort=date,desc
```

Supported parameters:

| Parameter | Description |
|---|---|
| `page` | Page number, starting from 0 |
| `size` | Number of records per page |
| `sort` | Property and sorting direction |

Examples:

```text
/api/expenses?page=0&size=10&sort=date,desc

/api/expenses?page=0&size=10&sort=amount,desc

/api/expenses?page=0&size=10&sort