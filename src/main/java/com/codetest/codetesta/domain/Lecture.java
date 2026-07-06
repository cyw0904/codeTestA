package com.codetest.codetesta.domain;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;

/**
 * 강의 정보를 담는 도메인 모델
 */
@Getter
@Builder
@Table("LECTURES")
public class Lecture {
    @Id
    private Long id;
    private String title;
    private String description;
    private Long price;
    private Integer capacity; // 최대 정원
    private Integer currentEnrollment; // 현재 신청 인원
    private LocalDate startDate;
    private LocalDate endDate;
    private LectureStatus status;

    public boolean canEnroll() {
        return LectureStatus.OPEN.equals(this.status) && currentEnrollment < capacity;
    }

    public void incrementEnrollment() {
        if (currentEnrollment >= capacity) {
            throw new IllegalStateException("정원이 초과되었습니다.");
        }
        this.currentEnrollment++;
    }

    public void decrementEnrollment() {
        if (currentEnrollment > 0) {
            this.currentEnrollment--;
        }
    }
}
