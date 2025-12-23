# Smart Job Recommendation System (AI-Based)

A full-stack web application that helps job seekers find the best job matches based on their skills and experience using intelligent cosine similarity matching and rule-based scoring algorithms.

## 🎯 Features

### For Job Seekers
- **User Registration & Authentication** - Secure JWT-based authentication
- **Resume Upload & Skill Extraction** - Automatic skill extraction from PDF resumes
- **Smart Job Recommendations** - AI-powered personalized job matches
- **Matching Score Visualization** - Visual display of job-skill matching percentage
- **Job Application** - Apply to jobs directly from the dashboard
- **Browse All Jobs** - Search and filter job postings

### For Recruiters
- **Job Posting Management** - Create, update, and delete job postings
- **Skill Requirements** - Define required skills with priority levels
- **Applicant Management** - View and manage job applications
- **Job Analytics** - Track job posting performance

### For Administrators
- **User Management** - Manage users and assign roles
- **Job Moderation** - Monitor and approve job postings
- **System Overview** - Dashboard with system statistics
- **Role-based Access Control** - Manage user permissions

## 🏗️ System Architecture

### Technology Stack

**Backend:**
- Java 17
- Spring Boot 3.1.5
- Spring Security with JWT
- Hibernate/JPA
- PostgreSQL/MySQL
- Apache PDFBox (PDF extraction)
- Apache OpenNLP (NLP processing)

**Frontend:**
- Angular 16
- TypeScript
- Bootstrap 5
- RxJS
- Axios

## 📁 Project Structure

```
Smart Job Recommendation System/
├── backend/
│   ├── src/main/java/com/smartjobportal/
│   │   ├── config/              # Configuration classes
│   │   ├── controller/          # REST API endpoints
│   │   ├── dto/                 # Data Transfer Objects
│   │   ├── entity/              # JPA entities
│   │   ├── repository/          # Data access layer
│   │   ├── security/            # JWT & security config
│   │   ├── service/             # Business logic
│   │   │   ├── impl/            # Service implementations
│   │   │   └── matching/        # Job matching engine
│   │   └── exception/           # Exception handling
│   └── pom.xml                  # Maven dependencies
│
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── auth/            # Login/Register components
│   │   │   ├── job-seeker/      # Job seeker dashboard
│   │   │   ├── recruiter/       # Recruiter panels
│   │   │   ├── admin/           # Admin panels
│   │   │   ├── services/        # API services
│   │   │   ├── guards/          # Route guards
│   │   │   ├── models/          # TypeScript models
│   │   │   └── components/      # Reusable components
│   │   ├── main.ts              # Application entry point
│   │   └── styles.css           # Global styles
│   └── package.json             # NPM dependencies
│
└── docs/                        # Documentation
    ├── API_DOCUMENTATION.md     # API endpoints
    ├── DATABASE_SCHEMA.md       # Database design
    └── SETUP_GUIDE.md           # Installation guide
```

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Node.js 18+
- npm or yarn
- PostgreSQL 12+ (or MySQL 8+)
- Git

### Backend Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/yourusername/smart-job-portal.git
   cd smart-job-portal/backend
   ```

2. **Configure Database:**
   Edit `src/main/resources/application.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/smartjobportal
       username: postgres
       password: your_password
   ```

3. **Build and Run:**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

   The backend will start at `http://localhost:8080`

### Frontend Setup

1. **Navigate to frontend directory:**
   ```bash
   cd ../frontend
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Start development server:**
   ```bash
   ng serve
   ```

   The frontend will be available at `http://localhost:4200`

## 🔐 Authentication Flow

1. **User Registration:**
   ```bash
   POST /api/auth/register
   {
     "email": "user@example.com",
     "password": "password123",
     "firstName": "John",
     "lastName": "Doe",
     "phone": "1234567890",
     "role": "JOB_SEEKER"
   }
   ```

2. **User Login:**
   ```bash
   POST /api/auth/login
   {
     "email": "user@example.com",
     "password": "password123"
   }
   ```

