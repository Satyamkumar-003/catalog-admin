# catalog-admin

Production-grade Catalog Admin Service built with Java 17 and Vert.x (Reactive).

## Tech Stack

- **Java 17**
- **Vert.x 4.5** (Reactive, non-blocking)
- **Vert.x Reactive MySQL Client**
- **JWT Authentication** (Vert.x Auth)
- **Maven**
- **MySQL 8.x**
- **Modular Monolith Architecture**

## Architecture

```
Router → Controller → Service → DAO → Reactive MySQL
```

## Project Structure

```
com.catalog.admin
├── common/          # ApiResponse, AppException, Constants
├── config/          # AppConfig, DatabaseConfig, JwtConfig
├── controllers/     # HTTP request handlers
├── dao/             # Data access layer (reactive)
├── di/              # Dependency injection / wiring
├── dto/             # Request/Response DTOs
├── model/           # Domain models
├── routes/          # Router configuration
├── security/        # JWT auth & role handlers
├── services/        # Business logic
├── utils/           # Utility classes
├── verticles/       # Vert.x verticles
│   └── InitVerticle.java
└── Main.java
```

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.x

## Setup

### 1. Database

```bash
mysql -u root -p < sql/schema.sql
```

### 2. Configuration

Edit `src/main/resources/config.json` with your database credentials and JWT secret.

**Important**: Change the default `jwt.secret` and `database.password` before deploying to any environment.

### 3. Build

```bash
mvn clean package
```

### 4. Run

```bash
java -jar target/catalog-admin-1.0.0-SNAPSHOT.jar
```

Or during development:

```bash
mvn compile exec:java -Dexec.mainClass="com.catalog.admin.Main"
```

## API Endpoints

### Public

| Method | Path                     | Description     |
|--------|--------------------------|-----------------|
| GET    | `/api/v1/health`         | Health check    |
| POST   | `/api/v1/auth/login`     | Authenticate    |

### Protected (requires Bearer token)

| Method | Path                          | Description          | Role Required |
|--------|-------------------------------|----------------------|---------------|
| GET    | `/api/v1/secured/me`          | Current user info    | Any           |
| GET    | `/api/v1/secured/admin/ping`  | Admin verification   | ADMIN         |

### Login Request

```json
{
  "username": "admin",
  "password": "admin123"
}
```

### Login Response

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJ...",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "username": "admin",
    "roles": ["ADMIN"]
  }
}
```

### Using the Token

```bash
curl -H "Authorization: Bearer <token>" http://localhost:8080/api/v1/secured/me
```

## Default Credentials

| Username | Password   | Role  |
|----------|-----------|-------|
| admin    | admin123  | ADMIN |

> Change immediately after first login in any non-development environment.
