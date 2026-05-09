package com.docflow.document.repository;

import com.docflow.document.model.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    @Query("SELECT d FROM Document d WHERE d.ownerId = :ownerId AND d.deleted = false " +
           "AND (:folderId IS NULL OR d.folder.id = :folderId) " +
           "AND (:keyword IS NULL OR LOWER(d.title) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY d.updatedAt DESC")
    Page<Document> findByOwner(
            @Param("ownerId") Long ownerId,
            @Param("folderId") Long folderId,
            @Param("keyword") String keyword,
            Pageable pageable);

    @Query("SELECT d FROM Document d WHERE d.ownerId = :ownerId AND d.deleted = true ORDER BY d.deletedAt DESC")
    Page<Document> findTrashByOwner(@Param("ownerId") Long ownerId, Pageable pageable);

    Optional<Document> findByIdAndOwnerId(Long id, Long ownerId);

    List<Document> findByFolderId(Long folderId);

    long countByOwnerIdAndDeletedFalse(Long ownerId);
}
