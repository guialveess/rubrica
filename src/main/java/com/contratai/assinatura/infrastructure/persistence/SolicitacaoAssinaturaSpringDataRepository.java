package com.contratai.assinatura.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SolicitacaoAssinaturaSpringDataRepository extends JpaRepository<SolicitacaoAssinaturaJpaEntity, UUID> {
}

