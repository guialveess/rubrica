package com.contratai.assinatura;

import com.contratai.assinatura.application.dto.ChavePublicaResponse;
import com.contratai.assinatura.application.dto.CriarSolicitacaoRequest;
import com.contratai.assinatura.application.dto.ParteContratoRequest;
import com.contratai.assinatura.application.dto.SolicitacaoResponse;
import com.contratai.assinatura.application.dto.VerificacaoResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FluxoCompletoDeAssinaturaTest {

    @LocalServerPort
    private int porta;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void criaAssinaGeraPdfEVerificaComSucesso() {
        String urlBase = "http://localhost:" + porta;

        CriarSolicitacaoRequest request = new CriarSolicitacaoRequest(
                "CONT-TESTE-0001",
                "<h1>Contrato de Teste</h1><p>Conteudo de exemplo para o teste de integracao.</p>",
                new ParteContratoRequest("Marina Albuquerque", "Diretora de Operações", "TechNova Soluções Ltda", "marina@technova.com"),
                new ParteContratoRequest("Rafael Monteiro", "Sócio-Administrador", "Atlas Serviços Integrados Ltda", "rafael@atlas.com")
        );

        ResponseEntity<SolicitacaoResponse> criada = restTemplate.postForEntity(
                urlBase + "/api/solicitacoes", request, SolicitacaoResponse.class
        );
        assertThat(criada.getStatusCode().value()).isEqualTo(201);
        assertThat(criada.getBody()).isNotNull();
        assertThat(criada.getBody().status()).isEqualTo("PENDENTE");
        assertThat(criada.getBody().hashDocumento()).isNotBlank();

        var id = criada.getBody().id();

        ResponseEntity<SolicitacaoResponse> confirmada = restTemplate.postForEntity(
                urlBase + "/api/solicitacoes/" + id + "/confirmar", null, SolicitacaoResponse.class
        );
        assertThat(confirmada.getStatusCode().value()).isEqualTo(200);
        assertThat(confirmada.getBody()).isNotNull();
        assertThat(confirmada.getBody().status()).isEqualTo("ASSINADO");
        assertThat(confirmada.getBody().certificado()).isNotNull();
        assertThat(confirmada.getBody().certificado().assinaturaBase64()).isNotBlank();

        ResponseEntity<byte[]> pdf = restTemplate.getForEntity(urlBase + "/api/solicitacoes/" + id + "/pdf", byte[].class);
        assertThat(pdf.getStatusCode().value()).isEqualTo(200);
        assertThat(pdf.getBody()).isNotNull();
        assertThat(pdf.getBody().length).isGreaterThan(1000);
        String assinaturaPdf = new String(pdf.getBody(), 0, 5, java.nio.charset.StandardCharsets.US_ASCII);
        assertThat(assinaturaPdf).isEqualTo("%PDF-");

        ResponseEntity<VerificacaoResponse> verificacao = restTemplate.getForEntity(
                urlBase + "/api/verificacoes/" + id, VerificacaoResponse.class
        );
        assertThat(verificacao.getStatusCode().value()).isEqualTo(200);
        assertThat(verificacao.getBody()).isNotNull();
        assertThat(verificacao.getBody().integro()).isTrue();

        ResponseEntity<ChavePublicaResponse> chavePublica = restTemplate.getForEntity(
                urlBase + "/api/chave-publica", ChavePublicaResponse.class
        );
        assertThat(chavePublica.getStatusCode().value()).isEqualTo(200);
        assertThat(chavePublica.getBody()).isNotNull();
        assertThat(chavePublica.getBody().chavePublicaBase64()).isNotBlank();
    }
}

