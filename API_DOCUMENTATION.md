# SyncQubits AI - Testimonials API

A world-class, production-ready RESTful API for managing testimonials with complete CRUD operations, approval workflow, and comprehensive error handling.

## Features

✅ **Complete CRUD Operations**
- Create, Read, Update, Delete testimonials
- Soft delete support (marks as inactive)

✅ **Advanced Features**
- Testimonial approval/rejection workflow
- Status-based filtering (PENDING, APPROVED, REJECTED, ARCHIVED)
- Email uniqueness validation
- Pagination and sorting support

✅ **Data Management**
- Backend-managed audit fields (createdAt, updatedAt, createdBy, updatedBy)
- Soft delete with isActive flag
- Timestamp tracking for approvals and rejections

✅ **Validation & Security**
- Jakarta Bean Validation annotations
- Input sanitization utilities
- Global exception handling
- CORS configuration
- Security headers support

✅ **API Documentation**
- Swagger/OpenAPI 3.0 integration
- Comprehensive API documentation
- Example payloads and error responses

✅ **Code Quality**
- Lombok for reduced boilerplate
- MapStruct for type-safe DTOs
- Service-Repository-Controller separation
- Comprehensive logging

## Tech Stack

- **Framework**: Spring Boot 4.0.1
- **Java Version**: 17
- **Database**: PostgreSQL
- **ORM**: JPA/Hibernate
- **Validation**: Jakarta Validation (jakarta.validation)
- **Mapping**: MapStruct 1.5.5
- **API Docs**: SpringDoc OpenAPI 2.0.2
- **Serialization**: Jackson (with custom LocalDateTime formatting)
- **Lombok**: 1.18.x
- **Security**: Spring Security

## Project Structure

```
src/main/java/syncqubits/ai/
├── config/
│   ├── JpaConfig.java           # JPA/Hibernate configuration
│   ├── JsonConfig.java          # Jackson ObjectMapper configuration (camelCase, date format)
│   ├── SecurityConfig.java      # Spring Security & CORS configuration
│   └── SwaggerConfig.java       # Swagger/OpenAPI configuration
├── controller/
│   └── TestimonialController.java   # REST endpoints
├── dto/
│   ├── request/
│   │   ├── CreateTestimonialRequestDto.java
│   │   └── UpdateTestimonialRequestDto.java
│   └── response/
│       ├── TestimonialResponseDto.java
│       ├── PaginationResponseDto.java (Universal)
│       ├── ApiResponseDto.java
│       └── ErrorDetailDto.java
├── entity/
│   ├── BaseEntity.java          # Abstract base with audit fields
│   └── Testinomials.java        # Testimonial entity
├── enums/
│   └── TestimonialStatus.java   # PENDING, APPROVED, REJECTED, ARCHIVED
├── exception/
│   ├── TestimonialException.java
│   ├── ResourceNotFoundException.java
│   ├── InvalidRequestException.java
│   ├── UnauthorizedException.java
│   ├── OperationNotAllowedException.java
│   └── GlobalExceptionHandler.java
├── mapper/
│   └── TestimonialMapper.java   # MapStruct mapper
├── repository/
│   └── TestimonialRepository.java   # JPA Repository
├── service/
│   ├── TestimonialService.java      # Service interface
│   └── impl/
│       └── TestimonialServiceImpl.java   # Service implementation
├── utility/
│   └── ValidationUtility.java   # Business logic & validation engine
└── Application.java             # Main application class
```

## Installation & Setup

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL 12+

### Database Setup

```sql
CREATE DATABASE testimonials_db;

CREATE TABLE testimonials (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_name VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    image_url TEXT,
    designation VARCHAR(100),
    company VARCHAR(100),
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    approved_by UUID,
    rejected_by UUID,
    approved_at TIMESTAMP,
    rejected_at TIMESTAMP,
    rejection_reason TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    is_active BOOLEAN NOT NULL DEFAULT true
);

CREATE INDEX idx_testimonials_status ON testimonials(status);
CREATE INDEX idx_testimonials_email ON testimonials(email);
CREATE INDEX idx_testimonials_created_at ON testimonials(created_at);
```

### Configuration

Update `src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/testimonials_db
    username: postgres
    password: your_password
  jpa:
    hibernate:
      ddl-auto: validate  # or 'update' for development
```

### Build & Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Or run the JAR
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

## API Endpoints

### Base URL: `/api/v1/testimonials`

#### Create Testimonial
```
POST /api/v1/testimonials
Content-Type: application/json

{
  "name": "John Doe",
  "content": "Excellent service and great support",
  "imageUrl": "https://example.com/photo.jpg",
  "designation": "Software Engineer",
  "company": "Tech Corp",
  "email": "john@example.com",
  "phone": "+1234567890"
}
```

#### Get All Testimonials (Paginated)
```
GET /api/v1/testimonials?page=0&size=10&sortBy=createdAt&direction=DESC
```

#### Get Testimonial by ID
```
GET /api/v1/testimonials/{id}
```

#### Update Testimonial
```
PUT /api/v1/testimonials
Content-Type: application/json

{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Jane Doe",
  "email": "jane@example.com"
}
```

#### Delete Testimonial (Soft Delete)
```
DELETE /api/v1/testimonials/{id}
```

