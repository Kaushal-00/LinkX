package com.linkx.backend.service;

public interface IQrCodeService {

    byte[] generateQrCode(Long linkId);

}