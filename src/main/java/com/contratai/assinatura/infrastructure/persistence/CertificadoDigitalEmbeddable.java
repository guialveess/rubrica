package com.contratai.assinatura.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Lob;

import java.time.Instant;

@Embeddable
public class CertificadoDigitalEmbeddable {

    private String algoritmo;

    @Lob
    @Column(length = 2000)
    private String assinaturaBase64;

    private String idTransacao;
    private Instant assinadoEm;

    protected CertificadoDigitalEmbeddable() {
    }

    public CertificadoDigitalEmbeddable(String algoritmo, String assinaturaBase64, String idTransacao, Instant assinadoEm) {
        this.algoritmo = algoritmo;
        this.assinaturaBase64 = assinaturaBase64;
        this.idTransacao = idTransacao;
        this.assinadoEm = assinadoEm;
    }

    public String getAlgoritmo() {
        return algoritmo;
    }

    public String getAssinaturaBase64() {
        return assinaturaBase64;
    }

    public String getIdTransacao() {
        return idTransacao;
    }

    public Instant getAssinadoEm() {
        return assinadoEm;
    }
}

