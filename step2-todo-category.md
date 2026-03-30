# Step 2 — 할일 & 카테고리 API

Step 1에서 만든 프로젝트에 할일(Todo)과 카테고리(Category) 기능을 추가해줘.

## 엔티티

- Category: id(UUID), user(FK), name, color(hex string), createdAt
- Todo: id(UUID), user(FK), category(FK, nullable), title, dueDate(nullable), isCompleted, completedAt, createdAt, updatedAt

## API

### 카테고리

- GET    /api/categories
- POST   /api/categories       { name, color }
- DELETE /api/categories/{id}

### 할일

- GET    /api/todos?date=YYYY-MM-DD   (해당 날짜 기준 필터, 없으면 오늘)
- POST   /api/todos             { title, categoryId, dueDate }
- PATCH  /api/todos/{id}        { title, categoryId, dueDate }
- DELETE /api/todos/{id}
- PATCH  /api/todos/{id}/complete   { completed: true/false }

### 진행률

- GET /api/todos/progress?date=YYYY-MM-DD
  - 응답: { total, completed, percent, byCategory: [{ categoryId, name, total, completed, percent }] }

## 규칙

- 본인 소유 리소스만 수정/삭제 가능 (다른 유저 접근 시 403)
- 로그인한 유저 정보는 @AuthenticationPrincipal 로 주입받을 것
- 각 API에 대한 단위 테스트 작성
