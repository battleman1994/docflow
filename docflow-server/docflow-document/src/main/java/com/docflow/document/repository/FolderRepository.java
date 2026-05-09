package com.docflow.document.repository;

import com.docflow.document.model.Folder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FolderRepository extends JpaRepository<Folder, Long> {
    List<Folder> findByOwnerIdAndDeletedFalseAndParentIsNullOrderBySortOrder(Long ownerId);
    List<Folder> findByParentIdAndDeletedFalseOrderBySortOrder(Long parentId);
    Optional<Folder> findByIdAndOwnerId(Long id, Long ownerId);
    boolean existsByNameAndParentIdAndOwnerId(String name, Long parentId, Long ownerId);
}
