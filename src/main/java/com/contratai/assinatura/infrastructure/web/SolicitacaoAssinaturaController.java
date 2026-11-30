package com.contratai.assinatura.infrastructure.web;

import com.contratai.assinatura.application.dto.CriarSolicitacaoRequest;
import com.contratai.assinatura.application.dto.SolicitacaoResponse;
import com.contratai.assinatura.application.usecase.ConfirmarAssinaturaUseCase;
import com.contratai.assinatura.application.usecase.CriarSolicitacaoAssinaturaUseCase;
import com.contratai.assinatura.application.usecase.GerarPdfUseCase;
import com.contratai.assinatura.domain.model.SolicitacaoAssinatura;
import com.contratai.assinatura.infrastructure.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/solicitacoes")
@Tag(name = OpenApiConfig.TAG_SOLICITACOES)
public class SolicitacaoAssinaturaController {

    private final CriarSolicitacaoAssinaturaUseCase criarSolicitacaoAssinaturaUseCase;
    private final ConfirmarAssinaturaUseCase confirmarAssinaturaUseCase;
    private final GerarPdfUseCase gerarPdfUseCase;

    public SolicitacaoAssinaturaController(
            CriarSolicitacaoAssinaturaUseCase criarSolicitacaoAssinaturaUseCase,
            ConfirmarAssinaturaUseCase confirmarAssinaturaUseCase,
            GerarPdfUseCase gerarPdfUseCase
    ) {
        this.criarSolicitacaoAssinaturaUseCase = criarSolicitacaoAssinaturaUseCase;
        this.confirmarAssinaturaUseCase = confirmarAssinaturaUseCase;
        this.gerarPdfUseCase = gerarPdfUseCase;
    }

    @PostMapping
    public ResponseEntity<SolicitacaoResponse> criar(@Valid @RequestBody CriarSolicitacaoRequest request) {
        SolicitacaoAssinatura solicitacao = criarSolicitacaoAssinaturaUseCase.executar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(SolicitacaoResponse.from(solicitacao));
    }

    @PostMapping("/{id}/confirmar")
    public ResponseEntity<SolicitacaoResponse> confirmar(@PathVariable UUID id) {
        SolicitacaoAssinatura solicitacao = confirmarAssinaturaUseCase.executar(id);
        return ResponseEntity.ok(SolicitacaoResponse.from(solicitacao));
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> baixarPdf(@PathVariable UUID id) {
        byte[] pdf = gerarPdfUseCase.executar(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"contrato-" + id + ".pdf\"")
                .body(pdf);
    }
}

