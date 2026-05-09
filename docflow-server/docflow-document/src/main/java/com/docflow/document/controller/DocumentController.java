package com.docflow.document.controller;

import com.docflow.common.dto.ApiResponse;
import com.docflow.common.dto.PageResult;
import com.docflow.document.model.Document;
import com.docflow.document.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    record UpdateRequest(String title, Long folderId, String tags, String description) {}

    @PostMapping
    public ApiResponse<List<Document>> upload(
            Authentication auth,
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "folderId", required = false) Long folderId) {
        Long userId = (Long) auth.getPrincipal();
        var docs = documentService.uploadFiles(userId, files, folderId);
        return ApiResponse.ok(docs, "上传成功");
    }

    @GetMapping
    public ApiResponse<PageResult<Document>> list(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long folderId,
            @RequestParam(required = false) String keyword) {
        Long userId = (Long) auth.getPrincipal();
        var result = documentService.listDocuments(userId, page, size, folderId, keyword);
        return ApiResponse.ok(result);
    }

    @GetMapping("/trash")
    public ApiResponse<PageResult<Document>> trash(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) auth.getPrincipal();
        var result = documentService.listTrash(userId, page, size);
        return ApiResponse.ok(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<Document> get(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        var doc = documentService.getDocument(userId, id);
        return ApiResponse.ok(doc);
    }

    @PatchMapping("/{id}")
    public ApiResponse<Document> update(
            Authentication auth,
            @PathVariable Long id,
            @RequestBody UpdateRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var doc = documentService.updateDocument(userId, id, req.title, req.folderId, req.tags, req.description);
        return ApiResponse.ok(doc);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        documentService.softDelete(userId, id);
        return ApiResponse.ok(null, "已移入回收站");
    }

    @PostMapping("/{id}/restore")
    public ApiResponse<Document> restore(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        var doc = documentService.restore(userId, id);
        return ApiResponse.ok(doc, "已恢复");
    }
}
