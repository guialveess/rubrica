package com.contratai.assinatura.application.usecase;

import com.contratai.assinatura.application.dto.CriarSolicitacaoRequest;
import com.contratai.assinatura.application.dto.ParteContratoRequest;
import com.contratai.assinatura.domain.model.ParteContrato;
import com.contratai.assinatura.domain.model.SolicitacaoAssinatura;
import com.contratai.assinatura.domain.repository.SolicitacaoAssinaturaRepository;
import com.contratai.assinatura.domain.service.HashService;
import org.springframework.stereotype.Service;

@Service
public class CriarSolicitacaoAssinaturaUseCase {

    private final SolicitacaoAssinaturaRepository repository;

    public CriarSolicitacaoAssinaturaUseCase(SolicitacaoAssinaturaRepository repository) {
        this.repository = repository;
    }

    public SolicitacaoAssinatura executar(CriarSolicitacaoRequest request) {
        String hashDocumento = HashService.calcularSha256(request.conteudoHtml());

        ParteContrato contratante = paraParteContrato(request.contratante());
        ParteContrato contratada = paraParteContrato(request.contratada());

        SolicitacaoAssinatura solicitacao = SolicitacaoAssinatura.nova(
                request.numeroContrato(),
                request.conteudoHtml(),
                hashDocumento,
                contratante,
                contratada
        );

        return repository.salvar(solicitacao);
    }

    private ParteContrato paraParteContrato(ParteContratoRequest request) {
        return new ParteContrato(request.nome(), request.cargo(), request.empresa(), request.email());
    }
}

