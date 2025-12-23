# 🐳 MySQL Docker Quick Reference

## ⚡ Start Everything with MySQL

```bash
docker-compose up -d
```

That's it! MySQL is now running.

---

## 🔧 Useful Docker Commands

```bash
# Check services status
docker-compose ps

# View logs
docker-compose logs -f mysql          # MySQL logs
docker-compose logs -f backend        # Backend logs
docker-compose logs -f frontend       # Frontend logs

# Access MySQL CLI from host
docker exec -it smartjob-mysql mysql -u smartjob_user -p

# Run SQL query
docker exec smartjob-mysql mysql -u smartjob_user -p smartjobportal -e "SHOW TABLES;"

# Stop services
docker-compose down

# Stop and remove data
docker-compose down -v

# Restart services
docker-compose restart
```

---

## 📊 MySQL Connection Details (Docker)

| Property | Value |
|----------|-------|
| Host | localhost or mysql (in Docker) |
| Port | 3306 |
| Database | smartjobportal |
| Root User | root |
| Root Password | root |
| App User | smartjob_user |
| App Password | smartjob_password |

---

## 🔐 Change MySQL Password (Docker)

```bash
# Access MySQL container
docker exec -it smartjob-mysql mysql -u root -p

# Change password
ALTER USER 'smartjob_user'@'%' IDENTIFIED BY 'new_password';
FLUSH PRIVILEGES;
EXIT;
```

---

## 💾 Backup & Restore (Docker)

```bash
# Backup database
docker exec smartjob-mysql mysqldump -u smartjob_user -p smartjobportal > backup.sql

# Restore database
docker exec -i smartjob-mysql mysql -u smartjob_user -p smartjobportal < backup.sql
```

---

## 📈 Check MySQL Disk Usage

```bash
docker exec smartjob-mysql mysql -u smartjob_user -p smartjobportal -e "
SELECT 
  table_name, 
  ROUND(((data_length + index_length) / 1024 / 1024), 2) AS size_mb 
FROM information_schema.TABLES 
WHERE table_schema = 'smartjobportal';
"
```

---

## 🧪 Test Data

```bash
# Insert test data
docker exec smartjob-mysql mysql -u smartjob_user -p smartjobportal -e "
INSERT INTO skills (name, description, category) VALUES 
('Java', 'Java Programming', 'Language'),
('MySQL', 'MySQL Database', 'Database');
"

# Verify
docker exec smartjob-mysql mysql -u smartjob_user -p smartjobportal -e "SELECT * FROM skills;"
```

---

## ⚠️ Troubleshooting

**Can't connect?**
```bash
# Check if MySQL container is running
docker-compose ps

# Start MySQL if stopped
docker-compose up -d mysql

# Check logs
docker-compose logs mysql
```

**Permission denied?**
```bash
# Check credentials
docker exec smartjob-mysql mysql -u root -p -e "SHOW DATABASES;"

# Create user if missing
docker exec smartjob-mysql mysql -u root -p -e "
CREATE USER 'smartjob_user'@'%' IDENTIFIED BY 'smartjob_password';
GRANT ALL ON smartjobportal.* TO 'smartjob_user'@'%';
FLUSH PRIVILEGES;
"
```

**Port 3306 already in use?**
```bash
# Kill process
lsof -i :3306 | grep LISTEN
kill -9 <PID>

# Or change port in docker-compose.yml
# Change: "3306:3306" to "3307:3306"
```

---

## 📚 Access Points

| Service | URL |
|---------|-----|
| Frontend | http://localhost:4200 |
| Backend API | http://localhost:8080/api |
| MySQL | localhost:3306 |
| Swagger Docs | http://localhost:8080/swagger-ui.html |

---

**Everything ready! Happy coding! 🚀**
