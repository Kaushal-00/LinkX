
# LinkX — URL Shortener & Link Management Platform

LinkX is a full-stack, backend-focused URL shortening and link
management platform designed to convert lengthy URLs into short,
customizable and easily shareable links.

The platform aims to provide centralized link management, QR code
generation and detailed link analytics through a clean and
user-friendly interface.

## Project Status

Currently under active development.

Current Version: v0.1.0

Phase 01 — Project Planning & Foundation

The initial project foundation, database connectivity and
frontend-backend integration have been completed.

## Features

### Implemented

- Spring Boot backend foundation
- React and TypeScript frontend foundation
- Tailwind CSS integration
- MySQL database connectivity
- Spring Data JPA and Hibernate configuration
- REST API architecture
- Centralized CORS configuration
- Backend and database health APIs
- Frontend system status page
- Git-based development workflow

### Planned

- URL shortening
- Random and custom short aliases
- Public URL redirection
- User registration and authentication
- Centralized link management dashboard
- Link activation and expiration
- Search, filtering and sorting
- QR code generation and download
- Individual link analytics
- Click tracking and traffic insights
- Responsive light and dark themes

## Technology Stack

### Backend

- Java
- Spring Boot
- Spring MVC
- Spring REST
- Spring Data JPA
- Hibernate
- Maven

### Frontend

- React
- TypeScript
- Vite
- Tailwind CSS
- Fetch API

### Database

- MySQL
- MySQL Connector/J
- HikariCP

### Development Tools

- IntelliJ IDEA
- Visual Studio Code
- Postman
- MySQL Workbench
- Git and GitHub

## System Architecture

```mermaid
flowchart TD
    A[React + TypeScript Frontend]
    B[Spring Boot REST API]
    C[Service Layer]
    D[Repository Layer]
    E[Spring Data JPA / Hibernate]
    F[(MySQL Database)]

    A <-->|HTTP / JSON| B
    B --> C
    C --> D
    D --> E
    E <--> F
```

The application follows a monolithic backend architecture
with a separate React frontend maintained in a single repository.

The service and repository layers will be expanded during
the upcoming development phases.

## Project Structure

```text
LinkX/
├── backend/
│   ├── .mvn/
│   ├── src/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
├── frontend/
│   ├── public/
│   ├── src/
│   ├── package.json
│   ├── tsconfig.json
│   └── vite.config.ts
├── Docs/
├── .gitignore
└── README.md
```

## Getting Started

### Prerequisites

- JDK 25
- MySQL Server
- Node.js 22.12.0 or compatible newer version
- npm
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/Kaushal-00/LinkX.git
cd LinkX
```

### 2. Database Configuration

Create a MySQL database:

```sql
CREATE DATABASE IF NOT EXISTS linkx_db;
```

Configure the database connection using the properties
defined in:

```text
backend/src/main/resources/application.properties
```

Provide your local database credentials through environment
variables or your IDE run configuration as required.

Do not commit database passwords or other sensitive credentials.

### 3. Start the Backend

Navigate to the backend directory:

```bash
cd backend
```

For Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

For Linux or macOS:

```bash
./mvnw spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

The backend can also be started using IntelliJ IDEA.

### 4. Start the Frontend

Open a separate terminal from the repository root:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

### 5. Verify the Application

Open the frontend in your browser and verify that the
frontend, backend and database services are operational.

## Available REST APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/v1/health | Backend health status |
| GET | /api/v1/health/database | Database connectivity status |

Additional REST APIs will be introduced in upcoming phases.

## Development Roadmap

| Phase | Description | Status |
|-------|-------------|--------|
| 01 | Project Planning & Foundation | Completed |
| 02 | Core URL Shortening & Redirection | Planned |
| 03 | Authentication & Link Management | Planned |
| 04 | QR Code Generation & Analytics | Planned |
| 05 | Frontend Development & Integration | Planned |
| 06 | Testing, Optimization & Deployment | Planned |

## Git Branching Strategy

- main — Stable releases
- develop — Integrated development
- feature/* — Feature development
- fix/* — Bug fixes

## Documentation

Project documentation is maintained in the `Docs/` directory.

## Author

**Kaushal Kathiriya**

Java Full Stack Developer | Information Technology Undergraduate

GitHub: https://github.com/Kaushal-00

---

LinkX — Shorten. Share. Track.
