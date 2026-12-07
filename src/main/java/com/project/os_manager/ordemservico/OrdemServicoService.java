package com.project.os_manager.ordemservico;

import com.project.os_manager.auth.UsuarioAutenticado;
import com.project.os_manager.equipamento.Equipamento;
import com.project.os_manager.equipamento.EquipamentoRepository;
import com.project.os_manager.exception.ConflitoException;
import com.project.os_manager.exception.RecursoNaoEncontradoException;
import com.project.os_manager.exception.RegraNegocioException;
import com.project.os_manager.ordemservico.dto.*;
import com.project.os_manager.ordemservico.enums.StatusOrdemServico;
import com.project.os_manager.usuario.Usuario;
import com.project.os_manager.usuario.UsuarioRepository;
import com.project.os_manager.usuario.enums.PerfilUsuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrdemServicoService {

    private final OrdemServicoRepository repository;
    private final EquipamentoRepository equipamentoRepository;
    private final OrdemServicoHistoricoRepository historicoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public OrdemServicoResponse criar(OrdemServicoCriacaoRequest request, UsuarioAutenticado autor){
        Usuario usuarioAutor = carregarAutor(autor);
        Equipamento equipamento = buscarEquipamentoElegivel(request.equipamentoId());

        OrdemServicoEntity os = new OrdemServicoEntity();
        os.setEquipamento(equipamento);
        os.setTitulo(request.titulo().trim());
        os.setDescricao(vazioParaNulo(request.descricao()));
        os.setTipo(request.tipo());
        if (request.prioridade() != null){
            os.setPrioridade(request.prioridade());
        }
        if (autor.isTecnico()){
            os.setTecnico(usuarioAutor);
        }

        OrdemServicoEntity salva = repository.save(os);
        registrarHistorico(salva, null, salva.getStatus(), salva.getAbertaEm(), usuarioAutor);

        return OrdemServicoResponse.de(salva);
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> listar(StatusOrdemServico status, Long equipamentoId, Long tecnicoId){
        return repository.filtrar(status, equipamentoId, tecnicoId).stream()
                .map(OrdemServicoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrdemServicoResponse buscar(Long id){
        return OrdemServicoResponse.de(buscarEntidade(id));
    }

    @Transactional
    public OrdemServicoResponse atualizar(Long id, OrdemServicoAtualizacaoRequest request, UsuarioAutenticado autor){

        carregarAutor(autor);
        OrdemServicoEntity os = buscarEntidade(id);
        exigirPodeOperar(os, autor);

        if (os.getStatus().isFinal()){
            throw new RegraNegocioException(
                    "Não é Possível Alterar Uma Ordem de Serviço " + os.getStatus()
            );
        }

        os.setTitulo(request.titulo().trim());
        os.setDescricao(vazioParaNulo(request.descricao()));
        os.setTipo(request.tipo());
        os.setPrioridade(request.prioridade());

        return OrdemServicoResponse.de(os);
    }

    @Transactional
    public OrdemServicoResponse alterarStatus(Long id, AlteracaoStatusRequest request, UsuarioAutenticado autor){

        Usuario usuarioAutor = carregarAutor(autor);
        OrdemServicoEntity os = buscarEntidade(id);

        exigirPodeOperar(os, autor);

        StatusOrdemServico atual = os.getStatus();
        StatusOrdemServico novo = request.status();

        if (!atual.podeTransitarPara(novo)){
            throw new RegraNegocioException(
                    "Transição de Status Inválido: " + atual + "->" +novo
            );
        }

        String solucao = vazioParaNulo(request.solucao());
        String observacoes = vazioParaNulo(request.observacoes());


        if (novo == StatusOrdemServico.CONCLUIDA){
            if (solucao == null){
                throw new RegraNegocioException(
                        "Informe a Solução aplicada para concluir a Ordem de Serviço"
                );
            }
        }else if (solucao != null || observacoes != null){
            throw new RegraNegocioException(
                    "Solução e Observações só podem ser informadas ao concluir a Ordem de Serviço"
            );
        }

        OffsetDateTime agora = OffsetDateTime.now();
        os.setStatus(novo);
        if (novo == StatusOrdemServico.CONCLUIDA){
            os.setSolucao(solucao);
            os.setObservacoes(observacoes);
            os.setConcluidaEm(agora);
        }
        registrarHistorico(os, atual, novo, agora, usuarioAutor);
        return OrdemServicoResponse.de(os);
    }

    @Transactional
    public OrdemServicoResponse atribuirTecnico(Long id, AtribuicaoTecnicoRequest request){

        OrdemServicoEntity os = buscarEntidade(id);
        exigirNaoFinalizada(os);

        Usuario tecnico = usuarioRepository.findById(request.tecnicoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Usuário não encontrado: " + request.tecnicoId()
                ));

        if (!tecnico.isAtivo() || tecnico.getPerfil() != PerfilUsuario.TECNICO){
            throw new RegraNegocioException(
                    "O Usuário " + request.tecnicoId() + "não é um Técnico Ativo"
            );
        }

        os.setTecnico(tecnico);
        return OrdemServicoResponse.de(os);
    }

    @Transactional
    public OrdemServicoResponse assumir(Long id, UsuarioAutenticado autor){

        Usuario usuarioAutor = carregarAutor(autor);
        OrdemServicoEntity os = buscarEntidade(id);
        exigirNaoFinalizada(os);


        if (os.getTecnico() != null){
            if (os.getTecnico().getId().equals(autor.id())){
                return OrdemServicoResponse.de(os);
            }
            throw new ConflitoException("A Ordem de Serviço já está atribuída a outro Técnico");
        }

        os.setTecnico(usuarioAutor);
        return OrdemServicoResponse.de(os);
    }



    @Transactional(readOnly = true)
    public List<HistoricoStatusResponse> listarHistorico(Long id){
        if (!repository.existsById(id)){
            throw new RecursoNaoEncontradoException("Ordem de Serviço não Encontrado: " + id);
        }

        return historicoRepository.findByOrdemServicoIdOrderByAlteradoEmAscIdAsc(id).stream()
                .map(HistoricoStatusResponse::de)
                .toList();
    }

    private void exigirPodeOperar(OrdemServicoEntity os, UsuarioAutenticado autor){
        if (autor.isAdmin()){
            return;
        }
        if (os.getTecnico() == null){
            throw new RegraNegocioException(
                    "A Ordem de Serviço não tem responsável. Assuma a OS antes de Alterá-la"
            );
        }

        if (!os.getTecnico().getId().equals(autor.id())){
            throw new AccessDeniedException("Está Ordem de Serviço pertence a outro Técnico");
        }
    }

    private void exigirNaoFinalizada(OrdemServicoEntity os){
        if (os.getStatus().isFinal()){
            throw new RegraNegocioException(
                    "Não é possível alterar uma Ordem de Serviço" + os.getStatus()
            );
        }
    }

    private Usuario carregarAutor(UsuarioAutenticado autor){
        return usuarioRepository.findById(autor.id())
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new AccessDeniedException("Usuário inativo ou inexistente"));
    }


    private void registrarHistorico(OrdemServicoEntity os, StatusOrdemServico anterior,
                                    StatusOrdemServico novo, OffsetDateTime quando, Usuario autor){

        historicoRepository.save(new OrdemServicoHistorico(os, anterior, novo, quando, autor));
    }

    private OrdemServicoEntity buscarEntidade(Long id){
        return repository.findComDetalhesById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ordem de Serviço Não Encontrada: " + id
                ));
    }

    private Equipamento buscarEquipamentoElegivel(Long equipamentoId){
        Equipamento equipamento = equipamentoRepository.findById(equipamentoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Equipamento Não Encontrado: " + equipamentoId
                ));

        if (!equipamento.isAtivo()){
            throw new RegraNegocioException("O Equipamento " + equipamentoId + "Está inativo");
        }
        if (!equipamento.getCliente().isAtivo()){
            throw new RegraNegocioException(
                    "O Cliente do Equipamento " + equipamentoId + "está inativo"
            );
        }
        return equipamento;
    }

    private String vazioParaNulo(String valor){
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
