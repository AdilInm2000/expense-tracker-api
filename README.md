# Expense Tracker API

A RESTful Expense Tracker API built with **Java 21** and **Spring Boot**. The application allows users to securely manage personal expenses, organize transactions by category, filter records, and generate spending summaries.

The project uses PostgreSQL for persistent storage, JWT for authentication, Spring Security for authorization, and Docker Compose for containerized deployment.

## Features

- **Expense Management:** Create, retrieve, update, and delete expenses.
- **User Authentication:** Register and log in using email and password.
- **JWT Authentication:** Secure API requests using JSON Web Tokens.
- **Password Encryption:** Hash passwords using BCrypt.
- **User-Specific Authorization:** Users can access and manage only their own expenses.
- **Filtering:** Filter expenses by category, date range, amount range, and month.
- **Spending Summaries:** Generate monthly and category-based summaries.
- **Pagination and Sorting:** Retrieve expenses in pages and sort results.
- **Data Validation:** Validate incoming requests using Jakarta Bean Validation.
- **Exception Handling:** Centralized exception handling with meaningful HTTP responses.
- **API Documentation:** Interactive API documentation using Swagger UI and OpenAPI.
- **Database Integration:** PostgreSQL with Spring Data JPA and Hibernate.
- **Containerization:** Run the application and database using Docker Compose.
- **Testing:** Service-layer unit tests using JUnit and Mockito.

## Technologies

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Backend framework |
| Spring Web | REST API development |
| Spring Security | Authentication and authorization |
| JWT | Stateless authentication |
| BCrypt | Password hashing |
| Spring Data JPA | Database access |
| Hibernate | Object-relational mapping |
| PostgreSQL 17 | Relational database |
| Maven | Dependency management |
| Docker | Containerization |
| Docker Compose | Container orchestration |
| Springdoc OpenAPI | API documentation |
| Swagger UI | Interactive API exploration |
| JUnit | Unit testing |
| Mockito | Dependency mocking |
| Git & GitHub | Version control |

## Authentication and Authorization

The application uses JWT-based authentication with Spring Security.

### Authentication Flow

1. A user registers with their name, email, and password.
2. The password is hashed using BCrypt before being stored.
3. The user logs in with their credentials.
4. The application verifies the credentials and generates a JWT.
5. The client includes the token in subsequent requests.
6. The JWT authentication filter validates the token and establishes the authenticated user's security context.
7. The application identifies the current user and restricts expense operations to that user's records.

### Authentication Endpoints

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/api/auth/register` | Register a new user | Not required |
| POST | `/api/auth/login` | Authenticate and receive a JWT | Not required |

### Protected Endpoints

All `/api/expenses` endpoints require a valid JWT.

Include the token in the HTTP request header:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

Each expense is associated with its owner. Users cannot retrieve, update, or delete expenses belonging to other users.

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
│   │   │       ├