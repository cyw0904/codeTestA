# 프로젝트 개발 컨텍스트 노트

## 1. 초기 프로젝트 설정 및 핵심 기능 구현 (사용자 주도)
- **프로젝트 초기화**: Spring Boot 애플리케이션으로 프로젝트를 시작하고 기본 구조를 설정했습니다.
- **도메인 모델 설계 및 정의**: `Lecture`, `Enrollment`, `LectureStatus`, `EnrollmentStatus` 등 핵심 도메인 모델을 설계하고 정의하여 시스템의 데이터 구조를 확립했습니다.
- **DB 스키마 설계 및 구현**: `schema.sql`을 통해 `LECTURES`, `ENROLLMENTS`, `WAITLISTS`, `CLASSMATES` 테이블의 스키마를 설계하고 구현했습니다.
- **데이터 접근 계층 (Repository)**: `LectureRepository`, `EnrollmentRepository`, `WaitlistRepository`, `ClassmateRepository`를 구현하여 기본적인 데이터 CRUD 작업을 가능하게 했습니다.
- **핵심 비즈니스 로직 설계 및 구현**: `LectureService`와 `EnrollmentService`를 통해 강의 등록, 조회, 수강 신청, 결제 확정, 취소 등 핵심 비즈니스 로직을 설계하고 구현했습니다. 특히, 수강 신청 시 정원 관리 로직을 초기 단계부터 고려했습니다.
- **인증 로직 설계 및 구현**: 학생(Classmate) 테이블을 활용한 간이 인증 로직을 설계하고 `EnrollmentService`에 적용했습니다.
- **API 엔드포인트 (Controller)**: `LectureController`, `EnrollmentController`, `ClassmateController`를 통해 정의된 비즈니스 로직에 접근할 수 있는 RESTful API를 구현했습니다.
- **README 초기 작성**: 프로젝트 개요, 기술 스택, 실행 방법 등 기본적인 `README.md` 구조를 마련했습니다.
- **대기열(Waitlist) 기능 설계 및 구현**: 강의 정원 초과 시 대기열에 등록하고, 수강 취소 발생 시 대기열의 다음 순번에게 자동으로 수강 기회를 부여하는 로직을 설계하고 구현했습니다.

## 2. 기능 개선 및 추가, 문제 해결 (AI 보조)
- **초기 학생 데이터 추가**: `schema.sql`에 여러 명의 학생 데이터를 미리 `INSERT`하여 테스트 편의성을 높였습니다. (AI가 DML 작성 지원)
- **DB 연결 문제 해결**: H2 데이터베이스 연결이 되지 않던 문제를 `application.properties` 파일에 적절한 설정을 추가하여 해결했습니다.
- **루트 경로 화이트페이지 문제 해결**: `http://localhost:8080/` 접속 시 발생하던 화이트라벨 에러 페이지 문제를 해결하기 위해 `static/index.html` 파일을 생성하여 간단한 안내 페이지를 제공했습니다.
- **선택 구현 기능 구현 지원**:
    - **신청 내역 페이지네이션**: `EnrollmentController`와 `EnrollmentService`에 페이지네이션 기능을 구현하는 것을 지원했습니다.
    - **강의별 수강생 목록 조회**: 크리에이터 전용으로 특정 강의의 수강생 목록을 조회하는 API를 구현하는 것을 지원했습니다.
    - **수강 취소 기간 제한**: 결제 후 7일 이내에만 취소가 가능하도록 `Enrollment` 도메인에 `isCancellable` 로직을 구현하고 서비스에서 이를 활용하는 것을 지원했습니다.
- **테스트 코드 추가**: `EnrollmentServiceTest`를 통해 정원 초과 상황 및 대기열 관련 시나리오에 대한 통합 테스트 코드를 작성했습니다.
- **한글 파라미터 처리 설정**: `application.properties`에 `spring.servlet.encoding.charset=UTF-8` 및 `spring.servlet.encoding.force=true` 설정을 추가하여 한글 파라미터가 정상적으로 처리되도록 했습니다. (사용자 직접 수정)
- **문서 업데이트**: `README.md` 및 `context-notes.md`에 학생 인증 및 한글 파라미터 처리 관련 내용을 포함하여 최신화했습니다.
- **상세 테스트 시나리오 추가**: `README.md`에 대기열 기능 테스트를 위한 상세 시나리오와 초기 학생 데이터 설명을 추가하여 테스트 편의성을 대폭 향상시켰습니다.
- **한글 파라미터 처리 설정 오류 수정**: AI의 잘못된 가이드로 인해 발생한 한글 인코딩 설정 문제를 사용자가 직접 수정하였으며, 해당 내용을 문서에 반영함.
- **API 호출 가이드 Postman으로 변경**: `README.md`의 API 호출 가이드를 `curl` 명령어 대신 Postman 사용 가이드로 전환하여 테스트 편의성 향상을 지원했습니다.
- **JSON 역직렬화 오류 해결 지원**: `@RequestBody` 사용 시 발생한 `HttpMessageConversionException` 및 `NullPointerException` 오류 해결을 위해 `@NoArgsConstructor`, `@Builder.Default` 등의 Lombok 어노테이션 추가를 지원했습니다.
- **비즈니스 로직 개선**: 크리에이터의 수강생 목록 조회 시, 취소된 학생을 제외하도록 `getLecturerClassmates` 메서드 로직 개선을 지원했습니다.
