# Expense Tracker API

A RESTful Expense Tracker API built with **Java 21 and Spring Boot**. The application allows users to manage expenses, organize them by category, filter records and generate spending summaries.

The project uses PostgreSQL for persistent data storage and Docker Compose to simplify application deployment.

## Features

- **Expense Management:** Create, retrieve, update and delete expenses.
- **Category Management:** Organize expenses using predefined categories.
- **Filtering:** Retrieve expenses by category and month.
- **Spending Summaries:** Calculate total expenses and expense counts grouped by category.
- **Data Validation:** Validate incoming requests using Jakarta Bean Validation.
- **Exception Handling:** Centralized exception handling with meaningful HTTP responses.
- **Database Integration:** Persist data using Spring Data JPA and PostgreSQL.
- **Containerization:** Run the application and database using Docker Compose.

## Technologies

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA | Database access and persistence |
| Hibernate | ORM |
| PostgreSQL 17 | Relational database |
| Maven | Dependency management and build automation |
| Docker | Application containerization |
| Docker Compose | Multi-container orchestration |
| Git & GitHub | Version control |

## Project Structure

```text
expense-tracker-api/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/expensetracker/
│       │       ├── controller/
│       │       ├── service/
│       │       ├── repository/
│       │       ├── entity/
│       │       ├── dto/
│       │       ├── mapper/
│       │       └── exception/
│       │
│       └── resources/
│           └── application.properties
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

PostgreSQL is exposed on host port `5433`.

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

To rebuild the application after modifying the source code:

```bash
docker compose up -d --build
```

**Note:** PostgreSQL data is stored in a named Docker volume, so it persists when containers are stopped or removed. Using `docker compose down -v` will also delete the volume and its database data.

## API Functionality

The API provides endpoints for:

| Functionality | Description |
|---|---|
| Expense CRUD | Create, retrieve, update and delete expenses |
| Category filtering | Filter expenses by category |
| Monthly filtering | Retrieve expenses for a specific month |
| Category and month filtering | Combine category and monthly filters |
| Category summaries | Calculate total spending and expense counts per category |

## Future Improvements

Potential features to expand the project:

- Redis caching for frequently requested summaries.
- Spring Security authentication and authorization.
- JWT-based authentication.
- Unit and integration testing.
- API documentation with Swagger / OpenAPI.

## Author

**Adil Inmouh**

Computer Science Student | Aspiring Java Backend Developer

GitHub: https://github.com/AdilInm2000