package com.io.elasticsearchcoursesearch.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SuggestionDTO {
    private List<String> suggestion;
}
