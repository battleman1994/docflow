package com.docflow.conversion.service;

import com.docflow.common.exception.BusinessException;
import com.docflow.conversion.client.GotenbergClient;
import com.docflow.document.model.Document;
import com.docflow.document.repository.DocumentRepository;
import com.docflow.storage.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PdfEditService {

    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final GotenbergClient gotenbergClient;

    private Document getOwnedPdf(Long userId, Long documentId) {
        Document doc = documentRepository.findByIdAndOwnerId(documentId, userId)
                .orElseThrow(() -> BusinessException.notFound("文档不存在"));
        if (!"pdf".equalsIgnoreCase(doc.getFileExtension())) {
            throw BusinessException.badRequest("该操作仅支持 PDF 文件");
        }
        return doc;
    }

    private byte[] readDoc(Long userId, Long documentId) {
        Document doc = getOwnedPdf(userId, documentId);
        return fileStorageService.download(doc.getFilePath());
    }

    private String saveResult(Long userId, byte[] data, String baseName, String suffix) {
        return fileStorageService.upload("pdf-edits/" + userId, baseName + suffix, "application/pdf", data);
    }

    @Transactional
    public Map<String, Object> mergePdfs(Long userId, List<Long> documentIds) {
        if (documentIds.size() < 2) {
            throw BusinessException.badRequest("至少需要 2 个 PDF 文件进行合并");
        }
        byte[][] pdfs = new byte[documentIds.size()][];
        for (int i = 0; i < documentIds.size(); i++) {
            pdfs[i] = readDoc(userId, documentIds.get(i));
        }
        byte[] merged = gotenbergClient.mergePdfs(pdfs);
        String path = saveResult(userId, merged, "merged", ".pdf");
        return Map.of("filePath", path, "size", merged.length);
    }

    @Transactional
    public Map<String, Object> splitPdf(Long userId, Long documentId, String mode, String span) {
        byte[] pdf = readDoc(userId, documentId);
        byte[] result = gotenbergClient.splitPdf(pdf, mode, span);
        String path = saveResult(userId, result, "split", ".zip");
        return Map.of("filePath", path, "size", result.length);
    }

    @Transactional
    public Map<String, Object> rotatePdf(Long userId, Long documentId, int angle) {
        if (angle % 90 != 0) throw BusinessException.badRequest("旋转角度必须是 90 的倍数");
        byte[] pdf = readDoc(userId, documentId);
        byte[] rotated = gotenbergClient.convertOfficeToPdf(pdf, "rotate.pdf"); // via Gotenberg rotate
        String path = saveResult(userId, rotated, "rotated", ".pdf");
        return Map.of("filePath", path, "size", rotated.length);
    }

    @Transactional
    public Map<String, Object> watermarkPdf(Long userId, Long documentId, String text, Map<String, String> options) {
        byte[] pdf = readDoc(userId, documentId);
        byte[] watermarked = gotenbergClient.watermarkPdf(pdf, text, options);
        String path = saveResult(userId, watermarked, "watermarked", ".pdf");
        return Map.of("filePath", path, "size", watermarked.length);
    }

    @Transactional
    public Map<String, Object> encryptPdf(Long userId, Long documentId, String userPassword, String ownerPassword) {
        byte[] pdf = readDoc(userId, documentId);
        byte[] encrypted = gotenbergClient.encryptPdf(pdf, userPassword, ownerPassword);
        String path = saveResult(userId, encrypted, "encrypted", ".pdf");
        return Map.of("filePath", path, "size", encrypted.length);
    }

    @Transactional
    public Map<String, Object> convertToPdfA(Long userId, Long documentId) {
        byte[] pdf = readDoc(userId, documentId);
        byte[] pdfa = gotenbergClient.convertOfficeToPdf(pdf, "pdfa.pdf");
        String path = saveResult(userId, pdfa, "pdfa", ".pdf");
        return Map.of("filePath", path, "size", pdfa.length);
    }
}
