package com.linkx.backend.controller;

import com.linkx.backend.service.IQrCodeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/links")
public class QrCodeController {

    private final IQrCodeService qrCodeService;


    // Constructor Injection

    @Autowired
    public QrCodeController(IQrCodeService qrCodeService) {

        this.qrCodeService = qrCodeService;
    }


    // Preview QR Code

    @GetMapping("/{id}/qr-code")
    public ResponseEntity<byte[]> previewQrCode(
            @PathVariable Long id) {

        byte[] qrCode = qrCodeService.generateQrCode(id);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.noStore())
                .body(qrCode);
    }


    // Download QR Code

    @GetMapping("/{id}/qr-code/download")
    public ResponseEntity<byte[]> downloadQrCode(
            @PathVariable Long id) {

        byte[] qrCode = qrCodeService.generateQrCode(id);

        String fileName = "linkx-qr-" + id + ".png";

        ContentDisposition contentDisposition =
                ContentDisposition.attachment()
                        .filename(fileName)
                        .build();

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition.toString()
                )
                .cacheControl(CacheControl.noStore())
                .body(qrCode);
    }
}