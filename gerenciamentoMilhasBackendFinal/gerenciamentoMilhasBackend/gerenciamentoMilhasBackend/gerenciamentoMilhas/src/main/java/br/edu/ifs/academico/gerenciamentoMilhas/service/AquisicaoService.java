package br.edu.ifs.academico.gerenciamentoMilhas.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Aquisicao;
import br.edu.ifs.academico.gerenciamentoMilhas.Entity.StatusAquisicao;

public interface AquisicaoService {

    Aquisicao registrarCompra(Aquisicao novaAquisicao, Long cartaoId, MultipartFile file);

    List<Aquisicao> listarComprasPorCartao(Long cartaoId);

    Aquisicao atualizarStatus(Long id, StatusAquisicao novoStatus);

    List<Aquisicao> listarPendentes();
}