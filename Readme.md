# Employee Management API Documentation

## Overview
This is a complete CRUD (Create, Read, Update, Delete) API for Employee management built with Spring Boot, JPA, and H2 database.

## Project Structure
```
src/main/java/com/example/cursor/
├── entity/
│   └── Employee.java          # JPA Entity
├── dto/
│   └── EmployeeDTO.java      # Data Transfer Object
├── repository/
│   └── EmployeeRepository.java # JPA Repository
├── service/
│   └── EmployeeService.java  # Business Logic Layer
├── controller/
│   └── EmployeeController.java # REST Controller
└── config/
    └── DataInitializer.java  # Sample Data Initializer
```

## Employee Entity Fields
- **id**: Long (Primary Key, Auto-generated)
- **name**: String (Required, 2-100 characters)
- **age**: Integer (Required, 18-100)
- **department**: String (Required, 2-50 characters)

## API Endpoints

### 1. Create Employee
- **POST** `/api/employees`
- **Request Body**: EmployeeDTO (without id)
- **Response**: Created EmployeeDTO with id
- **Status Codes**: 201 (Created), 400 (Bad Request)

### 2. Get All Employees
- **GET** `/api/employees`
- **Response**: List of EmployeeDTO
- **Status Code**: 200 (OK)

### 3. Get Employee by ID
- **GET** `/api/employees/{id}`
- **Response**: EmployeeDTO
- **Status Codes**: 200 (OK), 404 (Not Found)

### 4. Update Employee
- **PUT** `/api/employees/{id}`
- **Request Body**: EmployeeDTO
- **Response**: Updated EmployeeDTO
- **Status Codes**: 200 (OK), 404 (Not Found)

### 5. Delete Employee
- **DELETE** `/api/employees/{id}`
- **Response**: No Content
- **Status Codes**: 204 (No Content), 404 (Not Found)

### 6. Get Employees by Department
- **GET** `/api/employees/department/{department}`
- **Response**: List of EmployeeDTO
- **Status Code**: 200 (OK)

### 7. Get Employees by Age Range
- **GET** `/api/employees/age-range?minAge={minAge}&maxAge={maxAge}`
- **Response**: List of EmployeeDTO
- **Status Code**: 200 (OK)

### 8. Search Employees by Name
- **GET** `/api/employees/search?name={name}`
- **Response**: List of EmployeeDTO
- **Status Code**: 200 (OK)

### 9. Get Employee Count by Department
- **GET** `/api/employees/count/department/{department}`
- **Response**: Long (count)
- **Status Code**: 200 (OK)

## Sample JSON Request/Response

### Create Employee Request
```json
{
    "name": "John Doe",
    "age": 30,
    "department": "Engineering"
}
```

### Employee Response
```json
{
    "id": 1,
    "name": "John Doe",
    "age": 30,
    "department": "Engineering"
}
```

## Database Configuration
- **Database**: H2 In-Memory Database
- **Console**: http://localhost:8080/h2-console
- **JDBC URL**: jdbc:h2:mem:testdb
- **Username**: sa
- **Password**: password

## Running the Application
1. Start the Spring Boot application
2. Access H2 Console at: http://localhost:8080/h2-console
3. Access Swagger UI at: http://localhost:8080/swagger-ui.html
4. Test API endpoints using Swagger UI, Postman, or curl

## Sample Data
The application automatically creates 5 sample employees on startup:
- John Doe (30, Engineering)
- Jane Smith (25, Marketing)
- Bob Johnson (35, Engineering)
- Alice Brown (28, HR)
- Charlie Wilson (32, Finance)

## Validation Rules
- **Name**: Required, 2-100 characters
- **Age**: Required, 18-100 years
- **Department**: Required, 2-50 characters

## Features
- ✅ Complete CRUD operations
- ✅ Input validation
- ✅ Custom queries (by department, age range, name search)
- ✅ Error handling
- ✅ RESTful API design
- ✅ In-memory database for testing
- ✅ Sample data initialization
- ✅ CORS enabled for frontend integration
- ✅ **Swagger/OpenAPI documentation**
- ✅ **Interactive API testing interface**

## Swagger/OpenAPI Documentation
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs JSON**: http://localhost:8080/api-docs
- **Features**:
  - Interactive API testing
  - Request/response examples
  - Parameter descriptions
  - Schema documentation
  - Try-it-out functionality
