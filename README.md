# LinkX — URL Shortener & Link Management Platform

LinkX is a full-stack, backend-focused URL shortening and link
management platform designed to convert lengthy URLs into short,
customizable and easily shareable links.

The platform aims to provide centralized link management, QR code
generation and detailed link analytics through a clean and
user-friendly interface.

## Live Demo

Access LinkX here:

[Launch LinkX](https://linkx-kaushal.onrender.com/)

Note: The application is hosted on a free cloud
instance. The first request after inactivity may
take approximately one minute.

## Project Status

Version: v1.0.0

Core development completed.

LinkX supports URL shortening, custom aliases,
public redirection, session-based authentication,
link management, QR code generation, traffic
analytics and a responsive web dashboard.

### Phase 01 — Project Planning & Foundation ✅

- Project structure and Git repository setup
- Spring Boot backend configuration
- MySQL database configuration
- React, TypeScript, Vite and Tailwind CSS setup
- Backend and database health APIs
- Frontend and backend connectivity

### Phase 02 — Core URL Shortening & Redirection ✅

- URL shortening with automatically generated short codes
- Custom alias creation and validation
- SecureRandom-based short code generation
- Alias availability checking
- Database-level alias uniqueness
- Case-sensitive short codes
- Optional link expiration
- Active and inactive link handling
- Public URL redirection using HTTP 302
- Request validation
- Centralized exception handling
- Consistent JSON error responses
- Manual REST API testing using Postman

## Phase 03 — User Authentication & Authorization

### Implemented Features

- User registration with unique email and username.
- Secure password hashing using BCrypt.
- Spring Security integration.
- Session-based authentication and logout.
- CSRF protection and credential-enabled CORS.
- Current authenticated user retrieval.
- User profile management.
- Username availability and uniqueness validation.
- Secure password changes and existing session invalidation.
- Centralized authentication and authorization exception handling.
- User-specific link ownership and retrieval.
- Protection against unauthorized access to other users' links.
- Public URL redirection without authentication.

### Authentication APIs

| Method | Endpoint | Access |
|--------|----------|--------|
| GET | /api/v1/auth/csrf | Public |
| POST | /api/v1/auth/register | Public |
| POST | /api/v1/auth/login | Public |
| POST | /api/v1/auth/logout | Session |
| GET | /api/v1/auth/me | Authenticated |
| PUT | /api/v1/auth/profile | Authenticated |
| GET | /api/v1/auth/username-availability | Authenticated |
| PUT | /api/v1/auth/password | Authenticated |

### Link Management APIs

| Method | Endpoint | Access |
|--------|----------|--------|
| POST | /api/v1/links | Authenticated |
| GET | /api/v1/links | Owner-specific |
| GET | /api/v1/links/{id} | Owner-specific |
| GET | /api/v1/links/availability | Authenticated |
| GET | /r/{shortCode} | Public |

### Authentication Workflow

1. Retrieve a CSRF token.
2. Submit email and password as URL-encoded form data.
3. Maintain the JSESSIONID session cookie.
4. Retrieve the authenticated user using /api/v1/auth/me.
5. Retrieve a valid CSRF token for state-changing requests.
6. Access protected resources.
7. Logout to invalidate the authenticated session.

### Database Relationship

- One user can own multiple shortened links.
- Each newly created link belongs to one authenticated user.
- Link ownership is maintained using the user_id foreign key.
- Legacy links without owners remain publicly accessible through
  redirection, subject to their active and expiration status.

### Project Status

- [x] Phase 01 — Project Planning & Foundation
- [x] Phase 02 — Core URL Shortening & Redirection
- [x] Phase 03 — Authentication & Authorization
- [x] Phase 04 — Link Management & QR Code Generation
- [x] Phase 05 — Link Analytics
- [x] Phase 06 — Frontend Integration, Testing & Deployment

Current version: v1.0.0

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
- Git-based development workflow
- URL shortening with random and custom aliases
- Alias availability checking and validation
- Unique and case-sensitive short codes
- Optional link expiration
- Active and inactive link handling
- Public URL redirection
- Centralized exception handling and JSON error responses
- Centralized link management dashboard
- Responsive light and dark themes
- Application deployment

### Link Management

- Create shortened URLs with random or custom aliases.
- Retrieve and manage authenticated user's links.
- Update destination URLs, titles and expiration dates.
- Activate and deactivate links.
- Soft deletion with permanent alias reservation.
- Search links by title, short code or original URL.
- Filter links by active, inactive and expired status.
- Sort links by newest, oldest or title.
- Database-level pagination.
- Ownership-based authorization.

### QR Code Generation

- Dynamic QR code generation using ZXing.
- QR code preview and PNG download.
- In-memory image generation without file storage.
- Ownership-protected QR code APIs.
- Persistent QR functionality when destination URLs change,
  provided the shortened URL remains unchanged.

### Link Analytics & Traffic Tracking

- Automatic click tracking during public URL redirection.
- Individual link performance analytics.
- Total, daily, last 7 days and last 30 days click counts.
- Last accessed date and time.
- Browser, device type and operating system detection.
- Referral source hostname extraction.
- Daily traffic data for visualization.
- Database-level aggregation using COUNT, MAX and GROUP BY.
- User-specific dashboard statistics.
- Ownership-based analytics authorization.
- Independent analytics transactions and failure handling.
- Privacy-conscious visitor information collection.
- Composite database indexing for efficient analytics queries.

### Analytics Design

- Each recorded GET redirection creates a visit record.
- Invalid, inactive, expired and deleted links are excluded.
- HEAD requests and QR code generation do not count as visits.
- Reporting periods use UTC.
- Repeated visits and bots contribute to total click counts.
- Visitor IP addresses and raw request headers are not stored.
- Dashboard statistics exclude soft-deleted links.
- Analytics failures do not unnecessarily interrupt valid redirection.

## Technology Stack

### Backend

- Java 25
- Spring Boot
- Spring MVC
- Spring Security
- Spring Data JPA
- Hibernate
- REST APIs
- Maven
- ZXing

### Frontend

- React
- TypeScript
- Vite
- Tailwind CSS
- Recharts
- Fetch API

### Database

- MySQL (Local Development)
- TiDB Cloud (Production)
- MySQL Connector/J
- HikariCP

### Deployment

- Docker
- Render
- Git and GitHub

### Development Tools

- IntelliJ IDEA
- Visual Studio Code
- Postman
- MySQL Workbench

## System Architecture

```mermaid
flowchart TD
    A[React + TypeScript Frontend]
    B[Spring Boot REST API]
    C[Service Layer]
    D[Repository Layer]
    E[Spring Data JPA / Hibernate]
    F[(MySQL / TiDB Cloud Database)]

    A <-->|HTTP / JSON| B
    B --> C
    C --> D
    D --> E
    E <--> F
```

The application follows a monolithic backend architecture
with a separate React frontend maintained in a single repository.

The backend follows a layered architecture that separates
request handling, business logic and database operations.

In production, the React production build and Spring Boot
backend are packaged into a single executable JAR and
deployed using Docker on Render.

Spring Boot serves both the React frontend and REST APIs
through its embedded Tomcat server.

## Project Structure

```text
LinkX/
├── backend/       # Spring Boot application
├── frontend/      # React TypeScript application
├── Docs/          # Project documentation
├── Dockerfile
├── .dockerignore
├── .gitignore
├── LICENSE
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

The available backend REST APIs can also be tested
independently using Postman.

## API Documentation

### Base URL

```text
http://localhost:8080
```

### Available Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/health` | Backend health status |
| GET | `/api/v1/health/database` | Database connectivity status |
| POST | `/api/v1/links` | Create a shortened URL |
| GET | `/api/v1/links/availability?alias={alias}` | Check alias availability |
| GET | `/api/v1/links` | Search, filter, sort and paginate links |
| GET | `/api/v1/links/{id}` | Retrieve individual link |
| PUT | `/api/v1/links/{id}` | Update link details |
| PATCH | `/api/v1/links/{id}/status` | Update active status |
| DELETE | `/api/v1/links/{id}` | Soft delete link |
| GET | `/api/v1/links/{id}/qr-code` | Preview QR code |
| GET | `/api/v1/links/{id}/qr-code/download` | Download QR code as PNG |
| GET | `/api/v1/links/{id}/analytics` | Retrieve individual link analytics |
| GET | `/api/v1/dashboard/statistics` | Retrieve user dashboard statistics |
| GET | `/r/{shortCode}` | Redirect to the original URL |

### Link Management APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/v1/links | Create shortened link |
| GET | /api/v1/links | Search, filter, sort and paginate links |
| GET | /api/v1/links/{id} | Retrieve individual link |
| GET | /api/v1/links/availability?alias= | Check alias availability |
| PUT | /api/v1/links/{id} | Update link details |
| PATCH | /api/v1/links/{id}/status | Update active status |
| DELETE | /api/v1/links/{id} | Soft delete link |

### Link Listing Query Parameters

| Parameter | Default | Supported Values |
|-----------|---------|------------------|
| search | Empty | Title, short code or original URL |
| status | ALL | ALL, ACTIVE, INACTIVE, EXPIRED |
| page | 0 | Zero-based page number |
| size | 10 | 1–100 |
| sort | newest | newest, oldest, title |

### QR Code APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/v1/links/{id}/qr-code | Preview QR code |
| GET | /api/v1/links/{id}/qr-code/download | Download QR code as PNG |

Both QR code endpoints require an authenticated session
and verify link ownership.

### Analytics APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/v1/links/{id}/analytics | Retrieve individual link analytics |
| GET | /api/v1/dashboard/statistics | Retrieve user dashboard statistics |

Both endpoints require an authenticated session.

Individual link analytics are accessible only to the link owner.
Soft-deleted links are excluded from analytics access.

### Public Redirection

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /r/{shortCode} | Redirect to the original URL |

### Example search request

```http
GET /api/v1/links?search=github&status=ACTIVE&page=0&size=10&sort=newest
```

### Example pagination response structure

```json
{
    "content": [],
    "page": 0,
    "size": 10,
    "totalElements": 0,
    "totalPages": 0,
    "first": true,
    "last": true
}
```

### Backend Health

**GET** `/api/v1/health`

Checks whether the Spring Boot backend is running
and available to receive requests.

### Database Health

**GET** `/api/v1/health/database`

Checks whether the backend can successfully connect
to the configured database.

### Create Shortened Link

**POST** `/api/v1/links`

Content-Type: `application/json`

Request:

```json
{
  "originalUrl": "https://github.com/Kaushal-00",
  "customAlias": "my-github",
  "title": "My GitHub"
}
```

The `customAlias`, `title` and `expiresAt` fields are optional.

If `customAlias` is omitted, the application automatically
generates a unique seven-character short code.

A successful request returns HTTP `201 Created`
with the created link details.

### Check Alias Availability

**GET** `/api/v1/links/availability?alias=my-github`

Checks whether the requested custom alias is available
for creating a shortened link.

Example response:

```json
{
  "alias": "my-github",
  "available": false
}
```

An availability value of `true` indicates that the alias
is currently available.

An availability value of `false` indicates that the alias
is already in use.

Alias availability is checked again during link creation
to prevent duplicate short codes.

### Public URL Redirection

**GET** `/r/my-github`

Returns HTTP `302 Found` with the original URL in the
`Location` response header.

Example response header:

```http
HTTP/1.1 302 Found
Location: https://github.com/Kaushal-00
```

The application verifies that the shortened link exists,
is active and has not expired before performing redirection.

If the shortened link does not exist, the application
returns HTTP `404 Not Found`.

If the shortened link is inactive or expired, the application
returns HTTP `410 Gone`.

### HTTP Status Codes

| Status | Description |
|--------|-------------|
| 200 OK | Successful request |
| 201 Created | Shortened link created |
| 302 Found | Successful URL redirection |
| 400 Bad Request | Invalid request or validation failure |
| 404 Not Found | Shortened link does not exist |
| 409 Conflict | Custom alias already exists |
| 410 Gone | Link is inactive or expired |
| 500 Internal Server Error | Unexpected server-side error |

### Business and Validation Error Response

The application uses centralized exception handling to
provide consistent JSON error responses.

Example response:

```json
{
  "timestamp": "2026-12-21T10:30:00Z",
  "status": 404,
  "message": "Link not found: abc123",
  "path": "/r/abc123",
  "errors": []
}
```

## Development Roadmap

- [x] Phase 01 — Project Planning & Foundation
- [x] Phase 02 — Core URL Shortening & Redirection
- [x] Phase 03 — Authentication & User Management
- [x] Phase 04 — Link Management & QR Code Generation
- [x] Phase 05 — Link Analytics & Traffic Tracking
- [x] Phase 06 — Frontend Development & Deployment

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