# DevTracker

**DevTracker** is a cloud-deployed, full-stack personal technical competency tracking platform engineered with **Spring Boot**, **Angular**, and **PostgreSQL**.

Built with production-grade security, containerized multi-stage builds, automated CI/CD pipelines, and a decoupled cloud architecture, DevTracker enables software engineers to systematically organize, track, and transition their technical skills across two lifecycle stages: **active competencies** and **planned learning backlogs**.

---

## 🌐 Live Cloud Architecture & Deployment

DevTracker is deployed across a distributed, zero-downtime cloud infrastructure with automated continuous deployment on every push to `main`:

* **Frontend Hosting (Vercel):** The Angular Single Page Application (SPA) is built and served globally via **Vercel's** edge CDN with SPA routing rewrites and automated preview/production deployments.
* **Backend API Hosting (Render):** The containerized Spring Boot REST API runs on **Render** using a multi-stage **Docker** build (`eclipse-temurin` JDK build stage → lightweight JRE runtime stage) with environment-injected secrets and CORS policies.
* **Managed Database (Aiven):** Persistent relational storage is powered by a managed **PostgreSQL** instance on **Aiven** over SSL (`sslmode=require`), with automated schema versioning managed by **Flyway** on startup.

```text
┌─────────────────────────┐      HTTPS / REST (JWT)      ┌─────────────────────────┐
│    Angular Frontend     │ ───────────────────────────▶ │   Spring Boot Backend   │
│    (Hosted on Vercel)   │                              │ (Dockerized on Render)  │
└─────────────────────────┘                              └────────────┬────────────┘
                                                                      │ SSL / JDBC
                                                                      ▼
                                                         ┌─────────────────────────┐
                                                         │  Managed PostgreSQL DB  │
                                                         │    (Hosted on Aiven)    │
                                                         └─────────────────────────┘
```

---

## ⚙️ CI/CD & DevOps Pipeline

DevTracker implements an end-to-end automated **Continuous Integration & Continuous Deployment (CI/CD)** workflow powered by **GitHub Actions**, **Docker**, and **Docker Compose**:

* **Automated CI Pipeline (`.github/workflows/ci.yml`):**
  * Triggered automatically on every `push` and `pull_request` targeting `main`.
  * **Backend Job:** Provisions JDK 25, executes the Maven Wrapper (`./mvnw clean test`), and runs unit and security integration tests against an isolated in-memory database.
  * **Frontend Job:** Provisions Node.js 22, performs clean dependency installation (`npm ci`), and validates the Angular production bundle (`npm run build`).
* **Containerization & Multi-Stage Builds:**
  * Dedicated `Dockerfile`s optimize image footprint by compiling artifacts in builder containers and shipping minimal runtime images.
  * `compose.yaml` orchestrates local multi-container development across the database, backend API, and frontend client.

---

## ✨ Core Features

* **Dual Competency Lifecycle Collections:**
  * **My Competencies:** Track mastered and active technologies with proficiency tiers (`Beginner`, `Intermediate`, `Advanced`), industry demand ratings, and quantitative milestone counters (certifications, projects, courses).
  * **Want to Learn:** Curate a prioritized technical backlog with difficulty levels (`Easy`, `Moderate`, `Hard`), demand indicators, and estimated learning durations.
* **ACID-Compliant Collection Transfers:** Promote skills from *Want to Learn* to *My Competencies* (**"Start Learning"**) or move active skills back to the backlog (**"Move to Want to Learn"**) within atomic `@Transactional` boundaries.
* **User-Scoped Category Governance:** Organize skills into custom categories (e.g., *Backend Development*, *DevOps & Cloud*) with referential integrity checks that prevent deleting categories actively referenced by competencies.
* **Reactive Card UI & Dynamic Filtering:** Responsive, component-driven interface featuring reusable competency cards, category filter tabs, modal forms, and confirmation dialogs.
* **Stateless JWT Security & Isolation:** End-to-end authentication and authorization powered by Spring Security, BCrypt password hashing, custom JWT filter validation, and strict per-user data ownership enforcement.

---

