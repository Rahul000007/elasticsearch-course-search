package com.io.elasticsearchcoursesearch.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.io.elasticsearchcoursesearch.document.CourseDocument;
import com.io.elasticsearchcoursesearch.repository.CourseRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer {

    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ElasticsearchClient elasticsearchClient;

    @PostConstruct
    public void init() throws Exception {
        if (elasticsearchClient.indices().exists(e -> e.index("courses")).value()) {
            elasticsearchClient.indices().delete(d -> d.index("courses"));
        }

        elasticsearchClient.indices().create(c -> c
                .index("courses")
                .mappings(m -> m
                        .properties("id", p -> p.keyword(k -> k))
                        .properties("title", p -> p.text(t -> t))
                        .properties("description", p -> p.text(t -> t))
                        .properties("category", p -> p.keyword(k -> k))
                        .properties("type", p -> p.keyword(k -> k))
                        .properties("gradeRange", p -> p.keyword(k -> k))
                        .properties("minAge", p -> p.integer(i -> i))
                        .properties("maxAge", p -> p.integer(i -> i))
                        .properties("price", p -> p.double_(d -> d))
                        .properties("nextSessionDate", p -> p.date(d -> d.format("uuuu-MM-dd'T'HH:mm:ss'Z'")))
                        .properties("suggest", p -> p.completion(cmp -> cmp))
                )
        );
        List<CourseDocument> courses = objectMapper.readValue(
                new ClassPathResource("sample-courses.json").getInputStream(),
                new TypeReference<List<CourseDocument>>() {
                }
        );
        courses.forEach(course -> course.setSuggest(course.getTitle()));
        courseRepository.saveAll(courses);
    }
}