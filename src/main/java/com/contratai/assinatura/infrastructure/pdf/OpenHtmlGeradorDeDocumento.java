package com.contratai.assinatura.infrastructure.pdf;

import com.contratai.assinatura.application.port.GeradorDeDocumento;
import com.contratai.assinatura.application.port.GeradorDeQrCode;
import com.contratai.assinatura.domain.model.CertificadoDigital;
import com.contratai.assinatura.domain.model.ParteContrato;
import com.contratai.assinatura.domain.model.SolicitacaoAssinatura;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.jsoup.Jsoup;
import org.jsoup.helper.W3CDom;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.w3c.dom.Document;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;

@Component
public class OpenHtmlGeradorDeDocumento implements GeradorDeDocumento {

    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy, 'às' HH'h'mm", new Locale("pt", "BR"))
                    .withZone(ZoneId.of("America/Recife"));

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy", new Locale("pt", "BR"))
                    .withZone(ZoneId.of("America/Recife"));

    private final TemplateEngine templateEngine;
    private final GeradorDeQrCode geradorDeQrCode;
    private final String logoBase64;

    public OpenHtmlGeradorDeDocumento(TemplateEngine templateEngine, GeradorDeQrCode geradorDeQrCode) {
        this.templateEngine = templateEngine;
        this.geradorDeQrCode = geradorDeQrCode;
        this.logoBase64 = carregarImagemComoDataUri("images/logo-contratai.png", "image/png");
    }

    @Override
    public byte[] gerarPdf(SolicitacaoAssinatura solicitacao, String urlVerificacao) {
        String html = montarHtml(solicitacao, urlVerificacao);
        return converterParaPdf(html);
    }

    private String montarHtml(SolicitacaoAssinatura solicitacao, String urlVerificacao) {
        Context contexto = new Context();
        contexto.setVariable("numeroContrato", solicitacao.getNumeroContrato());
        contexto.setVariable("dataEmissao", FORMATO_DATA.format(solicitacao.getCriadaEm()));
        contexto.setVariable("conteudoOriginal", solicitacao.getConteudoOriginal());
        contexto.setVariable("logoBase64", logoBase64);
        contexto.setVariable("assinado", solicitacao.estaAssinada());

        ParteContrato contratante = solicitacao.getContratante();
        ParteContrato contratada = solicitacao.getContratada();
        contexto.setVariable("contratante", contratante);
        contexto.setVariable("contratada", contratada);

        if (solicitacao.estaAssinada()) {
            CertificadoDigital certificado = solicitacao.getCertificado();
            contexto.setVariable("algoritmo", certificado.algoritmo());
            contexto.setVariable("hashDocumento", solicitacao.getHashDocumento());
            contexto.setVariable("idTransacao", certificado.idTransacao());
            contexto.setVariable("dataAssinatura", FORMATO_DATA_HORA.format(certificado.assinadoEm()));
            contexto.setVariable("urlVerificacao", urlVerificacao);

            byte[] qrCodePng = geradorDeQrCode.gerarPng(urlVerificacao, 240);
            contexto.setVariable("qrCodeBase64", "data:image/png;base64," + Base64.getEncoder().encodeToString(qrCodePng));
        }

        return templateEngine.process("contrato", contexto);
    }

    private byte[] converterParaPdf(String html) {
        try (ByteArrayOutputStream saida = new ByteArrayOutputStream();
             InputStream fonteCursiva = new ClassPathResource("fonts/Sacramento-Regular.ttf").getInputStream()) {

            byte[] bytesFonte = fonteCursiva.readAllBytes();
            Document documentoXhtml = paraDocumentoXhtml(html);

            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withW3cDocument(documentoXhtml, "");
            builder.useFont(() -> new java.io.ByteArrayInputStream(bytesFonte), "Sacramento");
            builder.toStream(saida);
            builder.run();

            return saida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao gerar o PDF do contrato.", e);
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao gerar o PDF do contrato.", e);
        }
    }

    private Document paraDocumentoXhtml(String html) {
        org.jsoup.nodes.Document documentoJsoup = Jsoup.parse(html);
        documentoJsoup.outputSettings().syntax(org.jsoup.nodes.Document.OutputSettings.Syntax.xml);
        return new W3CDom().fromJsoup(documentoJsoup);
    }

    private String carregarImagemComoDataUri(String caminhoClasspath, String mimeType) {
        try (InputStream in = new ClassPathResource(caminhoClasspath).getInputStream()) {
            byte[] bytes = in.readAllBytes();
            return "data:" + mimeType + ";base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao carregar imagem " + caminhoClasspath, e);
        }
    }
}

