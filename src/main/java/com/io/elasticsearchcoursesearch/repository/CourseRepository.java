package com.io.elasticsearchcoursesearch.repository;

import com.io.elasticsearchcoursesearch.document.CourseDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface CourseRepository extends ElasticsearchRepository<CourseDocument, String> {
}
