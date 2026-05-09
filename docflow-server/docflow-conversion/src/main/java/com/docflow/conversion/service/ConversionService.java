package com.docflow.conversion.service;

import com.docflow.common.exception.BusinessException;
import com.docflow.conversion.client.GotenbergClient;
import com.docflow.conversion.config.RabbitMQConfig;
import com.docflow.conversion.model.Conversion;
import com.docflow.conversion.repository.ConversionRepository;
import com.docflow.document.model.Document;
import com.docflow.document.repository.DocumentRepository;
import com.docflow.storage.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ConversionService {

    private final ConversionRepository conversionRepository;
    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final GotenbergClient gotenbergClient;
    private final RabbitTemplate rabbitTemplate;
    private final ConversionWebSocketHandler webSocketHandler;

    public ConversionService(
            ConversionRepository conversionRepository,
            DocumentRepository documentRepository,
            FileStorageService fileStorageService,
            GotenbergClient gotenbergClient,
            @Autowired(required = false) RabbitTemplate rabbitTemplate,
            ConversionWebSocketHandler webSocketHandler) {
        this.conversionRepository = conversionRepository;
        this.documentRepository = documentRepository;
        this.fileStorageService = fileStorageService;
        this.gotenbergClient = gotenbergClient;
        this.rabbitTemplate = rabbitTemplate;
        this.webSocketHandler = webSocketHandler;
    }

    private static final Map<String, String> FORMAT_TO_EXT = Map.of(
            "pdf", "pdf", "docx", "docx", "html", "html", "md", "md", "png", "png", "jpg", "jpg"
    );

    @Transactional
    public Conversion submitConversion(Long userId, Long documentId, String targetFormat) {
        Document doc = documentRepository.findByIdAndOwnerId(documentId, userId)
                .orElseThrow(() -> BusinessException.notFound("文档不存在"));

        Conversion conv = Conversion.builder()
                .documentId(documentId)
                .userId(userId)
                .sourceFormat(doc.getFileExtension())
                .targetFormat(targetFormat)
                .status(Conversion.Status.PENDING)
                .build();
        conv = conversionRepository.save(conv);

        if (rabbitTemplate != null) {
            rabbitTemplate.convertAndSend(RabbitMQConfig.CONVERSION_QUEUE, conv.getId());
        } else {
            processConversion(conv.getId());
        }
        log.info("Conversion submitted: id={}, source={}, target={}", conv.getId(), doc.getFileExtension(), targetFormat);
        return conv;
    }

    @Transactional
    public List<Conversion> batchConvert(Long userId, List<Long> documentIds, String targetFormat) {
        return documentIds.stream()
                .map(id -> submitConversion(userId, id, targetFormat))
                .toList();
    }

    public List<Conversion> getUserConversions(Long userId) {
        return conversionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Conversion getConversion(Long id) {
        return conversionRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("转换任务不存在"));
    }

    @RabbitListener(queues = RabbitMQConfig.CONVERSION_QUEUE, autoStartup = "false")
    @Transactional
    public void processConversion(Long conversionId) {
        Conversion conversion = conversionRepository.findById(conversionId).orElse(null);
        if (conversion == null) return;

        try {
            conversion.setStatus(Conversion.Status.PROCESSING);
            conversion.setProgressPercent(10);
            conversionRepository.save(conversion);
            webSocketHandler.sendProgress(conversion.getUserId(), conversionId, 10, "PROCESSING");

            Document doc = documentRepository.findById(conversion.getDocumentId())
                    .orElseThrow(() -> new RuntimeException("Source document not found"));
            byte[] sourceBytes = fileStorageService.download(doc.getFilePath());

            conversion.setProgressPercent(40);
            conversionRepository.save(conversion);
            webSocketHandler.sendProgress(conversion.getUserId(), conversionId, 40, "PROCESSING");

            byte[] result = executeConversion(sourceBytes, doc.getOriginalFilename(),
                    conversion.getSourceFormat(), conversion.getTargetFormat());

            conversion.setProgressPercent(80);
            conversionRepository.save(conversion);
            webSocketHandler.sendProgress(conversion.getUserId(), conversionId, 80, "PROCESSING");

            String targetExt = FORMAT_TO_EXT.getOrDefault(conversion.getTargetFormat(), conversion.getTargetFormat());
            String resultFilename = stripExtension(doc.getOriginalFilename()) + "." + targetExt;
            String resultPath = fileStorageService.upload(
                    "conversions/" + conversion.getUserId(),
                    resultFilename,
                    "application/" + targetExt,
                    result);

            conversion.setResultFilePath(resultPath);
            conversion.setStatus(Conversion.Status.COMPLETED);
            conversion.setProgressPercent(100);
            conversionRepository.save(conversion);
            webSocketHandler.sendProgress(conversion.getUserId(), conversionId, 100, "COMPLETED");

            log.info("Conversion completed: id={}", conversionId);
        } catch (Exception e) {
            log.error("Conversion failed: id={}", conversionId, e);
            conversion.setStatus(Conversion.Status.FAILED);
            conversion.setErrorMessage(e.getMessage());
            conversion.setRetryCount(conversion.getRetryCount() + 1);
            conversionRepository.save(conversion);
            webSocketHandler.sendProgress(conversion.getUserId(), conversionId, 0, "FAILED");
        }
    }

    private byte[] executeConversion(byte[] source, String filename, String sourceExt, String targetExt) {
        return switch (sourceExt.toLowerCase()) {
            case "pdf" -> switch (targetExt.toLowerCase()) {
                case "png" -> gotenbergClient.screenshotUrl("file://" + filename);
                default -> throw new UnsupportedOperationException("Unsupported: PDF → " + targetExt);
            };
            case "html", "htm", "md" -> switch (targetExt.toLowerCase()) {
                case "pdf" -> sourceExt.equals("md")
                        ? gotenbergClient.convertMarkdownToPdf(source, Map.of())
                        : gotenbergClient.convertHtmlToPdf(source, Map.of());
                default -> throw new UnsupportedOperationException("Unsupported: " + sourceExt + " → " + targetExt);
            };
            case "docx", "doc", "xlsx", "xls", "pptx", "ppt" -> switch (targetExt.toLowerCase()) {
                case "pdf" -> gotenbergClient.convertOfficeToPdf(source, filename);
                default -> throw new UnsupportedOperationException("Unsupported: " + sourceExt + " → " + targetExt);
            };
            default -> throw new UnsupportedOperationException("Unsupported conversion: " + sourceExt + " → " + targetExt);
        };
    }

    private String stripExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot == -1 ? filename : filename.substring(0, dot);
    }
}
