# Spring Boot REST API

A RESTful backend API built with Spring Boot, demonstrating layered architecture, JWT-based authentication, and role-based access control. Built as a learning project to explore Spring Security, JPA/Hibernate, and RESTful API design.

---

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot 3.3
- **Security:** Spring Security, JWT (jjwt), BCrypt password hashing
- **Database:** MySQL (production), H2 (testing)
- **ORM:** Spring Data JPA / Hibernate
- **Testing:** JUnit 5, Mockito
- **Build:** Maven
- **Containerisation:** Docker, Kubernetes

---

## Features

- Full CRUD across five entities: Products, Categories, Users, Carts, and Cart Items
- JWT token generation and role-based access control (`ADMIN` / `USER`)
- BCrypt password hashing on registration
- Service/Repository pattern with DTO layer to decouple API contracts from persistence
- `@ControllerAdvice` global exception handling with structured error responses
- Input validation using `jakarta.validation`
- Predictive product search and category/price filtering endpoints
- Cart total calculation with stock validation
- CORS configuration for frontend integration
- Docker and Kubernetes deployment manifests

---

## API Endpoints

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/user/register` | Public | Register a new user |
| POST | `/user/login` | Public | Login and receive JWT |
| GET | `/user` | ADMIN only | List all users |
| DELETE | `/user/{id}` | ADMIN only | Delete a user |
| GET | `/products` | Authenticated | List all products |
| GET | `/products/{id}` | Authenticated | Get product by ID |
| POST | `/products` | Authenticated | Create a product |
| PUT | `/products/{id}` | Authenticated | Update a product |
| DELETE | `/products/{id}` | Authenticated | Delete a product |
| GET | `/products/search?query=` | Authenticated | Search by name |
| GET | `/products/filter` | Authenticated | Filter by category/price |
| GET | `/categories` | Authenticated | List all categories |
| POST | `/categories` | Authenticated | Create a category |
| POST | `/cart` | Authenticated | Create a cart |
| GET | `/cart/{id}` | Authenticated | Get cart by ID |
| POST | `/cart/{cartId}/item` | Authenticated | Add item to cart |
| GET | `/cart/{id}/total` | Authenticated | Calculate cart total |
| DELETE | `/cart/{cartId}/item/{itemId}` | Authenticated | Remove item from cart |

---

## Project Structure

```
src/main/java/com/example/DynamicPricingAPI/
├── Controller/          # REST controllers
├── Service/             # Service interfaces and implementations
├── Repository/          # Spring Data JPA repositories
├── model/               # JPA entities and DTOs
├── mapper/              # Entity <-> DTO mapping
├── security/            # JWT utility, filter, and Spring Security config
├── errorHandling/       # Global exception handler and error response model
└── k8s/                 # Kubernetes deployment and service manifests
```

---

## Running Locally

### Prerequisites
- Java 17+
- MySQL running locally
- Maven

### Setup

1. Copy the environment template:
   ```bash
   cp env.example .env
   ```

2. Fill in your values in `.env`:
   ```
   DB_URL=jdbc:mysql://localhost:3306/dynamicAPI?serverTimezone=UTC
   DB_USERNAME=your_username
   DB_PASSWORD=your_password
   ADMIN_PASSWORD=your_admin_password
   ```

3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

The API will start on `http://localhost:8080`.

### Running Tests
```bash
./mvnw test
```

Tests use an H2 in-memory database and do not require MySQL.

## Interactive API Demo

Run the self-contained demo profile (it uses a local H2 database, not MySQL):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Open [Swagger UI](http://localhost:8080/swagger-ui/index.html). The OpenAPI document is available at [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

Demo USER credentials:

```text
Email: demo@eghosa.dev
Password: Demo123!
```

1. Open Swagger UI and try the public `GET /products` catalogue endpoint.
2. Call `POST /user/login` with the demo credentials and copy the `token` from the response.
3. Click **Authorize** and paste the token (Swagger supplies `Bearer ` automatically).
4. Create a cart with `POST /cart` (no request body); it is linked to the authenticated user.

The demo account has only the `USER` role; `GET /user` remains ADMIN-only.

---

## Docker

Build and run with Docker:

```bash
# Build the JAR
./mvnw clean package -DskipTests

# Build the image
docker build -t spring-boot-rest-api .

# Run the container
docker run -p 8080:8080 \
  -e DB_URL=jdbc:mysql://host.docker.internal:3306/dynamicAPI \
  -e DB_USERNAME=root \
  -e DB_PASSWORD=password \
  spring-boot-rest-api
```

---

## Known Limitations

- JWT token validation is minimal; token expiry is checked but revocation is not implemented
- No pagination on list endpoints
- `filterProducts` fetches all records before filtering in memory; not suitable for large datasets

---

## Planned Improvements

- Add pagination and sorting to product/category endpoints
- Implement proper JWT validation and token revocation
- Expand test coverage with integration tests
- Add Swagger/OpenAPI documentation
