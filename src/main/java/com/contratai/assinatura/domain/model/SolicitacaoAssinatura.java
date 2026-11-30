package com.contratai.assinatura.domain.model;

import java.time.Instant;
import java.util.UUID;

public class SolicitacaoAssinatura {

    private final UUID id;
    private final String numeroContrato;
    private final String conteudoOriginal;
    private final String hashDocumento;
    private final ParteContrato contratante;
    private final ParteContrato contratada;
    private final Instant criadaEm;

    private StatusAssinatura status;
    private CertificadoDigital certificado;

    private SolicitacaoAssinatura(
            UUID id,
            String numeroContrato,
            String conteudoOriginal,
            String hashDocumento,
            ParteContrato contratante,
            ParteContrato contratada,
            Instant criadaEm,
            StatusAssinatura status,
            CertificadoDigital certificado
    ) {
        this.id = id;
        this.numeroContrato = numeroContrato;
        this.conteudoOriginal = conteudoOriginal;
        this.hashDocumento = hashDocumento;
        this.contratante = contratante;
        this.contratada = contratada;
        this.criadaEm = criadaEm;
        this.status = status;
        this.certificado = certificado;
    }

    public static SolicitacaoAssinatura nova(
            String numeroContrato,
            String conteudoOriginal,
            String hashDocumento,
            ParteContrato contratante,
            ParteContrato contratada
    ) {
        return new SolicitacaoAssinatura(
                UUID.randomUUID(),
                numeroContrato,
                conteudoOriginal,
                hashDocumento,
                contratante,
                contratada,
                Instant.now(),
                StatusAssinatura.PENDENTE,
                null
        );
    }

    public static SolicitacaoAssinatura restaurar(
            UUID id,
            String numeroContrato,
            String conteudoOriginal,
            String hashDocumento,
            ParteContrato contratante,
            ParteContrato contratada,
            Instant criadaEm,
            StatusAssinatura status,
            CertificadoDigital certificado
    ) {
        return new SolicitacaoAssinatura(
                id, numeroContrato, conteudoOriginal, hashDocumento,
                contratante, contratada, criadaEm, status, certificado
        );
    }

    public void confirmarAssinatura(CertificadoDigital certificado) {
        if (this.status == StatusAssinatura.ASSINADO) {
            throw new IllegalStateException("Esta solicitacao ja foi assinada e nao pode ser assinada de novo.");
        }
        this.certificado = certificado;
        this.status = StatusAssinatura.ASSINADO;
    }

    public boolean estaAssinada() {
        return status == StatusAssinatura.ASSINADO;
    }

    public UUID getId() {
        return id;
    }

    public String getNumeroContrato() {
        return numeroContrato;
    }

    public String getConteudoOriginal() {
        return conteudoOriginal;
    }

    public String getHashDocumento() {
        return hashDocumento;
    }

    public ParteContrato getContratante() {
        return contratante;
    }

    public ParteContrato getContratada() {
        return contratada;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }

    public StatusAssinatura getStatus() {
        return status;
    }

    public CertificadoDigital getCertificado() {
        return certificado;
    }
}

