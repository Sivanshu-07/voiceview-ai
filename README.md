# VoiceView AI

**AI-Powered Resume Analysis and Mock Interview Platform** (Final-Year B.Tech Computer Science Project)

VoiceView AI helps students and job seekers prepare for technical interviews through real PDF resume analysis, target role alignment, skill gap roadmaps, and voice-based mock interviews evaluated by AI. All AI integrations run strictly on the Spring Boot backend so API keys never reach the browser.

---

## Technology Stack

| Layer | Technologies |
| --- | --- |
| **Frontend** | React.js, Vite, JavaScript, HTML5, CSS3, Axios, React Router (`VoiceView-AI/frontend/`) |
| **Backend** | Java 17, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Spring Security 6, JWT (`jjwt 0.12.6`), Hibernate, Maven, Bean Validation, Lombok (`VoiceView-AI/backend/`) |
| **Database** | MySQL 8+ (8 normalized relational tables with foreign keys, score check constraints, and indexes) |
| **PDF Parsing** | Apache PDFBox 3.0.3 |
| **AI Integrations** | Google Gemini API (`gemini-2.5-flash` via REST `x-goog-api-key`) and OpenAI Whisper API (`whisper-1` via REST `Authorization: Bearer`) |

---

## System Architecture

```text
React + Vite Frontend (port 5173)
  │  Axios REST client (in-memory JWT Bearer token; never stored in localStorage)
  ▼
Spring Boot 3 Backend (port 8080, package com.voiceviewai)
  ├── Spring Security 6 + Stateless JWT Filter + BCrypt
  ├── REST Controllers -> Services / Service Impls -> Repositories
  ├── Local PDF Storage + Apache PDFBox Text Extraction
  ├── Google Gemini Client (resume analysis, questions, evaluations, skill gaps)
  └── OpenAI Whisper Client (audio speech-to-text transcription)
  ▼
MySQL 8+ Database (voiceview_ai)
```

Webcam access on the interview screen is **preview-only** in the browser—no facial recognition, emotion analysis, video recording, or video upload takes place.

---

## Project Structure

```text
VoiceView-AI/
├── README.md
├── frontend/
│   ├── .env.example
│   ├── index.html
│   ├── package.json
│   ├── vite.config.js                # Proxies /api -> http://localhost:8080
│   └── src/
│       ├── main.jsx
│       ├── App.jsx                   # All 13 routes (public + ProtectedRoute)
│       ├── index.css                 # Landing, forms, reports, webcam, SaaS sidebar & analytics
│       ├── constants/options.js      # JobRole & ExperienceLevel labels
│       ├── context/AuthContext.jsx   # In-memory JWT session state
│       ├── components/
│       │   ├── AppLayout.jsx         # Authenticated SaaS sidebar navigation shell
│       │   ├── Navbar.jsx
│       │   ├── Footer.jsx
│       │   └── ProtectedRoute.jsx
│       ├── pages/
│       │   ├── LandingPage.jsx
│       │   ├── LoginPage.jsx
│       │   ├── RegisterPage.jsx
│       │   ├── DashboardPage.jsx
│       │   ├── ProfilePage.jsx
│       │   ├── ResumeUploadPage.jsx
│       │   ├── ResumeAnalysisPage.jsx
│       │   ├── JobRoleSelectionPage.jsx
│       │   ├── InterviewSetupPage.jsx
│       │   ├── InterviewSessionPage.jsx
│       │   ├── InterviewResultPage.jsx
│       │   ├── SkillGapPage.jsx
│       │   └── InterviewHistoryPage.jsx
│       └── services/
│           ├── api.js
│           ├── healthService.js
│           ├── authService.js
│           ├── resumeService.js
│           ├── interviewService.js
│           ├── skillGapService.js
│           └── dashboardService.js
└── backend/
    ├── .env.example
    ├── .gitignore
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/voiceviewai/
        │   │   ├── VoiceViewAiApplication.java
        │   │   ├── config/           # AiConfig, CorsConfig, GeminiProperties, RestClientConfig, SecurityConfig, StorageConfig, StorageProperties, WhisperProperties
        │   │   ├── controller/       # HealthController, AuthController, UserController, ResumeController, ResumeAnalysisController, InterviewController, SkillGapController, DashboardController
        │   │   ├── dto/
        │   │   │   ├── request/      # RegisterRequest, LoginRequest, UpdateProfileRequest, StartInterviewRequest, SkillGapRequest
        │   │   │   └── response/     # HealthResponse, ApiErrorResponse, AuthResponse, UserProfileResponse, ResumeResponse, ResumeDetailResponse, ResumeAnalysisResponse, InterviewOptionsResponse, InterviewQuestionResponse, InterviewSummaryResponse, InterviewDetailResponse, InterviewAnswerResponse, InterviewEvaluationResponse, SkillGapReportResponse, DashboardSummaryResponse
        │   │   ├── entity/           # User, Resume, ResumeAnalysis, Interview, InterviewQuestion, InterviewAnswer, InterviewEvaluation, SkillGapReport
        │   │   │   └── enums/        # Role, JobRole, ExperienceLevel, InterviewStatus
        │   │   ├── exception/        # GlobalExceptionHandler + 5 domain exceptions
        │   │   ├── integration/
        │   │   │   ├── gemini/       # GeminiClient, GeminiJsonParser, GeminiPromptFactory + 5 structured result records
        │   │   │   └── whisper/      # WhisperClient
        │   │   ├── repository/       # 8 ownership-scoped Spring Data JPA repositories
        │   │   ├── security/         # JwtProperties, CustomUserPrincipal, CustomUserDetailsService, JwtTokenProvider, JwtAuthenticationFilter, JwtAuthenticationEntryPoint, JwtAccessDeniedHandler, SecurityUtils
        │   │   ├── service/          # HealthService, AuthService, UserService, FileStorageService, ResumeService, ResumeAnalysisService, InterviewService, InterviewAnswerService, SkillGapService, DashboardService
        │   │   │   └── impl/         # Corresponding implementations + LocalFileStorageServiceImpl
        │   │   └── util/             # FileValidationUtil, PdfTextExtractor
        │   └── resources/
        │       ├── application.yml
        │       ├── application-example.yml
        │       └── db/schema.sql     # Complete MySQL 8+ DDL
        └── test/
            └── java/com/voiceviewai/ # 12 unit & MockMvc controller test suites
```

