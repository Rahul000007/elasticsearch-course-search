package com.io.elasticsearchcoursesearch.service.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.search.CompletionSuggestOption;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import com.io.elasticsearchcoursesearch.document.CourseDocument;
import com.io.elasticsearchcoursesearch.dto.SearchResultDTO;
import com.io.elasticsearchcoursesearch.dto.SuggestionDTO;
import com.io.elasticsearchcoursesearch.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl implements CourseService {


    @Autowired
    private ElasticsearchClient elasticsearchClient;

    @Override
    public SearchResultDTO searchCourse(String q, Integer minAge, Integer maxAge, String category, String type,
                                        Double minPrice, Double maxPrice, Instant startDate,
                                        String sort, int page, int size) {

        BoolQuery.Builder query = new BoolQuery.Builder();

        // Full-text search on title and description
        if (q != null && !q.isBlank()) {
            query.must(new MultiMatchQuery.Builder()
                    .query(q)
                    .fields(List.of("title^2", "description"))
                    .fuzziness("AUTO")
                    .build()._toQuery());
        }

        // Age range filter
        if (minAge != null || maxAge != null) {
            RangeQuery.Builder ageRange = new RangeQuery.Builder().field("minAge");
            if (minAge != null) ageRange.gte(JsonData.of(minAge));
            if (maxAge != null) ageRange.lte(JsonData.of(maxAge));
            query.filter(ageRange.build()._toQuery());
        }

        // Category filter
        if (category != null) {
            query.filter(new TermQuery.Builder()
                    .field("category")
                    .value(category)
                    .build()._toQuery());
        }

        // Type filter
        if (type != null) {
            query.filter(new TermQuery.Builder()
                    .field("type")
                    .value(type)
                    .build()._toQuery());
        }

        // Price range filter
        if (minPrice != null || maxPrice != null) {
            RangeQuery.Builder priceRange = new RangeQuery.Builder().field("price");
            if (minPrice != null) priceRange.gte(JsonData.of(minPrice));
            if (maxPrice != null) priceRange.lte(JsonData.of(maxPrice));
            query.filter(priceRange.build()._toQuery());
        }

        // Start date filter
        if (startDate != null) {
            query.filter(new RangeQuery.Builder()
                    .field("nextSessionDate")
                    .lte(JsonData.of(startDate.toString()))
                    .build()._toQuery());
        }

        // Sorting
        SortOptions sortOptions;
        if ("priceAsc".equals(sort)) {
            sortOptions = new SortOptions.Builder()
                    .field(new FieldSort.Builder().field("price").order(SortOrder.Asc).build())
                    .build();
        } else if ("priceDesc".equals(sort)) {
            sortOptions = new SortOptions.Builder()
                    .field(new FieldSort.Builder().field("price").order(SortOrder.Desc).build())
                    .build();
        } else {
            sortOptions = new SortOptions.Builder()
                    .field(new FieldSort.Builder().field("nextSessionDate").order(SortOrder.Asc).build())
                    .build();
        }

        // Build the search request
        SearchRequest searchRequest = new SearchRequest.Builder()
                .index("courses")
                .query(query.build()._toQuery())
                .sort(sortOptions)
                .from(page * size)
                .size(size)
                .build();

        try {
            SearchResponse<CourseDocument> response = elasticsearchClient.search(searchRequest, CourseDocument.class);

            List<CourseDocument> documents = response.hits().hits().stream()
                    .map(Hit::source)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            Long totalResult = response.hits().total().value();

            return new SearchResultDTO(totalResult, documents);
        } catch (Exception e) {
            throw new RuntimeException("Search failed: " + e.getMessage(), e);
        }
    }


    @Override
    public SuggestionDTO suggestCourses(String partialTitle) {
        if (partialTitle == null || partialTitle.isBlank()) {
            return new SuggestionDTO(List.of());
        }

        SearchRequest searchRequest = new SearchRequest.Builder()
                .index("courses")
                .suggest(s -> s
                        .text(partialTitle)
                        .suggesters("title-suggest", su -> su
                                .completion(c -> c
                                        .field("suggest")
                                        .size(10)
                                        .skipDuplicates(true))))
                .build();

        try {
            SearchResponse<Void> response = elasticsearchClient.search(searchRequest, Void.class);
            List<String> suggestions = response.suggest().get("title-suggest").stream()
                    .flatMap(s -> s.completion().options().stream())
                    .map(CompletionSuggestOption::text)
                    .collect(Collectors.toList());
            return new SuggestionDTO(suggestions);
        } catch (Exception e) {
            throw new RuntimeException("Autocomplete failed: " + e.getMessage(), e);
        }
    }

}
