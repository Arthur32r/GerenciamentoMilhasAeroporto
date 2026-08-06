package br.edu.ifs.academico.gerenciamentoMilhas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Aquisicao;
import br.edu.ifs.academico.gerenciamentoMilhas.Entity.StatusAquisicao;

public interface AquisicaoRepository extends JpaRepository<Aquisicao, Long> {

    List<Aquisicao> findByStatus(StatusAquisicao status);

    // Método para listar as compras de um cartão específico
    List<Aquisicao> findByCartaoId(Long cartaoId);

    // Busca compras por e-mail do usuário e status aprovado
    List<Aquisicao> findByCartaoUsuarioEmailAndStatus(String email, StatusAquisicao status);
}
