# MySQL Configuration Guide

## 🗄️ MySQL Setup Instructions

### Prerequisites
- MySQL 8.0+ installed
- MySQL running on default port 3306

### 1. Create Database & User

```bash
# Connect to MySQL as root
mysql -u root -p

# Create database
CREATE DATABASE smartjobportal CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# Create user (optional)
CREATE USER 'smartjob_user'@'localhost' IDENTIFIED BY 'smartjob_password';

# Grant privileges
GRANT ALL PRIVILEGES ON smartjobportal.* TO 'smartjob_user'@'localhost';
FLUSH PRIVILEGES;

# Exit MySQL
EXIT;
```

### 2. Application Configuration

The `application.yml` is already configured for MySQL:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smartjobportal?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
  
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
```

### 3. Verify Connection

```bash
# Test MySQL connection
mysql -u root -p -e "SELECT VERSION();"

# List databases
mysql -u root -p -e "SHOW DATABASES;"
```

### 4. Docker Setup (Recommended)

Using Docker Compose with MySQL:

```bash
# Start all services
docker-compose up -d

# Verify MySQL is running
docker-compose ps

# View MySQL logs
docker-compose logs mysql

# Access MySQL from host
mysql -h 127.0.0.1 -P 3306 -u smartjob_user -p
```

### 5. Connect via Docker MySQL CLI

```bash
# Interactive MySQL shell
docker exec -it smartjob-mysql mysql -u smartjob_user -p smartjobportal

# Run SQL commands
docker exec smartjob-mysql mysql -u smartjob_user -p smartjobportal -e "SHOW TABLES;"
```

### 6. MySQL Credentials (Docker)

```
Host: localhost (or mysql service name in Docker)
Port: 3306
Database: smartjobportal
Username: smartjob_user
Password: smartjob_password
Root Password: root
```

### 7. Backup & Restore

```bash
# Backup database
mysqldump -u smartjob_user -p smartjobportal > backup.sql

# Restore database
mysql -u smartjob_user -p smartjobportal < backup.sql
```

### 8. Troubleshooting

**Connection Refused:**
```bash
# Check if MySQL is running
mysql -u root -p -e "SELECT 1;"

# Start MySQL (if using Docker)
docker-compose up -d mysql
```

**Access Denied:**
```sql
-- Reset password
ALTER USER 'smartjob_user'@'localhost' IDENTIFIED BY 'new_password';
FLUSH PRIVILEGES;
```

**Database Not Found:**
```bash
# List all databases
mysql -u root -p -e "SHOW DATABASES;"

# Create if missing
mysql -u root -p -e "CREATE DATABASE smartjobportal CHARACTER SET utf8mb4;"
```

### 9. Sample Data

```sql
-- Insert sample skills
INSERT INTO skills (name, description, category) VALUES
('Java', 'Java Programming Language', 'Programming Language'),
('Spring Boot', 'Spring Boot Framework', 'Framework'),
('MySQL', 'MySQL Database', 'Database'),
('Angular', 'Angular Framework', 'Frontend'),
('Docker', 'Docker Containerization', 'DevOps');

-- Insert sample users
INSERT INTO users (email, password, first_name, last_name, phone, role, active) VALUES
('jobseeker@example.com', '$2a$10$WqLZhYZ4p7QMqH6RZCqI4uVEMy3q7F8xR9.K2P5M8N1.L0J3C2B1a', 'John', 'Seeker', '1234567890', 'JOB_SEEKER', true);
```

### 10. Performance Tips

```sql
-- Check table sizes
SELECT table_name, ROUND(((data_length + index_length) / 1024 / 1024), 2) MB FROM information_schema.TABLES WHERE table_schema = 'smartjobportal';

-- Enable slow query log
SET GLOBAL slow_query_log = 'ON';
SET GLOBAL long_query_time = 2;

-- Check active connections
SHOW PROCESSLIST;
```

---

**Migration from PostgreSQL to MySQL:**

The pom.xml includes both PostgreSQL and MySQL drivers. The Hibernate dialect is set to MySQL8Dialect. Simply change the connection URL and restart!

---

Last Updated: December 24, 2025
