package com.contratai.assinatura.infrastructure.web;

import com.contratai.assinatura.application.dto.ChavePublicaResponse;
import com.contratai.assinatura.application.usecase.ObterChavePublicaUseCase;
import com.contratai.assinatura.infrastructure.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chave-publica")
@Tag(name = OpenApiConfig.TAG_CHAVE_PUBLICA)
public class ChavePublicaController {

    private final ObterChavePublicaUseCase obterChavePublicaUseCase;

    public ChavePublicaController(ObterChavePublicaUseCase obterChavePublicaUseCase) {
        this.obterChavePublicaUseCase = obterChavePublicaUseCase;
    }

    @GetMapping
    public ChavePublicaResponse obter() {
        return obterChavePublicaUseCase.executar();
    }
}

