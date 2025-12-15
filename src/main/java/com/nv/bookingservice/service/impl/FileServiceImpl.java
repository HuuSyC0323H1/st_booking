package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.infrastructure.proxy.FileProxy;
import com.nv.bookingservice.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.UUID;

/**
 * @author Tieppv
 * @date 12/8/2025 - 1:52 PM
 * Description:
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class FileServiceImpl implements FileService {
    private final FileProxy fileProxy;

    @Override
    public String convertBase64ToPng(String base64) {
        MultipartFile file;
        try {
            file = base64ToMultipartPng(base64);
            return fileProxy.uploadTicketQrImage(file).getFirst();
        } catch (Exception e) {
            log.error(e.getMessage());
        }

        return "";
    }

    @SuppressWarnings("java:S112")
    private MultipartFile base64ToMultipartPng(String base64) {
        if (base64.contains(",")) {
            base64 = base64.split(",")[1];
        }

        byte[] data = Base64.getDecoder().decode(base64);

        String filename = "ticket_qr_"
                + System.currentTimeMillis()
                + "_" + UUID.randomUUID()
                + ".png";

        return new MockMultipartFile(
                "file",
                filename,
                "image/png",
                data
        );
    }
}
