package com.io.elasticsearchcoursesearch.controller;

import com.io.elasticsearchcoursesearch.dto.SearchResultDTO;
import com.io.elasticsearchcoursesearch.dto.SuggestionDTO;
import com.io.elasticsearchcoursesearch.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/search")
public class CourseSearchController {
    @Autowired
    private CourseService courseService;

    @GetMapping
    public ResponseEntity<SearchResultDTO> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(defaultValue = "upcoming") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        SearchResultDTO resultDto = courseService.searchCourse(q, minAge, maxAge, category, type, minPrice, maxPrice, startDate, sort, page, size);
        return new ResponseEntity<SearchResultDTO>(resultDto, HttpStatus.OK);
    }

    @GetMapping("/suggest")
    public ResponseEntity<SuggestionDTO> suggest(@RequestParam String q) {
        SuggestionDTO suggestions = courseService.suggestCourses(q);
        return new ResponseEntity<>(suggestions, HttpStatus.OK);
    }

}