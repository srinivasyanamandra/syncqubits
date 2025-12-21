# Project Setup Guide - SyncQubits AI Testimonials API

Complete step-by-step guide to set up and run the Testimonials API project.

## Prerequisites

Before you begin, ensure you have the following installed:

1. **Java Development Kit (JDK) 17+**
   ```bash
   java -version
   ```

2. **Apache Maven 3.8+**
   ```bash
   mvn --version
   ```

3. **PostgreSQL 12+**
   ```bash
   psql --version
   ```

4. **Git** (for version control)
   ```bash
   git --version
   ```

## Step 1: Clone or Extract the Project

```bash
# If cloning from repository
git clone <repository-url>
cd syncqubits

# Or extract if you have a ZIP file
unzip syncqubits.zip
cd syncqubits
```

## Step 2: Create PostgreSQL Database

### Option A: Using psql Command Line

```bash
# Connect to PostgreSQL
psql -U postgres

# Create database
CREATE DATABASE testimonials_db;

# Create tables
\c testimonials_db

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

\q
```

### Option B: Using SQL Script

Save the above SQL as `init-db.sql` and run:

```bash
psql -U postgres -d testimonials_db -f init-db.sql
```

### Option C: Using pgAdmin

1. Open pgAdmin
2. Right-click on "Databases" → Create → Database
3. Name: `testimonials_db`
4. Click Create
5. Open Query Tool and paste the SQL above
6. Execute

## Step 3: Configure Application Properties

Edit `src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/testimonials_db
    username: postgres
    password: your_actual_password_here  # Replace with your PostgreSQL password
  jpa:
    hibernate:
      ddl-auto: validate  # Use 'update' for development
```

### Environment Variables (Optional)

Create a `.env` file in the project root (not committed to Git):

```
DB_URL=jdbc:postgresql://localhost:5432/testimonials_db
DB_USERNAME=postgres
DB_PASSWORD=your_password
```

Then in `application.yaml`:

```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
```

## Step 4: Build the Project

Navigate to the project directory and build:

```bash
# Clean build
mvn clean install

# If you encounter issues with Lombok/MapStruct:
mvn clean install -DskipTests

# Build without running tests
mvn clean package -DskipTests
```

**Expected Output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXX s
```

## Step 5: Run the Application

### Option A: Using Maven

```bash
mvn spring-boot:run
```

### Option B: Using Java directly

```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

### Option C: Using IDE (IntelliJ/Eclipse)

1. Open the project in your IDE
2. Find `Application.java`
3. Right-click → Run 'Application.main()'

## Step 6: Verify Application is Running

You should see output similar to:

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_|\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::        (v4.0.1)

... 

Tomcat started on port(s): 8080 (http)
Started Application in X.XXX seconds
```

## Step 7: Test the API

### Option A: Using Swagger UI

Open your browser and navigate to:

```
http://localhost:8080/swagger-ui.html
```

You'll see all API endpoints documented with interactive testing capability.

### Option B: Using cURL

```bash
# Create a testimonial
curl -X POST http://localhost:8080/api/v1/testimonials \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "content": "Excellent service and great support team",
    "imageUrl": "https://example.com/photo.jpg",
    "designation": "Software Engineer",
    "company": "Tech Corp",
    "email": "john.doe@example.com",
    "phone": "+1234567890"
  }'

# Get all testimonials
curl http://localhost:8080/api/v1/testimonials?page=0&size=10

# Get specific testimonial
curl http://localhost:8080/api/v1/testimonials/{id}
```

### Option C: Using Postman

1. Download and install Postman
2. Import the Swagger spec: `http://localhost:8080/v3/api-docs`
3. Test endpoints interactively

### Option D: Using VS Code REST Client

Create `api-test.http`:

```http
### Create Testimonial
POST http://localhost:8080/api/v1/testimonials
Content-Type: application/json

{
  "name": "John Doe",
  "content": "Excellent service and great support",
  "email": "john@example.com",
  "designation": "Software Engineer",
  "company": "Tech Corp"
}

### Get All Testimonials
GET http://localhost:8080/api/v1/testimonials?page=0&size=10

### Get By ID
GET http://localhost:8080/api/v1/testimonials/{id}
```

Install REST Client extension and click "Send Request"

## Step 8: Troubleshooting

