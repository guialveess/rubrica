package com.contratai.assinatura.infrastructure.web;

import com.contratai.assinatura.application.dto.VerificacaoResponse;
import com.contratai.assinatura.application.usecase.VerificarIntegridadeUseCase;
import com.contratai.assinatura.infrastructure.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/verificacoes")
@Tag(name = OpenApiConfig.TAG_VERIFICACAO)
public class VerificacaoController {

    private final VerificarIntegridadeUseCase verificarIntegridadeUseCase;

    public VerificacaoController(VerificarIntegridadeUseCase verificarIntegridadeUseCase) {
        this.verificarIntegridadeUseCase = verificarIntegridadeUseCase;
    }

    @GetMapping("/{id}")
    public VerificacaoResponse verificar(@PathVariable UUID id) {
        return verificarIntegridadeUseCase.executar(id);
    }
}

