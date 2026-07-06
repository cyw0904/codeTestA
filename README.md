# 수강 신청 시스템 (과제 A)

## 프로젝트 개요
본 프로젝트는 크리에이터가 강의를 개설하고 수강생이 수강 신청 및 결제를 진행하는 수강 신청 시스템의 백엔드 API 서비스입니다. **상태 전이, 정원 관리, 동시성 제어**를 핵심 키워드로 하여 **CRUD 및 비즈니스 규칙** 기반으로 구현되었습니다.

## 기술 스택
- **Language**: Java 17
- **Framework**: Spring Boot 4.1.0
- **Database**: H2 (In-memory)
- **Data Access**: Spring Data JDBC
- **Build Tool**: Gradle

## 실행 방법
1. 저장소를 클론합니다.
2. `./gradlew bootRun` 명령어를 통해 애플리케이션을 실행합니다.
3. API는 `http://localhost:8080`에서 접근 가능합니다.
4. H2 콘솔은 `http://localhost:8080/h2-console`에서 확인 가능합니다. (JDBC URL: `jdbc:h2:mem:testdb`)

## API 목록 및 호출 가이드 (curl)

### 0. 학생(Classmate) 관리 (인증을 위한 사전 등록)
- **초기 학생 데이터**: 애플리케이션 시작 시 `schema.sql`에 정의된 다음 학생들이 자동으로 등록됩니다.
  - `Alice`, `Bob`, `Charlie`
  - `김철수`, `이영희`, `박민준`
- **학생 등록 (추가 학생 등록 시)**
  ```bash
  curl -X POST http://localhost:8080/api/classmates \
       -H "Content-Type: application/json" \
       -d '{"name": "새로운학생", "email": "newstudent@example.com"}'
  ```
  (한글 이름도 정상적으로 처리됩니다.)

### 1. 강의 관리
- **강의 등록**
  ```bash
  curl -X POST http://localhost:8080/api/lectures \
       -H "Content-Type: application/json" \
       -d '{"title": "Spring 고급", "description": "고급 Spring 프레임워크 활용", "capacity": 2, "price": 100000, "status": "OPEN", "startDate": "2024-01-10", "endDate": "2024-02-10"}'
  ```
  (응답으로 `id`가 1인 강의가 생성되었다고 가정합니다.)
- **강의 목록 조회**
  ```bash
  curl -X GET "http://localhost:8080/api/lectures?status=OPEN"
  ```
- **강의 상세 조회**
  ```bash
  curl -X GET http://localhost:8080/api/lectures/1
  ```
- **강의 상태 변경**
  ```bash
  curl -X PATCH "http://localhost:8080/api/lectures/1/status?status=CLOSED"
  ```

### 2. 수강 신청 관리 (대기열 및 한글 이름 테스트 시나리오)

#### 시나리오 1: 정원 초과 및 대기열 등록
1. **강의 등록**: (위 1. 강의 등록 예시 참고, `capacity`를 2로 설정)
   ```bash
   curl -X POST http://localhost:8080/api/lectures \
        -H "Content-Type: application/json" \
        -d '{"title": "Spring 고급", "description": "고급 Spring 프레임워크 활용", "capacity": 2, "price": 100000, "status": "OPEN", "startDate": "2024-01-10", "endDate": "2024-02-10"}'
   ```
   (강의 ID가 `1`이라고 가정)

2. **첫 번째 학생 신청 (성공)**
   ```bash
   curl -X POST "http://localhost:8080/api/enrollments?lectureId=1&classmateName=Alice"
   ```
   (응답으로 `Enrollment` 객체 반환, `status: PENDING`)

3. **두 번째 학생 신청 (성공)**
   ```bash
   curl -X POST "http://localhost:8080/api/enrollments?lectureId=1&classmateName=Bob"
   ```
   (응답으로 `Enrollment` 객체 반환, `status: PENDING`)

4. **세 번째 학생 신청 (정원 초과, 대기열 등록)**
   ```bash
   curl -X POST "http://localhost:8080/api/enrollments?lectureId=1&classmateName=김철수"
   ```
   (응답으로 `Waitlist` 객체 반환, `김철수` 학생이 대기열에 추가됨)

5. **네 번째 학생 신청 (정원 초과, 대기열 등록)**
   ```bash
   curl -X POST "http://localhost:8080/api/enrollments?lectureId=1&classmateName=이영희"
   ```
   (응답으로 `Waitlist` 객체 반환, `이영희` 학생이 대기열에 추가됨)

#### 시나리오 2: 수강 취소 및 대기열 자동 승계
1. **시나리오 1의 상태에서 진행** (강의 ID `1`, `Alice`, `Bob` 신청, `김철수`, `이영희` 대기)

2. **Alice 결제 확정**
   ```bash
   curl -X POST http://localhost:8080/api/enrollments/1/confirm
   ```
   (강의 ID 1에 대한 Alice의 신청 ID가 1이라고 가정)

3. **Alice 수강 취소 (결제 후 7일 이내)**
   ```bash
   curl -X POST http://localhost:8080/api/enrollments/1/cancel
   ```
   (Alice의 신청이 취소되고, 대기열의 첫 번째(`김철수`)가 자동으로 신청(`PENDING`) 상태로 전환됩니다.)

