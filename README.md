# 수강 신청 시스템 (과제 A)

## 프로젝트 개요
본 프로젝트는 크리에이터가 강의를 개설하고 수강생이 수강 신청 및 결제를 진행하는 수강 신청 시스템의 백엔드 API 서비스입니다. **상태 전이, 정원 관리, 동시성 제어**를 핵심 키워드로 하여 **CRUD 및 비즈니스 규칙** 기반으로 구현되었습니다.

## 요구사항 구현 체크리스트

**필수 구현**
- [x] **강의(Class) 관리**
  - [x] 강의 등록: 제목, 설명, 가격, 정원, 수강 기간
  - [x] 강의 상태: DRAFT → OPEN → CLOSED
  - [x] 강의 목록 조회 (상태 필터 가능)
  - [x] 강의 상세 조회 (현재 신청 인원 포함)
- [x] **수강 신청(Enrollment) 관리**
  - [x] 수강 신청
  - [x] 신청 상태: PENDING → CONFIRMED → CANCELLED
  - [x] 결제 확정 처리
  - [x] 수강 취소
  - [x] 내 수강 신청 목록 조회
- [x] **정원 관리 규칙**
  - [x] 최대 정원 초과 신청 거부
  - [x] 동시성 제어 (DB 레벨의 원자적 업데이트)

**선택 구현**
- [x] 수강 취소 시 취소 가능 기간 제한 (결제 후 7일 이내)
- [x] 대기열(waitlist) 기능
- [x] 강의별 수강생 목록 조회 (크리에이터 전용)
- [x] 신청 내역 페이지네이션

## 기술 스택
- **Language**: Java 17
- **Framework**: Spring Boot 4.1.0
- **Database**: H2 (In-memory)
- **Data Access**: Spring Data JDBC
- **Build Tool**: Gradle

## 실행 방법
1.  저장소를 클론합니다.
2.  `./gradlew bootRun` 명령어를 통해 애플리케이션을 실행합니다.
3.  API는 `http://localhost:8080`에서 접근 가능합니다.
4.  H2 콘솔은 `http://localhost:8080/h2-console`에서 확인 가능합니다. (JDBC URL: `jdbc:h2:mem:testdb`)

## API 목록 및 호출 가이드 (Postman)

### Postman 사용 전 준비
1.  Postman 데스크톱 앱 또는 웹 버전을 실행합니다.
2.  새로운 HTTP 요청을 생성합니다.
3.  모든 `POST`, `PATCH` 요청 시 `Headers` 탭에 `Content-Type: application/json`을 추가해야 합니다.
4.  JSON Body를 사용하는 요청의 경우, `Body` 탭에서 `raw`를 선택하고 `JSON` 타입을 지정한 후 JSON 데이터를 입력합니다.
5.  한글 파라미터는 Postman에서 자동으로 UTF-8로 인코딩하여 전송하므로 별도 설정이 필요 없습니다.

### 0. 학생(Classmate) 관리 (인증을 위한 사전 등록)
- **초기 학생 데이터**: 애플리케이션 시작 시 `schema.sql`에 정의된 다음 학생들이 자동으로 등록됩니다.
  - `Alice`, `Bob`, `Charlie`
  - `김철수`, `이영희`, `박민준`
- **학생 등록 (추가 학생 등록 시)**
    - **Method**: `POST`
    - **URL**: `http://localhost:8080/api/classmates`
    - **Headers**: `Content-Type: application/json`
    - **Body (raw, JSON)**:
      ```json
      {
        "name": "새로운학생",
        "email": "newstudent@example.com"
      }
      ```

### 1. 강의 관리
- **강의 등록**
    - **Method**: `POST`
    - **URL**: `http://localhost:8080/api/lectures`
    - **Headers**: `Content-Type: application/json`
    - **Body (raw, JSON)**:
      ```json
      {
        "title": "실전! Spring Boot 특강",
        "description": "정원 관리와 동시성 제어를 다루는 실전 강의",
        "capacity": 2,
        "price": 120000,
        "status": "OPEN",
        "startDate": "2024-08-01",
        "endDate": "2024-08-31",
        "currentEnrollment": 0
      }
      ```
    (응답으로 `id`가 1인 강의가 생성되었다고 가정합니다.)
- **강의 목록 조회**
    - **Method**: `GET`
    - **URL**: `http://localhost:8080/api/lectures?status=OPEN`
- **강의 상세 조회**
    - **Method**: `GET`
    - **URL**: `http://localhost:8080/api/lectures/1`
- **강의 상태 변경**
    - **Method**: `PATCH`
    - **URL**: `http://localhost:8080/api/lectures/1/status?status=CLOSED`

### 2. 수강 신청 관리
- **수강 신청**
    - **Method**: `POST`
    - **URL**: `http://localhost:8080/api/enrollments?lectureId=1&classmateName=Alice`
    (정원 초과 시 대기열에 등록되며, 응답으로 Waitlist 객체가 반환될 수 있습니다.)
- **결제 확정 (수강 확정)**
    - **Method**: `POST`
    - **URL**: `http://localhost:8080/api/enrollments/{enrollmentId}/confirm`
- **수강 취소**
    - **Method**: `POST`
    - **URL**: `http://localhost:8080/api/enrollments/{enrollmentId}/cancel`
