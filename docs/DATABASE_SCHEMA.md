# Database Schema

## ER Diagram

```
┌─────────────┐       ┌─────────────┐       ┌──────────────┐
│    users    │───────│    roles    │───────│  user_roles  │
└─────────────┘       └─────────────┘       └──────────────┘
      │
      │ 1:N
      ├────────────────────┐
      │                    │
      ▼                    ▼
┌──────────────┐      ┌──────────────┐
│   resumes    │      │  user_skills │
└──────────────┘      └──────────────┘
                            │
                            │ N:1
                            ▼
                      ┌──────────────┐
                      │   skills     │
                      └──────────────┘
                            ▲
                            │ N:1
                      ┌──────────────┐
                      │  job_skills  │
                      └──────────────┘
                            │
                            │ N:1
                            ▼
┌──────────────┐      ┌──────────────┐
│     jobs     │◄─────│ job_applied  │
└──────────────┘      └──────────────┘
      ▲
      │ N:1 (recruiter_id)
      │
┌─────────────┐
│    users    │
└─────────────┘
```

## Tables

### users
Stores user account information.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| email | VARCHAR(255) | UNIQUE, NOT NULL | User email |
| password | VARCHAR(255) | NOT NULL | Hashed password |
| first_name | VARCHAR(100) | NOT NULL | User's first name |
| last_name | VARCHAR(100) | NOT NULL | User's last name |
| phone | VARCHAR(20) | NOT NULL | Contact phone number |
| role | ENUM | NOT NULL | ADMIN, JOB_SEEKER, RECRUITER |
| active | BOOLEAN | DEFAULT true | Account status |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation time |
| updated_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Last update time |

**SQL:**
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  role ENUM('ADMIN', 'JOB_SEEKER', 'RECRUITER') NOT NULL,
  active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### resumes
Stores uploaded resume documents and extracted text.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| user_id | BIGINT | FK, NOT NULL | Reference to users table |
| file_name | VARCHAR(255) | NOT NULL | Original file name |
| file_path | VARCHAR(500) | NOT NULL | Storage path |
| raw_text | LONGTEXT | | Extracted text from PDF |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Upload time |

**SQL:**
```sql
CREATE TABLE resumes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  file_name VARCHAR(255) NOT NULL,
  file_path VARCHAR(500) NOT NULL,
  raw_text LONGTEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

### skills
Available skills in the system.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| name | VARCHAR(100) | UNIQUE, NOT NULL | Skill name |
| description | TEXT | | Skill description |
| category | VARCHAR(50) | | Skill category |

**SQL:**
```sql
CREATE TABLE skills (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) UNIQUE NOT NULL,
  description TEXT,
  category VARCHAR(50)
);
```

### user_skills
Maps user to their skills with proficiency level.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| user_id | BIGINT | FK, NOT NULL | Reference to users |
| skill_id | BIGINT | FK, NOT NULL | Reference to skills |
| proficiency_level | VARCHAR(20) | | BEGINNER, INTERMEDIATE, ADVANCED, EXPERT |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Assignment time |

**SQL:**
```sql
CREATE TABLE user_skills (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  skill_id BIGINT NOT NULL,
  proficiency_level VARCHAR(20),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE RESTRICT,
  UNIQUE KEY unique_user_skill (user_id, skill_id)
);

