# 수강 신청 시스템 (과제 A)

## 프로젝트 개요
본 프로젝트는 크리에이터가 강의를 개설하고 수강생이 수강 신청 및 결제를 진행하는 수강 신청 시스템의 백엔드 API 서비스입니다. 정원 관리 및 신청 상태 흐름을 안정적으로 처리하는 데 중점을 두었습니다.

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

### 1. 강의 관리
- **강의 등록**
  ```bash
  curl -X POST http://localhost:8080/api/lectures \
       -H "Content-Type: application/json" \
       -d '{"title": "Spring 강의", "capacity": 3, "price": 50000, "status": "OPEN", "startDate": "2023-12-01", "endDate": "2023-12-31"}'
  ```
- **강의 목록 조회**
  ```bash
  curl -X GET "http://localhost:8080/api/lectures?status=OPEN"
  ```
- **강의 상세 조회**
  ```bash
  curl -X GET http://localhost:8080/api/lectures/1
  ```

### 2. 수강 신청 관리
- **수강 신청**
  ```bash
  curl -X POST "http://localhost:8080/api/enrollments?lectureId=1&classmateName=Alice"
  ```
- **결제 확정 (수강 확정)**
  ```bash
  curl -X POST http://localhost:8080/api/enrollments/1/confirm
  ```
- **수강 취소**
  ```bash
  curl -X POST http://localhost:8080/api/enrollments/1/cancel
  ```
- **내 신청 목록 조회**
  ```bash
  curl -X GET "http://localhost:8080/api/enrollments/my?classmateName=Alice"
  ```

## 데이터 모델 설명
- **LECTURES**: 강의 정보를 담는 테이블. `capacity`(최대 정원)와 `current_enrollment`(현재 신청 수)를 통해 정원을 관리합니다.
- **ENROLLMENTS**: 수강 신청 내역을 담는 테이블. `PENDING`, `CONFIRMED`, `CANCELLED` 상태를 가집니다.

## 요구사항 해석 및 가정
- 수강 신청 시 별도의 인증 과정은 생략하고 `classmateName`을 식별자로 사용한다고 가정하였습니다.
- 결제는 외부 연동 없이 단순 상태 변경(`confirm`)으로 처리합니다.
- 수강 취소는 결제 확정 후 7일 이내에만 가능하도록 설정하였습니다. (선택 구현 사항 포함)

## 설계 결정과 이유
- **동시성 제어**: 다수의 사용자가 동시에 신청할 때 정원이 초과되지 않도록 DB 레벨의 조건부 업데이트(`UPDATE ... WHERE current_enrollment < capacity`)를 사용하여 성능과 안정성을 확보했습니다.
- **Spring Data JDBC**: 단순한 CRUD와 명확한 SQL 관리를 위해 가벼운 Spring Data JDBC를 선택했습니다.

## 테스트 실행 방법
- `./gradlew test` 명령어를 실행하여 통합 테스트를 수행합니다.
- `EnrollmentServiceTest`에서 정원 초과 상황에 대한 검증을 포함하고 있습니다.

## 미구현 / 제약사항
- 대기열(Waitlist) 기능은 현재 포함되지 않았습니다.
- 사용자 인증(Security) 기능은 과제 범위 외로 판단하여 구현하지 않았습니다.

## AI 활용 범위
- 프로젝트 초기 아키텍처 구성 및 도메인 모델 설계 보조.
- 반복적인 CRUD 코드 및 API 엔드포인트 작성 효율화.
- 동시성 제어를 위한 SQL 쿼리 로직 검토.