4. **강의 상세 조회로 확인**
   ```bash
   curl -X GET http://localhost:8080/api/lectures/1
   ```
   (현재 신청 인원이 다시 2가 되고, `김철수`의 신청이 추가되었음을 확인할 수 있습니다.)

5. **내 신청 목록 조회 (김철수)**
   ```bash
   curl -X GET "http://localhost:8080/api/enrollments/my?classmateName=김철수&page=0&size=10"
   ```
   (김철수의 신청이 `PENDING` 상태로 조회됩니다.)

### 3. 기타 수강 신청 API
- **결제 확정 (수강 확정)**
  ```bash
  curl -X POST http://localhost:8080/api/enrollments/{enrollmentId}/confirm
  ```
- **수강 취소**
  ```bash
  curl -X POST http://localhost:8080/api/enrollments/{enrollmentId}/cancel
  ```
- **내 신청 목록 조회 (페이지네이션 포함)**
  ```bash
  curl -X GET "http://localhost:8080/api/enrollments/my?classmateName=Alice&page=0&size=10"
  ```
- **강의별 수강생 목록 조회 (크리에이터 전용)**
  ```bash
  curl -X GET "http://localhost:8080/api/enrollments/lecture/1"
  ```

## 데이터 모델 설명
- **CLASSMATES**: 수강생 정보를 담는 테이블. `name` 필드는 `UNIQUE` 제약조건을 가집니다.
- **LECTURES**: 강의 정보를 담는 테이블. `capacity`(최대 정원)와 `current_enrollment`(현재 신청 수)를 통해 정원을 관리합니다.
- **ENROLLMENTS**: 수강 신청 내역을 담는 테이블. `PENDING`, `CONFIRMED`, `CANCELLED` 상태를 가집니다.
- **WAITLISTS**: 강의 정원 초과 시 대기열 정보를 담는 테이블. `lecture_id`와 `classmate_name`, `created_at`을 포함합니다.

## 요구사항 해석 및 가정
- **학생 인증**: `classmateName`은 `CLASSMATES` 테이블에 사전에 등록된 이름이어야 합니다. (간단한 존재 여부 확인으로 인증 대체)
- **결제 처리**: 외부 연동 없이 단순 상태 변경(`confirm`)으로 처리합니다.
- **수강 취소 기간**: 결제 확정 후 7일 이내에만 취소가 가능하도록 설정하였습니다.
- **대기열 기능**: 정원 초과 시 자동으로 등록되며, 수강 취소 발생 시 대기열의 첫 번째 대기자가 자동으로 수강 신청(PENDING) 상태로 전환됩니다.
- **한글 파라미터**: `application.properties`에 `spring.servlet.encoding.charset=UTF-8` 및 `spring.servlet.encoding.force=true` 설정을 통해 한글 파라미터가 정상적으로 처리됩니다. (사용자 직접 수정)

## 설계 결정과 이유
- **동시성 제어**: 다수의 사용자가 동시에 신청할 때 정원이 초과되지 않도록 DB 레벨의 조건부 업데이트(`UPDATE ... WHERE current_enrollment < capacity`)를 사용하여 성능과 안정성을 확보했습니다.
- **Spring Data JDBC**: 단순한 CRUD와 명확한 SQL 관리를 위해 가벼운 Spring Data JDBC를 선택했습니다.
- **대기열 자동 승계**: 수강 취소 발생 시 대기열의 다음 순번에게 자동으로 수강 기회를 부여하여 시스템의 유연성을 높였습니다.
- **간이 학생 인증**: 복잡한 인증 시스템 대신 `Classmate` 테이블 존재 여부로 학생을 식별하여 요구사항을 충족시켰습니다.

## 테스트 실행 방법
- `./gradlew test` 명령어를 실행하여 통합 테스트를 수행합니다.
- `EnrollmentServiceTest`에서 정원 초과 상황 및 대기열 관련 시나리오에 대한 검증을 포함하고 있습니다.

## 미구현 / 제약사항
- 실제 운영 환경을 위한 복잡한 사용자 인증(JWT, OAuth2 등) 및 권한 관리 기능은 구현되지 않았습니다.
- 결제 시스템과의 실제 연동은 포함되지 않았습니다.

## AI 활용 범위
- 프로젝트 초기 아키텍처 구성 및 도메인 모델 설계 보조.
- 반복적인 CRUD 코드 및 API 엔드포인트 작성 효율화.
- 동시성 제어를 위한 SQL 쿼리 로직 검토.
- `README.md` 및 `context-notes.md` 문서화 지원.
- 학생 인증 및 한글 파라미터 처리와 같은 추가 요구사항에 대한 코드 수정 및 설정 변경.
- 테스트 편의성을 위한 `schema.sql` 초기 데이터 및 `README.md` 상세 테스트 시나리오 추가.
- **한글 파라미터 처리 설정 오류 수정**: AI의 잘못된 가이드로 인해 발생한 한글 인코딩 설정 문제를 사용자가 직접 수정하였으며, 해당 내용을 문서에 반영함.
