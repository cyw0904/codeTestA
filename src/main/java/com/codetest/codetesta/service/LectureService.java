package com.codetest.codetesta.service;

import com.codetest.codetesta.domain.Lecture;
import com.codetest.codetesta.domain.LectureStatus;
import com.codetest.codetesta.repository.LectureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * 강의 관련 비즈니스 로직을 처리하는 서비스
 */
@Service
@RequiredArgsConstructor
public class LectureService {
    private final LectureRepository lectureRepository;

    @Transactional
    public Lecture registerLecture(Lecture lecture) {
        return lectureRepository.save(lecture);
    }

    public List<Lecture> getLectures(LectureStatus status) {
        if (status != null) {
            return lectureRepository.findAllByStatus(status);
        }
        return StreamSupport.stream(lectureRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());
    }

    public Lecture getLectureDetail(Long id) {
        return lectureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 강의입니다."));
    }

    @Transactional
    public void updateStatus(Long id, LectureStatus status) {
        Lecture lecture = getLectureDetail(id);
        Lecture updatedLecture = Lecture.builder()
                .id(lecture.getId())
                .title(lecture.getTitle())
                .description(lecture.getDescription())
                .price(lecture.getPrice())
                .capacity(lecture.getCapacity())
                .currentEnrollment(lecture.getCurrentEnrollment())
                .startDate(lecture.getStartDate())
                .endDate(lecture.getEndDate())
                .status(status)
                .build();
        lectureRepository.save(updatedLecture);
    }
}
