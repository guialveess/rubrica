package com.contratai.assinatura.application.dto;

import com.contratai.assinatura.domain.model.SolicitacaoAssinatura;

import java.time.Instant;
import java.util.UUID;

public record SolicitacaoResponse(
        UUID id,
        String numeroContrato,
        String status,
        String hashDocumento,
        Instant criadaEm,
        CertificadoResponse certificado
) {

    public static SolicitacaoResponse from(SolicitacaoAssinatura solicitacao) {
        return new SolicitacaoResponse(
                solicitacao.getId(),
                solicitacao.getNumeroContrato(),
                solicitacao.getStatus().name(),
                solicitacao.getHashDocumento(),
                solicitacao.getCriadaEm(),
                CertificadoResponse.from(solicitacao.getCertificado())
        );
    }
}

