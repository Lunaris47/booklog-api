# 📚 Book Log API

A RESTful backend API for the Book Log web app — a personal reading tracker. Built with Java, Spring Boot, and PostgreSQL, deployed on Railway.

**Live API:** https://booklog-api-production.up.railway.app

---

## Tech Stack

- **Java 21** + **Spring Boot 3.5**
- **Spring Data JPA** + **Hibernate** — ORM for database operations
- **Spring Security** + **JWT** — stateless authentication
- **PostgreSQL** (hosted on Neon) — cloud database
- **Lombok** — reduces boilerplate code
- **Railway** — cloud deployment

---

## Features

- JWT-based user registration and login
- Full CRUD for books (add, edit, delete, view)
- Reading status tracking (`to-read`, `reading`, `completed`)
- Star ratings (1–5) for reading and completed books
- Search books by title
- Filter books by status
- Reading stats (counts by status)
- Cover URL storage (sourced from Open Library)
- User-scoped data (users can only access their own books)

---

## API Endpoints

### Auth
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/register` | Register a new user | No |
| POST | `/api/auth/login` | Login and get JWT token | No |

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

2. Create a `.env` file in the root with your credentials:
   DB_URL=jdbc:postgresql://your-neon-host/dbname?sslmode=require
   DB_USERNAME=your_username
   DB_PASSWORD=your_password
   JWT_SECRET=your_256bit_hex_secret

3. Add the environment variables to your IntelliJ run configuration under **Modify Options → Environment Variables**.

4. Run the app:
```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

---

## Example Requests

**Register:**
```bash
curl -X POST https://booklog-api-production.up.railway.app/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"jesse","email":"jesse@email.com","password":"password123"}'
```

**Login:**
```bash
curl -X POST https://booklog-api-production.up.railway.app/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"jesse","password":"password123"}'
```

**Add a book (requires JWT token from login):**
```bash
curl -X POST https://booklog-api-production.up.railway.app/api/books \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"title":"Dune","author":"Frank Herbert","genre":"Sci-Fi","status":"reading","rating":"0"}'
```

---

## Related

- **Frontend:** [Book Log Web App](https://lunaris47.github.io) — HTML/CSS/JS frontend (currently uses localStorage, API integration in progress)

---

## Author

Jesse Sciamanna — [GitHub](https://github.com/Lunaris47)