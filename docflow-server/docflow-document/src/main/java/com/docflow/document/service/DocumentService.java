package com.docflow.document.service;

import com.docflow.common.dto.PageResult;
import com.docflow.common.exception.BusinessException;
import com.docflow.document.model.Document;
import com.docflow.document.model.Folder;
import com.docflow.document.repository.DocumentRepository;
import com.docflow.document.repository.FolderRepository;
import com.docflow.storage.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final FolderRepository folderRepository;
    private final FileStorageService fileStorageService;

    private static final List<String> ALLOWED_EXTENSIONS = List.of(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "html", "htm", "md", "txt", "csv", "json", "xml", "yaml", "yml",
            "png", "jpg", "jpeg", "gif", "webp", "svg", "bmp",
            "zip", "rar", "7z", "tar", "gz"
    );

    @Transactional
    public List<Document> uploadFiles(Long userId, List<MultipartFile> files, Long folderId) {
        Folder folder = null;
        if (folderId != null) {
            folder = folderRepository.findByIdAndOwnerId(folderId, userId)
                    .orElseThrow(() -> BusinessException.notFound("文件夹不存在"));
        }

        List<Document> docs = new ArrayList<>();
        for (MultipartFile file : files) {
            String originalName = Objects.requireNonNull(file.getOriginalFilename());
            String extension = getExtension(originalName).toLowerCase();

            if (!ALLOWED_EXTENSIONS.contains(extension)) {
                throw BusinessException.badRequest("不支持的文件格式: " + extension);
            }

            String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
            String objectPath;
            try {
                objectPath = fileStorageService.upload("documents/" + userId, originalName, contentType,
                        file.getInputStream(), file.getSize());
            } catch (IOException e) {
                throw new RuntimeException("文件上传失败", e);
            }

            Document doc = Document.builder()
                    .title(originalName)
                    .originalFilename(originalName)
                    .filePath(objectPath)
                    .mimeType(contentType)
                    .fileSize(file.getSize())
                    .fileExtension(extension)
                    .ownerId(userId)
                    .folder(folder)
                    .build();

            docs.add(documentRepository.save(doc));
        }
        return docs;
    }

    public PageResult<Document> listDocuments(Long userId, int page, int size, Long folderId, String keyword) {
        var pageResult = documentRepository.findByOwner(userId, folderId, keyword, PageRequest.of(page, size));
        return new PageResult<>(pageResult.getContent(), page, size, pageResult.getTotalElements(), pageResult.getTotalPages());
    }

    public Document getDocument(Long userId, Long id) {
        return documentRepository.findByIdAndOwnerId(id, userId)
                .orElseThrow(() -> BusinessException.notFound("文档不存在"));
    }

    @Transactional
    public Document updateDocument(Long userId, Long id, String title, Long folderId, String tags, String description) {
        Document doc = getDocument(userId, id);
        if (title != null) doc.setTitle(title);
        if (folderId != null) {
            Folder folder = folderRepository.findByIdAndOwnerId(folderId, userId)
                    .orElseThrow(() -> BusinessException.notFound("文件夹不存在"));
            doc.setFolder(folder);
        }
        if (tags != null) doc.setTags(tags);
        if (description != null) doc.setDescription(description);
        return documentRepository.save(doc);
    }

    @Transactional
    public void softDelete(Long userId, Long id) {
        Document doc = getDocument(userId, id);
        doc.setDeleted(true);
        doc.setDeletedAt(Instant.now());
        documentRepository.save(doc);
    }

    @Transactional
    public Document restore(Long userId, Long id) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("文档不存在"));
        if (!doc.getOwnerId().equals(userId)) {
            throw BusinessException.forbidden("无权操作");
        }
        doc.setDeleted(false);
        doc.setDeletedAt(null);
        return documentRepository.save(doc);
    }

    public PageResult<Document> listTrash(Long userId, int page, int size) {
        var pageResult = documentRepository.findTrashByOwner(userId, PageRequest.of(page, size));
        return new PageResult<>(pageResult.getContent(), page, size, pageResult.getTotalElements(), pageResult.getTotalPages());
    }

    @Transactional
    public void permanentDelete(Long userId, Long id) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("文档不存在"));
        if (!doc.getOwnerId().equals(userId)) {
            throw BusinessException.forbidden("无权操作");
        }
        fileStorageService.delete(doc.getFilePath());
        if (doc.getThumbnailPath() != null) fileStorageService.delete(doc.getThumbnailPath());
        documentRepository.delete(doc);
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot == -1 ? "" : filename.substring(dot + 1);
    }
}
