package com.contratai.assinatura.application.port;

public interface GeradorDeQrCode {

    byte[] gerarPng(String conteudo, int tamanhoEmPixels);
}

