package com.nv.bookingservice.infrastructure.proxy;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.utils.SecurityUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Repository;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.*;

/**
 * @author Tieppv
 * @date 12/8/2025 - 2:27 PM
 * Description:
 */
@Repository
@Slf4j
public class FileProxy {

    private static final String UPLOAD_IMAGE = "/api/v1/upload/S3-Upload";

    private RestTemplate restTemplate;

    @Resource
    private Environment env;
    @Resource
    private ApplicationConfig applicationConfig;

    @Resource
    ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    private void initializeRestTemplate() {
        if ("true".equalsIgnoreCase(env.getProperty("proxy.enabled"))) {
            Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(
                    env.getProperty("http.proxy.host"),
                    Integer.parseInt(env.getProperty("http.proxy.port"))
            ));
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setProxy(proxy);
            requestFactory.setConnectTimeout(300000); // 5 phút
            requestFactory.setReadTimeout(300000);
            this.restTemplate = new RestTemplate(requestFactory);
        } else {
            this.restTemplate = new RestTemplate();
        }
        this.mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    public List<String> uploadTicketQrImage(MultipartFile file) throws IOException {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        body.add("file", new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        });

        body.add("title", "Ticket QR Image");
        body.add("description", "Ticket QR Image");
        body.add("module", "ticket-qr-image");
        body.add("checksum", buildChecksum(file, "ticket-qr-image"));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity =
                new HttpEntity<>(body, headers);

        ResponseEntity<ResponseObject> response =
                restTemplate.exchange(applicationConfig.getBusinessUrl() + UPLOAD_IMAGE, HttpMethod.POST, requestEntity, ResponseObject.class);

        ResponseObject responseObject = response.getBody();
        if (responseObject == null) return new ArrayList<>();

        return mapper.convertValue(responseObject.getData(), new TypeReference<>() {});
    }

    private String buildChecksum(MultipartFile file, String module) {
        String checksum = "null" + Objects.requireNonNull(file.getOriginalFilename()).toLowerCase().replace(" ", "_")
                + "|" + 1 + "|" + module + applicationConfig.getChesumPrivateKey();
        log.info("Checksum: {}", checksum);
        String sha256 = SecurityUtils.Sha256(checksum);
        log.info("Sha256: {}", sha256);
        return sha256;
    }

    public ResponseObject executePost(String path, Map<String, Object> body) {
        String url = applicationConfig.getBusinessUrl() + path;
        if (body == null) body = new HashMap<>();

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, buildHeaders());

        try {
            ResponseEntity<ResponseObject> response = restTemplate.exchange(url, HttpMethod.POST, entity, ResponseObject.class);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            log.error("Upload Service POST error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
        }
        return null;
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        return headers;
    }

    public List<String> uploadFileStreamingBlocking(byte[] file, String encodedFilename) {
        WebClient webClient = WebClient.builder()
                .baseUrl(applicationConfig.getBusinessUrl() + UPLOAD_IMAGE)
                .build();

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("title", "file");
        builder.part("folder", "data_files/pdf_files");
        builder.part("module", "");
        builder.part("bucket", "cms");
        builder.part("isGenerateNameFile", true);

        InputStreamResource resource = new InputStreamResource(new ByteArrayInputStream(file)) {
            @Override
            public String getFilename() {
                return encodedFilename;
            }
            @Override
            public long contentLength() {
                return file.length;
            }
        };

        builder.part("file", resource)
                .filename(encodedFilename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM);

        String rawChecksum = "data_files/pdf_files"
                + encodedFilename.toLowerCase().replace(" ", "_")
                + "|" + 1
                + "|" + "NamVietVtvTr@vel2018";

        builder.part("checksum", SecurityUtils.sha256New(rawChecksum));

        MultiValueMap<String, HttpEntity<?>> multipartBody = builder.build();

        ResponseObject response = webClient.post()
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(multipartBody))
                .retrieve()
                .bodyToMono(ResponseObject.class)
                .toFuture()
                .join();

        if (response != null && response.getData() != null) {
            return mapper.convertValue(response.getData(), new TypeReference<>() {});
        }

        return Collections.emptyList();
    }
}
