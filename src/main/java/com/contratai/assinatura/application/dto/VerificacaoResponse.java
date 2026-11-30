package com.contratai.assinatura.application.dto;

import java.time.Instant;
import java.util.UUID;

public record VerificacaoResponse(
        UUID id,
        boolean integro,
        String numeroContrato,
        String hashDocumento,
        Instant assinadoEm,
        String mensagem
) {
}

