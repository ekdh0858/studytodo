# CLAUDE.md

This file provides guidance to Claude Code when working with this repository.

## Project Overview

**StudyTodo** — 친구와 함께하는 투두 & 공부 시간 기록 웹 서비스.
할일 관리, 진행률 공유, 공부 타이머 기능을 제공한다.

- 백엔드: Spring Boot 3 (Render.com 무료 배포, RAM 512MB 이하 유지)
- 프론트엔드: SvelteKit (Vercel 배포)
- DB: Supabase (무료 PostgreSQL)
- 인증: JWT (stateless, Redis 없음)

## Project Structure

```
/                        # 이 디렉토리 (루트)
├── backend/             # Spring Boot 프로젝트
│   └── src/main/java/com/studytodo/
│       ├── auth/        # 인증 (JWT, Security 설정)
│       ├── user/        # User 엔티티 & API
│       ├── todo/        # Todo & Category 엔티티 & API
│       ├── study/       # StudySession 엔티티 & API
│       ├── friend/      # Friendship 엔티티 & API
│       └── common/      # 공통 응답 포맷, 예외 처리
└── frontend/            # SvelteKit 프로젝트
    └── src/
        ├── lib/api.js   # 모든 API 호출 모듈
        ├── routes/      # 페이지 라우트
        └── components/  # 공통 컴포넌트
```

## Tech Stack & Versions

| 레이어 | 기술 | 비고 |
|--------|------|------|
| Language | Java 17 | |
| Framework | Spring Boot 3.x | Gradle 빌드 |
| Security | Spring Security + JWT (jjwt) | stateless |
| DB | Spring Data JPA + PostgreSQL | QueryDSL 미사용 |
| Frontend | SvelteKit + Svelte 4 | Vite 기반 |
| 배포 (BE) | Render.com | Docker 컨테이너 |
| 배포 (FE) | Vercel | |
| DB 호스팅 | Supabase | 무료 500MB |

## Common Commands

### 백엔드

```bash
cd backend
./gradlew build          # 컴파일 & 패키징
./gradlew test           # 테스트 실행
./gradlew bootRun        # 로컬 서버 실행 (기본 포트 8080)
./gradlew clean build    # 클린 빌드
```

### 프론트엔드

```bash
cd frontend
npm install              # 의존성 설치
npm run dev              # 개발 서버 실행 (기본 포트 5173)
npm run build            # 프로덕션 빌드
npm run preview          # 빌드 결과물 미리보기
```

## Architecture Decisions

### RAM 절약 원칙 (Render.com 무료 512MB 제한)
- `spring.jpa.open-in-view=false` 필수
- JVM 옵션: `-Xmx384m -Xms128m`
- Redis 사용 안 함 (JWT stateless로 대체)
- QueryDSL 미사용 (JPQL + Spring Data JPA로 충분)
- Actuator, DevTools starter 포함 금지

### 공통 응답 포맷
모든 API는 아래 형식을 따른다:
```json
{ "success": true, "data": {}, "message": "" }
```

### 인증 방식
- Access Token: 1시간 유효, Authorization 헤더로 전달
- Refresh Token: 7일 유효, DB 저장 없이 클라이언트 localStorage 보관
- 인증 불필요 경로: `/api/auth/**`

### 공개 범위 (visibilitySetting)
- `PUBLIC`: 누구나 내 데이터 조회 가능
- `FRIENDS`: 친구만 조회 가능
- `PRIVATE`: 본인만 조회 가능
- 친구 조회 API에서 반드시 이 설정을 체크해야 함

### 소유권 검증
본인 소유가 아닌 Todo, Category, StudySession 수정/삭제 시 403 반환.
`@AuthenticationPrincipal`로 현재 유저를 주입받아 검증.

## Key Entities

```
User            id(UUID), username, email, passwordHash, visibilitySetting
Category        id(UUID), user(FK), name, color(hex)
Todo            id(UUID), user(FK), category(FK?), title, dueDate, isCompleted, completedAt
StudySession    id(UUID), user(FK), category(FK?), startedAt, endedAt, durationMinutes, date
Friendship      id(UUID), requester(FK), receiver(FK), status(PENDING/ACCEPTED/REJECTED)
```

## API Overview

```
POST   /api/auth/signup
POST   /api/auth/login

GET    /api/todos?date=YYYY-MM-DD
POST   /api/todos
PATCH  /api/todos/{id}
DELETE /api/todos/{id}
PATCH  /api/todos/{id}/complete
GET    /api/todos/progress?date=YYYY-MM-DD

GET    /api/categories
POST   /api/categories
DELETE /api/categories/{id}

GET    /api/study-sessions/today
GET    /api/study-sessions/summary?month=YYYY-MM
POST   /api/study-sessions

GET    /api/friends
GET    /api/friends/requests
POST   /api/friends/request
PATCH  /api/friends/request/{id}/accept
PATCH  /api/friends/request/{id}/reject
GET    /api/friends/{userId}/stats?date=YYYY-MM-DD
GET    /api/friends/{userId}/calendar?month=YYYY-MM

GET    /api/users/search?username=
PUT    /api/users/me/visibility
```

## Environment Variables

### 백엔드 (.env 또는 Render 환경변수)
```
DB_URL=jdbc:postgresql://...
DB_USERNAME=...
DB_PASSWORD=...
JWT_SECRET=...
FRONTEND_URL=https://...  # CORS 허용 도메인
```

### 프론트엔드 (.env.local 또는 Vercel 환경변수)
```
PUBLIC_API_URL=https://...  # 백엔드 API 주소
```

## Development Steps

구현 순서는 아래 단계별 프롬프트 파일을 참고:
1. [step1-auth-setup.md](step1-auth-setup.md) — 프로젝트 초기 세팅 & 인증
2. [step2-todo-category.md](step2-todo-category.md) — 할일 & 카테고리 API
3. [step3-timer-study.md](step3-timer-study.md) — 타이머 & 공부 시간 기록
4. [step4-friends.md](step4-friends.md) — 친구 기능 & 공개 범위
5. [step5-frontend-deploy.md](step5-frontend-deploy.md) — 프론트엔드 & 배포 설정
