package com.contratai.assinatura.application.dto;

import com.contratai.assinatura.domain.model.CertificadoDigital;

import java.time.Instant;

public record CertificadoResponse(
        String algoritmo,
        String assinaturaBase64,
        String idTransacao,
        Instant assinadoEm
) {

    public static CertificadoResponse from(CertificadoDigital certificado) {
        if (certificado == null) {
            return null;
        }
        return new CertificadoResponse(
                certificado.algoritmo(),
                certificado.assinaturaBase64(),
                certificado.idTransacao(),
                certificado.assinadoEm()
        );
    }
}