### Issue: Port 8080 Already in Use

```bash
# Kill process using port 8080
# Windows:
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# macOS/Linux:
lsof -i :8080
kill -9 <PID>
```

### Issue: Database Connection Failed

```
Error: Could not get a resource from the pool
```

**Solutions:**
1. Verify PostgreSQL is running
2. Check database URL in `application.yaml`
3. Verify username and password
4. Ensure database `testimonials_db` exists

```bash
# Check PostgreSQL status
# Windows (PowerShell):
Get-Service postgresql*

# macOS:
brew services list

# Linux:
sudo systemctl status postgresql
```

### Issue: Build Fails with Lombok/MapStruct Errors

```bash
# Clean and rebuild
mvn clean install -U

# Clear IDE cache (IntelliJ):
# File → Invalidate Caches / Restart
```

### Issue: Validation Errors on Entity

Add annotation processor configuration if using IDE:

**IntelliJ IDEA:**
- Settings → Build, Execution, Deployment → Compiler → Annotation Processors
- Check "Enable annotation processing"

**Eclipse:**
- Project Properties → Java Compiler → Annotation Processing
- Check "Enable project specific settings"

## Development Workflow

### 1. Database Updates

If you modify the entity structure:

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update  # for development only
```

Then restart the application. Hibernate will create/update tables.

### 2. Hot Reload Development

For faster development with automatic restart:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.devtools.restart.enabled=true"
```

### 3. Logging Configuration

To see more detailed logs during development:

```yaml
logging:
  level:
    syncqubits.ai: DEBUG
    org.hibernate.SQL: DEBUG
```

## Production Deployment

### Pre-Deployment Checklist

- [ ] Set `ddl-auto: validate` in application.yaml
- [ ] Use strong database password
- [ ] Update CORS origins for production domain
- [ ] Enable authentication in SecurityConfig
- [ ] Configure SSL/TLS certificates
- [ ] Set appropriate logging levels
- [ ] Configure external log aggregation
- [ ] Test all endpoints thoroughly
- [ ] Set up monitoring and alerting
- [ ] Configure database backups
- [ ] Create deployment runbook

### Build Production JAR

```bash
mvn clean package -DskipTests -Pproduction
```

### Run with JVM Optimization

```bash
java -server \
  -Xmx1G \
  -Xms1G \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -jar demo-0.0.1-SNAPSHOT.jar
```

## Docker Setup (Optional)

Create `Dockerfile`:

```dockerfile
FROM openjdk:17-jdk-slim
COPY target/demo-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

Build and run:

```bash
docker build -t testimonials-api .
docker run -p 8080:8080 --env-file .env testimonials-api
```

## Docker Compose (Optional)

Create `docker-compose.yml`:

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: testimonials_db
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  api:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/testimonials_db
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: postgres
    depends_on:
      - postgres

volumes:
  postgres_data:
```

Run:

```bash
docker-compose up -d
```

## Verification Checklist

After setup, verify:

- [ ] Application starts without errors
- [ ] Swagger UI is accessible at `http://localhost:8080/swagger-ui.html`
- [ ] Can create a testimonial via POST endpoint
- [ ] Can retrieve testimonials via GET endpoint
- [ ] Can update a testimonial via PUT endpoint
- [ ] Can delete a testimonial via DELETE endpoint
- [ ] Validation works (try invalid email)
- [ ] Error handling works (try non-existent ID)
- [ ] Pagination works with different page sizes
- [ ] Status filtering works
- [ ] Approval/rejection workflow works

## Support & Additional Resources

- **Spring Boot Documentation**: https://spring.io/projects/spring-boot
- **Spring Data JPA**: https://spring.io/projects/spring-data-jpa
- **MapStruct**: https://mapstruct.org/
- **PostgreSQL**: https://www.postgresql.org/docs/
- **Swagger/OpenAPI**: https://swagger.io/
- **Jakarta Validation**: https://jakarta.ee/specifications/bean-validation/3.0/

## Next Steps

1. Review the `API_DOCUMENTATION.md` for detailed endpoint documentation
2. Explore the code structure and understand the design patterns
3. Customize the application for your specific needs
4. Set up CI/CD pipeline for automated testing and deployment
5. Configure monitoring and logging for production

---

**Happy Coding! 🚀**

