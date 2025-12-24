# 🚀 Project Task Management System

A full-stack project and task management application built with **Spring Boot** (Backend) and **React TypeScript** (Frontend).

**GitHub Repository**: [https://github.com/Abdellah-EL-MOUTAOUAKIL-04/project-task-management](https://github.com/Abdellah-EL-MOUTAOUAKIL-04/project-task-management)

---

## 📋 Table of Contents

- [Technologies](#-technologies-used)
- [Features](#-features)
- [Architecture](#-architecture)
- [Quick Start with Docker](#-option-1-launch-with-docker-recommended)
- [Manual Setup](#-option-2-manual-setup)
- [API Documentation](#-api-documentation)
- [Testing](#-testing)

---

## 🛠️ Technologies Used

### Backend
- **Spring Boot 4.0.0** (Java 21)
- **Spring Security** with JWT Authentication
- **Spring Data JPA** with Hibernate
- **MySQL 8.0** Database
- **Maven** Build Tool
- **Swagger/OpenAPI** Documentation
- **JUnit 5** for Testing

### Frontend
- **React 18** with TypeScript
- **React Router** for Navigation
- **React Query** for Data Fetching & Caching
- **Axios** for HTTP Requests
- **TailwindCSS** for Styling
- **Vite** as Build Tool

### DevOps
- **Docker** & **Docker Compose**
- **Multi-stage Builds** for Optimization
- **Nginx** for Frontend Serving

---

## ✨ Features

### Authentication & Security
- ✅ User Registration and Login
- ✅ JWT Token-based Authentication
- ✅ Secure Password Encryption (BCrypt)
- ✅ Protected API Routes
- ✅ CORS Configuration

### Project Management
- ✅ Create Projects with Title and Description
- ✅ List User's Projects
- ✅ View Project Details with Tasks
- ✅ Delete Projects
- ✅ Real-time Progress Tracking

### Task Management
- ✅ Create Tasks (Title, Description, Due Date)
- ✅ Update Task Details
- ✅ Mark Tasks as Completed
- ✅ Delete Tasks
- ✅ Filter Tasks by Project

### Additional Features
- ✅ User Data Isolation (Users only see their own data)
- ✅ Input Validation & Error Handling
- ✅ Responsive UI Design
- ✅ Loading States & Error Messages
- ✅ Progress Bar Visualization

---

## 🏗️ Architecture

```
project-task-management/
├── backend/                    # Spring Boot Application
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/.../backend/
│   │   │   │   ├── configuration/     # Security & Swagger Config
│   │   │   │   ├── controllers/       # REST Controllers
│   │   │   │   ├── dtos/              # Data Transfer Objects
│   │   │   │   ├── entities/          # JPA Entities
│   │   │   │   ├── exceptions/        # Exception Handling
│   │   │   │   ├── mappers/           # DTO Mappers
│   │   │   │   ├── repositories/      # Data Access Layer
│   │   │   │   ├── security/          # JWT & Security
│   │   │   │   └── service/           # Business Logic
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/                      # Unit & Integration Tests
│   ├── Dockerfile                     # Multi-stage Build
│   └── pom.xml                        # Maven Dependencies
│
├── frontend/                   # React TypeScript Application
│   ├── src/
│   │   ├── api/                       # API Client & Services
│   │   ├── components/                # Reusable Components
│   │   │   ├── common/                # Button, Input, Modal, etc.
│   │   │   ├── features/              # Feature Components
│   │   │   └── layout/                # Layout Components
│   │   ├── contexts/                  # React Context (Auth)
│   │   ├── hooks/                     # Custom React Hooks
│   │   ├── pages/                     # Page Components
│   │   ├── types/                     # TypeScript Interfaces
│   │   └── lib/                       # Query Client Config
│   ├── Dockerfile                     # Multi-stage Build
│   ├── nginx.conf                     # Nginx Configuration
│   └── package.json
│
└── docker-compose.yml          # Multi-container Setup
```

---

## 🐳 Option 1: Launch with Docker (Recommended)

### Prerequisites
- **Docker Desktop** installed and running
- **Docker Compose** (included with Docker Desktop)

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/Abdellah-EL-MOUTAOUAKIL-04/project-task-management.git
   cd project-task-management
   ```

2. **Start all services**
   ```bash
   docker-compose up -d --build
   ```
   
   This command will:
   - Build the backend and frontend Docker images
   - Start MySQL database
   - Wait for MySQL to be ready
   - Start the Spring Boot application
   - Start the React frontend with Nginx

3. **Verify services are running**
   ```bash
   docker-compose ps
   ```
   
   Expected output:
   ```
   NAME                                  STATUS
   project-task-management-mysql         Up (healthy)
   project-task-management-backend       Up
   project-task-management-frontend      Up
   ```

4. **Access the application**
   - **Frontend**: [http://localhost:3000](http://localhost:3000)
   - **Backend API**: [http://localhost:8083](http://localhost:8080)
   - **Swagger UI**: [http://localhost:8083/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### Default Test Accounts

After first startup, two test users are automatically created:

| Username | Password  | Roles        |
|----------|-----------|--------------|
| admin    | admin123  | ADMIN, USER  |
| user     | user123   | USER         |

---

## 🔧 Option 2: Manual Setup

### Prerequisites
- **Java 21** (JDK)
- **Maven 3.9+**
- **Node.js 18+** and **npm**
- **MySQL 8.0**

### Backend Setup

1. **Configure MySQL Database**
   ```sql
   CREATE DATABASE project_task_management_db;
   CREATE USER 'projectuser'@'localhost' IDENTIFIED BY 'projectpassword';
   GRANT ALL PRIVILEGES ON project_task_management_db.* TO 'projectuser'@'localhost';
   FLUSH PRIVILEGES;
   ```

2. **Configure application properties**
   
   Edit `backend/src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/project_task_management_db
   spring.datasource.username=projectuser
   spring.datasource.password=projectpassword
   ```

3. **Build and run the backend**
   ```bash
   cd backend
   mvn clean install
   mvn spring-boot:run
   ```
   
   The backend will start on **http://localhost:8083**

4. **Run tests**
   ```bash
   mvn test
   ```

### Frontend Setup

1. **Install dependencies**
   ```bash
   cd frontend
   npm install
   ```

2. **Configure environment**
   
   Create `frontend/.env`:
   ```env
   VITE_API_URL=http://localhost:8083
   ```

3. **Start development server**
   ```bash
   npm run dev
   ```
   
   The frontend will start on **http://localhost:3000**

4. **Build for production**
   ```bash
   npm run build
   ```

---

## 📚 API Documentation

Once the backend is running, access the interactive API documentation:

**Swagger UI**: [http://localhost:8083/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### Main Endpoints

#### Authentication
- `POST /auth/register` - Register a new user
- `POST /auth/login` - Login and get JWT token

#### Projects
- `GET /api/projects` - Get all user's projects
- `POST /api/projects` - Create a new project
- `GET /api/projects/{id}` - Get project details with tasks
- `GET /api/projects/{id}/progress` - Get project progress
- `DELETE /api/projects/{id}` - Delete a project

#### Tasks
- `GET /api/tasks/project/{projectId}` - Get all tasks for a project
- `POST /api/tasks` - Create a new task
- `PUT /api/tasks/{id}` - Update a task
- `PATCH /api/tasks/{id}/complete` - Mark task as completed
- `DELETE /api/tasks/{id}` - Delete a task

---

## 🧪 Testing

### Backend Tests

```bash
cd backend
mvn test
```

**Test Coverage:**
- Controller Tests (Integration Tests)
- Service Layer Tests (Unit Tests)
- Security Configuration Tests
- Repository Tests

**Total Tests**: 41 tests covering:
- Authentication flow
- Project CRUD operations
- Task management
- Authorization checks
- Exception handling

### Frontend Tests

```bash
cd frontend
npm test
```

---

## 🚀 Deployment Considerations

### Environment Variables

#### Backend
- `SPRING_DATASOURCE_URL` - Database connection URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password
- `JWT_SECRET` - Secret key for JWT signing (min 64 characters)

#### Frontend
- `VITE_API_URL` - Backend API base URL


## 👤 Author

**Abdellah EL MOUTAOUAKIL**

- GitHub: [@Abdellah-EL-MOUTAOUAKIL-04](https://github.com/Abdellah-EL-MOUTAOUAKIL-04)
- Repository: [project-task-management](https://github.com/Abdellah-EL-MOUTAOUAKIL-04/project-task-management)

---
