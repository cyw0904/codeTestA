-- 강의 테이블 생성
CREATE TABLE IF NOT EXISTS LECTURES (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    price BIGINT NOT NULL,
    capacity INTEGER NOT NULL,
    current_enrollment INTEGER DEFAULT 0,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL
);

-- 수강 신청 테이블 생성
CREATE TABLE IF NOT EXISTS ENROLLMENTS (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lecture_id BIGINT NOT NULL,
    classmate_name VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    confirmed_at TIMESTAMP,
    FOREIGN KEY (lecture_id) REFERENCES LECTURES(id)
);

-- 대기열 테이블 생성
CREATE TABLE IF NOT EXISTS WAITLISTS (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    lecture_id BIGINT NOT NULL,
    classmate_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (lecture_id) REFERENCES LECTURES(id)
);
