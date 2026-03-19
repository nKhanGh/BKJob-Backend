<div align="center">

# ⚙️ BKJob Backend

**Intelligent job matching system — find jobs, apply, and recruit in a single platform.**

[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3-6DB33F?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?style=flat-square&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-Cache-DC382D?style=flat-square&logo=redis&logoColor=white)](https://redis.io/)
[![Kafka](https://img.shields.io/badge/Kafka-Messaging-231F20?style=flat-square&logo=apachekafka)](https://kafka.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-Container-2496ED?style=flat-square&logo=docker&logoColor=white)](https://www.docker.com/)
[![Elasticsearch](https://img.shields.io/badge/Elasticsearch-Search-005571?style=flat-square&logo=elasticsearch)](https://www.elastic.co/)
[![AWS S3](https://img.shields.io/badge/AWS_S3-Storage-FF9900?style=flat-square&logo=amazons3&logoColor=white)](https://aws.amazon.com/s3/)

</div>

---

## 📖 Introdution

**BKJob Backend** is the core business processing layer of the BKJob platform, providing RESTful APIs and platform services that enable job seekers and employers to connect efficiently. The system is built on Spring Boot with a clear layered architecture, integrating modern technologies such as Kafka, Redis, Elasticsearch, and WebSocket.

---

## ⚡ Tech Stack

| Technology | Role |
|---|---|
| ☕ **Java 23** |Main programming language |
| 🌱 **Spring Boot 3** | Backend framework |
| 🐬 **MySQL** | Relational database |
| 🔴 **Redis** | Cache & session management |
| 🦉 **Apache Kafka** | Message broker & event streaming |
| 🔍 **Elasticsearch** | Full-text search & smart suggestions |
| 🔌 **WebSocket** | Notifications / real-time chat |
| 📁 **AWS S3** | File and media storage |
| 🐳 **Docker** | Containerization |
| 📦 **Maven** | Build & dependency management |

---

## 🧠 Architecture

The system follows a layered architecture:

Client → Controller → Service → Repository → Database

### Components:
- REST API (Spring Boot)
- WebSocket (real-time communication)
- Redis (cache & presence tracking)
- Kafka (event-driven processing)
- Elasticsearch (search & recommendation)
- AWS S3 (file storage)

---

## 📂 Directory structure

```
bkjob/
├── configuration/          # General application configuration (CORS, Beans, ...)
├── controller/             # Handling requests from clients (REST Controllers)
├── dto/
│   ├── request/            # DTO receives data from the client.
│   └── response/           # DTO returns data to the client.
├── entity/                 # JPA Entities map to tables in the database.
├── enums/                  # The enums are used throughout the project.
├── exception/              # Custom exceptions & global exception handler
├── mapper/                 # Mapping between Entity and DTO
├── repository/             # JPA Repository interfaces
├── scheduler/              # Scheduled tasks (cron jobs)
├── security/               # Configure JWT & OAuth2 security settings.
├── service/                # Business logic
├── validator/              # Custom validators & input validation
└── BkjobApplication.java   # Entry point of Spring Boot application
```

---

## 🚀 Install & Launch

### System requirements

- **Java** >= 17
- **Maven** >= 3.8.x
- **Docker** & **Docker Compose**

### Installation steps

### 1. Clone repository
```bash
git clone https://github.com/nKhanGh/BKJob-Backend.git
cd BKJob-Backend
```

### 2. Create environment file
```bash
cp .env.example .env
```
### Fill in the necessary environment variables in the .env file
```bash
DB_URL=
DB_USERNAME=
DB_PASSWORD=
MYSQL_ROOT_PASSWORD=
MYSQL_DATABASE=
REDIS_PASSWORD=

JWT_SIGNER_KEY=

API_KEY_EMAIL=
EMAIL_SENDER=

GOOGLE_CLIENT_ID=
GOOGLE_CLIENT_SECRET=

GITHUB_CLIENT_ID=
GITHUB_CLIENT_SECRET=

APP_FRONTEND_URL=

AWS_ACCESS_KEY=
AWS_SECRET_KEY=
AWS_REGION=
AWS_BUCKET_NAME=
AWS_BASE_URL=
```


### 3. Start MySQL, Redis, and their dependent services.
```bash
docker-compose up -d
```

### 4. Build and run the application.
```bash
mvn spring-boot:run
```

Server will run at: `http://localhost:8080`

### Other scripts

```bash
mvn clean install          # Build the entire project
mvn test                   # Run unit tests
mvn spring-boot:run        # Run development server
docker-compose down        # Stop all containers
```

---
## 📦 API Endpoints

All backend APIs are prefixed with /api and documented using Swagger (OpenAPI). (http://localhost:8080/api/swagger-ui/index.html#/)

---

### 👔 Recruiter

* `POST /recruiters` — Create recruiter profile
* `PUT /recruiters/{userId}` — Update recruiter information
* `GET /recruiters/ranking/application` — Get recruiter ranking based on applications

---

### 🔔 Notifications

* `GET /notifications` — Get all notifications
* `GET /notifications/unread-count` — Get number of unread notifications
* `PUT /notifications/{id}/read` — Mark a notification as read
* `PUT /notifications/read-all` — Mark all notifications as read
* `DELETE /notifications/{id}` — Delete a notification

---

### 💬 Messaging

* `POST /messages` — Send a text message
* `POST /messages/send-file` — Send a file message
* `PUT /messages/conversations/{conversationId}/read` — Mark conversation as read
* `GET /messages/unread-count` — Get unread message count

---

### 💼 Jobs

* `GET /jobs` — Get all jobs
* `GET /jobs/{id}` — Get job details
* `POST /jobs` — Create a new job
* `PUT /jobs/{id}` — Update job
* `DELETE /jobs/{id}` — Delete job

#### 🔍 Job Search & Recommendation

* `GET /jobs/search-by-keywords` — Search jobs by keywords
* `GET /jobs/search/recruiter` — Search jobs by recruiter
* `GET /jobs/recommendation` — Get recommended jobs
* `GET /jobs/industries/{industryId}` — Get jobs by industry

#### 🔗 Related Jobs

* `GET /jobs/relative/job/{jobId}` — Get similar jobs
* `GET /jobs/relative/saved-jobs` — Get jobs related to saved jobs
* `GET /jobs/relative/applications/{userId}` — Get jobs related to applications

#### 🧑‍💼 Recruiter Jobs

* `GET /jobs/recruiter/{recruiterId}` — Get jobs by recruiter

#### ⚙️ Advanced

* `POST /jobs/create-list` — Bulk create jobs
* `POST /jobs/inactive/{jobId}` — Mark job as inactive
* `POST /jobs/migrate-all-jobs-to-elastic` — Sync jobs to Elasticsearch

---

### 🧑‍🎓 Job Seeker

* `POST /job-seekers` — Create job seeker profile
* `PUT /job-seekers/{userId}` — Update job seeker profile
* `GET /job-seekers/recommendations` — Get job seeker recommendations

---

### 🏭 Industry

* `GET /industries` — Get industries
* `GET /industries/all` — Get all industries (full list)
* `POST /industries` — Create industry
* `PUT /industries/{id}` — Update industry
* `DELETE /industries/{id}` — Delete industry
* `POST /industries/create-list` — Bulk create industries

---

### 📄 Applications

* `GET /applications` — Get all applications
* `GET /applications/{id}` — Get application details
* `PUT /applications/{id}` — Update application
* `DELETE /applications/{id}` — Delete application

#### 📌 By Context

* `GET /applications/jobs/{jobId}` — Get applications for a job
* `POST /applications/jobs/{jobId}` — Apply to a job
* `GET /applications/recruiter` — Get recruiter applications
* `GET /applications/recruiter/{recruiterId}` — Get applications by recruiter
* `GET /applications/job-seeker` — Get job seeker applications

#### 🔍 Filtering & Dashboard

* `GET /applications/filter` — Filter applications
* `GET /applications/filter/recruiter` — Filter recruiter applications
* `GET /applications/dashboard` — Application statistics

---

### 👤 Users

* `GET /users/{userId}` — Get user profile
* `GET /users/myInfo` — Get current user info
* `GET /users/filter` — Filter users
* `POST /users/inactive/{userId}` — Deactivate user

---

### 📝 User Actions

* `GET /user-action` — Get user actions
* `GET /user-action/{id}` — Get action detail
* `GET /user-action/filter` — Filter actions
* `POST /user-action` — Create action
* `POST /user-action/restore/{actionId}` — Restore action

---

### ⭐ Saved Jobs

* `GET /saved-jobs` — Get saved jobs
* `POST /saved-jobs/{jobId}/toggle` — Save/unsave a job

---

### 🚨 Reports

* `GET /reports` — Get reports
* `GET /reports/{reportId}` — Get report detail
* `GET /reports/filter` — Filter reports
* `POST /reports` — Create report
* `POST /reports/set-status/{reportId}/{status}` — Update report status

---

### 📧 Email

* `POST /email/send` — Send email

---

### 🔐 Authentication

* `POST /auth/register` — Register
* `POST /auth/login` — Login
* `POST /auth/logout` — Logout
* `POST /auth/refresh-token` — Refresh token
* `POST /auth/introspect` — Validate token
* `POST /auth/verify-email` — Verify email
* `POST /auth/forgot-password` — Request password reset
* `POST /auth/reset-password` — Reset password

---

### 📍 Address

* `GET /addresses` — Get addresses
* `GET /addresses/provinces` — Get provinces
* `POST /addresses/createList` — Bulk create addresses

---

### 👁 Job Views

* `GET /job-views/top` — Get most viewed jobs

---

### 📁 Files

* `GET /files/cv/{filename}` — View CV
* `GET /files/cv/{filename}/download` — Download CV

---

### 📊 Dashboard

* `GET /dashboard` — Get overview dashboard
* `GET /dashboard/statistics` — Get statistics
* `GET /dashboard/jobs` — Job statistics
* `GET /dashboard/industries` — Industry statistics
* `GET /dashboard/companies` — Company statistics
* `GET /dashboard/applications` — Application statistics

---

### 💬 Conversations

* `GET /conversations` — Get conversations
* `GET /conversations/{conversationId}` — Get conversation detail
* `GET /conversations/with/{receiverId}` — Get conversation with a user
* `GET /conversations/search` — Search conversations



---
## ⚡ Real-time Messaging (WebSocket)

The system supports **real-time communication** using **WebSocket (STOMP protocol)**.

### 🔌 Connection

* Endpoint: `/ws`
* Protocol: STOMP over WebSocket (SockJS supported)

---

### 📤 Client → Server (Send)

| Destination                | Description           |
| -------------------------- | --------------------- |
| `/app/chat.send`           | Send a message        |
| `/app/chat.typing`         | Send typing indicator |
| `/app/chat.read`           | Mark messages as read |
| `/app/user.online.request` | Request online users  |

---

### 📥 Server → Client (Receive)

#### 💬 Private Messages

* `/user/queue/messages` — Receive new messages
* `/user/queue/typing` — Receive typing indicator
* `/user/queue/user-status-init` — Initial online users list

#### 📢 Public Topics

* `/topic/conversation.{conversationId}` — Read receipt updates

---

### 🟢 User Presence (Online/Offline)

* Online users stored in **Redis**
* Key pattern:

  * `ws:user:{userId}` → online status
  * `ws:lastSeen:{userId}` → last seen timestamp

---

### 💡 Features

* Real-time chat (1-1 messaging)
* Typing indicator
* Read receipts
* Online/offline tracking
* File messaging (via S3)


## 🎬 Demo

<div align="center">

[![BKJob Demo Video](https://img.shields.io/badge/▶_Xem_Demo-Google_Drive-4285F4?style=for-the-badge&logo=googledrive&logoColor=white)](https://drive.google.com/file/d/1HsUuQUC2Rv0FCo01XjD0tBEtNhIiCmwv/view?usp=sharing)

> 📹 Click vào badge trên để xem video demo đầy đủ trên Google Drive.

</div>

---

## ✅ Tính năng

### 👤 Job Seeker

| Feature                  | Description                                                                |
| ------------------------ | -------------------------------------------------------------------------- |
| 🔐 Authentication        | Register / Login via Email, Google, GitHub, Facebook; Forgot password      |
| 👤 Profile               | Create, view, and update personal profile                                  |
| 🔍 Job Search            | Search jobs by keywords, location, industry, salary, and experience        |
| 📨 Applications          | Apply for jobs and track application status                                |
| 🔖 Saved Jobs            | Save favorite jobs                                                         |
| 🤖 Smart Recommendations | Receive job recommendations based on profile, search history, and activity |
| 🔔 Notifications         | Receive application result notifications (accepted / rejected)             |
| 🚩 Reports               | Report job seekers, recruiters, or job postings that violate policies      |

---

### 🏢 Recruiter

| Feature                 | Description                                                           |
| ----------------------- | --------------------------------------------------------------------- |
| 🔐 Authentication       | Register / Login via Email, Google, GitHub, Facebook; Forgot password |
| 🏢 Company Profile      | Create, view, and update company profile                              |
| 📝 Job Posting          | Create job postings with detailed descriptions                        |
| 👥 Candidate Management | View, filter, and search candidates who applied                       |
| ✅ Application Review    | Accept or reject candidates                                           |
| 🔎 Candidate Search     | Actively search for suitable job seekers based on criteria            |
| 🚩 Reports              | Report job seekers, recruiters, or job postings that violate policies |

---

### 🛡️ Admin

| Feature            | Description                                            |
| ------------------ | ------------------------------------------------------ |
| ⚙️ User Management | Deactivate or update job seekers, recruiters, and jobs |
| 📋 Report Handling | View and process user reports                          |
| ↩️ Action Restore  | Restore previously performed actions                   |

---

### ⚙️ System

| Feature                    | Description                                                      |
| -------------------------- | ---------------------------------------------------------------- |
| 🤖 AI Recommendations      | Recommend jobs to job seekers and candidates to recruiters       |
| 🎯 Matching Score          | Evaluate compatibility based on skills, experience, and location |
| 🔔 Real-time Notifications | Instant notifications via WebSocket                              |
| 📧 Email Notifications     | Send automated emails to users                                   |
| 🔒 Security                | Encrypt sensitive data and enforce access control                |
| 📊 Analytics               | Track applications and job statistics by month/year              |

---
## 💡 Why BKJob?

This project demonstrates the ability to build a production-ready backend system with:

- Scalable architecture
- Real-time communication
- Distributed systems (Kafka, Redis)
- Search optimization (Elasticsearch)

---

## 🤝 Contribution

Pull requests are always welcome! Please open an issue before making major changes to discuss with the team.

---

<div align="center">

Made with 💙 by **BKJob Team**

*Integration Project · Software Technology L02 · Team 01 · 2025*

</div>