---

## Database Schema (MySQL 8+)

Schema DDL lives at `VoiceView-AI/backend/src/main/resources/db/schema.sql` and defines 8 normalized tables:

1. `users` — accounts with unique email, BCrypt `password_hash`, role, target job role, experience level, and bio.
2. `resumes` — uploaded PDF metadata, storage key (never exposed as raw filesystem path), file size, and extracted text.
3. `resume_analyses` — structured Gemini resume evaluations (`overall_score` constrained `0–100`, JSON skill/strength/weakness/recommendation arrays).
4. `interviews` — mock interview sessions tied to a user, job role, experience level, optional resume, and status (`IN_PROGRESS`, `COMPLETED`).
5. `interview_questions` — 5 Gemini-generated questions per interview with topic and difficulty.
6. `interview_answers` — Whisper-transcribed text, audio duration, and per-question rubric scores (`0–100`).
7. `interview_evaluations` — final Gemini interview performance report and study recommendations.
8. `skill_gap_reports` — resume vs. target role match percentage (`0–100`), missing skills, recommended technologies, and learning roadmap.

All resource queries are scoped to the authenticated user's ID to prevent cross-user access.

---

## REST API Reference

Base URL: `http://localhost:8080`

### Health & Authentication (Public)

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/health` | Service health check returning status, application name, environment, and timestamp |
| `POST` | `/api/auth/register` | Register a new user account (BCrypt password hashing, returns JWT + profile) |
| `POST` | `/api/auth/login` | Authenticate user credentials and return JWT + profile |

### User Profile (Protected — Bearer JWT)

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/users/me` | Fetch the authenticated user's profile |
| `PUT` | `/api/users/me` | Update full name, target job role, experience level, and bio |

### Resumes & AI Resume Analysis (Protected — Bearer JWT)

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/resumes` | Upload PDF resume (`multipart/form-data`, max 5 MB, `%PDF-` signature checked, PDFBox extraction) |
| `GET` | `/api/resumes` | List uploaded resumes belonging to the authenticated user |
| `GET` | `/api/resumes/{id}` | Fetch resume metadata and extracted text |
| `DELETE` | `/api/resumes/{id}` | Delete a resume record and its stored file |
| `POST` | `/api/resumes/{resumeId}/analyze` | Send extracted resume text to Google Gemini and save structured analysis |
| `GET` | `/api/resumes/{resumeId}/analysis` | Retrieve saved analysis for a specific resume |
| `GET` | `/api/resumes/analysis/latest` | Retrieve the user's most recent resume analysis |

### Mock Interviews & Voice Evaluation (Protected — Bearer JWT)

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/interviews/options` | Return supported job roles and experience levels |
| `POST` | `/api/interviews` | Start an interview; Gemini generates 5 tailored questions |
| `GET` | `/api/interviews` | List the user's interview history |
| `GET` | `/api/interviews/{id}` | Load full interview session details and questions |
| `POST` | `/api/interviews/{interviewId}/questions/{questionId}/answer` | Upload recorded audio (`multipart/form-data` field `audio`, max 25 MB), transcribe via Whisper, and evaluate via Gemini |
| `POST` | `/api/interviews/{interviewId}/complete` | Finalize the interview and generate the overall Gemini performance report |
| `GET` | `/api/interviews/{interviewId}/report` | Fetch the saved overall interview evaluation report |

