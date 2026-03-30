# Step 1 — 프로젝트 초기 세팅 & 인증

Spring Boot 3 + Gradle 기반의 투두 웹 서비스 백엔드를 초기 세팅해줘.

## 요구사항

- Java 17, Spring Boot 3.x, Gradle
- 의존성: Spring Web, Spring Security, Spring Data JPA, PostgreSQL Driver, Lombok, JWT (jjwt)
- RAM 절약을 위해 불필요한 starter는 추가하지 말 것 (actuator, devtools 제외)
- application.yml 작성: DB 연결은 환경변수로 분리 (${DB_URL}, ${DB_USERNAME}, ${DB_PASSWORD})
- spring.jpa.open-in-view=false 설정

## 구현할 것

1. User 엔티티: id(UUID), username, email, passwordHash, visibilitySetting(ENUM: PUBLIC/FRIENDS/PRIVATE)
2. JWT 기반 회원가입 / 로그인 API
   - POST /api/auth/signup
   - POST /api/auth/login
   - Access Token 1시간, Refresh Token 7일
3. Spring Security 설정: /api/auth/** 는 허용, 나머지는 JWT 인증 필요
4. 공통 응답 포맷: { "success": true, "data": {}, "message": "" }
5. GlobalExceptionHandler로 에러 응답 통일

## 완료 기준

테스트: signup → login → 보호된 엔드포인트 접근 확인까지 작동하는지 검증해줘.
