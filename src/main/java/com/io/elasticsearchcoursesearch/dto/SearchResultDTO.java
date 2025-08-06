package com.io.elasticsearchcoursesearch.dto;

import com.io.elasticsearchcoursesearch.document.CourseDocument;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SearchResultDTO {
    private long total;
    private List<CourseDocument> courses;
}