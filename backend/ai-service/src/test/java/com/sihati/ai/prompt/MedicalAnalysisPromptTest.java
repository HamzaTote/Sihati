package com.sihati.ai.prompt;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MedicalAnalysisPromptTest {

    @Test
    void shouldContainMedicalDisclaimer() {
        assertThat(MedicalAnalysisPrompt.MEDICAL_DISCLAIMER)
                .contains("informational purposes only")
                .contains("does not constitute medical advice")
                .contains("healthcare provider");
    }

    @Test
    void systemPromptShouldContainRequiredInstructions() {
        String prompt = MedicalAnalysisPrompt.SYSTEM_PROMPT;

        assertThat(prompt)
                .contains("NEVER diagnose")
                .contains("NEVER use reassuring language")
                .contains("ALWAYS recommend consulting")
                .contains("plain language");
    }

    @Test
    void systemPromptShouldRequireJsonFormat() {
        String prompt = MedicalAnalysisPrompt.SYSTEM_PROMPT;

        assertThat(prompt)
                .contains("JSON")
                .contains("summary")
                .contains("explanations")
                .contains("metrics")
                .contains("suggestedQuestions")
                .contains("disclaimer");
    }

    @Test
    void systemPromptShouldIncludeStatusClassification() {
        String prompt = MedicalAnalysisPrompt.SYSTEM_PROMPT;

        assertThat(prompt)
                .contains("NORMAL")
                .contains("BORDERLINE")
                .contains("ABNORMAL");
    }

    @Test
    void shouldReturnBloodTestContextForBloodTestType() {
        String prompt = MedicalAnalysisPrompt.getSystemPromptForDocumentType("BLOOD_TEST");

        assertThat(prompt)
                .contains("Complete Blood Count")
                .contains("CBC")
                .contains("Hemoglobin")
                .contains(MedicalAnalysisPrompt.SYSTEM_PROMPT);
    }

    @Test
    void shouldReturnLipidPanelContextForLipidType() {
        String prompt = MedicalAnalysisPrompt.getSystemPromptForDocumentType("LIPID_PANEL");

        assertThat(prompt)
                .contains("Lipid Panel")
                .contains("cholesterol")
                .contains("LDL")
                .contains("HDL")
                .contains(MedicalAnalysisPrompt.SYSTEM_PROMPT);
    }

    @Test
    void shouldReturnMetabolicPanelContextForMetabolicType() {
        String prompt = MedicalAnalysisPrompt.getSystemPromptForDocumentType("METABOLIC_PANEL");

        assertThat(prompt)
                .contains("Metabolic Panel")
                .contains("Glucose")
                .contains("Creatinine")
                .contains(MedicalAnalysisPrompt.SYSTEM_PROMPT);
    }

    @Test
    void shouldReturnThyroidContextForThyroidType() {
        String prompt = MedicalAnalysisPrompt.getSystemPromptForDocumentType("THYROID");

        assertThat(prompt)
                .contains("Thyroid")
                .contains("TSH")
                .contains(MedicalAnalysisPrompt.SYSTEM_PROMPT);
    }

    @Test
    void shouldReturnGeneralContextForUnknownType() {
        String prompt = MedicalAnalysisPrompt.getSystemPromptForDocumentType("UNKNOWN");

        assertThat(prompt)
                .contains("medical document")
                .contains(MedicalAnalysisPrompt.SYSTEM_PROMPT);
    }
}
