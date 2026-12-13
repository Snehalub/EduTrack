# EduTrack – Student Management Portal

[![Java](https://img.shields.io/badge/Java-24-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/24/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.0-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-47A248?logo=mongodb&logoColor=white)](https://www.mongodb.com/atlas)
[![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![Render](https://img.shields.io/badge/Deployed%20on-Render-46E3B7?logo=render&logoColor=black)](https://edutrack-quyi.onrender.com/HealthCheck)

A cloud-deployed, **backend-only REST API** built with **Java 24**, **Spring Boot 3.5.0**, and **Spring Data MongoDB** for managing academic batches and student enrollments, containerized with **Docker** and hosted on **Render** with **MongoDB Atlas**.

- **GitHub Repository:** [https://github.com/Snehalub/EduTrack](https://github.com/Snehalub/EduTrack)
- **Live Backend URL:** [https://edutrack-quyi.onrender.com](https://edutrack-quyi.onrender.com)
- **Health Check Endpoint:** [https://edutrack-quyi.onrender.com/HealthCheck](https://edutrack-quyi.onrender.com/HealthCheck)

---

## Table of Contents

- [About the Project](#about-the-project)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Application Workflow](#application-workflow)
- [Deployment Architecture](#deployment-architecture)
- [Project Structure](#project-structure)
- [API Documentation](#api-documentation)
- [Database Design](#database-design)
- [Local Setup](#local-setup)
- [Deployment](#deployment)
- [Future Enhancements](#future-enhancements)
- [Author](#author)

---

## About the Project

**EduTrack** (configured in Spring Boot as `MarvellousPortal`) is a backend-only RESTful web service designed to manage training batches and student records. It exposes clean JSON HTTP endpoints using Spring MVC `ResponseEntity` wrappers and persists records in MongoDB via Spring Data MongoDB repositories.

There is no frontend UI or authentication layer in this repository; the service is intended to be consumed by API clients such as **Postman**, `curl`, or a separate frontend application.

---

## Features

- **Batch Management:** Create, list, retrieve by ID, partially update, and delete training batches (`BatchDetails` collection).
- **Student Management:** Create, list, retrieve by ID, partially update, and delete student records (`StudentDetails` collection).
- **Referential Check on Enrollment:** Creating a student or changing a student's `batchId` verifies that the referenced batch exists in MongoDB before saving.
- **Input Validation for Students:** Validates required fields (`name`, `email`, `phone`, `batchId`) on creation and rejects blank field updates with descriptive `400 Bad Request` responses.
- **ObjectId JSON Serialization:** Automatically serializes MongoDB `ObjectId` fields (`id`, `batchId`) as clean hexadecimal strings in JSON responses.
- **Health Check Endpoint:** Dedicated `/HealthCheck` endpoint to verify service availability in cloud deployments.
- **Containerized Cloud Deployment:** Multi-stage Docker build deployed on Render and backed by MongoDB Atlas via environment variables.

---

## Technology Stack

| Technology | Purpose in EduTrack |
| :--- | :--- |
| **Java 24** | Core programming language and runtime (`eclipse-temurin:24-jdk` / `24-jre`). |
| **Spring Boot 3.5.0** | Application framework (`spring-boot-starter-web`, auto-configuration, embedded server). |
| **Spring Data MongoDB** | Object-document mapping (`@Document`) and repository abstraction (`MongoRepository`). |
| **Lombok 1.18.38** | Compile-time `@Getter` and `@Setter` boilerplate reduction for entity classes. |
| **MongoDB Atlas** | Managed cloud NoSQL database storing `BatchDetails` and `StudentDetails` collections. |
| **Maven & Maven Wrapper** | Dependency management and reproducible builds (`mvnw` / `mvnw.cmd`). |
| **Docker** | Multi-stage containerization packaging the Spring Boot JAR into a minimal JRE image. |
| **Render** | Cloud hosting platform running the Docker container and injecting environment variables. |
| **Postman** | API testing and endpoint verification during development and deployment. |
| **GitHub** | Source control hosting and deployment integration with Render. |

---

## System Architecture

EduTrack follows a layered Spring Boot architecture separating HTTP request handling, business operations, and MongoDB persistence.

```mermaid
flowchart LR
    Client["Client / Postman"] --> BatchCtrl["BatchEntryController (/batches)"]
    Client --> StudentCtrl["StudentEntryController (/students)"]
    Client --> HealthCtrl["HealthCheck (/HealthCheck)"]

    BatchCtrl --> BatchSvc["BatchEntryService"]
    StudentCtrl --> StudentSvc["StudentEntryService"]
    StudentCtrl --> BatchSvc

    BatchSvc --> BatchRepo["BatchEntryRepository"]
    StudentSvc --> StudentRepo["StudentEntryRepository"]

    BatchRepo --> MongoDB[("MongoDB Atlas")]
    StudentRepo --> MongoDB
```

---

## Application Workflow

The sequence diagram below illustrates how a `POST /students` request flows through validation, batch verification, persistence in MongoDB, and response serialization:

```mermaid
sequenceDiagram
    actor Client as Client / Postman
    participant Controller as StudentEntryController
    participant BatchSvc as BatchEntryService
    participant StudentSvc as StudentEntryService
    participant Repo as MongoRepository
    database Mongo as MongoDB Atlas

    Client->>Controller: POST /students (JSON payload)
    Controller->>Controller: validateCreateFields(myentry)
    alt Missing or blank field
        Controller-->>Client: 400 Bad Request (error message)
    else Valid fields
        Controller->>BatchSvc: findById(batchId)
        BatchSvc->>Repo: findById(batchId)
        Repo->>Mongo: Query BatchDetails
        Mongo-->>Repo: Optional BatchEntry
        Repo-->>BatchSvc: Optional BatchEntry
        BatchSvc-->>Controller: Optional BatchEntry
        alt Batch not found
            Controller-->>Client: 404 Not Found ("Batch not found for id: ...")
        else Batch exists
            Controller->>StudentSvc: saveEntry(myentry)
            StudentSvc->>Repo: save(myentry)
            Repo->>Mongo: Insert into StudentDetails
            Mongo-->>Repo: Saved document with ObjectId
            Repo-->>StudentSvc: Saved StudentEntry
            StudentSvc-->>Controller: Done
            Controller-->>Client: 201 Created (StudentEntry JSON)
        end
    end
```

---

## Deployment Architecture

Render builds the Docker image directly from the GitHub repository using the multi-stage [Dockerfile](Dockerfile) and runs the containerized Spring Boot application connected to MongoDB Atlas.

```mermaid
flowchart LR
    Dev["Developer"] -->|git push| GitHub["GitHub Repository"]
    GitHub -->|Docker build trigger| Render["Render Web Service"]
    subgraph RenderContainer["Docker Container (eclipse-temurin:24-jre)"]
        App["Spring Boot App (app.jar)"]
    end
    Render --> RenderContainer
    App -->|"MONGODB_URI (TLS)"| Atlas[("MongoDB Atlas")]
    Client["Client / Postman"] -->|"HTTPS requests"| Render
```

---

## Project Structure

```text
EduTrack/
├── .mvn/wrapper/
│   └── maven-wrapper.properties        # Maven 3.9.10 wrapper distribution config
├── src/
│   ├── main/
│   │   ├── java/com/marvellous/MarvellousPortal/
│   │   │   ├── controller/
│   │   │   │   ├── BatchEntryController.java     # REST endpoints for /batches
│   │   │   │   ├── StudentEntryController.java   # REST endpoints for /students
│   │   │   │   └── HealthCheck.java              # REST endpoint for /HealthCheck
│   │   │   ├── Entity/
│   │   │   │   ├── BatchEntry.java               # MongoDB document for BatchDetails
│   │   │   │   └── StudentEntry.java             # MongoDB document for StudentDetails
│   │   │   ├── Repository/
│   │   │   │   ├── BatchEntryRepository.java     # MongoRepository for BatchEntry
│   │   │   │   └── StudentEntryRepository.java   # MongoRepository for StudentEntry
│   │   │   ├── service/
│   │   │   │   ├── BatchEntryService.java        # CRUD operations for batches
│   │   │   │   └── StudentEntryService.java      # CRUD operations for students
│   │   │   └── MarvellousPortalApplication.java  # Spring Boot entry point
│   │   └── resources/
│   │       └── application.properties            # App name, MONGODB_URI, PORT config
│   └── test/
│       └── java/com/marvellous/MarvellousPortal/
│           └── MarvellousPortalApplicationTests.java
├── .dockerignore                       # Excludes target/, .git/, IDE files from Docker build
├── .gitattributes                      # Line-ending rules for mvnw and mvnw.cmd
├── .gitignore                          # Excludes build outputs, IDE files, and .env files
├── Dockerfile                          # Multi-stage Java 24 JDK build + JRE runtime image
├── mvnw                                # Unix Maven Wrapper script
├── mvnw.cmd                            # Windows Maven Wrapper script
└── pom.xml                             # Maven dependencies and Spring Boot 3.5.0 config
```

---

## API Documentation

**Base URL (Live):** `https://edutrack-quyi.onrender.com`  
**Base URL (Local):** `http://localhost:8080`

> **Note:** MongoDB `ObjectId` values (`{myid}`, `id`, `batchId`) are 24-character hexadecimal strings (for example, `6750a1b2c3d4e5f60718293a`). Passing a non-hex ID string causes Spring MVC type conversion to fail with `400 Bad Request`.

### Endpoint Overview

| Resource | Method | Endpoint | Purpose | Success Status |
| :--- | :--- | :--- | :--- | :--- |
| Health | `GET` | `/HealthCheck` | Verify service is running | `200 OK` |
| Batches | `GET` | `/batches` | Retrieve all batches | `200 OK` |
| Batches | `POST` | `/batches` | Create a new batch | `201 Created` |
| Batches | `GET` | `/batches/id/{myid}` | Retrieve a batch by ID | `200 OK` |
| Batches | `PUT` | `/batches/id/{myid}` | Update an existing batch | `200 OK` |
| Batches | `DELETE` | `/batches/id/{myid}` | Delete a batch by ID | `204 No Content` |
| Students | `GET` | `/students` | Retrieve all students | `200 OK` |
| Students | `POST` | `/students` | Create a new student | `201 Created` |
| Students | `GET` | `/students/id/{myid}` | Retrieve a student by ID | `200 OK` |
| Students | `PUT` | `/students/id/{myid}` | Update an existing student | `200 OK` |
| Students | `DELETE` | `/students/id/{myid}` | Delete a student by ID | `204 No Content` |

---

### Health Check

#### `GET /HealthCheck`
Checks whether the application is running and reachable.

- **Response (`200 OK`, `text/plain`):**
```text
Everything is OK
```

---

### Batch APIs (`/batches`)

<details>
<summary><strong>1. Get All Batches — <code>GET /batches</code></strong></summary>

Retrieves all batch documents from the `BatchDetails` collection (returns `[]` if empty).

- **Response (`200 OK`, `application/json`):**
```json
[
  {
    "id": "6750a1b2c3d4e5f60718293a",
    "name": "PPA",
    "fees": 21000
  }
]
```

</details>

<details>
<summary><strong>2. Create a Batch — <code>POST /batches</code></strong></summary>

Creates a new batch document.

- **Request Body (`application/json`):**
```json
{
  "name": "PPA",
  "fees": 21000
}
```

- **Success Response (`201 Created`, `application/json`):**
```json
{
  "id": "6750a1b2c3d4e5f60718293a",
  "name": "PPA",
  "fees": 21000
}
```

- **Error Response:** `400 Bad Request` (empty body) if request parsing or persistence throws an exception.

</details>

<details>
<summary><strong>3. Get Batch by ID — <code>GET /batches/id/{myid}</code></strong></summary>

Retrieves a single batch by its MongoDB `ObjectId`.

- **Success Response (`200 OK`, `application/json`):**
```json
{
  "id": "6750a1b2c3d4e5f60718293a",
  "name": "PPA",
  "fees": 21000
}
```

- **Error Response:** `404 Not Found` (empty body) if no batch matches `{myid}`.

</details>

<details>
<summary><strong>4. Update Batch by ID — <code>PUT /batches/id/{myid}</code></strong></summary>

Updates `name` and/or `fees` for an existing batch (only non-null fields are overwritten).

- **Request Body (`application/json`):**
```json
{
  "name": "PPA Advanced",
  "fees": 23000
}
```

- **Success Response (`200 OK`, `application/json`):**
```json
{
  "id": "6750a1b2c3d4e5f60718293a",
  "name": "PPA Advanced",
  "fees": 23000
}
```

- **Error Response:** `404 Not Found` (empty body) if no batch matches `{myid}`.

</details>

<details>
<summary><strong>5. Delete Batch by ID — <code>DELETE /batches/id/{myid}</code></strong></summary>

Deletes an existing batch by its MongoDB `ObjectId`.

- **Success Response:** `204 No Content` (empty body).
- **Error Response:** `404 Not Found` (empty body) if no batch matches `{myid}`.

</details>

---

### Student APIs (`/students`)

<details>
<summary><strong>1. Get All Students — <code>GET /students</code></strong></summary>

Retrieves all student documents from the `StudentDetails` collection (returns `[]` if empty).

- **Response (`200 OK`, `application/json`):**
```json
[
  {
    "id": "6750b2c3d4e5f60718293b4c",
    "name": "Aarav Sharma",
    "email": "aarav.sharma@example.com",
    "phone": "9876543210",
    "batchId": "6750a1b2c3d4e5f60718293a"
  }
]
```

</details>

<details>
<summary><strong>2. Create a Student — <code>POST /students</code></strong></summary>

Creates a new student after verifying required fields and confirming that `batchId` exists in `BatchDetails`.

- **Request Body (`application/json`):**
```json
{
  "name": "Aarav Sharma",
  "email": "aarav.sharma@example.com",
  "phone": "9876543210",
  "batchId": "6750a1b2c3d4e5f60718293a"
}
```

- **Success Response (`201 Created`, `application/json`):**
```json
{
  "id": "6750b2c3d4e5f60718293b4c",
  "name": "Aarav Sharma",
  "email": "aarav.sharma@example.com",
  "phone": "9876543210",
  "batchId": "6750a1b2c3d4e5f60718293a"
}
```

- **Error Responses:**
  - `400 Bad Request` (`text/plain`): `"Request body is required"`, `"Student name is required"`, `"Student email is required"`, `"Student phone is required"`, or `"batchId is required"`.
  - `404 Not Found` (`text/plain`): `"Batch not found for id: <batchId>"` if no matching batch exists.

</details>

<details>
<summary><strong>3. Get Student by ID — <code>GET /students/id/{myid}</code></strong></summary>

Retrieves a single student by their MongoDB `ObjectId`.

- **Success Response (`200 OK`, `application/json`):**
```json
{
  "id": "6750b2c3d4e5f60718293b4c",
  "name": "Aarav Sharma",
  "email": "aarav.sharma@example.com",
  "phone": "9876543210",
  "batchId": "6750a1b2c3d4e5f60718293a"
}
```

- **Error Response:** `404 Not Found` (`text/plain`): `"Student not found for id: <myid>"`.

</details>

<details>
<summary><strong>4. Update Student by ID — <code>PUT /students/id/{myid}</code></strong></summary>

Partially updates a student's `name`, `email`, `phone`, and/or `batchId`. Only non-null fields in the request body are updated. If `batchId` is included, the target batch must exist.

- **Request Body (`application/json`):**
```json
{
  "email": "aarav.updated@example.com",
  "phone": "9123456780"
}
```

- **Success Response (`200 OK`, `application/json`):**
```json
{
  "id": "6750b2c3d4e5f60718293b4c",
  "name": "Aarav Sharma",
  "email": "aarav.updated@example.com",
  "phone": "9123456780",
  "batchId": "6750a1b2c3d4e5f60718293a"
}
```

- **Error Responses:**
  - `400 Bad Request` (`text/plain`): `"Request body is required"`, `"Student name cannot be blank"`, `"Student email cannot be blank"`, or `"Student phone cannot be blank"`.
  - `404 Not Found` (`text/plain`): `"Student not found for id: <myid>"` or `"Batch not found for id: <batchId>"`.

</details>

<details>
<summary><strong>5. Delete Student by ID — <code>DELETE /students/id/{myid}</code></strong></summary>

Deletes an existing student by their MongoDB `ObjectId`.

- **Success Response:** `204 No Content` (empty body).
- **Error Response:** `404 Not Found` (`text/plain`): `"Student not found for id: <myid>"`.

</details>

---

## Database Design

EduTrack uses MongoDB (defaulting locally to the `MarvellousFullStack` database, or the database specified in `MONGODB_URI` on Render/MongoDB Atlas) with two collections:

- **`BatchDetails`** (mapped by `BatchEntry`)
- **`StudentDetails`** (mapped by `StudentEntry`)

```mermaid
erDiagram
    BatchDetails {
        ObjectId id PK
        String name
        Integer fees
    }

    StudentDetails {
        ObjectId id PK
        String name
        String email
        String phone
        ObjectId batchId FK
    }

    BatchDetails ||--o{ StudentDetails : "referenced by batchId"
```

### Entity Fields

| Collection | Class | Field | Java Type | Serialization / Notes |
| :--- | :--- | :--- | :--- | :--- |
| `BatchDetails` | `BatchEntry` | `id` | `ObjectId` | Serialized as hex `String` via `ToStringSerializer` |
| `BatchDetails` | `BatchEntry` | `name` | `String` | Batch name |
| `BatchDetails` | `BatchEntry` | `fees` | `Integer` | Batch fee amount |
| `StudentDetails` | `StudentEntry` | `id` | `ObjectId` | Serialized as hex `String` via `ToStringSerializer` |
| `StudentDetails` | `StudentEntry` | `name` | `String` | Required, non-blank on create |
| `StudentDetails` | `StudentEntry` | `email` | `String` | Required, non-blank on create |
| `StudentDetails` | `StudentEntry` | `phone` | `String` | Required, non-blank on create |
| `StudentDetails` | `StudentEntry` | `batchId` | `ObjectId` | Serialized as hex `String`; validated against `BatchDetails` |

---

## Local Setup

### Prerequisites

- **Java 24 JDK** installed and configured in `PATH` / `JAVA_HOME`
- **MongoDB** running locally on port `27017` (or a MongoDB Atlas cluster URI)
- **Git** and **Postman** (optional, for API testing)

### 1. Clone the Repository

```bash
git clone https://github.com/Snehalub/EduTrack.git
cd EduTrack
```

### 2. Configure MongoDB

[application.properties](src/main/resources/application.properties) reads `MONGODB_URI` and `PORT` from environment variables with local defaults:

```properties
spring.application.name=MarvellousPortal

spring.data.mongodb.uri=${MONGODB_URI:mongodb://localhost:27017/MarvellousFullStack}

server.port=${PORT:8080}
```

- **Using local MongoDB:** Start your local MongoDB server on `localhost:27017`. No extra environment variable is required.
- **Using MongoDB Atlas:** Set the `MONGODB_URI` environment variable in your shell before running (never commit credentials to the repository):

  **Windows (PowerShell):**
  ```powershell
  $env:MONGODB_URI="mongodb+srv://<username>:<password>@<cluster-url>/<database>"
  ```

  **macOS / Linux:**
  ```bash
  export MONGODB_URI="mongodb+srv://<username>:<password>@<cluster-url>/<database>"
  ```

### 3. Run the Application Using Maven Wrapper

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
chmod +x mvnw
./mvnw spring-boot:run
```

Or build the executable JAR and run it:
```bash
./mvnw clean package -DskipTests
java -jar target/MarvellousPortal-0.0.1-SNAPSHOT.jar
```

### 4. Test Using Postman

1. Send `GET http://localhost:8080/HealthCheck` → Expect `200 OK` with `"Everything is OK"`.
2. Send `POST http://localhost:8080/batches` with JSON `{"name": "PPA", "fees": 21000}` → Copy the returned `id`.
3. Send `POST http://localhost:8080/students` with JSON containing `"batchId": "<copied-batch-id>"` → Expect `201 Created`.
4. Test `GET`, `PUT`, and `DELETE` endpoints on `/batches` and `/students`.

---

## Deployment

EduTrack is deployed on **Render** using Docker and connected to **MongoDB Atlas**:

- **Live Base URL:** [https://edutrack-quyi.onrender.com](https://edutrack-quyi.onrender.com)
- **Health Check URL:** [https://edutrack-quyi.onrender.com/HealthCheck](https://edutrack-quyi.onrender.com/HealthCheck)

### How Deployment Works

1. **Docker Build (`Dockerfile`):**
   - **Build stage (`eclipse-temurin:24-jdk`):** Copies `.mvn/`, `mvnw`, `pom.xml`, and `src/`, normalizes line endings on `mvnw`, and builds the Spring Boot fat JAR via `./mvnw clean package -DskipTests -B`.
   - **Runtime stage (`eclipse-temurin:24-jre`):** Copies the compiled JAR as `app.jar`, exposes port `8080`, and starts the app with `java -jar app.jar`.
2. **Environment Configuration on Render:**
   - `MONGODB_URI` is configured securely in Render's environment variable settings to point to MongoDB Atlas (never hardcoded in source files).
   - `PORT` is provided by Render at runtime and picked up by `server.port=${PORT:8080}`.

> **Note:** On Render's free tier, the service may spin down after inactivity, so the first request after idle time can take a few seconds while the container wakes up.

---

## Future Enhancements

The following improvements are **not yet implemented** and are planned as future work:

- **Authentication & Authorization:** Add Spring Security with JWT or OAuth2 to protect administrative endpoints.
- **Stronger Bean Validation:** Add `@NotBlank`, `@Email`, `@Pattern`, and `@Positive` annotations on request DTOs with a global `@ControllerAdvice` exception handler.
- **Cascade / Referential Guards on Batch Deletion:** Prevent deleting a batch that still has enrolled students, or handle orphaned `batchId` references explicitly.
- **Pagination, Sorting & Filtering:** Support `Pageable` queries and search filters (e.g., find students by `batchId` or name).
- **OpenAPI / Swagger Documentation:** Integrate `springdoc-openapi` for interactive Swagger UI documentation.
- **Expanded Automated Tests:** Add unit tests (Mockito) and integration tests (Testcontainers for MongoDB) covering controller endpoints.
- **Frontend Integration:** Build a web client (e.g., React or Angular) consuming this REST API.

---

## Author

**Snehal**  
GitHub: [@Snehalub](https://github.com/Snehalub)  
Project Repository: [https://github.com/Snehalub/EduTrack](https://github.com/Snehalub/EduTrack)