## 🛠️ Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 25, Spring Boot, Spring Security (JWT), Spring Data JPA, Hibernate, Flyway, Lombok |
| **Frontend** | TypeScript, Angular (Standalone Components, Signals, Reactive Forms), Angular Material, Tailwind CSS |
| **Database** | PostgreSQL (Aiven Cloud / Local), H2 (CI Test Environment) |
| **Testing** | JUnit 5, Mockito, Spring Security MockMvc Integration Tests |
| **DevOps & Cloud** | GitHub Actions (CI), Docker, Docker Compose, Vercel, Render, Aiven |

---

## 📁 Project Structure

```text
devtracker/
├── .github/
│   └── workflows/
│       └── ci.yml           # GitHub Actions CI pipeline (Maven tests + Angular build)
├── backend/
│   ├── src/
│   │   ├── main/            # Spring Boot REST API, Security, & Flyway migrations
│   │   └── test/            # JUnit 5 / Mockito unit & Spring Security integration tests
│   ├── Dockerfile           # Multi-stage Docker build for cloud deployment
│   └── pom.xml              # Maven dependencies & build configuration
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── core/        # Auth guards, JWT interceptors, API & domain services
│   │   │   ├── features/    # Routed pages (Auth, Categories, My Competencies, Want to Learn)
│   │   │   └── shared/      # Reusable UI components (Cards, Modals, Tabs, Confirm Dialog)
│   │   └── environments/    # Development & production API configurations
│   └── vercel.json          # SPA routing rewrite configuration for Vercel
├── compose.yaml             # Multi-container Docker Compose orchestration
└── .env.example             # Environment variable template
```

---

## 🗄️ Database Architecture

DevTracker enforces relational integrity through a 4-table PostgreSQL schema versioned via **Flyway** migrations:

* `users` — Registered user accounts with BCrypt-hashed credentials.
* `categories` — User-owned skill categories with per-user case-insensitive uniqueness constraints.
* `learning_competencies` — Active/learned technical skills linked to `users` and `categories`.
* `wanted_competencies` — Planned learning backlog items linked to `users` and `categories`.

---

## 🔌 REST API Endpoints

| Domain | Method | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **Auth** | `POST` | `/api/auth/register` | Register a new user account and issue JWT |
| | `POST` | `/api/auth/login` | Authenticate credentials and issue JWT |
| | `GET` | `/api/auth/me` | Retrieve current authenticated user profile |
| **Categories** | `GET` / `POST` | `/api/categories` | List all user categories or create a new one |
| | `PUT` / `DELETE` | `/api/categories/{id}` | Rename or safely delete an unreferenced category |
| **My Competencies** | `GET` / `POST` | `/api/my-competencies` | List active skills or add a new competency |
| | `GET` / `PUT` / `DELETE` | `/api/my-competencies/{id}` | Retrieve, update, or delete an active skill |
| **Want to Learn** | `GET` / `POST` | `/api/want-to-learn` | List backlog skills or add a planned competency |
| | `GET` / `PUT` / `DELETE` | `/api/want-to-learn/{id}` | Retrieve, update, or delete a planned skill |
| **Transfers** | `POST` | `/api/want-to-learn/{id}/start-learning` | Atomically promote a planned skill to active |
| | `POST` | `/api/my-competencies/{id}/move-to-want-to-learn` | Atomically move an active skill back to backlog |

---

## 🚀 Getting Started (Local Development)

### Option 1: Run with Docker Compose (Recommended)

#### 1. Configure Environment Variables
Copy the environment template at the project root and populate your local credentials:
```bash
cp .env.example .env
```

#### 2. Build and Launch Containers
```bash
docker compose up --build -d
```
* **Frontend:** `http://localhost:4200`
* **Backend API:** `http://localhost:8080`

Stop and remove containers when finished:
```bash
docker compose down
```

---

### Option 2: Run Natively (Without Docker)

#### 1. Start PostgreSQL & Run Backend
Ensure PostgreSQL is running with credentials matching your `.env` file. Flyway will automatically execute migrations on startup:
```bash
cd backend
./mvnw spring-boot:run
```

#### 2. Run Backend Test Suite
```bash
cd backend
./mvnw clean test
```

#### 3. Start Angular Frontend
```bash
cd frontend
npm install
ng serve
```
Open `http://localhost:4200` in your browser to register an account and start tracking your competencies.
