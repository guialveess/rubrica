package com.contratai.assinatura.application.usecase;

import com.contratai.assinatura.application.port.GeradorDeDocumento;
import com.contratai.assinatura.domain.exception.SolicitacaoNaoEncontradaException;
import com.contratai.assinatura.domain.model.SolicitacaoAssinatura;
import com.contratai.assinatura.domain.repository.SolicitacaoAssinaturaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GerarPdfUseCase {

    private final SolicitacaoAssinaturaRepository repository;
    private final GeradorDeDocumento geradorDeDocumento;
    private final String urlBaseVerificacao;

    public GerarPdfUseCase(
            SolicitacaoAssinaturaRepository repository,
            GeradorDeDocumento geradorDeDocumento,
            @Value("${assinatura.url-base-verificacao}") String urlBaseVerificacao
    ) {
        this.repository = repository;
        this.geradorDeDocumento = geradorDeDocumento;
        this.urlBaseVerificacao = urlBaseVerificacao;
    }

    public byte[] executar(UUID id) {
        SolicitacaoAssinatura solicitacao = repository.buscarPorId(id)
                .orElseThrow(() -> new SolicitacaoNaoEncontradaException(id));

        String urlVerificacao = urlBaseVerificacao + "/" + id;
        return geradorDeDocumento.gerarPdf(solicitacao, urlVerificacao);
    }
}

