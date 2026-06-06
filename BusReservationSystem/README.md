# ReadyToRide — Bus Reservation System

A full-stack bus reservation system built with Spring Boot (backend) and HTML/CSS/JavaScript (frontend), connected to MySQL.

---

## Project Structure

```
BusReservationSystem/
├── backend/                        ← Spring Boot application
│   ├── pom.xml
│   └── src/main/java/com/readytoride/
│       ├── ReadyToRideApplication.java
│       ├── config/CorsConfig.java
│       ├── controller/             ← REST API controllers
│       ├── service/                ← Business logic
│       ├── repository/             ← JPA repositories
│       ├── model/                  ← JPA entities & DTOs
│       └── exception/              ← Custom exceptions & global handler
│   └── src/main/resources/
│       └── application.properties
│
├── frontend/                       ← Static HTML/CSS/JS
│   ├── index.html                  ← Home page with search
│   ├── login.html                  ← Login page
│   ├── register.html               ← Registration page
│   ├── search.html                 ← Bus search results
│   ├── seat-selection.html         ← Seat selection
│   ├── confirmation.html           ← Booking confirmation
│   ├── ticket-status.html          ← View & cancel tickets
│   ├── css/
│   │   ├── global.css
│   │   ├── auth.css
│   │   ├── home.css
│   │   ├── search.css
│   │   ├── seat-selection.css
│   │   ├── confirmation.css
│   │   └── ticket-status.css
│   └── js/
│       └── api.js                  ← Centralised API + session helpers
│
└── database/
    └── schema.sql                  ← MySQL schema + sample data
```

---

## Required Tools

| Tool | Version | Download |
|------|---------|----------|
| Java JDK | 17+ | https://adoptium.net |
| Maven | 3.8+ | https://maven.apache.org |
| MySQL | 8.0+ | https://dev.mysql.com/downloads |
| VS Code / Live Server | any | https://code.visualstudio.com |
| (Optional) IntelliJ IDEA | any | https://www.jetbrains.com/idea |

---

## Step-by-Step Setup

### 1. Database Setup

Open MySQL Workbench or MySQL CLI and run:

```sql
source /path/to/BusReservationSystem/database/schema.sql
```

Or paste the contents of `database/schema.sql` directly.

This creates the `bus_reservation_db` database with all tables and sample data.

### 2. Configure Database Credentials

Edit `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bus_reservation_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD   ← change this
```

### 3. Run the Backend

```bash
cd BusReservationSystem/backend
mvn spring-boot:run
```

The API will start at: **http://localhost:8080**

Swagger UI (API docs): **http://localhost:8080/swagger-ui/index.html**

### 4. Run the Frontend

Option A — VS Code Live Server (recommended):
1. Open the `frontend/` folder in VS Code
2. Right-click `index.html` → "Open with Live Server"
3. App opens at `http://127.0.0.1:5500`

Option B — Any static file server:
```bash
cd BusReservationSystem/frontend
npx serve .
```

---

## API Endpoints

### Auth
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/auth/user/login` | User login |
| POST | `/api/auth/user/logout?token=` | User logout |
| POST | `/api/auth/admin/login` | Admin login |
| POST | `/api/auth/admin/logout?token=` | Admin logout |

### Users
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/users/register` | Register new user |
| GET | `/api/users/{id}?token=` | Get user by ID |
| GET | `/api/users?token=` | Get all users (admin) |
| PUT | `/api/users?token=` | Update user |
| DELETE | `/api/users/{id}?token=` | Delete user |

### Buses
| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/buses/search?from=&to=&token=` | Search buses by route |
| GET | `/api/buses?token=` | Get all buses |
| POST | `/api/buses?token=` | Add bus (admin) |
| PUT | `/api/buses?token=` | Update bus (admin) |
| DELETE | `/api/buses/{id}?token=` | Delete bus (admin) |

### Reservations
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/reservations/book/{busId}?token=` | Book a ticket |
| PUT | `/api/reservations/cancel/{id}?token=` | Cancel ticket |
| GET | `/api/reservations/{id}?token=` | Get reservation |
| GET | `/api/reservations?token=` | All reservations (admin) |

---

## Default Credentials

**Admin:**
- Email: `admin@readytoride.com`
- Password: `Admin@123`

**Test User (from sample data):**
- Email: `john@example.com`
- Password: `pass123`

---

## Fixes Applied from Original Project

1. **CUSession role bug** — Original stored user's full name in `name` field and used it for role checks. Fixed by adding a separate `role` field (`"user"` / `"admin"`).
2. **Admin as plain class** — Original `Admin.java` had hardcoded fields with no `@Entity`. Moved to `AuthService` with proper constants.
3. **FeedbackException handler commented out** — Uncommented and fixed in `GlobalExceptionHandler`.
4. **`BusRepository` missing route search** — Added `findByRouteFromIgnoreCaseAndRouteToIgnoreCase`.
5. **`RouteRepository` returned nullable** — Changed to `Optional<Route>`.
6. **`User.reservation` cascade missing** — Added `CascadeType.ALL`.
7. **Hardcoded `127.0.0.1:5500` URLs** — Centralised in `api.js` with `API_BASE` constant.
8. **Broken image paths** — Removed dependency on external images.
9. **No CORS config class** — Added `CorsConfig.java`.
10. **`application.yml` hardcoded password** — Moved to `application.properties` with placeholder.
11. **Missing seat selection page** — Built from scratch.
12. **Missing booking confirmation page** — Built from scratch with printable ticket.
13. **`Reservation` changed from `@OneToOne` to `@ManyToOne` on Bus** — Allows multiple reservations per bus.
14. **Session token generation** — Replaced `net.bytebuddy.utility.RandomString` with standard `UUID`.
