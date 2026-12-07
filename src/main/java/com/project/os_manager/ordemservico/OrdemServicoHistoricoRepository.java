package com.project.os_manager.ordemservico;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrdemServicoHistoricoRepository extends JpaRepository<OrdemServicoHistorico, Long> {

    @EntityGraph(attributePaths = "usuario")
    List<OrdemServicoHistorico> findByOrdemServicoIdOrderByAlteradoEmAscIdAsc(Long ordemServicoId);
}
