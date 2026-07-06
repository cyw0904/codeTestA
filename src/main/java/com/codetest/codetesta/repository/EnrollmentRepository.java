package com.codetest.codetesta.repository;

import com.codetest.codetesta.domain.Enrollment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;

/**
 * 수강 신청 데이터 접근을 위한 리포지토리
 */
public interface EnrollmentRepository extends CrudRepository<Enrollment, Long>, PagingAndSortingRepository<Enrollment, Long> {
    List<Enrollment> findAllByClassmateName(String classmateName, Pageable pageable);
    List<Enrollment> findAllByLectureId(Long lectureId);
}
