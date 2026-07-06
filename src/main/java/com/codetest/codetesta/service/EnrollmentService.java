package com.codetest.codetesta.service;

import com.codetest.codetesta.domain.Enrollment;
import com.codetest.codetesta.domain.EnrollmentStatus;
import com.codetest.codetesta.domain.Lecture;
import com.codetest.codetesta.domain.Waitlist;
import com.codetest.codetesta.repository.ClassmateRepository; // ClassmateRepository import 추가
import com.codetest.codetesta.repository.EnrollmentRepository;
import com.codetest.codetesta.repository.LectureRepository;
import com.codetest.codetesta.repository.WaitlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 수강 신청 관련 비즈니스 로직을 처리하는 서비스
 */
@Service
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final LectureRepository lectureRepository;
    private final WaitlistRepository waitlistRepository;
    private final ClassmateRepository classmateRepository; // ClassmateRepository 주입

    // 학생 존재 여부 확인 메서드
    private void validateClassmate(String classmateName) {
        classmateRepository.findByName(classmateName)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 수강생입니다: " + classmateName));
    }

    @Transactional
    public Object enroll(Long lectureId, String classmateName) {
        validateClassmate(classmateName); // 학생 인증 추가

        Lecture lecture = lectureRepository.findById(lectureId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 강의입니다."));

        if (!lecture.canEnroll()) {
            // 정원 초과 시 대기열 등록 (선택 구현)
            Waitlist waitlist = Waitlist.builder()
                    .lectureId(lectureId)
                    .classmateName(classmateName)
                    .createdAt(LocalDateTime.now())
                    .build();
            return waitlistRepository.save(waitlist);
        }

        // 동시성 제어를 위한 업데이트 시도
        int updatedRows = lectureRepository.incrementCurrentEnrollmentWithLock(lectureId);
        if (updatedRows == 0) {
            // 다시 한번 확인 후 대기열 등록
            Waitlist waitlist = Waitlist.builder()
                    .lectureId(lectureId)
                    .classmateName(classmateName)
                    .createdAt(LocalDateTime.now())
                    .build();
            return waitlistRepository.save(waitlist);
        }

        Enrollment enrollment = Enrollment.builder()
                .lectureId(lectureId)
                .classmateName(classmateName)
                .status(EnrollmentStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public void confirmPayment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 신청 내역입니다."));
        
        validateClassmate(enrollment.getClassmateName()); // 학생 인증 추가

        enrollment.confirm();
        enrollmentRepository.save(enrollment);
    }

    @Transactional
    public void cancelEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 신청 내역입니다."));

        validateClassmate(enrollment.getClassmateName()); // 학생 인증 추가

        if (!enrollment.isCancellable()) {
            throw new IllegalStateException("취소 가능한 기간이 지났거나 이미 취소된 상태입니다.");
        }

        enrollment.cancel();
        enrollmentRepository.save(enrollment);

        // 정원 복구 후 대기열에서 자동 승계 시도 (선택 구현)
        processWaitlist(enrollment.getLectureId());
    }

    private void processWaitlist(Long lectureId) {
        Optional<Waitlist> firstWaiting = waitlistRepository.findFirstByLectureIdOrderByCreatedAtAsc(lectureId);
        
        if (firstWaiting.isPresent()) {
            Waitlist waiting = firstWaiting.get();
            // 대기자 수강 신청 처리 (정원은 이미 취소 건에 의해 한 자리 비어 있음)
            Enrollment enrollment = Enrollment.builder()
                    .lectureId(lectureId)
                    .classmateName(waiting.getClassmateName())
                    .status(EnrollmentStatus.PENDING)
                    .createdAt(LocalDateTime.now())
                    .build();
            enrollmentRepository.save(enrollment);
            waitlistRepository.delete(waiting);
        } else {
            // 대기자가 없으면 단순히 정원 감소
            lectureRepository.decrementCurrentEnrollment(lectureId);
        }
    }

    public List<Enrollment> getMyEnrollments(String classmateName, int page, int size) {
        validateClassmate(classmateName); // 학생 인증 추가
        return enrollmentRepository.findAllByClassmateName(classmateName, PageRequest.of(page, size));
    }

    public List<Enrollment> getLecturerClassmates(Long lectureId) {
        // 이 메서드는 크리에이터 전용이므로 학생 인증을 건너뜁니다.
        return enrollmentRepository.findAllByLectureId(lectureId);
    }
}
