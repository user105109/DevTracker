# DevTracker

**DevTracker** is a streamlined, full-stack personal technical competency tracker built with **Spring Boot**, **Angular**, and **PostgreSQL**.

Designed to avoid the bloat of heavy course-management systems or complex analytics dashboards, DevTracker focuses on one core workflow: organizing your technical skills into what you **already know** and what you **want to learn**.

---

## ✨ Key Features

* **Two Independent Competency Collections:**
    * **My Competencies:** Track technologies you have studied or are actively using, complete with proficiency levels (`Beginner`, `Intermediate`, `Advanced`), industry demand, and counters for certifications, projects, and courses.
    * **Want to Learn:** Maintain a backlog of future technologies with difficulty ratings (`Easy`, `Moderate`, `Hard`), demand priority, and estimated learning times.
* **Transactional Collection Transfers:** Seamlessly promote a skill from *Want to Learn* to *My Competencies* ("Start Learning") or move it back with full database transaction safety and duplicate prevention.
* **Custom Category Management:** Group competencies into user-defined categories (e.g., *Backend Development*, *DevOps & Cloud*) with built-in protection against deleting categories still in use.
* **Card-Based UI & Sorting:** Clean, reusable competency cards with category tab navigation and sorting by name, demand, proficiency, or difficulty.
* **Stateless JWT Authentication:** Secure user registration and login using BCrypt password hashing and JWT-based route/endpoint protection with strict per-user data isolation.

---

## 🛠️ Tech Stack

* **Backend:** Java, Spring Boot, Spring Security (JWT), Spring Data JPA, Flyway
* **Frontend:** TypeScript, Angular (Standalone Components, Angular Material, Tailwind CSS)
* **Database:** PostgreSQL
* **Infrastructure:** Docker & Docker Compose

---

## 📁 Project Structure

```text
devtracker/
├── backend/         # Spring Boot REST API & Flyway migrations
├── frontend/        # Angular SPA
├── compose.yaml     # Multi-container Docker setup
└── .env.example     # Environment variable template
```

---

## 🗄️ Database Architecture

DevTracker uses a clean, 4-table relational schema managed via Flyway migrations:

* `users` — User accounts and credentials
* `categories` — User-scoped skill categories (unique per user)
* `learning_competencies` — Active/learned skills with proficiency and milestone counters
* `wanted_competencies` — Planned skills with difficulty and time estimates

*(Case-insensitive unique indexing prevents duplicate skill names within the same collection while allowing the same skill to exist across collections during transitions.)*

---

## 🔌 REST API Overview

* **Auth (`/api/auth`):**
    * `POST /register` — Create a new account
    * `POST /login` — Authenticate and receive a JWT
    * `GET /me` — Get current authenticated user info
* **Categories (`/api/categories`):**
    * `GET /`, `POST /`, `PUT /{id}`, `DELETE /{id}` — Manage user categories
* **My Competencies (`/api/my-competencies`):**
    * `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}` — CRUD for learned/active competencies
* **Want to Learn (`/api/want-to-learn`):**
    * `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}` — CRUD for planned competencies
* **Collection Transfers:**
    * `POST /api/want-to-learn/{id}/start-learning` — Move planned skill to *My Competencies*
    * `POST /api/my-competencies/{id}/move-to-want-to-learn` — Move active skill back to *Want to Learn*

---

## 🚀 Getting Started

### Option 1: Run with Docker Compose (Recommended)

#### Prerequisites
* Docker & Docker Compose

#### 1. Configure Environment Variables
Copy the example environment file at the project root and fill in your credentials:
```bash
cp .env.example .env
```

#### 2. Start the Application
Build and start the PostgreSQL database, Spring Boot backend, and Angular frontend:
```bash
docker compose up --build -d
```
* **Frontend:** `http://localhost:4200`
* **Backend API:** `http://localhost:8080`

To stop the containers:
```bash
docker compose down
```

---

### Option 2: Run Locally (Without Docker)

#### Prerequisites
* Java 17+ & Maven
* Node.js & Angular CLI
* PostgreSQL

#### 1. Start PostgreSQL
Ensure PostgreSQL is running and matches the database name, port, and credentials defined in your `.env` file. Flyway will automatically run database migrations when the backend starts.

#### 2. Run the Backend
```bash
cd backend
./mvnw spring-boot:run
```

#### 3. Run the Frontend
```bash
cd frontend
npm install
ng serve
```
Navigate to `http://localhost:4200` to register an account and start tracking your competencies.