#### Get Testimonials by Status
```
GET /api/v1/testimonials/status/PENDING?page=0&size=10
```

#### Approve Testimonial
```
POST /api/v1/testimonials/{id}/approve?approverId=550e8400-e29b-41d4-a716-446655440001
```

#### Reject Testimonial
```
POST /api/v1/testimonials/{id}/reject?rejectedBy=550e8400-e29b-41d4-a716-446655440001&rejectionReason=Inappropriate%20content
```

#### Check if Email Exists
```
GET /api/v1/testimonials/check/email?email=john@example.com
```

## API Response Format

All responses use a standardized format with camelCase property names and ISO 8601 date format:

### Success Response
```json
{
  "success": true,
  "statusCode": 200,
  "message": "Operation successful",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "John Doe",
    "email": "john@example.com",
    "status": "APPROVED",
    "createdAt": "2025-12-20T10:30:00",
    "updatedAt": "2025-12-20T11:45:00"
  }
}
```

### Pagination Response
```json
{
  "success": true,
  "statusCode": 200,
  "message": "Testimonials retrieved successfully",
  "data": {
    "content": [ { ... }, { ... } ],
    "pageNumber": 0,
    "pageSize": 10,
    "totalElements": 100,
    "totalPages": 10,
    "isFirst": true,
    "isLast": false,
    "hasNext": true,
    "hasPrevious": false
  }
}
```

### Error Response
```json
{
  "success": false,
  "statusCode": 404,
  "message": "Resource not found",
  "error": {
    "errorCode": "RESOURCE_NOT_FOUND",
    "description": "Testimonial not found with identifier: 550e8400...",
    "timestamp": "2025-12-20T10:30:00",
    "httpStatus": 404,
    "path": "/api/v1/testimonials/550e8400..."
  }
}
```

## Validation Rules

### Create/Update Testimonial

| Field | Type | Rules | Required |
|-------|------|-------|----------|
| name | String | 2-100 characters | Yes (Create) |
| content | String | 10-5000 characters | Yes (Create) |
| email | String | Valid email format, unique | Yes (Create) |
| phone | String | 10-15 digits, starts with + optional | No |
| imageUrl | String | Valid URL format | No |
| designation | String | Max 100 characters | No |
| company | String | Max 100 characters | No |

## Status Workflow

```
PENDING -> (Approve) -> APPROVED
       -> (Reject) -> REJECTED
                  -> (Archive) -> ARCHIVED
```

## Audit Fields (Backend-Managed)

All entities have automatic audit fields:
- `createdAt`: Timestamp when record was created
- `updatedAt`: Timestamp when record was last updated
- `createdBy`: UUID of user who created the record
- `updatedBy`: UUID of user who last updated the record
- `isActive`: Boolean flag for soft delete

## Error Codes

| Code | HTTP Status | Description |
|------|-------------|-------------|
| RESOURCE_NOT_FOUND | 404 | Resource not found |
| INVALID_REQUEST | 400 | Invalid request parameters |
| VALIDATION_ERROR | 400 | Validation failed |
| UNAUTHORIZED | 401 | Unauthorized access |
| OPERATION_NOT_ALLOWED | 409 | Operation not allowed in current state |
| INTERNAL_SERVER_ERROR | 500 | Unexpected server error |

## Swagger/OpenAPI Documentation

Access the interactive API documentation at:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

## Date Format

All dates in the API follow the ISO 8601 format with local date-time:
```
yyyy-MM-ddTHH:mm:ss
Example: 2025-12-20T10:30:00
```

## JSON Response Format

All JSON responses use **camelCase** property naming convention:
- `createdAt` instead of `created_at`
- `imageUrl` instead of `image_url`
- `approvedBy` instead of `approved_by`

Null values are excluded from responses by default.

## Security

- CORS enabled for development (localhost:3000, 8080, 4200)
- CSRF protection disabled for stateless API
- Session management: STATELESS
- Security headers configured
- BCrypt password encoding available

## Logging

Logging levels configured in `application.yaml`:
- **Root**: INFO
- **SyncQubits**: DEBUG
- **Spring Web**: INFO
- **Hibernate SQL**: DEBUG

Logs are written to:
- Console output
- `logs/application.log` (rotating, max 10MB per file)

## Development Tips

1. **Disable Authentication**: In `SecurityConfig.java`, all endpoints are currently public for development
2. **Database Initialization**: Set `ddl-auto: update` to auto-create tables on startup
3. **Swagger**: Visit `http://localhost:8080/swagger-ui.html` to test endpoints interactively
4. **Validation Testing**: Send invalid data to test validation error responses

## Production Checklist

- [ ] Update `application.yaml` with production database credentials
- [ ] Set `ddl-auto: validate` in production
- [ ] Enable authentication in `SecurityConfig.java`
- [ ] Configure proper CORS origins
- [ ] Set up SSL/TLS certificates
- [ ] Configure logging to external service
- [ ] Set appropriate log levels (INFO for production)
- [ ] Test all endpoints thoroughly
- [ ] Set up monitoring and alerting
- [ ] Configure database backups
- [ ] Document API for external consumers

## License

This project is licensed under the Apache License 2.0 - see the LICENSE file for details.

## Support

For issues or questions, contact: support@syncqubits.ai

