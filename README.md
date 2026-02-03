# Bank Transactions Aggregator API

A simple REST API for importing bank accounts transactions and collecting statistics to better manage personal budget.

## Important: Implementation Branch
The full implementation, including business logic and tests, is located on the feature branch. Please switch to it to review the code:

```bash
git checkout feature-bank-transactions-api
````
Note: You can also view the full implementation and technical discussion in the Pull Request tab.

## Features
- **CSV Import**: Smart separator detection (`,` , `;` , `\t`) and row-by-row validation.
- **Statistics**: Aggregated monthly data with full transaction lists in a single response.
- **Self-documenting**: Integrated Swagger UI (OpenAPI 3) for easy testing.
- **Data Integrity**: Detailed error reporting for failed CSV rows.
- **Secure API**: Secured using Basic Authentication as a simple demonstration of authentication and API protection concepts.

## Tech Stack
- **Java 17** 
- **Spring Boot 4.0.2**
- **MongoDB**
- **Spring Security** (Basic Auth)
- **SpringDoc OpenAPI**
- **OpenCSV**
- **Gradle**

## Prerequisites
- **Docker** and **Docker Compose**
- **Java 17+** 

## Getting Started

### 1. Run with Docker Compose
This command starts the application and MongoDB. It also builds the JAR file if needed.

```bash
docker-compose up --build
```

The application will be available at: http://localhost:8080

## API Documentation & Usage

Once the app is running, visit the interactive Swagger UI:
👉 http://localhost:8080/swagger-ui.html

### Authentication
The API is protected with **Basic Auth**.
- **Username**: admin
- **Password**: admin

### Main Endpoints
- **POST /api/v1/imports**: Upload a CSV file (form-data). Returns immediate processing results and an `importId`.
- **GET /api/v1/imports/{importId}**: Retrieve the results and error details of a historical import using its unique ID.
- **GET /api/statistics**: Get monthly stats with optional filters: `iban`, `category`, `year`, `month`.
