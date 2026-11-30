package com.contratai.assinatura.domain.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class HashService {

    private static final String ALGORITMO = "SHA-256";

    private HashService() {
    }

    public static String calcularSha256(String conteudo) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITMO);
            byte[] bytes = digest.digest(conteudo.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException("Algoritmo " + ALGORITMO + " indisponivel na JVM.", e);
        }
    }
}

