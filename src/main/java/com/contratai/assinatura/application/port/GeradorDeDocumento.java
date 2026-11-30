package com.contratai.assinatura.application.port;

import com.contratai.assinatura.domain.model.SolicitacaoAssinatura;

public interface GeradorDeDocumento {

    byte[] gerarPdf(SolicitacaoAssinatura solicitacao, String urlVerificacao);
}

