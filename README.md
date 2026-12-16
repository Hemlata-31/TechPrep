# 🚀 TechPrep Academy

<div align="center">

**A full-stack placement & DSA preparation platform for engineering students**

🌐 **Live Demo:** [https://techprep-5wdi.onrender.com](https://techprep-5wdi.onrender.com)

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.5-brightgreen?style=flat-square&logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL%20%2F%20TiDB-8.0-blue?style=flat-square&logo=mysql)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-green?style=flat-square&logo=springsecurity)
![Docker](https://img.shields.io/badge/Docker-Render-2496ED?style=flat-square&logo=docker)
![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)

</div>

---

## 📖 About

**TechPrep Academy** is a full-stack web application that helps engineering students crack placement interviews. It provides an organized question bank across **DSA, Aptitude, Reasoning, Verbal, Java, C++, Python, JavaScript, Database, and CS Fundamentals** — with practice sessions, timed mock tests, AI-powered explanations, a performance analytics engine, and a competitive leaderboard.

---

## ✨ Features

| Feature | Description |
|---|---|
| 🔐 **Secure Authentication** | JWT-based login & registration with BCrypt password hashing |
| 💻 **DSA Coding Arena** | 25 LeetCode-style problems with Monaco Editor, live Java/Python/C++ execution (Judge0 CE), **English/Hinglish** breakdowns & 3-level hints |
| 🧩 **Algorithm & Code Visualizer** | Interactive visualizers (Binary Search, Two Pointers, Kadane's, Bubble Sort, Sliding Window, BST, Train Simulator) + step-by-step **Code Tracer** (Python, Java, C++) with saved presets |
| 🏢 **Company-Wise Prep** | 75 real previous-year placement questions across **TCS, Accenture, Infosys, Wipro, and Capgemini** |
| 📖 **Study Notes & Flashcards** | 10 downloadable formula PDFs (Aptitude, Reasoning, Verbal, DBMS/SQL, OS/OOPs, DSA), personal topic notes, and **30 Quick Formula Flashcards** |
| 🔁 **Mistake Journal** | Auto-collects wrong answers from Practice & Mock Tests with an interactive retry quiz |
| 📅 **Daily Challenge & Streaks** | Fresh Question of the Day with bonus points, daily goal tracking, and confetti |
| ⏱️ **Timed Practice & Notes** | Per-question countdown timer with auto-submit and auto-saved sticky notes per topic |
| 📚 **Organized Question Bank** | 3-level hierarchy: Category → SubCategory → Topic (15+ questions per topic) |
| 📝 **Mock Tests & Leaderboard** | Timed full-length mock tests and Overall / Weekly / Monthly rankings |
| 📊 **Chart.js Analytics** | Visual accuracy donut, difficulty bar chart, category mastery, and score timeline |
| 👨‍💼 **Admin Panel & Uploader** | Manage categories, tests, AI generator, and upload Study PDFs & DSA Coding Problems |
| 🎨 **4 Color Themes** | Top-bar theme switcher: *Crisp Light*, *Midnight Slate*, *Warm Sand*, and *Ocean Blue* |

---

## 🛠️ Tech Stack

### Backend
| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Core language |
| Spring Boot | 3.1.5 | Application framework |
| Spring Security | 6.1.5 | Authentication & Authorization |
| JWT (jjwt) | 0.11.5 | Stateless token auth |
| Spring Data JPA | — | ORM / database abstraction |
| Hibernate | — | JPA implementation |
| Lombok | — | Boilerplate reduction |
| Jackson | — | JSON serialization |
| Maven | — | Build tool |

### Frontend
| Technology | Purpose |
|---|---|
| HTML5 / CSS3 | Page structure & styling |
| Vanilla JavaScript (ES6+) | Dynamic UI, API calls |
| Font Awesome 6 | Icons |
| Fetch API | REST calls to backend |

### Database & AI
| Technology | Purpose |
|---|---|
| MySQL | Primary relational database |
| Google Gemini API | AI question explanation & generation |

---

## 🏗️ Architecture

```
┌─────────────────────────────────────┐
│         Browser (HTML + JS)         │
│  Student Portal │ Admin Panel       │
└────────────┬────────────────────────┘
             │  HTTP/JSON (JWT in header)
             ▼
┌─────────────────────────────────────┐
│         Spring Boot REST API        │
│                                     │
│  ┌─────────────┐  ┌──────────────┐  │
│  │ Controllers │  │   Security   │  │
│  │  (REST API) │  │  (JWT Filter)│  │
│  └──────┬──────┘  └──────────────┘  │
│         ▼                           │
│  ┌─────────────────────────────┐    │
│  │       Service Layer         │    │
│  │ (Business Logic + Analytics)│    │
│  └──────────────┬──────────────┘    │
│                 ▼                   │
│  ┌─────────────────────────────┐    │
│  │   Spring Data JPA / Hibernate│   │
│  └──────────────┬──────────────┘    │
└─────────────────┼───────────────────┘
                  ▼
         ┌─────────────┐     ┌──────────────────┐
         │    MySQL    │     │  Google Gemini AI │
         └─────────────┘     └──────────────────┘
```

---

## 🗄️ Database Design

```
User ──────────────────────────────────────────────────────┐
 ├── PracticeSession (OneToMany)                            │
 │    └── PracticeAttempt (OneToMany) ──► Question          │
 ├── TestAttempt (OneToMany)                               │
 │    └── TestQuestionAnswer (OneToMany)                    │
 └── SavedQuestion (OneToMany) ──► Question                │
                                                            │
Category                                                   │
 └── SubCategory (OneToMany)                               │
      └── Topic (OneToMany)                                │
           ├── Question (OneToMany) ◄──────────────────────┘
           └── (referenced by TestEntity)

TestEntity
 └── TestQuestion (OneToMany) ──► Question
```

---

## 🔌 REST API Overview

### Auth
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and get JWT token |

### Categories / Topics
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/categories` | List all categories |
| GET | `/api/categories/{id}/subcategories` | Subcategories under a category |
| GET | `/api/subcategories/{id}/topics` | Topics under a subcategory |
| GET | `/api/topics/{id}/questions/count` | Active question count for a topic |

### Practice
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/practice/start` | Start a new practice session |
| GET | `/api/practice/sessions/{id}/questions/{order}` | Get question by order |
| POST | `/api/practice/sessions/{id}/attempts/{attemptId}/submit` | Submit an answer |
| POST | `/api/practice/sessions/{id}/complete` | Complete session early |
| GET | `/api/practice/sessions/{id}/result` | Get session result |
| GET | `/api/practice/history` | Practice history |
| GET | `/api/practice/stats` | Student stats (streak, accuracy, etc.) |

### Mock Tests
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/tests` | List active mock tests |
| POST | `/api/tests/{id}/start` | Start a mock test |
| POST | `/api/test-attempts/{id}/submit-answer` | Submit a test answer |
| POST | `/api/test-attempts/{id}/finish` | Finish the test |
| GET | `/api/test-attempts/{id}/result` | Get test result |

### Performance & Progress
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/progress` | Dashboard stats for student |
| GET | `/api/performance/analytics` | Full analytics (topic classification, trends) |
| GET | `/api/performance/topic/{id}` | Analytics for a specific topic |

### Leaderboard & Bookmarks
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/leaderboard?timeFrame=OVERALL` | Leaderboard (OVERALL / WEEKLY / MONTHLY) |
| POST | `/api/student/bookmarks/{questionId}` | Bookmark a question |
| DELETE | `/api/student/bookmarks/{questionId}` | Remove bookmark |
| GET | `/api/student/bookmarks` | List all saved questions |

### Daily Challenge
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/daily-challenge` | Any auth user | Fetch Question of the Day & participant statistics |
| POST | `/api/daily-challenge/submit` | Student only | Submit answer, earn bonus points, and extend streak |

### DSA Coding Arena & Visualizer
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/coding/problems` | Any auth user | List all coding problems with solved status |
| GET | `/api/coding/problems/{slug}` | Any auth user | Get problem statement, starter code & sample cases |
| POST | `/api/coding/problems/{id}/run` | Student only | Run code against sample test cases (Judge0 CE) |
| POST | `/api/coding/problems/{id}/submit` | Student only | Evaluate all test cases & save submission |
| POST | `/api/admin/coding-problems` | Admin / Instructor | Publish a new DSA coding problem |
| POST | `/api/visualizer/trace` | Any auth user | Trace Python, Java, or C++ code step-by-step |

### Company Prep, Study Notes & Mistake Journal
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/company-prep/companies` | Any auth user | List TCS, Accenture, Infosys, Wipro & Capgemini tracks |
| GET | `/api/company-prep/{companyName}` | Any auth user | Fetch real PYQs for the selected company |
| GET | `/api/study-notes` | Any auth user | List all study guide PDFs |
| POST | `/api/admin/study-notes` | Admin / Instructor | Upload a new study guide PDF (`multipart/form-data`) |
| GET / PUT | `/api/notes/{topicId}` | Student only | Get or auto-save personal topic notes |
| GET | `/api/mistakes` | Student only | Fetch missed questions across practice & mock tests |

### AI
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/ai/explain` | Any auth user | AI explanation for a question |
| POST | `/api/ai/generate` | Admin only | Generate MCQs via Gemini |

---

## 🚀 Getting Started

### Prerequisites

- **Java 17+**
- **Maven 3.8+**
- **MySQL 8.0+**
- **Google Gemini API Key** ([Get it here](https://aistudio.google.com/))

### 1. Clone the Repository

```bash
git clone https://github.com/Hemlata-31/TechPrep.git
cd TechPrep
```

### 2. Set Up MySQL Database

```sql
CREATE DATABASE techprep_db;
```

### 3. Configure `application.properties`

Create `src/main/resources/application.properties` (this file is gitignored):

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/techprep_db
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# JWT
jwt.secret=YOUR_LONG_RANDOM_SECRET_KEY_MIN_32_CHARS
jwt.expiration=86400000

# Google Gemini AI
gemini.api.key=YOUR_GEMINI_API_KEY
gemini.api.url=https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent
```

> ⚠️ **Never commit** `application.properties` to GitHub. It is already added to `.gitignore`.

### 4. Run the Backend

**Windows:**
```bash
mvnw.cmd spring-boot:run
```

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

The server starts at: **`http://localhost:8080`**

On first startup, the application automatically:
- Creates all database tables (via Hibernate DDL)
- Seeds initial categories, subcategories, and topics
- Seeds the question bank (15+ questions per topic across all categories)

### 5. Access the Application

Open your browser and go to:

```
http://localhost:8080
```

| Role | Default Credentials |
|---|---|
| Student | Register a new account via the UI |
| Admin | Set up via DB or seeder (role = ADMIN) |

---

## 🔐 Security

- **JWT Authentication** — Stateless, token-based. Token expiry configurable via `jwt.expiration`.
- **BCrypt** — All passwords are hashed with salt before storage.
- **Role-based Access** — `STUDENT`, `ADMIN`, `INSTRUCTOR` roles enforced at both controller (`@PreAuthorize`) and route level.
- **CORS** — Configured in `SecurityConfig` (can be restricted per environment).
- **Expired Token Handling** — `ExpiredJwtException` caught in filter; returns `401 Unauthorized` cleanly.

---

## 📊 Performance Engine

The `PerformanceEngineServiceImpl` analyzes every student's practice + test history to compute:

- **Overall accuracy** across both practice and mock tests
- **Difficulty breakdown** — separate accuracy for Easy / Medium / Hard
- **Topic classification** using rule-based logic:
  - 🟢 **Strong** — accuracy ≥ 70%
  - 🔴 **Weak** — accuracy < 40%
  - 📈 **Improving** — recent upward trend
  - 📉 **Declining** — recent downward trend
  - 📚 **Needs Revision** — low attempt count
- **Performance timeline** — chronological score progression
- **Actionable recommendations** — generated from classification rules

---

## 🌱 Question Bank

The question bank is seeded automatically on startup via `QuestionTopUpSeeder`. Every individual topic has a **minimum of 15 active questions**, covering:

| Domain | Topics Covered |
|---|---|
| **DSA** | Arrays, Strings, Linked List, Trees, Graphs, Sorting, Recursion, DP, Stacks & Queues |
| **Aptitude** | Number System, Percentage, Profit & Loss, Time & Work, Averages, Ratios, Geometry |
| **Reasoning** | Logical, Verbal, Blood Relations, Directions, Seating Arrangement, Coding-Decoding |
| **Verbal** | Grammar, Reading Comprehension, Vocabulary, Sentence Correction |
| **Communication** | Professional writing, Presentation, Group Discussion, Interview skills |
| **Java** | OOP, Collections, Exception Handling, Multithreading, JVM, Generics |
| **C++ / Python / JavaScript** | Language-specific fundamentals and concepts |
| **Database** | SQL queries, Normalization, Transactions, Indexes, Joins |
| **CS Fundamentals** | OS, CN, DBMS, OOPS concepts |
| **Java Backend** | Spring Boot, REST APIs, JPA, MVC pattern |

---

## 🔮 Future Enhancements

- [x] 🔥 Daily streaks and goals *(implemented)*
- [x] ☁️ Cloud deployment *(deployed on Render + TiDB Cloud via Docker)*
- [x] 💻 DSA Coding Arena & Step-by-Step Visualizer *(implemented)*
- [ ] 📧 Email OTP verification
- [ ] 🔑 Google / GitHub OAuth2 login
- [ ] 🎯 Adaptive difficulty — auto-adjust based on student performance

---

## 👩‍💻 Author

**Hemlata Kumawat**

B.Tech Information Technology | Java Backend Developer

[![GitHub](https://img.shields.io/badge/GitHub-Hemlata--31-black?style=flat-square&logo=github)](https://github.com/Hemlata-31/TechPrep)

---

## 📄 License

This project is licensed under the **MIT License**.
