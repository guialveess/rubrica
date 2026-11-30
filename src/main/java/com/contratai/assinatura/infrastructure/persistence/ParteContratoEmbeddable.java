package com.contratai.assinatura.infrastructure.persistence;

import jakarta.persistence.Embeddable;

@Embeddable
public class ParteContratoEmbeddable {

    private String nome;
    private String cargo;
    private String empresa;
    private String email;

    protected ParteContratoEmbeddable() {
    }

    public ParteContratoEmbeddable(String nome, String cargo, String empresa, String email) {
        this.nome = nome;
        this.cargo = cargo;
        this.empresa = empresa;
        this.email = email;
    }

    public String getNome() {
        return nome;
    }

    public String getCargo() {
        return cargo;
    }

    public String getEmpresa() {
        return empresa;
    }

    public String getEmail() {
        return email;
    }
}

