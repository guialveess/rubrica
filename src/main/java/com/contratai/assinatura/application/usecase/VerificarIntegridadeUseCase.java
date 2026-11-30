package com.contratai.assinatura.application.usecase;

import com.contratai.assinatura.application.dto.VerificacaoResponse;
import com.contratai.assinatura.application.port.AssinadorDigital;
import com.contratai.assinatura.domain.exception.SolicitacaoNaoEncontradaException;
import com.contratai.assinatura.domain.model.SolicitacaoAssinatura;
import com.contratai.assinatura.domain.repository.SolicitacaoAssinaturaRepository;
import com.contratai.assinatura.domain.service.HashService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class VerificarIntegridadeUseCase {

    private final SolicitacaoAssinaturaRepository repository;
    private final AssinadorDigital assinadorDigital;

    public VerificarIntegridadeUseCase(SolicitacaoAssinaturaRepository repository, AssinadorDigital assinadorDigital) {
        this.repository = repository;
        this.assinadorDigital = assinadorDigital;
    }

    public VerificacaoResponse executar(UUID id) {
        SolicitacaoAssinatura solicitacao = repository.buscarPorId(id)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException(id));

        if (!solicitacao.estaAssinada()) {
            return new VerificacaoResponse(
                    id, false, solicitacao.getNumeroContrato(), solicitacao.getHashDocumento(),
                    null, "Este contrato ainda nao foi assinado."
            );
        }

        String hashRecalculado = HashService.calcularSha256(solicitacao.getConteudoOriginal());
        boolean hashIntacto = hashRecalculado.equals(solicitacao.getHashDocumento());
        boolean assinaturaValida = assinadorDigital.verificar(
                solicitacao.getHashDocumento(),
                solicitacao.getCertificado().assinaturaBase64()
        );
        boolean integro = hashIntacto && assinaturaValida;

        String mensagem = integro
                ? "Documento integro: o conteudo nao foi alterado e a assinatura e valida."
                : "Atencao: o documento foi alterado depois de assinado, ou a assinatura nao confere.";

        return new VerificacaoResponse(
                id, integro, solicitacao.getNumeroContrato(), solicitacao.getHashDocumento(),
                solicitacao.getCertificado().assinadoEm(), mensagem
        );
    }
}

