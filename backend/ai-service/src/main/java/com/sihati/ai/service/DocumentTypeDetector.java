package com.sihati.ai.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Pattern;

@Component
public class DocumentTypeDetector {

    public enum DocumentType {
        BLOOD_TEST,
        LIPID_PANEL,
        METABOLIC_PANEL,
        THYROID,
        LIVER_PANEL,
        GENERAL
    }

    private static final Map<DocumentType, Pattern> TYPE_PATTERNS = Map.of(
            DocumentType.BLOOD_TEST, Pattern.compile(
                    "(?i)(CBC|complete\\s+blood\\s+count|hemoglobin|hematocrit|WBC|RBC|platelet|MCV|MCH|MCHC|white\\s+blood|red\\s+blood)"),
            DocumentType.LIPID_PANEL, Pattern.compile(
                    "(?i)(lipid|cholesterol|LDL|HDL|triglyceride|VLDL|lipoprotein)"),
            DocumentType.METABOLIC_PANEL, Pattern.compile(
                    "(?i)(metabolic|CMP|BMP|glucose|creatinine|BUN|sodium|potassium|chloride|CO2|calcium|electrolyte)"),
            DocumentType.THYROID, Pattern.compile(
                    "(?i)(thyroid|TSH|T3|T4|thyroxine|triiodothyronine)"),
            DocumentType.LIVER_PANEL, Pattern.compile(
                    "(?i)(liver|hepatic|ALT|AST|ALP|bilirubin|albumin|GGT|alkaline\\s+phosphatase)")
    );

    public DocumentType detectType(String extractedText) {
        if (extractedText == null || extractedText.isBlank()) {
            return DocumentType.GENERAL;
        }

        int maxMatches = 0;
        DocumentType bestMatch = DocumentType.GENERAL;

        for (Map.Entry<DocumentType, Pattern> entry : TYPE_PATTERNS.entrySet()) {
            var matcher = entry.getValue().matcher(extractedText);
            int matchCount = 0;
            while (matcher.find()) {
                matchCount++;
            }
            if (matchCount > maxMatches) {
                maxMatches = matchCount;
                bestMatch = entry.getKey();
            }
        }

        return bestMatch;
    }

    public String getTypeString(DocumentType type) {
        return type.name();
    }
}
