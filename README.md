# 📚 Book Log API

A RESTful backend API for the Book Log web app — a personal reading tracker. Built with Java and Spring Boot, secured with JWT authentication, and connected to a PostgreSQL database hosted on Neon. Deployed live on Railway.

**Live API:** https://booklog-api-production.up.railway.app
**Frontend:** https://github.com/Lunaris47/Lunaris.github.io

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3.5 |
| ORM | Spring Data JPA + Hibernate |
| Security | Spring Security + JWT (jjwt 0.12) |
| Database | PostgreSQL (hosted on Neon) |
| Deployment | Railway |
| Build Tool | Maven |

---

## Features

- JWT-based user registration and login
- Full CRUD for books (add, edit, delete, view)
- Reading status tracking (`to-read`, `reading`, `completed`)
- Star ratings (1–5) for books in progress or completed
- Search books by title keyword
- Filter books by reading status
- Reading stats endpoint (counts by status)
- Cover URL storage (sourced from Google Books API on the frontend)
- User-scoped data — users can only access their own books
- CORS configured for the live GitHub Pages frontend

---

## API Endpoints

### Auth
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/register` | Register a new user | No |
| POST | `/api/auth/login` | Login and receive a JWT token | No |

### Books
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/books` | Get all your books | Yes |
| GET | `/api/books?status=reading` | Filter books by status | Yes |
| GET | `/api/books/search?query=dune` | Search books by title | Yes |
| GET | `/api/books/stats` | Get reading stats | Yes |
| POST | `/api/books` | Add a new book | Yes |
| PUT | `/api/books/{id}` | Update a book | Yes |
| DELETE | `/api/books/{id}` | Delete a book | Yes |

---

## Running Locally

### Prerequisites
- Java 21+
- Maven 3.9+
- PostgreSQL database (Neon free tier works great)

### Setup

1. Clone the repo:
```bash
git clone https://github.com/Lunaris47/booklog-api.git
cd booklog-api
```

2. Add environment variables to your IntelliJ run configuration under **Modify Options → Environment Variables**:
```
DB_URL=jdbc:postgresql://your-neon-host/dbname?sslmode=require
DB_USERNAME=your_username
DB_PASSWORD=your_password
JWT_SECRET=your_256bit_hex_secret
```

3. Run the app:
```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

---

## Project Structure

```
src/main/java/com/jesse/booklog/
├── controller/        # REST endpoints (AuthController, BookController)
├── entity/            # JPA entities (User, Book)
├── repository/        # Spring Data JPA repositories
├── security/          # JWT filter, SecurityConfig, UserDetailsService
└── service/           # Business logic (AuthService, BookService)
```

---

## Related

- **Frontend:** [Book Log Web App](https://lunaris47.github.io/Lunaris.github.io/) — vanilla JS frontend with Google Books API autocomplete

---

## Author

Jesse Sciamanna — [GitHub](https://github.com/Lunaris47) | [LinkedIn](https://www.linkedin.com/in/JesseSciam)