3. **Response:**
   ```json
   {
     "success": true,
     "data": {
       "token": "eyJhbGciOiJIUzUxMiJ9...",
       "type": "Bearer",
       "userId": 1,
       "email": "user@example.com",
       "firstName": "John",
       "lastName": "Doe",
       "role": "JOB_SEEKER"
     }
   }
   ```

4. **Use Token in Requests:**
   ```bash
   Authorization: Bearer {token}
   ```

## 📚 API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user

### Jobs
- `GET /api/jobs` - Get all active jobs
- `GET /api/jobs/{id}` - Get job by ID
- `POST /api/jobs` - Create new job (Recruiter only)
- `PUT /api/jobs/{id}` - Update job (Recruiter only)
- `DELETE /api/jobs/{id}` - Delete job (Recruiter only)
- `GET /api/jobs/search?keyword=...` - Search jobs

### Resume
- `POST /api/resume/upload` - Upload resume (PDF)
- `DELETE /api/resume/{id}` - Delete resume

### Recommendations
- `GET /api/recommendations` - Get personalized job recommendations
- `GET /api/recommendations/by-skills` - Get recommendations by skills

### Skills
- `GET /api/skills` - Get all skills
- `GET /api/skills/{id}` - Get skill by ID
- `POST /api/skills` - Create skill
- `GET /api/skills/search?keyword=...` - Search skills
- `DELETE /api/skills/{id}` - Delete skill

## 🤖 Job Matching Algorithm

The matching engine uses a combination of:

### 1. **Cosine Similarity**
Compares the user's skills vector with job requirement's skills vector:
```
similarity = matched_skills / total_required_skills
```

### 2. **Rule-Based Boosts**
Additional scoring adjustments:
- **Skill Priority Matching**: Must-have skills boost by 2x
- **Experience Matching**: Adjust score based on experience level
- **Weighted Scoring**: Combine all factors for final score

### 3. **Final Score Calculation**
```
final_score = cosine_similarity + rule_based_boost
final_score = min(final_score, 1.0)  // Normalize to [0, 1]
```

## 📊 Database Schema

### Core Tables:
- **users** - User accounts with roles
- **roles** - User role definitions
- **jobs** - Job postings
- **skills** - Available skills
- **user_skills** - User's skills with proficiency
- **job_skills** - Job required skills with priority
- **resumes** - User resume documents
- **job_applications** - Job applications

## 🔒 Security Features

- **JWT Authentication** - Secure token-based authentication
- **BCrypt Password Hashing** - Passwords encrypted with BCrypt
- **Role-Based Access Control** - Route and API level protection
- **CORS Configuration** - Secured cross-origin requests
- **Input Validation** - Server-side validation for all inputs
- **SQL Injection Prevention** - Parameterized queries with JPA

## 📋 User Roles

### JOB_SEEKER
- Upload resume
- View job recommendations
- Apply to jobs
- Search jobs

### RECRUITER
- Create job postings
- Edit/delete own jobs
- View applications
- Manage job postings

### ADMIN
- Manage all users
- Approve/reject job postings
- View system analytics
- Manage skills database

## 🧪 Testing

### Backend Unit Tests
```bash
mvn test
```

### Frontend Unit Tests
```bash
ng test
```

### API Integration Tests
```bash
mvn verify
```

## 📦 Deployment

### Using Docker

1. **Build Docker images:**
   ```bash
   docker build -f backend/Dockerfile -t smart-job-backend:latest ./backend
   docker build -f frontend/Dockerfile -t smart-job-frontend:latest ./frontend
   ```

2. **Run with Docker Compose:**
   ```bash
   docker-compose up -d
   ```

### Using Kubernetes
See [Kubernetes deployment guide](./docs/K8S_DEPLOYMENT.md)

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see [LICENSE](LICENSE) file for details.

## 👥 Authors

- **Your Name** - Initial work

## 🙏 Acknowledgments

- Spring Boot team
- Angular team
- OpenNLP community
- All contributors

## 📞 Support

For support, email support@smartjobportal.com or open an issue in the repository.

---

**Last Updated:** December 24, 2025  
**Version:** 1.0.0
