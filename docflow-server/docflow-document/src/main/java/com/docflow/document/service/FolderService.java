package com.docflow.document.service;

import com.docflow.common.exception.BusinessException;
import com.docflow.document.model.Folder;
import com.docflow.document.repository.DocumentRepository;
import com.docflow.document.repository.FolderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FolderService {

    private final FolderRepository folderRepository;
    private final DocumentRepository documentRepository;

    public List<Folder> getTree(Long userId) {
        return folderRepository.findByOwnerIdAndDeletedFalseAndParentIsNullOrderBySortOrder(userId);
    }

    @Transactional
    public Folder create(Long userId, String name, Long parentId) {
        Folder parent = null;
        if (parentId != null) {
            parent = folderRepository.findByIdAndOwnerId(parentId, userId)
                    .orElseThrow(() -> BusinessException.notFound("父文件夹不存在"));
        }
        if (folderRepository.existsByNameAndParentIdAndOwnerId(name, parentId, userId)) {
            throw BusinessException.conflict("同名文件夹已存在");
        }
        return folderRepository.save(Folder.builder()
                .name(name).ownerId(userId).parent(parent).build());
    }

    @Transactional
    public Folder update(Long userId, Long id, String name, Long parentId) {
        Folder folder = folderRepository.findByIdAndOwnerId(id, userId)
                .orElseThrow(() -> BusinessException.notFound("文件夹不存在"));
        if (name != null) folder.setName(name);
        if (parentId != null) {
            if (parentId.equals(id)) throw BusinessException.badRequest("不能移动到自身");
            Folder parent = folderRepository.findByIdAndOwnerId(parentId, userId)
                    .orElseThrow(() -> BusinessException.notFound("目标文件夹不存在"));
            folder.setParent(parent);
        }
        return folderRepository.save(folder);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Folder folder = folderRepository.findByIdAndOwnerId(id, userId)
                .orElseThrow(() -> BusinessException.notFound("文件夹不存在"));
        var docs = documentRepository.findByFolderId(id);
        for (var doc : docs) {
            doc.setFolder(null);
            doc.setDeleted(true);
            doc.setDeletedAt(java.time.Instant.now());
            documentRepository.save(doc);
        }
        folderRepository.delete(folder);
    }
}
