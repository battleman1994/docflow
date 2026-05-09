package com.docflow.conversion.controller;

import com.docflow.common.dto.ApiResponse;
import com.docflow.conversion.model.Conversion;
import com.docflow.conversion.service.ConversionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/conversions")
@RequiredArgsConstructor
public class ConversionController {

    private final ConversionService conversionService;

    record ConvertRequest(Long documentId, String targetFormat) {}
    record BatchConvertRequest(List<Long> documentIds, String targetFormat) {}

    @PostMapping
    public ApiResponse<Conversion> convert(Authentication auth, @RequestBody ConvertRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var conv = conversionService.submitConversion(userId, req.documentId, req.targetFormat);
        return ApiResponse.ok(conv, "转换任务已提交");
    }

    @PostMapping("/batch")
    public ApiResponse<List<Conversion>> batchConvert(Authentication auth, @RequestBody BatchConvertRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var convs = conversionService.batchConvert(userId, req.documentIds, req.targetFormat);
        return ApiResponse.ok(convs, "批量转换已提交");
    }

    @GetMapping
    public ApiResponse<List<Conversion>> list(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        var convs = conversionService.getUserConversions(userId);
        return ApiResponse.ok(convs);
    }

    @GetMapping("/{id}")
    public ApiResponse<Conversion> get(Authentication auth, @PathVariable Long id) {
        var conv = conversionService.getConversion(id);
        return ApiResponse.ok(conv);
    }
}
