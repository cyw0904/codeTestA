package com.codetest.codetesta.domain;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * 수강생 정보를 담는 도메인 모델
 */
@Getter
@Builder
@Table("CLASSMATES")
public class Classmate {
    @Id
    private Long id;
    private String name; // 수강생 이름 (식별자)
    private String email; // 수강생 이메일 (선택 사항)
}
