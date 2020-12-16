# Library Management System

> **Migration Notice**: This repository is a migration and modernization of my legacy library management codebase, rebuilt using Spring Boot 2.3 with enterprise-grade features.

A comprehensive Library Management System built with Java 11 and Spring Boot 2.3, featuring JWT authentication, borrowing management, fine tracking, and administrative dashboards.

## Features

### Core Features
- 📚 **Book Management** - CRUD operations for books, authors, categories, publishers
- 👤 **User Management** - Registration, authentication, role-based access control
- 🔐 **JWT Authentication** - Stateless token-based security with refresh tokens
- 📖 **Borrowing System** - Borrow, return, and renew books with automatic tracking
- 📋 **Reservations** - Queue-based reservation system with notifications
- 💰 **Fine Management** - Automatic calculation, payments, and waivers

### Advanced Features
- 📊 **Admin Dashboard** - Statistics, reports, and system monitoring
- 📝 **Audit Logging** - Track all system activities
- 📧 **Email Notifications** - Due reminders, overdue notices, reservation alerts
- 🔍 **Advanced Search** - Full-text search with caching
- 📁 **File Storage** - Book covers, user avatars, document uploads
- 📤 **Data Export** - Export to CSV/Excel formats
- ⏰ **Batch Processing** - Scheduled jobs for overdue detection
- 🌐 **External API** - Open Library integration for book metadata

## Tech Stack

- **Java 11** / **Spring Boot 2.3.4**
- **Spring Security** with JWT (JJWT)
- **Spring Data JPA** / Hibernate
- **H2** (dev) / **MySQL** (prod)
- **MapStruct** for DTO mapping
- **Swagger/OpenAPI** for API documentation
- **Lombok** for boilerplate reduction

## Getting Started

### Prerequisites

- JDK 11+
- Maven 3.6+
- MySQL 8.0+ (for production)

### Quick Start (Development)

```bash
# Clone the repository
git clone <repository-url>
cd library-management-system

# Run with Maven (uses H2 in-memory database)
./mvnw spring-boot:run

# Or build and run
./mvnw clean package
java -jar target/library-management-system-1.0.0-SNAPSHOT.jar
```

The application starts at **http://localhost:8080**

### Configuration

Key configuration in `application.properties`:

```properties
# Server
server.port=8080

# Database (H2 for dev, MySQL for prod)
spring.datasource.url=jdbc:h2:mem:librarydb
spring.jpa.hibernate.ddl-auto=update

# JWT Security
jwt.secret=your-secret-key
jwt.expiration=3600000

# File Storage
library.storage.base-path=./uploads
```

### Running with MySQL (Production)

```bash
# Set MySQL configuration
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/library
export SPRING_DATASOURCE_USERNAME=root
export SPRING_DATASOURCE_PASSWORD=password

# Run with production profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

## API Documentation

Swagger UI available at: **http://localhost:8080/swagger-ui.html**

### Key Endpoints

| Endpoint | Description |
|----------|-------------|
| `POST /api/v1/auth/register` | User registration |
| `POST /api/v1/auth/login` | User login |
| `GET /api/v1/books` | List books |
| `POST /api/v1/loans` | Borrow a book |
| `POST /api/v1/loans/{id}/return` | Return a book |
| `GET /api/v1/admin/dashboard` | Admin dashboard |

### Default Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| Librarian | librarian | lib123 |
| Member | member | member123 |

## Project Structure

```
src/main/java/com/library/
├── config/          # Configuration classes
├── controller/      # REST controllers
├── dto/             # Data transfer objects
├── entity/          # JPA entities
├── event/           # Domain events
├── exception/       # Custom exceptions
├── mapper/          # MapStruct mappers
├── repository/      # JPA repositories
├── security/        # JWT and Spring Security
├── service/         # Business logic
└── util/            # Utilities
```

## Development

### Running Tests

```bash
./mvnw test
```

### Building for Production

```bash
./mvnw clean package -DskipTests
```

## License

This project is licensed under the MIT License.

---

*Migrated and modernized from legacy codebase - December 2020*
<!-- Updated: December 2020 -->
<!-- Migration from legacy repo -->
<!-- Migration from legacy repo -->

## New Features (Late 2020)
- Book Recommendation Engine
- Analytics & Reporting Dashboard
- System Health Monitoring
- User Ratings & Reviews
