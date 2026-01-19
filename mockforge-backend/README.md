# MockForge Backend

A Spring Boot REST API backend for the MockForge application.

## Features

- Spring Boot 3.5.7
- Java 17
- Maven build system
- H2 Database for development
- Spring Data JPA
- Spring Boot DevTools for hot reload
- Lombok for reducing boilerplate code

## Project Structure

```
mockforge-backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── mockforge/
│   │   │           ├── controller/     # REST Controllers
│   │   │           ├── service/        # Business Logic
│   │   │           ├── repository/     # Data Access Layer
│   │   │           ├── model/          # Entity Models
│   │   │           └── MockforgeBackendApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   └── test/
│       └── java/
│           └── com/
│               └── mockforge/
│                   └── MockforgeBackendApplicationTests.java
├── pom.xml
└── README.md
```

## Running the Application

### Prerequisites
- Java 17 or higher
- Maven 3.6+ (or use the included Maven wrapper)

### Run with Maven Wrapper
```bash
./mvnw spring-boot:run
```

### Run with Maven
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Development

The application includes Spring Boot DevTools for automatic restarts during development.

## Database

Currently configured with H2 in-memory database for development. Database console available at:
`http://localhost:8080/h2-console`

## API Documentation

MockForge provides two main API endpoints:

1. **Admin API** (`/api/admin/*`) - Manage mock endpoints
2. **Mock Server** (`/mock/*`) - Serve mocked responses

### Admin API - Manage Mock Endpoints

#### 1. Create a New Mock Endpoint

```bash
# Create a simple GET endpoint
curl -X POST http://localhost:8080/api/admin/endpoints \
  -H "Content-Type: application/json" \
  -d '{
    "path": "/users/{id}",
    "method": "GET",
    "response": {
      "statusCode": 200,
      "headers": {"Content-Type": "application/json"},
      "body": "{\"id\": 1, \"name\": \"John Doe\", \"email\": \"john@example.com\"}"
    }
  }'

# Create a POST endpoint with request body matching
curl -X POST http://localhost:8080/api/admin/endpoints \
  -H "Content-Type: application/json" \
  -d '{
    "path": "/login",
    "method": "POST",
    "requestBody": "{\"username\": \"admin\", \"password\": \"secret\"}",
    "response": {
      "statusCode": 200,
      "headers": {"Content-Type": "application/json"},
      "body": "{\"token\": \"abc123\", \"expires\": \"2024-12-31T23:59:59Z\"}"
    }
  }'

# Create an endpoint with query parameters
curl -X POST http://localhost:8080/api/admin/endpoints \
  -H "Content-Type: application/json" \
  -d '{
    "path": "/search",
    "method": "GET",
    "queryParams": "category=electronics&sort=price",
    "response": {
      "statusCode": 200,
      "headers": {"Content-Type": "application/json"},
      "body": "[{\"id\": 1, \"name\": \"Laptop\", \"price\": 999.99}]"
    }
  }'
```

#### 2. List All Mock Endpoints

```bash
curl -X GET http://localhost:8080/api/admin/endpoints
```

#### 3. Get Specific Mock Endpoint

```bash
curl -X GET http://localhost:8080/api/admin/endpoints/1
```

#### 4. Update Mock Endpoint

```bash
curl -X PUT http://localhost:8080/api/admin/endpoints/1 \
  -H "Content-Type: application/json" \
  -d '{
    "path": "/users/{id}",
    "method": "GET",
    "response": {
      "statusCode": 200,
      "headers": {"Content-Type": "application/json"},
      "body": "{\"id\": 1, \"name\": \"Jane Smith\", \"email\": \"jane@example.com\", \"updated\": true}"
    }
  }'
```

#### 5. Delete Mock Endpoint

```bash
curl -X DELETE http://localhost:8080/api/admin/endpoints/1
```

### Mock Server - Test Your APIs

Once you've created mock endpoints, test them using the mock server:

#### 1. Test GET Endpoint

```bash
# Test the user endpoint
curl -X GET http://localhost:8080/mock/users/123

# Test with query parameters
curl -X GET "http://localhost:8080/mock/search?category=electronics&sort=price"
```

#### 2. Test POST Endpoint

```bash
# Test login endpoint (body must match exactly)
curl -X POST http://localhost:8080/mock/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "secret"}'

# Test with different body (will return 404 if no match)
curl -X POST http://localhost:8080/mock/login \
  -H "Content-Type: application/json" \
  -d '{"username": "user", "password": "pass"}'
```

