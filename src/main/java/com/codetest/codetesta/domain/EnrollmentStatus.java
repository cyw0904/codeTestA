package com.codetest.codetesta.domain;

/**
 * 수강 신청 상태를 정의하는 열거형
 */
public enum EnrollmentStatus {
    PENDING,   // 신청 완료, 결제 대기
    CONFIRMED, // 결제 완료, 수강 확정
    CANCELLED  // 취소됨
}
