package com.sihati.ai.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StructuredAnalysisResponseTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void shouldParseValidJsonResponse() throws Exception {
        String json = """
                {
                  "summary": "This is a blood test result.",
                  "explanations": [
                    {
                      "term": "LDL Cholesterol",
                      "value": "145 mg/dL",
                      "explanation": "LDL is often called bad cholesterol."
                    }
                  ],
                  "metrics": [
                    {
                      "name": "LDL Cholesterol",
                      "value": 145.0,
                      "unit": "mg/dL",
                      "referenceRange": "< 100 optimal",
                      "status": "BORDERLINE"
                    }
                  ],
                  "suggestedQuestions": [
                    "What lifestyle changes could help?"
                  ],
                  "disclaimer": "This is not medical advice."
                }
                """;

        StructuredAnalysisResponse response = objectMapper.readValue(json, StructuredAnalysisResponse.class);

        assertThat(response.summary()).isEqualTo("This is a blood test result.");
        assertThat(response.explanations()).hasSize(1);
        assertThat(response.explanations().get(0).term()).isEqualTo("LDL Cholesterol");
        assertThat(response.metrics()).hasSize(1);
        assertThat(response.metrics().get(0).status()).isEqualTo(MetricStatus.BORDERLINE);
        assertThat(response.suggestedQuestions()).containsExactly("What lifestyle changes could help?");
        assertThat(response.disclaimer()).isEqualTo("This is not medical advice.");
    }

    @Test
    void shouldHandleMissingOptionalFields() throws Exception {
        String json = """
                {
                  "summary": "Basic summary only."
                }
                """;

        StructuredAnalysisResponse response = objectMapper.readValue(json, StructuredAnalysisResponse.class);

        assertThat(response.summary()).isEqualTo("Basic summary only.");
        assertThat(response.explanations()).isNull();
        assertThat(response.metrics()).isNull();
        assertThat(response.suggestedQuestions()).isNull();
        assertThat(response.disclaimer()).isNull();
    }

    @Test
    void shouldHandleEmptyArrays() throws Exception {
        String json = """
                {
                  "summary": "No metrics found.",
                  "explanations": [],
                  "metrics": [],
                  "suggestedQuestions": [],
                  "disclaimer": "Disclaimer text."
                }
                """;

        StructuredAnalysisResponse response = objectMapper.readValue(json, StructuredAnalysisResponse.class);

        assertThat(response.summary()).isEqualTo("No metrics found.");
        assertThat(response.explanations()).isEmpty();
        assertThat(response.metrics()).isEmpty();
        assertThat(response.suggestedQuestions()).isEmpty();
    }

    @Test
    void shouldParseAllMetricStatuses() throws Exception {
        String json = """
                {
                  "summary": "Test",
                  "metrics": [
                    {"name": "A", "value": 1.0, "unit": "x", "referenceRange": "1-2", "status": "NORMAL"},
                    {"name": "B", "value": 2.0, "unit": "x", "referenceRange": "1-2", "status": "BORDERLINE"},
                    {"name": "C", "value": 3.0, "unit": "x", "referenceRange": "1-2", "status": "ABNORMAL"}
                  ]
                }
                """;

        StructuredAnalysisResponse response = objectMapper.readValue(json, StructuredAnalysisResponse.class);

        assertThat(response.metrics()).hasSize(3);
        assertThat(response.metrics().get(0).status()).isEqualTo(MetricStatus.NORMAL);
        assertThat(response.metrics().get(1).status()).isEqualTo(MetricStatus.BORDERLINE);
        assertThat(response.metrics().get(2).status()).isEqualTo(MetricStatus.ABNORMAL);
    }

    @Test
    void shouldIgnoreUnknownFields() throws Exception {
        String json = """
                {
                  "summary": "Test summary",
                  "unknownField": "should be ignored",
                  "anotherUnknown": 123
                }
                """;

        StructuredAnalysisResponse response = objectMapper.readValue(json, StructuredAnalysisResponse.class);

        assertThat(response.summary()).isEqualTo("Test summary");
    }

    @Test
    void emptyFactoryShouldReturnEmptyResponse() {
        StructuredAnalysisResponse response = StructuredAnalysisResponse.empty();

        assertThat(response.summary()).isEmpty();
        assertThat(response.explanations()).isEmpty();
        assertThat(response.metrics()).isEmpty();
        assertThat(response.suggestedQuestions()).isEmpty();
        assertThat(response.disclaimer()).isEmpty();
    }

    @Test
    void fallbackFactoryShouldReturnPlainTextSummary() {
        String plainText = "This is plain text that couldn't be parsed.";
        String disclaimer = "Medical disclaimer.";

        StructuredAnalysisResponse response = StructuredAnalysisResponse.fallback(plainText, disclaimer);

        assertThat(response.summary()).isEqualTo(plainText);
        assertThat(response.explanations()).isEmpty();
        assertThat(response.metrics()).isEmpty();
        assertThat(response.suggestedQuestions()).isNotEmpty();
        assertThat(response.disclaimer()).isEqualTo(disclaimer);
    }
}
