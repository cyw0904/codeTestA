package com.codetest.codetesta.controller;

import com.codetest.codetesta.domain.Classmate;
import com.codetest.codetesta.repository.ClassmateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 수강생 관련 API를 제공하는 컨트롤러
 */
@RestController
@RequestMapping("/api/classmates")
@RequiredArgsConstructor
public class ClassmateController {
    private final ClassmateRepository classmateRepository;

    @PostMapping
    public Classmate registerClassmate(@RequestBody Classmate classmate) {
        return classmateRepository.save(classmate);
    }
}
