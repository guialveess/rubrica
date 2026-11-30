package com.contratai.assinatura.application.usecase;

import com.contratai.assinatura.application.port.AssinadorDigital;
import com.contratai.assinatura.domain.exception.AssinaturaJaRealizadaException;
import com.contratai.assinatura.domain.exception.SolicitacaoNaoEncontradaException;
import com.contratai.assinatura.domain.model.CertificadoDigital;
import com.contratai.assinatura.domain.model.SolicitacaoAssinatura;
import com.contratai.assinatura.domain.repository.SolicitacaoAssinaturaRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.Year;
import java.util.UUID;

@Service
public class ConfirmarAssinaturaUseCase {

    private final SolicitacaoAssinaturaRepository repository;
    private final AssinadorDigital assinadorDigital;

    public ConfirmarAssinaturaUseCase(SolicitacaoAssinaturaRepository repository, AssinadorDigital assinadorDigital) {
        this.repository = repository;
        this.assinadorDigital = assinadorDigital;
    }

    public SolicitacaoAssinatura executar(UUID id) {
        SolicitacaoAssinatura solicitacao = repository.buscarPorId(id)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException(id));

        if (solicitacao.estaAssinada()) {
            throw new AssinaturaJaRealizadaException(id);
        }

        String assinaturaBase64 = assinadorDigital.assinar(solicitacao.getHashDocumento());

        CertificadoDigital certificado = new CertificadoDigital(
                assinadorDigital.algoritmo(),
                assinaturaBase64,
                gerarIdTransacao(),
                Instant.now()
        );

        solicitacao.confirmarAssinatura(certificado);

        return repository.salvar(solicitacao);
    }

    private String gerarIdTransacao() {
        String sufixo = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ASSIN-" + Year.now() + "-" + sufixo;
    }
}

