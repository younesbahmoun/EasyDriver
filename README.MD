
# EasyDriver

**EasyDriver** is a RESTful API built with Java and Spring Boot for managing a carpooling platform. It allows drivers to publish trips, passengers to search for available journeys, and users to manage reservations.

## Features

- **Authentication:** Register drivers and passengers with email and password. Protected endpoints use HTTP Basic Authentication.
- **Authorization:** Role-based access control (DRIVER, PASSENGER) protected by stateless Basic Auth.
- **Driver Management:** Create, retrieve, update, search, and delete drivers.
- **Passenger Management:** Manage passenger information and reservation history.
- **Vehicle Management:** Register and manage vehicles.
- **Trip Management:** Publish trips with multiple stops and manage their lifecycle.
- **Trip Search:** Search for trips based on departure, destination, date, and availability.
- **Reservation Management:** Book seats, calculate reservation prices, and cancel reservations.
- **Business Rules:** Validate trip publication, seat availability, reservation conditions, and cancellation deadlines.

## Authentication & Security

EasyDriver uses **stateless HTTP Basic Authentication**. Each protected request must include the `Authorization: Basic <base64credentials>` header, where `<base64credentials>` is the Base64-encoded `email:password`.

### Authentication Endpoints

| Endpoint | Method | Description |
|:---|:---|:---|
| `/api/auth/register/driver` | `POST` | Register a new driver account |
| `/api/auth/register/passenger` | `POST` | Register a new passenger account |

### Security Configuration

- **Authentication mechanism:** HTTP Basic Authentication (`.httpBasic()`)
- **Stateless:** `SessionCreationPolicy.STATELESS`, no server session
- **CSRF:** disabled
- **Password encoding:** BCrypt (cost factor 12)
- **User details:** `CustomUserDetailsService` loads users by email and grants authorities based on the user role
- **Passwords:** stored encoded with BCrypt in the `users` table

### Authorization Rules

| Endpoint | Method | Required Role |
|:---|:---|:---|
| `/api/drivers/*` | `GET` | any authenticated user |
| `/api/drivers/*` | `PUT` | `DRIVER` |
| `/api/drivers/**` | all | `ADMIN` |
| `/api/passengers/search` | `GET` | any authenticated user |
| `/api/passengers/*` | `GET`/`PUT`/`DELETE` | `PASSENGER` |
| `/api/passengers/**` | all | `ADMIN` |
| `/api/vehicles` | `GET` | `ADMIN` |
| `/api/vehicles/**` | all | `DRIVER` |
| `/api/trips/search` | `GET` | `PASSENGER` |
| `/api/trips/**` | all | `DRIVER` |
| `/api/auth/**` | all | permitAll |
| `/api/admin/**` | all | `ADMIN` |

> The `Role` enum defines `DRIVER` and `PASSENGER`. The `ADMIN` role is referenced in the security rules but is not currently present in the `Role` enum.

## Tech Stack

| Technology | Purpose |
|:---|:---|
| Java 21 | Programming language |
| Spring Boot | Backend framework |
| Spring Web | REST API |
| Spring Security | Authentication & authorization (HTTP Basic) |
| Spring Data JPA | Data persistence |
| PostgreSQL | Relational database |
| Liquibase | Database migrations |
| Maven | Dependency and build management |
| Docker Compose | Database containerization |
| MapStruct | Object mapping |
| Lombok | Boilerplate reduction |
| Jakarta Validation | Input validation |
| Springdoc OpenAPI | API documentation |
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
│   │   │   │   └── Auth/        # RegisterDriverRequest, RegisterPassengerRequest, RegistrationResponse
│   │   │   ├── entity/          # User, Driver, Passenger, …
│   │   │   ├── enums/           # Role, …
│   │   │   ├── exception/
│   │   │   ├── mapper/          # AuthMapper, …
│   │   │   ├── repository/      # UserRepository, …
│   │   │   ├── security/        # CustomUserDetailsService
│   │   │   └── service/         # AuthService, …
│   │   └── resources/
│   │       ├── db/changelog/    # Liquibase migrations (users, …)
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

Open `.env` and configure the values according to your local environment.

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
