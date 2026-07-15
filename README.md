# KhoaHD19 — Project Resource Allocation Management System

Hệ thống quản lý phân bổ nhân sự cho công ty outsourcing: quản lý nhân viên, dự án, phân bổ allocation, theo dõi workload, báo cáo utilization và AI gợi ý resource.

## Tech Stack

| Layer    | Technology |
|----------|-----------|
| Backend  | Java 17, Spring Boot 3.5, Spring Data JPA (code-first), Bean Validation, springdoc OpenAPI (Swagger) |
| Database | PostgreSQL 16 |
| Frontend | React 18 + Vite, React Router |
| Build    | Maven, npm |
| Bonus    | Unit Test (JUnit 5 + Mockito), Swagger UI, Docker / docker-compose, AI Assistant |

## Cấu trúc thư mục

```
KhoaHD19/
├── backend/          # Spring Boot REST API (code-first JPA)
│   └── src/main/java/com/khoahd19/ram/
│       ├── controller/   # REST controllers
│       ├── service/      # Business logic (allocation rules, reports, AI)
│       ├── repository/   # Spring Data JPA repositories
│       ├── entity/       # JPA entities (DB generated from these)
│       ├── dto/          # Request/response records + validation
│       ├── exception/    # Custom exceptions + GlobalExceptionHandler
│       └── config/       # CORS, OpenAPI config
├── frontend/         # React SPA (Employees, Projects, Allocations, Reports, AI)
├── sql/schema.sql    # SQL script tạo bảng + sample data (deliverable)
├── postman/          # Postman collection
└── docker-compose.yml
```

## Chạy ứng dụng

### Cách 1: Docker (nhanh nhất)

```bash
docker compose up --build
```

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

### Cách 2: Chạy local (dev)

**1. PostgreSQL** — cần database `khoahd19` (user/pass mặc định `postgres`/`postgres`), hoặc chạy nhanh bằng Docker:

```bash
docker compose up -d db
```

**2. Backend** (cổng 8080):

```bash
cd backend
mvn spring-boot:run
```

> Code-first: Hibernate (`ddl-auto: update`) tự tạo bảng từ các `@Entity` khi khởi động — không cần chạy SQL script. File `sql/schema.sql` là script tham khảo + sample data.

Cấu hình DB qua biến môi trường: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

**3. Frontend** (cổng 5173, tự proxy API sang 8080):

```bash
cd frontend
npm install
npm run dev
```

## Business Rules

1. **Allocation percent**: `0 < allocation <= 100` (Bean Validation `@Min(1)` `@Max(100)` + service check).
2. **Tổng allocation của một nhân viên ≤ 100%** — vượt quá sẽ bị reject với message `"Employee allocation exceeds 100%"` (HTTP 400). Khi update, allocation đang sửa được loại trừ khỏi tổng.
3. **Không được allocate vào dự án `COMPLETED`** (HTTP 400).

## API Endpoints

| Method | Path | Mô tả |
|--------|------|-------|
| POST   | `/employees` | Tạo nhân viên |
| GET    | `/employees` | Danh sách nhân viên |
| GET    | `/employees/{id}` | Chi tiết nhân viên |
| GET    | `/employees/{id}/workload` | Workload (totalAllocation + available) |
| POST   | `/projects` | Tạo dự án |
| GET    | `/projects` | Danh sách dự án |
| GET    | `/projects/{id}` | Chi tiết dự án |
| POST   | `/allocations` | Tạo allocation (validate 3 business rules) |
| GET    | `/allocations` | Danh sách allocation |
| GET    | `/allocations/{id}` | Chi tiết allocation |
| PUT    | `/allocations/{id}` | Cập nhật allocation |
| DELETE | `/allocations/{id}` | Xóa allocation |
| GET    | `/reports/utilization` | 4.1 Employee Utilization Report |
| GET    | `/reports/available` | 4.2 Available Resource Report (< 100%) |
| GET    | `/reports/overloaded` | 4.3 Overloaded Employee Report (> 90%) |
| POST   | `/ai/recommendation` | AI Resource Recommendation |
| POST   | `/ai/risk-detection` | AI Risk Detection |

Swagger UI đầy đủ tại `http://localhost:8080/swagger-ui.html`.

### Ví dụ: Create Allocation

```http
POST /allocations
Content-Type: application/json

{
  "employeeId": 1,
  "projectId": 2,
  "allocationPercent": 50,
  "roleInProject": "Backend Developer"
}
```

Nếu tổng vượt 100%:

```json
{
  "message": "Employee allocation exceeds 100%",
  "status": 400,
  "timestamp": "2026-07-16T10:00:00"
}
```

## AI Features

- `POST /ai/recommendation` — ví dụ query: `"Tìm Java Developer còn tối thiểu 50% available."` → trả về danh sách nhân sự phù hợp còn availability.
- `POST /ai/risk-detection` — ví dụ query: `"Sprint tới cần thêm 2 Java Developer."` → phân tích capacity của team và cảnh báo rủi ro.

AI service dùng heuristic parsing (offline, không cần API key) trên dữ liệu allocation thực; có thể thay thế bằng LLM API (Claude/OpenAI) mà không đổi contract.

## Unit Test

```bash
cd backend
mvn test
```

`AllocationServiceTest` (JUnit 5 + Mockito) cover: tạo allocation hợp lệ, reject vượt 100%, chấp nhận đúng 100%, reject dự án COMPLETED, employee/project không tồn tại, update loại trừ chính allocation đang sửa.

## Postman

Import file `postman/KhoaHD19.postman_collection.json` (biến `baseUrl` mặc định `http://localhost:8080`).
