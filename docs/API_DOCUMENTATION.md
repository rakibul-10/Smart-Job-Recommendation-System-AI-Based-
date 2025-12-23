# API Documentation

## Base URL
```
http://localhost:8080/api
```

## Authentication
All protected endpoints require a Bearer token in the Authorization header:
```
Authorization: Bearer {jwt_token}
```

## Response Format
All responses follow this format:
```json
{
  "success": true,
  "message": "Operation successful",
  "data": {},
  "timestamp": "2025-12-24T10:30:00"
}
```

---

## 🔐 Authentication Endpoints

### Register User
**POST** `/auth/register`

Request:
```json
{
  "email": "user@example.com",
  "password": "secure_password",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "role": "JOB_SEEKER"
}
```

Response:
```json
{
  "success": true,
  "message": "User registered successfully",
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

### Login User
**POST** `/auth/login`

Request:
```json
{
  "email": "user@example.com",
  "password": "secure_password"
}
```

Response:
```json
{
  "success": true,
  "message": "User logged in successfully",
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

---

## 💼 Job Endpoints

### Get All Jobs
**GET** `/jobs`

Response:
```json
{
  "success": true,
  "message": "Jobs retrieved successfully",
  "data": [
    {
      "id": 1,
      "title": "Senior Java Developer",
      "description": "We are looking for an experienced Java developer...",
      "requirements": "Java, Spring Boot, microservices...",
      "experienceRequired": 5,
      "location": "San Francisco, CA",
      "salaryMin": 120000,
      "salaryMax": 150000,
      "jobType": "FULL_TIME",
      "active": true,
      "createdAt": "2025-12-01T10:00:00",
      "updatedAt": "2025-12-20T15:30:00",
      "recruiter": {
        "id": 2,
        "email": "recruiter@company.com",
        "firstName": "Jane",
        "lastName": "Smith"
      }
    }
  ]
}
```

### Get Job by ID
**GET** `/jobs/{id}`

### Create Job (Recruiter Only)
**POST** `/jobs`

⚠️ **Requires:** `Authorization: Bearer {token}` with RECRUITER role

Request:
```json
{
  "title": "Senior Java Developer",
  "description": "We are looking for an experienced Java developer...",
  "requirements": "Java, Spring Boot, microservices",
  "experienceRequired": 5,
  "location": "San Francisco, CA",
  "salaryMin": 120000,
  "salaryMax": 150000,
  "jobType": "FULL_TIME"
}
```

### Update Job (Recruiter Only)
**PUT** `/jobs/{id}`

### Delete Job (Recruiter Only)
**DELETE** `/jobs/{id}`

### Search Jobs
**GET** `/jobs/search?keyword=java`

---

## 📄 Resume Endpoints

### Upload Resume
**POST** `/resume/upload`

⚠️ **Requires:** `Authorization: Bearer {token}` with JOB_SEEKER role

Request (Form Data):
- `file`: PDF file (multipart/form-data)

Response:
```json
{
  "success": true,
  "message": "Resume uploaded successfully",
  "data": {
    "resumeId": 1,
    "extractedSkills": ["Java", "Spring Boot", "PostgreSQL", "Docker"],
    "skillCount": 4
  }
}
```

### Delete Resume
**DELETE** `/resume/{resumeId}`

⚠️ **Requires:** `Authorization: Bearer {token}`

---

## 🎯 Recommendation Endpoints

### Get Personalized Recommendations
**GET** `/recommendations`

⚠️ **Requires:** `Authorization: Bearer {token}` with JOB_SEEKER role

Response:
```json
{
  "success": true,
  "message": "Recommendations retrieved successfully",
  "data": [
    {
      "job": {
        "id": 1,
        "title": "Senior Java Developer",
        "description": "...",
        ...
      },
      "matchingScore": 0.85,
      "matchingPercentage": 85,
      "matchedSkills": ["Java", "Spring Boot", "PostgreSQL"],
      "missingSkills": ["Docker", "Kubernetes"],
      "relevanceReason": "Excellent match! You have most of the required skills."
    }
  ]
}
```

### Get Recommendations by Skills
**GET** `/recommendations/by-skills`

⚠️ **Requires:** `Authorization: Bearer {token}` with JOB_SEEKER role

---

## 🏷️ Skill Endpoints

### Get All Skills
**GET** `/skills`

Response:
```json
{
  "success": true,
  "message": "Skills retrieved successfully",
  "data": [
    {
      "id": 1,
      "name": "Java",
      "description": "Java programming language",
      "category": "Programming Language"
    },
    {
      "id": 2,
      "name": "Spring Boot",
      "description": "Spring Boot framework",
      "category": "Framework"
    }
  ]
}
```

### Get Skill by ID
**GET** `/skills/{id}`

### Create Skill
**POST** `/skills`

Request:
```json
{
  "name": "Java",
  "description": "Java programming language",
  "category": "Programming Language"
}
```

### Search Skills
**GET** `/skills/search?keyword=java`

### Delete Skill
**DELETE** `/skills/{id}`

---

## Error Responses

### Unauthorized (401)
```json
{
  "success": false,
  "message": "Unauthorized",
  "timestamp": "2025-12-24T10:30:00"
}
```

### Forbidden (403)
```json
{
  "success": false,
  "message": "Access denied",
  "timestamp": "2025-12-24T10:30:00"
}
```

### Not Found (404)
```json
{
  "success": false,
  "message": "Resource not found",
  "timestamp": "2025-12-24T10:30:00"
}
```

### Bad Request (400)
```json
{
  "success": false,
  "message": "Invalid request parameters",
  "timestamp": "2025-12-24T10:30:00"
}
```

### Internal Server Error (500)
```json
{
  "success": false,
  "message": "Internal server error",
  "timestamp": "2025-12-24T10:30:00"
}
```

---

## Status Codes

| Code | Meaning |
|------|---------|
| 200 | OK |
| 201 | Created |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 500 | Internal Server Error |

---

## Rate Limiting

Currently no rate limiting is implemented. Future versions will include:
- 100 requests per minute per user
- 1000 requests per hour per user

---

## Pagination

Future API versions will support pagination:
```
GET /api/jobs?page=0&size=10&sort=createdAt,desc
```

---

Last Updated: December 24, 2025
