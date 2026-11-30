package com.contratai.assinatura.domain.model;

import java.time.Instant;

public record CertificadoDigital(
        String algoritmo,
        String assinaturaBase64,
        String idTransacao,
        Instant assinadoEm
) {
}

