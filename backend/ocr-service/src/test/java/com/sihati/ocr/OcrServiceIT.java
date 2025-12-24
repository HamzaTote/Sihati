package com.sihati.ocr;

import com.sihati.ocr.dto.DocumentUploadedEvent;
import com.sihati.ocr.dto.OcrCompletedEvent;
import com.sihati.ocr.dto.OcrFailedEvent;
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
import org.springframework.kafka.core.KafkaTemplate;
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
    brokerProperties = {"listeners=PLAINTEXT://localhost:9094", "port=9094"}
)
@ActiveProfiles("test")
@DirtiesContext
class OcrServiceIT {

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    private Consumer<String, OcrFailedEvent> failedEventConsumer;

    @BeforeEach
    void setUp() {
        Map<String, Object> consumerProps = KafkaTestUtils.consumerProps("ocr-test-group", "true", embeddedKafkaBroker);
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(JsonDeserializer.TRUSTED_PACKAGES, "com.sihati.*");

        ConsumerFactory<String, OcrFailedEvent> cf = new DefaultKafkaConsumerFactory<>(
            consumerProps,
            new StringDeserializer(),
            new JsonDeserializer<>(OcrFailedEvent.class)
        );

        failedEventConsumer = cf.createConsumer();
        failedEventConsumer.subscribe(Collections.singletonList("ocr.failed"));
    }

    @Test
    void ocrService_shouldPublishFailedEventForNonExistentFile() throws Exception {
        UUID documentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String filePath = "/nonexistent/file.pdf";
        String fileType = "application/pdf";

        DocumentUploadedEvent event = new DocumentUploadedEvent(documentId, userId, filePath, fileType);
        
        kafkaTemplate.send("document.uploaded", documentId.toString(), event).get();

        ConsumerRecord<String, OcrFailedEvent> record = KafkaTestUtils.getSingleRecord(
            failedEventConsumer, "ocr.failed", Duration.ofSeconds(30)
        );

        assertNotNull(record);
        assertEquals(documentId.toString(), record.key());
        assertEquals(documentId, record.value().documentId());
        assertNotNull(record.value().errorMessage());
    }
}
