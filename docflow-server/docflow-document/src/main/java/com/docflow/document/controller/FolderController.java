package com.docflow.document.controller;

import com.docflow.common.dto.ApiResponse;
import com.docflow.document.model.Folder;
import com.docflow.document.service.FolderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/folders")
@RequiredArgsConstructor
public class FolderController {

    private final FolderService folderService;

    record CreateRequest(String name, Long parentId) {}
    record UpdateRequest(String name, Long parentId) {}

    @GetMapping("/tree")
    public ApiResponse<List<Folder>> tree(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        var tree = folderService.getTree(userId);
        return ApiResponse.ok(tree);
    }

    @PostMapping
    public ApiResponse<Folder> create(Authentication auth, @RequestBody CreateRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var folder = folderService.create(userId, req.name, req.parentId);
        return ApiResponse.ok(folder, "文件夹已创建");
    }

    @PatchMapping("/{id}")
    public ApiResponse<Folder> update(Authentication auth, @PathVariable Long id, @RequestBody UpdateRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var folder = folderService.update(userId, id, req.name, req.parentId);
        return ApiResponse.ok(folder);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        folderService.delete(userId, id);
        return ApiResponse.ok(null, "文件夹已删除");
    }
}
