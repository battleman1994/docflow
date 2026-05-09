package com.docflow.conversion.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Component
public class GotenbergClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public GotenbergClient(@Value("${docflow.gotenberg.base-url}") String baseUrl) {
        this.restTemplate = new RestTemplate();
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public byte[] convertOfficeToPdf(byte[] document, String filename) {
        return postMultipart("/forms/libreoffice/convert", document, filename, Map.of());
    }

    public byte[] convertHtmlToPdf(byte[] html, Map<String, String> options) {
        return postMultipart("/forms/chromium/convert/html", html, "index.html", options);
    }

    public byte[] convertMarkdownToPdf(byte[] markdown, Map<String, String> options) {
        return postMultipart("/forms/chromium/convert/markdown", markdown, "index.md", options);
    }

    public byte[] convertUrlToPdf(String url, Map<String, String> options) {
        var body = new LinkedMultiValueMap<String, Object>();
        body.add("url", url);
        options.forEach(body::add);

        var headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        var entity = new HttpEntity<>(body, headers);
        var response = restTemplate.exchange(
                baseUrl + "/forms/chromium/convert/url",
                HttpMethod.POST, entity, byte[].class);
        return response.getBody();
    }

    public byte[] screenshotUrl(String url) {
        var body = new LinkedMultiValueMap<String, Object>();
        body.add("url", url);

        var headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        var entity = new HttpEntity<>(body, headers);
        var response = restTemplate.exchange(
                baseUrl + "/forms/chromium/screenshot/url",
                HttpMethod.POST, entity, byte[].class);
        return response.getBody();
    }

    public byte[] mergePdfs(byte[][] pdfs) {
        var body = new LinkedMultiValueMap<String, Object>();
        for (int i = 0; i < pdfs.length; i++) {
            var filename = "file" + (i + 1) + ".pdf";
            body.add("files", new ByteArrayResource(pdfs[i]) {
                @Override
                public String getFilename() {
                    return filename;
                }
            });
        }

        var headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        var entity = new HttpEntity<>(body, headers);
        var response = restTemplate.exchange(
                baseUrl + "/forms/pdfengines/merge",
                HttpMethod.POST, entity, byte[].class);
        return response.getBody();
    }

    public byte[] splitPdf(byte[] pdf, String mode, String span) {
        var body = buildPdfMultipart(pdf, "file.pdf",
                Map.of("splitMode", mode, "splitSpan", span));
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        var entity = new HttpEntity<>(body, headers);
        var response = restTemplate.exchange(
                baseUrl + "/forms/pdfengines/split",
                HttpMethod.POST, entity, byte[].class);
        return response.getBody();
    }

    public byte[] watermarkPdf(byte[] pdf, String text, Map<String, String> options) {
        var opts = new java.util.HashMap<>(options);
        opts.put("text", text);
        var body = buildPdfMultipart(pdf, "file.pdf", opts);
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        var entity = new HttpEntity<>(body, headers);
        var response = restTemplate.exchange(
                baseUrl + "/forms/pdfengines/watermark",
                HttpMethod.POST, entity, byte[].class);
        return response.getBody();
    }

    public byte[] encryptPdf(byte[] pdf, String userPassword, String ownerPassword) {
        var body = buildPdfMultipart(pdf, "file.pdf",
                Map.of("userPassword", userPassword, "ownerPassword", ownerPassword));
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        var entity = new HttpEntity<>(body, headers);
        var response = restTemplate.exchange(
                baseUrl + "/forms/pdfengines/encrypt",
                HttpMethod.POST, entity, byte[].class);
        return response.getBody();
    }

    private byte[] postMultipart(String path, byte[] document, String filename, Map<String, String> fields) {
        var body = buildPdfMultipart(document, filename, fields);
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        var entity = new HttpEntity<>(body, headers);
        var response = restTemplate.exchange(
                baseUrl + path, HttpMethod.POST, entity, byte[].class);
        return response.getBody();
    }

    private MultiValueMap<String, Object> buildPdfMultipart(byte[] file, String filename, Map<String, String> fields) {
        var body = new LinkedMultiValueMap<String, Object>();
        body.add("files", new ByteArrayResource(file) {
            @Override
            public String getFilename() {
                return filename;
            }
        });
        fields.forEach(body::add);
        return body;
    }
}
