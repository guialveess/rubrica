package com.contratai.assinatura.infrastructure.persistence;

import com.contratai.assinatura.domain.model.StatusAssinatura;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "solicitacoes_assinatura")
public class SolicitacaoAssinaturaJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String numeroContrato;

    @Lob
    @Column(nullable = false, length = 100_000)
    private String conteudoOriginal;

    @Column(nullable = false)
    private String hashDocumento;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "nome", column = @Column(name = "contratante_nome")),
            @AttributeOverride(name = "cargo", column = @Column(name = "contratante_cargo")),
            @AttributeOverride(name = "empresa", column = @Column(name = "contratante_empresa")),
            @AttributeOverride(name = "email", column = @Column(name = "contratante_email"))
    })
    private ParteContratoEmbeddable contratante;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "nome", column = @Column(name = "contratada_nome")),
            @AttributeOverride(name = "cargo", column = @Column(name = "contratada_cargo")),
            @AttributeOverride(name = "empresa", column = @Column(name = "contratada_empresa")),
            @AttributeOverride(name = "email", column = @Column(name = "contratada_email"))
    })
    private ParteContratoEmbeddable contratada;

    @Column(nullable = false)
    private Instant criadaEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusAssinatura status;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "algoritmo", column = @Column(name = "cert_algoritmo")),
            @AttributeOverride(name = "assinaturaBase64", column = @Column(name = "cert_assinatura_base64")),
            @AttributeOverride(name = "idTransacao", column = @Column(name = "cert_id_transacao")),
            @AttributeOverride(name = "assinadoEm", column = @Column(name = "cert_assinado_em"))
    })
    private CertificadoDigitalEmbeddable certificado;

    protected SolicitacaoAssinaturaJpaEntity() {
    }

    public SolicitacaoAssinaturaJpaEntity(
            UUID id,
            String numeroContrato,
            String conteudoOriginal,
            String hashDocumento,
            ParteContratoEmbeddable contratante,
            ParteContratoEmbeddable contratada,
            Instant criadaEm,
            StatusAssinatura status,
            CertificadoDigitalEmbeddable certificado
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

    public ParteContratoEmbeddable getContratante() {
        return contratante;
    }

    public ParteContratoEmbeddable getContratada() {
        return contratada;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }

    public StatusAssinatura getStatus() {
        return status;
    }

    public CertificadoDigitalEmbeddable getCertificado() {
        return certificado;
    }
}

