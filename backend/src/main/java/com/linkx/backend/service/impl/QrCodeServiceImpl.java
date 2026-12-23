package com.linkx.backend.service.impl;

import com.linkx.backend.dto.response.LinkResponse;
import com.linkx.backend.service.ILinkService;
import com.linkx.backend.service.IQrCodeService;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class QrCodeServiceImpl implements IQrCodeService {

    private static final int QR_WIDTH = 300;
    private static final int QR_HEIGHT = 300;

    private final ILinkService linkService;


    // Constructor Injection

    @Autowired
    public QrCodeServiceImpl(ILinkService linkService) {

        this.linkService = linkService;
    }


    // Generate QR Code

    @Override
    public byte[] generateQrCode(Long linkId) {

        // Retrieve link and verify ownership

        LinkResponse link = linkService.getMyLink(linkId);


        // Get shortened URL

        String shortUrl = link.shortUrl();


        try {

            // Create QR Code Writer

            QRCodeWriter qrCodeWriter = new QRCodeWriter();


            // Generate QR Code Matrix

            BitMatrix bitMatrix = qrCodeWriter.encode(
                    shortUrl,
                    BarcodeFormat.QR_CODE,
                    QR_WIDTH,
                    QR_HEIGHT
            );


            // Create in-memory output stream

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();


            // Convert matrix into PNG image

            MatrixToImageWriter.writeToStream(
                    bitMatrix,
                    "PNG",
                    outputStream
            );


            // Return PNG image bytes

            return outputStream.toByteArray();

        } catch (WriterException | IOException e) {

            throw new IllegalStateException(
                    "Unable to generate QR code",
                    e
            );
        }
    }
}