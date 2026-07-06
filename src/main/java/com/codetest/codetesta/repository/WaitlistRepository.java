package com.codetest.codetesta.repository;

import com.codetest.codetesta.domain.Waitlist;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

/**
 * 대기열 데이터 접근을 위한 리포지토리
 */
public interface WaitlistRepository extends CrudRepository<Waitlist, Long> {
    List<Waitlist> findAllByLectureIdOrderByCreatedAtAsc(Long lectureId);
    Optional<Waitlist> findFirstByLectureIdOrderByCreatedAtAsc(Long lectureId);
}
