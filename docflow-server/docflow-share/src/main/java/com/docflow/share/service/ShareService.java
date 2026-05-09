package com.docflow.share.service;

import com.docflow.common.exception.BusinessException;
import com.docflow.document.model.Document;
import com.docflow.document.repository.DocumentRepository;
import com.docflow.share.model.ShareLink;
import com.docflow.share.repository.ShareLinkRepository;
import com.docflow.storage.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ShareService {

    private final ShareLinkRepository shareLinkRepository;
    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public ShareLink createShare(Long userId, Long documentId, String permission,
                                  String password, Instant expiresAt, Integer maxViews) {
        Document doc = documentRepository.findByIdAndOwnerId(documentId, userId)
                .orElseThrow(() -> BusinessException.notFound("文档不存在"));

        byte[] tokenBytes = new byte[32];
        random.nextBytes(tokenBytes);
        String token = HexFormat.of().formatHex(tokenBytes);

        var share = ShareLink.builder()
                .token(token)
                .documentId(documentId)
                .createdBy(userId)
                .permission(ShareLink.Permission.valueOf(permission != null ? permission : "VIEW"))
                .password(password != null ? passwordEncoder.encode(password) : null)
                .expiresAt(expiresAt)
                .maxViews(maxViews)
                .build();

        return shareLinkRepository.save(share);
    }

    public List<ShareLink> listShares(Long userId) {
        return shareLinkRepository.findByCreatedByOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void revokeShare(Long userId, Long shareId) {
        ShareLink share = shareLinkRepository.findById(shareId)
                .orElseThrow(() -> BusinessException.notFound("分享链接不存在"));
        if (!share.getCreatedBy().equals(userId)) {
            throw BusinessException.forbidden("无权操作");
        }
        share.setRevoked(true);
        shareLinkRepository.save(share);
    }

    @Transactional
    public Map<String, Object> accessShare(String token, String password) {
        ShareLink share = shareLinkRepository.findByToken(token)
                .orElseThrow(() -> BusinessException.notFound("分享链接不存在或已失效"));

        if (share.isRevoked()) {
            throw BusinessException.notFound("分享链接已被撤销");
        }

        if (share.getExpiresAt() != null && share.getExpiresAt().isBefore(Instant.now())) {
            throw BusinessException.notFound("分享链接已过期");
        }

        if (share.getMaxViews() != null && share.getMaxViews() > 0 && share.getViewCount() >= share.getMaxViews()) {
            throw BusinessException.notFound("分享链接已达到最大访问次数");
        }

        if (share.getPassword() != null) {
            if (password == null || !passwordEncoder.matches(password, share.getPassword())) {
                throw BusinessException.unauthorized("访问需要密码");
            }
        }

        share.setViewCount(share.getViewCount() + 1);
        shareLinkRepository.save(share);

        Document doc = documentRepository.findById(share.getDocumentId())
                .orElseThrow(() -> BusinessException.notFound("文档不存在"));

        String presignedUrl = fileStorageService.presignedUrl(doc.getFilePath(), 5);

        return Map.of(
                "document", doc,
                "share", share,
                "presignedUrl", presignedUrl
        );
    }

    public Map<String, Object> getShareInfo(String token) {
        ShareLink share = shareLinkRepository.findByToken(token)
                .orElseThrow(() -> BusinessException.notFound("分享链接不存在"));
        Document doc = documentRepository.findById(share.getDocumentId())
                .orElseThrow(() -> BusinessException.notFound("文档不存在"));
        return Map.of("document", doc, "share", share);
    }
}
