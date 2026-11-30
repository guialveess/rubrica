package com.contratai.assinatura.infrastructure.persistence;

import com.contratai.assinatura.domain.model.CertificadoDigital;
import com.contratai.assinatura.domain.model.ParteContrato;
import com.contratai.assinatura.domain.model.SolicitacaoAssinatura;
import com.contratai.assinatura.domain.repository.SolicitacaoAssinaturaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class SolicitacaoAssinaturaRepositoryAdapter implements SolicitacaoAssinaturaRepository {

    private final SolicitacaoAssinaturaSpringDataRepository springDataRepository;

    public SolicitacaoAssinaturaRepositoryAdapter(SolicitacaoAssinaturaSpringDataRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public SolicitacaoAssinatura salvar(SolicitacaoAssinatura solicitacao) {
        SolicitacaoAssinaturaJpaEntity entidade = paraEntidade(solicitacao);
        SolicitacaoAssinaturaJpaEntity salva = springDataRepository.save(entidade);
        return paraDominio(salva);
    }

    @Override
    public Optional<SolicitacaoAssinatura> buscarPorId(UUID id) {
        return springDataRepository.findById(id).map(this::paraDominio);
    }

    private SolicitacaoAssinaturaJpaEntity paraEntidade(SolicitacaoAssinatura solicitacao) {
        CertificadoDigital certificado = solicitacao.getCertificado();
        CertificadoDigitalEmbeddable certificadoEmbeddable = certificado == null
                ? null
                : new CertificadoDigitalEmbeddable(
                        certificado.algoritmo(),
                        certificado.assinaturaBase64(),
                        certificado.idTransacao(),
                        certificado.assinadoEm()
                );

        return new SolicitacaoAssinaturaJpaEntity(
                solicitacao.getId(),
                solicitacao.getNumeroContrato(),
                solicitacao.getConteudoOriginal(),
                solicitacao.getHashDocumento(),
                paraEmbeddable(solicitacao.getContratante()),
                paraEmbeddable(solicitacao.getContratada()),
                solicitacao.getCriadaEm(),
                solicitacao.getStatus(),
                certificadoEmbeddable
        );
    }

    private ParteContratoEmbeddable paraEmbeddable(ParteContrato parte) {
        return new ParteContratoEmbeddable(parte.nome(), parte.cargo(), parte.empresa(), parte.email());
    }

    private SolicitacaoAssinatura paraDominio(SolicitacaoAssinaturaJpaEntity entidade) {
        CertificadoDigitalEmbeddable certEmbeddable = entidade.getCertificado();
        CertificadoDigital certificado = (certEmbeddable == null || certEmbeddable.getAssinaturaBase64() == null)
                ? null
                : new CertificadoDigital(
                        certEmbeddable.getAlgoritmo(),
                        certEmbeddable.getAssinaturaBase64(),
                        certEmbeddable.getIdTransacao(),
                        certEmbeddable.getAssinadoEm()
                );

        return SolicitacaoAssinatura.restaurar(
                entidade.getId(),
                entidade.getNumeroContrato(),
                entidade.getConteudoOriginal(),
                entidade.getHashDocumento(),
                paraDominio(entidade.getContratante()),
                paraDominio(entidade.getContratada()),
                entidade.getCriadaEm(),
                entidade.getStatus(),
                certificado
        );
    }

    private ParteContrato paraDominio(ParteContratoEmbeddable embeddable) {
        return new ParteContrato(embeddable.getNome(), embeddable.getCargo(), embeddable.getEmpresa(), embeddable.getEmail());
    }
}

