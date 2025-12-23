# Setup Guide for Smart Job Recommendation System

## 📋 Prerequisites

Before starting, ensure you have the following installed:

- **Java 17+** - [Download](https://adoptium.net/)
- **Node.js 18+** - [Download](https://nodejs.org/)
- **Maven 3.8+** - [Download](https://maven.apache.org/)
- **PostgreSQL 12+** - [Download](https://www.postgresql.org/)
- **Git** - [Download](https://git-scm.com/)
- **Docker & Docker Compose** (Optional) - [Download](https://www.docker.com/)

## 🔧 Local Development Setup

### 1. Database Setup

#### Option A: MySQL (Recommended)

```bash
# Create database
mysql -u root -p -e "CREATE DATABASE smartjobportal CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# Create user (optional)
# mysql -u root -p -e "CREATE USER 'smartjob_user'@'localhost' IDENTIFIED BY 'smartjob_password';"
# mysql -u root -p -e "GRANT ALL PRIVILEGES ON smartjobportal.* TO 'smartjob_user'@'localhost';"
```

#### Option B: PostgreSQL

```bash
# Create database
createdb smartjobportal

# Create user (if needed)
# createuser -P smartjob_user
```

### 2. Backend Setup

```bash
# Clone repository
git clone https://github.com/yourusername/smart-job-portal.git
cd smart-job-portal/backend

# Configure application properties
# Edit src/main/resources/application.yml
# Update database URL, username, and password

# Build the application
mvn clean install

# Run the application
mvn spring-boot:run
```

Backend should be available at: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Frontend Setup

```bash
# Navigate to frontend
cd ../frontend

# Install dependencies
npm install

# Start development server
ng serve

# Or using npm directly
npm start
```

Frontend should be available at: `http://localhost:4200`

## 🐳 Docker Setup

### 1. Build and Run with Docker Compose

```bash
# From project root directory
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f backend
docker-compose logs -f frontend
```

**Services:**
- Frontend: http://localhost:4200
- Backend: http://localhost:8080
- MySQL: localhost:3306
- Database name: smartjobportal
- MySQL User: smartjob_user (or root)
- Password: smartjob_password (or root)

### 2. Stop Services

```bash
docker-compose down

# With volume cleanup
docker-compose down -v
```

## 🔐 Security Configuration

### JWT Configuration

Edit `backend/src/main/resources/application.yml`:

```yaml
jwt:
  secret: "your-super-secret-key-min-256-characters-long-change-this-in-production"
  expiration: 86400000  # 24 hours in milliseconds
```

**⚠️ Important:** Change the JWT secret in production!

### Password Encryption

Passwords are hashed using BCrypt with a strength factor of 10. No configuration needed.

## 🌐 CORS Configuration

CORS is configured to allow requests from:
- `http://localhost:4200` (development)
- `http://localhost:3000` (alternative dev port)

Update in `backend/src/main/java/com/smartjobportal/config/SecurityConfig.java`:

```java
configuration.setAllowedOrigins(Arrays.asList(
    "http://localhost:4200",
    "http://localhost:3000",
    "https://yourdomain.com"  // Add production domain
));
```

## 📝 Environment Variables

### Backend (`application.yml`)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/smartjobportal
    username: postgres
    password: postgres
    
jwt:
  secret: your_secret_key
  expiration: 86400000

server:
  port: 8080
```

### Frontend (`.env`)

Create `frontend/.env`:

```
API_URL=http://localhost:8080/api
ENVIRONMENT=development
```

## 🧪 Testing

### Backend Tests

```bash
cd backend

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=AuthServiceImplTest

# Run tests with coverage
mvn clean test jacoco:report
```

### Frontend Tests

```bash
cd frontend

# Run unit tests
ng test

# Run with coverage
ng test --code-coverage

# Run e2e tests
ng e2e
```

## 📚 Sample Data

To load sample data, create a SQL file and execute:

```sql
-- Users
INSERT INTO users (email, password, first_name, last_name, phone, role, active) VALUES
('jobseeker@example.com', '$2a$10$...', 'John', 'Seeker', '1234567890', 'JOB_SEEKER', true),
('recruiter@example.com', '$2a$10$...', 'Jane', 'Recruiter', '0987654321', 'RECRUITER', true);

-- Skills
INSERT INTO skills (name, description, category) VALUES
('Java', 'Java Programming Language', 'Programming Language'),
('Spring Boot', 'Spring Boot Framework', 'Framework'),
('Angular', 'Angular Framework', 'Frontend');

-- Jobs
INSERT INTO jobs (title, description, recruiter_id, experience_required, location, job_type, active) VALUES
('Senior Java Developer', 'Looking for experienced Java developer...', 2, 5, 'San Francisco', 'FULL_TIME', true);
```

## 🚀 Production Deployment

### Using Railway, Heroku, or DigitalOcean

1. **Set environment variables:**
   ```bash
   DATABASE_URL=postgresql://user:pass@host:5432/db
   JWT_SECRET=your-production-secret
   ENVIRONMENT=production
   ```

2. **Build and deploy:**
   ```bash
   # Build Docker images
   docker build -f backend/Dockerfile -t app-backend .
   docker build -f frontend/Dockerfile -t app-frontend .
   
   # Push to registry
   docker push your-registry/app-backend
   docker push your-registry/app-frontend
   ```

3. **Update frontend API URL:**
   In `frontend/src/environments/environment.prod.ts`:
   ```typescript
   export const environment = {
     production: true,
     apiUrl: 'https://yourdomain.com/api'
   };
   ```

## 🔍 Troubleshooting

### Database Connection Error

```
Error: Could not connect to database
```

**Solution:**
- Check PostgreSQL is running: `pg_isready`
- Verify credentials in `application.yml`
- Ensure database exists: `psql -l`

### Port Already in Use

```
Error: Address already in use: bind
```

**Solution:**
```bash
# Find process using port 8080
lsof -i :8080
kill -9 <PID>

# Or use different port
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### Module Not Found (Frontend)

```
Error: Module '@angular/core' not found
```

**Solution:**
```bash
cd frontend
rm -rf node_modules
npm install
```

### JWT Token Invalid

**Solution:**
- Ensure JWT_SECRET is set correctly
- Clear browser localStorage: `localStorage.clear()`
- Re-login to get new token

## 📞 Support

For issues or questions:
1. Check the [API Documentation](./API_DOCUMENTATION.md)
2. Review [Database Schema](./DATABASE_SCHEMA.md)
3. Check Spring Boot logs for errors
4. File an issue on GitHub

## 📅 Version History

- **v1.0.0** (Dec 24, 2025) - Initial release

---

Last Updated: December 24, 2025
