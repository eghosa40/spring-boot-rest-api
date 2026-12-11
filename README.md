# Spring Boot REST API

A RESTful e-commerce backend built with Spring Boot: products, categories, users and carts on MySQL, with stateless JWT authentication and role-based access control. Built as a learning project to explore Spring Security, Spring Data JPA and REST API design.

---

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot 3.3
- **Security:** Spring Security, JWT (jjwt, HS256), BCrypt password hashing
- **Database:** MySQL (application), H2 in-memory (tests)
- **ORM:** Spring Data JPA / Hibernate
- **Testing:** JUnit 5, Mockito, Spring MockMvc
- **Build:** Maven
- **Containerisation:** Docker

---

## Architecture

```
HTTP request
   │
   ▼
JwtAuthenticationFilter ──► reads "Authorization: Bearer <token>", validates it, sets the user and role
   │
   ▼
SecurityConfig rules ─────► public / authenticated / ADMIN-only, per endpoint
   │
   ▼
Controller  ──► Service interface ──► Service implementation ──► Spring Data JPA repository ──► MySQL
 (HTTP, DTOs,      (contract)          (business rules,            (derived query methods)
  status codes)                         transactions)
```

- **Layered design:** controllers depend on service interfaces, and implementations live in a separate package. Dependencies are passed in through constructors.
- **DTOs:** `ProductDTO` and `ProductMapper` keep the API's JSON shape separate from the JPA entity.
- **Errors:** `@ControllerAdvice` turns a missing product into a structured 404 (`timestamp`, `status`, `message`, `path`).
- **Validation:** Bean Validation (`@Valid`, `@NotBlank`) on product and category input.

---

## Security

- **Login** checks the password against a BCrypt hash and returns a signed JWT (HS256) containing the user's email and role, valid for 10 hours.
- **Every request** passes through `JwtAuthenticationFilter`. A valid token (correct signature, not expired) authenticates the user with their role. A missing or invalid token leaves the request anonymous.
- **Access rules** (`SecurityConfig` plus `@PreAuthorize` on user admin endpoints):
  - Browsing products and categories is public.
  - Creating, updating or deleting products and categories needs the `ADMIN` role.
  - Carts need any logged-in user.
  - User management (`/user`, `/user/{id}`) is `ADMIN` only.
- **Responses:** an unauthenticated request to a protected endpoint gets `401`; an authenticated user without the right role gets `403`.
- **No self-promotion to admin:** registration always creates a `USER`, even if the request asks for `ADMIN`. The first admin is created at startup from the `ADMIN_EMAIL` and `ADMIN_PASSWORD` environment variables.
- **Password hashes are never returned** in API responses.
- **The signing key comes from the `JWT_SECRET` environment variable** and is never stored in the code. Sessions are stateless (no server-side session, no cookies).

---

## Features

- 24 REST endpoints across five related entities: Product, Category, User, Cart, CartItem
- **Transactional cart logic:** checks stock, rejects zero or negative quantities, merges repeat items into one line, calculates totals, and checks that an item belongs to the cart before removing it
- **Case-insensitive** product name search, and filtering by category and price range (all optional)
- **Correct HTTP semantics:** `201 Created` on create, `204 No Content` on delete, `404` for missing products
- **Automatic timestamps:** created/updated times on carts via JPA lifecycle hooks
- **CORS** configured for a local frontend (`http://localhost:5173`)

---

## API Endpoints

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/user/register` | Public | Register (always as `USER`) |
| POST | `/user/login` | Public | Log in and receive a JWT |
| GET | `/user` | ADMIN | List users |
| GET | `/user/{id}` | ADMIN | Get a user |
| DELETE | `/user/{id}` | ADMIN | Delete a user |
| GET | `/products` | Public | List products |
| GET | `/products/{id}` | Public | Get a product |
| GET | `/products/search?query=` | Public | Case-insensitive name search |
| GET | `/products/filter?category=&minPrice=&maxPrice=` | Public | Filter by category and/or price |
| POST | `/products` | ADMIN | Create a product |
| PUT | `/products/{id}` | ADMIN | Update a product |
| DELETE | `/products/{id}` | ADMIN | Delete a product |
| GET | `/categories` | Public | List categories |
| GET | `/categories/{name}` | Public | Get a category by name |
| POST | `/categories` | ADMIN | Create a category |
| POST | `/cart` | Logged in | Create a cart |
| GET | `/cart/{id}` | Logged in | Get a cart |
| PUT | `/cart/{id}` | Logged in | Update cart status |
| DELETE | `/cart/{id}` | Logged in | Delete a cart |
| GET | `/cart/{id}/items` | Logged in | List items in a cart |
| POST | `/cart/{cartId}/item` | Logged in | Add an item (stock-checked) |
| DELETE | `/cart/{cartId}/item/{itemId}` | Logged in | Remove an item |
| GET | `/cart/{id}/total` | Logged in | Calculate the cart total |

A health check is also available at `GET /`.

---

## Project Structure

```
src/main/java/com/example/DynamicPricingAPI/
├── Controller/          # REST controllers
├── Service/             # Service interfaces
│   └── Implementation/  # Service implementations
├── Repository/          # Spring Data JPA repositories
├── model/               # JPA entities and DTOs
├── mapper/              # Entity <-> DTO mapping
├── security/            # JWT utility, authentication filter, security rules
├── config/              # Startup admin account seeder
└── errorHandling/       # Global exception handler and error response model
```

---

## Running Locally

### Prerequisites
- Java 17+
- MySQL running locally

### Setup

1. Copy the environment template and fill in your values:
   ```bash
   cp env.example .env
   ```
   Generate a signing key for `JWT_SECRET` with:
   ```bash
   openssl rand -base64 32
   ```

2. Load the variables and run the application:
   ```bash
   set -a; source .env; set +a
   ./mvnw spring-boot:run
   ```

The API starts on `http://localhost:8080`. If `ADMIN_EMAIL` and `ADMIN_PASSWORD` are set, an admin account is created on first start.

### Example

```bash
# Log in as the admin and keep the token
TOKEN=$(curl -s -X POST localhost:8080/user/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"your_admin_password"}' | jq -r .token)

# Create a product (ADMIN only)
curl -X POST localhost:8080/products \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"name":"Goggles","basePrice":49.99,"stock":10}'
```

### Running Tests

```bash
./mvnw test
```

Tests use an in-memory H2 database and need no MySQL or environment variables. They cover:
- **JWT handling:** valid tokens, wrong signing key, tampering, expiry and garbage input
- **Security rules end to end:** public browsing, `401` without a token, `403` for a normal user on admin routes, admin access, blocked self-promotion to admin, no password hashes in responses
- **Product service:** unit tests with Mockito

---

## Docker

```bash
./mvnw clean package -DskipTests
docker build -t spring-boot-rest-api .
docker run -p 8080:8080 --env-file .env \
  -e DB_URL=jdbc:mysql://host.docker.internal:3306/dynamicAPI \
  spring-boot-rest-api
```

---

## Known Limitations

- Tokens can't be revoked before they expire (no refresh tokens or deny list)
- Carts aren't yet tied to the logged-in user, so any logged-in user can access any cart by ID
- Only product-not-found has a dedicated error response; other errors return generic responses
- No pagination on list endpoints
- `filterProducts` loads all products and filters in memory, so it isn't suitable for large datasets

---

## Planned Improvements

- Tie carts to their owner and check ownership on every cart request
- Refresh tokens and token revocation
- Pagination and sorting on list endpoints
- Database-level filtering instead of in-memory filtering
- OpenAPI/Swagger documentation