CREATE INDEX idx_user_skills_user_id ON user_skills(user_id);
CREATE INDEX idx_user_skills_skill_id ON user_skills(skill_id);
```

### jobs
Job postings created by recruiters.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| title | VARCHAR(255) | NOT NULL | Job title |
| description | TEXT | | Job description |
| requirements | TEXT | | Job requirements |
| recruiter_id | BIGINT | FK, NOT NULL | Posted by recruiter |
| experience_required | INT | | Required years of experience |
| location | VARCHAR(255) | | Job location |
| salary_min | DECIMAL(10,2) | | Minimum salary |
| salary_max | DECIMAL(10,2) | | Maximum salary |
| job_type | VARCHAR(50) | | FULL_TIME, PART_TIME, CONTRACT, REMOTE |
| active | BOOLEAN | DEFAULT true | Job status |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Created time |
| updated_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Updated time |

**SQL:**
```sql
CREATE TABLE jobs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255) NOT NULL,
  description TEXT,
  requirements TEXT,
  recruiter_id BIGINT NOT NULL,
  experience_required INT,
  location VARCHAR(255),
  salary_min DECIMAL(10,2),
  salary_max DECIMAL(10,2),
  job_type VARCHAR(50),
  active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (recruiter_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_jobs_recruiter_id ON jobs(recruiter_id);
CREATE INDEX idx_jobs_active ON jobs(active);
```

### job_skills
Required skills for each job with priority.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| job_id | BIGINT | FK, NOT NULL | Reference to jobs |
| skill_id | BIGINT | FK, NOT NULL | Reference to skills |
| priority | INT | | 1=must have, 2=nice to have |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Assignment time |

**SQL:**
```sql
CREATE TABLE job_skills (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  job_id BIGINT NOT NULL,
  skill_id BIGINT NOT NULL,
  priority INT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
  FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE RESTRICT,
  UNIQUE KEY unique_job_skill (job_id, skill_id)
);

CREATE INDEX idx_job_skills_job_id ON job_skills(job_id);
CREATE INDEX idx_job_skills_skill_id ON job_skills(skill_id);
```

### job_applications
Tracks job applications from job seekers.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Primary key |
| job_id | BIGINT | FK, NOT NULL | Reference to jobs |
| job_seeker_id | BIGINT | FK, NOT NULL | Reference to user |
| status | VARCHAR(50) | | APPLIED, ACCEPTED, REJECTED, PENDING |
| matching_score | DECIMAL(5,2) | | AI calculated match score |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Application time |
| updated_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Last update |

**SQL:**
```sql
CREATE TABLE job_applications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  job_id BIGINT NOT NULL,
  job_seeker_id BIGINT NOT NULL,
  status VARCHAR(50) DEFAULT 'APPLIED',
  matching_score DECIMAL(5,2),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
  FOREIGN KEY (job_seeker_id) REFERENCES users(id) ON DELETE CASCADE,
  UNIQUE KEY unique_job_application (job_id, job_seeker_id)
);

CREATE INDEX idx_applications_job_seeker_id ON job_applications(job_seeker_id);
CREATE INDEX idx_applications_job_id ON job_applications(job_id);
```

## Indexes

Key indexes for performance optimization:

```sql
-- User indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);

-- Resume indexes
CREATE INDEX idx_resumes_user_id ON resumes(user_id);

-- Job indexes
CREATE INDEX idx_jobs_recruiter_id ON jobs(recruiter_id);
CREATE INDEX idx_jobs_active ON jobs(active);
CREATE INDEX idx_jobs_location ON jobs(location);

-- Skill indexes
CREATE INDEX idx_skills_name ON skills(name);

-- Relationship indexes
CREATE INDEX idx_user_skills_user_id ON user_skills(user_id);
CREATE INDEX idx_user_skills_skill_id ON user_skills(skill_id);
CREATE INDEX idx_job_skills_job_id ON job_skills(job_id);
CREATE INDEX idx_job_skills_skill_id ON job_skills(skill_id);
```

## Sample Data

```sql
-- Insert sample skills
INSERT INTO skills (name, description, category) VALUES
('Java', 'Java programming language', 'Programming Language'),
('Spring Boot', 'Spring Boot framework', 'Framework'),
('PostgreSQL', 'PostgreSQL database', 'Database'),
('Docker', 'Docker containerization', 'DevOps'),
('Angular', 'Angular framework', 'Frontend Framework'),
('Python', 'Python programming language', 'Programming Language');

-- Insert sample user
INSERT INTO users (email, password, first_name, last_name, phone, role) VALUES
('john@example.com', '$2a$10$...', 'John', 'Doe', '1234567890', 'JOB_SEEKER');

-- Link user to skills
INSERT INTO user_skills (user_id, skill_id, proficiency_level) VALUES
(1, 1, 'ADVANCED'),
(1, 2, 'ADVANCED'),
(1, 3, 'INTERMEDIATE');
```

---

Last Updated: December 24, 2025
