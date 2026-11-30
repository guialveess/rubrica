package com.contratai.assinatura.infrastructure.crypto;

import com.contratai.assinatura.application.port.AssinadorDigital;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Component
public class RsaAssinadorDigital implements AssinadorDigital {

    private static final String ALGORITMO_CHAVE = "RSA";
    private static final String ALGORITMO_ASSINATURA = "SHA256withRSA";
    private static final int TAMANHO_CHAVE_BITS = 2048;

    private final PrivateKey chavePrivada;
    private final PublicKey chavePublica;

    public RsaAssinadorDigital(
            @Value("${assinatura.diretorio-chaves:./data/chaves}") String diretorioChaves,
            @Value("${ASSINATURA_CHAVE_PRIVADA_BASE64:}") String chavePrivadaBase64Env,
            @Value("${ASSINATURA_CHAVE_PUBLICA_BASE64:}") String chavePublicaBase64Env
    ) {
        ParDeChaves par = (!chavePrivadaBase64Env.isBlank() && !chavePublicaBase64Env.isBlank())
                ? carregarChavesDeBase64(chavePrivadaBase64Env, chavePublicaBase64Env)
                : carregarOuGerarChaves(Path.of(diretorioChaves));
        this.chavePrivada = par.privada();
        this.chavePublica = par.publica();
    }

    @Override
    public String algoritmo() {
        return "RSA-2048 com SHA-256";
    }

    @Override
    public String assinar(String hashHex) {
        try {
            Signature signature = Signature.getInstance(ALGORITMO_ASSINATURA);
            signature.initSign(chavePrivada);
            signature.update(hashHex.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao assinar o documento.", e);
        }
    }

    @Override
    public boolean verificar(String hashHex, String assinaturaBase64) {
        try {
            Signature signature = Signature.getInstance(ALGORITMO_ASSINATURA);
            signature.initVerify(chavePublica);
            signature.update(hashHex.getBytes(StandardCharsets.UTF_8));
            byte[] assinaturaBytes = Base64.getDecoder().decode(assinaturaBase64);
            return signature.verify(assinaturaBytes);
        } catch (GeneralSecurityException e) {
            return false;
        }
    }

    @Override
    public String chavePublicaBase64() {
        return Base64.getEncoder().encodeToString(chavePublica.getEncoded());
    }

    private ParDeChaves carregarOuGerarChaves(Path diretorio) {
        try {
            Files.createDirectories(diretorio);
            Path arquivoPrivada = diretorio.resolve("chave-privada.der");
            Path arquivoPublica = diretorio.resolve("chave-publica.der");

            if (Files.exists(arquivoPrivada) && Files.exists(arquivoPublica)) {
                return carregarChaves(arquivoPrivada, arquivoPublica);
            }
            return gerarNovoParEArmazenar(arquivoPrivada, arquivoPublica);
        } catch (IOException | GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao preparar as chaves RSA do servico.", e);
        }
    }

    private ParDeChaves gerarNovoParEArmazenar(Path arquivoPrivada, Path arquivoPublica)
            throws IOException, GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance(ALGORITMO_CHAVE);
        generator.initialize(TAMANHO_CHAVE_BITS);
        KeyPair keyPair = generator.generateKeyPair();

        Files.write(arquivoPrivada, keyPair.getPrivate().getEncoded());
        Files.write(arquivoPublica, keyPair.getPublic().getEncoded());

        return new ParDeChaves(keyPair.getPrivate(), keyPair.getPublic());
    }

    private ParDeChaves carregarChaves(Path arquivoPrivada, Path arquivoPublica)
            throws IOException, GeneralSecurityException {
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITMO_CHAVE);

        PrivateKey privada = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(Files.readAllBytes(arquivoPrivada)));
        PublicKey publica = keyFactory.generatePublic(new X509EncodedKeySpec(Files.readAllBytes(arquivoPublica)));

        return new ParDeChaves(privada, publica);
    }

    private ParDeChaves carregarChavesDeBase64(String chavePrivadaBase64, String chavePublicaBase64) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance(ALGORITMO_CHAVE);

            byte[] bytesPrivada = Base64.getDecoder().decode(chavePrivadaBase64);
            byte[] bytesPublica = Base64.getDecoder().decode(chavePublicaBase64);

            PrivateKey privada = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(bytesPrivada));
            PublicKey publica = keyFactory.generatePublic(new X509EncodedKeySpec(bytesPublica));

            return new ParDeChaves(privada, publica);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao carregar as chaves RSA a partir das variaveis de ambiente.", e);
        }
    }

    private record ParDeChaves(PrivateKey privada, PublicKey publica) {
    }
}

