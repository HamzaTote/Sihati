package com.sihati.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Explanation(
        String term,
        String value,
        String explanation
) {
}
