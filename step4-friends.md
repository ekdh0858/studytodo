# Step 4 — 친구 기능 & 공개 범위

친구 추가 및 친구 정보 조회 기능을 추가해줘.

## 엔티티

- Friendship: id(UUID), requester(FK→User), receiver(FK→User), status(ENUM: PENDING/ACCEPTED/REJECTED), createdAt

## API

### 친구 관리

- GET   /api/friends                         (수락된 친구 목록)
- GET   /api/friends/requests                (받은 친구 요청 목록)
- POST  /api/friends/request                 { username }  (유저명으로 요청)
- PATCH /api/friends/request/{id}/accept
- PATCH /api/friends/request/{id}/reject

### 친구 조회

- GET /api/friends/{userId}/stats?date=YYYY-MM-DD
  - 응답: { username, todayProgress: { total, completed, percent }, todayStudyMinutes }

- GET /api/friends/{userId}/calendar?month=YYYY-MM
  - 응답: [{ date, completionPercent, studyMinutes }]

## 공개 범위 규칙

친구 조회 시 상대방 visibilitySetting 체크:
- PRIVATE → 403
- FRIENDS → 친구 관계인 경우만 허용
- PUBLIC  → 누구나 허용

Todo 내용 공개 시 title만 포함, 상세 정보 제외

## 추가 API

- PUT /api/users/me/visibility  { visibilitySetting }  (공개 범위 변경)
- GET /api/users/search?username=  (친구 추가용 검색)
