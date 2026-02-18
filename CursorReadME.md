# emp_RestfulAPI_React_SpringBoot_Docker — 프로젝트 구조 및 가이드

<!-- 문서 목적: 신규 합류자/본인 참고용으로 전체 구조, 로컬/도커 실행 방법을 한곳에서 파악할 수 있도록 함 -->

직원(Employee) CRUD REST API + React(Next.js) 프론트엔드 + Spring Boot 백엔드 + PostgreSQL 기반 풀스택 프로젝트의 **구조 설계**, **로컬 실행**, **도커 실행** 가이드입니다.

---

## 목차

1. [전체 아키텍처](#1-전체-아키텍처)
2. [프로젝트 디렉터리 구조](#2-프로젝트-디렉터리-구조)
3. [Frontend 구조](#3-frontend-구조)
4. [Backend 구조](#4-backend-구조)
5. [DB 구조](#5-db-구조)
6. [로컬 개발 환경 설정](#6-로컬-개발-환경-설정)
7. [도커 환경 설정](#7-도커-환경-설정)
8. [API 명세](#8-api-명세)
9. [환경 변수 정리](#9-환경-변수-정리)

---

## 1. 전체 아키텍처

<!-- 도커 compose 기준 흐름: 사용자 → Nginx(80) → 경로에 따라 frontend/backend 분기 → backend만 DB 접근 -->

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           사용자 (Browser)                               │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│  Nginx (Reverse Proxy)  —  포트 80                                        │
│  /        → frontend:3000   │   /api/  → backend:8080                     │
└─────────────────────────────────────────────────────────────────────────┘
           │                                        │
           ▼                                        ▼
┌──────────────────────┐              ┌──────────────────────┐
│  Frontend (Next.js)  │              │  Backend (Spring Boot)│
│  포트 3000 (내부)     │   /api/*     │  포트 8080 (내부)      │
│  React 19, Redux TK  │ ────────────►│  JPA, Security, REST  │
└──────────────────────┘              └──────────────────────┘
                                                  │
                                                  ▼
                                       ┌──────────────────────┐
                                       │  PostgreSQL (DB)     │
                                       │  포트 5432           │
                                       │  볼륨: postgres_data  │
                                       └──────────────────────┘
```

- **로컬**: 각각 `frontend`, `backend`, `db`를 개별 실행하거나, DB만 Docker로 띄우고 나머지는 로컬 실행.
- **도커**: `docker compose`로 `db` → `backend` → `frontend` → `nginx` 순서로 올리고, Nginx가 80 포트로 통합 제공.

---

## 2. 프로젝트 디렉터리 구조

<!-- 루트는 compose/nginx 설정, frontend·backend는 각각 단일 앱 단위로 구성됨 -->

```
emp_RestfulAPI_React_SpringBoot_Docker/
├── .env.example          # 환경 변수 예시 (복사 후 .env 사용)
├── .gitignore
├── CursorReadME.md       # 본 문서
├── README.md
├── docker-compose.yml    # DB, Backend, Frontend, Nginx 서비스 정의
├── nginx.conf            # Nginx 리버스 프록시 설정
│
├── frontend/             # Next.js 16 + React 19 + TypeScript
│   ├── Dockerfile
│   ├── package.json
│   ├── next.config.ts
│   ├── public/
│   ├── server/           # (선택) json-server 등 로컬 목업
│   │   ├── db.json
│   │   └── routes.json
│   └── src/
│       ├── app/          # App Router (page, layout, globals.css)
│       ├── components/   # UI 컴포넌트
│       ├── redux/        # store, slice, API (RTK + axios)
│       └── types/        # TypeScript 타입
│
└── backend/              # Spring Boot 4.x + Java 17
    ├── Dockerfile
    ├── build.gradle
    ├── settings.gradle
    ├── gradlew, gradlew.bat
    ├── gradle/
    └── src/
        ├── main/
        │   ├── java/com/emp/demo/
        │   │   ├── DemoApplication.java
        │   │   ├── config/      # Security, CORS
        │   │   ├── domain/      # JPA Entity
        │   │   ├── dto/         # Request/Response
        │   │   ├── repository/  # JPA Repository
        │   │   ├── service/     # 비즈니스 로직
        │   │   └── web/        # REST Controller
        │   └── resources/
        │       └── application.properties
        └── test/
```

---

## 3. Frontend 구조

<!-- Next.js App Router 사용, API 호출은 Redux Toolkit + axios로 /api/emp 통일 -->

### 3.1 기술 스택

| 구분 | 기술 |
|------|------|
| 프레임워크 | Next.js 16 (App Router) |
| UI | React 19, TypeScript |
| 상태/API | Redux Toolkit, axios |
| 스타일 | styled-components, CSS Modules (page.module.css) |

### 3.2 디렉터리별 역할

| 경로 | 설명 |
|------|------|
| `src/app/` | App Router: `page.tsx`(메인), `layout.tsx`, `globals.css` |
| `src/components/` | `Main.tsx`, `EmployList.tsx`, `InforTable.tsx`, `Register.tsx`, `Update.tsx` 등 |
| `src/redux/` | `store.ts`, `empSlice.ts`, `empApi.ts` (비동기 CRUD) |
| `src/types/type.ts` | `Employee` 인터페이스 (id, name, age, job, language, pay) |

### 3.3 API 호출 방식

<!-- 프론트는 항상 상대 경로 /api/emp 사용 → 도커에선 Nginx가, 로컬에선 Next rewrites가 백엔드로 넘김 -->

- **도커/프로덕션**: Nginx가 `/api`를 backend로 프록시 → `empApi.ts`의 `API_URL = "/api/emp"` 로 요청.
- **로컬 개발**: Next.js에서 `/api`를 backend(localhost:8080)로 프록시하려면 `next.config.ts`에 `rewrites` 추가 필요 (아래 로컬 설정 참고).

### 3.4 주요 파일

- **`src/redux/empApi.ts`**: `fetchGetEmployeeInfos`, `fetchPostEmployeeInfos`, `fetchPutEmployeeInfos`, `fetchDeleteEmployeeInfos` (axios + createAsyncThunk).
- **`src/types/type.ts`**: `Employee` 타입 정의.

---

## 4. Backend 구조

<!-- Spring MVC + JPA 전형적인 3계층; Security는 CORS/CSRF 설정만 하고 인증은 permitAll -->

### 4.1 기술 스택

| 구분 | 기술 |
|------|------|
| 런타임 | Java 17 |
| 프레임워크 | Spring Boot 4.x |
| 빌드 | Gradle |
| DB 접근 | Spring Data JPA, Hibernate, PostgreSQL |
| 보안 | Spring Security (CORS 설정, CSRF 비활성화, permitAll) |

### 4.2 레이어 구조

```
Controller (web/)  →  Service (service/)  →  Repository (repository/)
       │                     │                        │
       │                     │                        └── JPA → PostgreSQL
       │                     └── DTO 변환, 유효성 검사
       └── REST 매핑: /api/emp/
```

### 4.3 패키지별 역할

| 패키지/파일 | 역할 |
|-------------|------|
| `config/SecurityConfig.java` | CORS, CSRF 비활성화, CSP, 모든 요청 permitAll |
| `domain/Employees.java` | JPA Entity (`employees` 테이블) |
| `dto/EmployeeRequest.java` | 등록/수정 요청 바디 |
| `dto/EmployeeResponse.java` | 응답 DTO |
| `repository/EmployeeRepository.java` | JpaRepository |
| `service/EmployeeService.java` | CRUD 비즈니스 로직 |
| `web/EmployeeController.java` | REST API 엔드포인트 |

### 4.4 설정 파일

- **`application.properties`**: DB URL/드라이버는 환경 변수 기반 (`DB_HOST`, `DB_PORT`, `DB_DATABASE`, `DB_USERNAME`, `DB_PASSWORD`). JPA `ddl-auto=update`, HikariCP 설정 포함.
- <!-- 로컬에서만 쓰는 값은 application-local.properties 로 오버라이드 가능 -->

---

## 5. DB 구조

<!-- 스키마는 JPA ddl-auto=update 로 자동 생성·수정되므로 별도 DDL 스크립트 없음 -->

### 5.1 사용 DB

- **PostgreSQL 15** (Alpine 이미지)
- 도커: `postgres:15-alpine`, 포트 `5432`, 볼륨 `postgres_data`로 데이터 영속화.

### 5.2 테이블: `employees`

JPA Entity `Employees`와 1:1 매핑 (Hibernate `ddl-auto=update`로 스키마 생성/갱신).

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| id | BIGSERIAL | PK, IDENTITY | 자동 증가 |
| name | VARCHAR(100) | NOT NULL | 이름 |
| age | INTEGER | NOT NULL, >= 0 | 나이 |
| job | VARCHAR(100) | NOT NULL | 직무 |
| language | VARCHAR(100) | NOT NULL | 사용 언어 |
| pay | INTEGER | NOT NULL, >= 0 | 급여 |

### 5.3 로컬에서 DB만 사용할 때

- PostgreSQL을 로컬에 설치하거나, **DB만 도커로 실행**:
  - `docker run -d --name db -e POSTGRES_DB=emp -e POSTGRES_USER=user -e POSTGRES_PASSWORD=pass -p 5432:5432 postgres:15-alpine`
- Backend의 `application.properties`에서 사용하는 환경 변수를 로컬 값으로 맞추면 됨 (호스트: `localhost`).

---

## 6. 로컬 개발 환경 설정

<!-- 일상적인 개발 시 권장: DB만 Docker 또는 로컬 PG, backend/frontend는 로컬 실행으로 빠른 피드백 -->

로컬에서는 **DB → Backend → Frontend** 순서로 실행합니다. Nginx는 사용하지 않아도 됩니다.

### 6.1 DB (로컬용)

**방법 A: 로컬 PostgreSQL 설치**

- PostgreSQL 15 설치 후 DB/유저/비밀번호 생성.
- 아래 환경 변수와 동일한 값으로 설정.

**방법 B: DB만 Docker로 실행**

```powershell
# 백틱(`)은 PowerShell 줄 이어쓰기. 이미 db 컨테이너가 있으면 이름 충돌 시 --name 제거 또는 다른 이름 사용
docker run -d --name db `
  -e POSTGRES_DB=emp `
  -e POSTGRES_USER=empuser `
  -e POSTGRES_PASSWORD=emppass `
  -p 5432:5432 `
  postgres:15-alpine
```

### 6.2 Backend (로컬용)

1. 프로젝트 루트에 `.env`가 있다면 Backend 실행 시 해당 값 사용 가능.  
   또는 **환경 변수 없이** 로컬 전용 설정을 쓰려면 `application-local.properties` 생성:

```properties
# backend/src/main/resources/application-local.properties (로컬 전용)
# 주의: main의 application.properties에 spring.datasource.host 등이 있으면
# 이 파일에서 url 직접 지정 시 해당 속성과 충돌할 수 있음. 프로파일 로드 순서상 local이 우선.
spring.datasource.url=jdbc:postgresql://localhost:5432/emp
spring.datasource.username=empuser
spring.datasource.password=emppass
spring.datasource.driver-class-name=org.postgresql.Driver
```

2. 실행 시 프로파일 지정:

```powershell
cd backend
.\gradlew bootRun --args='--spring.profiles.active=local'
```

또는 IDE에서 Run Configuration에 `--spring.profiles.active=local` 추가.

3. 환경 변수로 할 경우 (프로파일 없이):

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="5432"
$env:DB_DATABASE="emp"
$env:DB_USERNAME="empuser"
$env:DB_PASSWORD="emppass"
.\gradlew bootRun
```

- Backend는 **http://localhost:8080** 에서 동작.  
- API 베이스: **http://localhost:8080/api** (예: `GET http://localhost:8080/api/emp/`).

### 6.3 Frontend (로컬용)

1. 의존성 설치 및 개발 서버 실행:

```powershell
cd frontend
npm install
npm run dev
```

2. 프론트는 **http://localhost:3000** 에서 동작.

3. **로컬에서 Backend로 API 호출**하려면 Next.js가 `/api`를 `localhost:8080`으로 넘기도록 설정:

**frontend/next.config.ts** 예시:

```typescript
import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // 로컬 dev 시 /api/* 요청을 Spring Boot 서버로 프록시 (도커 빌드 시에는 Nginx가 처리하므로 무시해도 됨)
  async rewrites() {
    return [
      { source: "/api/:path*", destination: "http://localhost:8080/api/:path*" },
    ];
  },
};

export default nextConfig;
```

- 이렇게 하면 프론트에서 `axios.get("/api/emp/")` 호출 시 Next가 `http://localhost:8080/api/emp/`로 프록시.

### 6.4 로컬 실행 요약

| 구분 | 주소 | 비고 |
|------|------|------|
| Frontend | http://localhost:3000 | `npm run dev` |
| Backend | http://localhost:8080 | `gradlew bootRun` (+ 프로파일 또는 env) |
| DB | localhost:5432 | 로컬 설치 또는 DB만 Docker |

---

## 7. 도커 환경 설정

<!-- 배포/통합 테스트용. 실제 접속은 http://localhost (80) 하나로, Nginx가 내부에서 라우팅 -->

전체 스택을 Docker Compose로 띄우면 Nginx가 80 포트로 서비스하고, 내부적으로 frontend(3000), backend(8080), db(5432)가 연결됩니다.

### 7.1 사전 준비

1. **Docker Desktop** (또는 Docker Engine + Compose) 설치.
2. 프로젝트 루트에 **`.env`** 생성 (`.env.example` 참고):

```env
# PostgreSQL 컨테이너용 (db 서비스에서 POSTGRES_* 읽음)
POSTGRES_DB=emp
POSTGRES_USER=empuser
POSTGRES_PASSWORD=emppass

# Backend가 DB 접속할 때 사용 (docker-compose가 .env를 backend 컨테이너에 전달)
# DB_HOST=db 는 Docker 내부 서비스 이름이므로 로컬에서 backend만 띄울 때는 localhost 로 변경
DB_HOST=db
DB_PORT=5432
DB_DATABASE=emp
DB_USERNAME=empuser
DB_PASSWORD=emppass
```

### 7.2 서비스 구성 (docker-compose.yml)

| 서비스 | 이미지/빌드 | 포트 (호스트) | 역할 |
|--------|-------------|----------------|------|
| db | postgres:15-alpine | 5432 | PostgreSQL, 볼륨 `postgres_data` |
| backend | build: ./backend | (내부 8080) | Spring Boot JAR |
| frontend | build: ./frontend | (내부 3000) | Next.js production |
| nginx | nginx:1.25-alpine | **80** | `/` → frontend, `/api/` → backend |

### 7.3 실행 명령

```powershell
# 프로젝트 루트에서 실행 (-d: 백그라운드, --build: 이미지 없으면 빌드)
docker compose up -d --build
```

- 최초 빌드 후 컨테이너가 백그라운드로 실행됩니다.
- 접속: **http://localhost** (Nginx 80 포트). 브라우저에서 /api/emp/ 호출 시 backend로 프록시됨.

### 7.4 유용한 명령어

```powershell
# 로그 확인 (전체, -f: 실시간 스트리밍)
docker compose logs -f

# 특정 서비스만
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f db

# 컨테이너 목록
docker ps

# 프론트만 재빌드 (캐시 없이)
docker compose build --no-cache frontend
docker compose up -d frontend

# 전체 중지 및 볼륨 제외 삭제
docker compose down

# 볼륨까지 삭제 (DB 데이터 초기화)
docker compose down -v
```

### 7.5 도커 빌드 요약

- **Backend Dockerfile**: Eclipse Temurin 17 JDK로 `gradlew clean build -x test` 후 JAR 실행. (`-x test`로 테스트 생략해 빌드 시간 단축)
- **Frontend Dockerfile**: Node 20 Alpine, `npm install` → `npm run build` → `npm start` (production 모드).
- **Nginx**: `nginx.conf`에서 `location /` → frontend:3000, `location /api/` → backend:8080.

---

## 8. API 명세

<!-- 모든 엔드포인트는 /api prefix 아래에 있음. Content-Type: application/json 권장 -->

베이스 URL:

- **로컬**: `http://localhost:8080/api`
- **도커**: `http://localhost/api` (Nginx가 `/api`를 backend로 전달)

| 메서드 | 경로 | 설명 | 요청 바디 예시 |
|--------|------|------|----------------|
| GET | /api/emp/ | 전체 직원 목록 | - |
| POST | /api/emp/ | 직원 등록 | `{ "name","age","job","language","pay" }` |
| PUT | /api/emp/{id}/ | 직원 수정 | 동일 필드 |
| DELETE | /api/emp/{id}/ | 직원 삭제 | - |

응답 예시 (단건): `{ "id", "name", "age", "job", "language", "pay" }`.

---

## 9. 환경 변수 정리

<!-- .env는 git에 올리지 말 것. .env.example만 커밋하여 팀원이 복사해 사용 -->

### 9.1 루트 `.env` (Docker Compose용)

| 변수 | 설명 | 예시 |
|------|------|------|
| POSTGRES_DB | PostgreSQL DB 이름 | emp |
| POSTGRES_USER | DB 사용자 | empuser |
| POSTGRES_PASSWORD | DB 비밀번호 | emppass |
| DB_HOST | Backend가 접속할 DB 호스트 | db (도커), localhost (로컬) |
| DB_PORT | DB 포트 | 5432 |
| DB_DATABASE | DB 이름 | emp |
| DB_USERNAME | DB 사용자 | empuser |
| DB_PASSWORD | DB 비밀번호 | emppass |

### 9.2 Backend (application.properties)

- 위 환경 변수를 그대로 참조: `spring.datasource.url=jdbc:postgresql://${spring.datasource.host}:...` 형태.
- 로컬 전용은 `application-local.properties`로 오버라이드 가능.

---

<!-- 문서 끝: Cursor/IDE에서 이 파일을 열어두고 섹션별로 참고하면 됨 -->
이 문서는 **CursorReadME.md**로, 프론트/백엔드/DB 구조와 **로컬용·도커용** 설정을 한곳에서 참고할 수 있도록 정리한 것입니다. 로컬 개발 시에는 6장을, 배포/통합 실행 시에는 7장을 우선 참고하면 됩니다.
