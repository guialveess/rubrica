package com.contratai.assinatura.infrastructure.qrcode;

import com.contratai.assinatura.application.port.GeradorDeQrCode;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

@Component
public class ZxingGeradorDeQrCode implements GeradorDeQrCode {

    @Override
    public byte[] gerarPng(String conteudo, int tamanhoEmPixels) {
        try {
            Map<EncodeHintType, Object> opcoes = new EnumMap<>(EncodeHintType.class);
            opcoes.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            opcoes.put(EncodeHintType.MARGIN, 1);

            BitMatrix matriz = new QRCodeWriter().encode(
                    conteudo, BarcodeFormat.QR_CODE, tamanhoEmPixels, tamanhoEmPixels, opcoes
            );

            try (ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
                MatrixToImageWriter.writeToStream(matriz, "PNG", saida);
                return saida.toByteArray();
            }
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Falha ao gerar o QR Code de verificacao.", e);
        }
    }
}

