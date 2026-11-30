package com.contratai.assinatura.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ParteContratoRequest(
        @NotBlank(message = "Nome da parte e obrigatorio") String nome,
        String cargo,
        @NotBlank(message = "Empresa da parte e obrigatoria") String empresa,
        @Email(message = "E-mail invalido") String email
) {
}

