# LinkX — URL Shortener & Link Management Platform

![Version](https://img.shields.io/badge/version-0.1.0-blue)
![Java](https://img.shields.io/badge/Java-Backend-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-Backend-green)
![React](https://img.shields.io/badge/React-Frontend-61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-Frontend-3178C6)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

## Overview

LinkX is a full-stack URL shortening and link management
platform designed to convert lengthy URLs into short,
personalized and easily shareable links.

The platform aims to provide custom short URLs, QR code
generation, centralized link management and detailed
link analytics through a modern and responsive interface.

LinkX focuses on building a secure, scalable and
maintainable Java backend using Spring Boot, supported
by a React and TypeScript frontend.

## Current Development Status

Version: v0.1.0

Phase 01 — Project Planning & Foundation

The initial project foundation includes:

- Spring Boot backend configuration
- MySQL database design and connectivity
- REST API health endpoints
- React and TypeScript frontend
- Vite and Tailwind CSS configuration
- Frontend-backend integration
- Centralized CORS configuration
- Git and GitHub branch management
- Successful frontend production build

Core URL shortening and link management features
will be implemented in upcoming development phases.

## Planned Features

- URL shortening with automatically generated aliases
- Custom short URL aliases
- Fast URL redirection
- User authentication and account management
- Centralized link management dashboard
- Link editing, deletion and activation controls
- Link expiration management
- QR code generation and download
- Individual link analytics
- Click tracking and traffic insights
- Search, filtering and sorting
- Responsive light and dark mode interface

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
- HTML and CSS

### Database

- MySQL
- MySQL Connector/J
- HikariCP

### Development Tools

- IntelliJ IDEA
- Visual Studio Code
- MySQL Workbench
- Postman
- Git and GitHub
- npm

## System Architecture

Browser / React Frontend
        |
        | HTTP / REST API
        |
Spring Boot Backend
        |
        | Controller
        | Service (planned)
        | Repository (planned)
        |
Spring Data JPA / Hibernate
        |
        |
MySQL Database

The application follows a monolithic backend
architecture with a separate React frontend,
maintained within a single Git repository.

## Project Structure

```text
LinkX/
├── backend/
│   └── linkx-backend/
│       ├── src/
│       ├── pom.xml
│       ├── mvnw
│       └── mvnw.cmd
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── config/
│   │   ├── pages/
│   │   ├── services/
│   │   └── types/
│   ├── package.json
│   ├── package-lock.json
│   └── vite.config.ts
├── Docs/
│   └── database-design.md
├── .gitignore
└── README.md
```

## Getting Started

### Prerequisites

- JDK compatible with the backend pom.xml
- Node.js 22.12 or compatible newer version
- npm
- MySQL Server
- Git
- IntelliJ IDEA or another Java IDE
- Visual Studio Code or another frontend editor

### 1. Clone the Repository

```bash
git clone https://github.com/Kaushal-00/LinkX.git
cd LinkX
```

### 2. Configure MySQL Database

Create the database:

```sql
CREATE DATABASE IF NOT EXISTS linkx_db;
```

Configure the database username and password
according to your local MySQL installation.

Review the backend configuration file:

```text
backend/linkx-backend/src/main/resources/application.properties
```

Provide the required database credentials through
your local application configuration or IDE
environment variables.

Do not commit sensitive credentials to GitHub.

### 3. Start the Backend

Navigate to the backend project:

```powershell
cd backend/linkx-backend
```

Run the Spring Boot application:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, open the backend project in IntelliJ IDEA
and run the main Spring Boot application class.

Backend URL:

http://localhost:8080

### 4. Start the Frontend

Open a separate terminal from the repository root:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

http://localhost:5173

### 5. Build the Frontend

```bash
npm run build
```

The production build is generated inside frontend/dist.

## Available REST APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/v1/health | Check backend availability |
| GET | /api/v1/health/database | Check database connectivity |

Additional REST APIs will be introduced during
subsequent development phases.

## Development Roadmap

- [x] Phase 01 — Project Planning & Foundation
- [ ] Phase 02 — Core URL Shortening & Redirection
- [ ] Phase 03 — Authentication & Link Management
- [ ] Phase 04 — QR Code Generation & Analytics
- [ ] Phase 05 — Frontend Development & Integration
- [ ] Phase 06 — Testing, Optimization & Deployment

## Git Branch Strategy

| Branch | Purpose |
|--------|---------|
| main | Stable project releases |
| develop | Integration and ongoing development |
| feature/* | Individual feature development |
| fix/* | Bug fixes and improvements |

## Documentation

- [Database Design](Docs/database-design.md)

## Author

Kaushal Kathiriya

Java Full Stack Developer | Information Technology Undergraduate

GitHub: https://github.com/Kaushal-00

## Project Status

LinkX is currently under active development.

The project is being developed incrementally,
with an emphasis on clean architecture,
practical backend engineering and maintainable code.
