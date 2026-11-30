package com.contratai.assinatura.application.usecase;

import com.contratai.assinatura.application.dto.ChavePublicaResponse;
import com.contratai.assinatura.application.port.AssinadorDigital;
import org.springframework.stereotype.Service;

@Service
public class ObterChavePublicaUseCase {

    private final AssinadorDigital assinadorDigital;

    public ObterChavePublicaUseCase(AssinadorDigital assinadorDigital) {
        this.assinadorDigital = assinadorDigital;
    }

    public ChavePublicaResponse executar() {
        return new ChavePublicaResponse(assinadorDigital.algoritmo(), assinadorDigital.chavePublicaBase64());
    }
}

