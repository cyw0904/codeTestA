package com.codetest.codetesta.domain;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * 강의 정원 초과 시 대기열 정보를 담는 도메인 모델
 */
@Getter
@Builder
@Table("WAITLISTS")
public class Waitlist {
    @Id
    private Long id;
    private Long lectureId;
    private String classmateName;
    private LocalDateTime createdAt;
}
