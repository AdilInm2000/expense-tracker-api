# Expense Tracker API

A RESTful Expense Tracker API built with **Java 21 and Spring Boot**. The application allows users to manage expenses, organize transactions by category, filter records and generate spending summaries.

The project uses PostgreSQL for persistent data storage and Docker Compose for containerized application deployment.

## Features

- **Expense Management:** Create, retrieve, update and delete expenses.
- **Category Management:** Organize expenses using predefined categories.
- **Filtering:** Filter expenses by category, date range, amount range and month.
- **Spending Summaries:** Calculate total expenses and expense counts grouped by category or month.
- **Pagination:** Retrieve expenses in smaller pages using Spring Data JPA.
- **Data Validation:** Validate incoming requests using Jakarta Bean Validation.
- **Exception Handling:** Centralized exception handling with meaningful HTTP responses.
- **API Documentation:** Interactive API documentation using Swagger UI and OpenAPI.
- **Database Integration:** Persist data using Spring Data JPA and PostgreSQL.
- **Containerization:** Run the application and database using Docker Compose.
- **Unit Testing:** Test service-layer functionality using JUnit and Mockito.

## Technologies

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA | Database access and persistence |
| Hibernate | Object-relational mapping |
| PostgreSQL 17 | Relational database |
| Maven | Dependency management and build automation |
| Docker | Application containerization |
| Docker Compose | Multi-container orchestration |
| Springdoc OpenAPI | API documentation |
| Swagger UI | Interactive API exploration |
| JUnit | Unit testing |
| Mockito | Mocking dependencies in tests |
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
│   │   │       ├── service/
│   │   │       ├── repository/
│   │   │       ├── model/
│   │   │       ├── dto/
│   │   │       ├── mapper/
│   │   │       └── exception/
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

Make sure you have the following installed:

- Docker
- Docker Compose

### 1. Clone the repository

```bash
git clone https://github.com/AdilInm2000/expense-tracker-api.git
```

Navigate into the project directory:

```bash
cd expense-tracker-api
```

### 2. Configure environment variables

Create a `.env` file in the project root:

```env
DB_PASSWORD=your_secure_password
```

Use a secure password of your choice.

**Important:** Never commit your `.env` file or expose database credentials in your repository.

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

Open:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

## API Endpoints

The base URL is:

```text
/api/expenses
```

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
| GET | `/api/expenses/category-summary` | Generate spending summaries by category |
| GET | `/api/expenses/filter` | Filter expenses by category and month |

## Pagination

The expense retrieval endpoint supports pagination using Spring Data JPA.

Example request:

```http
GET /api/expenses?page=0&size=10
```

This retrieves the first page containing up to 10 expenses.

Pagination parameters:

| Parameter | Description | Default |
|---|---|---|
| `page` | Page number (zero-based) | 0 |
| `size` | Number of records per page | 20 |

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

The project includes service-layer unit tests using JUnit and Mockito.

Run the tests with Maven:

```bash
./mvnw clean test
```

## Future Improvements

Potential features to expand the project:

- Sorting and more advanced pagination options.
- Spring Security authentication and authorization.
- JWT-based authentication.
- Redis caching for frequently requested data.
- Database schema migration using Flyway.
- Integration testing.
- CI/CD pipeline and deployment.

## Author

**Adil Inmouh**

Computer Science Student | Aspiring Java Backend Developer

GitHub: https://github.com/AdilInm2000