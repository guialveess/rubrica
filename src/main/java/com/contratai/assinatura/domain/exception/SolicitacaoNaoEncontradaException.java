package com.contratai.assinatura.domain.exception;

import java.util.UUID;

public class SolicitacaoNaoEncontradaException extends RuntimeException {

    public SolicitacaoNaoEncontradaException(UUID id) {
        super("Nenhuma solicitacao de assinatura encontrada com o id " + id);
    }
}

