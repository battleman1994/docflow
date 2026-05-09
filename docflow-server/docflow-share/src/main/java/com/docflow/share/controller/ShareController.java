package com.docflow.share.controller;

import com.docflow.common.dto.ApiResponse;
import com.docflow.share.model.ShareLink;
import com.docflow.share.service.ShareService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ShareController {

    private final ShareService shareService;

    record CreateShareRequest(Long documentId, String permission, String password, Instant expiresAt, Integer maxViews) {}
    record AccessShareRequest(String password) {}

    @PostMapping("/shares")
    public ApiResponse<ShareLink> create(Authentication auth, @RequestBody CreateShareRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var share = shareService.createShare(userId, req.documentId, req.permission,
                req.password, req.expiresAt, req.maxViews);
        return ApiResponse.ok(share, "分享链接已创建");
    }

    @GetMapping("/shares")
    public ApiResponse<List<ShareLink>> list(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        var shares = shareService.listShares(userId);
        return ApiResponse.ok(shares);
    }

    @DeleteMapping("/shares/{id}")
    public ApiResponse<Void> revoke(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        shareService.revokeShare(userId, id);
        return ApiResponse.ok(null, "分享链接已撤销");
    }

    @GetMapping("/public/shares/{token}")
    public ApiResponse<Map<String, Object>> getInfo(@PathVariable String token) {
        var info = shareService.getShareInfo(token);
        return ApiResponse.ok(info);
    }

    @PostMapping("/public/shares/{token}/access")
    public ApiResponse<Map<String, Object>> access(
            @PathVariable String token,
            @RequestBody(required = false) AccessShareRequest req) {
        var result = shareService.accessShare(token, req != null ? req.password : null);
        return ApiResponse.ok(result);
    }
}
