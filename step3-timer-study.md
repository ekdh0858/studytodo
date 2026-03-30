# Step 3 — 타이머 & 공부 시간 기록 API

공부 시간을 기록하는 StudySession 기능을 추가해줘.

## 엔티티

- StudySession: id(UUID), user(FK), category(FK, nullable), startedAt, endedAt, durationMinutes, date(LocalDate)

## API

### 세션 저장

- POST /api/study-sessions
  - 요청: { categoryId, startedAt, endedAt }
  - 처리: durationMinutes = (endedAt - startedAt) / 60, date = startedAt의 날짜
  - 응답: 저장된 세션 + 당일 누적 공부 시간(minutes)

### 월별 요약 (달력 히트맵용)

- GET /api/study-sessions/summary?month=YYYY-MM
  - 응답: [{ date, totalMinutes, sessions: [{ categoryId, durationMinutes }] }]
  - 해당 월의 날짜별 집계

### 오늘 요약

- GET /api/study-sessions/today
  - 응답: { totalMinutes, sessions: [...] }

## 규칙

- durationMinutes가 0 이하이거나 24시간 초과이면 400 에러
- startedAt이 endedAt보다 늦으면 400 에러
- 프론트엔드에서 타이머 종료 시 이 API를 호출하는 방식 (서버는 단순 저장)
