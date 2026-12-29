# Expense Tracker API

A RESTful Expense Tracker API built with **Java 21 and Spring Boot**. The application allows users to manage their personal expenses, organize transactions by category, filter records and generate spending summaries.

The project uses PostgreSQL for persistent data storage, Spring Security with JWT for authentication, and Docker Compose for containerized deployment.

## Features

### Authentication and Security
- User registration and login.
- JWT-based authentication.
- Password hashing using BCrypt.
- Stateless authentication with Spring Security.
- Authenticated users can access their expense resources.
- Ownership checks prevent users from accessing, updating or deleting other users' expenses.

### Expense Management
- Create, retrieve, update and delete expenses.
- Organize expenses using predefined categories.
- Filter expenses by category.
- Filter expenses by date range.
- Filter expenses by amount range.
- Filter expenses by category and month.
- Generate monthly spending summaries.
- Generate category-based spending summaries.

### Additional Features
- Pagination and sorting using Spring Data JPA.
- Request validation using Jakarta Bean Validation.
- Centralized exception handling.
- Interactive API documentation using Swagger UI and OpenAPI.
- PostgreSQL database integration.
- Docker containerization.
- Service-layer unit testing using JUnit and Mockito.

**Authorization status:** Ownership enforcement currently covers expense creation, retrieval, updating, deletion, category filtering and date-range filtering. Additional summary and filtering methods are still being updated to enforce the same ownership rules.

## Technologies

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Backend framework |
| Spring Web | REST API development |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| BCrypt | Password hashing |
| Spring Data JPA | Database access |
| Hibernate | Object-relational mapping |
| PostgreSQL 17 | Relational database |
| Maven | Dependency management |
| Docker | Application containerization |
| Docker Compose | Multi-container orchestration |
| Springdoc OpenAPI | API documentation |
| Swagger UI | Interactive API exploration |
| JUnit | Unit testing |
| Mockito | Mocking dependencies |
| Git & GitHub | Version control |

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
│   │       └── application.properties
│   │
│   └── test/
│       └── java/
│           └── com/expensetracker/
│
├── .dockerignore
├── .gitignore
├── Dockerfile
├── compose.yaml
├── pom.xml
└── README.md
```

## Expense Categories

The application supports the following categories:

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

Make sure you have installed:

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
JWT_SECRET=your_long_random_jwt_secret
```

Use strong, randomly generated values for both variables.

**Important:** Never commit your `.env` file or expose database credentials or JWT signing secrets in your repository.

### 3. Start the application

Build the Docker image and start the application and PostgreSQL database:

```bash
docker compose up -d --build
```

Docker Compose will:

- Build the Spring Boot application using the Dockerfile.
- Start a PostgreSQL 17 container.
- Create the application database.
- Wait for PostgreSQL to become healthy before starting Spring Boot.
- Connect the application to PostgreSQL through the Docker network.

### 4. Access the API

Once the containers are running, the application will be available at:

```text
http://localhost:8080
```

### 5. Explore API Documentation

Swagger UI provides an interactive interface to explore and test the available endpoints.

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

## Authentication

The API uses JWT authentication to protect expense endpoints.

### Register

```http
POST /api/auth/register
```

Example request:

```json
{
  "name": "John",
  "email": "john@example.com",
  "password": "password123"
}
```

### Login

```http
POST /api/auth/login
```

Example request:

```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

After successful authentication, the API provides a JWT.

### Access protected endpoints

Include the JWT in the `Authorization` header:

```http
Authorization: Bearer <your-jwt-token>
```

All expense endpoints require authentication.

Each authenticated user works with their own expenses. The application uses the authenticated user's identity to associate new expenses with their owner and enforce ownership checks.

## API Endpoints

### Authentication

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/api/auth/register` | Register a new user | Public |
| POST | `/api/auth/login` | Authenticate and obtain a JWT | Public |

### Expense Management

Base path: `/api/expenses`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/expenses` | Create an expense |
| GET | `/api/expenses` | Retrieve expenses with pagination |
| GET | `/api/expenses/{id}` | Retrieve an expense by ID |
| PUT | `/api/expenses/{id}` | Update an expense |
| DELETE | `/api/expenses/{id}` | Delete an expense |
| GET | `/api/expenses/category/{category}` | Filter expenses by category |
| GET | `/api/expenses/date-range` | Filter expenses by date range |
| GET | `/api/expenses/monthly-summary` | Generate a monthly spending summary |
| GET | `/api/expenses/amount-range` | Filter expenses by amount |
| GET | `/api/expenses/category-summary` | Generate category-based summaries |
| GET | `/api/expenses/filter` | Filter expenses by category and month |

All expense endpoints require a valid JWT.

## Pagination and Sorting

The expense retrieval endpoint supports pagination and sorting using Spring Data JPA.

Example request:

```http
GET /api/expenses?page=0&size=10&sort=date,desc
```

This retrieves the first page containing up to 10 expenses, sorted by date in descending order.

Pagination parameters:

| Parameter | Description |
|---|---|
| `page` | Page number (zero-based) |
| `size` | Number of records per page |
| `sort` | Field and sorting direction |

The response includes pagination metadata such as:

- `content`: Expenses in the requested page.
- `totalElements`: Total number of expenses.
- `totalPages`: Total number of available pages.
- `number`: Current page number.
- `size`: Requested page size.
- `first`: Whether this is the first page.
- `last`: Whether this is the last page.

## Docker Commands

Check running containers:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs -f app
```

Stop the containers:

```bash
docker compose stop
```

Restart the containers:

```bash
docker compose start
```

Stop and remove containers:

```bash
docker compose down
```

Rebuild the application after modifying the source code:

```bash
docker compose up -d --build
```

**Note:** PostgreSQL data is stored in a named Docker volume, so it persists when containers are stopped or removed. Using `docker compose down -v` will also delete the volume and its database data.

## Testing

The project includes service-layer unit tests using JUnit 5 and Mockito.

Run the tests with Maven:

```bash
./mvnw clean test
```

The tests cover service functionality, repository interactions, expense operations and ownership validation.

## Future Improvements

Potential features to expand the project:

- Complete ownership enforcement across all summary and filtering endpoints.
- Redis caching for frequently requested data.
- Database schema migrations using Flyway.
- Integration testing.
- CI/CD pipeline and automated deployment.
- Additional security improvements.

## Author

**Adil Inmouh**

Computer Science Student | Aspiring Java Backend Developer

GitHub: https://github.com/AdilInm2000