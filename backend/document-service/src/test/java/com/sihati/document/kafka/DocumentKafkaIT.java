package com.sihati.document.kafka;

import com.sihati.document.dto.DocumentUploadedEvent;
import com.sihati.document.dto.OcrCompletedEvent;
import com.sihati.document.dto.OcrFailedEvent;
import com.sihati.document.entity.Document;
import com.sihati.document.entity.DocumentStatus;
import com.sihati.document.listener.OcrResultListener;
import com.sihati.document.publisher.DocumentEventPublisher;
import com.sihati.document.repository.DocumentRepository;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@EmbeddedKafka(
    partitions = 1,
    topics = {"document.uploaded", "ocr.completed", "ocr.failed"},
    brokerProperties = {"listeners=PLAINTEXT://localhost:9093", "port=9093"}
)
@ActiveProfiles("test")
@DirtiesContext
class DocumentKafkaIT {

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Autowired
    private DocumentEventPublisher documentEventPublisher;

    @Autowired
    private OcrResultListener ocrResultListener;

    @Autowired
    private DocumentRepository documentRepository;

    private Consumer<String, DocumentUploadedEvent> consumer;

    @BeforeEach
    void setUp() {
        Map<String, Object> consumerProps = KafkaTestUtils.consumerProps("test-group", "true", embeddedKafkaBroker);
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(JsonDeserializer.TRUSTED_PACKAGES, "com.sihati.*");
        consumerProps.put(JsonDeserializer.VALUE_DEFAULT_TYPE, DocumentUploadedEvent.class.getName());

        ConsumerFactory<String, DocumentUploadedEvent> cf = new DefaultKafkaConsumerFactory<>(
            consumerProps,
            new StringDeserializer(),
            new JsonDeserializer<>(DocumentUploadedEvent.class)
        );

        consumer = cf.createConsumer();
        consumer.subscribe(Collections.singletonList("document.uploaded"));
    }

    @Test
    void documentEventPublisher_shouldPublishEventToKafka() {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String filePath = "/uploads/test.pdf";
        String fileType = "application/pdf";

        documentEventPublisher.publishDocumentUploaded(documentId, userId, filePath, fileType);

        ConsumerRecord<String, DocumentUploadedEvent> record = KafkaTestUtils.getSingleRecord(
            consumer, "document.uploaded", Duration.ofSeconds(10)
        );

        assertNotNull(record);
        assertEquals(documentId.toString(), record.key());
        assertEquals(documentId, record.value().documentId());
        assertEquals(userId, record.value().userId());
        assertEquals(filePath, record.value().filePath());
        assertEquals(fileType, record.value().fileType());
    }

    @Test
    void ocrResultListener_shouldUpdateDocumentOnOcrCompleted() {
        UUID documentId = UUID.randomUUID();
        String extractedText = "Sample OCR extracted text";

        Document document = new Document();
        document.setId(documentId);
        document.setUserId(UUID.randomUUID());
        document.setFilename("test.pdf");
        document.setStoragePath("/uploads/test.pdf");
        document.setContentType("application/pdf");
        document.setFileSize(1024L);
        document.setStatus(DocumentStatus.PROCESSING);
        documentRepository.save(document);

        UUID userId = document.getUserId();
        OcrCompletedEvent event = new OcrCompletedEvent(documentId, userId, extractedText);
        ocrResultListener.handleOcrCompleted(event);

        Document updatedDocument = documentRepository.findById(documentId).orElseThrow();
        assertEquals(DocumentStatus.COMPLETED, updatedDocument.getStatus());
    }

    @Test
    void ocrResultListener_shouldUpdateDocumentOnOcrFailed() {
        UUID documentId = UUID.randomUUID();
        String errorMessage = "OCR processing failed";

        Document document = new Document();
        document.setId(documentId);
        document.setUserId(UUID.randomUUID());
        document.setFilename("test.pdf");
        document.setStoragePath("/uploads/test.pdf");
        document.setContentType("application/pdf");
        document.setFileSize(1024L);
        document.setStatus(DocumentStatus.PROCESSING);
        documentRepository.save(document);

        OcrFailedEvent event = new OcrFailedEvent(documentId, errorMessage);
        ocrResultListener.handleOcrFailed(event);

        Document updatedDocument = documentRepository.findById(documentId).orElseThrow();
        assertEquals(DocumentStatus.FAILED, updatedDocument.getStatus());
    }
}
