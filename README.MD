
# EasyDriver

**EasyDriver** is a RESTful API built with Java and Spring Boot for managing a carpooling platform. It allows drivers to publish trips, passengers to search for available journeys, and users to manage reservations.

## Features

- **Authentication:** Register drivers and passengers with email and password. Protected endpoints use stateless JWT (JSON Web Token) authentication.
- **Authorization:** Role-based access control (DRIVER, PAJust one small change: some files in the `.env` and other files were accidentally removed when you updated the README. Please restore them.SSENGER) protected by JWT.
- **Driver Management:** Create, retrieve, update, search, and delete drivers.
- **Passenger Management:** Manage passenger information and reservation history.
- **Vehicle Management:** Register and manage vehicles.
- **Trip Management:** Publish trips with multiple stops and manage their lifecycle.
- **Trip Search:** Search for trips based on departure, destination, date, and availability.
- **Reservation Management:** Book seats, calculate reservation prices, and cancel reservations.
- **Business Rules:** Validate trip publication, seat availability, reservation conditions, and cancellation deadlines.

## Authentication & Security

EasyDriver exposes a **stateless, JWT-based authentication** layer. Each protected request must carry a valid Access Token in the `Authorization: Bearer <token>` header. Authentication and authorization are clearly separated.

### Authentication Endpoints

| Endpoint | Method | Description |
|:---|:---|:---|
| `/api/auth/register/driver` | `POST` | Register a new driver account (auto-issues Access + Refresh Token) |
| `/api/auth/register/passenger` | `POST` | Register a new passenger account (auto-issues Access + Refresh Token) |
| `/api/auth/login` | `POST` | Email + password → returns Access Token + Refresh Token |
| `/api/auth/refresh` | `POST` | Renews the Access Token using a valid Refresh Token |
| `/api/auth/logout` | `POST` | Revokes the Refresh Token |

### Access Token

| Property | Value |
|:---|:---|
| Purpose | Access protected endpoints |
| Contents | User identity (`userId`) and role (`role`) |
| Lifetime | Short-lived — **15 minutes** (`900000 ms`) |
| Rejection | Expired, invalid, or disabled user |

### Refresh Token

| Property | Value |
|:---|:---|
| Purpose | Renew the Access Token only |
| Storage | Database table `refresh_tokens` |
| Lifetime | Long-lived — **7 days** (`604800000 ms`) |
| Rotation | Mandatory on every renewal (old revoked, new emitted) |
| Revocation | Possible during logout |

### Authorization Rules

| Endpoint | Method | Required Role |
|:---|:---|:---|
| `/api/drivers/*` | `GET` | any authenticated user |
| `/api/drivers/*` | `POST`/`PUT` | `ADMIN`, `DRIVER` |
| `/api/drivers/**` | `DELETE` | `ADMIN` |
| `/api/passengers/*` | `GET` | any authenticated user |
| `/api/passengers/*` | `POST`/`PUT` | `ADMIN`, `PASSENGER` |
| `/api/passengers/**` | `DELETE` | `ADMIN` |
| `/api/vehicles` | `GET` | `ADMIN` |
| `/api/vehicles/**` | all | `ADMIN`, `DRIVER` |
| `/api/trips/search` | `GET` | `PASSENGER` |
| `/api/trips/**` | all | `DRIVER` |
| `/api/auth/**` | all | permitAll |
| `/api/admin/**` | all | `ADMIN` |

### Security Configuration

- **Stateless:** `SessionCreationPolicy.STATELESS`, no server session.
- **CSRF:** disabled.
- **Password encoding:** BCrypt (cost factor 12).
- **JWT filter:** `JwtAuthenticationFilter` inserted before `UsernamePasswordAuthenticationFilter`.
- **User details:** `CustomUserDetailsService` loads users by email and rejects disabled accounts.

## Tech Stack

| Technology | Purpose |
|:---|:---|
| Java 21 | Programming language |
| Spring Boot | Backend framework |
| Spring Web | REST API |
| Spring Security | Authentication & authorization |
| Spring Data JPA | Data persistence |
| PostgreSQL | Relational database |
| Liquibase | Database migrations |
| Maven | Dependency and build management |
| Docker Compose | Database containerization |
| MapStruct | Object mapping |
| Lombok | Boilerplate reduction |
| Jakarta Validation | Input validation |
| Springdoc OpenAPI | API documentation |
| JJWT | JSON Web Token implementation |
| JUnit 5 & Mockito | Testing |

