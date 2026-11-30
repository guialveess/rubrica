package com.contratai.assinatura.domain.model;

public record ParteContrato(
        String nome,
        String cargo,
        String empresa,
        String email
) {

    public ParteContrato {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da parte e obrigatorio.");
        }
        if (empresa == null || empresa.isBlank()) {
            throw new IllegalArgumentException("Empresa da parte e obrigatoria.");
        }
    }
}

