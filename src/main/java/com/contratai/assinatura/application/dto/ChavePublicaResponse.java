package com.contratai.assinatura.application.dto;

public record ChavePublicaResponse(
        String algoritmo,
        String chavePublicaBase64
) {
}

