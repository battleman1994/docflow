package com.docflow.conversion.controller;

import com.docflow.common.dto.ApiResponse;
import com.docflow.conversion.service.PdfEditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/pdf")
@RequiredArgsConstructor
public class PdfEditController {

    private final PdfEditService pdfEditService;

    record MergeRequest(List<Long> documentIds) {}
    record SplitRequest(Long documentId, String mode, String span) {}
    record RotateRequest(Long documentId, int angle) {}
    record WatermarkRequest(Long documentId, String text, Map<String, String> options) {}
    record EncryptRequest(Long documentId, String userPassword, String ownerPassword) {}

    @PostMapping("/merge")
    public ApiResponse<Map<String, Object>> merge(Authentication auth, @RequestBody MergeRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var result = pdfEditService.mergePdfs(userId, req.documentIds);
        return ApiResponse.ok(result, "PDF 合并完成");
    }

    @PostMapping("/split")
    public ApiResponse<Map<String, Object>> split(Authentication auth, @RequestBody SplitRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var result = pdfEditService.splitPdf(userId, req.documentId, req.mode, req.span);
        return ApiResponse.ok(result, "PDF 拆分完成");
    }

    @PostMapping("/rotate")
    public ApiResponse<Map<String, Object>> rotate(Authentication auth, @RequestBody RotateRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var result = pdfEditService.rotatePdf(userId, req.documentId, req.angle);
        return ApiResponse.ok(result, "PDF 旋转完成");
    }

    @PostMapping("/watermark")
    public ApiResponse<Map<String, Object>> watermark(Authentication auth, @RequestBody WatermarkRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var result = pdfEditService.watermarkPdf(userId, req.documentId, req.text,
                req.options != null ? req.options : Map.of());
        return ApiResponse.ok(result, "水印添加完成");
    }

    @PostMapping("/encrypt")
    public ApiResponse<Map<String, Object>> encrypt(Authentication auth, @RequestBody EncryptRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var result = pdfEditService.encryptPdf(userId, req.documentId, req.userPassword, req.ownerPassword);
        return ApiResponse.ok(result, "PDF 加密完成");
    }

    @PostMapping("/convert-pdfa")
    public ApiResponse<Map<String, Object>> convertToPdfA(Authentication auth, @RequestBody Map<String, Long> body) {
        Long userId = (Long) auth.getPrincipal();
        var result = pdfEditService.convertToPdfA(userId, body.get("documentId"));
        return ApiResponse.ok(result, "PDF/A 转换完成");
    }
}
