package com.codetest.codetesta.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * 수강생 정보를 담는 도메인 모델
 */
@Getter
@Builder
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED) // Jackson을 위한 기본 생성자 추가
@AllArgsConstructor // @Builder와 함께 사용될 모든 필드 생성자 추가
@Table("CLASSMATES")
public class Classmate {
    @Id
    private Long id;
    private String name; // 수강생 이름 (식별자)
    private String email; // 수강생 이메일 (선택 사항)
}
