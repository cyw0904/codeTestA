package com.codetest.codetesta.service;

import com.codetest.codetesta.domain.Enrollment;
import com.codetest.codetesta.domain.EnrollmentStatus;
import com.codetest.codetesta.domain.Lecture;
import com.codetest.codetesta.domain.Waitlist;
import com.codetest.codetesta.repository.ClassmateRepository;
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
import java.util.stream.Collectors;

/**
 * 수강 신청 관련 비즈니스 로직을 처리하는 서비스
 */
@Service
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final LectureRepository lectureRepository;
    private final WaitlistRepository waitlistRepository;
    private final ClassmateRepository classmateRepository;

    private void validateClassmate(String classmateName) {
        classmateRepository.findByName(classmateName)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 수강생입니다: " + classmateName));
    }

    @Transactional
    public Object enroll(Long lectureId, String classmateName) {
        validateClassmate(classmateName);

        Lecture lecture = lectureRepository.findById(lectureId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 강의입니다."));

        if (!lecture.canEnroll()) {
            Waitlist waitlist = Waitlist.builder()
                    .lectureId(lectureId)
                    .classmateName(classmateName)
                    .createdAt(LocalDateTime.now())
                    .build();
            return waitlistRepository.save(waitlist);
        }

        int updatedRows = lectureRepository.incrementCurrentEnrollmentWithLock(lectureId);
        if (updatedRows == 0) {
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
        
        validateClassmate(enrollment.getClassmateName());

        enrollment.confirm();
        enrollmentRepository.save(enrollment);
    }

    @Transactional
    public void cancelEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 신청 내역입니다."));

        validateClassmate(enrollment.getClassmateName());

        if (!enrollment.isCancellable()) {
            throw new IllegalStateException("취소 가능한 기간이 지났거나 이미 취소된 상태입니다.");
        }

        enrollment.cancel();
        enrollmentRepository.save(enrollment);

        processWaitlist(enrollment.getLectureId());
    }

    private void processWaitlist(Long lectureId) {
        Optional<Waitlist> firstWaiting = waitlistRepository.findFirstByLectureIdOrderByCreatedAtAsc(lectureId);
        
        if (firstWaiting.isPresent()) {
            Waitlist waiting = firstWaiting.get();
            Enrollment enrollment = Enrollment.builder()
                    .lectureId(lectureId)
                    .classmateName(waiting.getClassmateName())
                    .status(EnrollmentStatus.PENDING)
                    .createdAt(LocalDateTime.now())
                    .build();
            enrollmentRepository.save(enrollment);
            waitlistRepository.delete(waiting);
        } else {
            lectureRepository.decrementCurrentEnrollment(lectureId);
        }
    }

    public List<Enrollment> getMyEnrollments(String classmateName, int page, int size) {
        validateClassmate(classmateName);
        return enrollmentRepository.findAllByClassmateName(classmateName, PageRequest.of(page, size));
    }

    public List<Enrollment> getLecturerClassmates(Long lectureId) {
        List<Enrollment> allEnrollments = enrollmentRepository.findAllByLectureId(lectureId);
        return allEnrollments.stream()
                .filter(enrollment -> enrollment.getStatus() != EnrollmentStatus.CANCELLED)
                .collect(Collectors.toList());
    }
}
