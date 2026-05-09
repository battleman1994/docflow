package com.docflow.share.repository;

import com.docflow.share.model.ShareLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShareLinkRepository extends JpaRepository<ShareLink, Long> {
    Optional<ShareLink> findByToken(String token);
    List<ShareLink> findByCreatedByOrderByCreatedAtDesc(Long createdBy);
    List<ShareLink> findByDocumentId(Long documentId);
}
