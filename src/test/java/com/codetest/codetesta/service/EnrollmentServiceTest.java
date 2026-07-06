package com.codetest.codetesta.service;

import com.codetest.codetesta.domain.Lecture;
import com.codetest.codetesta.domain.LectureStatus;
import com.codetest.codetesta.repository.EnrollmentRepository;
import com.codetest.codetesta.repository.LectureRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 수강 신청 서비스에 대한 통합 테스트
 */
@SpringBootTest
@Transactional
class EnrollmentServiceTest {

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private LectureRepository lectureRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Test
    @DisplayName("정원이 초과된 강의에 신청하면 예외가 발생한다")
    void enroll_fail_when_capacity_full() {
        // given
        Lecture lecture = Lecture.builder()
                .title("테스트 강의")
                .capacity(1)
                .currentEnrollment(1)
                .status(LectureStatus.OPEN)
                .price(10000L)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(30))
                .build();
        Lecture saved = lectureRepository.save(lecture);

        // when & then
        assertThrows(IllegalStateException.class, () -> {
            enrollmentService.enroll(saved.getId(), "classmate1");
        });
    }

    @Test
    @DisplayName("정원 내에서 신청하면 수강 신청이 성공한다")
    void enroll_success() {
        // given
        Lecture lecture = Lecture.builder()
                .title("테스트 강의")
                .capacity(10)
                .currentEnrollment(0)
                .status(LectureStatus.OPEN)
                .price(10000L)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(30))
                .build();
        Lecture saved = lectureRepository.save(lecture);

        // when
        enrollmentService.enroll(saved.getId(), "classmate1");

        // then
        Lecture updated = lectureRepository.findById(saved.getId()).get();
        assertThat(updated.getCurrentEnrollment()).isEqualTo(1);
        assertThat(enrollmentRepository.findAllByClassmateName("classmate1")).hasSize(1);
    }
}