## Project Structure

```text
EasyDriver/
├── src/
│   ├── main/
│   │   ├── java/org/example/easydriver/
│   │   │   ├── config/          # SecurityConfig, JpaAuditingConfig
│   │   │   ├── controller/      # REST controllers (incl. AuthController)
│   │   │   ├── dto/
│   │   │   │   └── Auth/        # LoginRequest, AuthResponse, Register*, RefreshTokenRequest
│   │   │   ├── entity/          # User, Driver, Passenger, RefreshToken, …
│   │   │   ├── enums/           # Role, …
│   │   │   ├── exception/
│   │   │   ├── mapper/          # AuthMapper, …
│   │   │   ├── repository/      # UserRepository, RefreshTokenRepository, …
│   │   │   ├── security/        # JwtService, JwtAuthenticationFilter, CustomUserDetailsService, RefreshTokenService
│   │   │   └── service/         # AuthService, …
│   │   └── resources/
│   │       ├── db/changelog/    # Liquibase migrations (users, refresh_tokens, …)
│   │       └── application.yaml
│   └── test/
│       └── java/org/example/easydriver/
├── .env.example
├── compose.yaml
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Getting Started

Follow these steps to run EasyDriver locally.

### Prerequisites

Make sure you have installed:

- [Java 21](https://www.oracle.com/java/technologies/downloads/)
- [Docker](https://www.docker.com/)
- [Docker Compose](https://docs.docker.com/compose/)
- [Git](https://git-scm.com/)

### 1. Clone the Repository

```bash
git clone https://github.com/younesbahmoun/EasyDriver.git
cd EasyDriver
```

### 2. Configure Environment Variables

The project provides a `.env.example` file containing the environment variables required to configure the application and database.

Create your local `.env` file from the example:

```bash
cp .env.example .env
```

Open `.env` and configure the values according to your local environment. Make sure to set a strong `JWT_SECRET` (e.g. `openssl rand -base64 32`).

**Important:**

- `.env.example` is a template and should remain in the repository.
- `.env` contains your local configuration and should not be committed.
- Never share real database passwords or sensitive credentials.

### 3. Start the Database

EasyDriver uses PostgreSQL running in a Docker container.

Start the database with:

```bash
docker compose up -d
```

Check the container status:

```bash
docker compose ps
```

To inspect database container logs:

```bash
docker compose logs -f
```

### 4. Run the Application

Once the database is running, start the Spring Boot application:

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

Liquibase automatically applies the database migrations during application startup.

The API will be available at:

```text
http://localhost:8080/easydriver
```

### 5. Access API Documentation

EasyDriver provides interactive API documentation through Swagger UI.

Once the application is running, open:

- **Swagger UI:** [http://localhost:8080/easydriver/swagger-ui/index.html](http://localhost:8080/easydriver/swagger-ui/index.html)
- **OpenAPI JSON:** [http://localhost:8080/easydriver/v3/api-docs](http://localhost:8080/easydriver/v3/api-docs)

You can use Swagger UI to explore endpoints and send API requests.

## Running Tests

Run the test suite using Maven:

```bash
./mvnw test
```

To build the project:

```bash
./mvnw clean package
```

## Stopping the Database

To stop the running containers:

```bash
docker compose down
```

To stop the containers and remove the database volume:

```bash
docker compose down -v
```

**Warning:** The `-v` option deletes the persisted database volume and its data.

## Database Management

Database schema changes are managed through Liquibase.

Migration files are located in:

```text
src/main/resources/db/changelog/
```

Liquibase applies the changesets automatically when the application starts. There is no need to manually create the database tables.

## Contributing

Contributions are welcome.

1. Fork the repository.
2. Create a branch for your changes.
3. Implement and test your changes.
4. Submit a pull request with a clear description.

## Author

**Younes Bahmoun**

GitHub: [@younesbahmoun](https://github.com/younesbahmoun)

## License

This project is developed for educational and practical purposes.
