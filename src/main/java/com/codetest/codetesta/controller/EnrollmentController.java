package com.codetest.codetesta.controller;

import com.codetest.codetesta.domain.Enrollment;
import com.codetest.codetesta.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 수강 신청 관련 API를 제공하는 컨트롤러
 */
@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    @PostMapping
    public Object enroll(@RequestParam Long lectureId, @RequestParam String classmateName) {
        return enrollmentService.enroll(lectureId, classmateName);
    }

    @PostMapping("/{id}/confirm")
    public void confirm(@PathVariable Long id) {
        enrollmentService.confirmPayment(id);
    }

    @PostMapping("/{id}/cancel")
    public void cancel(@PathVariable Long id) {
        enrollmentService.cancelEnrollment(id);
    }

    @GetMapping("/my")
    public List<Enrollment> myEnrollments(
            @RequestParam String classmateName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return enrollmentService.getMyEnrollments(classmateName, page, size);
    }

    @GetMapping("/lecture/{lectureId}")
    public List<Enrollment> lecturerClassmates(@PathVariable Long lectureId) {
        return enrollmentService.getLecturerClassmates(lectureId);
    }
}
