package com.io.elasticsearchcoursesearch.service;

import com.io.elasticsearchcoursesearch.dto.SearchResultDTO;
import com.io.elasticsearchcoursesearch.dto.SuggestionDTO;
import java.time.Instant;

public interface CourseService {
    SearchResultDTO searchCourse(String q, Integer minAge, Integer maxAge, String category, String type,
                                 Double minPrice, Double maxPrice, Instant startDate,
                                 String sort, int page, int size);

    SuggestionDTO suggestCourses(String partialTitle);

}
