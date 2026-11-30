package com.contratai.assinatura.domain.repository;

import com.contratai.assinatura.domain.model.SolicitacaoAssinatura;

import java.util.Optional;
import java.util.UUID;

public interface SolicitacaoAssinaturaRepository {

    SolicitacaoAssinatura salvar(SolicitacaoAssinatura solicitacao);

    Optional<SolicitacaoAssinatura> buscarPorId(UUID id);
}

