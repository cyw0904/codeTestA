package com.codetest.codetesta.domain;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * 수강 신청 정보를 담는 도메인 모델
 */
@Getter
@Builder
@Table("ENROLLMENTS")
public class Enrollment {
    @Id
    private Long id;
    private Long lectureId;
    private String classmateName; // 수강생 식별을 위한 이름 (간소화)
    private EnrollmentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime confirmedAt;

    public void confirm() {
        if (this.status != EnrollmentStatus.PENDING) {
            throw new IllegalStateException("결제 대기 상태에서만 확정이 가능합니다.");
        }
        this.status = EnrollmentStatus.CONFIRMED;
        this.confirmedAt = LocalDateTime.now();
    }

    public void cancel() {
        if (this.status == EnrollmentStatus.CANCELLED) {
            throw new IllegalStateException("이미 취소된 신청입니다.");
        }
        this.status = EnrollmentStatus.CANCELLED;
    }

    public boolean isCancellable() {
        if (status == EnrollmentStatus.PENDING) return true;
        if (status == EnrollmentStatus.CONFIRMED) {
            // 결제 후 7일 이내 취소 가능 규칙 적용 (선택 구현 사항)
            return confirmedAt != null && confirmedAt.plusDays(7).isAfter(LocalDateTime.now());
        }
        return false;
    }
}
