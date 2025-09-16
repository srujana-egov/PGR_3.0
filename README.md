# PGR Service - Public Grievance Redressal

This is a Spring Boot application implementing the PGR (Public Grievance Redressal) service according to the OpenAPI 3.0 specification for DIGIT 3.0.

## Features

- **Create Service Requests**: Submit new grievances with citizen information and details
- **Update Service Requests**: Modify existing grievances and workflow
- **Search Service Requests**: Find grievances based on various criteria
- **Workflow Management**: Track grievance progress through workflow states
- **Audit Trail**: Complete audit information for all operations

## API Endpoints

### POST /requests/_create
Create new service requests (supports batch operations)

### POST /requests/_update  
Update existing service requests

### POST /requests/_search
Search service requests based on criteria:
- tenantId (required)
- serviceCode (array)
- ids (array)
- mobileNo
- serviceRequestId
- applicationStatus (array)

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.2**
- **Spring Data JPA**
- **PostgreSQL**
- **Flyway** (Database migrations)
- **Lombok** (Reducing boilerplate)
- **Jackson** (JSON processing)

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- Docker (optional, for containerized database)

## Setup Instructions

### 1. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE pgr_db;
CREATE USER pgr_user WITH PASSWORD 'pgr_password';
GRANT ALL PRIVILEGES ON DATABASE pgr_db TO pgr_user;
```

### 2. Application Configuration

Update `src/main/resources/application.yml` with your database connection details:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/pgr_db
    username: pgr_user
    password: pgr_password
```

### 3. Build and Run

```bash
# Build the application
mvn clean compile

# Run database migrations
mvn flyway:migrate

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080/pgr-service`

### 4. Using Docker (Optional)

```bash
# Start PostgreSQL with Docker
docker run --name pgr-postgres \
  -e POSTGRES_DB=pgr_db \
  -e POSTGRES_USER=pgr_user \
  -e POSTGRES_PASSWORD=pgr_password \
  -p 5432:5432 \
  -d postgres:13

# Run the application
mvn spring-boot:run
```

## Testing

### Unit Tests
```bash
mvn test
```

### Integration Tests
```bash
mvn verify
```

### Manual Testing with cURL

#### Create a Service Request
```bash
curl -X POST http://localhost:8080/pgr-service/requests/_create \
  -H "Content-Type: application/json" \
  -d '{
    "RequestInfo": {
      "apiId": "pgr-service",
      "ver": "1.0",
      "ts": 1234567890,
      "action": "create",
      "userInfo": {
        "id": "user123",
        "name": "Test User",
        "mobileNumber": "9876543210"
      }
    },
    "pgrEntity": {
      "service": {
        "tenantId": "pb.amritsar",
        "serviceCode": "PGR001",
        "description": "Test grievance description",
        "source": "web",
        "citizen": {
          "id": "user123",
          "name": "Test User",
          "mobileNumber": "9876543210"
        }
      }
    }
  }'
```

#### Search Service Requests
```bash
curl -X POST http://localhost:8080/pgr-service/requests/_search \
  -H "Content-Type: application/json" \
  -d '{
    "RequestInfo": {
      "apiId": "pgr-service",
      "ver": "1.0",
      "ts": 1234567890,
      "action": "search",
      "userInfo": {
        "id": "user123",
        "name": "Test User",
        "mobileNumber": "9876543210"
      }
    },
    "tenantId": "pb.amritsar"
  }'
```

## Database Schema

The application creates two main tables:

### pgr_service
- Stores service request information
- Includes citizen details, address, and audit information
- Uses JSONB for flexible additional details and address information

### pgr_workflow
- Stores workflow information for each service request
- Tracks actions, assignments, comments, and verification documents
- Linked to service requests via foreign key

## Project Structure

```
src/
├── main/
│   ├── java/org/egov/pgr/
│   │   ├── web/
│   │   │   ├── controllers/     # REST controllers
│   │   │   └── models/         # Request/Response models
│   │   ├── service/            # Business logic
│   │   ├── repository/         # Data access layer
│   │   └── util/              # Utility classes
│   └── resources/
│       ├── db/migration/      # Database migration scripts
│       └── application.yml    # Application configuration
└── test/                      # Test classes
```

## Next Steps

This implementation provides the basic CRUD operations for the PGR service. For a complete DIGIT 3.0 integration, you would need to:

1. **Integrate with DIGIT 3.0 APIs**:
   - User service for authentication
   - MDMS service for master data
   - Notification service for alerts
   - File store service for document management

2. **Add Advanced Features**:
   - Workflow state management
   - SLA tracking
   - Escalation rules
   - Feedback collection
   - Reopen functionality

3. **Security**:
   - JWT token validation
   - Role-based access control
   - API rate limiting

4. **Monitoring**:
   - Application metrics
   - Health checks
   - Logging and tracing

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

This project is part of the DIGIT platform and follows the same licensing terms.
