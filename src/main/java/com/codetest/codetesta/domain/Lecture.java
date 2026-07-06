package com.codetest.codetesta.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;

/**
 * 강의 정보를 담는 도메인 모델
 */
@Getter
@Builder
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@AllArgsConstructor
@Table("LECTURES")
public class Lecture {
    @Id
    private Long id;
    private String title;
    private String description;
    private Long price;
    private int capacity;
    @Builder.Default
    private int currentEnrollment = 0; // 기본값 0으로 명시적 초기화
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
