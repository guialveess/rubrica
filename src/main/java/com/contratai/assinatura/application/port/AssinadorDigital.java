package com.contratai.assinatura.application.port;

public interface AssinadorDigital {

    String algoritmo();

    String assinar(String hashHex);

    boolean verificar(String hashHex, String assinaturaBase64);

    String chavePublicaBase64();
}

