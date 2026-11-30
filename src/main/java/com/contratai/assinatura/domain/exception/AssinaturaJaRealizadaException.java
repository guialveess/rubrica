package com.contratai.assinatura.domain.exception;

import java.util.UUID;

public class AssinaturaJaRealizadaException extends RuntimeException {

    public AssinaturaJaRealizadaException(UUID id) {
        super("A solicitacao " + id + " ja foi assinada anteriormente.");
    }
}

