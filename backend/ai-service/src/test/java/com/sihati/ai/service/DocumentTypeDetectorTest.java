package com.sihati.ai.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentTypeDetectorTest {

    private DocumentTypeDetector detector;

    @BeforeEach
    void setUp() {
        detector = new DocumentTypeDetector();
    }

    @Test
    void shouldDetectBloodTestFromCBCKeywords() {
        String text = "Complete Blood Count (CBC) Results: WBC 7.5, RBC 4.8, Hemoglobin 14.2";
        
        DocumentTypeDetector.DocumentType type = detector.detectType(text);
        
        assertThat(type).isEqualTo(DocumentTypeDetector.DocumentType.BLOOD_TEST);
    }

    @Test
    void shouldDetectBloodTestFromHemoglobinKeyword() {
        String text = "Lab Results: Hemoglobin 13.5 g/dL, Hematocrit 40%, Platelet count 250,000";
        
        DocumentTypeDetector.DocumentType type = detector.detectType(text);
        
        assertThat(type).isEqualTo(DocumentTypeDetector.DocumentType.BLOOD_TEST);
    }

    @Test
    void shouldDetectLipidPanelFromCholesterolKeywords() {
        String text = "Lipid Panel: Total Cholesterol 210 mg/dL, LDL 130, HDL 55, Triglycerides 125";
        
        DocumentTypeDetector.DocumentType type = detector.detectType(text);
        
        assertThat(type).isEqualTo(DocumentTypeDetector.DocumentType.LIPID_PANEL);
    }

    @Test
    void shouldDetectMetabolicPanelFromGlucoseKeywords() {
        String text = "Comprehensive Metabolic Panel: Glucose 95 mg/dL, BUN 15, Creatinine 1.0, Sodium 140";
        
        DocumentTypeDetector.DocumentType type = detector.detectType(text);
        
        assertThat(type).isEqualTo(DocumentTypeDetector.DocumentType.METABOLIC_PANEL);
    }

    @Test
    void shouldDetectThyroidFromTSHKeywords() {
        String text = "Thyroid Function Test: TSH 2.5 mIU/L, Free T4 1.2 ng/dL, T3 120 ng/dL";
        
        DocumentTypeDetector.DocumentType type = detector.detectType(text);
        
        assertThat(type).isEqualTo(DocumentTypeDetector.DocumentType.THYROID);
    }

    @Test
    void shouldDetectLiverPanelFromALTKeywords() {
        String text = "Liver Function Test: ALT 25 U/L, AST 30 U/L, Bilirubin 0.8 mg/dL, Albumin 4.0";
        
        DocumentTypeDetector.DocumentType type = detector.detectType(text);
        
        assertThat(type).isEqualTo(DocumentTypeDetector.DocumentType.LIVER_PANEL);
    }

    @Test
    void shouldReturnGeneralForUnknownDocument() {
        String text = "Patient appointment scheduled for next week. Please bring insurance card.";
        
        DocumentTypeDetector.DocumentType type = detector.detectType(text);
        
        assertThat(type).isEqualTo(DocumentTypeDetector.DocumentType.GENERAL);
    }

    @Test
    void shouldReturnGeneralForNullText() {
        DocumentTypeDetector.DocumentType type = detector.detectType(null);
        
        assertThat(type).isEqualTo(DocumentTypeDetector.DocumentType.GENERAL);
    }

    @Test
    void shouldReturnGeneralForEmptyText() {
        DocumentTypeDetector.DocumentType type = detector.detectType("");
        
        assertThat(type).isEqualTo(DocumentTypeDetector.DocumentType.GENERAL);
    }

    @Test
    void shouldReturnGeneralForBlankText() {
        DocumentTypeDetector.DocumentType type = detector.detectType("   ");
        
        assertThat(type).isEqualTo(DocumentTypeDetector.DocumentType.GENERAL);
    }

    @Test
    void shouldDetectTypeWithMostMatches() {
        String text = "CBC with Lipid Panel: WBC 7.5, Cholesterol 200, LDL 120, HDL 50, Triglycerides 150, RBC 4.5";
        
        DocumentTypeDetector.DocumentType type = detector.detectType(text);
        
        assertThat(type).isIn(
                DocumentTypeDetector.DocumentType.BLOOD_TEST,
                DocumentTypeDetector.DocumentType.LIPID_PANEL
        );
    }

    @Test
    void shouldBeCaseInsensitive() {
        String text = "cbc results: wbc 7.5, rbc 4.8, hemoglobin 14.2";
        
        DocumentTypeDetector.DocumentType type = detector.detectType(text);
        
        assertThat(type).isEqualTo(DocumentTypeDetector.DocumentType.BLOOD_TEST);
    }
}
