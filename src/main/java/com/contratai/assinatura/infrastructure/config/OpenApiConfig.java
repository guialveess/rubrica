package com.contratai.assinatura.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    public static final String TAG_SOLICITACOES = "Solicitações de Assinatura";
    public static final String TAG_VERIFICACAO = "Verificação de Integridade";
    public static final String TAG_CHAVE_PUBLICA = "Chave Pública";

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Rubrica — API de Assinatura Digital de Contratos")
                        .version("v0.1")
                        .description("""
                                O Rubrica recebe o conteúdo de um contrato, calcula o hash SHA-256 \
                                do documento, assina esse hash digitalmente com um par de chaves RSA-2048 \
                                e gera o PDF final com o bloco de assinaturas e o certificado digital, \
                                incluindo um QR Code de verificação.

                                Fluxo típico de uso:

                                1. `POST /api/solicitacoes` — cria uma solicitação de assinatura a partir \
                                do conteúdo HTML do contrato e dos dados das partes (contratante e contratada).
                                2. `POST /api/solicitacoes/{id}/confirmar` — assina digitalmente o hash do \
                                documento e gera o certificado.
                                3. `GET /api/solicitacoes/{id}/pdf` — baixa o PDF final, assinado ou não, \
                                dependendo do status atual da solicitação.
                                4. `GET /api/verificacoes/{id}` — qualquer pessoa, inclusive quem escaneia o \
                                QR Code do certificado, pode conferir se o documento continua íntegro.
                                5. `GET /api/chave-publica` — expõe a chave pública RSA, para verificação \
                                independente da assinatura, sem precisar confiar cegamente neste serviço.
                                """)
                        .contact(new Contact()
                                .name("ContratAI")
                                .url("https://github.com/guialveess/sf-gestao-contratos")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Ambiente local"),
                        new Server().url("https://rubrica.contratai.app").description("Produção (atrás do Cloudflare Tunnel)")
                ))
                .tags(List.of(
                        new Tag().name(TAG_SOLICITACOES).description("Criar, confirmar e baixar o PDF de solicitações de assinatura."),
                        new Tag().name(TAG_VERIFICACAO).description("Conferir a integridade de um contrato já assinado."),
                        new Tag().name(TAG_CHAVE_PUBLICA).description("Consultar a chave pública usada para verificar as assinaturas.")
                ));
    }
}
