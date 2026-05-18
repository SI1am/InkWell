# InkWell Backend Microservices 🚀

The backend of the InkWell platform is built using a modern **Spring Boot Microservices Architecture**. It handles robust user authentication, post content generation/seeding, recursive threaded comments, and dynamic traffic routing.

## 🏗 Architecture Overview

The system is broken down into domain-specific microservices that communicate securely and independently:

- **API Gateway (Port `8080`)**: Built with Spring Cloud Gateway. Serves as the single entry point for the frontend, performing dynamic routing and stripping API prefixes.
- **Eureka Server (Port `8761`)**: The service registry. All microservices automatically register here upon startup, allowing the API Gateway to route traffic dynamically without hardcoded IPs.
- **Auth Service (Port `8081`)**: Handles user registration, BCrypt password hashing, profile management, and issues JSON Web Tokens (JWT) for authentication. Database: `inkwell_auth_db`
- **Post Service (Port `8082`)**: Manages the article feed, slug generation, HTML sanitization, and view/clap metrics. It also features a `DevToDataSeeder` that automatically fetches trending articles from the Dev.to public API on initial startup. Database: `inkwell_post_db`
- **Comment Service (Port `8083`)**: Handles infinite recursive comment threads and soft deletion. It builds nested hierarchical JSON trees of comments. Database: `inkwell_comment_db`

## 🛠 Prerequisites

- **Java 17+**
- **Maven 3.8+**
- **Docker & Docker Compose** (for running MySQL, Redis, RabbitMQ)
- **MySQL 8.0** (Exposed on port `13306` locally via Docker)

## 🚀 Getting Started

1. **Start the Infrastructure**
   Ensure your Docker daemon is running, then spin up the databases and message brokers:
   ```powershell
   docker-compose up -d
   ```

2. **Start the Microservices**
   You can start all microservices at once using the provided PowerShell script in this directory:
   ```powershell
   ./start_all.ps1
   ```
   *Note: This script boots the Eureka Server first, waits for it to initialize, then boots the API Gateway and the remaining microservices in the background.*

3. **Stop the Microservices**
   To gracefully shut down all running Spring Boot processes:
   ```powershell
   ./stop_all.ps1
   ```

## 🔐 Security & Data Seeding
- **JWT Authorization**: Protects sensitive endpoints (creating posts, joining communities).
- **Auto DDL**: On startup, Hibernate automatically creates the necessary schema tables. If `inkwell_post_db` is empty, the `DevToDataSeeder` will automatically connect to `https://dev.to/api/articles` and seed the database with real-world articles.

## 🌐 Endpoints via Gateway
- `POST http://localhost:8080/api/auth/register`
- `POST http://localhost:8080/api/auth/login`
- `GET  http://localhost:8080/api/posts/feed/published`
- `GET  http://localhost:8080/api/comments/post/{postId}`
