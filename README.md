
# SearchHub - Product Catalog

A product catalog search application built
with Spring Boot, MongoDB and React.

## Features

- Product search by name prefix
- Category filtering
- Server-side pagination
- Deterministic product sorting
- MongoDB indexes for search queries
- JWT authentication and role-based access
- Admin product visibility management
- Responsive React interface

## Architecture

The application contains three components:

1. Auth Service - issues JWT access tokens.
2. Catalog Service - searches and updates
   products in MongoDB.
3. React Frontend - provides login and
   product catalog screens.

## Tech Stack

Backend:
- Java 17
- Spring Boot
- Spring Security
- Spring Data MongoDB
- Maven

Database:
- MongoDB 7

Frontend:
- React
- Vite
- Bootstrap
- JavaScript

## Project Structure

```text
codewalnut-searchhub/
├── auth-service/
├── catalog-service/
├── frontend/
├── .gitignore
└── README.md
```

## Prerequisites

- Java 17
- Maven 3.9+
- Node.js and npm
- Docker Desktop
- Git

## Local Setup

### 1. Start MongoDB

If the existing container is stopped:

```powershell
docker start searchhub-mongo
```

For a new local container:

```powershell
docker run -d `
  --name searchhub-mongo `
  -p 27017:27017 `
  mongo:7
```

### 2. Configure the JWT Secret

Create a local file named `jwt-secret.txt`
in the project root.

Generate 32 random bytes and encode
them using Base64.

Both backend services read the secret
through the `JWT_SECRET` environment
variable.

The secret file is excluded from Git.

### 3. Start Auth Service

Open a terminal inside `auth-service`:

```powershell
$env:JWT_SECRET = (
  Get-Content ..\jwt-secret.txt -Raw
).Trim()

mvn spring-boot:run
```

Auth Service runs on port 8081.

### 4. Start Catalog Service

Open another terminal inside
`catalog-service`:

```powershell
$env:JWT_SECRET = (
  Get-Content ..\jwt-secret.txt -Raw
).Trim()

mvn spring-boot:run
```

Catalog Service runs on port 8082.

On its first startup, the catalog initializer
creates seven fixture products and 50,000
generated products when the collection
is empty.

### 5. Start React Frontend

Open a terminal inside `frontend`:

```powershell
npm install
npm run dev
```

Open:

http://localhost:5173

Vite proxies authentication requests to
port 8081 and catalog requests to port 8082.

## API Endpoints

### Login

```http
POST /api/auth/login
```

Example request:

```json
{
  "username": "viewer",
  "password": "ViewerDemo123!"
}
```

### Product Search

```http
GET /api/products/search
```

Supported query parameters:

- q: product name prefix
- category: product category
- page: zero-based page number
- size: page size

Example:

```http
GET /api/products/search?q=alpha
  &category=TOOLS&page=0&size=20
```

Requires a valid Bearer token.

### Update Product Visibility

```http
PATCH /api/products/{id}/visibility
```

Example:

```json
{
  "active": false
}
```

Requires the ADMIN role.

## Demo Accounts

| Username | Password | Role |
|---|---|---|
| viewer | ViewerDemo123! | VIEWER |
| admin | AdminDemo123! | ADMIN |

These credentials are for local evaluation
only. They must not be used in production.

## Tests and Verification

Run backend tests from each service:

```powershell
mvn clean test
```

The current automated tests include
Spring application-context smoke tests.

The following flows were also manually
verified using Postman and the browser:

- Successful and failed login
- JWT-protected product search
- Category filtering and pagination
- Admin visibility update
- Viewer authorization rejection
- Product removal from active search results

Manual checks are not represented as
automated test coverage.

## AI Assistance

ChatGPT was used to assist with:

- Project structure and implementation
- Spring Boot configuration
- JWT and security implementation
- MongoDB queries and pagination
- React UI implementation
- Debugging and documentation

The implementation was reviewed through
Maven builds and manual API and UI checks.

## Scope Note

The implementation also includes
authentication and admin visibility
features beyond the minimal product
search workflow.

No production deployment is included.
