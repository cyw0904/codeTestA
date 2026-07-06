package com.codetest.codetesta.repository;

import com.codetest.codetesta.domain.Lecture;
import com.codetest.codetesta.domain.LectureStatus;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 강의 데이터 접근을 위한 리포지토리
 */
public interface LectureRepository extends CrudRepository<Lecture, Long> {
    List<Lecture> findAllByStatus(LectureStatus status);

    @Modifying
    @Query("UPDATE LECTURES SET current_enrollment = current_enrollment + 1 WHERE id = :id AND current_enrollment < capacity")
    int incrementCurrentEnrollmentWithLock(@Param("id") Long id);

    @Modifying
    @Query("UPDATE LECTURES SET current_enrollment = current_enrollment - 1 WHERE id = :id AND current_enrollment > 0")
    int decrementCurrentEnrollment(@Param("id") Long id);
}