- **내 신청 목록 조회 (페이지네이션 포함)**
    - **Method**: `GET`
    - **URL**: `http://localhost:8080/api/enrollments/my?classmateName=Alice&page=0&size=10`
- **강의별 수강생 목록 조회 (크리에이터 전용)**
    - **Method**: `GET`
    - **URL**: `http://localhost:8080/api/enrollments/lecture/1`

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
- **한글 파라미터**: Postman 사용 시 자동으로 UTF-8로 인코딩하여 전송하므로 별도 설정이 필요 없습니다.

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
- 강의 및 학생 정보에 대한 수정/삭제 API는 현재 구현되지 않았습니다.

## AI 활용 범위

본 프로젝트는 Gemini 모델을 적극적으로 활용하여 개발 생산성을 높이고 코드 품질을 관리했습니다. AI와의 협업은 단순히 코드를 생성하는 것을 넘어, 명확한 지침과 피드백을 통해 개발 프로세스 전반에 걸쳐 이루어졌습니다.

### 1. Gemini 모델 하네스 엔지니어링 (Harness Engineering)

프로젝트 초기, 안정적이고 예측 가능한 AI 응답을 얻기 위해 `GEMINI.md`라는 시스템 프롬프트 가이드라인을 AI에게 제공했습니다. 이 가이드라인은 다음과 같은 핵심 원칙을 포함하여 AI의 행동을 제어하고 결과물의 품질을 높이는 역할을 했습니다.

*   **🛑 절대 금지 사항 (Core Constraints)**:
    *   **추측 금지**: 모호한 요구사항에 대해 임의로 결정하지 않고 반드시 사용자에게 질문하도록 강제했습니다.
    *   **최소한의 코드 원칙**: 요구받지 않은 기능을 미리 구현하거나 과도한 추상화를 적용하지 않도록 제한했습니다.
    *   **외과적 수정 (Surgical Changes)**: 기존 코드 수정 시, 요청과 직접 관련된 부분만 최소한으로 변경하고 기존 코드 스타일을 존중하도록 지시했습니다.
    *   **에러 분석 우선**: 에러 발생 시 과거 패턴에 의존하지 않고, 실제 에러 로그를 분석하여 근본 원인을 파악하도록 했습니다.

*   **🧠 단계별 실행 프로세스 (Workflow)**:
    *   **"생각 -> 계획 -> 실행 -> 검증"**의 명확한 워크플로우를 따르도록 하여 복잡도를 낮추고, 각 단계에서 사용자의 확인을 받도록 유도했습니다.
    *   특히, 복잡한 작업 전에는 `context-notes.md`와 같은 별도 파일을 통해 결정 사항을 기록하고 공유하도록 했습니다.

*   **🗂️ 프로젝트 도구 활용 규칙**:
    *   IDE의 상태와 동기화가 깨질 수 있는 쉘 명령어를 이용한 파일 직접 수정을 금지하고, 반드시 제공된 `write_file` API를 사용하도록 강제했습니다.
    *   파일 검색 시에도 `grep`보다 시맨틱 인덱스를 활용하는 내장 도구를 우선 사용하도록 하여 정확성과 속도를 높였습니다.

이러한 하네스 엔지니어링을 통해, AI는 단순한 코드 생성기를 넘어 개발자의 의도를 더 잘 파악하고, 프로젝트의 규칙과 스타일에 맞는 고품질 코드를 제안하는 **전문 개발 어시스턴트**로서 기능할 수 있었습니다.

### 2. 주요 협업 및 문제 해결 과정

*   **초기 아키텍처 및 CRUD 구현**: 사용자의 초기 설계에 따라, AI는 도메인 모델, 리포지토리, 서비스, 컨트롤러의 반복적인 CRUD 코드를 효율적으로 작성했습니다.
*   **선택 기능 구현 지원**: 대기열, 페이지네이션, 취소 기간 제한 등 복잡한 비즈니스 로직 구현 시, 사용자의 설계를 기반으로 AI가 코드 초안을 작성하고 함께 리뷰하며 완성도를 높였습니다.
*   **오류 디버깅 및 해결**:
    *   **JSON 역직렬화 오류**: `@RequestBody` 처리 중 발생한 `HttpMessageConversionException` 및 `NullPointerException`에 대해, AI는 에러 로그를 분석하여 원인(기본 생성자 부재, `int` 타입에 `null` 매핑)을 파악하고, `@NoArgsConstructor`, `@Builder.Default` 등의 Lombok 어노테이션을 활용한 해결책을 제시했습니다.
    *   **`curl` 명령어 오류**: Windows 환경(cmd, PowerShell)의 특성을 제대로 파악하지 못한 AI의 잘못된 `curl` 가이드로 인해 여러 차례 오류가 발생했습니다. 이 문제는 최종적으로 **사용자의 결정에 따라 Postman 가이드로 전환**하면서 해결되었으며, 이 과정은 AI가 특정 환경의 미묘한 차이를 학습하는 계기가 되었습니다.
*   **문서화 및 최종 검토**: `README.md`와 `context-notes.md`의 내용을 지속적으로 최신화하고, 최종 제출 전 요구사항 체크리스트와 개선점을 함께 검토하며 프로젝트를 마무리했습니다.
