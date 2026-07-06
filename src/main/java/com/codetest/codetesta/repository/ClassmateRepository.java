package com.codetest.codetesta.repository;

import com.codetest.codetesta.domain.Classmate;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

/**
 * 수강생 데이터 접근을 위한 리포지토리
 */
public interface ClassmateRepository extends CrudRepository<Classmate, Long> {
    Optional<Classmate> findByName(String name);
}
