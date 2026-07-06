package com.codetest.codetesta.controller;

import com.codetest.codetesta.domain.Lecture;
import com.codetest.codetesta.domain.LectureStatus;
import com.codetest.codetesta.service.LectureService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 강의 관련 API를 제공하는 컨트롤러
 */
@RestController
@RequestMapping("/api/lectures")
@RequiredArgsConstructor
public class LectureController {
    private final LectureService lectureService;

    @PostMapping
    public Lecture register(@RequestBody Lecture lecture) {
        return lectureService.registerLecture(lecture);
    }

    @GetMapping
    public List<Lecture> list(@RequestParam(required = false) LectureStatus status) {
        return lectureService.getLectures(status);
    }

    @GetMapping("/{id}")
    public Lecture detail(@PathVariable Long id) {
        return lectureService.getLectureDetail(id);
    }

    @PatchMapping("/{id}/status")
    public void updateStatus(@PathVariable Long id, @RequestParam LectureStatus status) {
        lectureService.updateStatus(id, status);
    }
}
