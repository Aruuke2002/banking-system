Data Flow

Employee created/updated via REST API → Saved to PostgreSQL
Message sent to RabbitMQ for Banking System processing


**Banking System** (`banking-system/README.md`):
```markdown
# Banking System

Bank account management service that processes employee data from RabbitMQ.

## 🚀 Features
- Listens to RabbitMQ for employee data from Employee System
- Validates employee information
- Creates bank accounts for validated employees
- Stores accounts in PostgreSQL database

## 🛠 Tech Stack
- Java 17, Spring Boot 3
- PostgreSQL, Hibernate/JPA
- RabbitMQ (message consumer)
- Maven

## 📋 API Endpoints
- `GET /api/accounts` - List all bank accounts
- `GET /api/accounts/count` - Get account count

## 🏃‍♂️ Quick Start
```bash
# Start dependencies
docker-compose up -d

# Run application
mvn spring-boot:run