### Skill Gap Analysis & Dashboard Analytics (Protected — Bearer JWT)

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/skill-gaps` | Compare a resume against a target job role and experience level using Gemini |
| `GET` | `/api/skill-gaps` | List saved skill gap reports for the authenticated user |
| `GET` | `/api/skill-gaps/{id}` | Retrieve a specific skill gap report |
| `GET` | `/api/dashboard/summary` | Return real aggregated metrics (completed interviews, average/latest score, latest resume score, suggestions, recent interviews) |

---

## Environment Variables

Copy `VoiceView-AI/backend/.env.example` as a reference and export these variables before starting the backend:

| Variable | Required | Default / Example | Purpose |
| --- | --- | --- | --- |
| `SERVER_PORT` | No | `8080` | Spring Boot HTTP port |
| `APP_ENV` | No | `development` | Environment label returned by `/api/health` |
| `APP_CORS_ALLOWED_ORIGINS` | No | `http://localhost:5173,http://localhost:3000` | Allowed frontend origins |
| `DB_URL` | Yes | `jdbc:mysql://localhost:3306/voiceview_ai?...` | MySQL 8+ JDBC connection string |
| `DB_USERNAME` | Yes | — | MySQL username |
| `DB_PASSWORD` | Yes | — | MySQL password |
| `JPA_DDL_AUTO` | No | `update` (`validate` recommended with `schema.sql`) | Hibernate schema mode |
| `JWT_SECRET` | Yes (prod) | Random 32+ byte Base64 string | HS256 JWT signing secret |
| `JWT_EXPIRATION_MS` | No | `86400000` (24 hours) | JWT lifetime in milliseconds |
| `RESUME_UPLOAD_DIR` | No | `./uploads/resumes` | Local directory for validated PDF uploads |
| `MAX_RESUME_SIZE_BYTES` | No | `5242880` (5 MB) | PDF upload limit |
| `MAX_AUDIO_SIZE_BYTES` | No | `26214400` (25 MB) | Audio answer upload limit |
| `GEMINI_API_KEY` | Yes (AI features) | — | Google Gemini API key (server-side only) |
| `GEMINI_MODEL` | No | `gemini-2.5-flash` | Gemini model ID |
| `OPENAI_API_KEY` | Yes (voice STT) | — | OpenAI Whisper API key (server-side only) |
| `WHISPER_MODEL` | No | `whisper-1` | Whisper transcription model |

Frontend (`VoiceView-AI/frontend/.env.example`):

- `VITE_API_BASE_URL` — optional (defaults to `/api`, which Vite proxies to `http://localhost:8080`).

---

## Setup & Run Locally

### Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 18+ and npm
- MySQL 8+

### 1. Apply MySQL Schema

```bash
mysql -u root -p < VoiceView-AI/backend/src/main/resources/db/schema.sql
```

### 2. Configure & Run Spring Boot Backend

```bash
export DB_URL="jdbc:mysql://localhost:3306/voiceview_ai?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USERNAME="your_mysql_username"
export DB_PASSWORD="your_mysql_password"
export JPA_DDL_AUTO="validate"
export JWT_SECRET="$(openssl rand -base64 32)"
export GEMINI_API_KEY="your_gemini_api_key"
export OPENAI_API_KEY="your_openai_api_key"

cd VoiceView-AI/backend
mvn test
mvn spring-boot:run
```

On Windows PowerShell, set variables with `$env:KEY="value"` instead of `export KEY="value"`.

### 3. Install & Run React Frontend

```bash
cd VoiceView-AI/frontend
cp .env.example .env
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies all `/api/*` requests to `http://localhost:8080`.

---

## Running Backend Tests

From `VoiceView-AI/backend`:

```bash
mvn test
```

The test suite includes 12 unit and MockMvc controller tests covering health checks, JWT generation/validation, authentication, PDF & audio validation, Apache PDFBox extraction, resume CRUD, Gemini JSON parsing (resume analysis, interview questions, answer/report evaluation), interview workflow endpoints, dashboard analytics, and skill gap reports.

---

## Security & Privacy Highlights

- **No hardcoded secrets:** All DB, JWT, Gemini, and Whisper credentials are loaded from environment variables.
- **No browser API keys:** Gemini and Whisper API calls execute exclusively inside Spring Boot.
- **In-memory JWT handling:** The frontend stores the JWT strictly in React memory rather than `localStorage` or `sessionStorage`.
- **Ownership enforcement:** Resumes, analyses, interviews, reports, and skill gap records are always queried by both resource ID and the authenticated user's ID.
- **Strict upload validation:** PDF resumes are checked for `%PDF-` magic bytes, sanitized filenames, path traversal boundaries, and a 5 MB limit. Audio uploads are type-checked and capped at 25 MB.
- **Webcam privacy:** Browser camera access is strictly for live self-preview during mock interviews and is never recorded or uploaded.