#### 3. Test Other HTTP Methods

```bash
# Create a PUT endpoint first
curl -X POST http://localhost:8080/api/admin/endpoints \
  -H "Content-Type: application/json" \
  -d '{
    "path": "/users/{id}",
    "method": "PUT",
    "requestBody": "{\"name\": \"Updated User\"}",
    "response": {
      "statusCode": 200,
      "headers": {"Content-Type": "application/json"},
      "body": "{\"id\": 1, \"name\": \"Updated User\", \"status\": \"updated\"}"
    }
  }'

# Test the PUT endpoint
curl -X PUT http://localhost:8080/mock/users/123 \
  -H "Content-Type: application/json" \
  -d '{"name": "Updated User"}'
```

### Advanced Examples

#### 1. Create Multiple Responses for Same Endpoint

```bash
# First response - successful login
curl -X POST http://localhost:8080/api/admin/endpoints \
  -H "Content-Type: application/json" \
  -d '{
    "path": "/auth/login",
    "method": "POST",
    "requestBody": "{\"username\": \"admin\", \"password\": \"correct\"}",
    "response": {
      "statusCode": 200,
      "headers": {"Content-Type": "application/json"},
      "body": "{\"success\": true, \"token\": \"valid-token\"}"
    }
  }'

# Second response - failed login
curl -X POST http://localhost:8080/api/admin/endpoints \
  -H "Content-Type: application/json" \
  -d '{
    "path": "/auth/login",
    "method": "POST",
    "requestBody": "{\"username\": \"admin\", \"password\": \"wrong\"}",
    "response": {
      "statusCode": 401,
      "headers": {"Content-Type": "application/json"},
      "body": "{\"success\": false, \"error\": \"Invalid credentials\"}"
    }
  }'
```

#### 2. Test Different Response Codes

```bash
# Create error responses
curl -X POST http://localhost:8080/api/admin/endpoints \
  -H "Content-Type: application/json" \
  -d '{
    "path": "/users/{id}",
    "method": "DELETE",
    "response": {
      "statusCode": 404,
      "headers": {"Content-Type": "application/json"},
      "body": "{\"error\": \"User not found\"}"
    }
  }'

# Test the error response
curl -X DELETE http://localhost:8080/mock/users/999
```

#### 3. Create Endpoints with Custom Headers

```bash
curl -X POST http://localhost:8080/api/admin/endpoints \
  -H "Content-Type: application/json" \
  -d '{
    "path": "/api/data",
    "method": "GET",
    "response": {
      "statusCode": 200,
      "headers": {
        "Content-Type": "application/json",
        "X-API-Version": "1.0",
        "X-Rate-Limit": "100"
      },
      "body": "{\"data\": [1, 2, 3, 4, 5]}"
    }
  }'
```

### Sample Test Workflow

Here's a complete workflow to test the mock server:

```bash
# 1. Start the application
./mvnw spring-boot:run

# 2. Create a user API endpoint
curl -X POST http://localhost:8080/api/admin/endpoints \
  -H "Content-Type: application/json" \
  -d '{
    "path": "/api/users",
    "method": "GET",
    "response": {
      "statusCode": 200,
      "headers": {"Content-Type": "application/json"},
      "body": "[{\"id\": 1, \"name\": \"Alice\"}, {\"id\": 2, \"name\": \"Bob\"}]"
    }
  }'

# 3. Create a specific user endpoint
curl -X POST http://localhost:8080/api/admin/endpoints \
  -H "Content-Type: application/json" \
  -d '{
    "path": "/api/users/{id}",
    "method": "GET",
    "response": {
      "statusCode": 200,
      "headers": {"Content-Type": "application/json"},
      "body": "{\"id\": 1, \"name\": \"Alice\", \"email\": \"alice@example.com\"}"
    }
  }'

# 4. Test the endpoints
curl -X GET http://localhost:8080/mock/api/users
curl -X GET http://localhost:8080/mock/api/users/1

# 5. Check all configured endpoints
curl -X GET http://localhost:8080/api/admin/endpoints
```

## How It Works

1. **Hash-Based Matching**: Large request bodies are hashed (SHA-256) for efficient storage and lookup
2. **Flexible Path Matching**: Supports path variables (e.g., `/users/{id}`) with wildcard matching
3. **Multi-Criteria Matching**: Matches based on HTTP method, path, query parameters, and request body
4. **Priority Matching**: More specific matches (with request body) take priority over generic ones

## Database Console

Access the H2 database console at: `http://localhost:8080/h2-console`

- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: (leave empty)