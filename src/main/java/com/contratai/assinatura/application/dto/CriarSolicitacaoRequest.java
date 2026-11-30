package com.contratai.assinatura.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CriarSolicitacaoRequest(
        @NotBlank(message = "numeroContrato e obrigatorio") String numeroContrato,
        @NotBlank(message = "conteudoHtml e obrigatorio") String conteudoHtml,
        @NotNull(message = "contratante e obrigatorio") @Valid ParteContratoRequest contratante,
        @NotNull(message = "contratada e obrigatorio") @Valid ParteContratoRequest contratada
) {
}

