package com.sihati.document.repository;

import com.sihati.document.entity.Document;
import com.sihati.document.entity.DocumentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {

    List<Document> findByUserIdOrderByCreatedAtDesc(UUID userId);

    Page<Document> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    Optional<Document> findByIdAndUserId(UUID id, UUID userId);

    List<Document> findAllByIdInAndUserId(List<UUID> ids, UUID userId);

    long countByUserId(UUID userId);

    long countByUserIdAndCreatedAtAfter(UUID userId, Instant after);

    long countByUserIdAndStatus(UUID userId, DocumentStatus status);

    @Query("SELECT d FROM Document d WHERE d.userId = :userId " +
           "AND (:status IS NULL OR d.status = :status) " +
           "AND (:startDate IS NULL OR d.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR d.createdAt < :endDate) " +
           "AND (:search IS NULL OR LOWER(d.filename) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Document> findByUserIdFiltered(
            @Param("userId") UUID userId,
            @Param("status") DocumentStatus status,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            @Param("search") String search,
            Pageable pageable);
}
